/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.yugen;

/** One call-screen look. Int fields index the tables in YugenShapes / the lists below. */
public final class YugenCallTheme {
  public static final int RING_DOTS = 0, RING_RINGS = 1, RING_WAVE = 2, RING_ORBIT = 3, RING_NONE = 4;
  public static final int BTN_CIRCLE = 0, BTN_PILL = 1, BTN_SQUIRCLE = 2, BTN_GLASS = 3, BTN_OUTLINE = 4;
  public static final int LAYOUT_CENTER = 0, LAYOUT_LEFT = 1, LAYOUT_BOTTOM = 2;
  public static final int FONT_SERIF = 0, FONT_DOT = 1, FONT_SANS = 2;

  public final String name;
  public final int bgFrom, bgTo, accent, shape, ring, btn, layout, font;

  public YugenCallTheme(String name, int bgFrom, int bgTo, int accent, int shape, int ring, int btn, int layout, int font) {
    this.name = name; this.bgFrom = bgFrom; this.bgTo = bgTo; this.accent = accent;
    this.shape = shape; this.ring = ring; this.btn = btn; this.layout = layout; this.font = font;
  }
}
