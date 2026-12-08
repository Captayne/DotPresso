// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/** Fresh share entry point, including when the existing editor is already open. */
class ShareActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val incoming = intent
            val clip = incoming.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)
            val plain = if (incoming.action == Intent.ACTION_PROCESS_TEXT)
                incoming.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
            else incoming.getCharSequenceExtra(Intent.EXTRA_TEXT) ?: clip?.text
            val html = incoming.getStringExtra(Intent.EXTRA_HTML_TEXT) ?: clip?.htmlText
            require((plain?.length ?: 0) <= HtmlMarkdown.MAX_INPUT_CHARS &&
                (html?.length ?: 0) <= HtmlMarkdown.MAX_INPUT_CHARS)
            require(!plain.isNullOrBlank() || !html.isNullOrBlank())
            val source = callingPackage ?: referrer?.takeIf { it.scheme == "android-app" }?.host
            val next = Intent(this, MainActivity::class.java).setAction(incoming.action).setType(incoming.type)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(Intent.EXTRA_TEXT, plain).putExtra(Intent.EXTRA_PROCESS_TEXT, plain)
                .putExtra(Intent.EXTRA_HTML_TEXT, html)
                .putExtra(Intent.EXTRA_SUBJECT, incoming.getCharSequenceExtra(Intent.EXTRA_SUBJECT))
                .putExtra(Intent.EXTRA_TITLE, incoming.getCharSequenceExtra(Intent.EXTRA_TITLE))
                .putExtra(SOURCE_PACKAGE, source)
            startActivity(next)
        } catch (_: Exception) {
            Toast.makeText(this, ui("Bitte Text teilen (höchstens 1 Mi Zeichen).", "Please share text (maximum 1 Mi characters)."), Toast.LENGTH_LONG).show()
        }
        setResult(RESULT_CANCELED) // Processing never replaces text in the source application.
        finish()
    }
    companion object { const val SOURCE_PACKAGE = "de.dotpresso.connect.share.SOURCE_PACKAGE" }
}
