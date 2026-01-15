package com.example.streamvision.data.model

data class Chat(
    val id: String,
    val title: String,
    val lastMessagePreview: String,
    val updatedAt: Long
)

enum class Sender {
    USER,
    ASSISTANT
}
data class ChatDetail(
    val chatId: String,
    val title: String,
    val messages: List<Message>
)
data class Message(
    val id: String,
    val chatId: String,
    val sender: Sender,
    val text: String,
    val createdAt: Long
)

data class ChatsListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val chats: List<Chat> = emptyList()
)

data class ChatDetailUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val chat: ChatDetail? = null,
    val messages: List<Message> = emptyList(),
    val inputText: String = ""
)

