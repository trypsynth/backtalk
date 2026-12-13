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

package com.google.android.accessibility.utils.output

import com.google.android.accessibility.utils.output.LowLatencyAudio.Clip
import com.google.android.accessibility.utils.output.LowLatencyAudio.Companion.sampleFor
import com.google.android.accessibility.utils.output.LowLatencyAudio.Companion.stepFor
import com.google.android.accessibility.utils.output.LowLatencyAudio.Companion.volumeFor
import com.google.android.accessibility.utils.output.LowLatencyAudio.PlayingClip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A value that isn't a number must never stay in the mix, where it silences all speech. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LowLatencyAudioMixTest {
  private val clip = Clip(FloatArray(CLIP_FRAMES * 2) { 0.5f }, RATE)
  private val oddRates =
    listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 0f, -1f, 1f, 1e30f)

  @Test
  fun everyRateGivesAStepThatMovesTheClipOn() {
    for (rate in oddRates) {
      val step = stepFor(rate, RATE, RATE)
      assertTrue("rate $rate gave step $step", step in 0.25..4.0)
    }
    assertEquals(1.0, stepFor(Float.NaN, RATE, RATE), 0.0)
    assertEquals(0.5, stepFor(1f, 24_000, 48_000), 0.0)
  }

  @Test
  fun aClipEndsAtEveryRateAndMixesOnlyNumbers() {
    for (rate in oddRates) {
      val playing = PlayingClip(clip, 1f, 1f, stepFor(rate, RATE, RATE))
      val out = FloatArray(BURST * 2)
      var bursts = 1
      while (playing.mixInto(out, BURST)) {
        assertTrue("rate $rate never ends", ++bursts <= CLIP_FRAMES * 4 / BURST + 1)
      }
      assertFalse("rate $rate", out.any { it.isNaN() })
      assertTrue("rate $rate is heard", out[0] != 0f)
    }
  }

  @Test
  fun volumesAndSamplesAreAlwaysNumbersInRange() {
    assertEquals(1f, volumeFor(Float.NaN), 0f)
    assertEquals(1f, volumeFor(3f), 0f)
    assertEquals(0f, volumeFor(-3f), 0f)
    assertEquals(0f, sampleFor(Float.NaN), 0f)
    assertEquals(1f, sampleFor(Float.POSITIVE_INFINITY), 0f)
    assertEquals(0.25f, sampleFor(0.25f), 0f)
  }

  private companion object {
    const val RATE = 48_000
    const val CLIP_FRAMES = 960
    const val BURST = 192
  }
}
