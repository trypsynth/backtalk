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

package com.google.android.accessibility.talkback.update

import android.content.Context
import android.net.Network
import androidx.annotation.VisibleForTesting
import androidx.annotation.WorkerThread
import com.google.android.accessibility.talkback.BuildConfig
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.migration.AppIdMove
import com.google.android.accessibility.utils.FormFactorUtils
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException
import org.json.JSONObject

/** A build that is newer than the running one. */
data class UpdateInfo(
  /** The build number, which is the number of commits in the build. */
  val build: Int,
  /** Where to download the APK. */
  val downloadUrl: String,
  /**
   * What changed since the running build, newest first: the notes of the stable releases that are
   * newer than it, or the subjects of the newer commits when the release has no such notes.
   */
  val changes: List<String>,
  /** True if the build is Backtalk under its new app ID, which installs as a new app. */
  val move: Boolean = false,
)

/**
 * Checks a rolling release on GitHub for a newer build.
 *
 * Builds with the app ID fyi.quin.backtalk are on two releases. "dev" is a pre-release that holds
 * the build of the newest commit. "stable" holds a development build that the maintainer promoted,
 * and is what Backtalk checks unless the user turned on development builds. The two hold the same
 * kind of APK with the same build numbers, so a build from one updates to a newer build from the
 * other. The "latest" pre-release holds builds with the old app ID com.android.talkback, and stays
 * on the build that moves to the new app ID, so old builds always pass through it. That build
 * offers the move whenever "dev" exists.
 *
 * CI writes the release notes as a line "build: <commit count>", then one line per commit as "-
 * <7-character hash> <subject>", newest first. A release is newer only when its commit count is
 * higher, so a local build of a newer commit is never offered an older build.
 *
 * A stable release also has the notes a person wrote for it and for the releases before it, as
 * [Changelog] describes. Those are shown in place of the commits.
 */
object UpdateChecker {
  private const val TAG = "UpdateChecker"
  private const val RELEASES_URL = "https://api.github.com/repos/trypsynth/backtalk/releases/tags/"

  /** The pre-release for the old app ID com.android.talkback. */
  const val OLD_CHANNEL = "latest"

  /** The pre-release with the newest build for the app ID fyi.quin.backtalk. */
  const val NEW_CHANNEL = "dev"

  /** The release with the last build that was promoted to stable. */
  const val STABLE_CHANNEL = "stable"

  /** The phone build, which is also what builds before the watch build was published look for. */
  @VisibleForTesting const val PHONE_APK_NAME = "backtalk.apk"
  /** The watch build, so that a watch never installs the phone app. */
  @VisibleForTesting const val WATCH_APK_NAME = "backtalk-wear.apk"
  /**
   * The phone build with ML Kit's text recognition model, for phones without Google Play services,
   * so that it never updates to a build whose text recognition needs them.
   */
  @VisibleForTesting const val NO_PLAY_SERVICES_APK_NAME = "backtalk-nogms.apk"
  private const val SHORT_HASH_LENGTH = 7
  private const val MAX_CHANGES = 50
  private const val TIMEOUT_MS = 30_000

  private val BUILD_LINE = Regex("""build:\s*(\d+)""")

  /**
   * Returns the newer build, or null if this build is current. This blocks on the network.
   *
   * @throws IOException if GitHub cannot be reached or returns an error.
   * @throws JSONException if the release is not in the expected format.
   */
  @WorkerThread
  fun check(context: Context): UpdateInfo? {
    val channel =
      if (context.packageName == AppIdMove.OLD_PACKAGE) {
        checkMove(context)?.let {
          return it
        }
        OLD_CHANNEL
      } else {
        newAppChannel(developmentBuilds(context))
      }
    val json = fetchRelease(context, channel)
    if (json == null) {
      // Until the first stable release is made, there is nothing newer to offer.
      if (channel == STABLE_CHANNEL) {
        return null
      }
      throw IOException("GitHub has no $channel release")
    }
    return parseRelease(json, BuildConfig.COMMIT_COUNT, BuildConfig.COMMIT_HASH, apkName())
  }

  /** Returns the release that the new app checks. */
  @VisibleForTesting
  fun newAppChannel(developmentBuilds: Boolean): String =
    if (developmentBuilds) NEW_CHANNEL else STABLE_CHANNEL

  private fun developmentBuilds(context: Context): Boolean =
    SharedPreferencesUtils.getBooleanPref(
      SharedPreferencesUtils.getSharedPreferences(context),
      context.resources,
      R.string.pref_development_builds_key,
      R.bool.pref_development_builds_default,
    )

  /**
   * Returns the newest build under the new app ID, whatever its build number, since the new app
   * is always the way forward. Returns null if there is none yet or it cannot be read, so the old
   * app still gets updates of its own.
   */
  @WorkerThread
  private fun checkMove(context: Context): UpdateInfo? =
    try {
      fetchRelease(context, NEW_CHANNEL)?.let { parseMove(it, BuildConfig.COMMIT_HASH, apkName()) }
    } catch (e: Exception) {
      LogUtils.w(TAG, "Cannot check for the new app: %s", e)
      null
    }

  /** Returns the release with the [tag] as JSON, or null if GitHub has no such release. */
  @WorkerThread
  private fun fetchRelease(context: Context, tag: String): String? {
    val connection = openConnection(context, RELEASES_URL + tag)
    try {
      connection.setRequestProperty("Accept", "application/vnd.github+json")
      val code = connection.responseCode
      if (code == HttpURLConnection.HTTP_NOT_FOUND) {
        return null
      }
      if (code != HttpURLConnection.HTTP_OK) {
        throw IOException("GitHub returned HTTP $code")
      }
      return connection.inputStream.bufferedReader().use { it.readText() }
    } finally {
      connection.disconnect()
    }
  }

  /** Parses a release under the new app ID as a move, which is offered whatever its build. */
  @VisibleForTesting
  fun parseMove(
    json: String,
    currentHash: String,
    apkName: String = PHONE_APK_NAME,
  ): UpdateInfo? = parseRelease(json, currentBuild = 0, currentHash, apkName)?.copy(move = true)

  /**
   * Opens a connection with the timeouts and user agent that GitHub requests should use. The
   * connection goes over [network] if there is one, and over the default network otherwise. Only
   * this connection uses [network], including its name lookups and redirects.
   */
  fun openConnection(context: Context, url: String, network: Network? = null): HttpURLConnection {
    val target = URL(url)
    val connection =
      (network?.openConnection(target) ?: target.openConnection()) as HttpURLConnection
    connection.connectTimeout = TIMEOUT_MS
    connection.readTimeout = TIMEOUT_MS
    connection.setRequestProperty("User-Agent", "Backtalk/${versionName(context)}")
    return connection
  }

  private fun apkName(): String =
    when {
      FormFactorUtils.isAndroidWear() -> WATCH_APK_NAME
      BuildConfig.BUNDLED_OCR -> NO_PLAY_SERVICES_APK_NAME
      else -> PHONE_APK_NAME
    }

  @VisibleForTesting
  fun parseRelease(
    json: String,
    currentBuild: Int,
    currentHash: String,
    apkName: String = PHONE_APK_NAME,
  ): UpdateInfo? {
    val release = JSONObject(json)
    val lines = release.optString("body").lines().map { it.trim() }
    val build =
      lines.firstNotNullOfOrNull { BUILD_LINE.matchEntire(it)?.groupValues?.get(1)?.toIntOrNull() }
        ?: throw JSONException("The release has no build number")
    if (build <= currentBuild) {
      return null
    }

    val assets = release.getJSONArray("assets")
    val downloadUrl =
      (0 until assets.length())
        .map { assets.getJSONObject(it) }
        .firstOrNull { it.optString("name") == apkName }
        ?.getString("browser_download_url")
        ?: throw JSONException("The release has no $apkName")

    val notes =
      Changelog.ofRelease(release.optString("body"))
        .filter { (it.build ?: 0) > currentBuild }
        .flatMap { it.notes }
    if (notes.isNotEmpty()) {
      return UpdateInfo(build, downloadUrl, notes)
    }

    val commits = lines.filter { it.startsWith("- ") }.map { it.removePrefix("- ") }
    val shortHash = currentHash.take(SHORT_HASH_LENGTH)
    val currentIndex =
      if (shortHash.length == SHORT_HASH_LENGTH) {
        commits.indexOfFirst { it.substringBefore(' ') == shortHash }
      } else {
        -1
      }
    val newCommits =
      if (currentIndex >= 0) {
        commits.subList(0, currentIndex)
      } else {
        commits.take((build - currentBuild).coerceAtMost(MAX_CHANGES))
      }
    return UpdateInfo(build, downloadUrl, newCommits.map { it.substringAfter(' ') })
  }

  private fun versionName(context: Context): String =
    try {
      context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
    } catch (e: Exception) {
      ""
    }
}
