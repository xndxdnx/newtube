package com.newtube.ui.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.WhitePoint
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.newtube.ui.components.formatDuration
import kotlinx.coroutines.delay


const val SEEK_MS = 10_000L


@Composable
fun PlayerSurface(
    player: ExoPlayer,
    fullScreen: Boolean,
    speed: Float,
    onToggleFullScreen: () -> Unit,
    onSpeedClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    //
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var durationMillis by remember { mutableLongStateOf(0L) }
    var bufferedMs by remember { mutableLongStateOf(0L) }
    var controlVisible by remember { mutableStateOf(true) }
    var interaction by remember { mutableIntStateOf(0) }
    var skipSide by remember { mutableStateOf<Boolean?>(null) }
    var skipTotal by remember { mutableLongStateOf(0L) }
    var skipTick by remember { mutableIntStateOf(0) }
    //
    DisposableEffect(player) {
        //
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playing = isPlaying
            }
        }
        //
        player.addListener(listener)
        //
        onDispose {
            player.removeListener(listener)
        }
    }
    //
    LaunchedEffect(player) {
        while (true) {
            position = player.currentPosition
            durationMillis = player.duration.coerceAtLeast(0L)
            bufferedMs = player.bufferedPosition
            delay(250)
        }
    }
    //
    LaunchedEffect(interaction, playing) {
        controlVisible = true
        if (playing) {
            delay(3000)
            controlVisible = false
        }
    }
    //
    LaunchedEffect(skipTick) {
        if (skipTick > 0) {
            delay(700)
            skipSide = null
        }
    }
    //
    Box(
        modifier = modifier
            .background(color = Color.Black)
            .pointerInput(player) {
                detectTapGestures(
                    onTap = {
                        controlVisible = !controlVisible
                        interaction++
                    },
                    onDoubleTap = { offset ->
                        val left = offset.x < size.width / 2
                        val deltaMs = if (left) {
                            -SEEK_MS
                        } else {
                            +SEEK_MS
                        }
                        val target = (player.currentPosition + deltaMs).coerceIn(
                            0L,
                            player.duration.coerceAtLeast(0L)
                        )
                        player.seekTo(target)
                        skipSide = left
                        skipTotal = if (skipTick > 0 && skipSide == left) {
                            skipTotal + SEEK_MS
                        } else {
                            SEEK_MS
                        }
                        interaction++
                        skipTick + 1
                    }
                )
            }
    ) {
        //
        VideoSurface(
            player = player,
            modifier = Modifier
                .fillMaxSize()
        )
        // - подсказка секунд перемотки
        skipSide?.let { left ->
            Column(
                modifier = Modifier
                    .align(
                        if (left) {
                            Alignment.CenterStart
                        } else {
                            Alignment.CenterEnd
                        }
                    )
                    .fillMaxSize(0.4f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (left) {
                        Icons.Filled.FastRewind
                    } else {
                        Icons.Filled.FastForward
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(32.dp)
                )
                //
                Text(
                    text = "${skipTotal / 1000} с",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )

            }
        }
        // - controls layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(
                    if (controlVisible) 1f else 0f
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.6f),
                            )
                        )
                    )
            )
            //
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = Color.White
                )
            }
            //
            IconButton(
                onClick = {
                    if (playing) {
                        player.pause()
                    }else{
                        player.play()
                    }
                    interaction ++
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                Icon(
                    imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                )
            }
            //
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${formatDuration(position)} / ${formatDuration(durationMillis)}",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .weight(1f)
                    )

                    TextButton(
                        onClick = onSpeedClick
                    )  {
                       Text(
                           text = if (speed == 1f) "1x" else "${speed}x",
                           color = Color.White,
                           fontWeight = FontWeight.SemiBold
                       )
                    }
                    //
                    IconButton(
                        onClick = onToggleFullScreen
                    ) {
                        Icon(
                            imageVector = if (fullScreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    //
                     SeekBar (
                         modifier = Modifier
                             .fillMaxWidth(),
                         progress = if(durationMillis > 0) {
                             position.toFloat() / durationMillis
                         } else 0f,
                         buffered = if(durationMillis > 0) {
                             bufferedMs.toFloat() / durationMillis
                         } else 0f,
                         thick = controlVisible,
                         onSeek = {fraction ->
                             player.seekTo((fraction * durationMillis).toLong())
                             interaction++
                         }
                     )
                }
            }
        }
        //
        if (!controlVisible) {
            SeekBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                progress = if(durationMillis > 0) {
                    position.toFloat() / durationMillis
                } else 0f,
                buffered = 0f,
                thick = false,
                onSeek = {},
                interactive = false
            )
        }
        //

    }
}
