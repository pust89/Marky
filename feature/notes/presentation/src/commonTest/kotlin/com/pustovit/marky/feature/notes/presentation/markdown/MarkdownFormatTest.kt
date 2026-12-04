package com.pustovit.marky.feature.notes.presentation.markdown

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.pustovit.marky.core.designsystem.component.FormatAction
import kotlin.test.Test

class MarkdownFormatTest {
    @Test
    fun `bold wraps the selection and leaves the caret inside an empty selection`() {
        val wrapped = applyMarkdownFormat("hello", 1, 4, FormatAction.Bold)
        assertThat(wrapped.text).isEqualTo("h**ell**o")
        assertThat(wrapped.selectionStart).isEqualTo(3)
        assertThat(wrapped.selectionEnd).isEqualTo(6)

        val empty = applyMarkdownFormat("ab", 1, 1, FormatAction.Bold)
        assertThat(empty.text).isEqualTo("a****b")
        assertThat(empty.selectionStart).isEqualTo(3)
        assertThat(empty.selectionEnd).isEqualTo(3)
    }

    @Test
    fun `an inverted selection still wraps the text between the ends`() {
        val wrapped = applyMarkdownFormat("hello", 4, 1, FormatAction.Italic)
        assertThat(wrapped.text).isEqualTo("h*ell*o")
    }

    @Test
    fun `a selection past the end is clamped`() {
        val wrapped = applyMarkdownFormat("ab", 1, 40, FormatAction.Bold)
        assertThat(wrapped.text).isEqualTo("a**b**")
    }

    @Test
    fun `heading prefixes the current line and leaves an existing heading`() {
        val prefixed = applyMarkdownFormat("plan", 2, 2, FormatAction.Heading)
        assertThat(prefixed.text).isEqualTo("# plan")
        assertThat(prefixed.selectionStart).isEqualTo(4)

        val kept = applyMarkdownFormat("# plan", 3, 3, FormatAction.Heading)
        assertThat(kept.text).isEqualTo("# plan")
    }

    @Test
    fun `checklist turns a plain line and a bullet into a task`() {
        assertThat(applyMarkdownFormat("Cash", 0, 0, FormatAction.Checklist).text)
            .isEqualTo("- [ ] Cash")
        assertThat(applyMarkdownFormat("- Cash", 0, 0, FormatAction.Checklist).text)
            .isEqualTo("- [ ] Cash")
        assertThat(applyMarkdownFormat("- [x] Cash", 0, 0, FormatAction.Checklist).text)
            .isEqualTo("- [x] Cash")
    }

    @Test
    fun `code and link insert syntax around an emoji without splitting it`() {
        val code = applyMarkdownFormat("👍🏽", 0, "👍🏽".length, FormatAction.Code)
        assertThat(code.text).isEqualTo("```\n👍🏽\n```")
        assertThat(code.selectionStart).isEqualTo(4)
        assertThat(code.selectionEnd).isEqualTo(4 + "👍🏽".length)

        val link = applyMarkdownFormat("map", 0, 3, FormatAction.Link)
        assertThat(link.text).isEqualTo("[map](url)")
        assertThat(link.selectionStart).isEqualTo(6)
        assertThat(link.selectionEnd).isEqualTo(9)
    }

    @Test
    fun `a blank title becomes note md and an existing extension is kept`() {
        assertThat(suggestedMarkdownName("   ")).isEqualTo("note.md")
        assertThat(suggestedMarkdownName("Weekend market")).isEqualTo("Weekend market.md")
        assertThat(suggestedMarkdownName("Notes.MD")).isEqualTo("Notes.MD")
        assertThat(suggestedMarkdownName("👍🏽")).isEqualTo("👍🏽.md")
    }
}
