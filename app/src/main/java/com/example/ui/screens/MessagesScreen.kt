package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.MessageThread
import com.example.data.model.initialsFor
import com.example.ui.components.HomadeAvatar
import com.example.ui.state.HomadeUiState
import com.example.ui.theme.CampusMint
import com.example.ui.theme.CampusMintLight
import com.example.ui.theme.CampusMintSoft
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MidnightBackground
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessagesScreen(
    uiState: HomadeUiState,
    onOpenThread: (String?) -> Unit,
    onSendMessage: (threadId: String, text: String) -> Unit,
    bottomContentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val activeThread = uiState.threads.find { it.id == uiState.activeThreadId }

    BackHandler(enabled = activeThread != null) {
        onOpenThread(null)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (activeThread != null) {
            val threadMessages = uiState.messages.filter { it.threadId == activeThread.id }
            ChatThreadView(
                thread = activeThread,
                messages = threadMessages,
                onBack = { onOpenThread(null) },
                onSend = { text -> onSendMessage(activeThread.id, text) },
                bottomPadding = bottomContentPadding.calculateBottomPadding(),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
            )
        } else {
            ThreadListView(
                threads = uiState.threads,
                onSelectThread = { onOpenThread(it.id) },
                bottomPadding = bottomContentPadding.calculateBottomPadding(),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
            )
        }
    }
}

@Composable
private fun ThreadListView(
    threads: List<MessageThread>,
    onSelectThread: (MessageThread) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    val timeFormatter = remember { SimpleDateFormat("MMM d", Locale.US) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = bottomPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Messages",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PrimaryText,
                )
                Text(
                    text = "Chat directly with fellow students & alumni hosts",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (threads.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = null,
                            tint = CampusMintLight,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "No conversations yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = PrimaryText,
                        )
                        Text(
                            text = "Book a stay to start chatting with your host.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText,
                        )
                    }
                }
            }
        } else {
            items(threads, key = { it.id }) { thread ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onSelectThread(thread) }
                        .testTag("message_thread_${thread.id}"),
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(
                        1.dp,
                        if (thread.unreadCount > 0) ScholarGold.copy(alpha = 0.5f) else CharcoalBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HomadeAvatar(
                            initials = initialsFor(thread.hostName),
                            size = 50.dp,
                            accentColor = if (thread.unreadCount > 0) ScholarGold else CampusMint,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = thread.hostName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = timeFormatter.format(Date(thread.lastTimestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (thread.unreadCount > 0) ScholarGold else SecondaryText,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = ScholarGold,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "${thread.hostBadge} · ${thread.campusLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CampusMintLight,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = thread.lastMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (thread.unreadCount > 0) PrimaryText else SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (thread.unreadCount > 0) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(ScholarGold),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = thread.unreadCount.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MidnightBackground,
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
}

@Composable
private fun ChatThreadView(
    thread: MessageThread,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val clockFmt = remember { SimpleDateFormat("h:mm a", Locale.US) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier.imePadding(),
    ) {
        // Chat header
        Surface(
            color = ElevatedCharcoal,
            border = BorderStroke(1.dp, CharcoalBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PrimaryText,
                    )
                }
                HomadeAvatar(
                    initials = initialsFor(thread.hostName),
                    size = 40.dp,
                    accentColor = ScholarGold,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = thread.hostName,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                    )
                    Text(
                        text = "${thread.hostBadge} · ${thread.listingTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CampusMintLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { message ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.senderIsMe) Arrangement.End else Arrangement.Start,
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (message.senderIsMe) 18.dp else 4.dp,
                            bottomEnd = if (message.senderIsMe) 4.dp else 18.dp,
                        ),
                        color = if (message.senderIsMe) CampusMintSoft else ElevatedCharcoal,
                        border = BorderStroke(
                            1.dp,
                            if (message.senderIsMe) CampusMint.copy(alpha = 0.5f) else CharcoalBorder,
                        ),
                        modifier = Modifier.widthIn(max = 290.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrimaryText,
                            )
                            Text(
                                text = clockFmt.format(Date(message.timestamp)),
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText,
                                modifier = Modifier.align(Alignment.End),
                            )
                        }
                    }
                }
            }
        }

        // Composer bar above bottom nav
        Surface(
            color = ElevatedCharcoal,
            border = BorderStroke(1.dp, CharcoalBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = bottomPadding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ElevatedSurface,
                    border = BorderStroke(1.dp, CharcoalBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Ask about power outlets, check-in...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedText,
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = PrimaryText),
                            cursorBrush = SolidColor(ScholarGold),
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_message_input"),
                        )
                    }
                }

                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (draft.isNotBlank()) ScholarGold else ElevatedSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = if (draft.isNotBlank()) MidnightBackground else SecondaryText,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}
