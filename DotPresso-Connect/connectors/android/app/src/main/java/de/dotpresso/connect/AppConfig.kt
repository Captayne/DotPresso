// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import de.dotpresso.connect.transport.IrcConfig
import de.dotpresso.connect.transport.TransportOptions
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AppConfig(
    val name: String = "DotPresso", val host: String = "irc.libera.chat", val port: Int = 6697,
    val nick: String = "DPConnect", val channel: String = "", val groupPassword: String = "",
    val account: String = "", val accountPassword: String = "",
    val rules: Map<Messenger, SourceRule> = Messenger.entries.associateWith { SourceRule() },
    val appRules: Map<String, AppRule> = emptyMap(),
    val legacyAppFallback: Boolean = true,
    val showChatInHeader: Boolean = false
) {
    fun transport(options: TransportOptions = TransportOptions()) = IrcConfig(host, port, nick, channel, groupPassword, account, accountPassword,
        options = options,
        clientName = "DotPresso Connect Android")
    override fun toString() = "AppConfig(redacted)"

    fun ruleFor(source: NotificationSource): SourceRule = when (source) {
        is AppSource -> appRules[source.packageName]?.rule
            ?: (if (legacyAppFallback) source.messenger?.let { rules[it] } else null)
            ?: SourceRule(allChats = true)
        is Messenger -> rules[source] ?: SourceRule()
        else -> SourceRule()
    }

    fun sourceFor(packageName: String, label: String? = null): AppSource = AppSource(packageName,
        label?.takeIf { it.isNotBlank() } ?: appRules[packageName]?.label?.takeIf { it.isNotBlank() }
            ?: Messenger.forPackage(packageName)?.title ?: packageName)

    /** Preserve old consent times; changing a package never expands legacy queued-message consent. */
    fun withAppSelection(edits: Map<String, AppRule>, now: Long): AppConfig {
        val changed = edits.filter { (pkg, value) ->
            val old = ruleFor(sourceFor(pkg))
            value.rule.copy(enabledSince = old.enabledSince) != old
        }.keys
        val next = edits.mapValues { (pkg, value) ->
            sourceFor(pkg) // Validate package IDs even if a caller bypasses the app picker.
            require(!value.rule.enabled || value.rule.allChats || value.rule.chats.any { it.isNotBlank() }) {
                ui("Für ${value.label} bitte Titel/Chats eingeben oder alle Benachrichtigungen freigeben.",
                    "For ${value.label}, enter titles/chats or allow all notifications.")
            }
            value.copy(rule = value.rule.copy(enabledSince =
                if (pkg in changed) now else ruleFor(sourceFor(pkg)).enabledSince))
        }
        val oldRules = rules.mapValues { (source, rule) ->
            // Legacy outbox entries do not identify their package variant. Hold them when
            // any variant's permission changes; never infer permission from a different app.
            if (source.packages.any { it in changed }) rule.copy(enabled = false) else rule
        }
        return copy(rules = oldRules, appRules = appRules + next, legacyAppFallback = false)
    }
}

/** Private on-device storage, authenticated with a key held by Android Keystore. */
class ConfigStore(context: Context) {
    private val app = context.applicationContext
    private val preferences = app.getSharedPreferences("connect-settings", Context.MODE_PRIVATE)
    private val aad = "DotPresso-Connect-Settings-v1".toByteArray(Charsets.UTF_8)

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val alias = "dotpresso-connect-settings-v1"
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
    }

    fun load(): AppConfig {
        val stored = preferences.getString("encrypted", null) ?: return legacy()
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        require(bytes.size >= 28)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        cipher.updateAAD(aad)
        return fromJson(JSONObject(String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8)))
    }

    fun save(config: AppConfig) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        cipher.updateAAD(aad)
        val encrypted = cipher.iv + cipher.doFinal(toJson(config).toString().toByteArray(Charsets.UTF_8))
        check(preferences.edit().putString("encrypted", Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit()) {
            "Settings could not be persisted."
        }
    }

    private fun legacy(): AppConfig {
        val old = app.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
        return AppConfig(host = old.getString("host", "irc.libera.chat").orEmpty(),
            port = old.getString("port", "6697")?.toIntOrNull() ?: 6697,
            nick = old.getString("nick", "DPConnect").orEmpty(),
            channel = old.getString("channel", "").orEmpty(), account = old.getString("account", "").orEmpty())
    }

    private fun toJson(c: AppConfig): JSONObject = JSONObject().apply {
        put("version", 2); put("name", c.name); put("host", c.host); put("port", c.port)
        put("nick", c.nick); put("channel", c.channel); put("groupPassword", c.groupPassword)
        put("account", c.account); put("accountPassword", c.accountPassword)
        put("legacyAppFallback", c.legacyAppFallback)
        put("showChatInHeader", c.showChatInHeader)
        put("sources", JSONObject().apply {
            c.rules.forEach { (source, rule) -> put(source.name, JSONObject().apply {
                put("enabled", rule.enabled); put("allChats", rule.allChats)
                put("chats", JSONArray(rule.chats.toList()))
                put("enabledSince", rule.enabledSince)
            }) }
        })
        put("apps", JSONObject().apply {
            c.appRules.forEach { (pkg, value) -> put(pkg, JSONObject().apply {
                put("label", value.label); put("enabled", value.rule.enabled)
                put("allChats", value.rule.allChats); put("chats", JSONArray(value.rule.chats.toList()))
                put("enabledSince", value.rule.enabledSince)
            }) }
        })
    }

    private fun fromJson(j: JSONObject): AppConfig {
        require(j.optInt("version") in 1..2)
        val sources = j.optJSONObject("sources") ?: JSONObject()
        return AppConfig(j.optString("name", "DotPresso"), j.getString("host"), j.getInt("port"),
            j.getString("nick"), j.getString("channel"), j.getString("groupPassword"),
            j.optString("account"), j.optString("accountPassword"), Messenger.entries.associateWith { source ->
                val r = sources.optJSONObject(source.name) ?: JSONObject()
                val chats = r.optJSONArray("chats") ?: JSONArray()
                SourceRule(r.optBoolean("enabled"), r.optBoolean("allChats"),
                    (0 until chats.length()).map { chats.getString(it) }.toSet(), r.optLong("enabledSince"))
            }, j.optJSONObject("apps")?.let { apps -> apps.keys().asSequence().associateWith { pkg ->
                val a = apps.getJSONObject(pkg)
                val chats = a.optJSONArray("chats") ?: JSONArray()
                AppSource(pkg, a.optString("label", pkg))
                AppRule(a.optString("label", pkg), SourceRule(a.optBoolean("enabled"),
                    a.optBoolean("allChats", true), (0 until chats.length()).map { chats.getString(it) }.toSet(),
                    a.optLong("enabledSince")))
            } } ?: emptyMap(), if (j.optInt("version") == 1) true else j.optBoolean("legacyAppFallback", false),
            j.optBoolean("showChatInHeader", false))
    }
}
