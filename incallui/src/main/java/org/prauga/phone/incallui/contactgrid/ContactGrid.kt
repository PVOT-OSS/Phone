/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.incallui.contactgrid

import android.telephony.PhoneNumberUtils
import android.text.BidiFormatter
import android.text.TextDirectionHeuristics
import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.prauga.pvot.designsystem.theme.PvotSpacing
import kotlinx.coroutines.delay
import org.prauga.phone.dialer.lettertile.LetterTileDrawable
import org.prauga.phone.dialer.ui.ContactAvatar
import org.prauga.phone.dialer.ui.TestTags
import org.prauga.phone.incallui.R

/**
 * The caller's photo or letter. A spam call shows the spam sign over any photo; voicemail, a
 * business and a conference show their icon when there is no photo.
 */
@Composable
private fun CallAvatar(state: ContactGridState, size: Dp, modifier: Modifier = Modifier) {
    val type = state.contactType
    val icon =
        when (type) {
            LetterTileDrawable.TYPE_VOICEMAIL -> R.drawable.quantum_ic_voicemail_vd_theme_24
            LetterTileDrawable.TYPE_BUSINESS -> R.drawable.quantum_ic_business_vd_theme_24
            LetterTileDrawable.TYPE_CONFERENCE -> R.drawable.quantum_ic_group_vd_theme_24
            else -> null
        }
    when {
        type == LetterTileDrawable.TYPE_SPAM ->
            Image(
                painterResource(R.drawable.quantum_ic_report_vd_red_24),
                contentDescription = null,
                modifier = modifier.size(size),
            )
        state.photoUri == null && icon != null ->
            Box(
                modifier
                    .size(size)
                    .background(colorResource(R.color.letter_tile_default_color), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = colorResource(R.color.letter_tile_font_color),
                    modifier = Modifier.size(size / 2),
                )
            }
        else ->
            ContactAvatar(
                name = state.name.orEmpty(),
                photoUri = state.photoUri,
                colorKey = state.colorKey,
                size = size,
                modifier = modifier,
            )
    }
}

/** The top of the call screen: status, photo, name, and the timer or details under it. */
@Composable
fun ContactGrid(
    state: ContactGridState,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 96.dp,
) {
    Column(
        modifier = modifier.fillMaxWidth().testTag(TestTags.CONTACT_GRID),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
        ) {
            state.statusIcon?.let { icon ->
                val bitmap = remember(icon) { icon.toBitmap().asImageBitmap() }
                Image(bitmap, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Text(
                text = state.status.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
        }
        CallAvatar(state, avatarSize, Modifier.padding(vertical = PvotSpacing.S))
        Text(
            text =
                state.name
                    ?.let {
                        if (state.nameIsNumber)
                            PhoneNumberUtils.createTtsSpannable(
                                    BidiFormatter.getInstance()
                                        .unicodeWrap(it, TextDirectionHeuristics.LTR)
                                )
                                .toString()
                        else it
                    }
                    .orEmpty(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier =
                Modifier.padding(horizontal = PvotSpacing.L).testTag(TestTags.CONTACT_GRID_NAME),
        )
        state.bottom?.let { BottomLine(it, state.connectTimeMillis) }
        if (!state.isInMultiWindowMode) {
            state.callbackNumber?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BottomLine(info: BottomRow.Info, connectTimeMillis: Long?) {
    val elapsed by
        produceState<String?>(null, connectTimeMillis) {
            val connected = connectTimeMillis ?: return@produceState
            while (true) {
                value =
                    DateUtils.formatElapsedTime(
                        ((System.currentTimeMillis() - connected) / 1000).coerceAtLeast(0)
                    )
                delay(1000)
            }
        }
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.XS),
    ) {
        if (info.isSpamIconVisible)
            Icon(
                painterResource(R.drawable.ic_alert_triangle),
                null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp),
            )
        if (info.isWorkIconVisible)
            Icon(
                painterResource(R.drawable.ic_briefcase),
                null,
                tint = color,
                modifier = Modifier.size(16.dp),
            )
        if (info.isHdIconVisible || info.isHdAttemptingIconVisible) {
            Text(
                stringResource(R.string.incall_hd_badge),
                style = MaterialTheme.typography.labelSmall,
                color = if (info.isHdIconVisible) MaterialTheme.colorScheme.primary else color,
            )
        }
        if (info.isForwardIconVisible)
            Icon(
                painterResource(R.drawable.ic_arrow_forward_up),
                null,
                tint = color,
                modifier = Modifier.size(16.dp),
            )
        val label = info.label?.toString().orEmpty()
        val text =
            when {
                info.isTimerVisible && info.isForwardIconVisible && label.isNotEmpty() ->
                    stringResource(R.string.incall_label_and_timer, label, elapsed.orEmpty())
                info.isTimerVisible && info.isForwardIconVisible -> elapsed.orEmpty()
                info.isTimerVisible -> elapsed.orEmpty()
                else -> label
            }
        Text(
            text = if (info.isSpamIconVisible) text.uppercase() else text,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            modifier = Modifier.testTag(TestTags.CONTACT_GRID_BOTTOM),
        )
    }
}
