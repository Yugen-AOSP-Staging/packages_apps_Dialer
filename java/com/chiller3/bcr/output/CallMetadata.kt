/*
 * SPDX-FileCopyrightText: 2023-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.output

import android.content.Context
import com.chiller3.bcr.BuildConfig
import com.chiller3.bcr.format.FormatParamInfo
import com.chiller3.bcr.format.NoParamInfo
import com.chiller3.bcr.format.RangedParamInfo
import com.chiller3.bcr.format.RangedParamType
import com.google.i18n.phonenumbers.PhoneNumberUtil
import org.json.JSONArray
import org.json.JSONObject
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

enum class CallDirection(val jsonName: String) {
    IN("in"),
    OUT("out"),
    CONFERENCE("conference"),
}

data class CallPartyDetails(
    val phoneNumber: PhoneNumber?,
    val callerName: String?,
    val contactName: String?,
)

data class CallPartyDetailsJson(
    val phoneNumber: String?,
    val phoneNumberE164: String?,
    val phoneNumberFormatted: String?,
    val callerName: String?,
    val contactName: String?,
) {
    constructor(context: Context, details: CallPartyDetails) : this(
        phoneNumber = details.phoneNumber?.toString(),
        phoneNumberE164 = details.phoneNumber
            ?.format(context, PhoneNumberUtil.PhoneNumberFormat.E164),
        phoneNumberFormatted = details.phoneNumber
            ?.format(context, PhoneNumberUtil.PhoneNumberFormat.NATIONAL),
        callerName = details.callerName,
        contactName = details.contactName,
    )

    fun toJson(): JSONObject = JSONObject()
        .put("phone_number", phoneNumber ?: JSONObject.NULL)
        .put("phone_number_e164", phoneNumberE164 ?: JSONObject.NULL)
        .put("phone_number_formatted", phoneNumberFormatted ?: JSONObject.NULL)
        .put("caller_name", callerName ?: JSONObject.NULL)
        .put("contact_name", contactName ?: JSONObject.NULL)
}

data class CallMetadata(
    val timestamp: ZonedDateTime,
    val packageName: String,
    val direction: CallDirection?,
    val simCount: Int?,
    val simSlot: Int?,
    val callLogName: String?,
    val calls: List<CallPartyDetails>,
)

data class CallMetadataJson(
    val appVersionCode: Int,
    val appVersionName: String,
    val timestampUnixMs: Long,
    val timestamp: String,
    val packageName: String,
    val direction: CallDirection?,
    val simSlot: Int?,
    val callLogName: String?,
    val calls: List<CallPartyDetailsJson>,
    val output: OutputJson,
) {
    constructor(context: Context, metadata: CallMetadata, output: OutputJson) : this(
        appVersionCode = BuildConfig.VERSION_CODE,
        appVersionName = BuildConfig.VERSION_NAME,
        timestampUnixMs = metadata.timestamp.toInstant().toEpochMilli(),
        packageName = metadata.packageName,
        timestamp = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(metadata.timestamp),
        direction = metadata.direction,
        simSlot = metadata.simSlot,
        callLogName = metadata.callLogName,
        calls = metadata.calls.map { CallPartyDetailsJson(context, it) },
        output = output,
    )

    fun toJson(): JSONObject = JSONObject()
        .put("app_version_code", appVersionCode)
        .put("app_version_name", appVersionName)
        .put("timestamp_unix_ms", timestampUnixMs)
        .put("timestamp", timestamp)
        .put("package_name", packageName)
        .put("direction", direction?.jsonName ?: JSONObject.NULL)
        .put("sim_slot", simSlot ?: JSONObject.NULL)
        .put("call_log_name", callLogName ?: JSONObject.NULL)
        .put("calls", JSONArray().apply { calls.forEach { put(it.toJson()) } })
        .put("output", output.toJson())
}

enum class ParameterType(val jsonName: String) {
    NONE("none"),
    COMPRESSION_LEVEL("compression_level"),
    BITRATE("bitrate"),
    ;

    companion object {
        fun fromParamInfo(info: FormatParamInfo): ParameterType = when (info) {
            NoParamInfo -> NONE
            is RangedParamInfo -> when (info.type) {
                RangedParamType.CompressionLevel -> COMPRESSION_LEVEL
                RangedParamType.Bitrate -> BITRATE
            }
        }
    }
}

data class FormatJson(
    val type: String,
    val mimeTypeContainer: String,
    val mimeTypeAudio: String,
    val parameterType: ParameterType,
    val parameter: UInt,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("type", type)
        .put("mime_type_container", mimeTypeContainer)
        .put("mime_type_audio", mimeTypeAudio)
        .put("parameter_type", parameterType.jsonName)
        .put("parameter", parameter.toLong())
}

data class RecordingJson(
    val framesTotal: Long,
    val framesEncoded: Long,
    val sampleRate: Int,
    val channelCount: Int,
    val durationSecsWall: Double,
    val durationSecsTotal: Double,
    val durationSecsEncoded: Double,
    val bufferFrames: Long,
    val bufferOverruns: Int,
    val wasEverPaused: Boolean,
    val wasEverHolding: Boolean,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("frames_total", framesTotal)
        .put("frames_encoded", framesEncoded)
        .put("sample_rate", sampleRate)
        .put("channel_count", channelCount)
        .put("duration_secs_wall", durationSecsWall)
        .put("duration_secs_total", durationSecsTotal)
        .put("duration_secs_encoded", durationSecsEncoded)
        .put("buffer_frames", bufferFrames)
        .put("buffer_overruns", bufferOverruns)
        .put("was_ever_paused", wasEverPaused)
        .put("was_ever_holding", wasEverHolding)
}

data class OutputJson(
    val format: FormatJson,
    val recording: RecordingJson?,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("format", format.toJson())
        .put("recording", recording?.toJson() ?: JSONObject.NULL)
}
