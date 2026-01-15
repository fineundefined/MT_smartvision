package com.example.streamvision.data.model

data class TaggedObject(
    val id: Long,
    val label: String,
    val detection: DetectionBox,
    val status: TaggedStatus,
    val description: String? = null
)

enum class TaggedStatus {
    PENDING,
    READY,
    ERROR
}
