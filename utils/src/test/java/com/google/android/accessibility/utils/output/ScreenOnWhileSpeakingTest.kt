package com.google.android.accessibility.utils.output

import android.os.Bundle
import android.os.PowerManager.WakeLock
import android.speech.tts.TextToSpeech
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowTextToSpeech
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** The screen stays on while anything is spoken, not only the item that focus moved to. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], shadows = [ScreenOnWhileSpeakingTest.AcceptingTts::class])
class ScreenOnWhileSpeakingTest {
  private lateinit var failover: FailoverTextToSpeech

  @Before fun setUp() {
    val context = RuntimeEnvironment.getApplication()
    failover = FailoverTextToSpeech(context, false)
    ReflectionHelpers.setField(failover, "tts", TextToSpeech(context) {})
    ReflectionHelpers.setField(failover, "lowLatencyAudio", false)
    ReflectionHelpers.setField(failover, "speakInPhrases", false)
  }

  @After fun tearDown() = failover.shutdown()

  @Test fun speechThatDoesNotAskForItStillKeepsTheScreenOn() {
    speak("A long answer", "a", preventSleep = false)

    assertTrue(lock("speechWakeLock").isHeld)
    // The lock that counts as the user doing something stays for speech that asks for it.
    assertFalse(lock("wakeLock").isHeld)
  }

  @Test fun theScreenMayTurnOffWhenTheSpeechEnds() {
    speak("A long answer", "a", preventSleep = false)
    complete("a")

    assertFalse(lock("speechWakeLock").isHeld)
  }

  @Test fun theScreenStaysOnUntilTheLastQueuedSpeechEnds() {
    speak("First", "a", preventSleep = false)
    speak("Second", "b", preventSleep = false)
    complete("a")
    assertTrue(lock("speechWakeLock").isHeld)

    complete("b")
    assertFalse(lock("speechWakeLock").isHeld)
  }

  @Test fun stoppingSpeechLetsTheScreenTurnOff() {
    speak("Focused item", "a", preventSleep = true)
    assertTrue(lock("wakeLock").isHeld)
    assertTrue(lock("speechWakeLock").isHeld)

    failover.stopAll()

    assertFalse(lock("wakeLock").isHeld)
    assertFalse(lock("speechWakeLock").isHeld)
  }

  @Test fun nothingToSpeakDoesNotKeepTheScreenOn() {
    speak("", "a", preventSleep = false)

    assertFalse(lock("speechWakeLock").isHeld)
  }

  private fun lock(name: String): WakeLock = ReflectionHelpers.getField(failover, name)

  private fun speak(text: String, id: String, preventSleep: Boolean) {
    failover.speak(text, null, 1f, 1f, mapOf(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID to id),
      emptyMap(), 0, 1f, preventSleep, false, null)
  }

  private fun complete(id: String) {
    ReflectionHelpers.callInstanceMethod<Unit>(failover, "handleUtteranceCompleted",
      ClassParameter.from(String::class.java, id),
      ClassParameter.from(Boolean::class.javaPrimitiveType, true))
  }

  @Implements(TextToSpeech::class)
  class AcceptingTts : ShadowTextToSpeech() {
    @Implementation
    override fun speak(text: CharSequence, queueMode: Int, params: Bundle?, id: String?): Int =
      TextToSpeech.SUCCESS
  }
}
