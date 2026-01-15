package com.example.streamvision.di

import com.example.streamvision.data.remote.AuthRepository
import com.example.streamvision.data.remote.ChatRepository
import com.example.streamvision.data.remote.DescribeRepository
import com.example.streamvision.data.remote.impl.AuthRepositoryImpl
import com.example.streamvision.data.remote.impl.ChatRepositoryImpl
import com.example.streamvision.data.remote.impl.DescribeRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindDescribeRepository(
        impl: DescribeRepositoryImpl
    ): DescribeRepository
}
