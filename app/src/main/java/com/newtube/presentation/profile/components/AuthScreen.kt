package com.newtube.presentation.profile.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.newtube.presentation.profile.UserViewModel

@Composable
fun AuthScreen(
    viewModel: UserViewModel = hiltViewModel(),
    error: String?
) {

    var mode by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = 20.dp,
                vertical = 12.dp
            ),

    ) {

        Text(
            text = "Profile",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall
        )

        TabRow(
            selectedTabIndex = mode,
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .padding(top = 12.dp)
        ) {
            Tab(
                selected = mode == 0,
                onClick = {
                    mode = 0
                    viewModel.clearError()
                },
                text = {
                    Text(
                        text = "SignIn"
                    )
                }
            )

            Tab(
                selected = mode == 1,
                onClick = {
                    mode = 1
                    viewModel.clearError()
                },
                text = {
                    Text(
                        text = "Register"
                    )
                }
            )

        }

        if (mode == 0) {
            SignInForm(
                error = error,
                onSubmit = viewModel::signIn
            )
        }else {
            RegisterForm(
                error = error,
                onSubmit = viewModel::register
            )
        }



    }


}