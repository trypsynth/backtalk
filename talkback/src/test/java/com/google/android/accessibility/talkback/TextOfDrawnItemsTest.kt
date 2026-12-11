package com.google.android.accessibility.talkback

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * An item with text, no description and no movement of its own, such as a message an app draws
 * itself, is moved through by character and word by Backtalk.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TextOfDrawnItemsTest {
  private fun node(text: String?, description: String?, granularities: Int) =
    AccessibilityNodeInfoCompat.obtain().apply {
      this.text = text
      contentDescription = description
      movementGranularities = granularities
    }

  @Test
  fun textOnly_noMovementOfItsOwn_isMovedThroughByBacktalk() {
    val message = node("See you at eight", null, 0)
    assertEquals("See you at eight", GranularityTraversal.getIterableTextForAccessibility(message).toString())
    assertTrue(GranularityTraversal.shouldHandleGranularityTraversalInTalkback(message))
  }

  @Test
  fun textView_isLeftToTheFramework() {
    val textView =
      node("See you at eight", null, AccessibilityNodeInfo.MOVEMENT_GRANULARITY_CHARACTER)
    assertFalse(GranularityTraversal.shouldHandleGranularityTraversalInTalkback(textView))
  }

  @Test
  fun description_isStillUsedFirst() {
    val labelled = node("See you at eight", "Message from Sam", 0)
    assertEquals("Message from Sam", GranularityTraversal.getIterableTextForAccessibility(labelled).toString())
  }

  @Test
  fun noText_isNotHandled() {
    assertFalse(GranularityTraversal.shouldHandleGranularityTraversalInTalkback(node(null, null, 0)))
  }
}
