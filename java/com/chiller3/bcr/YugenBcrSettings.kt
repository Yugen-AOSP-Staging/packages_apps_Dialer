/* SPDX-License-Identifier: GPL-3.0-only */
package com.chiller3.bcr

import android.content.Context
import android.content.Intent

/** Where BCR's notifications and tile send the user: the Dialer's call recording settings. */
object YugenBcrSettings {
    private const val ACTIVITY = "com.android.dialer.app.settings.DialerSettingsActivity"
    const val FRAGMENT = "com.android.dialer.app.settings.YugenCallRecordingFragment"

    fun intent(context: Context): Intent =
        Intent().setClassName(context.packageName, ACTIVITY)
            .putExtra("yugen_open_fragment", FRAGMENT)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
