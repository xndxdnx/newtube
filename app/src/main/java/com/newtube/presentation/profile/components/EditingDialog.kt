package com.newtube.presentation.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditingDialog(
    currentName: String,
    currentLogin: String,
    onDismiss: () -> Unit = {},
    onConfirm: (
        newLogin: String,
        newName: String,
    ) -> Unit,
) {

    var name by remember { mutableStateOf(currentName) }
    var login by remember { mutableStateOf(currentLogin) }


    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Profile") },
        text = {
            Column(
                modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(12.dp),

                ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text(
                            text = "Name",
                            modifier = Modifier
                                .fillMaxWidth(),
                            maxLines = 1
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                )
                OutlinedTextField(
                    value = login,
                    onValueChange = { login = it },
                    label = {
                        Text(text = "Login (tag)")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Text(
                    text = "Tag changes with all our videos and comments",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        login,
                        name
                    )
                }
            ) {
                Text(text = "Save")
            }
        },
        dismissButton = { TextButton(
            onClick = {
                onDismiss()
            }
        ) {
            Text(text = "Return")
        }}

    )


}


//
//@Composable
//fun UploadingDialog(
//    onDismiss: () -> Unit = {},
//    onConfirm: (
//        title: String,
//        isShort: Boolean,
//        description: String
//    ) -> Unit,
//) {
//
//    var title by remember { mutableStateOf("") }
//    var description by remember { mutableStateOf("") }
//    var isShort by remember { mutableStateOf(false) }
//
//
//
//    AlertDialog(
//        onDismissRequest = onDismiss,
//        title = {
//            Text(text = "New Video")
//        },
//        text = {
//            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
//                OutlinedTextField(
//                    value = title,
//                    onValueChange = { title = it },
//                    label = { Text("Название") },
//                    singleLine = true,
//                    modifier = Modifier.fillMaxWidth()
//                )
//                OutlinedTextField(
//                    value = description,
//                    onValueChange = { description = it },
//                    label = { Text("Описание") },
//                    minLines = 2,
//                    modifier = Modifier.fillMaxWidth()
//                )
//                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
//                    FilterChip(
//                        selected = !isShort,
//                        onClick = { isShort = false },
//                        label = { Text("Видео") })
//                    FilterChip(
//                        selected = isShort,
//                        onClick = { isShort = true },
//                        label = { Text("Шортс") })
//                }
//            }
//        },
//        confirmButton = {
//            TextButton(onClick = {
//                onConfirm(
//                    title,
//                    isShort,
//                    description
//                )
//            }) { Text("Загрузить") }
//        },
//        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
//    )
//}