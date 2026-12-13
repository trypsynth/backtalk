/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package com.google.android.accessibility.talkback.scripting

import android.os.SystemClock
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import java.util.regex.PatternSyntaxException
import org.json.JSONObject

typealias TextOf = (AccessibilityNodeInfoCompat) -> String?

data class NodeQuery(
  val id: String? = null,
  val text: String? = null,
  val textContains: String? = null,
  val contentDescription: String? = null,
  val className: String? = null,
  val role: String? = null,
  val clickable: Boolean? = null,
  val parentId: String? = null,
  val inside: NodeQuery? = null,
  val has: NodeQuery? = null,
  val textStartsWith: String? = null,
  /** A regular expression to find in the item's text or content description, ignoring case. */
  val textMatches: String? = null,
  val not: NodeQuery? = null,
  /** What the item must be or not be, by the names in [FLAGS]. */
  val flags: Map<String, Boolean> = emptyMap(),
  /** The item's place among the items in its parent, from 0, or from the end when negative. */
  val index: Int? = null,
) {
  // Not part of the query's identity, and null when the expression isn't valid.
  private val pattern: Regex? by lazy { textMatches?.let(::patternOf) }

  fun matches(node: AccessibilityNodeInfoCompat, textOf: TextOf = PLAIN_TEXT): Boolean =
    (id == null || idMatches(id, node.viewIdResourceName)) &&
      (clickable == null || node.isClickable == clickable) &&
      flags.all { (name, wanted) -> FLAGS.getValue(name)(node) == wanted } &&
      (className == null || node.className?.toString()?.endsWith(className) == true) &&
      (contentDescription == null || node.contentDescription?.toString() == contentDescription) &&
      (text == null || textOf(node) == text) &&
      (textContains == null || contains(node, textOf, textContains)) &&
      (textStartsWith == null || startsWith(node, textOf, textStartsWith)) &&
      (textMatches == null || matchesPattern(node, textOf)) &&
      (role == null || ScriptRoles.appRole(node) == role) &&
      (parentId == null || idMatches(parentId, node.parent?.viewIdResourceName)) &&
      (not == null || !not.matches(node, textOf)) &&
      (index == null || isAt(node, index)) &&
      // Last, because every ancestor is a call to the app.
      (inside == null || node.ancestors().any { inside.matches(it, textOf) }) &&
      // After that, because it can look at many more items.
      (has == null || hasInside(node, has, textOf))

  /**
   * Finds items under [root], and stops early at [deadline], a [SystemClock.uptimeMillis] time.
   * Every item visited is a call to the app, so a large screen can take longer than a script is
   * given.
   */
  fun findIn(
    root: AccessibilityNodeInfoCompat,
    limit: Int = 1,
    textOf: TextOf = PLAIN_TEXT,
    deadline: Long = Long.MAX_VALUE,
  ): List<AccessibilityNodeInfoCompat> = buildList {
    val stack = ArrayDeque(listOf(root))
    var visited = 0
    while (stack.isNotEmpty() && visited++ < MAX_VISITED && size < limit) {
      if (SystemClock.uptimeMillis() > deadline) break
      val node = stack.removeLast()
      if (matches(node, textOf)) add(node)
      stack += node.children().asReversed()
    }
  }

  fun firstIn(
    root: AccessibilityNodeInfoCompat,
    deadline: Long = Long.MAX_VALUE,
  ): AccessibilityNodeInfoCompat? = findIn(root, deadline = deadline).firstOrNull()

  /**
   * Whether an item inside [node], up to [MAX_HAS_DEPTH] levels down, matches [query]. It looks at
   * no more than [MAX_HAS_VISITED] items, nearest first, since each is a call to the app.
   */
  private fun hasInside(node: AccessibilityNodeInfoCompat, query: NodeQuery, textOf: TextOf): Boolean {
    var level = node.children()
    var visited = 0
    repeat(MAX_HAS_DEPTH) {
      val next = mutableListOf<AccessibilityNodeInfoCompat>()
      for (child in level) {
        if (++visited > MAX_HAS_VISITED) return false
        if (query.matches(child, textOf)) return true
        next += child.children()
      }
      if (next.isEmpty()) return false
      level = next
    }
    return false
  }

  /** Asks the app for the parent and for one of its children, not for all of them. */
  private fun isAt(node: AccessibilityNodeInfoCompat, index: Int): Boolean {
    val parent = node.parent ?: return false
    val place = if (index < 0) parent.childCount + index else index
    return place in 0 until parent.childCount && parent.getChild(place) == node
  }

  private fun startsWith(node: AccessibilityNodeInfoCompat, textOf: TextOf, start: String): Boolean =
    listOf(textOf(node), node.contentDescription?.toString()).any {
      it?.startsWith(start, ignoreCase = true) == true
    }

  private fun matchesPattern(node: AccessibilityNodeInfoCompat, textOf: TextOf): Boolean {
    val regex = pattern ?: return false
    return listOf(textOf(node), node.contentDescription?.toString()).any {
      it != null && found(regex, it)
    }
  }

  private fun contains(node: AccessibilityNodeInfoCompat, textOf: TextOf, part: String): Boolean =
    listOf(textOf(node), node.contentDescription?.toString()).any {
      it?.contains(part, ignoreCase = true) == true
    }

  companion object {
    private const val MAX_VISITED = 3000
    private const val MAX_HAS_DEPTH = 6
    private const val MAX_HAS_VISITED = 60
    const val MAX_PATTERN_LENGTH = 200
    private const val MAX_MATCHED_TEXT = 1000
    private const val MAX_MATCH_STEPS = 50_000
    private val PLAIN_TEXT: TextOf = { it.text?.toString() }

    /** The yes-or-no facts about an item that a query can ask for, besides clickable. */
    val FLAGS: Map<String, (AccessibilityNodeInfoCompat) -> Boolean> =
      mapOf(
        "longClickable" to { it.isLongClickable },
        "checkable" to { it.isCheckable },
        "checked" to { it.isChecked },
        "selected" to { it.isSelected },
        "enabled" to { it.isEnabled },
        "focusable" to { it.isFocusable },
        "editable" to { it.isEditable },
        "scrollable" to { it.isScrollable },
        "visible" to { it.isVisibleToUser },
        "heading" to { it.isHeading },
      )

    val KEYS =
      FLAGS.keys +
      setOf(
        "index",
        "id",
        "text",
        "textContains",
        "textStartsWith",
        "textMatches",
        "contentDescription",
        "className",
        "role",
        "clickable",
        "parentId",
        "inside",
        "has",
        "not",
      )

    fun of(json: JSONObject, nested: Boolean = false): NodeQuery {
      fun text(key: String) = json.optString(key).ifEmpty { null }
      return NodeQuery(
        id = text("id"),
        text = text("text"),
        textContains = text("textContains"),
        textStartsWith = text("textStartsWith"),
        textMatches = text("textMatches"),
        contentDescription = text("contentDescription"),
        className = text("className"),
        role = text("role"),
        clickable = if (json.has("clickable")) json.getBoolean("clickable") else null,
        parentId = text("parentId"),
        // One level: each further level would walk every ancestor again for every ancestor.
        inside = if (nested) null else json.optJSONObject("inside")?.let { of(it, nested = true) },
        // One level too: a nested one would search everything inside every item it looks at.
        has = if (nested) null else json.optJSONObject("has")?.let { of(it, nested = true) },
        // One level, and about the item itself only, so it costs no more calls to the app.
        not = if (nested) null else json.optJSONObject("not")?.let { of(it, nested = true) },
        flags = FLAGS.keys.filter { json.has(it) }.associateWith { json.getBoolean(it) },
        index = if (json.has("index")) json.getInt("index") else null,
      )
    }

    /** The expression compiled to ignore case, or null when it's too long or not valid. */
    fun patternOf(expression: String): Regex? =
      if (expression.length > MAX_PATTERN_LENGTH) {
        null
      } else {
        try {
          Regex(expression, RegexOption.IGNORE_CASE)
        } catch (e: PatternSyntaxException) {
          null
        }
      }

    /**
     * Whether [regex] is found in the first [MAX_MATCHED_TEXT] characters of [text]. Rules are
     * matched on the main thread for every item, and some expressions take a very long time on
     * some text, so the search gives up, as no match, after reading [MAX_MATCH_STEPS] characters.
     */
    fun found(regex: Regex, text: String): Boolean =
      try {
        regex.containsMatchIn(BoundedText(text.take(MAX_MATCHED_TEXT), MAX_MATCH_STEPS))
      } catch (e: TooManySteps) {
        false
      }

    private class TooManySteps : RuntimeException()

    private class BoundedText(private val text: String, private var stepsLeft: Int) : CharSequence {
      override val length: Int
        get() = text.length

      override fun get(index: Int): Char {
        if (--stepsLeft < 0) throw TooManySteps()
        return text[index]
      }

      override fun subSequence(startIndex: Int, endIndex: Int): CharSequence =
        text.subSequence(startIndex, endIndex)

      override fun toString(): String = text
    }

    fun idMatches(wanted: String, actual: String?): Boolean =
      actual != null &&
        if (':' in wanted) wanted == actual else actual.substringAfter(":id/", actual) == wanted
  }
}
