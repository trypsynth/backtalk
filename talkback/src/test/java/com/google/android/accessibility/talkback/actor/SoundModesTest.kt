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
import android.media.AudioManager
import android.media.AudioManager.RINGER_MODE_NORMAL
import android.media.AudioManager.RINGER_MODE_SILENT
import android.media.AudioManager.RINGER_MODE_VIBRATE
import android.media.ToneGenerator
import android.os.Vibrator
import com.google.android.accessibility.talkback.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToneGenerator

/** The gesture actions for the sound mode and Do Not Disturb. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SoundModesTest {
  private val context = RuntimeEnvironment.getApplication()
  private val notifications = context.getSystemService(NotificationManager::class.java)
  private val audio = context.getSystemService(AudioManager::class.java)
  private val vibrator = context.getSystemService(Vibrator::class.java)

  @Before
  fun setUp() {
    shadowOf(vibrator).setHasVibrator(true)
  }

  @Test
  fun soundModesGoFromRingToVibrateToSilentAndBack() {
    assertEquals(RINGER_MODE_VIBRATE, SoundModes.nextRingerMode(RINGER_MODE_NORMAL, true))
    assertEquals(RINGER_MODE_SILENT, SoundModes.nextRingerMode(RINGER_MODE_VIBRATE, true))
    assertEquals(RINGER_MODE_NORMAL, SoundModes.nextRingerMode(RINGER_MODE_SILENT, true))
  }

  @Test
  fun aDeviceThatCannotVibrateSkipsVibrate() {
    assertEquals(RINGER_MODE_SILENT, SoundModes.nextRingerMode(RINGER_MODE_NORMAL, false))
  }

  @Test
  fun goingToVibrateVibrates() {
    audio.ringerMode = RINGER_MODE_NORMAL

    SoundModes.changeSoundMode(context)

    assertEquals(RINGER_MODE_VIBRATE, audio.ringerMode)
    assertTrue(shadowOf(vibrator).isVibrating)
    assertTrue(ShadowToneGenerator.getPlayedTones().isEmpty())
  }

  @Test
  fun goingToRingBeeps() {
    audio.ringerMode = RINGER_MODE_SILENT

    SoundModes.changeSoundMode(context)

    assertEquals(RINGER_MODE_NORMAL, audio.ringerMode)
    assertEquals(
      listOf(ToneGenerator.TONE_PROP_BEEP),
      ShadowToneGenerator.getPlayedTones().map { it.type() },
    )
    assertFalse(shadowOf(vibrator).isVibrating)
  }

  @Test
  fun goingToSilentGivesNeither() {
    audio.ringerMode = RINGER_MODE_VIBRATE

    SoundModes.changeSoundMode(context)

    assertEquals(RINGER_MODE_SILENT, audio.ringerMode)
    assertFalse(shadowOf(vibrator).isVibrating)
    assertTrue(ShadowToneGenerator.getPlayedTones().isEmpty())
  }

  @Test
  fun doNotDisturbTurnsOnAndOff() {
    shadowOf(notifications).setNotificationPolicyAccessGranted(true)
    notifications.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
    assertEquals(
      context.getString(R.string.voice_commands_dnd_on),
      SoundModes.toggleDoNotDisturb(context),
    )
    assertEquals(
      context.getString(R.string.voice_commands_dnd_off),
      SoundModes.toggleDoNotDisturb(context),
    )
  }

  @Test
  fun withoutAccessNothingChangesAndTheUserIsToldWhy() {
    shadowOf(notifications).setNotificationPolicyAccessGranted(false)
    assertEquals(
      context.getString(R.string.do_not_disturb_access_needed),
      SoundModes.toggleDoNotDisturb(context),
    )
  }
}
