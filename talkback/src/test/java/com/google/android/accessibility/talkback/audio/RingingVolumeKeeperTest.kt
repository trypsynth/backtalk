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

import android.media.AudioManager
import android.telephony.TelephonyManager
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.output.FailoverTextToSpeech
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Checks when the silence that keeps the speech volume plays. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RingingVolumeKeeperTest {
  private val context = RuntimeEnvironment.getApplication()
  private val keeper = RingingVolumeKeeper(context)

  @Before fun start() = keeper.start()

  @After fun stop() = keeper.stop()

  @Test
  fun playsFromRingingUntilTheCallIsAnswered() {
    assertFalse(keeper.isKeeping)
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    assertTrue(keeper.isKeeping)
    keeper.onModeChanged(AudioManager.MODE_IN_CALL)
    assertFalse(keeper.isKeeping)
  }

  @Test
  fun playsFromRingingUntilTheCallIsDeclined() {
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    keeper.onModeChanged(AudioManager.MODE_NORMAL)
    assertFalse(keeper.isKeeping)
  }

  @Test
  fun startsWithThePhoneStateWhichComesBeforeTheMode() {
    keeper.onCallStateChanged(TelephonyManager.CALL_STATE_RINGING)
    assertTrue(keeper.isKeeping)
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    assertTrue(keeper.isKeeping)
    // Answered: the state can change before the mode does.
    keeper.onCallStateChanged(TelephonyManager.CALL_STATE_OFFHOOK)
    keeper.onModeChanged(AudioManager.MODE_IN_CALL)
    assertFalse(keeper.isKeeping)
  }

  @Test
  fun stopsWhenTheModeEndsAfterThePhoneState() {
    keeper.onCallStateChanged(TelephonyManager.CALL_STATE_RINGING)
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    keeper.onCallStateChanged(TelephonyManager.CALL_STATE_IDLE)
    keeper.onModeChanged(AudioManager.MODE_NORMAL)
    assertFalse(keeper.isKeeping)
  }

  @Test
  fun aSecondCallDuringACallIsLeftAlone() {
    keeper.onModeChanged(AudioManager.MODE_IN_CALL)
    keeper.onCallStateChanged(TelephonyManager.CALL_STATE_RINGING)
    assertFalse(keeper.isKeeping)
  }

  @Test
  fun stopsWithBacktalk() {
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    keeper.stop()
    assertFalse(keeper.isKeeping)
    // A change that was on its way when Backtalk turned off.
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    assertFalse(keeper.isKeeping)
  }

  @Test
  fun doesNothingWhenSpeechUsesTheMediaVolume() {
    SharedPreferencesUtils.getSharedPreferences(context)
      .edit()
      .putBoolean(FailoverTextToSpeech.PREF_USE_ACCESSIBILITY_STREAM_KEY, false)
      .commit()
    keeper.onModeChanged(AudioManager.MODE_RINGTONE)
    assertFalse(keeper.isKeeping)
  }
}
