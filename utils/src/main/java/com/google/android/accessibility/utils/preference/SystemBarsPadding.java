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

package com.google.android.accessibility.utils.preference;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.accessibility.utils.FeatureSupport;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Keeps a screen's content out from under the title bar, the status and navigation bars, the
 * display cutout and the keyboard.
 *
 * <p>From Android 15, apps that target it are drawn edge to edge: the window fills the whole
 * screen, and the app has to keep its own content clear of the system bars. Backtalk's settings
 * screens didn't, so on a phone their first item could sit under the title bar. The screen reader
 * then skips it as hidden, and it can't be scrolled into view because the list is already at the
 * top. On the braille display screen that item is the "Use braille display" switch.
 *
 * <p>Rather than assume how the title bar and the bars are laid out, which differs between Android
 * versions and between the AppCompat and platform title bars, this measures where they actually
 * are after each layout and pads the content by however much they overlap it. Where nothing
 * overlaps, as on Android 14 and earlier, the padding stays as it was.
 */
public final class SystemBarsPadding {

  private static final int BARS =
      WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout();

  private final View content;
  private final @Nullable View titleBar;
  private final int baseLeft;
  private final int baseTop;
  private final int baseRight;
  private final int baseBottom;
  private final int[] location = new int[2];

  private SystemBarsPadding(View content, @Nullable View titleBar) {
    this.content = content;
    this.titleBar = titleBar;
    baseLeft = content.getPaddingLeft();
    baseTop = content.getPaddingTop();
    baseRight = content.getPaddingRight();
    baseBottom = content.getPaddingBottom();
  }

  /**
   * Pads the activity's content view so nothing in it is drawn under the title bar or the system
   * bars. Call it once the content view is set, such as from {@code onPostCreate}. Watches are left
   * alone, since their layouts already handle the round screen.
   */
  public static void apply(Activity activity) {
    if (FeatureSupport.isWatch(activity)) {
      return;
    }
    View content = activity.findViewById(android.R.id.content);
    if (content == null) {
      return;
    }
    SystemBarsPadding padding = new SystemBarsPadding(content, findTitleBar(activity));

    // This view pads for the insets itself, so the layouts inside it don't apply them a second
    // time, for example the settings layout that has fitsSystemWindows.
    ViewCompat.setOnApplyWindowInsetsListener(
        content,
        (view, insets) -> {
          view.post(padding::update);
          return WindowInsetsCompat.CONSUMED;
        });
    View.OnLayoutChangeListener onLayout =
        (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> padding.update();
    content.addOnLayoutChangeListener(onLayout);
    if (padding.titleBar != null) {
      padding.titleBar.addOnLayoutChangeListener(onLayout);
    }
    ViewCompat.requestApplyInsets(content);
  }

  /** Finds the AppCompat title bar, or else the platform one. */
  @SuppressLint("DiscouragedApi") // The platform title bar's ID isn't public.
  private static @Nullable View findTitleBar(Activity activity) {
    View titleBar = activity.findViewById(androidx.appcompat.R.id.action_bar_container);
    if (titleBar != null) {
      return titleBar;
    }
    int platformId = Resources.getSystem().getIdentifier("action_bar_container", "id", "android");
    return platformId == 0 ? null : activity.findViewById(platformId);
  }

  private void update() {
    WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(content);
    View root = content.getRootView();
    if (insets == null || root == null || !content.isAttachedToWindow()) {
      return;
    }
    // Before Android 15 the system makes room for the keyboard itself, by resizing or panning the
    // window, so the keyboard only counts when the app is drawn edge to edge.
    int types =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM
            ? BARS | WindowInsetsCompat.Type.ime()
            : BARS;
    Insets bars = insets.getInsets(types);

    content.getLocationInWindow(location);
    Rect contentBounds =
        new Rect(
            location[0],
            location[1],
            location[0] + content.getWidth(),
            location[1] + content.getHeight());

    int titleBarBottom = 0;
    if (titleBar != null && titleBar.getVisibility() == View.VISIBLE && titleBar.getHeight() > 0) {
      titleBar.getLocationInWindow(location);
      titleBarBottom = location[1] + titleBar.getHeight();
    }

    Rect extra =
        overlap(
            new Rect(bars.left, bars.top, bars.right, bars.bottom),
            titleBarBottom,
            contentBounds,
            root.getWidth(),
            root.getHeight());
    int left = baseLeft + extra.left;
    int top = baseTop + extra.top;
    int right = baseRight + extra.right;
    int bottom = baseBottom + extra.bottom;

    // Padding doesn't move or resize the content view itself, so this settles after one pass.
    if (left != content.getPaddingLeft()
        || top != content.getPaddingTop()
        || right != content.getPaddingRight()
        || bottom != content.getPaddingBottom()) {
      content.setPadding(left, top, right, bottom);
    }
  }

  /**
   * How far the bars and the title bar reach into the content on each side, in pixels, all in
   * window coordinates.
   *
   * @param bars the thickness of the system bars, cutout and keyboard on each side of the window
   * @param titleBarBottom where the title bar ends, or 0 if there's no title bar
   * @param content where the content view is
   */
  static Rect overlap(Rect bars, int titleBarBottom, Rect content, int windowWidth, int windowHeight) {
    int topEdge = Math.max(bars.top, titleBarBottom);
    return new Rect(
        Math.max(0, bars.left - content.left),
        Math.max(0, topEdge - content.top),
        Math.max(0, content.right - (windowWidth - bars.right)),
        Math.max(0, content.bottom - (windowHeight - bars.bottom)));
  }
}
