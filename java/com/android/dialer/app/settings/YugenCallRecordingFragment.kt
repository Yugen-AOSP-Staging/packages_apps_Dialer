/*
 * Copyright (C) 2026 Yugen AOSP
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Settings > Call recording. This is the Dialer's own UI for the BCR recording engine that is
 * compiled into this app (see java/com/chiller3/bcr).
 */
@file:OptIn(ExperimentalUnsignedTypes::class)

package com.android.dialer.app.settings

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import com.android.dialer.R
import com.chiller3.bcr.BcrInit
import com.chiller3.bcr.Permissions
import com.chiller3.bcr.Preferences
import com.chiller3.bcr.format.AudioSource
import com.chiller3.bcr.format.Format
import com.chiller3.bcr.format.NoParamInfo
import com.chiller3.bcr.output.DaysRetention
import com.chiller3.bcr.output.NoRetention
import com.chiller3.bcr.template.Template

class YugenCallRecordingFragment : PreferenceFragmentCompat(),
    SharedPreferences.OnSharedPreferenceChangeListener {

    private lateinit var prefs: Preferences
    private lateinit var enabled: SwitchPreferenceCompat
    private lateinit var dir: Preference
    private lateinit var format: ListPreference
    private lateinit var formatParam: ListPreference
    private lateinit var sampleRate: ListPreference
    private lateinit var source: ListPreference
    private lateinit var template: Preference
    private lateinit var retention: ListPreference
    private lateinit var minDuration: Preference

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        val ctx = requireContext()
        BcrInit.init(ctx)
        prefs = Preferences(ctx)
        val screen = preferenceManager.createPreferenceScreen(ctx)
        preferenceScreen = screen

        fun category(title: String) = PreferenceCategory(ctx).also {
            it.title = title
            it.isIconSpaceReserved = false
            screen.addPreference(it)
        }

        fun <T : Preference> PreferenceCategory.add(p: T): T {
            p.isIconSpaceReserved = false
            p.isPersistent = false
            addPreference(p)
            return p
        }

        val main = category(getString(R.string.yugen_rec_category_main))
        enabled = main.add(SwitchPreferenceCompat(ctx).apply {
            title = getString(R.string.yugen_rec_enable_title)
            summary = getString(R.string.yugen_rec_enable_summary)
            setOnPreferenceChangeListener { _, value ->
                if (value == true && !Permissions.haveRequired(ctx)) {
                    requestPermissions(Permissions.REQUIRED, REQ_PERMISSIONS)
                    false
                } else {
                    prefs.isCallRecordingEnabled = value as Boolean
                    true
                }
            }
        })
        main.add(Preference(ctx).apply {
            title = getString(R.string.yugen_rec_rules_title)
            summary = getString(R.string.yugen_rec_rules_summary)
            fragment = YugenRecordRulesFragment::class.java.name
        })
        main.add(Preference(ctx).apply {
            title = getString(R.string.yugen_rec_open_title)
            summary = getString(R.string.yugen_rec_open_summary)
            setOnPreferenceClickListener {
                try {
                    startActivity(prefs.outputDirOrDefaultIntent)
                } catch (e: Exception) {
                    toast("No app can open the recordings folder")
                }
                true
            }
        })

        val out = category(getString(R.string.yugen_rec_category_output))
        dir = out.add(Preference(ctx).apply {
            title = getString(R.string.yugen_rec_dir_title)
            setOnPreferenceClickListener { showDirDialog(); true }
        })
        format = out.add(ListPreference(ctx).apply {
            title = getString(R.string.yugen_rec_format_title)
            dialogTitle = title
            entries = Format.all.map { it.name }.toTypedArray()
            entryValues = entries
            setOnPreferenceChangeListener { _, v ->
                prefs.format = Format.getByName(v as String)
                refresh()
                true
            }
        })
        formatParam = out.add(ListPreference(ctx).apply {
            title = "Format parameter"
            dialogTitle = title
            setOnPreferenceChangeListener { _, v ->
                prefs.setFormatParam(currentFormat(), (v as String).toUInt())
                refresh()
                true
            }
        })
        sampleRate = out.add(ListPreference(ctx).apply {
            title = "Sample rate"
            dialogTitle = title
            setOnPreferenceChangeListener { _, v ->
                prefs.setFormatSampleRate(currentFormat(), (v as String).toUInt())
                refresh()
                true
            }
        })
        source = out.add(ListPreference(ctx).apply {
            title = "Audio source"
            dialogTitle = title
            entries = AudioSource.values().map { sourceLabel(it) }.toTypedArray()
            entryValues = AudioSource.values().map { it.name }.toTypedArray()
            setOnPreferenceChangeListener { _, v ->
                prefs.audioSource = AudioSource.valueOf(v as String)
                refresh()
                true
            }
        })
        template = out.add(Preference(ctx).apply {
            title = "Filename template"
            setOnPreferenceClickListener { showTemplateDialog(); true }
        })

        val more = category(getString(R.string.yugen_rec_category_options))
        retention = more.add(ListPreference(ctx).apply {
            title = "Keep recordings"
            dialogTitle = title
            val days = listOf(0u, 7u, 14u, 30u, 90u, 365u)
            entries = days.map { if (it == 0u) "Forever" else "$it days" }.toTypedArray()
            entryValues = days.map { it.toString() }.toTypedArray()
            setOnPreferenceChangeListener { _, v ->
                val d = (v as String).toUInt()
                prefs.outputRetention = if (d == 0u) NoRetention else DaysRetention(d)
                refresh()
                true
            }
        })
        minDuration = more.add(Preference(ctx).apply {
            title = "Minimum duration"
            setOnPreferenceClickListener { showMinDurationDialog(); true }
        })
        more.add(switch("Write metadata file", "Save a .json file with call details next to each recording",
            { prefs.writeMetadata }, { prefs.writeMetadata = it }))
        more.add(switch("Record telecom apps", "Also record calls from VoIP apps that use the telecom API",
            { prefs.recordTelecomApps }, { prefs.recordTelecomApps = it }))
        more.add(switch("Record dialing state", "Start recording while the call is still ringing out",
            { prefs.recordDialingState }, { prefs.recordDialingState = it }))
        more.add(switch("Notification opens folder", "Tapping the notification opens the folder instead of the file",
            { prefs.notificationOpenDir }, { prefs.notificationOpenDir = it }))
    }

    private fun switch(
        title: String,
        summary: String,
        get: () -> Boolean,
        set: (Boolean) -> Unit,
    ) = SwitchPreferenceCompat(requireContext()).apply {
        this.title = title
        this.summary = summary
        isChecked = get()
        setOnPreferenceChangeListener { _, v -> set(v as Boolean); true }
    }

    override fun onStart() {
        super.onStart()
        prefs.registerListener(this)
        refresh()
    }

    override fun onStop() {
        super.onStop()
        prefs.unregisterListener(this)
    }

    override fun onSharedPreferenceChanged(sp: SharedPreferences?, key: String?) = refresh()

    private fun currentFormat(): Format = prefs.format ?: Format.all.first()

    private fun refresh() {
        val ctx = context ?: return
        val res = ctx.resources
        enabled.isChecked = prefs.isCallRecordingEnabled && Permissions.haveRequired(ctx)
        dir.summary = prefs.outputDirOrDefault.toString()

        val f = currentFormat()
        format.value = f.name
        format.summary = f.name

        val pi = f.paramInfo
        formatParam.isVisible = pi !is NoParamInfo
        if (pi !is NoParamInfo) {
            val presets = pi.presets
            formatParam.entries = presets.map { pi.format(res, it) }.toTypedArray()
            formatParam.entryValues = presets.map { it.toString() }.toTypedArray()
            val cur = prefs.getFormatParam(f) ?: pi.default
            formatParam.value = cur.toString()
            formatParam.summary = pi.format(res, cur)
        }

        val sri = f.sampleRateInfo
        sampleRate.isVisible = sri.presets.isNotEmpty()
        if (sri.presets.isNotEmpty()) {
            sampleRate.entries = sri.presets.map { sri.format(res, it) }.toTypedArray()
            sampleRate.entryValues = sri.presets.map { it.toString() }.toTypedArray()
            val cur = prefs.getFormatSampleRate(f) ?: sri.default
            sampleRate.value = cur.toString()
            sampleRate.summary = sri.format(res, cur)
        }

        val src = prefs.audioSource ?: AudioSource.VOICE_CALL
        source.value = src.name
        source.summary = sourceLabel(src)

        template.summary = (prefs.filenameTemplate ?: Preferences.DEFAULT_FILENAME_TEMPLATE).toString()

        val ret = prefs.outputRetention
        val days = (ret as? DaysRetention)?.days ?: 0u
        retention.value = days.toString()
        retention.summary = if (days == 0u) "Forever" else "$days days"

        val secs = prefs.minDuration
        minDuration.summary = if (secs <= 0) "Keep every recording" else "Discard recordings shorter than $secs s"
    }

    private fun sourceLabel(s: AudioSource) = getString(when (s) {
        AudioSource.VOICE_CALL -> R.string.bcr_audio_source_voice_call
        AudioSource.VOICE_UPLINK_DOWNLINK -> R.string.bcr_audio_source_voice_uplink_downlink
        AudioSource.VOICE_UPLINK -> R.string.bcr_audio_source_voice_uplink
        AudioSource.VOICE_DOWNLINK -> R.string.bcr_audio_source_voice_downlink
    })

    private fun showDirDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.yugen_rec_dir_title)
            .setItems(arrayOf("Choose folder…", "Use default folder")) { _, which ->
                if (which == 0) {
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                    @Suppress("DEPRECATION")
                    startActivityForResult(intent, REQ_DIR)
                } else {
                    prefs.outputDir = null
                    refresh()
                }
            }
            .show()
    }

    private fun showTemplateDialog() {
        val input = EditText(requireContext()).apply {
            setText((prefs.filenameTemplate ?: Preferences.DEFAULT_FILENAME_TEMPLATE).toString())
            setSelection(text.length)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Filename template")
            .setMessage("Variables: {date}, {direction}, {sim_slot}, {phone_number}, {caller_name}, {contact_name}, {call_log_name}. Use [a|b] for fallbacks.")
            .setView(input)
            .setPositiveButton(R.string.yugen_save) { _, _ ->
                try {
                    prefs.filenameTemplate = Template(input.text.toString())
                    refresh()
                } catch (e: Exception) {
                    toast("Invalid template: ${e.message}")
                }
            }
            .setNeutralButton("Default") { _, _ -> prefs.filenameTemplate = null; refresh() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showMinDurationDialog() {
        val input = EditText(requireContext()).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(prefs.minDuration.toString())
            hint = "Seconds (0 = keep all)"
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Minimum duration")
            .setView(input)
            .setPositiveButton(R.string.yugen_save) { _, _ ->
                prefs.minDuration = input.text.toString().toIntOrNull()?.coerceAtLeast(0) ?: 0
                refresh()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_PERMISSIONS) {
            if (Permissions.haveRequired(requireContext())) {
                prefs.isCallRecordingEnabled = true
            } else {
                toast("Microphone and notification permissions are required")
            }
            refresh()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_DIR && resultCode == android.app.Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
            prefs.outputDir = uri
            refresh()
        }
    }

    private fun toast(msg: String) = Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()

    companion object {
        private const val REQ_PERMISSIONS = 4101
        private const val REQ_DIR = 4102
    }
}
