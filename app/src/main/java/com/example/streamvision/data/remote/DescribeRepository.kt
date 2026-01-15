package com.example.streamvision.data.remote

import com.example.streamvision.data.model.CameraUiState
import com.example.streamvision.data.model.RegionRect
import com.example.streamvision.data.model.TaggedObject

data class RegionDescription(
    val title: String,
    val description: String
)

interface DescribeRepository {
    suspend fun describeRegion(
        frameJpeg: ByteArray,
        region: RegionRect
    ): String
}
