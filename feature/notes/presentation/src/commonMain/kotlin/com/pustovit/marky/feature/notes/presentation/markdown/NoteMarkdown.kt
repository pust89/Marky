package com.pustovit.marky.feature.notes.presentation.markdown

import com.pustovit.marky.core.designsystem.component.MarkdownInline
import com.pustovit.marky.core.designsystem.component.MarkdownLevel
import org.intellij.markdown.IElementType
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMElementTypes
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.html.entities.Entities
import org.intellij.markdown.parser.CancellationToken
import org.intellij.markdown.parser.MarkdownParser

data class CheckItem(
    val checked: Boolean,
    val label: String,
    val index: Int,
)

sealed interface MarkdownBlock {
    data class Heading(val level: MarkdownLevel, val text: String) : MarkdownBlock

    data class Paragraph(val inlines: List<MarkdownInline>) : MarkdownBlock

    data class BulletList(val items: List<String>) : MarkdownBlock

    data class NumberedList(val items: List<String>) : MarkdownBlock

    data class Checklist(val items: List<CheckItem>) : MarkdownBlock

    data class Quote(val text: String) : MarkdownBlock

    data class Code(val text: String) : MarkdownBlock
}

private val flavour = GFMFlavourDescriptor()
private val parser = MarkdownParser(flavour, cancellationToken = CancellationToken.NonCancellable)

fun parseNoteMarkdown(source: String): List<MarkdownBlock> {
    if (source.isEmpty()) return emptyList()
    val root = parseTree(source)
    return Reader(source).blocks(root.children)
}

fun toggleNoteCheckbox(source: String, index: Int): String {
    if (index < 0 || source.isEmpty()) return source
    val root = parseTree(source)
    val boxes = ArrayList<ASTNode>()
    fun walk(node: ASTNode) {
        if (node.type == GFMTokenTypes.CHECK_BOX) boxes += node
        node.children.forEach(::walk)
    }
    walk(root)
    val box = boxes.getOrNull(index) ?: return source
    val raw = source.substring(box.startOffset, box.endOffset)
    val updated = toggledCheckbox(raw) ?: return source
    return source.replaceRange(box.startOffset, box.endOffset, updated)
}

private fun parseTree(source: CharSequence): ASTNode {
    return parser.buildMarkdownTreeFromString(source)
}

private fun toggledCheckbox(raw: String): String? {
    val open = raw.indexOf('[')
    val close = raw.lastIndexOf(']')
    if (open < 0 || close <= open) return null
    val mark = raw.substring(open + 1, close)
    val next = if (mark.any { it == 'x' || it == 'X' }) " " else "x"
    return raw.replaceRange(open + 1, close, next)
}

private class Reader(private val source: String) {
    private var checkboxIndex = 0

    fun blocks(nodes: List<ASTNode>): List<MarkdownBlock> {
        return nodes.flatMap(::block)
    }

    private fun block(node: ASTNode): List<MarkdownBlock> {
        return when (node.type) {
            MarkdownElementTypes.ATX_1, MarkdownElementTypes.SETEXT_1 -> heading(MarkdownLevel.H1, node)
            MarkdownElementTypes.ATX_2, MarkdownElementTypes.SETEXT_2 -> heading(MarkdownLevel.H2, node)
            MarkdownElementTypes.ATX_3,
            MarkdownElementTypes.ATX_4,
            MarkdownElementTypes.ATX_5,
            MarkdownElementTypes.ATX_6,
            -> heading(MarkdownLevel.H3, node)
            MarkdownElementTypes.PARAGRAPH -> paragraph(node)
            MarkdownElementTypes.UNORDERED_LIST -> list(node, numbered = false)
            MarkdownElementTypes.ORDERED_LIST -> list(node, numbered = true)
            MarkdownElementTypes.BLOCK_QUOTE -> quote(node)
            MarkdownElementTypes.CODE_FENCE -> codeFence(node)
            MarkdownElementTypes.CODE_BLOCK -> codeBlock(node)
            MarkdownElementTypes.LINK_DEFINITION,
            MarkdownTokenTypes.WHITE_SPACE,
            MarkdownTokenTypes.EOL,
            -> emptyList()
            else -> paragraphFrom(plain(node))
        }
    }

    private fun heading(level: MarkdownLevel, node: ASTNode): List<MarkdownBlock> {
        val content = node.children.firstOrNull {
            it.type == MarkdownTokenTypes.ATX_CONTENT || it.type == MarkdownTokenTypes.SETEXT_CONTENT
        }
        val text = decode((content ?: node).text()).trim()
        if (text.isEmpty()) return emptyList()
        return listOf(MarkdownBlock.Heading(level, text))
    }

    private fun paragraph(node: ASTNode): List<MarkdownBlock> {
        return paragraphBlocks(inlines(node.children).mergePlain())
    }

    private fun paragraphFrom(text: String): List<MarkdownBlock> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()
        return paragraphBlocks(listOf(MarkdownInline.Plain(trimmed)))
    }

    private fun paragraphBlocks(inlines: List<MarkdownInline>): List<MarkdownBlock> {
        if (inlines.isEmpty()) return emptyList()
        val blocks = ArrayList<MarkdownBlock>()
        val line = ArrayList<MarkdownInline>()
        fun flush() {
            val content = line.filterNot { it is MarkdownInline.Plain && it.text.isEmpty() }
            if (content.any { it.visible().isNotBlank() }) {
                blocks += MarkdownBlock.Paragraph(content)
            }
            line.clear()
        }
        for (inline in inlines) {
            val parts = inline.splitOnNewlines()
            parts.forEachIndexed { index, part ->
                if (part.visible().isNotEmpty()) line += part
                if (index < parts.lastIndex) flush()
            }
        }
        flush()
        return blocks
    }

    private fun list(node: ASTNode, numbered: Boolean): List<MarkdownBlock> {
        val plainItems = mutableListOf<String>()
        val checks = mutableListOf<CheckItem>()
        val out = mutableListOf<MarkdownBlock>()
        fun flushPlain() {
            if (plainItems.isEmpty()) return
            out += if (numbered) {
                MarkdownBlock.NumberedList(plainItems.toList())
            } else {
                MarkdownBlock.BulletList(plainItems.toList())
            }
            plainItems.clear()
        }
        fun flushChecks() {
            if (checks.isEmpty()) return
            out += MarkdownBlock.Checklist(checks.toList())
            checks.clear()
        }
        node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.forEach { item ->
            val checkbox = item.children.firstOrNull { it.type == GFMTokenTypes.CHECK_BOX }
            if (checkbox != null) {
                flushPlain()
                val mark = checkbox.text()
                checks += CheckItem(
                    checked = mark.contains('x') || mark.contains('X'),
                    label = itemLabel(item),
                    index = checkboxIndex++,
                )
            } else {
                flushChecks()
                val label = itemLabel(item)
                if (label.isNotEmpty()) plainItems += label
            }
            val nested = item.children.filter {
                it.type == MarkdownElementTypes.UNORDERED_LIST || it.type == MarkdownElementTypes.ORDERED_LIST
            }
            if (nested.isNotEmpty()) {
                flushPlain()
                flushChecks()
                nested.forEach { out += block(it) }
            }
        }
        flushPlain()
        flushChecks()
        return out
    }

    private fun itemLabel(item: ASTNode): String {
        return item.children
            .filter { it.type == MarkdownElementTypes.PARAGRAPH }
            .joinToString("\n") { plain(it).trim() }
            .trim()
    }

    private fun quote(node: ASTNode): List<MarkdownBlock> {
        val text = node.children
            .filter { it.type == MarkdownElementTypes.PARAGRAPH }
            .joinToString("\n") { plain(it).trim() }
            .trim()
        val nested = node.children.flatMap { child ->
            when (child.type) {
                MarkdownElementTypes.BLOCK_QUOTE,
                MarkdownElementTypes.UNORDERED_LIST,
                MarkdownElementTypes.ORDERED_LIST,
                MarkdownElementTypes.CODE_FENCE,
                MarkdownElementTypes.CODE_BLOCK,
                -> block(child)
                else -> emptyList()
            }
        }
        val head = if (text.isEmpty()) emptyList() else listOf(MarkdownBlock.Quote(text))
        return head + nested
    }

    private fun codeFence(node: ASTNode): List<MarkdownBlock> {
        val content = node.children
            .filter {
                it.type == MarkdownTokenTypes.CODE_FENCE_CONTENT ||
                    it.type == MarkdownTokenTypes.EOL ||
                    it.type == MarkdownTokenTypes.WHITE_SPACE
            }
            .joinToString(separator = "") { it.text() }
            .removePrefix("\n")
            .removeSuffix("\n")
        return listOf(MarkdownBlock.Code(content))
    }

    private fun codeBlock(node: ASTNode): List<MarkdownBlock> {
        val content = node.children
            .filter { it.type == MarkdownTokenTypes.CODE_LINE }
            .joinToString(separator = "") { line ->
                val raw = line.text()
                when {
                    raw.startsWith("\t") -> raw.removePrefix("\t")
                    raw.startsWith("    ") -> raw.drop(4)
                    else -> raw
                }
            }
            .removeSuffix("\n")
        return listOf(MarkdownBlock.Code(content))
    }

    private fun inlines(nodes: List<ASTNode>): List<MarkdownInline> {
        return nodes.flatMap(::inline)
    }

    private fun inline(node: ASTNode): List<MarkdownInline> {
        return when (node.type) {
            MarkdownTokenTypes.TEXT,
            MarkdownTokenTypes.WHITE_SPACE,
            MarkdownTokenTypes.SINGLE_QUOTE,
            MarkdownTokenTypes.DOUBLE_QUOTE,
            MarkdownTokenTypes.COLON,
            MarkdownTokenTypes.EXCLAMATION_MARK,
            -> listOf(MarkdownInline.Plain(decode(node.text())))
            MarkdownTokenTypes.EOL,
            MarkdownTokenTypes.HARD_LINE_BREAK,
            -> listOf(MarkdownInline.Plain("\n"))
            MarkdownElementTypes.EMPH -> listOf(MarkdownInline.Emphasis(plain(node)))
            MarkdownElementTypes.STRONG -> listOf(MarkdownInline.Strong(plain(node)))
            MarkdownElementTypes.CODE_SPAN -> listOf(MarkdownInline.Code(codeSpan(node)))
            MarkdownElementTypes.INLINE_LINK -> link(node)
            MarkdownElementTypes.AUTOLINK,
            GFMTokenTypes.GFM_AUTOLINK,
            MarkdownTokenTypes.EMAIL_AUTOLINK,
            -> autolink(node)
            MarkdownElementTypes.FULL_REFERENCE_LINK,
            MarkdownElementTypes.SHORT_REFERENCE_LINK,
            -> listOf(MarkdownInline.Plain(linkLabel(node)))
            MarkdownElementTypes.IMAGE -> listOf(MarkdownInline.Plain(linkLabel(node)))
            GFMElementTypes.STRIKETHROUGH,
            GFMElementTypes.HIGHLIGHT,
            GFMElementTypes.INLINE_MATH,
            -> listOf(MarkdownInline.Plain(plain(node)))
            MarkdownTokenTypes.EMPH,
            MarkdownTokenTypes.BACKTICK,
            MarkdownTokenTypes.LBRACKET,
            MarkdownTokenTypes.RBRACKET,
            MarkdownTokenTypes.LPAREN,
            MarkdownTokenTypes.RPAREN,
            MarkdownTokenTypes.LT,
            MarkdownTokenTypes.GT,
            MarkdownElementTypes.LINK_DESTINATION,
            MarkdownElementTypes.LINK_TITLE,
            MarkdownElementTypes.LINK_LABEL,
            -> emptyList()
            else -> inlines(node.children)
        }
    }

    private fun link(node: ASTNode): List<MarkdownInline> {
        val label = linkLabel(node)
        val destination = node.children.firstOrNull { it.type == MarkdownElementTypes.LINK_DESTINATION }
        val url = destination?.text()?.trim()?.let(::unwrapAngles)?.let(::decode).orEmpty()
        if (url.isEmpty()) return listOf(MarkdownInline.Plain(label))
        return listOf(MarkdownInline.Link(text = label.ifEmpty { url }, url = url))
    }

    private fun autolink(node: ASTNode): List<MarkdownInline> {
        val url = node.text().trim().removePrefix("<").removeSuffix(">").let(::decode)
        if (url.isEmpty()) return emptyList()
        return listOf(MarkdownInline.Link(text = url, url = url))
    }

    private fun linkLabel(node: ASTNode): String {
        val label = node.children.firstOrNull {
            it.type == MarkdownElementTypes.LINK_TEXT || it.type == MarkdownElementTypes.LINK_LABEL
        }
        return if (label == null) plain(node) else plain(label)
    }

    private fun codeSpan(node: ASTNode): String {
        val inner = node.children.filter {
            it.type == MarkdownTokenTypes.TEXT || it.type == MarkdownTokenTypes.WHITE_SPACE
        }
        val raw = if (inner.isNotEmpty()) {
            inner.joinToString(separator = "") { it.text() }
        } else {
            node.text().trim('`')
        }
        return decode(raw)
    }

    private fun plain(node: ASTNode): String {
        return inlines(node.children).joinToString(separator = "") { it.visible() }.let(::decode)
    }

    private fun ASTNode.text(): String = getTextInNode(source).toString()
}

private val entityReference = Regex("""&([a-zA-Z0-9]+);|&#([0-9]{1,7});|&#[xX]([a-fA-F0-9]{1,6});""")

private fun decode(value: String): String {
    if (!value.contains('&')) return value
    return entityReference.replace(value) { match ->
        val named = match.groupValues[1]
        val decimal = match.groupValues[2]
        val hex = match.groupValues[3]
        val code = when {
            named.isNotEmpty() -> Entities.map[match.value]
            decimal.isNotEmpty() -> decimal.toIntOrNull()
            else -> hex.toIntOrNull(16)
        }
        if (code == null || code !in 1..0x10FFFF || code in 0xD800..0xDFFF) {
            match.value
        } else {
            codePointToString(code)
        }
    }
}

private fun codePointToString(code: Int): String {
    if (code <= 0xFFFF) return code.toChar().toString()
    val adjusted = code - 0x10000
    return charArrayOf(
        (0xD800 + (adjusted shr 10)).toChar(),
        (0xDC00 + (adjusted and 0x3FF)).toChar(),
    ).concatToString()
}

private fun MarkdownInline.visible(): String = when (this) {
    is MarkdownInline.Plain -> text
    is MarkdownInline.Strong -> text
    is MarkdownInline.Emphasis -> text
    is MarkdownInline.Code -> text
    is MarkdownInline.Link -> text
}

private fun MarkdownInline.splitOnNewlines(): List<MarkdownInline> {
    val raw = visible()
    if ('\n' !in raw) return listOf(this)
    return raw.split('\n').map { part ->
        when (this) {
            is MarkdownInline.Plain -> MarkdownInline.Plain(part)
            is MarkdownInline.Strong -> MarkdownInline.Strong(part)
            is MarkdownInline.Emphasis -> MarkdownInline.Emphasis(part)
            is MarkdownInline.Code -> MarkdownInline.Code(part)
            is MarkdownInline.Link -> MarkdownInline.Link(part, url)
        }
    }
}

private fun List<MarkdownInline>.mergePlain(): List<MarkdownInline> {
    if (isEmpty()) return this
    val merged = ArrayList<MarkdownInline>(size)
    for (part in this) {
        val previous = merged.lastOrNull()
        when {
            part is MarkdownInline.Plain && part.text.isEmpty() -> Unit
            part is MarkdownInline.Plain && previous is MarkdownInline.Plain -> {
                merged[merged.lastIndex] = MarkdownInline.Plain(previous.text + part.text)
            }
            else -> merged += part
        }
    }
    return merged
}

private fun unwrapAngles(value: String): String {
    if (value.length >= 2 && value.first() == '<' && value.last() == '>') {
        return value.substring(1, value.lastIndex)
    }
    return value
}
