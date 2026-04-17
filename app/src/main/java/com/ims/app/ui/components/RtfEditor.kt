package com.ims.app.ui.components

import android.text.Editable
import android.text.Spannable
import android.text.TextWatcher
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

@Composable
fun RtfEditor(
    html: String,
    onHtmlChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editTextRef by remember { mutableStateOf<EditText?>(null) }
    val textColor = LocalTextStyle.current.color.toArgb()
    val textSizeSp = LocalTextStyle.current.fontSize.value

    Column(modifier = modifier) {
        // Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = {
                applySpan(editTextRef, StyleSpan(android.graphics.Typeface.BOLD), onHtmlChange)
            }) {
                Icon(Icons.Default.FormatBold, "Bold")
            }
            IconButton(onClick = {
                applySpan(editTextRef, StyleSpan(android.graphics.Typeface.ITALIC), onHtmlChange)
            }) {
                Icon(Icons.Default.FormatItalic, "Italic")
            }
            IconButton(onClick = {
                applySpan(editTextRef, UnderlineSpan(), onHtmlChange)
            }) {
                Icon(Icons.Default.FormatUnderlined, "Underline")
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Transparent)
                .padding(8.dp),
            factory = { ctx ->
                EditText(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    gravity = Gravity.TOP or Gravity.START
                    background = null
                    val initialSpanned = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
                    setText(initialSpanned)
                    setTextColor(textColor)
                    textSize = textSizeSp

                    addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                        override fun afterTextChanged(s: Editable?) {
                            if (s != null) {
                                val newHtml = HtmlCompat.toHtml(s, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
                                onHtmlChange(newHtml)
                            }
                        }
                    })
                }
            },
            update = { view ->
                editTextRef = view
            }
        )
    }
}

private fun applySpan(et: EditText?, span: Any, onHtmlChange: (String) -> Unit) {
    et?.let {
        val start = it.selectionStart
        val end = it.selectionEnd
        if (start != end && start >= 0 && end >= 0) {
            val s = minOf(start, end)
            val e = maxOf(start, end)
            it.text.setSpan(span, s, e, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            val newHtml = HtmlCompat.toHtml(it.text, HtmlCompat.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE)
            onHtmlChange(newHtml)
        }
    }
}
