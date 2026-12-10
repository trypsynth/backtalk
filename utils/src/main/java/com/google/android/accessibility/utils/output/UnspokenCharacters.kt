package com.google.android.accessibility.utils.output

import android.text.SpannableStringBuilder
import android.text.Spanned

/**
 * Characters that show nothing and that a speech engine should not hear. Apps and web pages put
 * them inside words: a soft hyphen where a word may be broken at the end of a line, a word joiner
 * or zero-width no-break space where it may not. Engines such as eSpeak and RHVoice take them for
 * the end of a word, and say "impor tant" or spell the pieces.
 *
 * Zero-width joiners and non-joiners stay, because they change how emoji and some scripts are
 * read, and so does the zero-width space, which does separate words.
 */
object UnspokenCharacters {
  private const val SOFT_HYPHEN = '\u00AD'
  private const val WORD_JOINER = '\u2060'
  private const val ZERO_WIDTH_NO_BREAK_SPACE = '\uFEFF'

  private fun isUnspoken(c: Char) =
    c == SOFT_HYPHEN || c == WORD_JOINER || c == ZERO_WIDTH_NO_BREAK_SPACE

  /**
   * [text] without these characters, keeping its spans around what is left. Text that has none of
   * them is returned as it is, and so is text made only of them, so that such a character read on
   * its own, as when moving by character, is still named.
   */
  @JvmStatic
  fun remove(text: CharSequence): CharSequence {
    val first = text.indexOfFirst(::isUnspoken)
    if (first < 0 || text.all(::isUnspoken)) return text
    if (text !is Spanned) return text.filterNot(::isUnspoken).toString()
    val result = SpannableStringBuilder(text)
    for (i in result.length - 1 downTo first) {
      if (isUnspoken(result[i])) result.delete(i, i + 1)
    }
    return result
  }
}
