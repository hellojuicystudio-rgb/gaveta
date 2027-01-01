// SPDX-License-Identifier: GPL-3.0-only
package com.hellojuicystudio.gaveta.ui.components

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.hellojuicystudio.gaveta.R
import com.hellojuicystudio.gaveta.ui.theme.LocalGavetaColors
import java.io.ByteArrayInputStream
import android.graphics.Color as AndroidColor

enum class NoteFileType(
    val extension: String,
    val label: String,
    val mimeType: String,
) {
    TXT(".txt", ".txt", "text/plain"),
    MD(".md", ".md", "text/markdown"),
    HTML(".html", ".html", "text/html"),
    ;

    companion object {
        fun fromFileName(name: String?): NoteFileType {
            val lower = name.orEmpty().lowercase()
            return when {
                lower.endsWith(".md") -> MD
                lower.endsWith(".html") || lower.endsWith(".htm") -> HTML
                else -> TXT
            }
        }

        fun stripKnownExtension(name: String): String = name.replace(Regex("\\.(txt|md|html|htm)$", RegexOption.IGNORE_CASE), "")
    }
}

/**
 * Pill-shaped ExposedDropdownMenuBox selector for `.txt`, `.md`, and `.html` note types.
 * Never blurs or dims the editor behind it — applies blur strictly inside the menu container
 * via [ExpressiveMenuSurface] when enabled and supported.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteTypeSelectorPill(
    selectedType: NoteFileType,
    onSelectType: (NoteFileType) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier =
                Modifier
                    .heightIn(min = 48.dp)
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                    .testTag("note_type_selector_pill"),
        ) {
            Row(
                modifier = Modifier.padding(start = 14.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = selectedType.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = "Tipo de nota",
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            matchTextFieldWidth = false,
            shape = ExpressiveMenuShape,
            containerColor = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null,
        ) {
            ExpressiveMenuSurface(
                minWidth = 176.dp,
                maxWidth = 220.dp,
                transformOrigin = TransformOrigin(1f, 0f),
            ) {
                NoteFileType.entries.forEach { option ->
                    val isSelected = option == selectedType
                    val iconRes =
                        when (option) {
                            NoteFileType.TXT -> R.drawable.solar_document_outline
                            NoteFileType.MD -> R.drawable.solar_rename_outline
                            NoteFileType.HTML -> R.drawable.solar_file_outline
                        }
                    ExpressiveDropdownMenuItem(
                        text = option.label,
                        iconRes = iconRes,
                        selected = isSelected,
                        onClick = {
                            expanded = false
                            if (option != selectedType) {
                                onSelectType(option)
                            }
                        },
                        testTag = "note_type_option_${option.name.lowercase()}",
                    )
                }
            }
        }
    }
}

/**
 * Inserts wrapping Markdown syntax (e.g. `**` / `**`) around the current selection or cursor.
 */
fun wrapSelectionWith(
    value: TextFieldValue,
    prefix: String,
    suffix: String,
    placeholder: String = "",
): TextFieldValue {
    val text = value.text
    val start = value.selection.min.coerceIn(0, text.length)
    val end = value.selection.max.coerceIn(0, text.length)
    val selected = text.substring(start, end)
    val inner = selected.ifEmpty { placeholder }
    val updated = text.substring(0, start) + prefix + inner + suffix + text.substring(end)
    val newCursorStart = start + prefix.length
    val newCursorEnd = newCursorStart + inner.length
    return TextFieldValue(
        text = updated,
        selection = TextRange(newCursorStart, newCursorEnd),
    )
}

/**
 * Inserts a prefix at the start of the current line (e.g. `# `, `- `, `- [ ] `).
 */
fun insertLinePrefix(
    value: TextFieldValue,
    prefix: String,
): TextFieldValue {
    val text = value.text
    val cursor = value.selection.min.coerceIn(0, text.length)
    val lineStart = text.lastIndexOf('\n', startIndex = (cursor - 1).coerceAtLeast(0)).let { if (it < 0) 0 else it + 1 }
    val updated = text.substring(0, lineStart) + prefix + text.substring(lineStart)
    val newCursor = cursor + prefix.length
    return TextFieldValue(
        text = updated,
        selection = TextRange(newCursor),
    )
}

/**
 * Inserts raw text directly at the cursor position (replacing selection if any).
 */
fun insertAtCursor(
    value: TextFieldValue,
    snippet: String,
    cursorOffsetFromEnd: Int = 0,
): TextFieldValue {
    val text = value.text
    val start = value.selection.min.coerceIn(0, text.length)
    val end = value.selection.max.coerceIn(0, text.length)
    val updated = text.substring(0, start) + snippet + text.substring(end)
    val newCursor = (start + snippet.length - cursorOffsetFromEnd).coerceIn(0, updated.length)
    return TextFieldValue(
        text = updated,
        selection = TextRange(newCursor),
    )
}

/**
 * Lightweight native Markdown renderer:
 * - Headings (`#`, `##`, `###`) in `headlineSmall` bold
 * - Bold (`**text**`), Italic (`*text*`), inline code (`` `code` ``)
 * - Unordered lists (`- `, `* `) with tonal bullet markers
 * - Checklists (`- [ ] `, `- [x] `, `[ ] `, `[x] `) with tonal indicators
 */
@Composable
fun MarkdownPreviewContent(
    markdown: String,
    modifier: Modifier = Modifier,
) {
    val lines = remember(markdown) { markdown.replace("\r\n", "\n").split('\n') }
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceContainerHighest

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (markdown.isBlank()) {
            Text(
                text = "Nada para visualizar ainda.",
                style = MaterialTheme.typography.bodyLarge,
                color = onSurfaceVariant,
            )
            return@Column
        }

        lines.forEach { rawLine ->
            val trimmed = rawLine.trimStart()
            when {
                trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ") -> {
                    val headingText = trimmed.dropWhile { it == '#' }.trimStart()
                    Text(
                        text = formatInlineMarkdown(headingText, primary, codeBg, isBoldBase = true),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = onSurface,
                    )
                }

                trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") ||
                    trimmed.startsWith("[x] ") || trimmed.startsWith("[X] ") -> {
                    val itemText =
                        trimmed
                            .removePrefix("- [x] ")
                            .removePrefix("- [X] ")
                            .removePrefix("[x] ")
                            .removePrefix("[X] ")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(top = 3.dp)
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Concluído",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Text(
                            text = formatInlineMarkdown(itemText, primary, codeBg),
                            style =
                                MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                ),
                            color = onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                trimmed.startsWith("- [ ] ") || trimmed.startsWith("[ ] ") -> {
                    val itemText = trimmed.removePrefix("- [ ] ").removePrefix("[ ] ")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(top = 3.dp)
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                        )
                        Text(
                            text = formatInlineMarkdown(itemText, primary, codeBg),
                            style = MaterialTheme.typography.bodyLarge,
                            color = onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    val itemText = trimmed.drop(2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .padding(top = 9.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                        )
                        Text(
                            text = formatInlineMarkdown(itemText, primary, codeBg),
                            style = MaterialTheme.typography.bodyLarge,
                            color = onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                rawLine.isBlank() -> {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                else -> {
                    Text(
                        text = formatInlineMarkdown(rawLine, primary, codeBg),
                        style = MaterialTheme.typography.bodyLarge,
                        color = onSurface,
                    )
                }
            }
        }
    }
}

private fun formatInlineMarkdown(
    text: String,
    accentColor: Color,
    codeBg: Color,
    isBoldBase: Boolean = false,
): AnnotatedString =
    buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > i + 2) {
                        val content = text.substring(i + 2, end)
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        append(content)
                        pop()
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }

                text[i] == '*' -> {
                    val end = text.indexOf('*', i + 1)
                    if (end > i + 1) {
                        val content = text.substring(i + 1, end)
                        pushStyle(
                            SpanStyle(
                                fontStyle = FontStyle.Italic,
                                fontWeight = if (isBoldBase) FontWeight.Bold else null,
                            ),
                        )
                        append(content)
                        pop()
                        i = end + 1
                    } else {
                        append('*')
                        i++
                    }
                }

                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end > i + 1) {
                        val content = text.substring(i + 1, end)
                        pushStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = codeBg,
                                color = accentColor,
                            ),
                        )
                        append(" $content ")
                        pop()
                        i = end + 1
                    } else {
                        append('`')
                        i++
                    }
                }

                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }

private data class HtmlSyntaxColors(
    val tag: Color,
    val attribute: Color,
    val stringValue: Color,
    val comment: Color,
)

/**
 * Highlights HTML tags, attribute names, quoted string values, and comments
 * without altering character offsets.
 */
private class HtmlSyntaxVisualTransformation(
    private val colors: HtmlSyntaxColors,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val highlighted =
            buildAnnotatedString {
                append(raw)
                // Comments <!-- ... -->
                val commentRegex = Regex("<!--[\\s\\S]*?-->")
                val commentRanges = mutableListOf<IntRange>()
                commentRegex.findAll(raw).forEach { match ->
                    commentRanges.add(match.range)
                    addStyle(
                        style = SpanStyle(color = colors.comment, fontStyle = FontStyle.Italic),
                        start = match.range.first,
                        end = match.range.last + 1,
                    )
                }

                // Tags <...>
                val tagRegex = Regex("</?[a-zA-Z0-9-]+[^>]*?/?>")
                val attrRegex = Regex("\\s([a-zA-Z_:][-a-zA-Z0-9_:.]*)(?=\\s*=|\\s|>|/>)")
                val stringRegex = Regex("\"[^\"]*\"|'[^']*'")

                tagRegex.findAll(raw).forEach { tagMatch ->
                    val inComment = commentRanges.any { tagMatch.range.first in it }
                    if (inComment) return@forEach

                    val tagText = tagMatch.value
                    val baseOffset = tagMatch.range.first

                    // Highlight opening/closing tag name and angle brackets
                    val tagNameMatch = Regex("^</?[a-zA-Z0-9-]+").find(tagText)
                    if (tagNameMatch != null) {
                        addStyle(
                            style = SpanStyle(color = colors.tag, fontWeight = FontWeight.SemiBold),
                            start = baseOffset + tagNameMatch.range.first,
                            end = baseOffset + tagNameMatch.range.last + 1,
                        )
                    }
                    if (tagText.endsWith("/>")) {
                        addStyle(
                            style = SpanStyle(color = colors.tag, fontWeight = FontWeight.SemiBold),
                            start = baseOffset + tagText.length - 2,
                            end = baseOffset + tagText.length,
                        )
                    } else if (tagText.endsWith(">")) {
                        addStyle(
                            style = SpanStyle(color = colors.tag, fontWeight = FontWeight.SemiBold),
                            start = baseOffset + tagText.length - 1,
                            end = baseOffset + tagText.length,
                        )
                    }

                    // Highlight attributes
                    attrRegex.findAll(tagText).forEach { attrMatch ->
                        val nameGroup = attrMatch.groups[1] ?: return@forEach
                        addStyle(
                            style = SpanStyle(color = colors.attribute),
                            start = baseOffset + nameGroup.range.first,
                            end = baseOffset + nameGroup.range.last + 1,
                        )
                    }

                    // Highlight strings
                    stringRegex.findAll(tagText).forEach { strMatch ->
                        addStyle(
                            style = SpanStyle(color = colors.stringValue),
                            start = baseOffset + strMatch.range.first,
                            end = baseOffset + strMatch.range.last + 1,
                        )
                    }
                }
            }
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}

private val VoidHtmlTags =
    setOf("area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta", "param", "source", "track", "wbr")

/**
 * Lightweight 2-space HTML formatter for the bottom action bar "Formatar" button.
 */
fun formatHtmlCode(raw: String): String {
    if (raw.isBlank()) return raw
    val tokens =
        Regex("(<!--[\\s\\S]*?-->|<[^>]+>|[^<]+)")
            .findAll(raw)
            .map { it.value.trim() }
            .filter { it.isNotEmpty() }
            .toList()
    var indent = 0
    val sb = StringBuilder()
    tokens.forEach { token ->
        val isClosing = token.startsWith("</")
        val isSelfClosing = token.endsWith("/>") || token.startsWith("<!") || token.startsWith("<?")
        val tagName =
            Regex("^</?([a-zA-Z0-9-]+)")
                .find(token)
                ?.groupValues
                ?.getOrNull(1)
                ?.lowercase()
        val isVoid = tagName != null && tagName in VoidHtmlTags
        if (isClosing && indent > 0) indent--
        if (sb.isNotEmpty()) sb.append('\n')
        sb.append("  ".repeat(indent)).append(token)
        if (token.startsWith("<") && !isClosing && !isSelfClosing && !isVoid) {
            indent++
        }
    }
    return sb.toString()
}

/**
 * Monospace HTML code editor with left line-number gutter, theme-adaptive syntax highlighting,
 * and horizontal scrolling (no line wrapping).
 */
@Composable
fun HtmlCodeEditorField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalGavetaColors.current.isDark
    val syntaxColors =
        remember(isDark) {
            if (isDark) {
                HtmlSyntaxColors(
                    tag = Color(0xFF75ADFF),
                    attribute = Color(0xFFC7A2FF),
                    stringValue = Color(0xFF64E388),
                    comment = Color(0xFF8E9099),
                )
            } else {
                HtmlSyntaxColors(
                    tag = Color(0xFF1B56DB),
                    attribute = Color(0xFF7A3FE0),
                    stringValue = Color(0xFF16803B),
                    comment = Color(0xFF6B7280),
                )
            }
        }
    val transformation = remember(syntaxColors) { HtmlSyntaxVisualTransformation(syntaxColors) }
    val lineCount = remember(value.text) { value.text.count { it == '\n' } + 1 }
    val hScroll = rememberScrollState()
    val codeLineHeight = 22.sp
    val codeStyle =
        MaterialTheme.typography.bodyMedium.copy(
            fontFamily = FontFamily.Monospace,
            lineHeight = codeLineHeight,
            color = MaterialTheme.colorScheme.onSurface,
        )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
        ) {
            // Line numbers gutter
            Column(
                modifier =
                    Modifier
                        .widthIn(min = 38.dp)
                        .padding(start = 10.dp, end = 8.dp),
                horizontalAlignment = Alignment.End,
            ) {
                for (n in 1..lineCount) {
                    Text(
                        text = n.toString(),
                        style =
                            MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontFeatureSettings = "tnum",
                                lineHeight = codeLineHeight,
                            ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        textAlign = TextAlign.End,
                    )
                }
            }

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .horizontalScroll(hScroll)
                        .padding(end = 14.dp),
            ) {
                if (value.text.isEmpty()) {
                    Text(
                        text = "<!DOCTYPE html>\n<html>\n  <body>\n    <h1>Olá</h1>\n  </body>\n</html>",
                        style = codeStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        softWrap = false,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = codeStyle,
                    visualTransformation = transformation,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier =
                        Modifier
                            .widthIn(min = 260.dp)
                            .testTag("note_html_code_field"),
                )
            }
        }
    }
}

/**
 * Sandboxed HTML preview backed by Android [WebView]:
 * - Network loads, images, external navigation, content access, and local file access are blocked.
 * - JavaScript is disabled by default; an explicit per-note opt-in toggle enables it only for
 *   this note session while showing a clear `bodySmall` warning.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxedHtmlPreview(
    html: String,
    jsEnabled: Boolean,
    onToggleJs: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showSecurityBanner: Boolean = true,
    fullScreen: Boolean = false,
) {
    val context = LocalContext.current
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
    val surfaceArgb = remember(surfaceColor) { surfaceColor.toArgb() }

    val webView =
        remember(context) {
            WebView(context).apply {
                setBackgroundColor(surfaceArgb)
                settings.apply {
                    javaScriptEnabled = false
                    blockNetworkLoads = true
                    blockNetworkImage = true
                    allowFileAccess = false
                    allowContentAccess = false
                    @Suppress("DEPRECATION")
                    allowFileAccessFromFileURLs = false
                    @Suppress("DEPRECATION")
                    allowUniversalAccessFromFileURLs = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    cacheMode = WebSettings.LOAD_NO_CACHE
                    domStorageEnabled = false
                    @Suppress("DEPRECATION")
                    databaseEnabled = false
                    javaScriptCanOpenWindowsAutomatically = false
                    setSupportMultipleWindows(false)
                    loadWithOverviewMode = true
                    useWideViewPort = false
                }
                webViewClient =
                    object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean = true

                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse =
                            WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(ByteArray(0)),
                            )
                    }
            }
        }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    if (fullScreen) {
        AndroidView(
            factory = { webView },
            update = { view ->
                view.setBackgroundColor(if (surfaceArgb == 0) AndroidColor.TRANSPARENT else surfaceArgb)
                view.settings.javaScriptEnabled = jsEnabled
                view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            },
            modifier =
                modifier
                    .fillMaxSize()
                    .testTag("note_html_webview_preview"),
        )
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showSecurityBanner) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text =
                            if (jsEnabled) {
                                "JavaScript ativo somente para esta nota. Rede e arquivos locais seguem bloqueados."
                            } else {
                                "JavaScript desativado por segurança. Ative apenas se confiar nesta nota."
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = jsEnabled,
                        onCheckedChange = onToggleJs,
                        modifier = Modifier.testTag("note_html_js_toggle"),
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = surfaceColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 280.dp),
        ) {
            AndroidView(
                factory = { webView },
                update = { view ->
                    view.setBackgroundColor(if (surfaceArgb == 0) AndroidColor.TRANSPARENT else surfaceArgb)
                    view.settings.javaScriptEnabled = jsEnabled
                    view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .testTag("note_html_webview_preview"),
            )
        }
    }
}
