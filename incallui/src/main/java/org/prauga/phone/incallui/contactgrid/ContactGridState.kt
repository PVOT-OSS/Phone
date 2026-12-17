/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.incallui.contactgrid

import android.content.Context
import android.graphics.drawable.Drawable
import android.telecom.TelecomManager
import android.text.BidiFormatter
import android.text.TextDirectionHeuristics
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.prauga.phone.dialer.common.LogUtil
import org.prauga.phone.dialer.lettertile.LetterTileDrawable
import org.prauga.phone.incallui.R
import org.prauga.phone.incallui.incall.protocol.ContactPhotoType
import org.prauga.phone.incallui.incall.protocol.PrimaryCallState
import org.prauga.phone.incallui.incall.protocol.PrimaryInfo

/**
 * Who the call is with and how it is going, as Compose state. The same rules as the old contact
 * grid decide what shows: [TopRow] for the status line, [BottomRow] for the line under the name.
 */
class ContactGridState(private val context: Context) {

    private var primaryInfo = PrimaryInfo.empty()
    private var callState = PrimaryCallState.empty()

    /** "Calling via …", "On hold", "Call ended" and similar, or empty. */
    var status by mutableStateOf<CharSequence>("")
        private set

    var statusIcon by mutableStateOf<Drawable?>(null)
        private set

    var name by mutableStateOf<String?>(null)
        private set

    var nameIsNumber by mutableStateOf(false)
        private set

    var photoUri by mutableStateOf<String?>(null)
        private set

    var colorKey by mutableStateOf("")
        private set

    /** Spam, voicemail, business or conference: the avatar shows its icon, not a letter. */
    var contactType by mutableStateOf(LetterTileDrawable.TYPE_DEFAULT)
        private set

    var bottom by mutableStateOf<BottomRow.Info?>(null)
        private set

    /** When the call connected, in wall-clock millis, while the timer shows; otherwise null. */
    var connectTimeMillis by mutableStateOf<Long?>(null)
        private set

    /** "Your number is …" for emergency callbacks, or null. */
    var callbackNumber by mutableStateOf<String?>(null)
        private set

    var isInMultiWindowMode by mutableStateOf(false)

    fun setPrimary(primaryInfo: PrimaryInfo) {
        this.primaryInfo = primaryInfo
        update()
    }

    fun setCallState(callState: PrimaryCallState) {
        this.callState = callState
        update()
    }

    /**
     * What TalkBack announces for the screen: the status, the name and, when it matters, the line
     * under it.
     */
    fun accessibilityText(): List<CharSequence?> {
        val info = BottomRow.getInfo(context, callState, primaryInfo)
        return listOfNotNull(
            status,
            name,
            info.label.takeIf { info.shouldPopulateAccessibilityEvent },
        )
    }

    private fun update() {
        val top = TopRow.getInfo(context, callState, primaryInfo)
        status = top.label ?: ""
        statusIcon = top.icon
        name = primaryInfo.name()?.takeIf { it.isNotEmpty() }
        nameIsNumber = primaryInfo.nameIsNumber()
        photoUri = primaryInfo.photoUri()?.toString()
        contactType =
            LetterTileDrawable.getContactTypeFromPrimitives(
                callState.isVoiceMailNumber(),
                primaryInfo.isSpam(),
                primaryInfo.photoType() == ContactPhotoType.BUSINESS,
                TelecomManager.PRESENTATION_ALLOWED,
                callState.isConference(),
            )
        colorKey = primaryInfo.contactInfoLookupKey() ?: primaryInfo.number().orEmpty()
        val info = BottomRow.getInfo(context, callState, primaryInfo)
        bottom = info
        val wasTiming = connectTimeMillis != null
        connectTimeMillis = if (info.isTimerVisible) callState.connectTimeMillis() else null
        if (!wasTiming && connectTimeMillis != null)
            LogUtil.i("ContactGridState.update", "starting timer")
        callbackNumber =
            callState
                .callbackNumber()
                ?.takeIf { it.isNotEmpty() }
                ?.let {
                    context.getString(
                        R.string.contact_grid_callback_number,
                        BidiFormatter.getInstance().unicodeWrap(it, TextDirectionHeuristics.LTR),
                    )
                }
    }
}
