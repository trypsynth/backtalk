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
import android.view.MotionEvent.PointerCoords
import android.view.MotionEvent.PointerProperties
import com.google.android.accessibility.utils.gestures.TwoFingerRotationTracker
import kotlin.math.cos
import kotlin.math.sin
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks the steps that a slow turn of two fingers gives with small "Rotor turn per step" values. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TwoFingerRotationStepTest {
  private val steps = mutableListOf<Boolean>()
  private val tracker = TwoFingerRotationTracker(40f, 10f) { steps.add(it) }
  private var time = 0L

  @After
  fun restoreStep() = TwoFingerRotationTracker.setStepDegrees(30f)

  /** Sends two fingers opposite each other on a circle, turned by [degrees]. */
  private fun fingersAt(degrees: Double, action: Int = MotionEvent.ACTION_MOVE) {
    val radians = Math.toRadians(degrees)
    val x = (RADIUS * cos(radians)).toFloat()
    val y = (RADIUS * sin(radians)).toFloat()
    val properties = Array(2) { index -> PointerProperties().apply { id = index } }
    val coords =
      arrayOf(
        PointerCoords().apply { this.x = CENTER + x; this.y = CENTER + y },
        PointerCoords().apply { this.x = CENTER - x; this.y = CENTER - y },
      )
    val event =
      MotionEvent.obtain(0, time, action, 2, properties, coords, 0, 0, 1f, 1f, 0, 0, 0, 0)
    tracker.onMotionEvent(event)
    event.recycle()
  }

  private fun turn(from: Int, to: Int) {
    val range = if (to > from) from + 1..to else (to until from).reversed()
    for (degrees in range) {
      time += MILLIS_PER_DEGREE
      fingersAt(degrees.toDouble())
    }
  }

  private fun land() =
    fingersAt(
      0.0,
      MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),
    )

  private fun clockwiseStepsOfTurn(stepDegrees: Float): Int {
    TwoFingerRotationTracker.setStepDegrees(stepDegrees)
    land()
    turn(0, TURN_DEGREES)
    assertEquals("every step is clockwise", listOf(true), steps.distinct())
    return steps.size
  }

  // The first step comes when the turn is accepted, at 15 degrees, and the first 200 ms after that
  // give no steps, which is 4 degrees at this speed. So 5 steps of 5 degrees follow by 46 degrees.
  @Test
  fun fiveDegreeStepsFollowTheFirst() = assertEquals(6, clockwiseStepsOfTurn(5f))

  @Test
  fun tenDegreeStepsFollowTheFirst() = assertEquals(3, clockwiseStepsOfTurn(10f))

  @Test
  fun turningBackGivesStepsTheOtherWay() {
    clockwiseStepsOfTurn(5f)
    steps.clear()
    turn(TURN_DEGREES, TURN_DEGREES - 11)
    assertEquals(listOf(false, false), steps)
  }

  private companion object {
    const val CENTER = 500f
    const val RADIUS = 300f
    const val TURN_DEGREES = 46
    const val MILLIS_PER_DEGREE = 50L
  }
}
