/* Copyright (C) 2026 Yugen AOSP. Apache-2.0. Generated: 21 themes for each call screen. */
package com.android.dialer.yugen;

import android.content.Context;
import android.content.SharedPreferences;

public final class YugenCallThemes {
  public static final int INCOMING = 0;
  public static final int ONCALL = 1;
  public static final int CALLING = 2;
  public static final String[] SCREEN_TITLES = {"Incoming call", "On call", "Calling"};

  private static final String PREFS = "yugen_call_themes";

  private static final YugenCallTheme[][] ALL = {
    { // incoming
      new YugenCallTheme("Void Circle", 0xFF000000, 0xFF0B0B0D, 0xFFFFFFFF, 0, 0, 0, 0, 0),
      new YugenCallTheme("Ocean Flower", 0xFF02101A, 0xFF0B5A80, 0xFF5AD2FF, 5, 2, 1, 1, 1),
      new YugenCallTheme("Mono Diamond", 0xFF0D0D0D, 0xFF303030, 0xFFE8E8E8, 10, 4, 2, 2, 2),
      new YugenCallTheme("Rose Clover", 0xFF1A0810, 0xFF6A1C38, 0xFFFF7A9A, 3, 1, 3, 0, 0),
      new YugenCallTheme("Aurora Puffy", 0xFF06161F, 0xFF3A1F5D, 0xFF7CF5D4, 8, 3, 4, 1, 1),
      new YugenCallTheme("Forest Squircle", 0xFF04110A, 0xFF1E5A34, 0xFF8DFFA8, 1, 0, 0, 2, 2),
      new YugenCallTheme("Sand Heart", 0xFF18130C, 0xFF5A4626, 0xFFFFD58A, 6, 2, 1, 0, 0),
      new YugenCallTheme("Steel Pixel", 0xFF080C10, 0xFF2A3948, 0xFF9AB8D8, 11, 4, 2, 1, 1),
      new YugenCallTheme("Ember Burst", 0xFF220A05, 0xFF8A2E10, 0xFFFF9A5A, 4, 1, 3, 2, 2),
      new YugenCallTheme("Dusk Ghost", 0xFF150C2A, 0xFF7A2A6A, 0xFFFF8AD0, 9, 3, 4, 0, 0),
      new YugenCallTheme("Neon Cookie", 0xFF04020C, 0xFF2A0F5A, 0xFFB06CFF, 2, 0, 0, 1, 1),
      new YugenCallTheme("Void Hexagon", 0xFF000000, 0xFF0B0B0D, 0xFFFFFFFF, 7, 2, 1, 2, 2),
      new YugenCallTheme("Ocean Circle", 0xFF02101A, 0xFF0B5A80, 0xFF5AD2FF, 0, 4, 2, 0, 0),
      new YugenCallTheme("Mono Flower", 0xFF0D0D0D, 0xFF303030, 0xFFE8E8E8, 5, 1, 3, 1, 1),
      new YugenCallTheme("Rose Diamond", 0xFF1A0810, 0xFF6A1C38, 0xFFFF7A9A, 10, 3, 4, 2, 2),
      new YugenCallTheme("Aurora Clover", 0xFF06161F, 0xFF3A1F5D, 0xFF7CF5D4, 3, 0, 0, 0, 0),
      new YugenCallTheme("Forest Puffy", 0xFF04110A, 0xFF1E5A34, 0xFF8DFFA8, 8, 2, 1, 1, 1),
      new YugenCallTheme("Sand Squircle", 0xFF18130C, 0xFF5A4626, 0xFFFFD58A, 1, 4, 2, 2, 2),
      new YugenCallTheme("Steel Heart", 0xFF080C10, 0xFF2A3948, 0xFF9AB8D8, 6, 1, 3, 0, 0),
      new YugenCallTheme("Ember Pixel", 0xFF220A05, 0xFF8A2E10, 0xFFFF9A5A, 11, 3, 4, 1, 1),
      new YugenCallTheme("Dusk Burst", 0xFF150C2A, 0xFF7A2A6A, 0xFFFF8AD0, 4, 0, 0, 2, 2)
    },
    { // on call
      new YugenCallTheme("Aurora Squircle", 0xFF06161F, 0xFF3A1F5D, 0xFF7CF5D4, 1, 1, 2, 1, 1),
      new YugenCallTheme("Forest Heart", 0xFF04110A, 0xFF1E5A34, 0xFF8DFFA8, 6, 3, 3, 2, 2),
      new YugenCallTheme("Sand Pixel", 0xFF18130C, 0xFF5A4626, 0xFFFFD58A, 11, 0, 4, 0, 0),
      new YugenCallTheme("Steel Burst", 0xFF080C10, 0xFF2A3948, 0xFF9AB8D8, 4, 2, 0, 1, 1),
      new YugenCallTheme("Ember Ghost", 0xFF220A05, 0xFF8A2E10, 0xFFFF9A5A, 9, 4, 1, 2, 2),
      new YugenCallTheme("Dusk Cookie", 0xFF150C2A, 0xFF7A2A6A, 0xFFFF8AD0, 2, 1, 2, 0, 0),
      new YugenCallTheme("Neon Hexagon", 0xFF04020C, 0xFF2A0F5A, 0xFFB06CFF, 7, 3, 3, 1, 1),
      new YugenCallTheme("Void Circle", 0xFF000000, 0xFF0B0B0D, 0xFFFFFFFF, 0, 0, 4, 2, 2),
      new YugenCallTheme("Ocean Flower", 0xFF02101A, 0xFF0B5A80, 0xFF5AD2FF, 5, 2, 0, 0, 0),
      new YugenCallTheme("Mono Diamond", 0xFF0D0D0D, 0xFF303030, 0xFFE8E8E8, 10, 4, 1, 1, 1),
      new YugenCallTheme("Rose Clover", 0xFF1A0810, 0xFF6A1C38, 0xFFFF7A9A, 3, 1, 2, 2, 2),
      new YugenCallTheme("Aurora Puffy", 0xFF06161F, 0xFF3A1F5D, 0xFF7CF5D4, 8, 3, 3, 0, 0),
      new YugenCallTheme("Forest Squircle", 0xFF04110A, 0xFF1E5A34, 0xFF8DFFA8, 1, 0, 4, 1, 1),
      new YugenCallTheme("Sand Heart", 0xFF18130C, 0xFF5A4626, 0xFFFFD58A, 6, 2, 0, 2, 2),
      new YugenCallTheme("Steel Pixel", 0xFF080C10, 0xFF2A3948, 0xFF9AB8D8, 11, 4, 1, 0, 0),
      new YugenCallTheme("Ember Burst", 0xFF220A05, 0xFF8A2E10, 0xFFFF9A5A, 4, 1, 2, 1, 1),
      new YugenCallTheme("Dusk Ghost", 0xFF150C2A, 0xFF7A2A6A, 0xFFFF8AD0, 9, 3, 3, 2, 2),
      new YugenCallTheme("Neon Cookie", 0xFF04020C, 0xFF2A0F5A, 0xFFB06CFF, 2, 0, 4, 0, 0),
      new YugenCallTheme("Void Hexagon", 0xFF000000, 0xFF0B0B0D, 0xFFFFFFFF, 7, 2, 0, 1, 1),
      new YugenCallTheme("Ocean Circle", 0xFF02101A, 0xFF0B5A80, 0xFF5AD2FF, 0, 4, 1, 2, 2),
      new YugenCallTheme("Mono Flower", 0xFF0D0D0D, 0xFF303030, 0xFFE8E8E8, 5, 1, 2, 0, 0)
    },
    { // calling
      new YugenCallTheme("Ember Cookie", 0xFF220A05, 0xFF8A2E10, 0xFFFF9A5A, 2, 2, 4, 2, 2),
      new YugenCallTheme("Dusk Hexagon", 0xFF150C2A, 0xFF7A2A6A, 0xFFFF8AD0, 7, 4, 0, 0, 0),
      new YugenCallTheme("Neon Circle", 0xFF04020C, 0xFF2A0F5A, 0xFFB06CFF, 0, 1, 1, 1, 1),
      new YugenCallTheme("Void Flower", 0xFF000000, 0xFF0B0B0D, 0xFFFFFFFF, 5, 3, 2, 2, 2),
      new YugenCallTheme("Ocean Diamond", 0xFF02101A, 0xFF0B5A80, 0xFF5AD2FF, 10, 0, 3, 0, 0),
      new YugenCallTheme("Mono Clover", 0xFF0D0D0D, 0xFF303030, 0xFFE8E8E8, 3, 2, 4, 1, 1),
      new YugenCallTheme("Rose Puffy", 0xFF1A0810, 0xFF6A1C38, 0xFFFF7A9A, 8, 4, 0, 2, 2),
      new YugenCallTheme("Aurora Squircle", 0xFF06161F, 0xFF3A1F5D, 0xFF7CF5D4, 1, 1, 1, 0, 0),
      new YugenCallTheme("Forest Heart", 0xFF04110A, 0xFF1E5A34, 0xFF8DFFA8, 6, 3, 2, 1, 1),
      new YugenCallTheme("Sand Pixel", 0xFF18130C, 0xFF5A4626, 0xFFFFD58A, 11, 0, 3, 2, 2),
      new YugenCallTheme("Steel Burst", 0xFF080C10, 0xFF2A3948, 0xFF9AB8D8, 4, 2, 4, 0, 0),
      new YugenCallTheme("Ember Ghost", 0xFF220A05, 0xFF8A2E10, 0xFFFF9A5A, 9, 4, 0, 1, 1),
      new YugenCallTheme("Dusk Cookie", 0xFF150C2A, 0xFF7A2A6A, 0xFFFF8AD0, 2, 1, 1, 2, 2),
      new YugenCallTheme("Neon Hexagon", 0xFF04020C, 0xFF2A0F5A, 0xFFB06CFF, 7, 3, 2, 0, 0),
      new YugenCallTheme("Void Circle", 0xFF000000, 0xFF0B0B0D, 0xFFFFFFFF, 0, 0, 3, 1, 1),
      new YugenCallTheme("Ocean Flower", 0xFF02101A, 0xFF0B5A80, 0xFF5AD2FF, 5, 2, 4, 2, 2),
      new YugenCallTheme("Mono Diamond", 0xFF0D0D0D, 0xFF303030, 0xFFE8E8E8, 10, 4, 0, 0, 0),
      new YugenCallTheme("Rose Clover", 0xFF1A0810, 0xFF6A1C38, 0xFFFF7A9A, 3, 1, 1, 1, 1),
      new YugenCallTheme("Aurora Puffy", 0xFF06161F, 0xFF3A1F5D, 0xFF7CF5D4, 8, 3, 2, 2, 2),
      new YugenCallTheme("Forest Squircle", 0xFF04110A, 0xFF1E5A34, 0xFF8DFFA8, 1, 0, 3, 0, 0),
      new YugenCallTheme("Sand Heart", 0xFF18130C, 0xFF5A4626, 0xFFFFD58A, 6, 2, 4, 1, 1)
    }
  };

  private YugenCallThemes() {}

  public static int count(int screen) { return ALL[screen].length; }

  public static YugenCallTheme at(int screen, int index) {
    YugenCallTheme[] list = ALL[screen];
    return list[Math.max(0, Math.min(index, list.length - 1))];
  }

  public static int selectedIndex(Context c, int screen) {
    return prefs(c).getInt("screen_" + screen, 0);
  }

  public static YugenCallTheme get(Context c, int screen) { return at(screen, selectedIndex(c, screen)); }

  public static void select(Context c, int screen, int index) {
    prefs(c).edit().putInt("screen_" + screen, index).apply();
  }

  public static String[] names(int screen) {
    String[] n = new String[ALL[screen].length];
    for (int i = 0; i < n.length; i++) { n[i] = ALL[screen][i].name; }
    return n;
  }

  private static SharedPreferences prefs(Context c) {
    return c.createDeviceProtectedStorageContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
  }
}
