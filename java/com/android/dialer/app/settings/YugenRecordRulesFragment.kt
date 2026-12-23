/*
 * Copyright (C) 2026 Yugen AOSP
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Settings > Call recording > Recording rules. Rules are evaluated top to bottom; the first
 * match decides what happens to the call.
 */
package com.android.dialer.app.settings

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.chiller3.bcr.BcrInit
import com.chiller3.bcr.Preferences
import com.chiller3.bcr.rule.RecordRule

class YugenRecordRulesFragment : PreferenceFragmentCompat() {

    private lateinit var prefs: Preferences
    private var rules = mutableListOf<RecordRule>()

    // Draft state for the editor while the contact picker is open.
    private var draftIndex = -1
    private var draft: RecordRule? = null

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        BcrInit.init(requireContext())
        prefs = Preferences(requireContext())
        preferenceScreen = preferenceManager.createPreferenceScreen(requireContext())
    }

    override fun onStart() {
        super.onStart()
        rules = (prefs.recordRules ?: Preferences.DEFAULT_RECORD_RULES).toMutableList()
        rebuild()
    }

    private fun save() {
        prefs.recordRules = rules.toList()
        rebuild()
    }

    private fun rebuild() {
        val ctx = requireContext()
        val screen = preferenceScreen
        screen.removeAll()
        rules.forEachIndexed { i, rule ->
            screen.addPreference(Preference(ctx).apply {
                isPersistent = false
                isIconSpaceReserved = false
                title = "${i + 1}. " + actionLabel(rule.action)
                summary = describe(rule)
                setOnPreferenceClickListener { showRuleMenu(i); true }
            })
        }
        screen.addPreference(Preference(ctx).apply {
            isPersistent = false
            isIconSpaceReserved = false
            title = "Add rule"
            setOnPreferenceClickListener {
                draftIndex = -1
                showEditor(RecordRule(
                    RecordRule.CallNumber.Any, RecordRule.CallType.ANY, RecordRule.SimSlot.Any,
                    RecordRule.Action.Save(RecordRule.InitialState.RECORDING)))
                true
            }
        })
        screen.addPreference(Preference(ctx).apply {
            isPersistent = false
            isIconSpaceReserved = false
            title = "Reset to default"
            summary = "Record every call"
            setOnPreferenceClickListener {
                rules = Preferences.DEFAULT_RECORD_RULES.toMutableList()
                save()
                true
            }
        })
    }

    private fun actionLabel(a: RecordRule.Action) = when (a) {
        is RecordRule.Action.Save -> "Record and save"
        is RecordRule.Action.Discard -> "Record, discard at end"
        is RecordRule.Action.Ignore -> "Do not record"
    }

    private fun describe(r: RecordRule): String {
        val who = when (val n = r.callNumber) {
            is RecordRule.CallNumber.Any -> "any number"
            is RecordRule.CallNumber.Unknown -> "unknown numbers"
            is RecordRule.CallNumber.Contact -> "one contact"
            is RecordRule.CallNumber.ContactGroup -> "a contact group"
        }
        val type = r.callType.name.lowercase().replaceFirstChar { it.uppercase() }
        val sim = when (val s = r.simSlot) {
            is RecordRule.SimSlot.Any -> "any SIM"
            is RecordRule.SimSlot.Specific -> "SIM ${s.slot + 1}"
        }
        return "$type calls · $who · $sim"
    }

    private fun showRuleMenu(i: Int) {
        val items = arrayOf("Edit", "Move up", "Move down", "Delete")
        AlertDialog.Builder(requireContext()).setItems(items) { _, which ->
            when (which) {
                0 -> { draftIndex = i; showEditor(rules[i]) }
                1 -> if (i > 0) { rules.add(i - 1, rules.removeAt(i)); save() }
                2 -> if (i < rules.size - 1) { rules.add(i + 1, rules.removeAt(i)); save() }
                3 -> { rules.removeAt(i); save() }
            }
        }.show()
    }

    private fun spinner(parent: LinearLayout, label: String, options: List<String>, selected: Int): Spinner {
        parent.addView(TextView(requireContext()).apply { text = label; setPadding(0, 24, 0, 4) })
        return Spinner(requireContext()).also {
            it.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, options)
            it.setSelection(selected)
            parent.addView(it)
        }
    }

    private fun showEditor(rule: RecordRule) {
        draft = rule
        val ctx = requireContext()
        val box = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 16, 48, 0) }

        val numberKind = spinner(box, "Number",
            listOf("Any number", "Unknown numbers", "A specific contact"),
            when (rule.callNumber) {
                is RecordRule.CallNumber.Any -> 0
                is RecordRule.CallNumber.Unknown -> 1
                else -> 2
            })
        val type = spinner(box, "Call type", listOf("Any", "Incoming", "Outgoing", "Conference"), rule.callType.ordinal)
        val sim = spinner(box, "SIM", listOf("Any", "SIM 1", "SIM 2"),
            when (val s = rule.simSlot) { is RecordRule.SimSlot.Any -> 0; is RecordRule.SimSlot.Specific -> s.slot + 1 })
        val action = spinner(box, "Action", listOf("Record and save", "Record, discard at end", "Do not record"),
            when (rule.action) { is RecordRule.Action.Save -> 0; is RecordRule.Action.Discard -> 1; else -> 2 })
        val start = spinner(box, "Start", listOf("Recording", "Paused"),
            when (val a = rule.action) {
                is RecordRule.Action.Save -> a.initialState.ordinal
                is RecordRule.Action.Discard -> a.initialState.ordinal
                else -> 0
            })

        AlertDialog.Builder(ctx)
            .setTitle(if (draftIndex < 0) "Add rule" else "Edit rule")
            .setView(box)
            .setPositiveButton("Save") { _, _ ->
                val state = RecordRule.InitialState.values()[start.selectedItemPosition]
                val act = when (action.selectedItemPosition) {
                    0 -> RecordRule.Action.Save(state)
                    1 -> RecordRule.Action.Discard(state)
                    else -> RecordRule.Action.Ignore
                }
                val slot = if (sim.selectedItemPosition == 0) RecordRule.SimSlot.Any
                else RecordRule.SimSlot.Specific(sim.selectedItemPosition - 1)
                val callType = RecordRule.CallType.values()[type.selectedItemPosition]
                when (numberKind.selectedItemPosition) {
                    0 -> commit(RecordRule(RecordRule.CallNumber.Any, callType, slot, act))
                    1 -> commit(RecordRule(RecordRule.CallNumber.Unknown, callType, slot, act))
                    else -> {
                        draft = RecordRule(rule.callNumber, callType, slot, act)
                        @Suppress("DEPRECATION")
                        startActivityForResult(
                            Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI), REQ_CONTACT)
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun commit(rule: RecordRule) {
        if (draftIndex < 0) rules.add(rule) else rules[draftIndex] = rule
        draft = null
        save()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQ_CONTACT) return
        val base = draft ?: return
        val uri = data?.data
        if (resultCode != android.app.Activity.RESULT_OK || uri == null) return
        requireContext().contentResolver.query(
            uri, arrayOf(ContactsContract.Contacts.LOOKUP_KEY), null, null, null)?.use {
            if (it.moveToFirst()) {
                commit(RecordRule(RecordRule.CallNumber.Contact(it.getString(0)), base.callType, base.simSlot, base.action))
                return
            }
        }
        Toast.makeText(requireContext(), "Could not read that contact", Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val REQ_CONTACT = 4103
    }
}
