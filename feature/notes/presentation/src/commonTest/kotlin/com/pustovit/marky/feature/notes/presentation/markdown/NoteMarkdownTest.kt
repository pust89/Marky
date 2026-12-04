package com.pustovit.marky.feature.notes.presentation.markdown

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.pustovit.marky.core.designsystem.component.MarkdownInline
import com.pustovit.marky.core.designsystem.component.MarkdownLevel
import kotlin.test.Test

class NoteMarkdownTest {
    @Test
    fun `empty and whitespace notes have no blocks`() {
        assertThat(parseNoteMarkdown("")).isEmpty()
        assertThat(parseNoteMarkdown("   \n\t")).isEmpty()
    }

    @Test
    fun `weekend market renders the design nodes`() {
        val blocks = parseNoteMarkdown(WEEKEND)

        assertThat(blocks[0]).isEqualTo(MarkdownBlock.Heading(MarkdownLevel.H1, "Saturday plan"))
        val paragraph = blocks[1] as MarkdownBlock.Paragraph
        assertThat(paragraph.inlines).containsExactly(
            MarkdownInline.Plain("The "),
            MarkdownInline.Strong("riverside market"),
            MarkdownInline.Plain(" opens at eight. Bring the "),
            MarkdownInline.Emphasis("canvas bag"),
            MarkdownInline.Plain(", the "),
            MarkdownInline.Code("list.md"),
            MarkdownInline.Plain(" from last week, and the "),
            MarkdownInline.Link("map", "https://example.com/riverside"),
            MarkdownInline.Plain("."),
        )
        assertThat(blocks[2]).isEqualTo(MarkdownBlock.Heading(MarkdownLevel.H2, "Stalls"))
        assertThat(blocks[3]).isEqualTo(MarkdownBlock.BulletList(listOf("Bread from Mara", "Stone fruit")))
        assertThat(blocks[4]).isEqualTo(MarkdownBlock.Heading(MarkdownLevel.H2, "Before leaving"))
        assertThat(blocks[5]).isEqualTo(
            MarkdownBlock.NumberedList(listOf("Charge the camera", "Leave by 7:40")),
        )
        assertThat(blocks[6]).isEqualTo(MarkdownBlock.Heading(MarkdownLevel.H3, "To pack"))
        val checks = blocks[7] as MarkdownBlock.Checklist
        assertThat(checks.items.map { it.checked }).containsExactly(true, false)
        assertThat(checks.items.map { it.label }).containsExactly("Cash", "Notebook")
        assertThat(checks.items.map { it.index }).containsExactly(0, 1)
        assertThat(blocks[8]).isEqualTo(MarkdownBlock.Heading(MarkdownLevel.H2, "If the weather turns"))
        assertThat(blocks[9]).isEqualTo(
            MarkdownBlock.Quote("If it rains, the covered row still has coffee and the book stall."),
        )
        assertThat(blocks[10]).isEqualTo(MarkdownBlock.Code("sat 08:00–13:00\ngate B, row 4"))
        assertThat(blocks.size).isEqualTo(11)
    }

    @Test
    fun `a heading deeper than three uses the third level`() {
        val heading = parseNoteMarkdown("#### Packed").single() as MarkdownBlock.Heading
        assertThat(heading.level).isEqualTo(MarkdownLevel.H3)
        assertThat(heading.text).isEqualTo("Packed")
    }

    @Test
    fun `a single line break between inline marks becomes two paragraphs`() {
        assertThat(parseNoteMarkdown("**bold**\n*italic*")).containsExactly(
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Strong("bold"))),
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Emphasis("italic"))),
        )
    }

    @Test
    fun `marks written on one line stay in one paragraph`() {
        val paragraph = parseNoteMarkdown("**bold***italic*").single() as MarkdownBlock.Paragraph
        assertThat(paragraph.inlines).containsExactly(
            MarkdownInline.Strong("bold"),
            MarkdownInline.Emphasis("italic"),
        )
    }

    @Test
    fun `a line break keeps text on both sides and does not slice an emoji`() {
        assertThat(parseNoteMarkdown("See the\n**bold** day")).containsExactly(
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain("See the"))),
            MarkdownBlock.Paragraph(
                listOf(MarkdownInline.Strong("bold"), MarkdownInline.Plain(" day")),
            ),
        )
        assertThat(parseNoteMarkdown("👍🏽\nnext")).containsExactly(
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain("👍🏽"))),
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain("next"))),
        )
        val family = parseNoteMarkdown("👨‍👩‍👧‍👦\nnext")
        assertThat((family[0] as MarkdownBlock.Paragraph).inlines)
            .containsExactly(MarkdownInline.Plain("👨‍👩‍👧‍👦"))
    }

    @Test
    fun `a trailing or blank source line does not add an empty paragraph`() {
        assertThat(parseNoteMarkdown("hello\n")).containsExactly(
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain("hello"))),
        )
        assertThat(parseNoteMarkdown("a\n \nb")).containsExactly(
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain("a"))),
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain("b"))),
        )
    }

    @Test
    fun `a blank line still splits paragraphs`() {
        val blocks = parseNoteMarkdown("**bold**\n\n*italic*")
        assertThat(blocks).containsExactly(
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Strong("bold"))),
            MarkdownBlock.Paragraph(listOf(MarkdownInline.Emphasis("italic"))),
        )
    }

    @Test
    fun `entities in a paragraph are decoded`() {
        val paragraph = parseNoteMarkdown("AT&amp;T").single() as MarkdownBlock.Paragraph
        assertThat(paragraph.inlines).containsExactly(MarkdownInline.Plain("AT&T"))
    }

    @Test
    fun `emoji in a heading stays whole`() {
        val heading = parseNoteMarkdown("# 👍🏽 market").single() as MarkdownBlock.Heading
        assertThat(heading.text).isEqualTo("👍🏽 market")
    }

    @Test
    fun `toggling a checkbox flips only that box`() {
        val source = "- [x] Cash\n- [ ] Notebook\n- [X] Pen"
        val notebook = toggleNoteCheckbox(source, 1)
        assertThat(notebook).isEqualTo("- [x] Cash\n- [x] Notebook\n- [X] Pen")
        val cash = toggleNoteCheckbox(source, 0)
        assertThat(cash).isEqualTo("- [ ] Cash\n- [ ] Notebook\n- [X] Pen")
        assertThat(toggleNoteCheckbox(source, 2)).isEqualTo("- [x] Cash\n- [ ] Notebook\n- [ ] Pen")
    }

    @Test
    fun `a checkbox next to an emoji is not sliced`() {
        val source = "- [ ] 👍🏽"
        assertThat(toggleNoteCheckbox(source, 0)).isEqualTo("- [x] 👍🏽")
    }

    @Test
    fun `an out of range checkbox leaves the text`() {
        assertThat(toggleNoteCheckbox("- [ ] Cash", -1)).isEqualTo("- [ ] Cash")
        assertThat(toggleNoteCheckbox("- [ ] Cash", 3)).isEqualTo("- [ ] Cash")
        assertThat(toggleNoteCheckbox("", 0)).isEqualTo("")
    }

    @Test
    fun `a quote and a list stay separate blocks`() {
        val blocks = parseNoteMarkdown("> Keep\n\n- One")
        assertThat(blocks[0] is MarkdownBlock.Quote).isTrue()
        assertThat(blocks[1] is MarkdownBlock.BulletList).isTrue()
        assertThat((blocks[1] as MarkdownBlock.BulletList).items.single()).isEqualTo("One")
        assertThat((blocks[0] as MarkdownBlock.Quote).text).isEqualTo("Keep")
    }

    @Test
    fun `checked state is false when the box is empty`() {
        val checks = parseNoteMarkdown("- [ ] Notebook").single() as MarkdownBlock.Checklist
        assertThat(checks.items.single().checked).isFalse()
        val marked = parseNoteMarkdown("- [x] Notebook").single() as MarkdownBlock.Checklist
        assertThat(marked.items.single().checked).isTrue()
    }
}

private val WEEKEND = """
    # Saturday plan

    The **riverside market** opens at eight. Bring the *canvas bag*, the `list.md` from last week, and the [map](https://example.com/riverside).

    ## Stalls

    - Bread from Mara
    - Stone fruit

    ## Before leaving

    1. Charge the camera
    2. Leave by 7:40

    ### To pack

    - [x] Cash
    - [ ] Notebook

    ## If the weather turns

    > If it rains, the covered row still has coffee and the book stall.

    ```
    sat 08:00–13:00
    gate B, row 4
    ```
""".trimIndent()
