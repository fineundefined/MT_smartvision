package com.example.streamvision.data.model

data class DetectionBox(
    val label: String,
    val score: Float,
    val x1: Float, // 0..1
    val y1: Float,
    val x2: Float,
    val y2: Float
)