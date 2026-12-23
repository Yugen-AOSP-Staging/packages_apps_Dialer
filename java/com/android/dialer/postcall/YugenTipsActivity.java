/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.postcall;

import com.android.dialer.R;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import com.android.dialer.yugen.YugenMotion;

/** "Tips and feedback" page opened from the dialer settings. */
public class YugenTipsActivity extends Activity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.yugen_tips_activity);
    findViewById(R.id.yugen_back).setOnClickListener(v -> finish());
    findViewById(R.id.yugen_tip_slide)
        .setOnClickListener(v -> startActivity(new Intent(this, YugenSlideToAnswerActivity.class)));
    YugenRows.bind(
        findViewById(R.id.yugen_item_feedback), R.string.yugen_send_feedback, 0, true,
        v -> startActivity(new Intent(this, YugenFeedbackActivity.class)));
    YugenRows.bind(
        findViewById(R.id.yugen_item_bug), R.string.yugen_report_bug, 0, true,
        v ->
            startActivity(
                new Intent(this, YugenFeedbackActivity.class)
                    .putExtra(YugenFeedbackActivity.EXTRA_BUG, true)));
    YugenRows.bind(
        findViewById(R.id.yugen_item_support), R.string.yugen_support_project, 0, true,
        v ->
            startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.yugen_support_url)))));
    YugenMotion.cascadeContent(this);
  }
}
