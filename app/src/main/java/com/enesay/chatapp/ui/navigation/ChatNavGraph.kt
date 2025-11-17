package com.enesay.chatapp.ui.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.enesay.chatapp.ui.Screens.Chat.ChatScreen
import com.enesay.chatapp.ui.Screens.Chat.ChatViewModel
import com.enesay.chatapp.ui.Screens.ChatList.ChatListScreen
import com.enesay.chatapp.ui.Screens.Login.LoginScreen
import com.enesay.chatapp.ui.Screens.Register.RegisterScreen

fun NavGraphBuilder.mainNavGraph(
    navController: NavController
) {
    composable(Destination.Login.route) {
        LoginScreen()
    }
    composable(Destination.Register.route) {
        RegisterScreen()
    }

    composable(Destination.Chat.route) { backStackEntry ->
        val userId = backStackEntry.arguments?.getString("userId") ?: ""
        val chatViewmodel = hiltViewModel<ChatViewModel>()
        ChatScreen("", userId, "", chatViewmodel)
    }

    composable(Destination.ChatList.route) {
        ChatListScreen(

        )
    }
}
