package com.ims.app.ui.components

import android.content.Context
import android.graphics.Typeface
import android.text.Editable
import android.text.Spannable
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

/* ═══════════════════════════════════════════════════════════════ */
/*  Custom EditText – reports selection changes to Compose        */
/* ═══════════════════════════════════════════════════════════════ */

class RichEditText(context: Context) : EditText(context) {
    var onSelectionChangeListener: (() -> Unit)? = null

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        onSelectionChangeListener?.invoke()
    }
}

/* ═══════════════════════════════════════════════════════════════ */
/*  Shared state between RtfEditorField and RtfFormattingBar      */
/* ═══════════════════════════════════════════════════════════════ */

class RtfEditorState {
    internal var editTextRef by mutableStateOf<RichEditText?>(null)
    internal var savedSelStart by mutableStateOf(-1)
    internal var savedSelEnd   by mutableStateOf(-1)

    var isBoldActive      by mutableStateOf(false); internal set
    var isItalicActive    by mutableStateOf(false); internal set
    var isUnderlineActive by mutableStateOf(false); internal set
    var isStrikeActive    by mutableStateOf(false); internal set
    var activeTextColor   by mutableStateOf<Color?>(null); internal set

    /** Re-read spans at the cursor and refresh all toggle flags. */
    internal fun refreshToolbar() {
        val et  = editTextRef ?: return
        val s   = et.selectionStart
        val e   = et.selectionEnd
        val txt = et.text ?: return
        if (s < 0) return

        val lo = if (s == e && s > 0) s - 1 else s
        val hi = if (s == e && s > 0) s else e
        if (lo < 0 || hi > txt.length) return

        val styles = txt.getSpans(lo, hi, StyleSpan::class.java)
        isBoldActive      = styles.any { it.style == Typeface.BOLD || it.style == Typeface.BOLD_ITALIC }
        isItalicActive    = styles.any { it.style == Typeface.ITALIC || it.style == Typeface.BOLD_ITALIC }
        isUnderlineActive = txt.getSpans(lo, hi, UnderlineSpan::class.java).isNotEmpty()
        isStrikeActive    = txt.getSpans(lo, hi, StrikethroughSpan::class.java).isNotEmpty()

        val colorSpans = txt.getSpans(lo, hi, ForegroundColorSpan::class.java)
        activeTextColor = if (colorSpans.isNotEmpty()) Color(colorSpans.last().foregroundColor) else null
    }
}

@Composable
fun rememberRtfEditorState(): RtfEditorState = remember { RtfEditorState() }

/* ═══════════════════════════════════════════════════════════════ */
/*  Editor field – just the rich EditText, no toolbar             */
/* ═══════════════════════════════════════════════════════════════ */

@Composable
fun RtfEditorField(
    state: RtfEditorState,
    html: String,
    onHtmlChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Start writing..."
) {
    val resolvedTextColor = LocalTextStyle.current.color.let { c ->
        if (c == Color.Unspecified) MaterialTheme.colorScheme.onSurface else c
    }
    val textArgb = resolvedTextColor.toArgb()
    val hintArgb = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            RichEditText(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                gravity = Gravity.TOP or Gravity.START
                setPadding(48, 16, 48, 16)
                background = null
                setTextColor(textArgb)
                setHintTextColor(hintArgb)
                hint = placeholder
                textSize = 16f
                setLineSpacing(6f, 1.1f)

                if (html.isNotEmpty()) {
                    setText(HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT))
                }

                onSelectionChangeListener = {
                    if (selectionStart != selectionEnd) {
                        state.savedSelStart = selectionStart
                        state.savedSelEnd   = selectionEnd
                    }
                    state.refreshToolbar()
                }

                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
                    override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
                    override fun afterTextChanged(s: Editable?) {
                        s?.let {
                            onHtmlChange(normalizeHtml(
                                HtmlCompat.toHtml(it, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
                            ))
                        }
                        post { state.refreshToolbar() }
                    }
                })
            }
        },
        update = { view ->
            state.editTextRef = view
            view.setTextColor(textArgb)
            view.setHintTextColor(hintArgb)
        }
    )
}

/* ═══════════════════════════════════════════════════════════════ */
/*  Colour palette used by the bottom bar                         */
/* ═══════════════════════════════════════════════════════════════ */

private val TEXT_COLORS: List<Pair<Color?, String>> = listOf(
    null                   to "Default",
    Color(0xFFEF5350)      to "Red",
    Color(0xFFFF9800)      to "Orange",
    Color(0xFFFDD835)      to "Yellow",
    Color(0xFF66BB6A)      to "Green",
    Color(0xFF42A5F5)      to "Blue",
    Color(0xFFAB47BC)      to "Purple",
    Color(0xFFEC407A)      to "Pink",
)

/* ═══════════════════════════════════════════════════════════════ */
/*  Bottom formatting bar – Google Keep style                     */
/* ═══════════════════════════════════════════════════════════════ */

@Composable
fun RtfFormattingBar(
    state: RtfEditorState,
    onHtmlChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onAddImageClick: (() -> Unit)? = null
) {
    var showColorPicker by remember { mutableStateOf(false) }
    val outlineColor = MaterialTheme.colorScheme.outline

    Surface(
        tonalElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Divider(color = outlineColor.copy(alpha = 0.3f), thickness = 0.5.dp)

            /* ── Colour palette (slides in above the icons) ─── */
            if (showColorPicker) {
                Surface(
                    tonalElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TEXT_COLORS.forEach { (color, _) ->
                            val isActive = state.activeTextColor == color ||
                                    (color == null && state.activeTextColor == null)
                            val defaultOnSurface = MaterialTheme.colorScheme.onSurface
                            val swatchColor = color ?: defaultOnSurface

                            Box(
                                modifier = Modifier
                                    .size(if (isActive) 32.dp else 28.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (isActive) Modifier.border(
                                            2.dp,
                                            MaterialTheme.colorScheme.primary,
                                            CircleShape
                                        )
                                        else Modifier.border(
                                            1.dp,
                                            outlineColor.copy(alpha = 0.5f),
                                            CircleShape
                                        )
                                    )
                                    .background(swatchColor, CircleShape)
                                    .clickable {
                                        applyColorSpan(state, color, onHtmlChange)
                                        showColorPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // "A" marker on the default swatch
                                if (color == null) {
                                    Text(
                                        "A",
                                        color = MaterialTheme.colorScheme.surface,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                Divider(color = outlineColor.copy(alpha = 0.2f), thickness = 0.5.dp)
            }

            /* ── Main icon row ─────────────────────────────── */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatToggleButton(Icons.Default.FormatBold, "Bold", state.isBoldActive) {
                    toggleSpan<StyleSpan>(
                        state, { StyleSpan(Typeface.BOLD) }, { it.style == Typeface.BOLD }, onHtmlChange
                    )
                }
                FormatToggleButton(Icons.Default.FormatItalic, "Italic", state.isItalicActive) {
                    toggleSpan<StyleSpan>(
                        state, { StyleSpan(Typeface.ITALIC) }, { it.style == Typeface.ITALIC }, onHtmlChange
                    )
                }

                ToolbarDivider(outlineColor)

                FormatToggleButton(Icons.Default.FormatUnderlined, "Underline", state.isUnderlineActive) {
                    toggleSpan<UnderlineSpan>(
                        state, { UnderlineSpan() }, { true }, onHtmlChange
                    )
                }
                FormatToggleButton(Icons.Default.FormatStrikethrough, "Strikethrough", state.isStrikeActive) {
                    toggleSpan<StrikethroughSpan>(
                        state, { StrikethroughSpan() }, { true }, onHtmlChange
                    )
                }

                ToolbarDivider(outlineColor)

                // Colour-dot toggle
                IconButton(
                    onClick = { showColorPicker = !showColorPicker },
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(
                                width = if (showColorPicker) 2.dp else 1.5.dp,
                                color = if (showColorPicker) MaterialTheme.colorScheme.primary
                                        else outlineColor,
                                shape = CircleShape
                            )
                            .background(
                                color = state.activeTextColor
                                    ?: MaterialTheme.colorScheme.onSurface,
                                shape = CircleShape
                            )
                    )
                }

                if (onAddImageClick != null) {
                    ToolbarDivider(outlineColor)
                    
                    IconButton(
                        onClick = onAddImageClick,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add image",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/* ─────────────────────────────────────────────────────────────── */
/*  Small reusable composables                                    */
/* ─────────────────────────────────────────────────────────────── */

@Composable
private fun ToolbarDivider(color: Color) {
    Spacer(Modifier.width(2.dp))
    Box(
        Modifier
            .width(1.dp)
            .height(24.dp)
            .background(color.copy(alpha = 0.4f))
    )
    Spacer(Modifier.width(2.dp))
}

@Composable
private fun FormatToggleButton(
    icon: ImageVector,
    description: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val activeColor   = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(38.dp)
            .then(
                if (isActive) Modifier.background(
                    activeColor.copy(alpha = 0.14f),
                    RoundedCornerShape(8.dp)
                ) else Modifier
            )
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (isActive) activeColor else inactiveColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

/* ─────────────────────────────────────────────────────────────── */
/*  Span toggling (Bold / Italic / Underline / Strikethrough)     */
/* ─────────────────────────────────────────────────────────────── */

private inline fun <reified T : Any> toggleSpan(
    state: RtfEditorState,
    crossinline factory: () -> Any,
    crossinline matcher: (T) -> Boolean,
    noinline onHtmlChange: (String) -> Unit
) {
    val et = state.editTextRef ?: return
    val selStart = state.savedSelStart
    val selEnd   = state.savedSelEnd
    if (selStart == selEnd || selStart < 0 || selEnd < 0) return
    val lo = minOf(selStart, selEnd)
    val hi = maxOf(selStart, selEnd)
    if (lo > et.text.length || hi > et.text.length) return

    et.requestFocus()
    et.setSelection(lo, hi)

    val existing = et.text.getSpans(lo, hi, T::class.java).filter(matcher)
    if (existing.isNotEmpty()) {
        existing.forEach { et.text.removeSpan(it) }
    } else {
        et.text.setSpan(factory(), lo, hi, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    onHtmlChange(normalizeHtml(
        HtmlCompat.toHtml(et.text, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
    ))
    state.refreshToolbar()
}

/* ─────────────────────────────────────────────────────────────── */
/*  Colour-span helper                                            */
/* ─────────────────────────────────────────────────────────────── */

private fun applyColorSpan(
    state: RtfEditorState,
    color: Color?,
    onHtmlChange: (String) -> Unit
) {
    val et = state.editTextRef ?: return
    val selStart = state.savedSelStart
    val selEnd   = state.savedSelEnd
    if (selStart == selEnd || selStart < 0 || selEnd < 0) return
    val lo = minOf(selStart, selEnd)
    val hi = maxOf(selStart, selEnd)
    if (lo > et.text.length || hi > et.text.length) return

    et.requestFocus()
    et.setSelection(lo, hi)

    // Remove every existing colour span that overlaps the selection
    et.text.getSpans(lo, hi, ForegroundColorSpan::class.java)
        .forEach { et.text.removeSpan(it) }

    // null → "use default text colour" (just remove, don't re-add)
    if (color != null) {
        et.text.setSpan(
            ForegroundColorSpan(color.toArgb()),
            lo, hi,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }

    onHtmlChange(normalizeHtml(
        HtmlCompat.toHtml(et.text, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
    ))
    state.refreshToolbar()
}

/* ─────────────────────────────────────────────────────────────── */
/*  HTML normalisation – <del> round-trip fix                     */
/* ─────────────────────────────────────────────────────────────── */

private fun normalizeHtml(html: String): String {
    return html.replace(
        Regex("""<span style="text-decoration:line-through;">(.*?)</span>""", RegexOption.DOT_MATCHES_ALL),
        "<del>$1</del>"
    )
}
