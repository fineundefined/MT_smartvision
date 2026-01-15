package com.example.streamvision.data.remote

import com.example.streamvision.data.model.Chat
import com.example.streamvision.data.model.ChatDetail
import com.example.streamvision.data.model.Message
import com.example.streamvision.data.model.RegionRect

interface ChatRepository {
    suspend fun getChat(chatId: String): ChatDetail
    suspend fun getChats(): List<Chat>
    suspend fun getMessages(chatId: String): List<Message>
    suspend fun sendMessage(chatId: String, text: String): Pair<Message, Message>
    suspend fun createChatFromRegion(
        frameJpeg: ByteArray,
        region: RegionRect
    ): Chat
}
