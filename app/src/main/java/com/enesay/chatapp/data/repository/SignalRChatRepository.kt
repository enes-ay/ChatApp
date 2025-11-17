package com.enesay.chatapp.data.repository

import com.microsoft.signalr.HubConnection
import com.enesay.chatapp.data.local.MessageDao
import com.enesay.chatapp.domain.model.Message
import com.enesay.chatapp.domain.model.MessageStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import java.util.concurrent.CompletableFuture

@Singleton
class SignalRChatRepository @Inject constructor(
    private val hubConnection: HubConnection,
    private val messageDao: MessageDao
) : ChatRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private var isHandlersRegistered = false

    override fun messagesFlow(chatId: String): Flow<List<Message>> =
        messageDao.getMessagesForChat(chatId)

    override suspend fun startConnection(tokenProvider: suspend () -> String?) {
        // If you need token on connect, set accessTokenProvider before start
        // Example:
        // val token = tokenProvider()
        // hubConnection = HubConnectionBuilder.create("$hubUrl?access_token=$token")...

        if (!isHandlersRegistered) {
            hubConnection.on("ReceiveMessage", { raw ->
                // server expected to send an object; adapt as needed
            }, Any::class.java)
            // Better: register typed handler
            hubConnection.on(
                "ReceiveMessage",
                { msgObj: Map<String, Any> ->
                    // parse fields safely
                    val id = msgObj["id"]?.toString() ?: UUID.randomUUID().toString()
                    val chatId = msgObj["chatId"]?.toString() ?: ""
                    val senderId = msgObj["senderId"]?.toString() ?: ""
                    val receiverId = msgObj["receiverId"]?.toString() ?: ""
                    val content = msgObj["content"]?.toString()
                    val timestamp =
                        (msgObj["sentAt"] as? Double)?.toLong() ?: System.currentTimeMillis()
                    val message = Message(
                        id = id,
                        chatId = chatId,
                        senderId = senderId,
                        receiverId = receiverId,
                        content = content,
                        timestamp = timestamp,
                        status = MessageStatus.DELIVERED
                    )
                    scope.launch { messageDao.insert(message) }
                },
                Map::class.java
            )
            isHandlersRegistered = true
        }

        if (hubConnection.connectionState == com.microsoft.signalr.HubConnectionState.DISCONNECTED) {
            hubConnection.start().blockingAwait()
        }
    }

    override suspend fun stopConnection() {
        if (hubConnection.connectionState == com.microsoft.signalr.HubConnectionState.CONNECTED) {
            hubConnection.stop().blockingAwait()
        }
    }

    override suspend fun sendMessage(message: Message) {
        // optimistic insert with SENDING status
        messageDao.insert(message.copy(status = MessageStatus.SENDING))
        try {
            val payload = mapOf(
                "id" to message.id,
                "chatId" to message.chatId,
                "senderId" to message.senderId,
                "receiverId" to message.receiverId,
                "content" to message.content,
                "sentAt" to message.timestamp
            )
            // call server method, adapt method name to server
            hubConnection.send("SendMessage", payload)
            // update status to SENT
            messageDao.insert(message.copy(status = MessageStatus.SENT))
        } catch (e: Exception) {
            messageDao.insert(message.copy(status = MessageStatus.FAILED))
            throw e
        }
    }
}
