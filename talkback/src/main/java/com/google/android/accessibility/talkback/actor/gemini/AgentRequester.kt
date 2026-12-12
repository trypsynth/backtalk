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

package com.google.android.accessibility.talkback.actor.gemini

import android.util.Log
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.gemineye.api.NodeId
import com.google.android.accessibility.talkback.actor.gemini.DataFieldUtils.GeminiResponse
import com.google.android.accessibility.talkback.actor.gemini.GeminiActor.ErrorReason
import com.google.android.accessibility.talkback.actor.gemini.GeminiActor.FinishReason
import com.google.android.accessibility.talkback.actor.gemini.GeminiRestRequestPerformer.GeminiRestResponseCallback
import com.google.android.accessibility.talkback.actor.gemini.screenqa.ScreenTree
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

/**
 * Sends the phase 1 AI-agent requests to the Gemini REST API: a text-only question about the
 * screen, with one safe tool, `focus_node`, that only moves accessibility focus.
 *
 * This mirrors [ScreenOverviewRequester]: it reuses the performer's request (URL and the user's
 * API key), the safety settings the endpoint builds, and the response callback. Unlike screen
 * overview it never requires or sends a screenshot, and password nodes never reach the model
 * because [ScreenTree] does not number or describe them.
 *
 * @param performRequest sends one JSON request and reports through the callback.
 * @param focusNode moves accessibility focus to a live node; returns whether it succeeded. The
 *   endpoint supplies this, routed to TalkBack's FocusActor.
 * @param describeFailure what to tell the user about a failed request, or null for a generic error.
 */
internal class AgentRequester(
  private val performRequest: (JSONObject, GeminiRestResponseCallback) -> Unit,
  private val focusNode: (AccessibilityNodeInfoCompat) -> Boolean,
  private val describeFailure: (GeminiFailure) -> String? = { null },
) {

  fun request(command: GeminiCommand.AgentQuery, safetySettings: JSONArray) {
    val tree = ScreenTree.fromNode(command.focusedNode)
    val prompt = buildPrompt(command, tree)
    Log.d(TAG, "Agent prompt is ${prompt.length} characters")
    val contents =
      JSONArray()
        .put(
          0,
          JSONObject()
            .put("role", "user")
            .put("parts", JSONArray().put(0, JSONObject().put("text", prompt))))
    send(contents, safetySettings, command.listener, tree, step = 0)
  }

  private fun send(
    contents: JSONArray,
    safetySettings: JSONArray,
    listener: GeminiResponseCallback<String>,
    tree: ScreenTree,
    step: Int,
  ) {
    val postData =
      DataFieldUtils.createAgentPostDataJson(contents, safetySettings, FUNCTION_DECLARATIONS)
    performRequest(
      postData,
      object : GeminiRestResponseCallback {
        override fun onResponse(response: GeminiResponse) {
          if (response.finishReason() != DataFieldUtils.FINISH_REASON_STOP) {
            Log.w(TAG, "Agent request did not finish: ${response.finishReason()}")
            listener.onResponse(FinishReason.ERROR_BLOCKED, "")
            return
          }
          val functionName = response.functionName()
          if (functionName == null) {
            listener.onResponse(FinishReason.STOP, response.text().orEmpty())
            return
          }
          if (step >= MAX_TOOL_STEPS) {
            Log.w(TAG, "Agent exceeded $MAX_TOOL_STEPS tool steps")
            listener.onResponse(FinishReason.STOP, response.text().orEmpty())
            return
          }
          val result = runTool(functionName, response.functionArgs(), tree)
          // Rebuild the model's turn exactly enough for the next request, keeping any opaque
          // thought signature unchanged, then answer it with the function response.
          val functionCall = JSONObject().put("name", functionName)
          val argsJson = response.functionArgs()
          functionCall.put("args", if (argsJson.isNullOrEmpty()) JSONObject() else JSONObject(argsJson))
          val modelPart = JSONObject().put("functionCall", functionCall)
          response.thoughtSignature()?.let { modelPart.put("thoughtSignature", it) }
          contents.put(
            JSONObject().put("role", "model").put("parts", JSONArray().put(0, modelPart)))
          val functionResponse =
            JSONObject()
              .put("name", functionName)
              .put("response", JSONObject().put("result", result))
          contents.put(
            JSONObject()
              .put("role", "function")
              .put("parts", JSONArray().put(0, JSONObject().put("functionResponse", functionResponse))))
          send(contents, safetySettings, listener, tree, step + 1)
        }

        override fun onFailure(failure: GeminiFailure) {
          // The request performer has logged the failure.
          listener.onResponse(FinishReason.ERROR_RESPONSE, describeFailure(failure).orEmpty())
        }

        override fun onCancelled() {
          listener.onError(ErrorReason.JOB_CANCELLED)
        }
      })
  }

  /** Runs the one phase 1 tool. Unknown tools and dead nodes are reported, never guessed at. */
  private fun runTool(functionName: String, functionArgs: String?, tree: ScreenTree): String {
    if (functionName != TOOL_FOCUS_NODE) {
      return "error: unknown tool $functionName"
    }
    val nodeId =
      try {
        if (functionArgs.isNullOrEmpty()) -1 else JSONObject(functionArgs).optInt("nodeId", -1)
      } catch (e: Exception) {
        -1
      }
    // ScreenTree numbers nodes from 0 and ignores the window id when resolving them.
    val node = tree.findNodeById(NodeId(nodeId, WINDOW_ID_IGNORED))
    if (node == null) {
      return "error: node $nodeId not found on the current screen"
    }
    return if (focusNode(node)) "focused node $nodeId" else "error: could not focus node $nodeId"
  }

  private fun buildPrompt(command: GeminiCommand.AgentQuery, tree: ScreenTree): String {
    val question =
      command.query.trim().ifEmpty {
        "Describe this screen concisely, and focus the most important actionable item."
      }
    return buildString {
      append(INSTRUCTIONS)
      append("\n")
      append(languageInstruction())
      append("\n\nApp package: ")
      append(command.focusedNode.packageName ?: "unknown")
      append("\n\nNodes:\n")
      append(tree.description)
      append("\n\nQuestion: ")
      append(question)
    }
  }

  private fun languageInstruction(): String =
    "Write all text in ${Locale.getDefault().getDisplayLanguage(Locale.ENGLISH)}. " +
      "Do not use markdown."

  companion object {
    private const val TAG = "AgentRequester"
    private const val TOOL_FOCUS_NODE = "focus_node"
    private const val WINDOW_ID_IGNORED = 0
    private const val MAX_TOOL_STEPS = 2

    private const val INSTRUCTIONS =
      """You are an agent built into TalkBack helping a blind person understand and use their Android screen.
You get a numbered list of the accessibility nodes on the current screen. Password fields are omitted.
Answer only from these nodes; do not invent items that are not listed.
You have one tool, focus_node, which only moves accessibility focus to a numbered node. Call it only when the user asks to find, locate or go to something, or when focusing the main actionable item clearly helps. You cannot click, type, send or delete anything.
Reply with plain text for speech: short, concrete, and with no markdown."""

    private val FUNCTION_DECLARATIONS: JSONArray =
      JSONArray()
        .put(
          0,
          JSONObject()
            .put("name", TOOL_FOCUS_NODE)
            .put(
              "description",
              "Move accessibility focus to the screen node with this number. Read-only: it does not click or activate anything.")
            .put(
              "parameters",
              JSONObject()
                .put("type", "object")
                .put(
                  "properties",
                  JSONObject()
                    .put(
                      "nodeId",
                      JSONObject()
                        .put("type", "integer")
                        .put("description", "Number of the node, as listed in the prompt.")))
                .put("required", JSONArray().put("nodeId"))))
  }
}
