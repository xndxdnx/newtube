package com.newtube.ui.player.components

import android.view.TextureView
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout

@OptIn(UnstableApi::class)
@Composable
fun VideoSurface(
    player: ExoPlayer,
    modifier: Modifier = Modifier,
    resizeMode: Int = AspectRatioFrameLayout.RESIZE_MODE_FIT,
) {
    //
    var ratio by remember { mutableFloatStateOf(16f / 9f) }
    //
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    ratio = (videoSize.width.toFloat() / videoSize.height)
                }
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }
    //
    // Это отдельная вьюшка которая решает проблему своевременного закрытия видео
    // это мостик который позволяет размещать вью в Compose
    //
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val frame = AspectRatioFrameLayout(ctx).apply { this.resizeMode = resizeMode }
            val texture = TextureView(ctx)
            frame.addView(
                texture,
                FrameLayout
                    .LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
            )
            frame.tag = texture
            player.setVideoTextureView(texture)
            frame
        },
        update = { frame ->
            frame.setAspectRatio(ratio)
        },
        onRelease = { frame ->
            (frame.tag as? TextureView)?.let { player.clearVideoTextureView(it) }
        }
    )


}