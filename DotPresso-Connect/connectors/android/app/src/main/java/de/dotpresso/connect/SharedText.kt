// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.ClipData
import android.content.Intent
import android.text.Spanned
import android.text.style.CharacterStyle
import android.text.style.ParagraphStyle
import androidx.core.text.HtmlCompat

data class SharedText(val plain: String, val markdown: String, val formatted: Boolean) {
    override fun toString() = "SharedText(redacted)"
}

/** Reads supplied text only. Never resolves a stream, URI or external resource. */
object SharedTextReader {
    fun text(value: CharSequence?, html: String? = null): SharedText? {
        require((value?.length ?: 0) <= HtmlMarkdown.MAX_INPUT_CHARS &&
            (html?.length ?: 0) <= HtmlMarkdown.MAX_INPUT_CHARS) { "Shared text is too large." }
        val styled = value is Spanned && value.getSpans(0, value.length, Any::class.java).any {
            it is CharacterStyle || it is ParagraphStyle
        }
        val rich = html?.takeIf(String::isNotBlank) ?: if (styled)
            HtmlCompat.toHtml(value as Spanned, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE) else null
        val plain = value?.toString()?.takeIf(String::isNotBlank) ?: rich?.let(HtmlMarkdown::plain).orEmpty()
        val converted = rich?.let(HtmlMarkdown::convert)
        val body = converted?.takeIf(String::isNotBlank) ?: plain
        if (body.isBlank()) return null
        return SharedText(plain, MessengerMarkdown.textOnly(body), !converted.isNullOrBlank())
    }

    fun clip(clip: ClipData?): SharedText? {
        if (clip == null || clip.itemCount == 0) return null
        val item = clip.getItemAt(0)
        return text(item.text, item.htmlText)
    }

    fun intent(intent: Intent?): SharedText? = when (intent?.action) {
        Intent.ACTION_PROCESS_TEXT -> text(intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT))
        Intent.ACTION_SEND -> {
            val plain = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            val html = intent.getStringExtra(Intent.EXTRA_HTML_TEXT)
            if (plain != null || !html.isNullOrBlank()) text(plain, html) else clip(intent.clipData)
        }
        else -> null
    }
}

data class SharedOrigin(val app: String, val subject: String, val time: Long) {
    fun header() = printableHeader(app, subject, time)
    override fun toString() = "SharedOrigin(redacted)"
}
