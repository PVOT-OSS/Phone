/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

package org.prauga.phone.dialer.e2e

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.prauga.phone.dialer.R
import org.prauga.phone.dialer.testing.FakeCallSpec
import org.prauga.phone.dialer.testing.FakeCarrier
import org.prauga.phone.dialer.testing.FakeConnection
import org.prauga.phone.dialer.ui.TestTags
import org.prauga.phone.incallui.call.DialerCall
import org.prauga.phone.incallui.call.state.DialerCallState

@RunWith(AndroidJUnit4::class)
class RttCallTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val deviceRule = DeviceRule()
    private val toasts = ToastWatcher()

    @get:Rule
    val rules: RuleChain =
        RuleChain.outerRule(DefaultDialerRule())
            .around(FakeCarrierRule())
            .around(deviceRule)
            .around(toasts)

    @Test
    fun rttCallShowsTheChatAndCarriesTextBothWays() {
        FakeCarrier.ring(context, FakeCallSpec(CallTests.freshNumber(), rtt = true))
        val far = CallTests.waitForRinging()
        CallTests.answerRingingCall()
        val call = InCall.waitForState(DialerCallState.ACTIVE)
        waitForRtt(call)

        val input = findView("rtt_chat_input")
        far.typeRtt("hello from far")
        checkNotNull(
            deviceRule.device.wait(
                Until.findObject(By.textContains("hello from far")),
                CallTests.TIMEOUT_MILLIS,
            )
        ) {
            "far end's text not shown"
        }

        input.text = "hi there"
        CallTests.waitFor { far.readRtt().takeIf { it.contains("hi there") } }
    }

    @Test
    fun switchToRttAcceptedByTheFarEnd() {
        val (call, far) = connectedVoiceCall()

        InCall.onMain { call.sendRttUpgradeRequest() }
        CallTests.waitFor { if (far.rttRequestedByUser) true else null }
        far.acceptRttRequest()

        waitForRtt(call)
        far.typeRtt("ok")
        CallTests.waitFor { deviceRule.device.findObject(By.text("ok")) }
    }

    @Test
    fun switchToRttTurnedDownByTheFarEnd() {
        val (call, far) = connectedVoiceCall()

        InCall.onMain { call.sendRttUpgradeRequest() }
        CallTests.waitFor { if (far.rttRequestedByUser) true else null }
        far.rejectRttRequest()
        toasts.waitFor(context.getString(R.string.rtt_call_downgraded_toast))

        Thread.sleep(SETTLE_MILLIS)
        check(!InCall.onMain { call.isActiveRttCall }) { "call switched to RTT" }
        InCall.waitForState(DialerCallState.ACTIVE)
    }

    @Test
    fun farEndAsksForRttAndTheUserAccepts() {
        val (call, far) = connectedVoiceCall()

        far.requestRtt()
        findView("rtt_button_accept_request").click()

        CallTests.waitFor { far.rttRequestAccepted?.takeIf { it } }
        waitForRtt(call)
    }

    @Test
    fun farEndAsksForRttAndTheUserDeclines() {
        val (call, far) = connectedVoiceCall()

        far.requestRtt()
        findView("rtt_button_decline_request").click()

        CallTests.waitFor { far.rttRequestAccepted?.takeIf { !it } }
        check(!InCall.onMain { call.isActiveRttCall }) { "call switched to RTT" }
    }

    @Test
    fun switchToVoiceFromTheRttMenu() {
        val (call, far) = answeredRttCall()

        openMenu().click()

        CallTests.waitFor { if (!far.isRtt) true else null }
        CallTests.waitFor { if (InCall.onMain { !call.isActiveRttCall }) true else null }
        InCall.waitForState(DialerCallState.ACTIVE)
    }

    @Test
    fun farEndTurningRttOffLeavesAVoiceCall() {
        val (call, far) = answeredRttCall()

        far.stopRttFromFarEnd()
        toasts.waitFor(context.getString(R.string.rtt_call_downgraded_toast))

        CallTests.waitFor { if (InCall.onMain { !call.isActiveRttCall }) true else null }
        CallTests.waitFor {
            if (deviceRule.device.findObject(By.res(context.packageName, "rtt_chat_input")) == null)
                true
            else null
        }
        InCall.waitForState(DialerCallState.ACTIVE)
    }

    /**
     * Opens the RTT call's menu and returns its "Switch to voice" item. The chat opens the keyboard
     * as it appears, and a tap while the screen is still settling can miss, so tap again if needed.
     */
    private fun openMenu(): UiObject2 {
        val switchToVoice = By.text(context.getString(R.string.rtt_button_downgrade))
        repeat(MENU_ATTEMPTS) {
            deviceRule.device.waitForIdle()
            findView(TestTags.RTT_MENU).click()
            deviceRule.device.wait(Until.findObject(switchToVoice), MENU_WAIT_MILLIS)?.let {
                return it
            }
        }
        error("RTT menu did not open")
    }

    private fun answeredRttCall(): Pair<DialerCall, FakeConnection> {
        FakeCarrier.ring(context, FakeCallSpec(CallTests.freshNumber(), rtt = true))
        val far = CallTests.waitForRinging()
        CallTests.answerRingingCall()
        val call = InCall.waitForState(DialerCallState.ACTIVE)
        waitForRtt(call)
        findView("rtt_chat_input")
        return call to far
    }

    private fun connectedVoiceCall(): Pair<DialerCall, FakeConnection> {
        InCall.place(context, CallTests.freshNumber())
        InCall.waitForState(DialerCallState.DIALING)
        val far = CallTests.waitFor { FakeCarrier.connections.firstOrNull() }
        far.answerFromFarEnd()
        return InCall.waitForState(DialerCallState.ACTIVE) to far
    }

    private fun waitForRtt(call: DialerCall) =
        CallTests.waitFor { if (InCall.onMain { call.isActiveRttCall }) true else null }

    /**
     * The view with [id], or, for a Compose button, the one labelled with the string of that name.
     */
    private fun findView(id: String): UiObject2 {
        val label =
            context.resources
                .getIdentifier(id, "string", context.packageName)
                .takeIf { it != 0 }
                ?.let(context::getString)
        val selector =
            if (label != null) By.text(label)
            else By.res(Pattern.compile("(.*:id/)?$id"))
        return checkNotNull(
            deviceRule.device.wait(Until.findObject(selector), CallTests.TIMEOUT_MILLIS)
        ) {
            "$id not shown"
        }
    }

    private companion object {
        const val SETTLE_MILLIS = 1_500L
        const val MENU_ATTEMPTS = 3
        const val MENU_WAIT_MILLIS = 3_000L
    }
}
