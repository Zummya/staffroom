package com.ims.app.ui.components

import android.widget.TextView
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

/**
 * Renders an HTML string inside a native [TextView], properly inheriting
 * the Material-3 text colour even when [LocalTextStyle] reports
 * [Color.Unspecified] (the root cause of the "invisible text" bug).
 */
@Composable
fun HtmlText(
    html: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE
) {
    // Fix: fall back to onSurface when LocalTextStyle colour is Unspecified
    val resolvedColor = LocalTextStyle.current.color.let { c ->
        if (c == Color.Unspecified) MaterialTheme.colorScheme.onSurface else c
    }
    val textColor = resolvedColor.toArgb()
    val textSizeSp = LocalTextStyle.current.fontSize.value.let {
        if (it.isNaN()) 14f else it
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                this.maxLines = maxLines
                if (maxLines < Int.MAX_VALUE) {
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
                setTextColor(textColor)
                textSize = textSizeSp
                setLineSpacing(4f, 1.05f)
            }
        },
        update = { view ->
            view.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
            view.setTextColor(textColor)
            view.textSize = textSizeSp
        }
    )
}
