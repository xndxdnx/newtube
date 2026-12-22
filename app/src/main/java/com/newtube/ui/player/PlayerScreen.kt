package com.newtube.ui.player

import android.R
import android.content.pm.ActivityInfo
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.newtube.data.state.UserState
import com.newtube.data.video.Reaction
import com.newtube.presentation.feed.formatCount
import com.newtube.presentation.feed.formatRelative
import com.newtube.presentation.profile.components.Avatar
import com.newtube.ui.common.findActivity
import com.newtube.ui.common.shareVideoFile
import com.newtube.ui.player.components.ActionRow
import com.newtube.ui.player.components.CommentsSheet
import com.newtube.ui.player.components.PlayerSurface
import com.newtube.ui.player.components.RelatedRow
import com.newtube.ui.player.components.SpeedSheet
import java.io.File


@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel = hiltViewModel(),
    onVideoClick: (String) -> Unit,
    onBack: () -> Unit,
    onEdit: (String) -> Unit
) {
    val context = LocalContext.current
    //
    val video by viewModel.video.collectAsState()
    val related by viewModel.related.collectAsState()
    val user by viewModel.user.collectAsState()
    val ownerAvatar by viewModel.ownerAvatar.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val message by viewModel.message.collectAsState()
    //
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val activity = remember(context) { context.findActivity() }
    //
    var fullScreen by rememberSaveable { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    var showSpeed by remember { mutableStateOf(false) }
    var descriptionOpen by rememberSaveable { mutableStateOf(false) }
    var speed by rememberSaveable { mutableFloatStateOf(1f) }
    //
    val player = remember { ExoPlayer.Builder(context).build() }
    // не даёт гарантированный кол бэк очистки
    DisposableEffect(player) {
        onDispose {
            player.clearVideoSurface()
            player.release()
        }
    }
    //
    LaunchedEffect(video?.filePath) {
        //
        val v = video ?: return@LaunchedEffect
        //
        player.setMediaItem(MediaItem.fromUri(Uri.fromFile(File(v.filePath))))
        //
        player.prepare()
        //
        player.playWhenReady = true
        //
    }
    //
    LaunchedEffect(speed) {
        player.setPlaybackSpeed(speed)
    }
    //
    DisposableEffect(player, lifecycle) {
        //
        val observer = LifecycleEventObserver { _, event ->
            //
            if (event == Lifecycle.Event.ON_STOP) {
                player.pause()
            }
        }
        //
        lifecycle.addObserver(observer = observer)
        //
        onDispose {
            lifecycle.removeObserver(observer = observer)
        }
    }
    //
    DisposableEffect(fullScreen, activity) {
        //
        val window = activity?.window
        //
        if (window != null) {
            //
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            //
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            //
            if (fullScreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        //
        onDispose {
            if (window != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                // для объединения верхнего и нижнего бара при завершении видео
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    //
    BackHandler(enabled = fullScreen) { fullScreen = false }
    //
    LaunchedEffect(message) {
        message?.let { text ->
            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
            viewModel.cleanMessage()
        }
    }
    //
    val current = video
    //
    if (fullScreen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = Color.Black)
        ) {
            PlayerSurface(
                modifier = Modifier
                    .fillMaxSize(),
                player = player,
                fullScreen = fullScreen,
                speed = speed,
                onToggleFullScreen = { fullScreen = false },
                onSpeedClick = { showSpeed = true },
                onBackClick = { fullScreen = false },
            )

        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(color = MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            PlayerSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9)
                    .statusBarsPadding(),
                player = player,
                fullScreen = fullScreen,
                speed = speed,
                onToggleFullScreen = { fullScreen = true },
                onSpeedClick = { showSpeed = true },
                onBackClick = { onBack() },
            )
        }
        //
        if (current == null) {
            return@LazyColumn
        }
        //
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = current.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${formatCount(current.views)} просмотров · ${formatRelative(current.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        //
        item {
            val isOwner = (user as? UserState.SignedIn)?.login == current.ownerLogin
            ActionRow(
                likes = stats.likes,
                dislikes = stats.dislikes,
                disliked = stats.disliked,
                liked = stats.liked,
                saved = stats.saved,
                onLike = { viewModel.reaction(Reaction.LIKE) },
                onDislike = { viewModel.reaction(Reaction.DISLIKE) },
                onSave = { viewModel.reaction(Reaction.SAVE) },
                onShare = {
                    shareVideoFile(
                        context = context,
                        filePath = current.filePath,
                        title = current.title
                    )
                },
                onEdit = { if (isOwner) onEdit(current.id) else null },
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(
                    name = current.ownerName,
                    imagePath = current.filePath,
                    size = 40.dp
                )
                Column(
                    modifier = Modifier

                ) {
                    Text(
                        text = current.ownerName,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Text(
                        text = "@${current.ownerLogin}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color = MaterialTheme.colorScheme.surface)
                    .clickable { descriptionOpen != descriptionOpen }
                    .padding(12.dp)
            ) {
                Text(
                    text = "${formatCount(current.views)} views ${formatRelative(current.createdAt)}",
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = current.description.ifBlank { "description not added" },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (descriptionOpen) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = 6.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable { showComments = true },
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Comments ${comments.size}",
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = comments.firstOrNull()?.text ?: "No comments",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        //
        item {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
        //
        item {
            Text(
                text = "Next",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(16.dp)
            )
        }

        items(related, key = { it.id }) { video ->
            RelatedRow(
                video = video,
                onClick = { onVideoClick(video.id) }
            )
        }
    }
    if (showComments) {
        CommentsSheet(
            comments = comments,
            onSend = viewModel::sendComment,
            onDismiss = { showComments = false },
            canWrite = user is UserState.SignedIn
        )
    }

    if (showSpeed) {
        SpeedSheet(
            current = speed,
            onDismiss = { showSpeed = false },
            onPick = {
                speed = it
                showSpeed = false
            }
        )
    }


}