package com.newtube.ui.player

import androidx.compose.material3.SwipeToDismissBox
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.newtube.data.library.Owner
import com.newtube.data.repository.UserRepository
import com.newtube.data.repository.VideoRepository
import com.newtube.data.state.UserState
import com.newtube.data.video.Reaction
import com.newtube.domain.model.Video
import com.newtube.domain.model.VideoStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

class PlayerViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val userRepository: UserRepository,
    saveStateHandle: SavedStateHandle
) : ViewModel() {

    private val videoId: String = checkNotNull(saveStateHandle["videoId"])

    val video: StateFlow<Video?> = videoRepository.observe(videoId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val related = videoRepository.related(excludeId = videoId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val user = userRepository.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserState.SignedOut
    )

    val ownerAvatar = video.flatMapLatest { v ->
        if (v != null) {
            userRepository.avatarOff(v.ownerLogin)
        } else {
            flowOf("")
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ""
    )

    val stats = user.flatMapLatest { user ->
        videoRepository.stats(videoId, login = (user as? UserState.SignedIn)?.login.orEmpty())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VideoStats()
    )

    val comments = videoRepository.comments(videoId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val message = MutableStateFlow<String?> (null)

    fun reaction (reaction: Reaction) {
        viewModelScope.launch {
            val owner = userRepository.currentOwner()

            if (owner == null) message.value = "Войдите в профиль."
            else {
                videoRepository.react(
                    id = videoId,
                    login = owner.login,
                    reaction = reaction
                )
            }
        }
    }

    fun sendComment(comment: String) {
        viewModelScope.launch {

            val owner = userRepository.currentOwner()
            val commentMessage = comment.trim()

            if (commentMessage.isBlank()) {
                message.value = "Комментарий не должен быть пустым"
            } else {
                videoRepository.addComment(
                    id = videoId,
                    owner = owner!!,
                    text = commentMessage
                )
            }
        }
    }

    fun cleanMessage() {
       message.value = null
    }

    init {
        viewModelScope.launch (Dispatchers.IO){
            videoRepository.recordingView(videoId)
        }

    }
}