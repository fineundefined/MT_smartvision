package com.example.streamvision.data.remote.api

import com.example.streamvision.data.model.ChatDetail
import retrofit2.http.*

data class DescribeRegionRequestDto(
    val imageBase64: String,
    val region: RegionRectDto
)

data class DescribeRegionResponseDto(
    val description: String
)
interface StreamVisionApi {

    @POST("/auth/login")
    suspend fun login(@Body body: LoginRequestDto): TokenResponseDto

    @GET("/chats")
    suspend fun getChats(): ChatListResponseDto

    @GET("/chats/{chatId}/messages")
    suspend fun getMessages(
        @Path("chatId") chatId: String
    ): MessagesListResponseDto

    @POST("/chats/{chatId}/messages")
    suspend fun sendMessage(
        @Path("chatId") chatId: String,
        @Body body: SendMessageRequestDto
    ): MessagesListResponseDto

    @POST("/chats/from_region")
    suspend fun createChatFromRegion(
        @Body body: CreateChatFromRegionRequestDto
    ): CreateChatResponseDto
    @POST("/vision/describe")
    suspend fun describeRegion(
        @Body body: DescribeRegionRequestDto
    ): DescribeRegionResponseDto
    @GET("/chats/{chatId}")
    suspend fun getChat(@Path("chatId") chatId: String): ChatDetail
}
