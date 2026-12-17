/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.contactsfragment

/** What the contacts tab does when the user taps something. */
interface ContactsActions {
    fun onContactClick(contact: ContactEntry)

    fun onAddContact()

    fun onTurnOnPermission()
}
