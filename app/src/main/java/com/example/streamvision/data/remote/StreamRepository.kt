package com.example.streamvision.data.remote

import com.example.streamvision.data.model.ConnectionStatus
import com.example.streamvision.data.model.DetectionBox
import kotlinx.coroutines.flow.Flow

interface StreamRepository {
    val detectionsFlow: Flow<List<DetectionBox>>
    val connectionStatusFlow: Flow<ConnectionStatus>

    fun connect(token: String, wsUrl: String)
    fun disconnect()
    fun sendFrame(jpegBytes: ByteArray)
}
