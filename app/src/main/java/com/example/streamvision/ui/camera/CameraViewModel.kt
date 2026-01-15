package com.example.streamvision.ui.camera

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.streamvision.data.model.CameraUiState
import com.example.streamvision.data.model.RegionRect
import com.example.streamvision.data.remote.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    var uiState by mutableStateOf(CameraUiState())
        private set

    private var lastFrameJpeg: ByteArray? = null

    fun onNewFrame(bytes: ByteArray) {
        lastFrameJpeg = bytes
    }

    fun onRegionSelected(region: RegionRect) {
        val frame = lastFrameJpeg ?: run {
            uiState = uiState.copy(errorMessage = "No frame available")
            return
        }

        uiState = uiState.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val chat = chatRepository.createChatFromRegion(frame, region)
                uiState = uiState.copy(
                    isLoading = false,
                    lastCreatedChatId = chat.id
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to create chat"
                )
            }
        }
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun clearLastCreatedChatId() {
        uiState = uiState.copy(lastCreatedChatId = null)
    }
}
