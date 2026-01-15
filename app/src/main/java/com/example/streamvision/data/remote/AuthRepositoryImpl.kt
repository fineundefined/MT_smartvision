package com.example.streamvision.data.remote.impl

import com.example.streamvision.data.model.AuthResult
import com.example.streamvision.data.remote.AuthRepository

import com.example.streamvision.data.remote.api.LoginRequestDto
import com.example.streamvision.data.remote.api.StreamVisionApi
import com.example.streamvision.di.TokenHolder
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: StreamVisionApi
) : AuthRepository {

    override suspend fun login(email: String, password: String): AuthResult {
        val response = api.login(LoginRequestDto(email, password))
        TokenHolder.token = response.accessToken
        return AuthResult(token = response.accessToken)
    }
}
