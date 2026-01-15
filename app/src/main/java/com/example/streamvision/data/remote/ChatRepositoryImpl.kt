package com.example.streamvision.data.remote.impl

import android.os.Build
import android.util.Base64
import com.example.streamvision.data.model.Chat
import com.example.streamvision.data.model.ChatDetail
import com.example.streamvision.data.model.Message
import com.example.streamvision.data.model.RegionRect
import com.example.streamvision.data.model.Sender
import com.example.streamvision.data.remote.ChatRepository
import com.example.streamvision.data.remote.api.CreateChatFromRegionRequestDto
import com.example.streamvision.data.remote.api.RegionRectDto
import com.example.streamvision.data.remote.api.SendMessageRequestDto
import com.example.streamvision.data.remote.api.StreamVisionApi
import java.time.Instant
import java.time.format.DateTimeParseException
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val api: StreamVisionApi
) : ChatRepository {


    private fun parseInstant(s: String?): Long {
        if (s.isNullOrBlank()) return 0L

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Instant.parse(s).toEpochMilli()
            } catch (e: DateTimeParseException) {
                0L
            }
        } else {

            0L
        }
    }

    override suspend fun getChats(): List<Chat> {
        val dto = api.getChats()
        return dto.chats.map {
            Chat(
                id = it.id,
                title = it.title,
                lastMessagePreview = it.lastMessagePreview ?: "",
                updatedAt = parseInstant(it.updatedAt)
            )
        }
    }

    override suspend fun getChat(chatId: String): ChatDetail {
        val chats = getChats()
        val chat = chats.find { it.id == chatId }
            ?: throw IllegalArgumentException("Chat not found: $chatId")

        val messages = getMessages(chatId)

        return ChatDetail(
            chatId = chat.id,
            title = chat.title,
            messages = messages
        )
    }

    override suspend fun getMessages(chatId: String): List<Message> {
        val dto = api.getMessages(chatId)
        return dto.messages.map {
            Message(
                id = it.id,
                chatId = it.chatId,
                sender = if (it.sender == "USER") Sender.USER else Sender.ASSISTANT,
                text = it.text,
                createdAt = parseInstant(it.createdAt)
            )
        }
    }

    override suspend fun sendMessage(
        chatId: String,
        text: String
    ): Pair<Message, Message> {
        val dto = api.sendMessage(chatId, SendMessageRequestDto(text))

        if (dto.messages.size < 2) {
            throw IllegalStateException("Server did not return two messages")
        }

        val m0 = dto.messages[0]
        val m1 = dto.messages[1]

        val userMsg = Message(
            id = m0.id,
            chatId = m0.chatId,
            sender = if (m0.sender == "USER") Sender.USER else Sender.ASSISTANT,
            text = m0.text,
            createdAt = parseInstant(m0.createdAt)
        )

        val assistantMsg = Message(
            id = m1.id,
            chatId = m1.chatId,
            sender = if (m1.sender == "USER") Sender.USER else Sender.ASSISTANT,
            text = m1.text,
            createdAt = parseInstant(m1.createdAt)
        )

        return userMsg to assistantMsg
    }

    override suspend fun createChatFromRegion(
        frameJpeg: ByteArray,
        region: RegionRect
    ): Chat {
        val base64 = Base64.encodeToString(frameJpeg, Base64.NO_WRAP)
        val body = CreateChatFromRegionRequestDto(
            imageBase64 = base64,
            region = RegionRectDto(
                x1 = region.x1,
                y1 = region.y1,
                x2 = region.x2,
                y2 = region.y2
            )
        )
        val response = api.createChatFromRegion(body)
        val c = response.chat
        return Chat(
            id = c.id,
            title = c.title,
            lastMessagePreview = c.lastMessagePreview ?: "",
            updatedAt = parseInstant(c.updatedAt)
        )
    }
}
