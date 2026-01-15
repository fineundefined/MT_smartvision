package com.example.streamvision.data.remote.impl

import android.util.Base64
import com.example.streamvision.data.model.RegionRect
import com.example.streamvision.data.remote.DescribeRepository
import com.example.streamvision.data.remote.api.DescribeRegionRequestDto
import com.example.streamvision.data.remote.api.RegionRectDto
import com.example.streamvision.data.remote.api.StreamVisionApi
import javax.inject.Inject

class DescribeRepositoryImpl @Inject constructor(
    private val api: StreamVisionApi
) : DescribeRepository {

    override suspend fun describeRegion(
        frameJpeg: ByteArray,
        region: RegionRect
    ): String {
        val base64 = Base64.encodeToString(frameJpeg, Base64.NO_WRAP)
        val body = DescribeRegionRequestDto(
            imageBase64 = base64,
            region = RegionRectDto(
                x1 = region.x1,
                y1 = region.y1,
                x2 = region.x2,
                y2 = region.y2
            )
        )
        val response = api.describeRegion(body)
        return response.description
    }
}
