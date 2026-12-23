/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.postcall;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.android.dialer.R;
import com.android.dialer.widget.DotMatrixView;
import com.android.dialer.yugen.YugenMotion;

/** About page: what this is, who made it, which project it belongs to, and credits. */
public class YugenAboutActivity extends Activity {

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.yugen_about_activity);
    findViewById(R.id.yugen_back).setOnClickListener(v -> finish());

    ((DotMatrixView) findViewById(R.id.yugen_about_ring)).setStyle(0, 0xFFFFFFFF);

    String version = "";
    try {
      PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
      version = info.versionName != null ? info.versionName : "";
    } catch (PackageManager.NameNotFoundException ignored) {
    }
    ((TextView) findViewById(R.id.yugen_about_version))
        .setText(getString(R.string.yugen_about_version, version));
    ((TextView) findViewById(R.id.yugen_about_package))
        .setText(getString(R.string.yugen_about_package, getPackageName()));

    YugenRows.bind(findViewById(R.id.yugen_about_project), R.string.yugen_about_project_title,
        R.string.yugen_about_project_sub, true, open(R.string.yugen_url_org));
    YugenRows.bind(findViewById(R.id.yugen_about_author), R.string.yugen_about_author_name,
        R.string.yugen_about_author_sub, false, null);
    YugenRows.bind(findViewById(R.id.yugen_about_github), R.string.yugen_about_github_title,
        R.string.yugen_about_github_sub, true, open(R.string.yugen_url_github));
    YugenRows.bind(findViewById(R.id.yugen_about_telegram), R.string.yugen_about_telegram_title,
        R.string.yugen_about_telegram_sub, true, open(R.string.yugen_url_telegram));
    YugenRows.bind(findViewById(R.id.yugen_about_org), R.string.yugen_about_org_title,
        R.string.yugen_about_org_sub, true, open(R.string.yugen_url_org));
    YugenRows.bind(findViewById(R.id.yugen_about_bcr), R.string.yugen_about_bcr_title,
        R.string.yugen_about_bcr_sub, true, open(R.string.yugen_url_bcr));
    YugenRows.bind(findViewById(R.id.yugen_about_lineage), R.string.yugen_about_lineage_title,
        R.string.yugen_about_lineage_sub, true, open(R.string.yugen_url_lineage));

    YugenMotion.cascade((ViewGroup) findViewById(R.id.yugen_about_root));
  }

  private View.OnClickListener open(int urlRes) {
    return v -> {
      try {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(urlRes))));
      } catch (ActivityNotFoundException ignored) {
      }
    };
  }
}
