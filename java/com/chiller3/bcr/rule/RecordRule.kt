/*
 * SPDX-FileCopyrightText: 2023-2026 Andrew Gunnerson
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.rule

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import com.chiller3.bcr.GroupLookup
import com.chiller3.bcr.output.CallDirection
import com.chiller3.bcr.output.PhoneNumber
import com.chiller3.bcr.withContactGroupMemberships
import com.chiller3.bcr.withContactsByPhoneNumber

/**
 * A rule specifies several conditions, which are ANDed together, and if a call matches, then the
 * specified action is taken.
 */
data class RecordRule(
    val callNumber: CallNumber,
    val callType: CallType,
    val simSlot: SimSlot,
    val action: Action,
) {
    sealed interface CallNumber {
        /**
         * Check if the condition matches the set of contacts in [contactLookupKeys] or contact groups
         * in [contactGroupIds].
         *
         * @param contactLookupKeys The set of contacts, if any, involved in the call.
         * @param contactGroupIds The list of contact groups associated with [contactLookupKeys].
         */
        fun matches(
            contactLookupKeys: Collection<String>,
            contactGroupIds: Collection<GroupLookup>,
        ): Boolean
        data object Any : CallNumber {
            override fun matches(
                contactLookupKeys: Collection<String>,
                contactGroupIds: Collection<GroupLookup>
            ): Boolean = true
        }
        data class Contact(val lookupKey: String) : CallNumber {
            override fun matches(
                contactLookupKeys: Collection<String>,
                contactGroupIds: Collection<GroupLookup>,
            ): Boolean = lookupKey in contactLookupKeys
        }
        data class ContactGroup(val rowId: Long, val sourceId: String?) : CallNumber {
            override fun matches(
                contactLookupKeys: Collection<String>,
                contactGroupIds: Collection<GroupLookup>,
            ): Boolean = contactGroupIds.any {
                when (it) {
                    is GroupLookup.RowId -> it.id == rowId
                    is GroupLookup.SourceId -> it.id == sourceId
                }
            }
        }
        data object Unknown : CallNumber {
            override fun matches(
                contactLookupKeys: Collection<String>,
                contactGroupIds: Collection<GroupLookup>,
            ): Boolean = contactLookupKeys.isEmpty()
        }
    }
    enum class CallType {
        ANY,
        INCOMING,
        OUTGOING,
        CONFERENCE;

        fun matches(direction: CallDirection?): Boolean = when (this) {
            ANY -> true
            INCOMING -> direction == CallDirection.IN
            OUTGOING -> direction == CallDirection.OUT
            CONFERENCE -> direction == CallDirection.CONFERENCE
        }
    }
    sealed interface SimSlot {
        fun matches(simSlot: Int?): Boolean
        data object Any : SimSlot {
            override fun matches(simSlot: Int?): Boolean = true
        }
        data class Specific(val slot: Int) : SimSlot {
            override fun matches(simSlot: Int?): Boolean = simSlot == slot
        }
    }
    enum class InitialState {
        RECORDING,
        PAUSED,
    }
    sealed interface Action {
        /**
         * Save the recording when the call ends unless the user chooses to delete it during the
         * call via the notification.
         */
        data class Save(val initialState: InitialState) : Action

        /**
         * Delete the recording when the call ends unless the user chooses to preserve it during the
         * call via the notification.
         */
        data class Discard(val initialState: InitialState) : Action

        /**
         * Completely ignore the call. [com.chiller3.bcr.RecorderThread] will exit without writing
         * any output files. It is not possible to start a recording later for a matching call.
         */
        data object Ignore : Action
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("call_number", when (val n = callNumber) {
            is CallNumber.Any -> JSONObject().put("type", "any")
            is CallNumber.Unknown -> JSONObject().put("type", "unknown")
            is CallNumber.Contact -> JSONObject().put("type", "contact").put("lookupKey", n.lookupKey)
            is CallNumber.ContactGroup -> JSONObject().put("type", "contact_group")
                .put("rowId", n.rowId).put("sourceId", n.sourceId ?: JSONObject.NULL)
        })
        put("call_type", callType.name)
        put("sim_slot", when (val sl = simSlot) {
            is SimSlot.Any -> JSONObject().put("type", "any")
            is SimSlot.Specific -> JSONObject().put("type", "specific").put("slot", sl.slot)
        })
        put("action", when (val ac = action) {
            is Action.Save -> JSONObject().put("type", "save").put("initialState", ac.initialState.name)
            is Action.Discard -> JSONObject().put("type", "discard").put("initialState", ac.initialState.name)
            is Action.Ignore -> JSONObject().put("type", "ignore")
        })
    }

    companion object {
        private val TAG = RecordRule::class.java.simpleName

        fun fromJson(o: JSONObject): RecordRule {
            val n = o.getJSONObject("call_number")
            val callNumber = when (n.getString("type")) {
                "any" -> CallNumber.Any
                "unknown" -> CallNumber.Unknown
                "contact" -> CallNumber.Contact(n.getString("lookupKey"))
                "contact_group" -> CallNumber.ContactGroup(
                    n.getLong("rowId"), if (n.isNull("sourceId")) null else n.getString("sourceId"))
                else -> throw IllegalArgumentException("Unknown call number type")
            }
            val sl = o.getJSONObject("sim_slot")
            val simSlot = when (sl.getString("type")) {
                "any" -> SimSlot.Any
                "specific" -> SimSlot.Specific(sl.getInt("slot"))
                else -> throw IllegalArgumentException("Unknown SIM slot type")
            }
            val ac = o.getJSONObject("action")
            val action = when (ac.getString("type")) {
                "save" -> Action.Save(InitialState.valueOf(ac.getString("initialState")))
                "discard" -> Action.Discard(InitialState.valueOf(ac.getString("initialState")))
                "ignore" -> Action.Ignore
                else -> throw IllegalArgumentException("Unknown action type")
            }
            return RecordRule(callNumber, CallType.valueOf(o.getString("call_type")), simSlot, action)
        }

        fun listToJson(rules: List<RecordRule>): String =
            JSONArray().apply { rules.forEach { put(it.toJson()) } }.toString()

        /** @throws IllegalArgumentException if the JSON is invalid */
        fun listFromJson(json: String): List<RecordRule> = try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
        } catch (e: org.json.JSONException) {
            throw IllegalArgumentException(e)
        }

        /**
         * Evaluate list of rules to determine the action to take.
         *
         * @throws IllegalArgumentException if no [rules] match the call
         */
        fun evaluate(
            context: Context,
            rules: List<RecordRule>,
            numbers: Collection<PhoneNumber>,
            direction: CallDirection?,
            simSlot: Int?,
        ): Action {
            var contactLookupKeys = emptySet<String>()
            var contactGroupIds = emptySet<GroupLookup>()

            try {
                contactLookupKeys = hashSetOf<String>().apply {
                    for (number in numbers) {
                        withContactsByPhoneNumber(context, number) { contacts ->
                            contacts.map { it.lookupKey }.toCollection(this)
                        }
                    }
                }

                // Avoid doing group membership lookups if we don't need to.
                if (rules.any { it.callNumber is CallNumber.ContactGroup }) {
                    contactGroupIds = hashSetOf<GroupLookup>().apply {
                        for (lookupKey in contactLookupKeys) {
                            withContactGroupMemberships(context, lookupKey) {
                                it.toCollection(this)
                            }
                        }
                    }
                }
            } catch (e: SecurityException) {
                Log.w(TAG, "Permission denied when querying contacts and contact groups", e)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to query contacts and contact groups", e)
            }

            for (rule in rules) {
                val matches = rule.callNumber.matches(contactLookupKeys, contactGroupIds)
                        && rule.callType.matches(direction)
                        && rule.simSlot.matches(simSlot)

                if (matches) {
                    Log.i(TAG, "Matched rule: $rule")
                    return rule.action
                }
            }

            throw IllegalArgumentException("Call does not match any rule")
        }
    }
}
