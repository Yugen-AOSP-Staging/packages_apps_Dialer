/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.postcall;

import com.android.dialer.R;

import android.app.Activity;
import android.os.Bundle;
import com.android.dialer.yugen.YugenMotion;

/** Static explainer for the slide-to-answer gesture. */
public class YugenSlideToAnswerActivity extends Activity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.yugen_slide_activity);
    findViewById(R.id.yugen_back).setOnClickListener(v -> finish());
    findViewById(R.id.yugen_got_it).setOnClickListener(v -> finish());
    YugenRows.bind(findViewById(R.id.yugen_step1), R.string.yugen_step1_title, R.string.yugen_step1_sub, false, null);
    YugenRows.bind(findViewById(R.id.yugen_step2), R.string.yugen_step2_title, R.string.yugen_step2_sub, false, null);
    YugenRows.bind(findViewById(R.id.yugen_step3), R.string.yugen_step3_title, R.string.yugen_step3_sub, false, null);
    YugenMotion.cascadeContent(this);
  }
}
