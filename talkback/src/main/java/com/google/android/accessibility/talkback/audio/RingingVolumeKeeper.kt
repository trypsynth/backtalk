/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package com.google.android.accessibility.talkback.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import com.google.android.accessibility.utils.output.FailoverTextToSpeech
import com.google.android.libraries.accessibility.utils.log.LogUtils

/**
 * Keeps speech at its own volume while the phone rings.
 *
 * While a ringtone plays, Android makes accessibility audio much louder, close to full volume from
 * the middle of the volume slider on. It works that out when accessibility audio starts after the
 * ringtone did, and leaves audio that already plays alone. So silence plays as accessibility audio
 * from when the phone is about to ring until it stops, and whatever Backtalk says in between keeps
 * its volume.
 *
 * The silence has to win a race against the ringtone. The phone's state says first that a call comes
 * in, and needs the phone permission. The audio mode follows, at times too late, and works without.
 * If the silence comes too late, or Android works out the volume again because the output
 * or the volume changed, speech is as loud as without this. Speech could be made quieter to make up
 * for that, but an app can't tell whether Android made it louder, and an incoming call must never
 * become too quiet to hear.
 */
@RequiresApi(Build.VERSION_CODES.S)
class RingingVolumeKeeper(private val context: Context) {
  private val audioManager = context.getSystemService(AudioManager::class.java)
  private val telephonyManager: TelephonyManager? =
    context.getSystemService(TelephonyManager::class.java)
  private val modeListener = AudioManager.OnModeChangedListener { mode -> onModeChanged(mode) }
  private val callStateListener =
    object : TelephonyCallback(), TelephonyCallback.CallStateListener {
      override fun onCallStateChanged(state: Int) = this@RingingVolumeKeeper.onCallStateChanged(state)
    }
  private var started = false
  private var mode = AudioManager.MODE_NORMAL
  private var callState = TelephonyManager.CALL_STATE_IDLE
  private var silence: AudioTrack? = null

  /** Whether the silence plays now. */
  internal val isKeeping: Boolean
    @Synchronized get() = silence != null

  @Synchronized
  fun start() {
    if (started) return
    started = true
    mode = audioManager.mode
    // These run on the thread that Android calls on, since the main thread can be busy as a call
    // comes in.
    audioManager.addOnModeChangedListener({ it.run() }, modeListener)
    try {
      telephonyManager?.registerTelephonyCallback({ it.run() }, callStateListener)
    } catch (e: RuntimeException) {
      // There's no permission, or no telephony, so the audio mode has to do.
      LogUtils.i(TAG, "Can't follow the phone's state: %s", e)
    }
  }

  @Synchronized
  fun stop() {
    if (!started) return
    started = false
    audioManager.removeOnModeChangedListener(modeListener)
    try {
      telephonyManager?.unregisterTelephonyCallback(callStateListener)
    } catch (e: RuntimeException) {
      LogUtils.i(TAG, "Can't stop following the phone's state: %s", e)
    }
    callState = TelephonyManager.CALL_STATE_IDLE
    stopSilence()
  }

  @Synchronized
  internal fun onModeChanged(newMode: Int) {
    mode = newMode
    update()
  }

  @Synchronized
  internal fun onCallStateChanged(newState: Int) {
    callState = newState
    update()
  }

  private fun update() {
    // A second call that comes in during a call doesn't play the ringtone.
    val ringing =
      mode == AudioManager.MODE_RINGTONE ||
        (mode == AudioManager.MODE_NORMAL && callState == TelephonyManager.CALL_STATE_RINGING)
    if (
      started &&
        ringing &&
        FailoverTextToSpeech.getSpeechAudioStream(context) == AudioManager.STREAM_ACCESSIBILITY
    ) {
      startSilence()
    } else {
      stopSilence()
    }
  }

  private fun startSilence() {
    if (silence != null) return
    var track: AudioTrack? = null
    try {
      track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setSampleRate(SAMPLE_RATE)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .build()
          )
          .setBufferSizeInBytes(FRAMES * BYTES_PER_FRAME)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
      track.write(ByteArray(FRAMES * BYTES_PER_FRAME), 0, FRAMES * BYTES_PER_FRAME)
      track.setLoopPoints(0, FRAMES, /* loopCount= */ -1)
      track.play()
      silence = track
      LogUtils.i(TAG, "The phone is about to ring, so speech keeps its volume.")
    } catch (e: RuntimeException) {
      // Speech still works, only louder.
      LogUtils.w(TAG, "Couldn't keep the speech volume while the phone rings: %s", e)
      track?.release()
    }
  }

  private fun stopSilence() {
    silence?.release()
    silence = null
  }

  private companion object {
    const val TAG = "RingingVolumeKeeper"
    const val SAMPLE_RATE = 16000
    const val BYTES_PER_FRAME = 2

    /** A tenth of a second of silence, which repeats. */
    const val FRAMES = SAMPLE_RATE / 10
  }
}
