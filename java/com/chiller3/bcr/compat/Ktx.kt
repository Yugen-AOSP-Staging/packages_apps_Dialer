/*
 * Minimal replacements for the few androidx.core-ktx helpers BCR uses, so the Dialer does not
 * need the core-ktx module. SPDX-License-Identifier: GPL-3.0-only
 */
@file:Suppress("unused")

package com.chiller3.bcr.compat

import android.content.SharedPreferences
import android.database.Cursor
import android.net.Uri
import java.io.File

fun Uri.toFile(): File {
    require(scheme == "file") { "Uri lacks 'file' scheme: $this" }
    return File(requireNotNull(path) { "Uri path is null: $this" })
}

fun String.toUri(): Uri = Uri.parse(this)

fun File.toUri(): Uri = Uri.fromFile(this)

fun Cursor.getStringOrNull(index: Int): String? = if (isNull(index)) null else getString(index)

fun Cursor.getLongOrNull(index: Int): Long? = if (isNull(index)) null else getLong(index)

fun Cursor.getIntOrNull(index: Int): Int? = if (isNull(index)) null else getInt(index)

inline fun SharedPreferences.edit(
    commit: Boolean = false,
    action: SharedPreferences.Editor.() -> Unit,
) {
    val editor = edit()
    action(editor)
    if (commit) {
        editor.commit()
    } else {
        editor.apply()
    }
}
