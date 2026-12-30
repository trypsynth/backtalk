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

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.Pipeline
import com.google.android.accessibility.talkback.focusmanagement.TraversalTreeCache
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.File
import java.io.IOException
import java.util.function.BooleanSupplier

/**
 * Runs the script engine only while there is something for it to do. The native library, the
 * script thread and the work on every window change cost nothing for people who use no scripts,
 * and scripts do not run, keep timers or use the network while the screen is off or Backtalk is
 * paused. A script that is allowed to keep running while the screen is off is the exception: the
 * engine stays for it, with every other script unloaded.
 */
class LazyScriptHost(
  private val service: AccessibilityService,
  private val feedback: Pipeline.FeedbackReturner,
  private val resume: Runnable,
  private val speaking: BooleanSupplier,
  private val toucher: ItemToucher,
) : ScriptHost, ScriptStore.Listener {
  private val store = ScriptStore.get(service)
  // Outlives the engine, so that a restart still knows which activity is in front.
  private val activation = ScriptActivation(service)
  @Volatile private var manager: ScriptManager? = null
  private var paused = false
  private var screenOn = service.getSystemService(PowerManager::class.java)?.isInteractive != false
  private var unavailable = false
  private var closed = false

  private val screenReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context, intent: Intent) {
        screenOn = intent.action != Intent.ACTION_SCREEN_OFF
        activation.screenOn = screenOn
        update()
        // The engine stayed on, so its scripts have to be told which of them still run.
        manager?.onScreenChanged()
      }
    }

  init {
    activation.screenOn = screenOn
    store.addListener(this)
    val screenChanges =
      IntentFilter().apply {
        addAction(Intent.ACTION_SCREEN_ON)
        addAction(Intent.ACTION_SCREEN_OFF)
      }
    ContextCompat.registerReceiver(
      service,
      screenReceiver,
      screenChanges,
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    update()
  }

  override fun onScriptsChanged() = update()

  override fun onPausedChanged(paused: Boolean) {
    this.paused = paused
    update()
  }

  override fun toggleAll(): Boolean? {
    if (unavailable) return null
    store.allOff = !store.allOff
    update()
    return !store.allOff
  }

  override fun loadForDevelopment(fileName: String): String {
    val folder = service.getExternalFilesDir(null) ?: return "Shared storage isn't available."
    val file = File(folder, File(fileName).name)
    if (!file.isFile) return "No file ${file.path}. Push the script there first."
    return try {
      val pkg = ScriptPackage.read(file.readBytes())
      val manifest = pkg.manifest
      store.install(pkg, manifest.permissions)
      store.setEnabled(manifest.id, true)
      val left = manifest.unsupported.takeIf { it.isNotEmpty() }?.let { ", left out: $it" }.orEmpty()
      "Installed ${manifest.id} ${manifest.version} with ${manifest.rules.size} rules$left."
    } catch (e: ManifestException) {
      "Not installed. ${e.message}"
    } catch (e: IOException) {
      "Not installed. ${e.message}"
    }
  }

  override fun logForDevelopment(id: String): String =
    ScriptLog.entries(id).take(MAX_LOG_LINES).joinToString("\n") { "${it.level} ${it.message}" }
      .ifEmpty { "The log of $id is empty." }

  override fun shutdown() {
    closed = true
    store.removeListener(this)
    service.unregisterReceiver(screenReceiver)
    update()
  }

  private fun update() {
    val wanted =
      !closed &&
        !paused &&
        !unavailable &&
        !store.allOff &&
        if (screenOn) store.anyEnabled() else store.anyRunsWithScreenOff()
    val running = manager
    if (wanted && running == null) {
      start()
    } else if (!wanted && running != null) {
      manager = null
      running.shutdown()
      TraversalTreeCache.clear("scripts stopped")
    }
  }

  private fun start() {
    try {
      System.loadLibrary("backtalkquickjs")
      val scriptFeedback = ScriptFeedback(service, feedback, resume, speaking, toucher)
      manager = ScriptManager(service, scriptFeedback, activation)
    } catch (e: UnsatisfiedLinkError) {
      LogUtils.e(TAG, "Scripts are unavailable: %s", e)
      unavailable = true
    }
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent) {
    val running = manager
    if (running != null) {
      running.onAccessibilityEvent(event)
    } else if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
      activation.onWindowStateChanged(event)
    }
  }

  override fun rewriteFocusSpeech(
    node: AccessibilityNodeInfoCompat,
    speech: CharSequence,
  ): CharSequence? = manager?.rewriteFocusSpeech(node, speech)

  override fun rewriteEventSpeech(event: AccessibilityEvent, speech: CharSequence): CharSequence? =
    manager?.rewriteEventSpeech(event, speech)

  override fun rewriteScreenOnSpeech(locked: Boolean, speech: CharSequence): CharSequence? =
    manager?.rewriteScreenOnSpeech(locked, speech)

  override fun filterSpeech(speech: CharSequence): CharSequence? = manager?.filterSpeech(speech)

  override fun rule(node: AccessibilityNodeInfoCompat, aspect: RuleAspect): NodeRule? =
    manager?.rule(node, aspect)

  override fun isHidden(node: AccessibilityNodeInfoCompat): Boolean =
    manager?.isHidden(node) == true

  override fun isSilenced(node: AccessibilityNodeInfoCompat): Boolean =
    manager?.isSilenced(node) == true

  override fun currentActivity(): String? = manager?.currentActivity()

  override fun currentWindowTitle(): String? = manager?.currentWindowTitle()

  override fun onGesture(name: String, fallback: Runnable): Boolean =
    manager?.onGesture(name, fallback) == true

  override fun takesGesture(name: String): Boolean = manager?.takesGesture(name) == true

  override fun onKeys(
    modifiers: Int,
    keyCode: Int,
    withBacktalkModifier: Boolean,
    fallback: Runnable,
  ): Boolean = manager?.onKeys(modifiers, keyCode, withBacktalkModifier, fallback) == true

  override fun onVoiceCommand(command: String, fuzzyOnly: Boolean, fallback: Runnable): Boolean =
    manager?.onVoiceCommand(command, fuzzyOnly, fallback) == true

  override fun menuItems(): List<ScriptMenuItem> = manager?.menuItems().orEmpty()

  override fun addsMenuItems(): Boolean =
    !unavailable &&
      !store.allOff &&
      ScriptBindings.addMenuItems(store.all().filter { it.enabled }, store)

  override fun readingControls(): List<ScriptReadingControl> =
    manager?.readingControls().orEmpty()

  override fun allReadingControls(): List<Pair<String, String>> =
    if (unavailable || store.allOff) emptyList()
    else ScriptBindings.readingControls(store.all().filter { it.enabled }, store)

  override fun itemActions(node: AccessibilityNodeInfoCompat): List<ScriptItemAction> =
    manager?.itemActions(node).orEmpty()

  private companion object {
    const val TAG = "LazyScriptHost"
    const val MAX_LOG_LINES = 100
  }
}
