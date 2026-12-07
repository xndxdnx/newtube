package com.newtube.presentation.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newtube.data.library.Owner
import com.newtube.data.repository.UserRepository
import com.newtube.data.repository.VideoRepository
import com.newtube.data.state.UserState
import com.newtube.data.video.OwnerTotals
import com.newtube.domain.model.Video
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val videoRepository: VideoRepository,
) : ViewModel() {

    val user: StateFlow<UserState> = userRepository.state
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000.milliseconds),
        initialValue = UserState.SignedOut
    )

    val myVideos: StateFlow<List<Video>> = user.flatMapLatest { u ->
        if (u is UserState.SignedIn) {
            videoRepository.ownedBy(u.login)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000.milliseconds),
        initialValue = emptyList()
    )


    val savedVideos: StateFlow<List<Video>> = user.flatMapLatest { u ->
        if (u is UserState.SignedIn) {
            videoRepository.savedBy(u.login)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000.milliseconds),
        initialValue = emptyList()
    )


    val totals: StateFlow<OwnerTotals> = user.flatMapLatest { u ->
        if (u is UserState.SignedIn) {
            videoRepository.ownerTotals(u.login)
        } else {
            flowOf(OwnerTotals(0, 0, 0, 0))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000.milliseconds),
        initialValue = OwnerTotals(0, 0, 0, 0)
    )

    val error = MutableStateFlow<String?>("")

    val uploading = MutableStateFlow<Boolean>(false)

    val notice = MutableStateFlow<String?>("")


    fun register(
        name: String,
        login: String,
        password: String,
        repeatPassword: String
    ) {

        if (password != repeatPassword) {
            error.value = "пароли не совпадают"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            userRepository.register(
                login = login,
                name = name,
                password = password
            )
                .onSuccess { error.value = null }
                .onFailure { error.value = it.message }
        }

    }


    fun signIn(
        login: String,
        password: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.signIn(
                login = login,
                password = password
            )
                .onSuccess { error.value = null }
                .onFailure { error.value = it.message }
        }
    }

    fun signOut() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.signOut()
        }
    }

    fun updateProfile(
        newName: String,
        newLogin: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.updateProfile(
                newName = newName,
                newLogin = newLogin
            )
                .onSuccess { notice.value = "Профиль обновлен." }
                .onFailure { error.value = it.message }
        }
    }

    fun setAvatar(
        uri: Uri
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.setAvatar(uri = uri)
                .onSuccess { notice.value = "Аватар обновлен." }
                .onFailure { error.value = it.message }
        }
    }


    fun upload(
        source: Uri, title: String, description: String, isShort: Boolean
    ) {
        viewModelScope.launch {
            val owner: Owner = userRepository.currentOwner() ?: run {
                error.value = "Войдите в профиль, чтобы загрузить видео"
                return@launch
            }
            uploading.value = true
            runCatching {
                videoRepository.upload(source, owner, title, description, isShort)
            }.onSuccess {
                notice.value = "Видео загружено"
            }.onFailure {
                error.value = "Не удалось загрузить файл: ${it.message}"
            }
            uploading.value = false
        }
    }

    fun clearNotice() { notice.value = null}
    fun clearError() { error.value = null}
}