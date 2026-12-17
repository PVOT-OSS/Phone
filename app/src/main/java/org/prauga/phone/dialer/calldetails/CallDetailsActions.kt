/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.calldetails

import android.telecom.PhoneAccountHandle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import org.prauga.phone.dialer.callrecord.CallRecording

/** What the call details screen can ask its activity to do. */
internal interface CallDetailsActions {
    fun back()

    fun callBack(video: Boolean)

    fun message()

    fun copyNumber()

    fun editNumber()

    fun delete()

    /** Blocks the number, or unblocks it; the screen asks before blocking. */
    fun setBlocked(block: Boolean) = Unit

    /**
     * Saves the number as a new contact, or adds it to an existing one when [newContact] is false.
     */
    fun addContact(newContact: Boolean) = Unit

    /** Sets a reminder to call back. */
    fun remind() = Unit

    /** Asks for a note, and whether it's urgent, before calling back. */
    fun callWithNote() = Unit

    /** Searches the web for the number. */
    fun lookUp() = Unit

    /** Always calls the contact with [account], or with null asks for a SIM every time. */
    fun setSimForCalls(account: PhoneAccountHandle?) = Unit

    /** Deletes one call; the screen asks first. */
    fun deleteCall(entry: CallDetailsEntryUi)

    fun showTranscript(entry: CallDetailsEntryUi)

    fun play(recording: CallRecording)

    fun recordingTime(recording: CallRecording): String
}
