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

import static org.junit.Assert.assertEquals;

import android.graphics.Rect;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** How much a settings screen's content is padded to stay clear of the bars and the title bar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SystemBarsPaddingTest {

  private static final int WIDTH = 1080;
  private static final int HEIGHT = 2424;
  // The Pixel 10 in portrait: a 173 pixel status bar and a 63 pixel navigation bar.
  private static final Rect PORTRAIT_BARS = new Rect(0, 173, 0, 63);

  @Test
  public void edgeToEdge_padsBelowTheTitleBarAndAboveTheNavigationBar() {
    // The content fills the window, and the title bar ends 147 pixels below the status bar.
    Rect extra =
        SystemBarsPadding.overlap(
            PORTRAIT_BARS, /* titleBarBottom= */ 320, new Rect(0, 0, WIDTH, HEIGHT), WIDTH, HEIGHT);
    assertEquals(new Rect(0, 320, 0, 63), extra);
  }

  @Test
  public void contentBelowTheStatusBarOnly_padsForTheTitleBar() {
    // The content starts under the status bar, as when the system makes room for the bars but
    // not for the title bar.
    Rect extra =
        SystemBarsPadding.overlap(
            PORTRAIT_BARS,
            /* titleBarBottom= */ 320,
            new Rect(0, 173, WIDTH, HEIGHT - 63),
            WIDTH,
            HEIGHT);
    assertEquals(new Rect(0, 147, 0, 0), extra);
  }

  @Test
  public void contentAlreadyClear_addsNothing() {
    // Android 14 and earlier: the content starts below the title bar and ends above the
    // navigation bar.
    Rect extra =
        SystemBarsPadding.overlap(
            PORTRAIT_BARS,
            /* titleBarBottom= */ 320,
            new Rect(0, 320, WIDTH, HEIGHT - 63),
            WIDTH,
            HEIGHT);
    assertEquals(new Rect(0, 0, 0, 0), extra);
  }

  @Test
  public void noTitleBar_padsForTheStatusBar() {
    Rect extra =
        SystemBarsPadding.overlap(
            PORTRAIT_BARS, /* titleBarBottom= */ 0, new Rect(0, 0, WIDTH, HEIGHT), WIDTH, HEIGHT);
    assertEquals(new Rect(0, 173, 0, 63), extra);
  }

  @Test
  public void landscape_padsForTheSideNavigationBarAndCutout() {
    // Landscape, with the cutout on the left and the navigation bar on the right.
    Rect bars = new Rect(120, 70, 140, 0);
    Rect extra =
        SystemBarsPadding.overlap(
            bars, /* titleBarBottom= */ 200, new Rect(0, 0, HEIGHT, WIDTH), HEIGHT, WIDTH);
    assertEquals(new Rect(120, 200, 140, 0), extra);
  }

  @Test
  public void keyboard_padsTheBottomUpToIt() {
    Rect barsWithKeyboard = new Rect(0, 173, 0, 900);
    Rect extra =
        SystemBarsPadding.overlap(
            barsWithKeyboard,
            /* titleBarBottom= */ 320,
            new Rect(0, 0, WIDTH, HEIGHT),
            WIDTH,
            HEIGHT);
    assertEquals(new Rect(0, 320, 0, 900), extra);
  }
}
