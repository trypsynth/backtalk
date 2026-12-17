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

package com.google.android.accessibility.talkback

import android.content.Context
import android.media.AudioManager
import android.media.AudioManager.STREAM_MUSIC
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
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowAudioManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MediaVolumeStepTest {
  private lateinit var audioManager: AudioManager

  private var volume: Int
    get() = audioManager.getStreamVolume(STREAM_MUSIC)
    set(value) = audioManager.setStreamVolume(STREAM_MUSIC, value, 0)

  private fun raise() = MediaVolumeStep.step(audioManager, decrease = false)

  private fun lower() = MediaVolumeStep.step(audioManager, decrease = true)

  @Before
  fun setUp() {
    audioManager =
      RuntimeEnvironment.getApplication().getSystemService(Context.AUDIO_SERVICE) as AudioManager
    shadowOf(audioManager).setStreamMaxVolume(MAX)
  }

  @Test
  fun aStepInTheMiddleIsNotALimit() {
    volume = 5

    assertTrue(raise())
    assertTrue(lower())
  }

  @Test
  @Config(shadows = [LateAudioManager::class])
  fun aStepThatLandsLaterIsNotALimit() {
    volume = 5

    assertTrue(raise())
    // The step hasn't landed yet, which the old check took for the maximum.
    assertEquals(5, volume)
    assertTrue(lower())
  }

  @Test
  fun theHighestStepIsTheMaximum() {
    volume = MAX

    assertFalse(raise())
    assertEquals(MAX, volume)
    assertTrue(lower())
  }

  @Test
  fun zeroIsTheMinimum() {
    volume = 0

    assertFalse(lower())
    assertEquals(0, volume)
    assertTrue(raise())
  }

  @Test
  fun theStreamMinimumIsTheMinimum() {
    shadowOf(audioManager).setStreamMinVolume(2)
    volume = 2

    assertFalse(lower())
    assertEquals(2, volume)
  }

  private companion object {
    const val MAX = 15
  }
}

/** An AudioManager that changes the volume after adjustStreamVolume returns, as Samsung's do. */
@Implements(AudioManager::class)
class LateAudioManager : ShadowAudioManager() {
  @Implementation
  override fun adjustStreamVolume(streamType: Int, direction: Int, flags: Int) {}
}
