/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.app.calllog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/** What a call history list does when the user acts. */
interface CallHistoryActions {
    fun primaryAction(row: CallLogRowUi)

    fun rowAction(row: CallLogRowUi, action: RowAction)

    /** The row was opened; [playNow] when its play button opened it. Marks it as read. */
    fun opened(row: CallLogRowUi, playNow: Boolean = false)

    /** The open row was closed. */
    fun closed(row: CallLogRowUi) = Unit

    /** The row was swiped away: hide it, and delete it unless [undoDelete] follows. */
    fun deleteLater(group: CallLogGroup)

    fun undoDelete(group: CallLogGroup)

    /** Deletes the selected voicemails at once, after the user confirmed. */
    fun deleteSelected(groups: List<CallLogGroup>) = Unit

    /** Voicemails are being selected, or not any more; [exit] ends the selection. */
    fun selectionModeChanged(enabled: Boolean, exit: () -> Unit) = Unit

    fun block(row: CallLogRowUi)

    fun unblock(row: CallLogRowUi)

    fun turnOnPermission()

    /** The empty list's action: open the dialpad. */
    fun emptyAction()
}
