package com.enesay.chatapp.data.repository

import com.enesay.chatapp.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun messagesFlow(chatId: String): Flow<List<Message>>
    suspend fun sendMessage(message: Message)
    suspend fun startConnection(tokenProvider: suspend () -> String?)
    suspend fun stopConnection()
}
