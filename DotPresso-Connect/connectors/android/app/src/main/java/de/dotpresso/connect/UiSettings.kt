// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Only the language code is persisted here. Connection secrets remain in ConfigStore. */
object UiSettings {
    private var initialized = false

    fun initialize(context: Context) {
        if (initialized) return
        val saved = context.getSharedPreferences("connect-ui", Context.MODE_PRIVATE).getString("language", null)
        UiLanguage.current = UiLanguage.choose(saved, context.resources.configuration.locales[0].language)
        initialized = true
    }

    fun select(context: Context, language: UiLanguage) {
        check(context.getSharedPreferences("connect-ui", Context.MODE_PRIVATE).edit()
            .putString("language", language.code).commit())
        UiLanguage.current = language
    }

    fun wrap(context: Context): Context {
        initialize(context)
        val locale = uiLocale()
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration).apply { setLocale(locale) }
        return context.createConfigurationContext(configuration)
    }
}
