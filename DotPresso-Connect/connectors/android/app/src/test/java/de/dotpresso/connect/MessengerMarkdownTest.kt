// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

package de.dotpresso.connect

import java.io.File
import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class MessengerMarkdownTest {
    private fun wa(text: String) = MessengerMarkdown.body(Messenger.WHATSAPP, text)
    private fun signal(text: String) = MessengerMarkdown.body(Messenger.SIGNAL, text)

    @Test fun translatesWhatsappBoldStrikeAndNestedItalic() {
        assertEquals("**fett** _kursiv_ ~~durch~~", wa("*fett* _kursiv_ ~durch~"))
        assertEquals("**_beides_**", wa("*_beides_*"))
        assertEquals("**fett ~~durch~~**", wa("*fett ~durch~*"))
    }

    @Test fun preservesExistingMarkdownAndListMarkers() {
        val text = "**fett** ~~durch~~\n* Liste\n- [ ] Aufgabe\n1. Punkt\n> Zitat\n---\n::: center cpi=17\nmitte\n:::"
        assertEquals(text, wa(text))
        assertEquals(text, signal(text))
    }

    @Test fun translatesWhatsappMonospaceAndKeepsCodeLiteral() {
        assertEquals("Vor `*fett* ~durch~` nach **ja**", wa("Vor ```*fett* ~durch~``` nach *ja*"))
        assertEquals("`*kein fett*` **fett**", wa("`*kein fett*` *fett*"))
        assertEquals("```\neins *zwei*\ndrei ~vier~\n```\n", wa("```eins *zwei*\ndrei ~vier~```"))
        val block = "```kotlin\nval text = \"*literal*\"\n```\n*fett*"
        assertEquals(block.replace("\n*fett*", "\n**fett**"), wa(block))
        assertEquals("~~~\n*literal*\n~~~\n**ja**", wa("~~~\n*literal*\n~~~\n*ja*"))
    }

    @Test fun signalAndOtherSourcesDoNotInventLostStyleInformation() {
        val text = "*kursiv* **fett** _kursiv_ ~durch~ x^2^ H<sub>2</sub>O <sup>2</sup> <u>u</u> <big>B</big>"
        Messenger.entries.filter { it != Messenger.WHATSAPP }.forEach {
            assertEquals(text, MessengerMarkdown.body(it, text))
        }
    }

    @Test fun preservesMathBackslashesTagsAndAddresses() {
        val text = "\$x_i * y^2\$ \$\$a*b*c\$\$ \\( *x* \\) \\[ *y* \\] \\alpha \\frac{a}{b} x^2^ H<sub>2</sub>O " +
            "[Link](https://example.test/a*b*(x)) https://example.test/*path* <https://example.test/~name~>"
        assertEquals(text, wa(text))
        assertEquals("Preis \$5 und **danke**", wa("Preis \$5 und *danke*"))
    }

    @Test fun unmatchedMarkersEscapedMarkersAndMultiplicationStayLiteral() {
        listOf("a*b*c", "snake_case", "*offen", "~offen", "~5 Min, ~ 10", "\\*literal\\*", "**fett**").forEach {
            assertEquals(it, wa(it))
        }
    }

    @Test fun blocksImageResourcesAcrossSchemesAndNestedBlocks() {
        listOf("file:///C:/private.png", "C:/x(1).png", "\\\\server\\share\\a.png",
            "https://example.test/image.png", "data:image/png;base64,AAAA").forEach { path ->
            val text = "> ::: center\n> ![Foto]($path)\n> :::"
            val safe = signal(text)
            assertTrue(safe.contains("\\[Bild: Foto\\]"))
            assertFalse(safe.contains(path))
            assertFalse(safe.contains("!["))
        }
        assertEquals("\\[Bild\\]", signal("![](file:///private.png)"))
        assertEquals("\\[Bild: x\\]", signal("![x|45mm](file:///private.png)"))
        assertTrue(signal("![broken](unfinished").startsWith("\\!["))
    }

    @Test fun neutralizesPageDirectivesEvenInsideNestedOrMalformedCode() {
        val text = "::: center\n```\n:::\n> \\newpage\n<!-- NEWPAGE -->\n" +
            "<div style=\"page-break-after: always;\"></div>\n\\PAGEBREAK"
        val safe = signal(text)
        assertTrue(safe.contains("> \\\\newpage"))
        assertTrue(safe.contains("\\\\PAGEBREAK"))
        assertFalse(safe.contains("<!-- NEWPAGE -->"))
        assertFalse(safe.contains("page-break-after"))
        assertTrue(safe.contains("[Seitenumbruch entfernt]"))
    }

    @Test fun blocksResourceDirectivesAndRawControlsButPreservesUsefulWhitespace() {
        assertEquals("a\tbc\nd\ne", signal("a\t\u001bbc\r\nd\re\u000c\u0000\u007f"))
        val safe = signal("> ::: formular secret\n> ::: daten file=private.csv\n::: center\ntext\n:::")
        assertTrue(safe.contains("\\::: formular"))
        assertTrue(safe.contains("\\::: daten"))
        assertTrue(safe.contains("\n::: center\n"))
    }

    @Test fun protectsMetadataFromMarkupAndNewlines() {
        val text = IncomingText(Messenger.SIGNAL, "test", "**Group**\n![x](file:///p)",
            "<sup>Alice</sup>\u001b", "**body**", 1700000000000).printableText()
        assertTrue(text.contains("‹sup›Alice‹/sup›"))
        assertTrue(text.contains("\\*\\*Group\\*\\*"))
        assertEquals(1, text.lines().indexOfFirst { it.isEmpty() })
        assertTrue(text.endsWith("\n\n**body**"))
        assertFalse(text.contains('\u001b'))
    }

    @Test fun repeatedSafetyFilteringDoesNotAccumulateEscapes() {
        val once = signal("![x](file:///private.png)\n\\newpage\n::: daten file=private.csv\n\u001b")
        assertEquals(once, signal(once))
    }

    @Test(timeout = 3000) fun handlesLongTextAndUnmatchedInputWithoutUnboundedRecursion() {
        assertEquals("a".repeat(32768), wa("a".repeat(32768)))
        val nested = "*a ~b ".repeat(200) + "end" + " b~ a*".repeat(200)
        assertTrue(wa(nested).isNotEmpty())
    }

    @Test fun exportsSyntheticInteroperabilityCasesWhenRequested() {
        val cases = mutableListOf(
            "wa-bold" to (Messenger.WHATSAPP to "*fett* _kursiv_ ~durch~"),
            "wa-code" to (Messenger.WHATSAPP to "```*literal*``` und *fett*"),
            "wa-block" to (Messenger.WHATSAPP to "```\n*literal*\n```"),
            "signal-rich" to (Messenger.SIGNAL to "**fett** *kursiv* ~~durch~~ x^2^ H<sub>2</sub>O"),
            "lists" to (Messenger.SIGNAL to "# Titel\n- [ ] Aufgabe\n1. Liste\n> Zitat"),
            "table" to (Messenger.SIGNAL to "| A | B |\n|---|---|\n| 1 | 2 |"),
            "layout" to (Messenger.SIGNAL to "::: center cpi=17\nmitte\n:::"),
            "image" to (Messenger.SIGNAL to "![Foto](file:///never-open.png)"),
            "image-quote" to (Messenger.SIGNAL to "> ![Foto](\\\\server\\never-open.png)"),
            "image-div" to (Messenger.SIGNAL to "::: center\n![Foto](https://example.test/never-open.png)\n:::"),
            "image-malformed-code" to (Messenger.SIGNAL to "::: center\n```\n:::\n![Foto](file:///never-open.png)"),
            "pages" to (Messenger.SIGNAL to "a\n\\newpage\n> \\pagebreak\n<!-- newpage -->\n<div style=\"page-break-after: always;\"></div>\nb"),
            "controls" to (Messenger.SIGNAL to "a\u001b@\u000cb\u0000c"),
            "math" to (Messenger.WHATSAPP to "\$x_i * y^2\$ \\alpha <sup>2</sup>"),
            "resource" to (Messenger.SIGNAL to "::: formular private\n::: daten file=secret.csv\n:::")
        )
        val payloads = listOf("![Foto](file:///never-open.png)", "![Foto](C:/image(1).png)",
            "![Foto](\\\\server\\never-open.png)", "![Foto](https://example.test/never-open.png)",
            "\\newpage", "\\PAGEBREAK", "<!-- NEWPAGE -->",
            "<div style=\"page-break-after: always;\"></div>", "x\u001b@\u000cy", "::: daten file=secret.csv")
        val containers = listOf("%s", "> %s", "> > %s", "- %s", "1. %s",
            "::: center\n%s\n:::", "```\n%s\n```", "> ```\n%s", "::: center\n```\n:::\n%s",
            "| A | B |\n|---|---|\n| %s | text |", "<b>1. %s</b>")
        payloads.forEachIndexed { p, payload -> containers.forEachIndexed { c, container ->
            cases.add("nested-$p-$c" to (Messenger.SIGNAL to container.replace("%s", payload)))
        } }
        val rows = cases.map { (id, value) ->
            val (source, raw) = value
            val result = IncomingText(source, "synthetic", "Alice", "Alice", raw, 1700000000000).printableText()
            assertFalse(result.startsWith("~~~"))
            "$id\t${source.name}\t${Base64.getEncoder().encodeToString(result.toByteArray(Charsets.UTF_8))}"
        }
        System.getenv("DOTPRESSO_MARKDOWN_VECTORS")?.let { File(it).writeText(rows.joinToString("\n") + "\n") }
    }
}
