package com.newtube.presentation.profile.components


import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.newtube.data.state.UserState
import com.newtube.presentation.profile.UserViewModel

@Composable
fun ProfileScreen (
    onVideoClick : (String) -> Unit = {},
    onEditVideo : (String) -> Unit = {},
    viewModel: UserViewModel = hiltViewModel()
) {

    val user by viewModel.user.collectAsState()
    val notice by viewModel.notice.collectAsState()
    val error by viewModel.error.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(notice) {
        notice?.let { text ->
            Toast.makeText( context, text, Toast.LENGTH_SHORT).show()
            viewModel.clearNotice()
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),

    ) {

//        when(val u = user) {
//            is UserState.SignedOut -> AuthScreen(error = error)
//            is UserState.SignedIn -> SignedInScreen()
//
//
//        }

    }




}

