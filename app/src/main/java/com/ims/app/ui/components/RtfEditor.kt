package com.ims.app.ui.components

import android.content.Context
import android.graphics.Typeface
import android.text.Editable
import android.text.Spannable
import android.text.TextWatcher
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

/**
 * Custom EditText that notifies on selection / cursor changes,
 * enabling real-time toolbar state updates (Google-Keep style).
 */
class RichEditText(context: Context) : EditText(context) {
    var onSelectionChangeListener: (() -> Unit)? = null

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        onSelectionChangeListener?.invoke()
    }
}

/**
 * A WYSIWYG rich-text editor inspired by Google Keep / Notes.
 *
 * Features:
 *  - Bold, Italic, Underline, Strikethrough toggle buttons
 *  - Toolbar highlights which formats are active at the current cursor
 *  - Live formatting preview while editing
 *  - Persists content as HTML via [onHtmlChange]
 */
@Composable
fun RtfEditor(
    html: String,
    onHtmlChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Start writing..."
) {
    var editTextRef by remember { mutableStateOf<RichEditText?>(null) }

    /* ── Resolve colours safely (fixes the invisible-text bug) ── */
    val resolvedTextColor = LocalTextStyle.current.color.let { c ->
        if (c == Color.Unspecified) MaterialTheme.colorScheme.onSurface else c
    }
    val textArgb   = resolvedTextColor.toArgb()
    val hintArgb   = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val surfaceArgb = MaterialTheme.colorScheme.surface.toArgb()

    /* ── Toolbar toggle state ─────────────────────────────────── */
    var isBoldActive      by remember { mutableStateOf(false) }
    var isItalicActive    by remember { mutableStateOf(false) }
    var isUnderlineActive by remember { mutableStateOf(false) }
    var isStrikeActive    by remember { mutableStateOf(false) }

    /** Inspect spans around the cursor and update toggle flags. */
    fun refreshToolbar(et: EditText) {
        val s = et.selectionStart
        val e = et.selectionEnd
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
    }

    val borderShape  = RoundedCornerShape(12.dp)
    val outlineColor = MaterialTheme.colorScheme.outline

    Column(
        modifier = modifier
            .clip(borderShape)
            .border(1.dp, outlineColor, borderShape)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        /* ── Formatting toolbar ───────────────────────────────── */
        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatToggleButton(Icons.Default.FormatBold, "Bold", isBoldActive) {
                    toggleSpan<StyleSpan>(editTextRef, { StyleSpan(Typeface.BOLD) }, { it.style == Typeface.BOLD }, onHtmlChange)
                    editTextRef?.let(::refreshToolbar)
                }
                FormatToggleButton(Icons.Default.FormatItalic, "Italic", isItalicActive) {
                    toggleSpan<StyleSpan>(editTextRef, { StyleSpan(Typeface.ITALIC) }, { it.style == Typeface.ITALIC }, onHtmlChange)
                    editTextRef?.let(::refreshToolbar)
                }

                // Subtle vertical separator
                Spacer(Modifier.width(2.dp))
                Box(
                    Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(outlineColor.copy(alpha = 0.4f))
                )
                Spacer(Modifier.width(2.dp))

                FormatToggleButton(Icons.Default.FormatUnderlined, "Underline", isUnderlineActive) {
                    toggleSpan<UnderlineSpan>(editTextRef, { UnderlineSpan() }, { true }, onHtmlChange)
                    editTextRef?.let(::refreshToolbar)
                }
                FormatToggleButton(Icons.Default.FormatStrikethrough, "Strikethrough", isStrikeActive) {
                    toggleSpan<StrikethroughSpan>(editTextRef, { StrikethroughSpan() }, { true }, onHtmlChange)
                    editTextRef?.let(::refreshToolbar)
                }
            }
        }

        Divider(color = outlineColor.copy(alpha = 0.3f), thickness = 0.5.dp)

        /* ── Rich EditText area ───────────────────────────────── */
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { ctx ->
                RichEditText(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    gravity = Gravity.TOP or Gravity.START
                    setPadding(48, 32, 48, 32)
                    background = null
                    setBackgroundColor(surfaceArgb)
                    setTextColor(textArgb)
                    setHintTextColor(hintArgb)
                    hint = placeholder
                    textSize = 16f
                    setLineSpacing(6f, 1.1f)

                    if (html.isNotEmpty()) {
                        setText(HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT))
                    }

                    // Update toolbar whenever cursor moves
                    onSelectionChangeListener = { refreshToolbar(this) }

                    addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
                        override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
                        override fun afterTextChanged(s: Editable?) {
                            s?.let {
                                onHtmlChange(normalizeHtml(
                                    HtmlCompat.toHtml(it, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
                                ))
                            }
                            post { refreshToolbar(this@apply) }
                        }
                    })
                }
            },
            update = { view ->
                editTextRef = view
                view.setTextColor(textArgb)
                view.setHintTextColor(hintArgb)
                view.setBackgroundColor(surfaceArgb)
            }
        )
    }
}

/* ─────────────────────────────────────────────────────────────── */
/*  Toggle-state formatting button (highlights when active)       */
/* ─────────────────────────────────────────────────────────────── */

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
/*  Span toggling helper (add ↔ remove)                           */
/* ─────────────────────────────────────────────────────────────── */

private inline fun <reified T : Any> toggleSpan(
    et: EditText?,
    crossinline factory: () -> Any,
    crossinline matcher: (T) -> Boolean,
    noinline onHtmlChange: (String) -> Unit
) {
    et ?: return
    val start = et.selectionStart
    val end   = et.selectionEnd
    if (start == end || start < 0 || end < 0) return          // selection required
    val lo = minOf(start, end)
    val hi = maxOf(start, end)

    val existing = et.text.getSpans(lo, hi, T::class.java).filter(matcher)
    if (existing.isNotEmpty()) {
        existing.forEach { et.text.removeSpan(it) }
    } else {
        et.text.setSpan(factory(), lo, hi, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    onHtmlChange(normalizeHtml(
        HtmlCompat.toHtml(et.text, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
    ))
}

/* ─────────────────────────────────────────────────────────────── */
/*  HTML normalisation – ensure <del> tags survive round-trips     */
/* ─────────────────────────────────────────────────────────────── */

private val STRIKE_OPEN = Regex("""<span style="text-decoration:line-through;">""")
private val STRIKE_CLOSE_AFTER = Regex("""</span>""")

/**
 * Android's [HtmlCompat.toHtml] emits strikethrough as
 * `<span style="text-decoration:line-through;">…</span>`, but its
 * [HtmlCompat.fromHtml] only recognises `<del>` / `<strike>` / `<s>`.
 *
 * This helper rewrites the inline-style form to `<del>` so
 * strikethrough formatting survives a save → reload cycle.
 */
private fun normalizeHtml(html: String): String {
    return html.replace(
        Regex("""<span style="text-decoration:line-through;">(.*?)</span>""", RegexOption.DOT_MATCHES_ALL),
        "<del>$1</del>"
    )
}
