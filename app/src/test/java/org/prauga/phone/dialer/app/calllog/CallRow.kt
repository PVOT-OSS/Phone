/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.app.calllog

import android.provider.CallLog.Calls
import org.prauga.phone.dialer.phonenumbercache.CallLogQuery

/** One call log row, in [CallLogQuery] column order. */
internal data class CallRow(
    val id: Long,
    val number: String,
    val date: Long,
    val type: Int = Calls.INCOMING_TYPE,
    val isRead: Int = 1,
    val features: Int = 0,
    val duration: Long = 30,
    val presentation: Int = Calls.PRESENTATION_ALLOWED,
    val name: String? = null,
)
