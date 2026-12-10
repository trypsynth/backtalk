package com.google.android.accessibility.talkback.gesture

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** When touching the screen doesn't stop speech, a gesture's command does. */
class GestureStopsSpeechTest {
  private val keep = setOf("UNASSIGNED", "INCREASE_VOLUME")

  @Test
  fun touchStopsSpeech_gestureLeavesItToTheTouch() {
    assertFalse(GestureController.stopsSpeechFirst(true, "NEXT", keep))
  }

  @Test
  fun touchDoesNotStopSpeech_commandStopsIt() {
    assertTrue(GestureController.stopsSpeechFirst(false, "NEXT", keep))
  }

  @Test
  fun touchDoesNotStopSpeech_gestureWithNoCommandLeavesSpeech() {
    assertFalse(GestureController.stopsSpeechFirst(false, "UNASSIGNED", keep))
    assertFalse(GestureController.stopsSpeechFirst(false, null, keep))
    assertFalse(GestureController.stopsSpeechFirst(false, "", keep))
  }

  @Test
  fun touchDoesNotStopSpeech_volumeLeavesSpeech() {
    assertFalse(GestureController.stopsSpeechFirst(false, "INCREASE_VOLUME", keep))
  }
}
