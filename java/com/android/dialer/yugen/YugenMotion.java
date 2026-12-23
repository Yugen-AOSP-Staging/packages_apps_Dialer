/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.yugen;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.widget.ScrollView;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/** Small shared animation helpers so every Yugen screen feels the same. */
public final class YugenMotion {
  private YugenMotion() {}

  /** Children slide up and fade in one after another. */
  public static void cascade(ViewGroup root) {
    float dy = 24f * root.getResources().getDisplayMetrics().density;
    for (int i = 0; i < root.getChildCount(); i++) {
      View c = root.getChildAt(i);
      c.setAlpha(0f);
      c.setTranslationY(dy);
      c.animate()
          .alpha(1f)
          .translationY(0f)
          .setStartDelay(60L + 45L * i)
          .setDuration(380)
          .setInterpolator(new DecelerateInterpolator(2f))
          .start();
    }
  }

  /** Finds the main scrolling column of an activity and cascades it in. */
  public static void cascadeContent(Activity a) {
    View v = ((ViewGroup) a.findViewById(android.R.id.content)).getChildAt(0);
    while (v instanceof ViewGroup) {
      ViewGroup g = (ViewGroup) v;
      if (g instanceof ScrollView && g.getChildCount() > 0) {
        v = g.getChildAt(0);
      } else if (g.getChildCount() > 0 && g.getChildAt(0) instanceof ScrollView) {
        v = g.getChildAt(0);
      } else {
        cascade(g);
        return;
      }
    }
  }

  /** Scale-down on press, springy release. Does not consume the touch. */
  @SuppressLint("ClickableViewAccessibility")
  public static void pressable(View v) {
    v.setOnTouchListener(
        (view, e) -> {
          switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
              view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
              break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
              view.animate().scaleX(1f).scaleY(1f).setDuration(260)
                  .setInterpolator(new OvershootInterpolator(2.2f)).start();
              break;
            default:
          }
          return false;
        });
  }

  /** Pop-in used when a themed avatar first appears. */
  public static void popIn(View v) {
    v.setScaleX(0.82f);
    v.setScaleY(0.82f);
    v.setAlpha(0f);
    v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(420)
        .setInterpolator(new OvershootInterpolator(1.6f)).start();
  }
}
