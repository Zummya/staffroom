package com.ims.app.ui.components

import android.widget.TextView
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat

@Composable
fun HtmlText(
    html: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE
) {
    val textColor = LocalTextStyle.current.color.toArgb()
    val textSizeSp = LocalTextStyle.current.fontSize.value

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
            }
        },
        update = { view ->
            view.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
            view.setTextColor(textColor)
            view.textSize = textSizeSp
        }
    )
}
