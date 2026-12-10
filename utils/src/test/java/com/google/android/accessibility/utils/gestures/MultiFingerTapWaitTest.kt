package com.google.android.accessibility.utils.gestures

import android.accessibilityservice.AccessibilityGestureEvent
import android.accessibilityservice.AccessibilityService.GESTURE_2_FINGER_DOUBLE_TAP
import android.accessibilityservice.AccessibilityService.GESTURE_2_FINGER_SINGLE_TAP
import android.accessibilityservice.AccessibilityService.GESTURE_2_FINGER_TRIPLE_TAP
import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import android.view.ViewConfiguration
import com.google.android.accessibility.utils.gestures.GestureManifold.GestureConfigProvider
import com.google.common.collect.ImmutableList
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * A tap with several fingers waits to see whether another tap follows only while a gesture with
 * more taps of those fingers does something.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MultiFingerTapWaitTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val completed = mutableListOf<Int>()
  private val assigned = mutableSetOf<Int>()

  private val manifold =
    GestureManifold(
      context,
      object : GestureManifold.Listener {
        override fun onGestureStarted(gestureId: Int) {}

        override fun onGestureCompleted(gestureEvent: AccessibilityGestureEvent) {
          completed += gestureEvent.gestureId
        }

        override fun onGestureCancelled(gestureId: Int) {}
      },
      object : GestureConfigProvider {
        override fun isGestureAssigned(gestureId: Int) = gestureId in assigned
      },
      {},
      0,
      ImmutableList.of(
        "MAPPER_GESTURE_2_FINGER_SINGLE_TAP",
        "MAPPER_GESTURE_2_FINGER_DOUBLE_TAP",
        "MAPPER_GESTURE_2_FINGER_DOUBLE_TAP_AND_HOLD",
        "MAPPER_GESTURE_2_FINGER_TRIPLE_TAP",
      ),
    ).apply { setMultiFingerGesturesEnabled(true) }

  private fun waitMs(ms: Long) = ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS)

  private fun send(downTime: Long, action: Int, fingers: Int) {
    val properties =
      Array(fingers) { i ->
        MotionEvent.PointerProperties().apply {
          id = i
          toolType = MotionEvent.TOOL_TYPE_FINGER
        }
      }
    val coords =
      Array(fingers) { i ->
        MotionEvent.PointerCoords().apply {
          x = 300f + 250f * i
          y = 900f
          pressure = 1f
          size = 1f
        }
      }
    val event =
      MotionEvent.obtain(
        downTime, SystemClock.uptimeMillis(), action, fingers, properties, coords, 0, 0, 1f, 1f, 0,
        0, 0, 0,
      )
    manifold.onMotionEvent(null, event)
    event.recycle()
  }

  private fun twoFingerTap() {
    val down = SystemClock.uptimeMillis()
    send(down, MotionEvent.ACTION_DOWN, 1)
    waitMs(10)
    send(down, MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 2)
    waitMs(30)
    send(down, MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 2)
    waitMs(10)
    send(down, MotionEvent.ACTION_UP, 1)
  }

  private val afterTheWait = ViewConfiguration.getDoubleTapTimeout() + 100L

  @Test fun aTapRunsAsTheFingersLiftWhenNoLongerGestureDoesAnything() {
    twoFingerTap()

    assertEquals(listOf(GESTURE_2_FINGER_SINGLE_TAP), completed)
  }

  @Test fun aTapWaitsWhileADoubleTapDoesSomething() {
    assigned += GESTURE_2_FINGER_DOUBLE_TAP

    twoFingerTap()
    assertEquals(emptyList<Int>(), completed)

    waitMs(afterTheWait)
    assertEquals(listOf(GESTURE_2_FINGER_SINGLE_TAP), completed)
  }

  @Test fun aTapWaitsWhileOnlyATripleTapDoesSomething() {
    assigned += GESTURE_2_FINGER_TRIPLE_TAP

    twoFingerTap()

    assertEquals(emptyList<Int>(), completed)
  }

  @Test fun aDoubleTapIsStillADoubleTapWhenItDoesSomething() {
    assigned += GESTURE_2_FINGER_DOUBLE_TAP

    twoFingerTap()
    waitMs(80)
    twoFingerTap()

    assertEquals(listOf(GESTURE_2_FINGER_DOUBLE_TAP), completed)
  }

  @Test fun aDoubleTapWaitsForATripleTapThatDoesSomething() {
    assigned += GESTURE_2_FINGER_DOUBLE_TAP
    assigned += GESTURE_2_FINGER_TRIPLE_TAP

    twoFingerTap()
    waitMs(80)
    twoFingerTap()
    assertEquals(emptyList<Int>(), completed)

    waitMs(afterTheWait)
    assertEquals(listOf(GESTURE_2_FINGER_DOUBLE_TAP), completed)
  }

  @Test fun theGestureWithTheMostTapsNeverWaits() {
    assigned += GESTURE_2_FINGER_DOUBLE_TAP
    assigned += GESTURE_2_FINGER_TRIPLE_TAP

    twoFingerTap()
    waitMs(80)
    twoFingerTap()
    waitMs(80)
    twoFingerTap()

    assertEquals(listOf(GESTURE_2_FINGER_TRIPLE_TAP), completed)
  }
}
