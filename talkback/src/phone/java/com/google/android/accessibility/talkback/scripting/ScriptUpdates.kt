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

import android.content.Context
import java.io.IOException

/** Where an installed script came from: a source's address and the file in it. */
data class ScriptOrigin(val source: String, val file: String)

/** Finds the newest copy of an installed script in the user's script sources. */
object ScriptUpdates {
  class Found(val pkg: ScriptPackage, val origin: ScriptOrigin)

  /**
   * Which of a source's [scripts] is the script with the id [id]: the [file] it was installed
   * from, or else the file named after the id, as scripts in a source usually are.
   */
  fun pick(scripts: List<SourceScript>, id: String, file: String?): SourceScript? =
    scripts.firstOrNull { it.file == file }
      ?: scripts.firstOrNull { it.file.substringBeforeLast('.').equals(id, ignoreCase = true) }

  /**
   * Downloads the copy of the script [id] that a source has: the source it was installed from,
   * and then each of the user's sources in turn. Null if none has it. This blocks on the network,
   * and throws [IOException] with the reason when a source that should have the script can't be
   * read.
   */
  @Throws(IOException::class)
  fun find(context: Context, id: String, origin: ScriptOrigin?): Found? {
    val sources = ScriptSources.all(context)
    val first = origin?.let { ScriptSource.parse(it.source) }
    var failure: IOException? = null
    for (source in (listOfNotNull(first) + sources).distinctBy { it.address }) {
      val script =
        try {
          pick(ScriptSources.list(source), id, origin?.file.takeIf { source == first })
        } catch (e: IOException) {
          // Another source may still have the script.
          failure = failure ?: e
          null
        } ?: continue
      val pkg = ScriptPackage.read(ScriptSources.download(script))
      // A file can be named after another script's id.
      if (pkg.manifest.id == id) return Found(pkg, ScriptOrigin(source.address, script.file))
    }
    failure?.let { throw it }
    return null
  }
}
