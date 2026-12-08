package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.ui.ChatMessage
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.FormattedAiText
import com.example.ui.theme.ImperialGold

@Composable
fun SuperAiScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    userPrefs: UserPreferences,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onSaveReplyAsProject: (String) -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }
    var lastSent by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val starterPrompts = listOf(
        "Calculate rice, meat & oil for 400-guest Nigerian wedding",
        "Write an Alaga Iduro & Ijoko Yoruba engagement order",
        "Draft a ₦2.5M decor & catering quotation for Moniya client",
        "How do I price my ushering & event planning packages?",
        "Create a 3-drink Nigerian mocktail menu for 150 guests"
    )

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        BrandModuleTopBar(
            title = "3ES Super AI Assistant",
            subtitle = "Module 13 • Understands All 13 Modules & Nigerian Events",
            userPrefs = userPrefs,
            actions = {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("super_ai_clear_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Reset Chat")
                }
            }
        )

        // Quick Starter Prompts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starterPrompts.forEach { prompt ->
                SuggestionChip(
                    onClick = {
                        lastSent = prompt
                        onSendMessage(prompt)
                    },
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isUser) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (msg.isUser) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                if (msg.text.isEmpty() && msg.isStreaming) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                            color = ImperialGold
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("3ES Super AI is thinking...", style = MaterialTheme.typography.bodySmall)
                                    }
                                } else {
                                    FormattedAiText(text = msg.text)
                                    if (!msg.isStreaming && msg.modelUsed.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = msg.modelUsed,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onSaveReplyAsProject(msg.text) }
                                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Filled.BookmarkAdd,
                                                    contentDescription = "Save answer",
                                                    modifier = Modifier.size(14.dp),
                                                    tint = ImperialGold
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    "Save",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ImperialGold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (lastSent.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = { onSendMessage(lastSent) }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retry Last Message")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Composer Bar
        Surface(
            tonalElevation = 3.dp,
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask about Nigerian events, budgets, Alaga, recipes...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("super_ai_input"),
                    maxLines = 3
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (input.isNotBlank() && !isLoading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(enabled = input.isNotBlank() && !isLoading) {
                            val toSend = input.trim()
                            lastSent = toSend
                            input = ""
                            onSendMessage(toSend)
                        }
                        .testTag("super_ai_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send to 3ES Super AI",
                        tint = if (input.isNotBlank() && !isLoading) ImperialGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
