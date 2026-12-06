// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.app.NotificationManagerCompat
import androidx.core.widget.doAfterTextChanged
import java.util.Locale

data class AppSelectionEntry(val source: AppSource, val enabled: Boolean, val all: Boolean, val titles: String)
data class AppSelectionDraft(val entries: List<AppSelectionEntry>, val search: String, val selectedOnly: Boolean)

/** Local app selection. Edits are drafts until the explicit Save selection action succeeds. */
class AppSelectionView(private val activity: Activity, private val health: (AppSource) -> LinkHealth,
                       private val onSave: () -> Unit, private val onRefresh: () -> Unit) : LinearLayout(activity) {
    private data class Row(val source: AppSource, val view: LinearLayout, val enabled: CheckBox,
                           val indicator: ConnectionIndicator, val caption: TextView,
                           var all: Boolean, var titles: String)
    private val rows = linkedMapOf<String, Row>()
    private val list = LinearLayout(activity).apply { orientation = VERTICAL }
    private val access = TextView(activity)
    private val search = EditText(activity)
    private val selected = CheckBox(activity)
    val sources: List<AppSource> get() = rows.values.map { it.source }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float = 14f) = TextView(activity).apply {
        text = value; textSize = size; setPadding(0, dp(5), 0, dp(5))
        this@AppSelectionView.addView(this, LayoutParams(-1, -2))
    }
    private fun action(value: String, block: () -> Unit) = Button(activity).apply {
        text = value; isAllCaps = false; setOnClickListener { block() }
        this@AppSelectionView.addView(this, LayoutParams(-1, -2))
    }

    init {
        orientation = VERTICAL
        text(ui("Benachrichtigungen auswählen", "Select notifications"), 20f)
        text(ui("Apps anhaken und speichern: Verfügbare Android-Benachrichtigungstexte an DotPresso weiterleiten. Neue Quellen sind aus.",
            "Check apps and save to forward their available Android notification text to DotPresso. New sources are off."))
        text(ui("Keine vollständigen Chats. Offene WhatsApp-Chats und von Android ausgeblendete Inhalte können fehlen.",
            "Not complete chats. Open WhatsApp conversations and content hidden by Android may be missed."))
        addView(access, LayoutParams(-1, -2))
        action(ui("Benachrichtigungszugriff freigeben", "Allow notification access")) {
            val intent = if (Build.VERSION.SDK_INT >= 30)
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                    Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                    ComponentName(activity, MessengerNotifications::class.java).flattenToString())
            else Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            try { activity.startActivity(intent) } catch (_: Exception) {
                activity.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        action(ui("Auswahl speichern", "Save selection"), onSave).tag = "save-app-selection"
        text(ui("Änderungen gelten nach dem Speichern. Bestehende Chat-Freigaben bleiben erhalten; bei IRC-Abbruch werden freigegebene Texte verschlüsselt vorgemerkt.",
            "Changes apply after saving. Existing chat permissions are retained; approved text is queued with encryption while IRC is disconnected."))
        search.apply {
            hint = ui("App suchen …", "Search apps …"); contentDescription = hint
            tag = "app-search"; isSingleLine = true; isSaveEnabled = false
            inputType = InputType.TYPE_CLASS_TEXT
        }
        addView(search, LayoutParams(-1, -2))
        search.doAfterTextChanged { filter() }
        selected.text = ui("Nur angehakte Apps anzeigen", "Show checked apps only")
        addView(selected, LayoutParams(-1, -2))
        selected.setOnCheckedChangeListener { _, _ -> filter() }
        action(ui("App-Liste aktualisieren", "Refresh app list")) { onRefresh(); rebuild(snapshot()) }
        text(ui("App fehlt? Eine Benachrichtigung erzeugen lassen und aktualisieren. Dauerhafte Statusmeldungen und Gruppenübersichten werden ausgelassen.",
            "App missing? Let it post a notification and refresh. Ongoing status notifications and group summaries are skipped."))
        addView(list, LayoutParams(-1, -2))
        rebuild(null)
    }

    private fun rebuild(draft: AppSelectionDraft?) {
        val saved = draft?.entries?.associateBy { it.source.packageName }.orEmpty()
        val available = (AppCatalog.list(activity, BridgeState.config) + saved.values.map { it.source })
            .distinctBy { it.packageName }.sortedBy { it.title.lowercase(Locale.ROOT) }
        rows.clear(); list.removeAllViews()
        available.forEach { source ->
            val rule = BridgeState.config.ruleFor(source)
            val prior = saved[source.packageName]
            val frame = LinearLayout(activity).apply { orientation = VERTICAL; setPadding(0, dp(5), 0, dp(5)) }
            val line = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
            val checked = CheckBox(activity).apply {
                tag = "app-enabled:${source.packageName}"
                contentDescription = ui("Benachrichtigungen von ${source.title} weiterleiten", "Forward notifications from ${source.title}")
                isChecked = prior?.enabled ?: rule.enabled
            }
            val indicator = ConnectionIndicator(activity, source.title, compact = true)
            val caption = TextView(activity).apply { textSize = 11f; setPadding(dp(6), 0, dp(6), 0) }
            val row = Row(source, frame, checked, indicator, caption, prior?.all ?: rule.allChats,
                prior?.titles ?: rule.chats.joinToString("\n"))
            rows[source.packageName] = row
            line.addView(checked, LayoutParams(-2, -2))
            line.addView(indicator, LayoutParams(0, -2, 1f))
            line.addView(Button(activity).apply {
                text = "Filter"; isAllCaps = false; textSize = 12f
                tag = "app-filter:${source.packageName}"
                contentDescription = ui("Filter für ${source.title}", "Filter for ${source.title}")
                setOnClickListener { showFilter(row) }
            }, LayoutParams(-2, dp(48)))
            frame.addView(line); frame.addView(caption)
            list.addView(frame, LayoutParams(-1, -2))
            indicator.setOnClickListener {
                val state = health(source)
                AlertDialog.Builder(activity).setTitle(source.title + " · " + state.summary)
                    .setMessage(state.detail).setPositiveButton("OK", null).show()
            }
            checked.setOnCheckedChangeListener { _, enabled ->
                if (enabled && !row.all && row.titles.isBlank()) row.all = true
                caption(row); filter()
            }
            caption(row)
        }
        draft?.let { search.setText(it.search); selected.isChecked = it.selectedOnly }
        refresh(); filter()
    }

    private fun caption(row: Row) {
        val mode = if (row.all) ui("Alle Text-Benachrichtigungen", "All text notifications")
            else ui("Titel-/Chatfilter", "Title/chat filter")
        row.caption.text = "${row.source.packageName}\n$mode"
    }

    private fun showFilter(row: Row) {
        val content = LinearLayout(activity).apply { orientation = VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        content.addView(TextView(activity).apply {
            text = ui("Optional auf genaue Benachrichtigungs-, Chat- oder Kontakttitel begrenzen, je eine Zeile. Groß-/Kleinschreibung wird ignoriert. Für Gruppen deren Namen verwenden.",
                "Optionally restrict to exact notification, chat or contact titles, one per line. Matching ignores case. For groups, use the group name.")
        })
        val all = CheckBox(activity).apply {
            text = ui("Alle Text-Benachrichtigungen dieser App", "All text notifications from this app")
            isChecked = row.all
        }
        val titles = EditText(activity).apply {
            isSaveEnabled = false; minLines = 3; gravity = Gravity.TOP
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setText(row.titles); isEnabled = !row.all
            contentDescription = ui("Freigegebene Titel oder Chats", "Approved titles or chats")
            tag = "app-filter-titles"
        }
        content.addView(all); content.addView(titles)
        all.setOnCheckedChangeListener { _, checked -> titles.isEnabled = !checked }
        AlertDialog.Builder(activity).setTitle(row.source.title + " · Filter").setView(content)
            .setNegativeButton(ui("Abbrechen", "Cancel"), null)
            .setPositiveButton(ui("Filter übernehmen", "Apply filter")) { _, _ ->
                row.all = all.isChecked; row.titles = titles.text.toString(); caption(row)
            }.show()
    }

    private fun filter() {
        val query = search.text.toString().trim().lowercase(Locale.ROOT)
        rows.values.forEach { row ->
            row.view.visibility = if ((!selected.isChecked || row.enabled.isChecked) &&
                (query.isBlank() || (row.source.title + " " + row.source.packageName).lowercase(Locale.ROOT).contains(query))) VISIBLE else GONE
        }
    }

    fun snapshot() = AppSelectionDraft(rows.values.map {
        AppSelectionEntry(it.source, it.enabled.isChecked, it.all, it.titles)
    }, search.text.toString(), selected.isChecked)

    fun restore(draft: AppSelectionDraft) = rebuild(draft)

    fun edits(): Map<String, AppRule> = rows.mapValues { (_, row) ->
        AppRule(row.source.title, SourceRule(row.enabled.isChecked, row.all,
            row.titles.lines().map(String::trim).filter(String::isNotEmpty).toSet()))
    }

    fun refresh() {
        rows.values.forEach { it.indicator.update(health(it.source)) }
        val allowed = NotificationManagerCompat.getEnabledListenerPackages(activity).contains(activity.packageName)
        access.text = if (!allowed) ui("Benachrichtigungszugriff: noch nicht freigegeben", "Notification access: not granted")
        else when (BridgeState.notificationPhase) {
            LinkPhase.READY -> ui("Benachrichtigungszugriff: verbunden", "Notification access: connected")
            LinkPhase.CONNECTING -> ui("Benachrichtigungszugriff: wird verbunden …", "Notification access: connecting …")
            LinkPhase.OFFLINE -> ui("Benachrichtigungszugriff: getrennt", "Notification access: disconnected")
        }
    }
}
