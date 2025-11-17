package com.enesay.chatapp.ui.navigation

sealed class Destination(val route: String) {

    data object Login : Destination("login")
    data object Register : Destination("register")

    data object ChatList : Destination("chat_list")
    data object Chat : Destination("chat/{userId}") {
        fun createRoute(userId: String) = "chat/$userId"
    }

    data object Profile : Destination("profile")
}
