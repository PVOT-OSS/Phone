/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.app.settings.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/** One choice in a [ChoiceRow]: the value stored for it and the label shown. */
data class Choice<T>(val value: T, val label: String)
