package com.newtube.presentation.profile.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.newtube.data.state.UserState
import com.newtube.presentation.feed.formatCount
import com.newtube.presentation.profile.UserViewModel
import java.io.File

@Composable
fun SignedInScreen(
    viewModel: UserViewModel = hiltViewModel(),
    onVideoClick: (String) -> Unit,
    onEditVideoClick: (String) -> Unit,
    state: UserState.SignedIn
) {
    val videos by viewModel.myVideos.collectAsState()

    val saved by viewModel.savedVideos.collectAsState()

    val totals by viewModel.totals.collectAsState()

    val uploading by viewModel.uploading.collectAsState()

    val error by viewModel.error.collectAsState()

    var tab by remember { mutableIntStateOf(0) }

    var pendingUpload by remember { mutableStateOf<Uri?>(null) }

    var editing by remember { mutableStateOf(false) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            pendingUpload = uri
        }
    }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            viewModel.setAvatar(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .clickable { avatarPicker.launch("image/*") }
            ) {
                Avatar(
                    name = state.name,
                    imagePath = state.avatarPath,
                    size = 84.dp,
                )
            }
            Row(
                modifier = Modifier
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.name,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { editing = true }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null
                    )
                }
            }

            Text(
                text = "@${state.login}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                StatBlock(
                    "Videos",
                    value = totals.videos.toLong()
                )
                StatBlock(
                    "Viewers",
                    value = totals.viewers
                )
                StatBlock(
                    "Likes",
                    value = totals.likes.toLong()
                )
                StatBlock(
                    "Comments",
                    value = totals.comments.toLong()
                )

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Button(
                    onClick = { videoPicker.launch("video/*") },
                    enabled = !uploading,
                    modifier = Modifier.weight(1f)
                ) {
                    if (uploading) CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    else Text(text = "Upload Video")
                }
                OutlinedButton(
                    onClick = viewModel::signOut,
                ) {
                    Text(text = "Sign Out")
                }

                error?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

            }

            TabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.background,
            ) {

                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    text = {
                        Text(
                            text = "My Videos · ${videos.size}",
                        )
                    }
                )

                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = {
                        Text(
                            text = "Saved · ${saved.size}",
                        )
                    }
                )

            }

            val list = if (tab == 0) videos else saved

            if (list.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        if (tab == 0) "Здесь появятся ваши видео: загруженные или опубликованные после записи."
                        else "Сохранённых видео пока нет.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 24.dp),
                    )
                }
            } else {
                LazyVerticalGrid(
                    modifier = Modifier
                        .fillMaxSize(),
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    items(items = list, key = { it.id }) { video ->
                        GridCard(
                            video = video,
                            onClick = { onVideoClick(video.id) },
                            onEditClick = { onEditVideoClick(video.id) },
                            editable = tab == 0
                        )
                    }

                }
            }

        }
    }


    pendingUpload?.let { uri ->
        UploadingDialog(
            onDismiss = { pendingUpload = null },
            onConfirm = { title, isShort, description ->
                pendingUpload = null
                viewModel.upload(
                    source = uri,
                    title = title,
                    isShort = isShort,
                    description = description
                )
            }
        )
    }


    if (editing) {
        EditingDialog(
            onDismiss = { editing = false },
            onConfirm = { newLogin, newName ->
                editing = false
                viewModel.updateProfile(
                    newName = newName,
                    newLogin = newLogin
                )
            },
            currentName = state.name,
            currentLogin = state.login
        )
    }


}


@Composable
fun StatBlock(
    label: String,
    value: Long
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = formatCount(value),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall
        )


    }


}

@Composable
fun Avatar(
    name: String,
    imagePath: String,
    size: Dp,
    modifier: Modifier = Modifier
) {

    if (imagePath.isBlank()) {
        Initial(
            name = name,
            size = size,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = File(imagePath),
            contentDescription = "Image",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
        )
    }


}

@Composable
fun Initial(
    name: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size = size)
            .clip(CircleShape)
            .background(color = MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().take(1).uppercase(),
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = (size.value * 0.42f).sp
        )
    }
}