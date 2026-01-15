package com.example.streamvision.ui.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streamvision.data.model.ChatDetailUiState
import com.example.streamvision.data.remote.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatDetailViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    var uiState by mutableStateOf(ChatDetailUiState())
        private set

    private var currentChatId: String? = null
    private var initialized = false

    fun init(chatId: String) {
        // чтобы при recomposition не грузить заново
        if (initialized && currentChatId == chatId) return
        initialized = true
        currentChatId = chatId

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val chat = chatRepository.getChat(chatId)
                val msgs = chatRepository.getMessages(chatId)
                uiState = uiState.copy(
                    isLoading = false,
                    chat = chat,
                    messages = msgs
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load chat"
                )
            }
        }
    }

    fun onInputChange(value: String) {
        uiState = uiState.copy(inputText = value)
    }

    fun onSendClick() {
        val chatId = currentChatId ?: return
        val text = uiState.inputText.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            try {
                val (userMsg, assistantMsg) = chatRepository.sendMessage(chatId, text)
                uiState = uiState.copy(
                    isLoading = false,
                    inputText = "",
                    messages = uiState.messages + listOf(userMsg, assistantMsg)
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to send message"
                )
            }
        }
    }
}
