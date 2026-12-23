/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.postcall;

import com.android.dialer.R;

import android.view.View;
import android.widget.TextView;
import com.android.dialer.yugen.YugenMotion;

final class YugenRows {
  private YugenRows() {}

  static void bind(View row, int titleRes, int subRes, boolean chevron, View.OnClickListener click) {
    ((TextView) row.findViewById(R.id.yugen_row_title)).setText(titleRes);
    TextView sub = row.findViewById(R.id.yugen_row_sub);
    if (subRes != 0) {
      sub.setText(subRes);
      sub.setVisibility(View.VISIBLE);
    }
    row.findViewById(R.id.yugen_row_chevron).setVisibility(chevron ? View.VISIBLE : View.GONE);
    if (click != null) {
      row.setOnClickListener(click);
      YugenMotion.pressable(row);
    }
  }
}
