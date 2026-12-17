/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.callstats

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/** What the statistics do when the user acts. */
interface CallStatsActions {
    fun open(entry: CallStatsEntry, total: CallStatsDetails)

    fun copyNumber(number: String)

    fun editBeforeCall(number: String)

    fun pickRange()

    fun clearRange()

    fun sortByDuration(byDuration: Boolean)

    fun turnOnPermission()
}
