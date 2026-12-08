// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0
package de.dotpresso.connect

import org.junit.Assert.*
import org.junit.Test

class HtmlMarkdownTest {
    @Test fun headingsStylesAndExplicitBreaks() {
        assertEquals("# Heading\n\n**Bold** *italic* <u>under</u><br>next",
            HtmlMarkdown.convert("<h1>Heading</h1><p><b>Bold</b> <i>italic</i> <u>under</u><br>next</p>"))
    }
    @Test fun cssResetsAndWhitespaceRemainReadable() {
        assertEquals("**A** B **C**", HtmlMarkdown.convert("<p style='font-weight:700'>A <span style='font-weight:normal'>B</span> C</p>"))
        assertEquals("**bold** plain", HtmlMarkdown.convert("<p><b> bold </b>plain</p>"))
    }
    @Test fun orderedNestedAndWordLists() {
        val nested = HtmlMarkdown.convert("<ol start=3><li>one<ul><li>nested</li></ul></li><li>two</li></ol>")
        assertEquals("3. one\n  - nested\n4. two", nested)
        assertEquals("1. Item", HtmlMarkdown.convert("<p style='mso-list:l0 level1 lfo1'><span style='mso-list:ignore'>1. </span>Item</p>"))
    }
    @Test fun quotesPreformattedCodeAndEntities() {
        val md = HtmlMarkdown.convert("<blockquote><p>A &amp; B</p></blockquote><pre>  x\n```\ny</pre>")
        assertTrue(md.startsWith("> A & B\n\n````\n  x\n```\ny\n````"))
    }
    @Test fun linksAreTextAndOnlySafeSchemesAreRetained() {
        assertEquals("[Site](https://example.invalid/a%28b%29)", HtmlMarkdown.convert("<a href='https://example.invalid/a(b)'>Site</a>"))
        assertEquals("bad local", HtmlMarkdown.convert("<a href='javascript:alert(1)'>bad</a> <a href='file:///secret'>local</a>"))
        assertNull(HtmlMarkdown.safeLink("https://example.invalid/\npath"))
    }
    @Test fun imagesHiddenContentAndActiveMarkupAreOmitted() {
        val md = HtmlMarkdown.convert("<style>secret</style><p>visible<img src='data:image/png;base64,private'></p><script>leak()</script><p style='display:none'>hidden</p><p hidden>also hidden</p>")
        assertEquals("visible", md)
    }
    @Test fun tablesAndLayoutTables() {
        assertEquals("| A | B |\n|---|---|\n| x\\|y | line<br>two |",
            HtmlMarkdown.convert("<table><tr><th>A</th><th>B</th></tr><tr><td>x|y</td><td>line<br>two</td></tr></table>"))
        assertEquals("first\n\nsecond", HtmlMarkdown.convert("<table><tr><td>first</td></tr><tr><td>second</td></tr></table>"))
    }
    @Test fun literalMarkdownIsEscapedWhenItCameFromHtml() {
        assertEquals("\\*not emphasis\\*", HtmlMarkdown.convert("<p>*not emphasis*</p>"))
        assertEquals("text", HtmlMarkdown.convert("<p>text"))
    }
    @Test fun pathologicalNestingIsFlattenedAndInputIsBounded() {
        assertTrue(HtmlMarkdown.convert("<div>".repeat(150) + "deep" + "</div>".repeat(150)).contains("deep"))
        assertThrows(IllegalArgumentException::class.java) { HtmlMarkdown.convert("x".repeat(HtmlMarkdown.MAX_INPUT_CHARS + 1)) }
    }
}
