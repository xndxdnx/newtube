package com.newtube.data.repository

import android.net.Uri
import com.newtube.data.library.Owner
import com.newtube.data.state.UserState
import kotlinx.coroutines.flow.Flow

interface UserRepository  {

    val state: Flow<UserState>

    suspend fun currentOwner() : Owner?

    suspend fun avatarOff(login: String) : Flow<String>

    suspend fun register(
        login: String,
        name: String,
        password: String
    ) : Result<Unit>

    suspend fun signIn(
        login: String,
        password: String
    ): Result<Unit>

    suspend fun signOut()

    suspend fun updateProfile(
        newName: String,
        newLogin: String
    ) : Result<Unit>

    suspend fun setAvatar(
        uri: Uri
    ) : Result<Unit>

}