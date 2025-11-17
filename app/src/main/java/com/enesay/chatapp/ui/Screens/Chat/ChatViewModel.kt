package com.enesay.chatapp.ui.Screens.Chat


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enesay.chatapp.data.repository.ChatRepository
import com.enesay.chatapp.domain.model.Message
import com.enesay.chatapp.domain.model.MessageStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repo: ChatRepository
) : ViewModel() {

    // UI state: messages as StateFlow
    lateinit var messages: StateFlow<List<Message>>

    fun init(chatId: String, currentUserId: String, tokenProvider: suspend () -> String?) {
        // connect hub first (optional)
        viewModelScope.launch {
            repo.startConnection(tokenProvider)
        }
        // collect messages flow from DB and expose as StateFlow
        messages = repo.messagesFlow(chatId)
            .map { it.sortedBy { m -> m.timestamp } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun sendText(chatId: String, fromUserId: String, toUserId: String, text: String) {
        if (text.isBlank()) return
        val msg = Message(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            senderId = fromUserId,
            receiverId = toUserId,
            content = text,
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.SENDING
        )
        viewModelScope.launch {
            try {
                repo.sendMessage(msg)
            } catch (e: Exception) {
                // error handling / show toast
            }
        }
    }

    override fun onCleared() {
        // optional: stop connection
        viewModelScope.launch { repo.stopConnection() }
        super.onCleared()
    }
}
