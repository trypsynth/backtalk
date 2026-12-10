package com.google.android.accessibility.utils.output

import android.content.Context
import com.google.android.accessibility.utils.Performance.EventId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Speech that has been interrupted must stop, whichever item is spoken next. An item that new
 * speech can't remove from the queue is spoken before the item that did the interrupting.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InterruptedSpeechStopsTest {
  /** What reached the engine: the text, and whether it stops what the engine is saying. */
  private data class Sent(val text: String, val stopsEngine: Boolean)

  private class Engine(context: Context) : FailoverTextToSpeech(context) {
    val sent = mutableListOf<Sent>()

    override fun isReady() = true

    override fun speak(
      text: CharSequence?,
      locale: Locale?,
      pitch: Float,
      rate: Float,
      params: MutableMap<String, String>?,
      customFlags: MutableMap<String, Int>?,
      stream: Int,
      volume: Float,
      preventDeviceSleep: Boolean,
      flushGlobalTtsQueue: Boolean,
      eventId: EventId?,
    ) {
      sent.add(Sent(text.toString(), flushGlobalTtsQueue))
    }
  }

  private object NothingElseIsPlaying : SpeechController.Delegate {
    override fun isAudioPlaybackActive() = false

    override fun isMicrophoneActiveAndHeadphoneOff() = false

    override fun isSsbActive() = false

    override fun isPhoneCallActive() = false

    override fun onSpeakingForcedFeedback() {}
  }

  private val context: Context = RuntimeEnvironment.getApplication()
  private val engine = Engine(context)
  private val controller =
    SpeechControllerImpl(context, NothingElseIsPlaying, FeedbackController(context), engine, false)

  private fun speak(text: String, queueMode: Int) = controller.speak(text, queueMode, 0, null, null)

  private val keptThroughNewSpeech =
    SpeechController.QUEUE_MODE_UNINTERRUPTIBLE_BY_NEW_SPEECH_CAN_IGNORE_INTERRUPTS

  @Test fun aKeptAnnouncementSpokenNextStopsTheInterruptedItem() {
    speak("A long item that is being read", SpeechController.QUEUE_MODE_QUEUE)
    speak("Copied", keptThroughNewSpeech)

    speak("Next item", SpeechController.QUEUE_MODE_INTERRUPT)

    assertEquals(
      listOf(Sent("A long item that is being read", false), Sent("Copied", true)),
      engine.sent,
    )
  }

  @Test fun stoppingSpeechStopsTheEngineWhenAKeptAnnouncementIsNext() {
    speak("A long item that is being read", SpeechController.QUEUE_MODE_QUEUE)
    speak("Copied", keptThroughNewSpeech)

    // Stops speech, but leaves what may ignore being stopped.
    controller.interrupt(false, true, false)

    assertEquals(Sent("Copied", true), engine.sent.last())
  }

  @Test fun theInterruptingItemStillStopsTheEngineWhenNothingIsAhead() {
    speak("A long item that is being read", SpeechController.QUEUE_MODE_QUEUE)

    speak("Next item", SpeechController.QUEUE_MODE_INTERRUPT)

    assertEquals(Sent("Next item", true), engine.sent.last())
  }

  @Test fun anAnnouncementBeingSpokenIsLeftToFinish() {
    speak("Copied", keptThroughNewSpeech)

    speak("Next item", SpeechController.QUEUE_MODE_INTERRUPT)

    assertEquals(listOf(Sent("Copied", false)), engine.sent)
  }

  @Test fun queuedSpeechDoesNotStopTheEngine() {
    speak("First", SpeechController.QUEUE_MODE_QUEUE)
    speak("Second", SpeechController.QUEUE_MODE_QUEUE)

    assertEquals(listOf(Sent("First", false)), engine.sent)
  }
}
