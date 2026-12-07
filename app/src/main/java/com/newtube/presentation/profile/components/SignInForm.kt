package com.newtube.presentation.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun SignInForm (
    error: String?,
    onSubmit: (String, String) -> Unit,
) {

    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),

    ) {

        OutlinedTextField(
            value = login,
            onValueChange = {login = it},
            label = {
                Text(text = "Login")
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = {password = it},
            label = {
                Text(text = "Password")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
        )

        error?.let { text ->
            Text(
                text = text,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                onSubmit(login,password)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = "SignIn")
        }

    }



}