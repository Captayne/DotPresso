// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import java.util.Locale

enum class UiLanguage(val code: String) {
    DE("de"), EN("en");

    companion object {
        @Volatile var current = DE
        fun choose(saved: String?, systemLanguage: String): UiLanguage =
            entries.firstOrNull { it.code == saved } ?: if (systemLanguage == "de") DE else EN
    }
}

/** Both translations are supplied together; dynamic status text resolves in the current language. */
data class UiText(val de: String, val en: String) {
    fun resolve(): String = if (UiLanguage.current == UiLanguage.DE) de else en
    companion object { fun literal(text: String) = UiText(text, text) }
}

fun ui(de: String, en: String): String = UiText(de, en).resolve()

fun uiLocale(): Locale = Locale.forLanguageTag(UiLanguage.current.code)
