package com.example.streamvision.data.remote

import com.example.streamvision.data.model.AuthResult
import com.example.streamvision.data.model.SavedAuth

data class AuthResult(
    val token: String
)

interface AuthRepository {
    suspend fun login(email: String, password: String): AuthResult
}

