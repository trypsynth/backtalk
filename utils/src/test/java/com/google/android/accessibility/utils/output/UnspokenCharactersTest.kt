package com.google.android.accessibility.utils.output

import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UnspokenCharactersTest {
  @Test fun softHyphensInsideAWordAreRemoved() {
    assertEquals("important news", UnspokenCharacters.remove("im\u00ADpor\u00ADtant news").toString())
  }

  @Test fun wordJoinerAndZeroWidthNoBreakSpaceAreRemoved() {
    assertEquals("note1 start", UnspokenCharacters.remove("note\u20601 \uFEFFstart").toString())
  }

  @Test fun textWithoutThemIsReturnedAsItIs() {
    val text = "nothing to remove"
    assertSame(text, UnspokenCharacters.remove(text))
  }

  @Test fun aSoftHyphenOnItsOwnIsKeptSoThatItCanBeNamed() {
    val text = "\u00AD"
    assertSame(text, UnspokenCharacters.remove(text))
  }

  @Test fun joinersThatChangeHowTextIsReadAreKept() {
    val family = "\uD83D\uDC68\u200D\uD83D\uDC69"
    assertEquals(family, UnspokenCharacters.remove("$family\u00AD").toString())
    assertEquals("a\u200Bb\u200Cc", UnspokenCharacters.remove("a\u200Bb\u200Cc\u2060").toString())
  }

  @Test fun spansStayOnTheTextTheyCovered() {
    val text = SpannableString("im\u00ADpor\u00ADtant news")
    val span = StyleSpan(1)
    text.setSpan(span, 0, 11, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

    val result = UnspokenCharacters.remove(text) as Spanned

    assertEquals("important news", result.toString())
    assertEquals(0, result.getSpanStart(span))
    assertEquals("important".length, result.getSpanEnd(span))
  }
}
