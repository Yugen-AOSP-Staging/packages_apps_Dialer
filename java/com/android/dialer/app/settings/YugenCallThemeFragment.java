/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.app.settings;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import com.android.dialer.yugen.YugenCallThemes;

/** Settings > Call screen theme: 21 looks each for incoming, on-call and calling screens. */
public class YugenCallThemeFragment extends PreferenceFragmentCompat {

  @Override
  public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
    PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(requireContext());
    setPreferenceScreen(screen);
    for (int s = 0; s < 3; s++) {
      final int screenType = s;
      final String[] names = YugenCallThemes.names(s);
      String[] values = new String[names.length];
      for (int i = 0; i < values.length; i++) {
        values[i] = String.valueOf(i);
      }
      ListPreference p = new ListPreference(requireContext());
      p.setPersistent(false);
      p.setIconSpaceReserved(false);
      p.setTitle(YugenCallThemes.SCREEN_TITLES[s]);
      p.setDialogTitle(YugenCallThemes.SCREEN_TITLES[s]);
      p.setEntries(names);
      p.setEntryValues(values);
      int current = YugenCallThemes.selectedIndex(requireContext(), s);
      p.setValue(String.valueOf(current));
      p.setSummary(names[current]);
      p.setOnPreferenceChangeListener(
          (pref, value) -> {
            int index = Integer.parseInt((String) value);
            YugenCallThemes.select(requireContext(), screenType, index);
            pref.setSummary(names[index]);
            return true;
          });
      screen.addPreference(p);
    }
  }
}
