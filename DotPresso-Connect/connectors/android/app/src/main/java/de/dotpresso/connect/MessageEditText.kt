// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.ClipboardManager
import android.content.Context
import android.widget.EditText
import android.widget.Toast

/** Preserve supplied formatting when the user explicitly pastes into the message editor. */
class MessageEditText(context: Context) : EditText(context) {
    var onPaste: ((Boolean) -> Unit)? = null
    override fun onTextContextMenuItem(id: Int): Boolean {
        if (id != android.R.id.paste && id != android.R.id.pasteAsPlainText) return super.onTextContextMenuItem(id)
        return pasteClipboard(id == android.R.id.pasteAsPlainText)
    }

    fun pasteClipboard(plain: Boolean = false): Boolean {
        try {
            val clip = context.getSystemService(ClipboardManager::class.java).primaryClip
            val shared = SharedTextReader.clip(clip)
            if (shared == null) {
                Toast.makeText(context, ui("Kein Text in der Zwischenablage.", "No text on the clipboard."), Toast.LENGTH_SHORT).show()
                return true
            }
            insertShared(shared, plain)
        } catch (_: Exception) {
            Toast.makeText(context, ui("Zwischenablage konnte nicht als Text übernommen werden.", "Could not paste clipboard text."), Toast.LENGTH_SHORT).show()
        }
        return true
    }

    fun insertShared(shared: SharedText, plain: Boolean = false) {
        val content = if (plain) MessengerMarkdown.textOnly(shared.plain) else shared.markdown
        val start = selectionStart.coerceAtLeast(0); val end = selectionEnd.coerceAtLeast(0)
        val wholeDraft = minOf(start, end) == 0 && maxOf(start, end) == text.length
        text.replace(minOf(start, end), maxOf(start, end), content)
        onPaste?.invoke(wholeDraft)
        requestFocus()
    }
}
