// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** Text and an actual colored light keep the state readable without relying on color alone. */
class ConnectionIndicator(context: Context, private val title: String, private val compact: Boolean) : LinearLayout(context) {
    private val dot = View(context)
    private val state = TextView(context)
    private var displayed: LinkHealth? = null
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    init {
        orientation = VERTICAL
        setPadding(dp(6), dp(6), dp(6), dp(6))
        minimumHeight = dp(48)
        val heading = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        heading.addView(dot, LayoutParams(dp(10), dp(10)).apply { setMargins(0, 0, dp(4), 0) })
        dot.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        heading.addView(TextView(context).apply {
            text = title; textSize = if (compact) 12f else 18f
            setTextColor(Color.rgb(45, 45, 45))
            maxLines = 1; ellipsize = TextUtils.TruncateAt.END
        }, LayoutParams(0, -2, 1f))
        addView(heading, LayoutParams(-1, -2))
        state.textSize = if (compact) 11f else 13f
        state.setTextColor(Color.DKGRAY)
        if (compact) { state.maxLines = 1; state.ellipsize = TextUtils.TruncateAt.END }
        addView(state, LayoutParams(-1, -2))
    }

    fun update(health: LinkHealth) {
        if (displayed == health) return
        displayed = health
        val color = when (health.light) {
            StatusLight.RED -> Color.rgb(191, 47, 47)
            StatusLight.AMBER -> Color.rgb(200, 136, 0)
            StatusLight.GREEN -> Color.rgb(30, 133, 63)
        }
        dot.background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
        state.text = if (compact) health.summary else "${health.summary} · ${health.detail}"
        val name = when (health.light) { StatusLight.RED -> ui("Rot", "Red"); StatusLight.AMBER -> ui("Gelb", "Amber"); StatusLight.GREEN -> ui("Grün", "Green") }
        contentDescription = "$title: $name, ${health.summary}. ${health.detail}"
    }
}
