/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.incallui;

import com.android.dialer.R;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.TextView;
import com.android.dialer.widget.DotMatrixView;
import com.android.dialer.yugen.YugenCallTheme;
import com.android.dialer.yugen.YugenCallThemes;
import com.android.dialer.yugen.YugenMotion;
import com.android.dialer.yugen.YugenShapes;
import com.android.incallui.call.CallList;
import java.lang.ref.WeakReference;

/**
 * Re-skins the stock in-call views (background, avatar shape, ring, name, buttons) with the theme
 * the user picked for the current screen type. Runs from a layout listener, so every change is
 * guarded by a tag and only applied once per view/theme.
 */
public final class YugenCallThemeApplier {

  private static boolean busy;
  private static WeakReference<Activity> installedOn;

  private YugenCallThemeApplier() {}

  public static void install(Activity activity) {
    if (installedOn != null && installedOn.get() == activity) {
      apply(activity);
      return;
    }
    installedOn = new WeakReference<>(activity);
    activity.getWindow().getDecorView().getViewTreeObserver()
        .addOnGlobalLayoutListener(() -> apply(activity));
    apply(activity);
  }

  private static int currentScreen(CallList calls) {
    if (calls.getIncomingCall() != null) {
      return YugenCallThemes.INCOMING;
    }
    if (calls.getOutgoingCall() != null || calls.getPendingOutgoingCall() != null) {
      return YugenCallThemes.CALLING;
    }
    return YugenCallThemes.ONCALL;
  }

  private static void apply(Activity a) {
    if (busy) {
      return;
    }
    CallList calls = InCallPresenter.getInstance().getCallList();
    if (calls == null) {
      return;
    }
    busy = true;
    try {
      int screen = currentScreen(calls);
      YugenCallTheme t = YugenCallThemes.get(a, screen);
      String key = screen + ":" + t.name;

      View content = a.findViewById(android.R.id.content);
      if (content != null && !key.equals(content.getTag(R.id.yugen_themed))) {
        GradientDrawable bg =
            new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {t.bgTo, t.bgFrom});
        bg.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        bg.setGradientRadius(content.getResources().getDisplayMetrics().heightPixels * 0.8f);
        bg.setGradientCenter(0.5f, 0.3f);
        content.setBackground(bg);
        content.setTag(R.id.yugen_themed, key);
      }

      View avatar = byName(a, "contactgrid_avatar");
      if (avatar != null && !key.equals(avatar.getTag(R.id.yugen_themed))) {
        final int shape = t.shape;
        avatar.setOutlineProvider(
            new ViewOutlineProvider() {
              @Override
              public void getOutline(View v, Outline o) {
                o.setPath(YugenShapes.path(shape, v.getWidth(), v.getHeight()));
              }
            });
        avatar.setClipToOutline(true);
        avatar.invalidateOutline();
        if (avatar.getTag(R.id.yugen_themed) == null) {
          YugenMotion.popIn(avatar);
        }
        avatar.setTag(R.id.yugen_themed, key);
      }

      View ring = byName(a, "yugen_dot_ring");
      if (ring instanceof DotMatrixView && !key.equals(ring.getTag(R.id.yugen_themed))) {
        ((DotMatrixView) ring).setStyle(t.ring, t.accent);
        ring.setTag(R.id.yugen_themed, key);
      }

      View name = byName(a, "contactgrid_contact_name");
      if (name instanceof TextView && !key.equals(name.getTag(R.id.yugen_themed))) {
        TextView tv = (TextView) name;
        tv.setTypeface(
            t.font == YugenCallTheme.FONT_SERIF ? Typeface.SERIF
                : t.font == YugenCallTheme.FONT_DOT ? Typeface.MONOSPACE : Typeface.SANS_SERIF);
        tv.setGravity(
            t.layout == YugenCallTheme.LAYOUT_LEFT ? Gravity.START : Gravity.CENTER_HORIZONTAL);
        tv.setTextSize(t.layout == YugenCallTheme.LAYOUT_LEFT ? 34f : 28f);
        tv.setTag(R.id.yugen_themed, key);
      }

      View end = byName(a, "incall_end_call");
      if (end != null && !key.equals(end.getTag(R.id.yugen_themed))) {
        end.setBackgroundTintList(ColorStateList.valueOf(0xFFDB1A22));
        YugenMotion.pressable(end);
        end.setTag(R.id.yugen_themed, key);
      }

      styleButtons(a.getWindow().getDecorView(), t, key);
    } finally {
      busy = false;
    }
  }

  private static void styleButtons(View v, YugenCallTheme t, String key) {
    if (v.getClass().getSimpleName().equals("CheckableLabeledButton")) {
      if (!key.equals(v.getTag(R.id.yugen_themed))) {
        v.setBackground(buttonBackground(t, v.getResources().getDisplayMetrics().density));
        YugenMotion.pressable(v);
        v.setTag(R.id.yugen_themed, key);
      }
      return;
    }
    if (v instanceof ViewGroup) {
      ViewGroup g = (ViewGroup) v;
      for (int i = 0; i < g.getChildCount(); i++) {
        styleButtons(g.getChildAt(i), t, key);
      }
    }
  }

  private static StateListDrawable buttonBackground(YugenCallTheme t, float d) {
    StateListDrawable s = new StateListDrawable();
    s.addState(new int[] {android.R.attr.state_checked}, shape(t, 0xFFFFFFFF, 0, d, true));
    s.addState(new int[] {}, shape(t, 0x33FFFFFF, 0x66FFFFFF, d, false));
    return s;
  }

  private static GradientDrawable shape(YugenCallTheme t, int fill, int stroke, float d, boolean checked) {
    GradientDrawable g = new GradientDrawable();
    float radius;
    switch (t.btn) {
      case YugenCallTheme.BTN_PILL: radius = 60 * d; break;
      case YugenCallTheme.BTN_SQUIRCLE: radius = 24 * d; break;
      case YugenCallTheme.BTN_GLASS: radius = 36 * d; break;
      case YugenCallTheme.BTN_OUTLINE: radius = 36 * d; break;
      default: radius = 999 * d;
    }
    g.setCornerRadius(radius);
    if (t.btn == YugenCallTheme.BTN_OUTLINE && !checked) {
      g.setColor(0x00000000);
      g.setStroke((int) (1.5f * d), t.accent);
    } else if (t.btn == YugenCallTheme.BTN_GLASS && !checked) {
      g.setColor(0x26FFFFFF);
      g.setStroke((int) d, 0x40FFFFFF);
    } else {
      g.setColor(checked ? 0xFFFFFFFF : (t.btn == YugenCallTheme.BTN_CIRCLE ? 0x33FFFFFF : fill));
      if (stroke != 0 && !checked) {
        g.setStroke((int) d, 0x00000000);
      }
    }
    return g;
  }

  private static View byName(Activity a, String idName) {
    int id = a.getResources().getIdentifier(idName, "id", a.getPackageName());
    return id == 0 ? null : a.findViewById(id);
  }
}
