// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import de.dotpresso.connect.transport.InvitationCodec
import org.json.JSONObject
import java.net.URI
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class MainActivity : Activity() {
    private val launchOwner = Any()
    private val purple = Color.rgb(102, 51, 153)
    private lateinit var root: LinearLayout
    private lateinit var header: LinearLayout
    private lateinit var titleLabel: TextView
    private lateinit var titleRow: LinearLayout
    private lateinit var hostHint: TextView
    private lateinit var providerOverview: LinearLayout
    private lateinit var tabRow: LinearLayout
    private lateinit var protocolToggle: Button
    private lateinit var queueButton: Button
    private lateinit var pages: FrameLayout
    private lateinit var status: TextView
    private lateinit var ircDot: View
    private lateinit var connect: Button
    private lateinit var message: EditText
    private lateinit var send: Button
    private lateinit var editorBack: Button
    private lateinit var composerActions: LinearLayout
    private lateinit var sharedSource: TextView
    private var sharedOrigin: SharedOrigin? = null
    private lateinit var history: LinearLayout
    private lateinit var chatPage: LinearLayout
    private lateinit var historyScroll: ScrollView
    private lateinit var diagnostic: TextView
    private lateinit var diagnosticScroll: ScrollView
    private lateinit var appPicker: AppSelectionView
    private lateinit var invite: EditText
    private lateinit var invitePin: EditText
    private lateinit var importButton: Button
    private lateinit var showChatInHeader: CheckBox
    private val tabs = mutableListOf<Button>()
    private val pageViews = mutableListOf<View>()
    private val fields = linkedMapOf<String, EditText>()
    private val overviewIndicators = linkedMapOf<String, ConnectionIndicator>()
    private val sourceAvailability = mutableMapOf<String, ProviderAppState>()
    private var overviewSignature = ""
    private var keyboardVisible = false
    private var selectedTab = 0
    private var pendingPermissionConfig: AppConfig? = null
    private var shownHistoryCount = -1
    private var shownHistoryId = ""
    private val listener: (BridgeEvent) -> Unit = { render() }

    private data class ScreenDraft(val fields: Map<String, String>, val apps: AppSelectionDraft,
        val invitation: String, val pin: String, val pendingPermission: AppConfig?,
        val message: String, val tab: Int, val origin: SharedOrigin?, val showChat: Boolean) {
        override fun toString() = "ScreenDraft(redacted)"
    }

    override fun attachBaseContext(newBase: Context) { super.attachBaseContext(UiSettings.wrap(newBase)) }

    @Suppress("DEPRECATION")
    override fun onRetainNonConfigurationInstance(): Any = ScreenDraft(
        fields.mapValues { it.value.text.toString() }, appPicker.snapshot(), if (::invite.isInitialized) invite.text.toString() else "",
        if (::invitePin.isInitialized) invitePin.text.toString() else "", pendingPermissionConfig,
        message.text.toString(), selectedTab, sharedOrigin, showChatInHeader.isChecked)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun row() = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private fun label(parent: LinearLayout, text: String, size: Float = 14f): TextView =
        TextView(this).apply {
            this.text = text; textSize = size
            setPadding(0, dp(5), 0, dp(5))
            parent.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
    private fun button(parent: LinearLayout, text: String, action: () -> Unit): Button =
        Button(this).apply {
            this.text = text; isAllCaps = false
            parent.addView(this, LinearLayout.LayoutParams(-1, -2))
            setOnClickListener { action() }
        }
    private fun edit(parent: LinearLayout, title: String, value: String = "",
                     secret: Boolean = false, lines: Int = 1): EditText {
        label(parent, title)
        return EditText(this).apply {
            id = View.generateViewId()
            isSaveEnabled = false
            inputType = InputType.TYPE_CLASS_TEXT or when {
                secret -> InputType.TYPE_TEXT_VARIATION_PASSWORD
                lines > 1 -> InputType.TYPE_TEXT_FLAG_MULTI_LINE
                else -> InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            }
            isSingleLine = lines == 1
            if (secret) transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
            minLines = lines
            imeOptions = imeOptions or EditorInfo.IME_FLAG_NO_FULLSCREEN
            if (secret) importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
            setText(value)
            contentDescription = title
            parent.addView(this, LinearLayout.LayoutParams(-1, -2))
        }
    }
    private fun scrollPage(): Pair<ScrollView, LinearLayout> {
        val content = column().apply { setPadding(dp(16), dp(10), dp(16), dp(16)) }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(content) }
        return scroll to content
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BridgeState.initialize(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        root = column().apply {
            setBackgroundColor(Color.WHITE)
            isFocusableInTouchMode = true
            tag = "connect-root"
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            // Remote/hardware keyboards may report IME visibility without occupying
            // space in this window. Keep navigation reachable in that case.
            keyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime()) && ime.bottom > bars.bottom
            val compact = keyboardVisible &&
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            val typingMessage = keyboardVisible && selectedTab == 0
            if (::header.isInitialized) header.visibility = if (compact) View.GONE else View.VISIBLE
            if (::titleLabel.isInitialized) titleLabel.visibility = if (typingMessage) View.GONE else View.VISIBLE
            if (::titleRow.isInitialized) titleRow.visibility = if (typingMessage) View.GONE else View.VISIBLE
            if (::hostHint.isInitialized) hostHint.visibility = if (keyboardVisible) View.GONE else View.VISIBLE
            if (::providerOverview.isInitialized) providerOverview.visibility = if (keyboardVisible) View.GONE else View.VISIBLE
            if (::tabRow.isInitialized) tabRow.visibility = if (compact || typingMessage) View.GONE else View.VISIBLE
            if (::protocolToggle.isInitialized) protocolToggle.visibility = if (typingMessage) View.GONE else View.VISIBLE
            if (::queueButton.isInitialized) queueButton.visibility = if (typingMessage) View.GONE else View.VISIBLE
            refreshEditorBack()
            if (::chatPage.isInitialized) chatPage.post {
                fitComposer()
                scrollConversationToEnd()
            }
            if (keyboardVisible && selectedTab != 0) {
                view.post {
                    currentFocus?.let { focused ->
                        focused.requestRectangleOnScreen(Rect(0, 0, focused.width, focused.height), false)
                    }
                }
            }
            WindowInsetsCompat.CONSUMED
        }
        setContentView(root)
        header = column().apply { setPadding(dp(16), dp(8), dp(16), 0) }
        root.addView(header)
        titleRow = row()
        header.addView(titleRow)
        titleLabel = label(titleRow, "DotPresso Connect", 23f).apply {
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            setTextColor(purple); setTypeface(null, Typeface.BOLD)
        }
        titleRow.addView(Button(this).apply {
            text = "DE / EN"; isAllCaps = false; textSize = 12f; tag = "ui-language"
            contentDescription = ui("Sprache: Deutsch. Zu Englisch wechseln.", "Language: English. Switch to German.")
            setOnClickListener {
                try {
                    UiSettings.select(this@MainActivity, if (UiLanguage.current == UiLanguage.DE) UiLanguage.EN else UiLanguage.DE)
                    ConnectionService.current?.refreshLanguage()
                    recreate()
                } catch (_: Exception) { toast(ui("Sprache konnte nicht gespeichert werden.", "Could not save the language.")) }
            }
        }, LinearLayout.LayoutParams(-2, dp(48)))
        hostHint = label(header, ui("DotPresso für Windows entdecken ›", "Discover DotPresso for Windows ›"), 12f).apply {
            setTextColor(purple)
            minimumHeight = dp(36)
            gravity = Gravity.CENTER_VERTICAL
            contentDescription = ui("DotPresso für Windows entdecken. Informationen und Download öffnen.", "Discover DotPresso for Windows. Open information and downloads.")
            setOnClickListener { showHostInfo() }
        }
        val connectionRow = row()
        header.addView(connectionRow)
        ircDot = View(this)
        connectionRow.addView(ircDot, LinearLayout.LayoutParams(dp(12), dp(12)).apply { setMargins(0, 0, dp(8), 0) })
        ircDot.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        status = TextView(this).apply { textSize = 14f }
        status.setOnClickListener {
            val health = ircHealth(BridgeState.ircPhase, BridgeState.connectionError)
            AlertDialog.Builder(this).setTitle("DotPresso IRC · ${health.summary}").setMessage(health.detail)
                .setPositiveButton("OK", null).show()
        }
        connectionRow.addView(status, LinearLayout.LayoutParams(0, -2, 1f))
        connect = Button(this).apply { isAllCaps = false; setOnClickListener { toggleConnection() } }
        connectionRow.addView(connect, LinearLayout.LayoutParams(-2, -2))
        providerOverview = column()
        header.addView(providerOverview, LinearLayout.LayoutParams(-1, -2))
        tabRow = row().apply { tag = "main-tabs" }
        root.addView(tabRow)
        listOf(ui("Nachrichten", "Messages"), "Apps", ui("Einrichtung", "Setup")).forEachIndexed { index, text ->
            val tab = Button(this).apply {
                this.text = text; textSize = 12f; isAllCaps = false
                setPadding(0, 0, 0, 0)
                setOnClickListener { selectTab(index, true) }
            }
            tabs.add(tab)
            tabRow.addView(tab, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        pages = FrameLayout(this)
        root.addView(pages, LinearLayout.LayoutParams(-1, 0, 1f))
        buildMessages()
        buildApps()
        buildSetup()
        @Suppress("DEPRECATION") val retained = lastNonConfigurationInstance as? ScreenDraft
        retained?.let { draft ->
            draft.fields.forEach { (key, value) -> fields[key]?.setText(value) }
            appPicker.restore(draft.apps)
            invite.setText(draft.invitation); invitePin.setText(draft.pin)
            pendingPermissionConfig = draft.pendingPermission
            sharedOrigin = draft.origin
            showChatInHeader.isChecked = draft.showChat
        }
        pageViews.forEach { pages.addView(it, FrameLayout.LayoutParams(-1, -1)) }
        message.setText(retained?.message ?: savedInstanceState?.getString("draft").orEmpty())
        renderSharedSource()
        selectTab(retained?.tab ?: savedInstanceState?.getInt("tab") ?: 0)
        if (savedInstanceState == null) acceptIntent(intent)
        render()
    }

    private fun buildMessages() {
        val page = column().apply { setPadding(dp(12), 0, dp(12), dp(8)) }
        chatPage = page
        pageViews.add(page)
        queueButton = button(page, ui("Warteschlange", "Outbox")) { showQueue() }.apply {
            textSize = 12f; minHeight = 0; minimumHeight = 0
        }
        val viewport = FrameLayout(this)
        page.addView(viewport, LinearLayout.LayoutParams(-1, 0, 1f))
        history = column()
        historyScroll = ScrollView(this).apply { isFillViewport = true; addView(history) }
        viewport.addView(historyScroll, FrameLayout.LayoutParams(-1, -1))
        diagnostic = TextView(this).apply { textSize = 12f; setTextIsSelectable(true) }
        diagnosticScroll = ScrollView(this).apply { addView(diagnostic); visibility = View.GONE }
        viewport.addView(diagnosticScroll, FrameLayout.LayoutParams(-1, -1))
        viewport.addOnLayoutChangeListener { _, _, top, _, bottom, _, oldTop, _, oldBottom ->
            if (bottom - top != oldBottom - oldTop) viewport.post { scrollConversationToEnd() }
        }
        protocolToggle = button(page, ui("Verbindungsprotokoll / Nachrichten", "Connection log / Messages")) {
            val showLog = diagnosticScroll.visibility != View.VISIBLE
            diagnosticScroll.visibility = if (showLog) View.VISIBLE else View.GONE
            historyScroll.visibility = if (showLog) View.GONE else View.VISIBLE
        }.apply { textSize = 11f; minHeight = 0; minimumHeight = 0 }
        sharedSource = label(page, "", 12f).apply {
            visibility = View.GONE; tag = "shared-source"; maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            setOnClickListener { sharedOrigin = null; renderSharedSource() }
        }
        composerActions = row()
        page.addView(composerActions, LinearLayout.LayoutParams(-1, -2))
        editorBack = button(composerActions, ui("‹ Zurück", "‹ Back")) { dismissMessageEditor() }.apply {
            tag = "message-back"; visibility = View.GONE
            textSize = 13f; gravity = Gravity.CENTER_VERTICAL or Gravity.START
            contentDescription = ui("Tastatur schließen und Navigation anzeigen", "Close keyboard and show navigation")
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        button(composerActions, ui("Einfügen", "Paste")) { (message as MessageEditText).pasteClipboard() }.apply {
            tag = "message-paste"; textSize = 13f
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val composer = row()
        page.addView(composer, LinearLayout.LayoutParams(-1, -2))
        message = MessageEditText(this).apply {
            id = View.generateViewId(); isSaveEnabled = false
            tag = "message-draft"
            hint = ui("Nachricht an DotPresso …", "Message to DotPresso …")
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            imeOptions = imeOptions or EditorInfo.IME_FLAG_NO_FULLSCREEN
            minLines = 2; maxHeight = dp(200); gravity = Gravity.TOP
            isVerticalScrollBarEnabled = true
            setOnFocusChangeListener { _, _ -> refreshEditorBack() }
            onPaste = { wholeDraft ->
                sharedOrigin = if (wholeDraft) SharedOrigin(ui("Zwischenablage", "Clipboard"),
                    ui("Auswahl", "Selection"), System.currentTimeMillis()) else null
                renderSharedSource()
            }
        }
        composer.addView(message, LinearLayout.LayoutParams(0, -2, 1f))
        send = Button(this).apply { text = ui("Senden", "Send"); isAllCaps = false; setOnClickListener { sendManual() } }
        composer.addView(send, LinearLayout.LayoutParams(-2, -2))
        page.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> fitComposer() }
    }

    private fun fitComposer() {
        if (!::message.isInitialized || chatPage.height == 0) return
        val available = chatPage.height - chatPage.paddingTop - chatPage.paddingBottom -
            (if (protocolToggle.visibility == View.VISIBLE) protocolToggle.height else 0) -
            (if (queueButton.visibility == View.VISIBLE) queueButton.height else 0) -
            composerActions.height - (if (sharedSource.visibility == View.VISIBLE) sharedSource.height else 0)
        val cap = minOf(dp(200), maxOf(dp(48), (available * 0.45f).toInt()))
        val padding = message.compoundPaddingTop + message.compoundPaddingBottom
        val lines = ((cap - padding) / message.lineHeight.coerceAtLeast(1)).coerceAtLeast(1)
        val maxHeight = lines * message.lineHeight + padding
        val minLines = if (keyboardVisible && resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) 1 else minOf(2, lines)
        if (message.minLines != minLines) message.minLines = minLines
        if (message.maxHeight != maxHeight) message.maxHeight = maxHeight
    }

    private fun scrollConversationToEnd() {
        historyScroll.scrollTo(0, history.height)
        diagnosticScroll.scrollTo(0, diagnostic.height)
    }

    private fun refreshEditorBack() {
        if (!::editorBack.isInitialized || !::message.isInitialized) return
        editorBack.visibility = if (selectedTab == 0 && (message.hasFocus() || keyboardVisible)) View.VISIBLE else View.GONE
    }

    private fun renderSharedSource() {
        if (!::sharedSource.isInitialized) return
        sharedSource.visibility = if (sharedOrigin == null) View.GONE else View.VISIBLE
        sharedSource.text = sharedOrigin?.let {
            ui("Quelle: ${it.app} · ${it.subject} (antippen zum Entfernen)",
                "Source: ${it.app} · ${it.subject} (tap to remove)")
        }.orEmpty()
    }

    /** Leave the editor without saving, sending or discarding an unsent draft. */
    private fun dismissMessageEditor() {
        getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(message.windowToken, 0)
        message.clearFocus()
        root.requestFocus()
        refreshEditorBack()
        ViewCompat.requestApplyInsets(root)
    }

    private fun buildApps() {
        val (scroll, content) = scrollPage()
        pageViews.add(scroll)
        appPicker = AppSelectionView(this, ::currentProviderHealth,
            onSave = { if (saveConfiguration()) toast(ui("App-Auswahl gespeichert.", "App selection saved.")) },
            onRefresh = { sourceAvailability.clear() })
        content.addView(appPicker, LinearLayout.LayoutParams(-1, -2))
    }

    private fun buildSetup() {
        val (scroll, content) = scrollPage()
        pageViews.add(scroll)
        label(content, ui("DotPresso einrichten", "Set up DotPresso"), 20f)
        button(content, ui("DotPresso für Windows · Info und Download", "DotPresso for Windows · Info and download")) { showHostInfo() }
        label(content, ui("Einladung von DotPresso per QR-Code, E-Mail-Text oder Datei übernehmen. Das ist die Verbindung zum Drucker, keine Messenger-Anmeldung.", "Import a DotPresso invitation from a QR code, email text or file. This connects to your printer host, not a Messenger account."))
        button(content, ui("DotPresso-Einladung scannen", "Scan DotPresso invitation")) { scanInvitation() }
        button(content, ui("Einladung aus Datei öffnen", "Open invitation file")) {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).setType("text/*")
                .addCategory(Intent.CATEGORY_OPENABLE), FILE_REQUEST)
        }
        button(content, ui("Einladung aus Zwischenablage einfügen", "Paste invitation from clipboard")) {
            val clip = getSystemService(ClipboardManager::class.java).primaryClip
            val text = if (clip != null && clip.itemCount > 0) clip.getItemAt(0).coerceToText(this).toString() else ""
            populateInvitation(text)
        }
        invite = edit(content, ui("Einladungscode oder E-Mail-Text (DPINV1)", "Invitation code or email text (DPINV1)"), lines = 3)
        invitePin = edit(content, ui("PIN zur Einladung", "Invitation PIN"), secret = true)
        importButton = button(content, ui("Einladung übernehmen", "Import invitation")) { importInvitation() }
        label(content, ui("Oder Zugangsdaten direkt eintragen", "Or enter the connection details directly"), 18f)
        val c = BridgeState.config
        fun field(key: String, title: String, value: String, secret: Boolean = false) {
            fields[key] = edit(content, title, value, secret).apply { tag = "setup-$key" }
        }
        field("name", ui("Name dieser Verbindung", "Connection name"), c.name)
        field("host", ui("IRC-Server", "IRC server"), c.host)
        field("port", ui("TLS-Port", "TLS port"), c.port.toString())
        fields.getValue("port").inputType = InputType.TYPE_CLASS_NUMBER
        field("nick", ui("Eigener Nick für dieses Smartphone", "Your own nickname for this phone"), c.nick)
        field("channel", ui("Kanal (# oder ##)", "Channel (# or ##)"), c.channel)
        field("groupPassword", ui("Gruppenpasswort, z. B. aus deiner E-Mail", "Group password, for example from your email"), c.groupPassword, true)
        label(content, ui("Optional: eigenes registriertes IRC-Konto", "Optional: your own registered IRC account"))
        field("account", ui("IRC-Kontoname (SASL)", "IRC account name (SASL)"), c.account)
        field("accountPassword", ui("IRC-Kontopasswort", "IRC account password"), c.accountPassword, true)
        label(content, ui("Herkunft der Nachrichten", "Message source header"), 18f)
        showChatInHeader = CheckBox(this).apply {
            text = ui("Chat-/Gruppenname in der Kopfzeile anzeigen", "Show chat/group name in the header")
            isChecked = c.showChatInHeader; tag = "show-chat-in-header"
        }
        content.addView(showChatInHeader, LinearLayout.LayoutParams(-1, -2))
        label(content, ui("App und Absender stehen in jeder Nachricht. Änderungen gelten nach dem Speichern für neu übernommene Texte.",
            "Every message includes its app and sender. Save to apply this choice to newly captured text."), 12f)
        button(content, ui("Einrichtung speichern", "Save setup")) {
            if (saveConfiguration()) toast(ui("Einrichtung gespeichert.", "Setup saved."))
        }
        label(content, ui("Zugangsdaten werden verschlüsselt auf diesem Gerät gespeichert. Änderungen der Verbindung gelten beim nächsten Verbinden. Zum Drucken muss die Windows-Seite „On Air“ sein.", "Connection details are encrypted on this device. Connection changes apply when you next connect. The Windows host must be “On Air” to print."))
    }

    private fun configuration(): AppConfig {
        fun text(key: String) = fields.getValue(key).text.toString()
        return BridgeState.config.copy(name = text("name").trim().ifEmpty { "DotPresso" },
            host = text("host").trim(), port = text("port").toIntOrNull() ?: 0,
            nick = text("nick").trim(), channel = text("channel").trim(),
            groupPassword = text("groupPassword"), account = text("account").trim(),
            accountPassword = text("accountPassword"), showChatInHeader = showChatInHeader.isChecked)
            .withAppSelection(appPicker.edits(), System.currentTimeMillis())
    }

    private fun saveConfiguration(): Boolean = try {
        BridgeState.save(configuration())
        autoConnect()
        true
    } catch (e: IllegalArgumentException) {
        toast(e.message ?: ui("Bitte die App-Auswahl prüfen.", "Please check the app selection."))
        false
    } catch (_: Exception) {
        toast(ui("Einstellungen konnten nicht gespeichert werden.", "Could not save settings."))
        false
    }

    private fun toggleConnection() {
        if (BridgeState.ready || BridgeState.connecting || ConnectionService.current != null) {
            ConnectionService.stop(this)
            return
        }
        val c = try {
            val value = configuration()
            value.transport().validate()
            BridgeState.save(value)
            value
        } catch (e: Exception) {
            selectTab(2, true)
            AlertDialog.Builder(this).setTitle(ui("Einrichtung prüfen", "Check setup"))
                .setMessage(if (e is IllegalArgumentException) e.message else ui("Zugangsdaten konnten nicht gespeichert werden.", "Could not save the connection details."))
                .setPositiveButton("OK", null).show()
            return
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            pendingPermissionConfig = c
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_REQUEST)
        } else startConnection(c)
    }

    private fun startConnection(c: AppConfig) {
        try { ConnectionService.start(this, c) } catch (_: Exception) {
            toast(ui("Verbindung konnte nicht gestartet werden.", "Could not start the connection."))
        }
    }

    private fun autoConnect() {
        val saved = BridgeState.config
        val configured = runCatching { saved.transport().validate() }.isSuccess && BridgeState.outbox != null
        val active = BridgeState.ready || BridgeState.connecting || ConnectionService.current != null ||
            pendingPermissionConfig != null
        if (BridgeState.launchConnection.shouldConnect(configured, active)) startConnection(saved)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == NOTIFICATION_REQUEST) {
            pendingPermissionConfig?.let(::startConnection)
            pendingPermissionConfig = null
        }
    }

    private fun sendManual() {
        val text = message.text.toString()
        if (text.isBlank()) return
        if (BridgeState.enqueueManual(text, ui("Du", "You"), sharedOrigin)) {
            message.text.clear()
            sharedOrigin = null; renderSharedSource()
            dismissMessageEditor()
        } else {
            toast(ui("Nicht vorgemerkt. Einrichtung und Warteschlange prüfen. Dein gesamter Entwurf bleibt erhalten.", "Not queued. Check setup and outbox capacity. Your entire draft is retained."))
        }
        render()
    }

    private fun showQueue() {
        val queue = BridgeState.outbox
        if (queue == null) {
            AlertDialog.Builder(this).setTitle(ui("Warteschlange", "Outbox"))
                .setMessage(BridgeState.outboxError ?: ui("Warteschlange ist nicht verfügbar.", "The outbox is unavailable."))
                .setPositiveButton("OK", null).show()
            return
        }
        val items = queue.snapshot()
        val uncertain = items.count { it.state == DeliveryState.UNCERTAIN }
        val held = items.count { !it.allowedBy(BridgeState.config) }
        val explanation = ui("${items.size} Nachrichten gespeichert.\n$uncertain mit unklarem Sendestatus.\n", "${items.size} messages stored.\n$uncertain with uncertain delivery.\n") +
            ui("$held durch andere Ziele oder geänderte App-Freigaben zurückgehalten.\n\n", "$held held by different destinations or changed app permissions.\n\n") +
            ui("Wartende Nachrichten werden automatisch nachgeliefert. Bei unklarem Status könnte die Nachricht bereits angekommen sein. ", "Waiting messages are forwarded automatically. An uncertain message may already have arrived. ") +
            ui("Bitte zuerst auf der Windows-Seite prüfen. Eine erneute Freigabe kann doppelt drucken.\n\n", "Check the Windows host first. Retrying may print a duplicate.\n\n") +
            ui("„Trennen“ pausiert das Senden für diese geöffnete Sitzung. Beim nächsten Öffnen wird automatisch verbunden. ", "“Disconnect” pauses sending for this opening. Reopening the app connects automatically. ") +
            ui("Freigegebene App-Benachrichtigungen werden weiter lokal gesammelt. ", "Approved app notifications continue to be captured locally. ") +
            ui("Nach dem WhatsApp-Erkennungsupdate werden ältere sichtbare WhatsApp-Meldungen nur über „Ältere prüfen“ nach Auswahl übernommen; gespeicherte Sendungen bleiben erhalten.",
                "After the WhatsApp identity update, older visible WhatsApp notifications require selection via “Review older”; stored sends are retained.")
        val dialog = AlertDialog.Builder(this).setTitle(ui("Verschlüsselte Warteschlange", "Encrypted outbox"))
            .setMessage(explanation).setPositiveButton(ui("Schließen", "Close"), null)
        if (uncertain > 0) dialog.setNeutralButton(ui("Unklare erneut freigeben", "Retry uncertain messages")) { _, _ ->
            changeQueue(ui("Unklare Sendungen erneut freigeben?", "Retry messages with uncertain delivery?"), ui("Bereits angekommene Nachrichten könnten doppelt gedruckt werden.", "Messages that already arrived may print twice.")) {
                queue.retryUncertain()
            }
        } else dialog.setNeutralButton(ui("Ältere prüfen …", "Review older …")) { _, _ -> reviewOlderNotifications() }
        if (items.isNotEmpty()) dialog.setNegativeButton(ui("Alle verwerfen …", "Discard all …")) { _, _ ->
            changeQueue(ui("Gespeicherte Nachrichten verwerfen?", "Discard stored messages?"), ui("Alle ${items.size} vorgemerkten Nachrichten werden auf diesem Gerät gelöscht.", "All ${items.size} queued messages will be deleted from this device.")) {
                queue.discard()
            }
        }
        dialog.show()
    }

    private fun reviewOlderNotifications() {
        val older = MessengerNotifications.olderVisibleNotifications()
        if (older.isEmpty()) {
            toast(ui("Keine älteren, noch sichtbaren und freigegebenen Benachrichtigungen verfügbar.", "No older approved notifications are still visible."))
            return
        }
        val selected = BooleanArray(older.size)
        val labels = older.map {
            val time = Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd.MM. HH:mm"))
            "${it.source.title} · $time · ${it.sender}\n${it.chat}: ${it.text.take(160)}"
        }.toTypedArray()
        AlertDialog.Builder(this).setTitle(ui("Ältere Nachrichten könnten schon gedruckt sein", "Older messages may already have printed"))
            .setMultiChoiceItems(labels, selected) { _, index, checked -> selected[index] = checked }
            .setNegativeButton(ui("Abbrechen", "Cancel"), null).setPositiveButton(ui("Auswahl nachholen", "Recover selected")) { _, _ ->
                var accepted = 0
                older.forEachIndexed { index, item ->
                    if (selected[index] && BridgeState.enqueue(item.printableText(BridgeState.config.showChatInHeader), item.source.title,
                        "${item.sender} · ${item.chat}\n${item.text}", item)) accepted++
                }
                toast(ui("$accepted ausgewählte Nachrichten übernommen. Bereits gesendete könnten erneut drucken.", "$accepted selected messages accepted. Previously sent messages may print again."))
            }.show()
    }

    private fun changeQueue(title: String, detail: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(detail)
            .setNegativeButton(ui("Abbrechen", "Cancel"), null).setPositiveButton(ui("Bestätigen", "Confirm")) { _, _ ->
                if (ConnectionService.current?.hasActiveSend == true) {
                    toast(ui("Bitte die laufende Sendung abwarten oder zuerst trennen.", "Wait for the current send to finish or disconnect first."))
                } else try {
                    action()
                    BridgeState.changed()
                    ConnectionService.current?.requestPump()
                } catch (_: Exception) { toast(ui("Warteschlange konnte nicht sicher geändert werden.", "Could not safely update the outbox.")) }
            }.show()
    }

    private fun selectTab(index: Int, hideKeyboard: Boolean = false) {
        selectedTab = index.coerceIn(0, 2)
        pageViews.forEachIndexed { i, view -> view.visibility = if (i == selectedTab) View.VISIBLE else View.GONE }
        tabs.forEachIndexed { i, tab -> tab.setTextColor(if (i == selectedTab) purple else Color.DKGRAY) }
        if (hideKeyboard) getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(root.windowToken, 0)
        ViewCompat.requestApplyInsets(root)
    }

    private fun currentProviderHealth(source: AppSource): LinkHealth {
        val app = sourceAvailability.getOrPut(source.packageName) {
            runCatching { packageManager.getApplicationInfo(source.packageName, 0) }.getOrNull()?.let {
                if (it.enabled) ProviderAppState.AVAILABLE else ProviderAppState.DISABLED
            } ?: if (source.messenger != null) ProviderAppState.MISSING else ProviderAppState.UNKNOWN
        }
        val access = NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)
        return providerHealth(app, BridgeState.config.ruleFor(source), access,
            BridgeState.notificationPhase, BridgeState.ircPhase)
    }

    private fun renderOverview() {
        val chosen = appPicker.sources.filter { BridgeState.config.ruleFor(it).enabled }
        val preview = if (chosen.isNotEmpty()) chosen.take(4) else Messenger.entries.map { family ->
            appPicker.sources.firstOrNull { it.messenger == family }
                ?: BridgeState.config.sourceFor(family.packages.first(), family.title)
        }
        val signature = preview.joinToString { it.key + ":" + it.title } + "/" + chosen.size
        if (signature != overviewSignature) {
            overviewSignature = signature
            providerOverview.removeAllViews(); overviewIndicators.clear()
            var line = row()
            preview.forEachIndexed { index, source ->
                if (index % 2 == 0) { line = row(); providerOverview.addView(line) }
                val indicator = ConnectionIndicator(this, source.title, compact = true)
                overviewIndicators[source.key] = indicator
                line.addView(indicator, LinearLayout.LayoutParams(0, -2, 1f))
                indicator.setOnClickListener {
                    val state = currentProviderHealth(source)
                    AlertDialog.Builder(this).setTitle(source.title + " · " + state.summary).setMessage(state.detail)
                        .setPositiveButton(ui("App-Auswahl", "App selection")) { _, _ -> selectTab(1, true) }
                        .setNegativeButton(ui("Schließen", "Close"), null).show()
                }
            }
            label(providerOverview, ui("${chosen.size} Apps freigegeben · Alle Quellen unter Apps", "${chosen.size} apps approved · All sources under Apps"), 11f)
                .setOnClickListener { selectTab(1, true) }
        }
        preview.forEach { overviewIndicators.getValue(it.key).update(currentProviderHealth(it)) }
    }

    private fun render() {
        val health = ircHealth(BridgeState.ircPhase, BridgeState.connectionError)
        status.text = "IRC · " + if (BridgeState.connectionError != null && BridgeState.ircPhase == LinkPhase.OFFLINE)
            ui("Verbindungsfehler", "Connection error") else BridgeState.status
        status.contentDescription = "DotPresso IRC: ${health.summary}. ${health.detail}"
        ircDot.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(when (health.light) {
                StatusLight.RED -> Color.rgb(191, 47, 47)
                StatusLight.AMBER -> Color.rgb(200, 136, 0)
                StatusLight.GREEN -> Color.rgb(30, 133, 63)
            })
        }
        appPicker.refresh()
        renderOverview()
        connect.text = if (BridgeState.ready || BridgeState.connecting) ui("Trennen", "Disconnect") else ui("Verbinden", "Connect")
        send.isEnabled = BridgeState.outbox != null
        send.text = if (BridgeState.ready) ui("Senden", "Send") else ui("Vormerken", "Queue")
        queueButton.text = ui("Warteschlange · ${BridgeState.queuedCount} offen", "Outbox · ${BridgeState.queuedCount} pending") +
            if (BridgeState.uncertainCount > 0) ui(" · ${BridgeState.uncertainCount} prüfen", " · ${BridgeState.uncertainCount} to review") else ""
        diagnostic.text = BridgeState.log.joinToString("\n")
        val lastId = BridgeState.history.lastOrNull()?.id.orEmpty()
        if (shownHistoryCount != BridgeState.history.size || shownHistoryId != lastId) {
            shownHistoryCount = BridgeState.history.size
            shownHistoryId = lastId
            history.removeAllViews()
            if (BridgeState.history.isEmpty()) label(history, ui("Schreibe einen Text oder wähle Apps zur Weiterleitung ihrer Benachrichtigungen.", "Write a message or choose apps for notification forwarding."))
            BridgeState.history.forEach { item ->
                val card = column().apply {
                    setPadding(dp(12), dp(8), dp(12), dp(8))
                    background = GradientDrawable().apply { setColor(Color.rgb(245, 240, 250)); cornerRadius = dp(12).toFloat() }
                }
                history.addView(card, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(5), 0, dp(5)) })
                val time = Instant.ofEpochMilli(item.time).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm"))
                val title = if (item.title == "Du" || item.title == "You") ui("Du", "You") else item.title
                label(card, title + " · " + time, 12f).setTextColor(purple)
                label(card, item.text, 16f).setTextIsSelectable(true)
            }
            historyScroll.post { scrollConversationToEnd() }
        }
    }

    private fun scanInvitation() {
        val options = GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).enableAutoZoom().build()
        GmsBarcodeScanning.getClient(this, options).startScan()
            .addOnSuccessListener { barcode -> if (!isDestroyed) populateInvitation(barcode.rawValue.orEmpty()) }
            .addOnFailureListener { if (!isDestroyed) toast(ui("Scanner nicht verfügbar. Du kannst die Einladung auch einfügen oder als Datei öffnen.", "Scanner unavailable. You can paste the invitation or open it from a file instead.")) }
    }

    private fun showHostInfo() {
        val (scroll, content) = scrollPage()
        label(content, ui("Deine Nachrichten. Echtes Papier.", "Your messages. Real paper."), 22f).apply {
            setTextColor(purple)
            setTypeface(null, Typeface.BOLD)
        }
        label(content, ui("Mit DotPresso wird dein Nadeldrucker zum modernen Fernschreiber: Eine Nachricht kommt an – und der Drucker legt los.", "DotPresso turns your dot-matrix printer into a modern teleprinter: a message arrives and printing begins."), 16f)
        label(content, ui("DotPresso ist das Windows-Programm hinter Connect. Es empfängt deine weitergeleiteten Nachrichten und druckt sie im Modus „On Air“ auf deinem eingerichteten Drucker.", "DotPresso is the Windows host behind Connect. It receives your forwarded messages and prints them on your configured printer in “On Air” mode."))
        label(content, ui("Installiere DotPresso auf deinem Windows-PC, richte den Online-Kanal ein und verbinde Connect per Einladung. Für den Empfang muss DotPresso laufen; zum automatischen Drucken muss „On Air“ aktiv sein.", "Install DotPresso on your Windows PC, configure its online channel and connect using an invitation. The host must be running to receive messages; enable “On Air” for automatic printing."))
        label(content, ui("Am Windows-Host eingestellte Ruhezeiten können den Ausdruck verzögern. Eine grüne Connect-Ampel bestätigt die Bereitschaft der Weiterleitung.", "Quiet hours on the Windows host may delay printing. A green Connect light shows that forwarding is ready."))
        label(content, ui("DotPresso Light ist kostenlos. DotPresso Pro bietet zusätzliche Satz-, Druck- und PDF-Funktionen.", "DotPresso Light is free. DotPresso Pro adds typesetting, printing and PDF features."))
        button(content, ui("DotPresso auf GitHub", "DotPresso on GitHub")) { openHostLink(DotPressoHost.REPOSITORY) }
        button(content, ui("Releases und Downloads", "Releases and downloads")) { openHostLink(DotPressoHost.RELEASES) }
        button(content, ui("Aktuelles Windows-Setup herunterladen", "Download the latest Windows setup")) { openHostLink(DotPressoHost.WINDOWS_SETUP) }
        label(content, ui("Das Setup ist für deinen PC mit Windows 10 oder 11 bestimmt.", "This installer is for your Windows 10 or 11 PC."), 12f)
        label(content, ui("DotPresso Connect steht unter Apache-2.0. DotPresso für Windows ist ein eigenständiges, geschlossenes Produkt.", "DotPresso Connect is licensed under Apache-2.0. DotPresso for Windows is a separate proprietary product."), 12f)
        AlertDialog.Builder(this).setTitle(ui("DotPresso · dein Windows-Host", "DotPresso · your Windows host"))
            .setView(scroll).setPositiveButton(ui("Schließen", "Close"), null).show()
    }

    private fun openHostLink(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: ActivityNotFoundException) { toast(ui("Kein Browser verfügbar. Link: $url", "No browser available. Link: $url")) }
    }

    private fun populateInvitation(text: String) {
        if (text.length > 1048576) { toast(ui("Einladungstext ist zu groß.", "Invitation text is too large.")); return }
        val code = InvitationCodec.find(text)
        if (code == null) { toast(ui("Kein DotPresso-Einladungscode (DPINV1) gefunden.", "No DotPresso invitation code (DPINV1) found.")); return }
        invite.setText(code)
        val pin = Regex("(?i)\\bPIN\\b[\\s:=]*([A-Z2-9]{3}-?[A-Z2-9]{3})(?![A-Z0-9])")
            .find(text.replace(code, " "))?.groupValues?.get(1)
        invitePin.setText(pin.orEmpty())
        selectTab(2, true)
        invitePin.requestFocus()
        toast(ui("Einladung übernommen. PIN prüfen und „Einladung übernehmen“ antippen.", "Invitation copied. Check the PIN and tap “Import invitation”."))
    }

    private fun importInvitation() {
        val code = invite.text.toString()
        val pin = invitePin.text.toString()
        importButton.isEnabled = false
        Thread({
            try {
                val data = JSONObject(InvitationCodec.decryptJson(code, pin))
                val first = data.getString("servers").lineSequence().map(String::trim).first { it.isNotBlank() }
                val endpoint = URI(if (first.contains("://")) first else "ircs://" + first)
                require(endpoint.scheme == "ircs")
                val host = requireNotNull(endpoint.host)
                val port = endpoint.port.takeIf { it > 0 } ?: 6697
                val channel = data.getString("channel")
                val password = data.getString("secret")
                de.dotpresso.connect.transport.IrcConfig(host, port, "DPConnect", channel, password).validate()
                val name = data.optString("name", channel)
                runOnUiThread {
                    if (isDestroyed) return@runOnUiThread
                    fields.getValue("name").setText(name)
                    fields.getValue("host").setText(host)
                    fields.getValue("port").setText(port.toString())
                    fields.getValue("channel").setText(channel)
                    fields.getValue("groupPassword").setText(password)
                    fields.getValue("account").setText("")
                    fields.getValue("accountPassword").setText("")
                    invite.text.clear(); invitePin.text.clear()
                    importButton.isEnabled = true
                    toast(ui("Zugangsdaten übernommen. Eigenen Nick prüfen, speichern und verbinden.", "Connection details imported. Check your own nickname, save and connect."))
                }
            } catch (_: Exception) {
                runOnUiThread {
                    if (!isDestroyed) { importButton.isEnabled = true; toast(ui("Einladung oder PIN ungültig. Bitte prüfen.", "Invalid invitation or PIN. Please check.")) }
                }
            }
        }, "DotPresso-Invitation").start()
    }

    private fun acceptIntent(intent: Intent?) {
        if (intent?.action !in setOf(Intent.ACTION_SEND, Intent.ACTION_PROCESS_TEXT)) return
        val sourcePackage = intent?.getStringExtra(ShareActivity.SOURCE_PACKAGE)
            ?: callingPackage ?: referrer?.takeIf { it.scheme == "android-app" }?.host
        // Consume this share before queuing: recreating or reopening this screen must not print it again.
        setIntent(Intent(this, MainActivity::class.java).setAction(Intent.ACTION_MAIN))
        val shared = try { SharedTextReader.intent(intent) } catch (_: Exception) { null }
        if (shared == null) {
            toast(ui("Kein lesbarer Text empfangen oder Text zu groß (höchstens 1 Mi Zeichen).", "No readable text received, or text too large (maximum 1 Mi characters).")); return
        }
        val app = sourcePackage?.takeIf { it != packageName }?.let { pkg ->
            runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrNull()
        } ?: ui("Geteilter Text", "Shared text")
        val subject = (intent?.getCharSequenceExtra(Intent.EXTRA_SUBJECT) ?: intent?.getCharSequenceExtra(Intent.EXTRA_TITLE))?.toString()?.trim()?.take(160)
            ?.takeIf(String::isNotBlank) ?: ui("Auswahl", "Selection")
        val origin = SharedOrigin(app, subject, System.currentTimeMillis())
        val page = shared.plain.trim().lineSequence().lastOrNull()?.trim()?.let(HtmlMarkdown::safeLink)
        val prepared = if (shared.formatted && page != null && page.startsWith("http") && !shared.markdown.contains(page))
            shared.copy(markdown = shared.markdown + "\n\n<$page>") else shared
        if (BridgeState.enqueueManual(prepared.markdown, origin.app, origin)) {
            // Sharing is an explicit send action, including after a paused connection.
            if (!BridgeState.ready && !BridgeState.connecting && ConnectionService.current == null)
                startConnection(BridgeState.config)
            selectTab(0, true); dismissMessageEditor()
        } else {
            // Keep every unsent character without overwriting an unrelated draft or asking another question.
            if (message.text.isBlank()) { message.setText(prepared.markdown); sharedOrigin = origin }
            else { message.append("\n\n" + prepared.markdown); sharedOrigin = null }
            selectTab(0, true); dismissMessageEditor(); renderSharedSource()
            toast(ui("Nicht gesendet. Einrichtung und Warteschlange prüfen. Der geteilte Text bleibt im Entwurf.",
                "Not sent. Check setup and outbox capacity. The shared text is retained in the draft."))
        }
        render()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent); setIntent(intent); acceptIntent(intent)
    }

    @Deprecated("Compatibility callback for the Android document picker.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == FILE_REQUEST && resultCode == RESULT_OK) data?.data?.let(::readInvitationFile)
    }

    private fun readInvitationFile(uri: Uri) {
        Thread({
            try {
                val text = checkNotNull(contentResolver.openInputStream(uri)).bufferedReader(Charsets.UTF_8).use { reader ->
                    val result = StringBuilder()
                    val buffer = CharArray(4096)
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        require(result.length + count <= 1048576)
                        result.append(buffer, 0, count)
                    }
                    result.toString()
                }
                runOnUiThread { if (!isDestroyed) populateInvitation(text) }
            } catch (_: Exception) { runOnUiThread { if (!isDestroyed) toast(ui("Einladungsdatei konnte nicht gelesen werden.", "Could not read the invitation file.")) } }
        }, "DotPresso-File").start()
    }

    override fun onStart() {
        super.onStart()
        BridgeState.launchConnection.enterForeground(launchOwner)
        BridgeState.listen(listener)
        render()
    }
    override fun onResume() {
        super.onResume()
        sourceAvailability.clear()
        MessengerNotifications.ensureBound(this)
        autoConnect(); render()
    }
    override fun onStop() {
        BridgeState.launchConnection.leaveForeground(isChangingConfigurations, launchOwner)
        BridgeState.remove(listener)
        super.onStop()
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("draft", message.text.toString())
        outState.putInt("tab", selectedTab)
        super.onSaveInstanceState(outState)
    }
    private fun toast(text: String) { Toast.makeText(this, text, Toast.LENGTH_LONG).show() }

    companion object {
        private const val FILE_REQUEST = 51
        private const val NOTIFICATION_REQUEST = 52
    }
}
