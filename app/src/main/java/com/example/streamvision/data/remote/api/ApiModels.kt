package com.example.streamvision.data.remote.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ---------- AUTH ----------

@JsonClass(generateAdapter = true)
data class LoginRequestDto(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class TokenResponseDto(
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String
)


// ---------- CHAT / MESSAGE ----------

@JsonClass(generateAdapter = true)
data class ChatDto(
    val id: String,
    val title: String,

    @Json(name = "last_message_preview")
    val lastMessagePreview: String? = null,

    @Json(name = "updated_at")
    val updatedAt: String? = null
)



@JsonClass(generateAdapter = true)
data class MessageDto(
    val id: String,
    @Json(name = "chat_id") val chatId: String,
    val sender: String,
    val text: String,
    @Json(name = "created_at") val createdAt: String
)

@JsonClass(generateAdapter = true)
data class ChatListResponseDto(
    val chats: List<ChatDto>
)

@JsonClass(generateAdapter = true)
data class MessagesListResponseDto(
    val messages: List<MessageDto>
)

@JsonClass(generateAdapter = true)
data class SendMessageRequestDto(
    val text: String
)


// ---------- REGION / CREATE CHAT FROM IMAGE ----------

@JsonClass(generateAdapter = true)
data class RegionRectDto(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float
)

@JsonClass(generateAdapter = true)
data class CreateChatFromRegionRequestDto(
    @Json(name = "image_base64") val imageBase64: String,
    val region: RegionRectDto
)

@JsonClass(generateAdapter = true)
data class CreateChatResponseDto(
    val chat: ChatDto,
    @Json(name = "first_message") val firstMessage: MessageDto? = null
)
