/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.speeddial

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import org.prauga.phone.dialer.speeddial.database.SpeedDialEntry.Channel
import org.prauga.phone.dialer.speeddial.loader.SpeedDialUiItem

/** What the favorites tab does when the user acts. */
interface SpeedDialActions {
    /** Calls [channel]; [fromChooser] when the user picked it in the number chooser. */
    fun call(channel: Channel, fromChooser: Boolean = false)

    fun message(number: String)

    fun openContact(item: SpeedDialUiItem)

    fun addFavorite()

    fun star(item: SpeedDialUiItem)

    fun remove(item: SpeedDialUiItem)

    fun move(from: Int, to: Int)

    fun setDefaultChannel(item: SpeedDialUiItem, channel: Channel)

    fun turnOnPermission()

    /** Opens the app menu, from the avatar beside the quick dial title. */
    fun openAppMenu()
}
