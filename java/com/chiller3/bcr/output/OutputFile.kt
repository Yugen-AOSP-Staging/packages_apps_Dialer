/*
 * SPDX-FileCopyrightText: 2022-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.output

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.Parcelable
import com.chiller3.bcr.compat.toFile
import androidx.documentfile.provider.DocumentFile
import android.os.Parcel

data class OutputFile(
    /**
     * URI to a single file, which may have a [ContentResolver.SCHEME_FILE] or
     * [ContentResolver.SCHEME_CONTENT] scheme.
     */
    val uri: Uri,

    /** String representation of [uri] with private information redacted. */
    val redacted: String,

    /**
     * Path of the file referred to by [uri]. Displayed to the user when [uri] does not contain a
     * meaningful path.
     */
    val path: String,

    /** Error when moving file to the desired output directory. */
    val moveError: Exception?,

    /** MIME type of [uri]'s contents. */
    val mimeType: String,
) : Parcelable {
    override fun describeContents(): Int = 0

    override fun writeToParcel(dest: Parcel, flags: Int) {
        dest.writeParcelable(uri, flags)
        dest.writeString(redacted)
        dest.writeString(path)
        dest.writeSerializable(moveError)
        dest.writeString(mimeType)
    }

    companion object CREATOR : Parcelable.Creator<OutputFile> {
        @Suppress("DEPRECATION")
        override fun createFromParcel(source: Parcel): OutputFile = OutputFile(
            uri = source.readParcelable<Uri>(Uri::class.java.classLoader)!!,
            redacted = source.readString()!!,
            path = source.readString()!!,
            moveError = source.readSerializable() as Exception?,
            mimeType = source.readString()!!,
        )

        override fun newArray(size: Int): Array<OutputFile?> = arrayOfNulls(size)
    }

    fun toDocumentFile(context: Context): DocumentFile =
        when (uri.scheme) {
            ContentResolver.SCHEME_FILE -> DocumentFile.fromFile(uri.toFile())
            // Only returns null on API <19
            ContentResolver.SCHEME_CONTENT -> DocumentFile.fromSingleUri(context, uri)!!
            else -> throw IllegalArgumentException("Invalid URI scheme: $redacted")
        }
}
