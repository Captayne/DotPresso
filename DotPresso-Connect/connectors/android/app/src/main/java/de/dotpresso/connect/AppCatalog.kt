// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Context
import android.content.Intent
import java.text.Collator
import org.json.JSONObject

/** App names/packages only. Never stores notification bodies or grants forwarding permission. */
object AppCatalog {
    private const val MAX_OBSERVED = 512
    private fun observed(context: Context): Map<String, String> = runCatching {
        val json = JSONObject(context.getSharedPreferences("connect-app-catalog", 0).getString("apps", "{}")!!)
        json.keys().asSequence().take(MAX_OBSERVED).associateWith { json.getString(it) }
    }.getOrDefault(emptyMap())

    fun label(context: Context, pkg: String): String = runCatching {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString().take(200)
    }.getOrElse { Messenger.forPackage(pkg)?.title ?: pkg }

    fun observe(context: Context, pkg: String): String {
        val title = label(context, pkg)
        if (pkg == context.packageName) return title
        val old = observed(context)
        if (old[pkg] == title || old.size >= MAX_OBSERVED && pkg !in old) return title
        val json = JSONObject().apply { (old + (pkg to title)).forEach { (key, value) -> put(key, value) } }
        context.getSharedPreferences("connect-app-catalog", 0).edit().putString("apps", json.toString()).apply()
        return title
    }

    /** Launchable apps, observed notification sources, saved selections and legacy families. */
    fun list(context: Context, config: AppConfig): List<AppSource> {
        val names = observed(context).toMutableMap()
        config.appRules.forEach { (pkg, value) -> names[pkg] = value.label }
        val pm = context.packageManager
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0).forEach {
            val pkg = it.activityInfo.packageName
            names[pkg] = label(context, pkg)
        }
        Messenger.entries.forEach { family ->
            val installed = family.packages.filter { runCatching { pm.getApplicationInfo(it, 0) }.isSuccess }
            if (installed.isEmpty()) names.putIfAbsent(family.packages.first(), family.title)
            else installed.forEach { names[it] = label(context, it) }
        }
        names.remove(context.packageName)
        val collator = Collator.getInstance()
        return names.map { (pkg, title) -> config.sourceFor(pkg, title) }.sortedWith { a, b ->
            collator.compare(a.title, b.title).takeIf { it != 0 } ?: a.packageName.compareTo(b.packageName)
        }
    }
}
