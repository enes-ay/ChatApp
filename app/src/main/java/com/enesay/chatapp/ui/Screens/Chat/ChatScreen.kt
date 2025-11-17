package com.enesay.chatapp.ui.Screens.Chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enesay.chatapp.domain.model.Message
import com.enesay.chatapp.domain.model.MessageStatus
import com.enesay.chatapp.domain.model.MessageType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatId: String,
    currentUserId: String,
    otherUserName: String,
    viewModel: ChatViewModel
) {
    // Lazy init
    LaunchedEffect(chatId) {
        // supply tokenProvider: get from DataStore; for now null or stub
        viewModel.init(chatId, currentUserId) { /* token provider: return token */ null }
    }

    //val messages by viewModel.messages.collectAsState()
    var messages = listOf(
        Message(
            "1",
            "1",
            "1",
            "2",
            "Hello",
            MessageType.TEXT,
            System.currentTimeMillis(),
            MessageStatus.SENT
        )
    )
    var input by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(otherUserName) })

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            reverseLayout = false
        ) {
            items(messages) { msg ->
                MessageBubble(msg, isMe = msg.senderId == currentUserId)
            }
        }

        Divider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Type a message") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = {
                viewModel.sendText(
                    chatId,
                    currentUserId, /* toUserId */
                    messages.firstOrNull()?.receiverId ?: "",
                    input.trim()
                )
                input = ""
                focusManager.clearFocus()
            }) {
                Icon(Icons.Default.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message, isMe: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium
                )
                .padding(12.dp)
        ) {
            Column {
                if (!message.content.isNullOrEmpty()) {
                    Text(text = message.content!!)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = formatTime(message.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        overflow = TextOverflow.Clip
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (isMe) {
                        Text(
                            text = when (message.status) {
                                MessageStatus.SENT -> "✓"
                                MessageStatus.DELIVERED -> "✓✓"
                                MessageStatus.READ -> "✓✓✓"
                                MessageStatus.SENDING -> "..."
                                MessageStatus.FAILED -> "!"
                            }
                        )
                    }
                }
            }
        }
    }
}

fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
