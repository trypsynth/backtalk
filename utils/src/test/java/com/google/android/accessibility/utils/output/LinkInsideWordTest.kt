package com.google.android.accessibility.utils.output

import android.text.SpannableString
import android.text.Spanned
import android.text.style.URLSpan
import com.google.android.accessibility.utils.output.SpeechControllerImpl.InlineFormattingHistory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A link that starts or ends inside a word must not cut the word into two pieces of speech. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LinkInsideWordTest {
  @Test
  fun linkOnWholeWords_splitsAtTheLink() {
    assertEquals(listOf("Read the ", "terms of use", " first"), pieces("Read the terms of use first", 9, 21))
  }

  @Test
  fun linkEndingInsideAWord_keepsTheWordWhole() {
    // The link covers "ko" of "korzystać".
    assertEquals(listOf("Aby ", "korzystać", " ze"), pieces("Aby korzystać ze", 4, 6))
  }

  @Test
  fun linkStartingInsideAWord_keepsTheWordWhole() {
    // The link starts at "cje" of "funkcje".
    assertEquals(listOf("inteligentne funkcje", " teraz"), pieces("inteligentne funkcje teraz", 17, 20))
  }

  @Test
  fun linkInsideOneWord_isTheWholeWord() {
    assertEquals(listOf("an unbreakable", " word"), pieces("an unbreakable word", 5, 10))
  }

  @Test
  fun linkInTextWithoutSpaces_isNotWidenedToTheSentence() {
    val spoken = pieces("\u8bf7\u9605\u8bfb\u670d\u52a1\u6761\u6b3e\u540e\u7ee7\u7eed", 3, 7)
    assertEquals("\u8bf7\u9605\u8bfb\u670d\u52a1\u6761\u6b3e\u540e\u7ee7\u7eed", spoken.joinToString(""))
    assert(spoken.size >= 2) { "Expected the link to be its own piece: $spoken" }
  }

  private fun pieces(text: String, linkStart: Int, linkEnd: Int): List<String> {
    val spannable = SpannableString(text)
    spannable.setSpan(URLSpan("https://example.com"), linkStart, linkEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    val item = FeedbackItem(null as com.google.android.accessibility.utils.Performance.EventId?)
    item.addFragment(FeedbackFragment(spannable, null))
    FeedbackProcessingUtils.addFormattingCharacteristics(
      RuntimeEnvironment.getApplication(),
      item,
      /* usePunctuation= */ true,
      InlineFormattingHistory(null),
      TextFormattingUtils.OPTION_NONE,
      TextFormattingUtils.FEEDBACK_MODE_NONE,
      /* removeUnnecessarySpans= */ true,
    )
    return item.fragments.map { it.text.toString() }
  }
}
