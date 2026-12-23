/* SPDX-License-Identifier: GPL-3.0-only */
package com.chiller3.bcr

import android.content.Context

/**
 * Replaces BCR's Application.onCreate(): the Dialer has its own Application class, so the
 * recorder initialises itself lazily from every entry point (services, tile, settings).
 */
object BcrInit {
    @Volatile
    private var done = false

    fun init(context: Context) {
        if (done) {
            return
        }
        synchronized(this) {
            if (done) {
                return
            }
            val app = context.applicationContext
            Logcat.init(app)
            Notifications(app).updateChannels()
            done = true
        }
    }
}
