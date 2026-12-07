package com.newtube.data.state

sealed interface UserState {

    data class SignedIn(
        val login: String,
        val name: String,
        val avatarPath : String
    ) : UserState

    data object SignedOut: UserState

}