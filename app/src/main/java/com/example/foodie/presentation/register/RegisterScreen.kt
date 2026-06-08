package com.example.foodie.presentation.register

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.Scaffold
import androidx.compose.material.ScaffoldState
import androidx.compose.material.SnackbarDuration
import androidx.compose.material.Text
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.foodie.presentation.login.components.FoodieTextField
import com.example.foodie.presentation.login.UiEvent
import kotlinx.coroutines.flow.collectLatest

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val scaffoldState: ScaffoldState = rememberScaffoldState()

    val name by viewModel.name
    val email by viewModel.email
    val password by viewModel.password

    LaunchedEffect(key1 = true) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    scaffoldState.snackbarHostState.showSnackbar(
                        message = event.message, duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    Scaffold(scaffoldState = scaffoldState) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val context = LocalContext.current as Activity

            context.window.statusBarColor = Color.Gray.toArgb()
            context.window.navigationBarColor = Color.White.toArgb()

            Text(
                text = "Create an account", fontSize = 24.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.End
            ) {
                FoodieTextField(
                    value = name.text,
                    onValueChange = { viewModel.onEvent(RegisterEvent.EnteredName(it)) },
                    hint = name.hint
                )

                Spacer(modifier = Modifier.height(16.dp))

                FoodieTextField(
                    value = email.text,
                    onValueChange = { viewModel.onEvent(RegisterEvent.EnteredEmail(it)) },
                    hint = email.hint
                )

                Spacer(modifier = Modifier.height(16.dp))

                FoodieTextField(
                    value = password.text,
                    onValueChange = { viewModel.onEvent(RegisterEvent.EnteredPassword(it)) },
                    hint = password.hint,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Done
                    ),
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(modifier = Modifier.width(200.dp), onClick = {
                viewModel.onEvent(RegisterEvent.PerformRegistration {
                    navController.popBackStack()
                })
            }) {
                Text(
                    text = "Sign up",
                    fontSize = 16.sp,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Already have an account? Log in",
                modifier = Modifier
                    .alpha(0.5f)
                    .clickable {
                        navController.popBackStack()
                    },
            )
        }
    }
}
