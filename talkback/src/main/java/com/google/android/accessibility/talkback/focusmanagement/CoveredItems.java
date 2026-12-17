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

package com.google.android.accessibility.talkback.focusmanagement;

import static com.google.android.accessibility.utils.AccessibilityNodeInfoUtils.FILTER_AUTO_SCROLL;
import static com.google.android.accessibility.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD;
import static com.google.android.accessibility.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;
import com.google.android.accessibility.talkback.focusmanagement.action.NavigationAction;
import com.google.android.accessibility.utils.AccessibilityNodeInfoUtils;
import com.google.android.accessibility.utils.BuildVersionUtils;
import com.google.android.accessibility.utils.Filter;
import com.google.android.accessibility.utils.FocusFinder;
import com.google.android.accessibility.utils.Performance.EventId;
import com.google.android.accessibility.utils.Role;
import com.google.android.accessibility.utils.WebInterfaceUtils;
import com.google.android.accessibility.utils.WindowUtils;
import com.google.android.accessibility.utils.traversal.TraversalStrategy;
import com.google.android.accessibility.utils.traversal.TraversalStrategyUtils;
import com.google.android.libraries.accessibility.utils.log.LogUtils;

/**
 * Finds list items that a view of the app covers, which a swipe would pass. Compose leaves out of
 * the tree what a view drawn over a list covers, such as the compose bar of Google Messages: a
 * covered item has no children, or is not in the tree at all. Showing the covered item doesn't
 * scroll, as it is within the list's bounds. Showing the item after it, which is cut off at the
 * list's edge, scrolls the list, and that brings the covered item partly out from under the bar.
 */
final class CoveredItems {
  private static final String TAG = "CoveredItems";

  /** How often a search runs again while the list moves. */
  private static final long CHECK_MS = 32;

  /** Most searches after the target is shown, about 600 ms. */
  private static final int CHECKS = 18;

  /**
   * Smallest gap between the pivot's item and the target's item, in dp, that is taken for a
   * covered item. A one-line message of Google Messages is 44 dp.
   */
  private static final int MIN_GAP_DP = 32;

  /** Most layers between a list and the node of one of its items that takes focus. */
  private static final int MAX_ITEM_DEPTH = 3;

  /** What the navigation does for this class. */
  interface Host {
    boolean showOnScreen(AccessibilityNodeInfoCompat node, EventId eventId);

    void focus(AccessibilityNodeInfoCompat node, NavigationAction navigationAction, EventId eventId);

    /** Runs the navigation again, from the focused item. */
    void navigate(NavigationAction navigationAction, EventId eventId);

    /** The wait for the list has ended, so the swipes that waited can go ahead. */
    void ended();
  }

  /**
   * A swipe whose target was shown: the focus at that time, and the nodes the swipe went from and
   * to.
   */
  private record Reveal(
      @Nullable AccessibilityNodeInfoCompat focusBefore,
      AccessibilityNodeInfoCompat list,
      AccessibilityNodeInfoCompat pivot,
      AccessibilityNodeInfoCompat pivotItem,
      AccessibilityNodeInfoCompat target,
      AccessibilityNodeInfoCompat targetItem,
      NavigationAction navigationAction,
      EventId eventId) {}

  private final AccessibilityService service;
  private final FocusFinder focusFinder;
  private final AccessibilityFocusMonitor accessibilityFocusMonitor;
  private final Host host;
  private final Handler handler = new Handler(Looper.getMainLooper());

  private @Nullable Reveal reveal;

  // The target item last shown without a covered item coming on screen, and its bounds then, so
  // that the next swipe from the same place doesn't wait for it again.
  private @Nullable AccessibilityNodeInfoCompat leftTarget;
  private final Rect leftBounds = new Rect();

  CoveredItems(
      AccessibilityService service,
      FocusFinder focusFinder,
      AccessibilityFocusMonitor accessibilityFocusMonitor,
      Host host) {
    this.service = service;
    this.focusFinder = focusFinder;
    this.accessibilityFocusMonitor = accessibilityFocusMonitor;
    this.host = host;
  }

  /** Whether a swipe waits for the list to show a covered item. */
  boolean isWaiting() {
    return reveal != null;
  }

  /**
   * Shows {@code target} on screen before it is focused when it is cut off at the far edge of its
   * list and a gap between it and the pivot's item hides an item, see {@link #hidesItemBetween}.
   * Then focuses the item that comes on screen in the gap, or else {@code target}. Returns whether
   * it showed the target, which leaves the focus to this class.
   */
  boolean showTargetFirst(
      AccessibilityNodeInfoCompat pivot,
      AccessibilityNodeInfoCompat target,
      NavigationAction navigationAction,
      int logicalDirection,
      EventId eventId) {
    if (!navigationAction.shouldScroll
        || navigationAction.actionType != NavigationAction.DIRECTIONAL_NAVIGATION
        || navigationAction.targetType != NavigationTarget.TARGET_DEFAULT
        || (logicalDirection != SEARCH_FOCUS_FORWARD && logicalDirection != SEARCH_FOCUS_BACKWARD)
        || pivot.getWindowId() != target.getWindowId()
        || WebInterfaceUtils.supportsWebActions(target)) {
      return false;
    }
    AccessibilityNodeInfoCompat list =
        AccessibilityNodeInfoUtils.getMatchingAncestor(target, FILTER_AUTO_SCROLL);
    if (list == null || !isItemList(list)) {
      return false;
    }
    @Nullable AccessibilityNodeInfoCompat targetItem = itemOf(target, list);
    @Nullable AccessibilityNodeInfoCompat pivotItem = itemOf(pivot, list);
    if (targetItem == null || pivotItem == null || targetItem.equals(pivotItem)) {
      return false;
    }
    Rect targetBounds = AccessibilityNodeInfoUtils.getNodeBoundsInScreen(targetItem);
    int minGap = Math.round(MIN_GAP_DP * service.getResources().getDisplayMetrics().density);
    if (!hidesItemBetween(
        AccessibilityNodeInfoUtils.getNodeBoundsInScreen(pivotItem),
        targetBounds,
        AccessibilityNodeInfoUtils.getNodeBoundsInScreen(list),
        logicalDirection == SEARCH_FOCUS_FORWARD,
        minGap)) {
      return false;
    }
    if (targetItem.equals(leftTarget) && targetBounds.equals(leftBounds)) {
      return false;
    }
    if (!host.showOnScreen(target, eventId)) {
      return false;
    }
    LogUtils.d(TAG, "Showing the target first: an item before it may be covered.");
    Reveal started =
        new Reveal(
            accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false),
            list,
            pivot,
            pivotItem,
            target,
            targetItem,
            navigationAction,
            eventId);
    reveal = started;
    handler.postDelayed(() -> check(started, targetBounds, false, CHECKS), CHECK_MS);
    return true;
  }

  /**
   * Focuses the next item after the pivot of {@code started} once one comes on screen between the
   * pivot's item and the target's, searching again every {@link #CHECK_MS} while the list moves;
   * else, once the target stops or after {@code checksLeft} more searches, focuses the target.
   * {@code lastBounds} are the target item's bounds at the last search, and {@code moved} whether
   * they have changed since it was shown. Gives up if the focus moved meanwhile.
   */
  private void check(Reveal started, Rect lastBounds, boolean moved, int checksLeft) {
    if (reveal != started) {
      return;
    }
    AccessibilityNodeInfoCompat focus =
        accessibilityFocusMonitor.getAccessibilityFocus(/* useInputFocusIfEmpty= */ false);
    if (focus != null && !focus.equals(started.focusBefore())) {
      LogUtils.d(TAG, "Focus moved elsewhere while the target was shown.");
      end();
      return;
    }
    if (BuildVersionUtils.isAtLeastU()) {
      // Items left out while they were covered are read from the app.
      service.clearCachedSubtree(started.list().unwrap());
    }
    Rect targetBounds = new Rect();
    if (started.list().refresh()
        && started.pivotItem().refresh()
        && started.targetItem().refresh()) {
      @Nullable AccessibilityNodeInfoCompat between = nextItemBetween(started);
      if (between != null) {
        LogUtils.d(TAG, "Covered item came on screen; focusing it.");
        reveal = null;
        host.focus(between, started.navigationAction(), started.eventId());
        end();
        return;
      }
      started.targetItem().getBoundsInScreen(targetBounds);
      boolean movedNow = !targetBounds.equals(lastBounds);
      // The list may start moving a frame or two after the action, and stops when it is done.
      boolean waitMore = movedNow || (!moved && checksLeft > CHECKS - 3);
      if (waitMore && checksLeft > 0) {
        handler.postDelayed(
            () -> check(started, targetBounds, moved || movedNow, checksLeft - 1), CHECK_MS);
        return;
      }
    }
    LogUtils.d(TAG, "No covered item came on screen; focusing the target.");
    leftTarget = started.targetItem();
    leftBounds.set(targetBounds);
    reveal = null;
    AccessibilityNodeInfoCompat target = started.target();
    if (target.refresh() && AccessibilityNodeInfoUtils.isVisible(target)) {
      host.focus(target, started.navigationAction(), started.eventId());
    } else {
      host.navigate(started.navigationAction(), started.eventId());
    }
    end();
  }

  private void end() {
    reveal = null;
    host.ended();
  }

  /**
   * The node that a search of the list of {@code started} finds after its pivot, if it is in an
   * item between the pivot's item and the target's, or else null.
   */
  private @Nullable AccessibilityNodeInfoCompat nextItemBetween(Reveal started) {
    int searchDirection = started.navigationAction().searchDirection;
    TraversalStrategy strategy =
        TraversalStrategyUtils.getTraversalStrategy(started.list(), focusFinder, searchDirection);
    Filter<AccessibilityNodeInfoCompat> filter =
        NavigationTarget.createNodeFilter(
            started.navigationAction().targetType, strategy.getSpeakingNodesCache());
    @Nullable
    AccessibilityNodeInfoCompat next =
        TraversalStrategyUtils.searchFocus(strategy, started.pivot(), searchDirection, filter);
    if (next == null || next.equals(started.target())) {
      return null;
    }
    @Nullable AccessibilityNodeInfoCompat item = itemOf(next, started.list());
    if (item == null || item.equals(started.pivotItem()) || item.equals(started.targetItem())) {
      return null;
    }
    boolean forward =
        TraversalStrategyUtils.getLogicalDirection(
                searchDirection, WindowUtils.isScreenLayoutRTL(service))
            == SEARCH_FOCUS_FORWARD;
    return liesBetween(
            AccessibilityNodeInfoUtils.getNodeBoundsInScreen(item),
            AccessibilityNodeInfoUtils.getNodeBoundsInScreen(started.pivotItem()),
            AccessibilityNodeInfoUtils.getNodeBoundsInScreen(started.targetItem()),
            forward)
        ? next
        : null;
  }

  /** Whether {@code list} is a list or grid of items, which creates only the items on screen. */
  private static boolean isItemList(AccessibilityNodeInfoCompat list) {
    int role = Role.getRole(list);
    return list.getCollectionInfo() != null || role == Role.ROLE_LIST || role == Role.ROLE_GRID;
  }

  /** Returns the item of {@code list} that holds {@code node}, or null if it isn't near one. */
  private static @Nullable AccessibilityNodeInfoCompat itemOf(
      AccessibilityNodeInfoCompat node, AccessibilityNodeInfoCompat list) {
    AccessibilityNodeInfoCompat item = node;
    AccessibilityNodeInfoCompat parent = node.getParent();
    for (int depth = 0; parent != null && !parent.equals(list); depth++) {
      if (depth >= MAX_ITEM_DEPTH) {
        return null;
      }
      item = parent;
      parent = parent.getParent();
    }
    return parent == null ? null : item;
  }

  /**
   * Whether a target item with {@code target} bounds, which comes after a pivot item with {@code
   * pivot} bounds going {@code forward}, or before it going back, is cut off at the far edge of a
   * list with {@code list} bounds, with a gap of at least {@code minGap} between the two items.
   */
  @VisibleForTesting
  static boolean hidesItemBetween(Rect pivot, Rect target, Rect list, boolean forward, int minGap) {
    if (pivot.isEmpty() || target.isEmpty() || list.isEmpty()) {
      return false;
    }
    return forward
        ? target.top - pivot.bottom >= minGap && target.bottom >= list.bottom
        : pivot.top - target.bottom >= minGap && target.top <= list.top;
  }

  /**
   * Whether an item with {@code bounds} lies between a pivot item with {@code pivot} bounds and a
   * target item with {@code target} bounds, which comes below the pivot going {@code forward} and
   * above it going back.
   */
  @VisibleForTesting
  static boolean liesBetween(Rect bounds, Rect pivot, Rect target, boolean forward) {
    Rect upper = forward ? pivot : target;
    Rect lower = forward ? target : pivot;
    return !bounds.isEmpty()
        && !upper.isEmpty()
        && !lower.isEmpty()
        && lower.top >= upper.centerY()
        && bounds.top >= upper.centerY()
        && bounds.bottom <= lower.centerY();
  }
}
