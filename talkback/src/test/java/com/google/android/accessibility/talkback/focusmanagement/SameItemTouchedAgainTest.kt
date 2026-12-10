package com.google.android.accessibility.talkback.focusmanagement

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.Interpretation
import com.google.android.accessibility.talkback.Interpretation.Touch.Action.TOUCH_ENTERED_UNFOCUSED_NODE
import com.google.android.accessibility.talkback.Interpretation.Touch.Action.TOUCH_UNFOCUSED_NODE
import com.google.android.accessibility.talkback.Pipeline
import com.google.android.accessibility.talkback.focusmanagement.action.TouchExplorationAction
import com.google.android.accessibility.utils.Performance.EVENT_ID_UNTRACKED
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * An app can report a touch on one item several times while the finger rests on it. The later
 * reports must not stop the item's speech and read it again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SameItemTouchedAgainTest {
  private val context = RuntimeEnvironment.getApplication()
  private val first = View(context)
  private val second = View(context)

  /** What the app would answer if asked which item has focus. */
  private var focusedInApp: AccessibilityNodeInfoCompat? = null
  private var appTakesFocus = true

  private val actions = mutableListOf<Interpretation.Touch.Action>()

  private val processor =
    object : FocusProcessorForTapAndTouchExploration(context, null) {
      override fun isFocusedInApp(node: AccessibilityNodeInfoCompat) = node == focusedInApp
    }

  init {
    processor.setInterpretationReceiver(
      Pipeline.InterpretationReceiver { _, _, interpretation, _ ->
        val touch = interpretation as Interpretation.Touch
        actions += touch.action()
        if (touch.action() == TOUCH_UNFOCUSED_NODE && appTakesFocus) focusedInApp = touch.target()
        appTakesFocus
      }
    )
  }

  /** A report of a touch on [item], with a new copy of it that doesn't yet say it has focus. */
  @Suppress("DEPRECATION")
  private fun touch(item: View?) {
    val node = item?.let { AccessibilityNodeInfoCompat.wrap(AccessibilityNodeInfo.obtain(it)) }
    processor.onTouchExplorationAction(
      TouchExplorationAction(TouchExplorationAction.HOVER_ENTER, node),
      EVENT_ID_UNTRACKED,
    )
  }

  private val oneMoveOntoAnItem = listOf(TOUCH_ENTERED_UNFOCUSED_NODE, TOUCH_UNFOCUSED_NODE)

  @Test fun moreReportsForTheItemUnderTheFingerDoNothing() {
    touch(first)
    touch(first)
    touch(first)

    assertEquals(oneMoveOntoAnItem, actions)
  }

  @Test fun movingToAnotherItemStillFocusesIt() {
    touch(first)
    touch(first)
    touch(second)

    assertEquals(oneMoveOntoAnItem + oneMoveOntoAnItem, actions)
  }

  @Test fun comingBackToAnItemAfterAnotherFocusesItAgain() {
    touch(first)
    touch(second)
    touch(first)

    assertEquals(oneMoveOntoAnItem + oneMoveOntoAnItem + oneMoveOntoAnItem, actions)
  }

  @Test fun anItemTheAppDidNotFocusIsTriedAgain() {
    appTakesFocus = false
    touch(first)
    touch(first)

    assertEquals(oneMoveOntoAnItem + oneMoveOntoAnItem, actions)
  }

  @Test fun anItemThatLostFocusSinceIsFocusedAgain() {
    touch(first)
    focusedInApp = null
    touch(first)

    assertEquals(oneMoveOntoAnItem + oneMoveOntoAnItem, actions)
  }
}
