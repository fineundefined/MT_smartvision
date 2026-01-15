package com.example.streamvision.data.model

data class RegionRect(
    val x1: Float, // 0..1
    val y1: Float,
    val x2: Float,
    val y2: Float
)

data class DescribedRegion(
    val id: Long,
    val rect: RegionRect,
    val status: RegionStatus,
    val description: String? = null
)

enum class RegionStatus {
    PENDING,
    READY,
    ERROR
}

data class CameraUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastCreatedChatId: String? = null
)

