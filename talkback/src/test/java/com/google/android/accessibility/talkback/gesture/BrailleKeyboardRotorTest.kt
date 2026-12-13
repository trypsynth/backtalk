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

package com.google.android.accessibility.talkback.gesture

import android.view.MotionEvent
import android.view.MotionEvent.ACTION_MOVE
import android.view.MotionEvent.ACTION_POINTER_DOWN
import android.view.MotionEvent.ACTION_POINTER_INDEX_SHIFT
import android.view.MotionEvent.PointerCoords
import android.view.MotionEvent.PointerProperties
import com.google.android.accessibility.utils.gestures.TwoFingerRotationTracker
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks that the rotor of the braille keyboard leaves typing and the keyboard's other gestures
 * alone. Distances are in millimeters, at [PX_PER_MM] pixels each, with the keyboard's limits.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrailleKeyboardRotorTest {
  private val steps = mutableListOf<Boolean>()

  /**
   * Lands a finger at (0, 0) and one [apart] to its right, and moves each in a straight line by
   * [first] and [second]. With [lag], the first finger starts that much of the way later. The first
   * finger lands [heldMillis] before the second.
   */
  private fun move(
    apart: Float,
    first: Pair<Float, Float>,
    second: Pair<Float, Float>,
    lag: Float = 0f,
    heldMillis: Long = 0,
  ): List<Boolean> {
    steps.clear()
    val tracker =
      TwoFingerRotationTracker(6 * PX_PER_MM, 6 * PX_PER_MM, 10.5f * PX_PER_MM, HELD_MILLIS) {
        steps.add(it)
      }
    fun send(action: Int, progress: Float, time: Long) {
      val early = ((progress - lag) / (1 - lag)).coerceIn(0f, 1f)
      val points =
        listOf(
          first.first * early to first.second * early,
          apart + second.first * progress to second.second * progress,
        )
      val event =
        MotionEvent.obtain(
          0,
          heldMillis + time,
          action,
          2,
          Array(2) { PointerProperties().apply { id = it } },
          Array(2) {
            PointerCoords().apply {
              x = 500 + points[it].first * PX_PER_MM
              y = 500 + points[it].second * PX_PER_MM
            }
          },
          0, 0, 1f, 1f, 0, 0, 0, 0,
        )
      tracker.onMotionEvent(event)
      event.recycle()
    }
    send(ACTION_POINTER_DOWN or (1 shl ACTION_POINTER_INDEX_SHIFT), 0f, 0)
    for (i in 1..FRAMES) send(ACTION_MOVE, i.toFloat() / FRAMES, i * 8L)
    return steps
  }

  @Test
  fun aTurnClockwiseOnTheScreenIsOneClockwiseStep() {
    assertEquals(listOf(true), move(40f, 0f to -12f, 0f to 12f))
  }

  @Test
  fun aTurnTheOtherWayIsOneCounterclockwiseStep() {
    assertEquals(listOf(false), move(40f, 0f to 12f, 0f to -12f))
  }

  @Test
  fun twoHandsFarApartCanTurnToo() {
    assertEquals(listOf(true), move(90f, 0f to -15f, 0f to 15f))
  }

  @Test
  fun fingersThatSlipAsMuchAsATapAllowsTypeTheirDots() {
    for (apart in listOf(12f, 20f, 40f, 90f)) {
      assertEquals(NONE, move(apart, 0f to -5f, 0f to 5f))
    }
  }

  @Test
  fun aSwipeWithADotHeldIsNotATurn() {
    for (apart in listOf(15f, 25f, 50f)) {
      assertEquals(NONE, move(apart, 0f to 0f, 0f to 30f, heldMillis = HELD_MILLIS))
      assertEquals(NONE, move(apart, 0f to 2f, 0f to -30f, heldMillis = HELD_MILLIS))
    }
  }

  /** A hand often turns around its thumb in one direction, and moves both fingers in the other. */
  @Test
  fun aTurnAroundAFingerThatStaysStillWorksBothWays() {
    for (apart in listOf(25f, 40f, 50f)) {
      for (heldMillis in listOf(0L, 150L)) {
        assertEquals(listOf(true), move(apart, 0f to 0f, 0f to 35f, heldMillis = heldMillis))
        assertEquals(listOf(false), move(apart, 0f to 2f, 0f to -35f, heldMillis = heldMillis))
        // The other finger is the still one.
        assertEquals(listOf(true), move(apart, 0f to -35f, 0f to 0f, heldMillis = heldMillis))
        assertEquals(listOf(false), move(apart, 0f to 35f, 0f to 2f, heldMillis = heldMillis))
      }
    }
  }

  @Test
  fun aTwoFingerSwipeIsNotATurnEvenWhenOneFingerStartsLate() {
    for (apart in listOf(15f, 20f, 30f, 60f)) {
      for (lag in listOf(0f, 0.2f, 0.4f, 0.6f)) {
        assertEquals(NONE, move(apart, 0f to -30f, 0f to -30f, lag))
        assertEquals(NONE, move(apart, 30f to 0f, 30f to 0f, lag))
      }
    }
  }

  private companion object {
    const val PX_PER_MM = 16f
    const val FRAMES = 40
    const val HELD_MILLIS = 400L
    val NONE = emptyList<Boolean>()
  }
}
