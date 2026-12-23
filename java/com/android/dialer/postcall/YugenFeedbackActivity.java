/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.postcall;

import com.android.dialer.R;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import com.android.dialer.yugen.YugenMotion;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

/** Shared screen for "Send feedback" and "Report a bug"; hands the message to an email app. */
public class YugenFeedbackActivity extends Activity {

  static final String EXTRA_BUG = "yugen_bug";
  private static final int REQ_PICK = 1;

  private boolean bug;
  private Uri screenshot;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.yugen_feedback_activity);
    bug = getIntent().getBooleanExtra(EXTRA_BUG, false);

    ((TextView) findViewById(R.id.yugen_fb_title))
        .setText(bug ? R.string.yugen_report_bug : R.string.yugen_send_feedback);
    ((EditText) findViewById(R.id.yugen_fb_text))
        .setHint(bug ? R.string.yugen_bug_hint : R.string.yugen_feedback_hint);
    ((TextView) findViewById(R.id.yugen_fb_email))
        .setText(getString(R.string.yugen_or_email, getString(R.string.yugen_feedback_email)));
    findViewById(R.id.yugen_back).setOnClickListener(v -> finish());

    if (bug) {
      YugenRows.bind(
          findViewById(R.id.yugen_fb_attach), R.string.yugen_attach_title, R.string.yugen_attach_sub, true,
          v -> startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("image/*"), REQ_PICK));
    } else {
      findViewById(R.id.yugen_fb_attach).setVisibility(android.view.View.GONE);
    }
    findViewById(R.id.yugen_fb_send).setOnClickListener(v -> send());
    YugenMotion.cascadeContent(this);
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    if (requestCode == REQ_PICK && resultCode == RESULT_OK && data != null) {
      screenshot = data.getData();
    }
  }

  private void send() {
    StringBuilder body = new StringBuilder(((EditText) findViewById(R.id.yugen_fb_text)).getText());
    if (((Switch) findViewById(R.id.yugen_fb_info)).isChecked()) {
      body.append("\n\n--\nDevice: ").append(Build.MODEL)
          .append("\nAndroid: ").append(Build.VERSION.RELEASE)
          .append("\nBuild: ").append(Build.FINGERPRINT);
    }
    Intent mail =
        new Intent(Intent.ACTION_SEND)
            .setType("message/rfc822")
            .putExtra(Intent.EXTRA_EMAIL, new String[] {getString(R.string.yugen_feedback_email)})
            .putExtra(Intent.EXTRA_SUBJECT, bug ? "Yugen Dialer bug report" : "Yugen Dialer feedback")
            .putExtra(Intent.EXTRA_TEXT, body.toString());
    if (screenshot != null) {
      mail.putExtra(Intent.EXTRA_STREAM, screenshot).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }
    try {
      startActivity(Intent.createChooser(mail, getString(R.string.yugen_send)));
    } catch (ActivityNotFoundException ignored) {
    }
  }
}
