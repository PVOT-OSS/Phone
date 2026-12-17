/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.ui

import androidx.compose.ui.graphics.ImageBitmap

/** What a [PhoneScaffold] draws over the theme background, under the content. */
sealed interface PhoneBackground {
    /** Nothing: the plain theme background, with the glass refracting the content under it. */
    data object Plain : PhoneBackground

    /**
     * A photo blurred once and dimmed, for a screen about it, such as a call with a contact's
     * picture.
     */
    data class Photo(val blurred: ImageBitmap?) : PhoneBackground
}
