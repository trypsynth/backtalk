package com.google.android.accessibility.utils.output

import android.content.Context
import android.media.AudioManager
import android.os.Looper
import android.speech.tts.TextToSpeech
import com.google.android.accessibility.utils.Performance.EventId
import java.time.Duration
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** Music stays lowered between one item and the next, and comes back when speech is over. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AudioFocusKeptBetweenItemsTest {
  private class Engine(context: Context) : FailoverTextToSpeech(context) {
    var lastUtteranceId: String? = null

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
      lastUtteranceId = params?.get(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID)
    }

    /** The engine finished what it was last given. */
    fun finish() {
      ReflectionHelpers.callInstanceMethod<Unit>(
        FailoverTextToSpeech::class.java,
        this,
        "handleUtteranceCompleted",
        ClassParameter.from(String::class.java, lastUtteranceId),
        ClassParameter.from(Boolean::class.javaPrimitiveType, true),
      )
      shadowOf(Looper.getMainLooper()).idle()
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
  private val audio = shadowOf(context.getSystemService(AudioManager::class.java))
  private val engine = Engine(context)
  private val controller =
    SpeechControllerImpl(context, NothingElseIsPlaying, FeedbackController(context), engine, false)
      .apply { setUseAudioFocus(true) }

  private fun speak(text: String) =
    controller.speak(text, SpeechController.QUEUE_MODE_QUEUE, 0, null, null)

  private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

  private fun gaveFocusBack() = audio.lastAbandonedAudioFocusRequest != null

  @Test fun focusIsNotGivenBackTheMomentAnItemEnds() {
    speak("First item")
    assertNotNull(audio.lastAudioFocusRequest)

    engine.finish()

    assertEquals(false, gaveFocusBack())
  }

  @Test fun theNextItemSoonAfterKeepsFocus() {
    speak("First item")
    engine.finish()
    pass(300)

    speak("Second item")
    pass(400)

    // 700 ms after the first item ended, but the second is still being spoken.
    assertEquals(false, gaveFocusBack())
  }

  @Test fun focusIsGivenBackWhenNothingFollows() {
    speak("Only item")
    engine.finish()
    assertNull(audio.lastAbandonedAudioFocusRequest)

    pass(600)

    assertEquals(true, gaveFocusBack())
  }

  @Test fun focusIsGivenBackAfterTheLastOfSeveralItems() {
    speak("First item")
    engine.finish()
    pass(300)
    speak("Second item")
    engine.finish()

    pass(600)

    assertEquals(true, gaveFocusBack())
  }

  @Test fun turningAudioFocusOffGivesItBackAtOnce() {
    speak("First item")
    engine.finish()

    controller.setUseAudioFocus(false)

    assertEquals(true, gaveFocusBack())
  }
}
