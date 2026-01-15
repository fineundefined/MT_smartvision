package com.example.streamvision.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.streamvision.ui.camera.CameraScreen
import com.example.streamvision.ui.camera.CameraViewModel
import com.example.streamvision.ui.chats.ChatsScreen
import com.example.streamvision.ui.chats.ChatsViewModel
import com.example.streamvision.ui.login.LoginScreen
import com.example.streamvision.ui.login.LoginViewModel
import com.example.streamvision.ui.chat.ChatDetailScreen
import com.example.streamvision.ui.chat.ChatDetailViewModel
import kotlinx.coroutines.delay

import com.example.streamvision.ui.splash.SplashScreen
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen()

            LaunchedEffect(Unit) {
                delay(1500)
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }
        composable(Routes.LOGIN) {
            val vm: LoginViewModel = hiltViewModel()
            val state = vm.uiState

            LaunchedEffect(state.isLoggedIn) {
                if (state.isLoggedIn) {
                    navController.navigate(Routes.CAMERA) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                state = state,
                onEmailChange = vm::onEmailChange,
                onPasswordChange = vm::onPasswordChange,
                onLoginClick = vm::onLoginClick
            )
        }

        composable(Routes.CAMERA) {
            val vm: CameraViewModel = hiltViewModel()
            val state = vm.uiState
            LaunchedEffect(state.lastCreatedChatId) {
                val id = state.lastCreatedChatId
                if (id != null) {
                    navController.navigate("${Routes.CHAT_DETAIL}/$id")
                    vm.clearLastCreatedChatId()
                }
            }
            CameraScreen(
                state = state,
                onNewFrame = vm::onNewFrame,
                onRegionSelected = vm::onRegionSelected,
                onOpenChats = {
                    navController.navigate(Routes.CHATS)
                }
            )
        }

        composable(Routes.CHATS) {
            val vm: ChatsViewModel = hiltViewModel()
            val state = vm.uiState

            ChatsScreen(
                state = state,
                onBackToCamera = { navController.popBackStack() },
                onChatClick = { chatId ->
                    navController.navigate("${Routes.CHAT_DETAIL}/$chatId") },
                onRefresh = vm::loadChats
            )
        }

        composable("${Routes.CHAT_DETAIL}/{chatId}") { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: return@composable
            val vm: ChatDetailViewModel = hiltViewModel()

            LaunchedEffect(chatId) {
                vm.init(chatId)
            }

            val state = vm.uiState

            ChatDetailScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onInputChange = vm::onInputChange,
                onSendClick = vm::onSendClick
            )
        }
    }
}
