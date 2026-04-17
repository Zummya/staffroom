package com.ims.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ims.app.ui.components.RtfEditorField
import com.ims.app.ui.components.RtfFormattingBar
import com.ims.app.ui.components.rememberRtfEditorState
import com.ims.app.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNewsScreen(
    authorId: Int,
    newsViewModel: NewsViewModel,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val publishSuccess by newsViewModel.publishSuccess.collectAsState()
    val editorState = rememberRtfEditorState()

    LaunchedEffect(publishSuccess) {
        if (publishSuccess) {
            newsViewModel.resetPublishSuccess()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isBlank() || body.isBlank()) {
                                showError = true
                            } else {
                                newsViewModel.createNews(authorId, title, body)
                            }
                        },
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Text(
                            "Publish",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            RtfFormattingBar(
                state = editorState,
                onHtmlChange = { body = it; showError = false }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Title field – borderless, Google Keep style ──────
            TextField(
                value = title,
                onValueChange = { title = it; showError = false },
                placeholder = {
                    Text(
                        "Title",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                textStyle = MaterialTheme.typography.headlineSmall,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )

            // Subtle separator
            Divider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Error hint
            if (showError) {
                Text(
                    text = "Title and body are required",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // ── Body – rich editor fills the remaining space ────
            RtfEditorField(
                state = editorState,
                html = body,
                onHtmlChange = { body = it; showError = false },
                placeholder = "Write your announcement here...",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }
    }
}
