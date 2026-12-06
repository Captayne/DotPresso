// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.Activity
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Local UI and outbox only. Never sends a synthetic message to an external channel. */
class ComposerNavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private fun main(action: () -> Unit) = instrumentation.runOnMainSync(action)

    @Test(timeout = 45000)
    fun backAndSuccessfulSendRestoreNavigationWithoutLosingFailedDrafts() {
        assumeTrue(context.packageName == "de.dotpresso.connect.testlab")
        main {
            BridgeState.initialize(context)
            assertNull(ConnectionService.current)
            BridgeState.save(AppConfig())
            checkNotNull(BridgeState.outbox).discard()
            UiSettings.select(context, UiLanguage.EN)
        }
        val activity: Activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        instrumentation.waitForIdleSync()
        try {
            main {
                val root = activity.window.decorView.findViewWithTag<ViewGroup>("connect-root")
                val tabs = activity.window.decorView.findViewWithTag<View>("main-tabs")
                val draft = activity.window.decorView.findViewWithTag<EditText>("message-draft")
                val back = activity.window.decorView.findViewWithTag<Button>("message-back")
                fun insets(imeHeight: Int, visible: Boolean) {
                    ViewCompat.dispatchApplyWindowInsets(root, WindowInsetsCompat.Builder()
                        .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, 24, 0, 24))
                        .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, imeHeight))
                        .setVisible(WindowInsetsCompat.Type.ime(), visible).build())
                    // Perform native layout even when a mirrored/locked window defers traversal.
                    root.measure(View.MeasureSpec.makeMeasureSpec(root.width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(root.height, View.MeasureSpec.EXACTLY))
                    root.layout(root.left, root.top, root.right, root.bottom)
                }
                draft.setText("Unsent draft stays here")
                draft.requestFocus()
                // Phone Link can report a visible IME that occupies no space in this window.
                insets(0, true)
                assertEquals(View.VISIBLE, tabs.visibility)
                assertEquals(View.VISIBLE, back.visibility)
                assertTrue(back.performClick())
                assertFalse(draft.hasFocus())
                assertEquals("Unsent draft stays here", draft.text.toString())
                assertEquals(0, BridgeState.queuedCount)
                insets(0, false)
                assertEquals(View.GONE, back.visibility)

                draft.requestFocus()
                insets(300, true)
                assertEquals(View.GONE, tabs.visibility)
                assertEquals(View.VISIBLE, back.visibility)
                val position = IntArray(2).also(back::getLocationInWindow)
                val bottom = IntArray(2).also(root::getLocationInWindow)[1] + root.height - root.paddingBottom
                assertTrue("Back button was covered by IME", position[1] + back.height <= bottom)
                assertTrue(back.performClick())
                insets(0, false)
                assertEquals(View.VISIBLE, tabs.visibility)
                assertEquals("Unsent draft stays here", draft.text.toString())

                // Failed acceptance must keep both the text and the editing focus.
                draft.requestFocus()
                insets(0, true)
                val send = (draft.parent as ViewGroup).let { parent ->
                    (0 until parent.childCount).map(parent::getChildAt).filterIsInstance<Button>().single()
                }
                send.performClick() // Incomplete setup deliberately prevents queue acceptance.
                assertTrue(draft.hasFocus())
                assertEquals("Unsent draft stays here", draft.text.toString())
                assertEquals(0, BridgeState.queuedCount)

                // Accepted manual text leaves editing mode even when IRC is deliberately paused.
                BridgeState.launchConnection.pause()
                BridgeState.save(AppConfig(host = "irc.example.invalid", channel = "#test",
                    groupPassword = "synthetic-only"))
                send.performClick()
                insets(0, false)
                assertEquals("", draft.text.toString())
                assertFalse(draft.hasFocus())
                assertEquals(View.VISIBLE, tabs.visibility)
                assertEquals(View.GONE, back.visibility)
                assertEquals("Unsent draft stays here", checkNotNull(BridgeState.outbox).snapshot().single().text)
                assertNull(ConnectionService.current)
            }
        } finally {
            main {
                activity.finish()
                checkNotNull(BridgeState.outbox).discard()
                BridgeState.save(AppConfig())
            }
        }
    }
}
