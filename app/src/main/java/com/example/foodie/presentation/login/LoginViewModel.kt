 
package com.example.foodie.presentation.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.domain.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: LoginRepository
) : ViewModel() {

    private val _email = mutableStateOf(
        FoodieTextFieldState(
            hint = "Enter email or phone number"
        )
    )
    val email: State<FoodieTextFieldState> = _email

    private val _password = mutableStateOf(
        FoodieTextFieldState(
            hint = "Password"
        )
    )
    val password: State<FoodieTextFieldState> = _password

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()


    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EnteredEmail -> {
                _email.value = email.value.copy(
                    text = event.value
                )

            }
            is LoginEvent.EnteredPassword -> {
                _password.value = password.value.copy(
                    text = event.value
                )
            }
            is LoginEvent.PerformLogin -> {
                viewModelScope.launch {
                    val registeredEmail = repository.userEmail.first()
                    val registeredPassword = repository.userPassword.first()

                    if (email.value.text == registeredEmail && password.value.text == registeredPassword && !registeredEmail.isNullOrEmpty()) {
                        repository.toggleLoginState()
                        event.onClick()
                    } else if (email.value.text == "abcxyz@gmail.com" && password.value.text == "abcdef") {
                        // Fallback for testing
                        repository.toggleLoginState()
                        event.onClick()
                    } else {
                        _eventFlow.emit(
                            UiEvent.ShowSnackbar(
                                message = "Please enter correct email and password"
                            )
                        )
                    }
                }
            }
        }
    }
}