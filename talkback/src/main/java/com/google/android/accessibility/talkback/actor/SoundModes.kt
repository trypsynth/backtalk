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

package com.google.android.accessibility.talkback.actor

import android.app.NotificationManager
import android.app.NotificationManager.INTERRUPTION_FILTER_ALL
import android.app.NotificationManager.INTERRUPTION_FILTER_PRIORITY
import android.app.NotificationManager.INTERRUPTION_FILTER_UNKNOWN
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import com.google.android.accessibility.talkback.R

/**
 * Changes the sound mode and Do Not Disturb for a gesture or a voice command. Each function returns
 * what to say. Android lets an app change Do Not Disturb, and the ringer to or from silent, only
 * with Do Not Disturb access, so without it these open the screen that gives it.
 */
object SoundModes {
  /** Goes from ring to vibrate to silent, and back to ring. */
  @JvmStatic
  fun changeSoundMode(context: Context): String {
    val audioManager = context.getSystemService(AudioManager::class.java)
    val canVibrate = context.getSystemService(Vibrator::class.java)?.hasVibrator() == true
    val mode = nextRingerMode(audioManager.ringerMode, canVibrate)
    try {
      audioManager.ringerMode = mode
    } catch (e: SecurityException) {
      return askForAccess(context)
    }
    confirm(context, mode)
    if (mode != AudioManager.RINGER_MODE_SILENT) {
      return context.getString(
        if (mode == AudioManager.RINGER_MODE_VIBRATE) R.string.status_ringer_vibrate
        else R.string.sound_mode_ring
      )
    }
    // Android usually turns on Do Not Disturb too when an app makes the phone silent, and turns it
    // off again when the app sets another mode.
    val silent = context.getString(R.string.status_ringer_silent)
    return if (isDoNotDisturbOn(context)) {
      silent + ", " + context.getString(R.string.status_do_not_disturb)
    } else {
      silent
    }
  }

  /**
   * Vibrates when the phone goes to vibrate, and beeps at the ringer's volume when it goes to ring,
   * as Android's own sound mode button does. They play whatever Backtalk's sound and vibration
   * settings are, since they show what the phone will now do when a call comes (#521).
   */
  private fun confirm(context: Context, mode: Int) {
    when (mode) {
      AudioManager.RINGER_MODE_VIBRATE -> vibrate(context)
      AudioManager.RINGER_MODE_NORMAL -> beep()
    }
  }

  private fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Vibrator::class.java)
    if (vibrator == null || !vibrator.hasVibrator()) {
      return
    }
    @Suppress("DEPRECATION") // The attributes overload is the one that reaches API 26.
    vibrator.vibrate(VibrationEffect.createWaveform(VIBRATE_PATTERN, -1), VIBRATION_ATTRIBUTES)
  }

  private fun beep() {
    val tone =
      try {
        ToneGenerator(AudioManager.STREAM_RING, ToneGenerator.MAX_VOLUME)
      } catch (e: RuntimeException) {
        // The audio system couldn't make a player. Ring is still said.
        return
      }
    tone.startTone(ToneGenerator.TONE_PROP_BEEP, BEEP_MS)
    Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, BEEP_MS + 100L)
  }

  private const val BEEP_MS = 150
  private val VIBRATE_PATTERN = longArrayOf(0, 40, 100, 40)
  private val VIBRATION_ATTRIBUTES: AudioAttributes =
    AudioAttributes.Builder()
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
      .build()

  @VisibleForTesting
  fun nextRingerMode(mode: Int, canVibrate: Boolean): Int =
    when (mode) {
      AudioManager.RINGER_MODE_NORMAL ->
        if (canVibrate) AudioManager.RINGER_MODE_VIBRATE else AudioManager.RINGER_MODE_SILENT
      AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
      else -> AudioManager.RINGER_MODE_NORMAL
    }

  /** Turns Do Not Disturb on if it's off, and off if it's on. */
  @JvmStatic
  fun toggleDoNotDisturb(context: Context): String =
    setDoNotDisturb(context, on = !isDoNotDisturbOn(context))

  fun setDoNotDisturb(context: Context, on: Boolean): String {
    val notificationManager = context.getSystemService(NotificationManager::class.java)
    if (!notificationManager.isNotificationPolicyAccessGranted) return askForAccess(context)
    notificationManager.setInterruptionFilter(
      if (on) INTERRUPTION_FILTER_PRIORITY else INTERRUPTION_FILTER_ALL
    )
    if (!on && isDoNotDisturbOn(context)) {
      // From Android 15, the above only ends the Do Not Disturb that Backtalk itself turned on.
      // Setting the ringer ends the user's own too, so set it to the mode it already has.
      val mode = ringerMode(context)
      context.getSystemService(AudioManager::class.java).ringerMode = mode
    }
    return context.getString(
      when {
        !isDoNotDisturbOn(context) -> R.string.voice_commands_dnd_off
        on -> R.string.voice_commands_dnd_on
        else -> R.string.do_not_disturb_still_on
      }
    )
  }

  /**
   * The ringer's own mode. While Do Not Disturb is on, AudioManager reports silent, but the setting
   * has the real mode. Otherwise AudioManager is asked, as the setting changes half a second late.
   */
  fun ringerMode(context: Context): Int {
    val reported = context.getSystemService(AudioManager::class.java).ringerMode
    return if (isDoNotDisturbOn(context)) {
      Settings.Global.getInt(context.contentResolver, Settings.Global.MODE_RINGER, reported)
    } else {
      reported
    }
  }

  fun isDoNotDisturbOn(context: Context): Boolean {
    val filter = context.getSystemService(NotificationManager::class.java).currentInterruptionFilter
    return filter != INTERRUPTION_FILTER_ALL && filter != INTERRUPTION_FILTER_UNKNOWN
  }

  private fun askForAccess(context: Context): String {
    try {
      context.startActivity(
        Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      )
    } catch (e: ActivityNotFoundException) {
      // The device has no such screen. What's said still tells what is missing.
    }
    return context.getString(R.string.do_not_disturb_access_needed)
  }
}
