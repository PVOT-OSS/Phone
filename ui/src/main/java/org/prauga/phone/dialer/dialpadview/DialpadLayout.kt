/*
 * SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.dialpadview

import android.content.res.Configuration

/**
 * Where the main dialpad goes. In a landscape window it takes the end half of the screen, from top
 * to bottom, and what shows with it (quick dial, the dialpad's matches) keeps to the start half.
 */
object DialpadLayout {
    /** The share of the width left to the content beside the keys. */
    const val CONTENT_FRACTION = 0.5f

    /** Decided from the configuration, so the fragment, its screen and its neighbours agree. */
    @JvmStatic
    fun keysBeside(configuration: Configuration): Boolean =
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
}
