package com.newtube.presentation.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.newtube.domain.model.Video
import com.newtube.presentation.feed.formatCount
import com.newtube.ui.components.DurationBadge
import com.newtube.ui.components.VideoCover
import com.newtube.ui.components.formatDuration

@Composable
fun GridCard (
    video: Video,
    onClick:() -> Unit,
    onEditClick:() -> Unit,
    editable: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable{onClick()}
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(
                    if (video.isShort) 9f / 14f
                    else 16f / 10f
                )

        ) {
            VideoCover(
                modifier = Modifier
                    .fillMaxSize(),
                coverPath = video.coverPath,
            )
            DurationBadge(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp),
                durationMillis = video.durationMs
            )
            if (editable) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .background(color = Color.Black.copy(alpha = 0.6f))
                        .padding(4.dp)
                        .clip(CircleShape)
                        .align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(16.dp)
                    )
                }
            }
        }

        Text(
            text = video.title,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 8.dp)
        )

        Text(
            text = "${formatCount(video.views)} views · ${formatDuration(video.durationMs)}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )



    }

}