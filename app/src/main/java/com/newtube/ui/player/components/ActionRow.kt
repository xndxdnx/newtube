package com.newtube.ui.player.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.newtube.presentation.feed.formatCount

@Composable
fun ActionRow(
    modifier: Modifier = Modifier,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onEdit: (() -> Unit)? = null,
    likes: Int,
    dislikes: Int,
    liked: Boolean,
    disliked: Boolean,
    saved: Boolean,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionPill(
            icon = {
                Icon(
                    imageVector = if (liked) {
                        Icons.Filled.ThumbUp
                    } else {
                        Icons.Outlined.ThumbUp
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            text = if (likes > 0) formatCount(likes.toLong()) else "",
            active = liked,
            onClick = onLike
        )
        ActionPill(
            icon = {
                Icon(
                    imageVector = if (disliked) {
                        Icons.Filled.ThumbDown
                    } else {
                        Icons.Outlined.ThumbDown
                    },
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            text = if (dislikes > 0) formatCount(dislikes.toLong()) else "",
            active = disliked,
            onClick = onDislike
        )

        if (onEdit != null) {

            ActionPill(
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                text = "Edit",
                active = false,
                onClick = onEdit
            )
        }
        ActionPill(
            icon = {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            text = "Share",
            active = false,
            onClick = onShare
        )
        ActionPill(
            icon = {
                Icon(
                    imageVector = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            text = if (saved) "Saved" else "Save",
            active = saved,
            onClick = onSave
        )
    }
}


@Composable
fun ActionPill(
    icon: @Composable () -> Unit,
    text: String,
    onClick:() -> Unit,
    active: Boolean = false,
) {
    // локальное переопределяет композицию для дочернего элемента
    //
    CompositionLocalProvider(
        value = LocalContentColor provides if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    ) {
        Row(
            modifier = Modifier
                .background(color = MaterialTheme.colorScheme.surfaceVariant)
                .clickable{onClick()}
                .clip(RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            if (text.isNotEmpty()) {
                Text(
                    text = text,
                    modifier = Modifier
                        .padding(start = 8.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

}