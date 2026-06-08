package com.example.foodie.presentation.register

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.domain.repository.LoginRepository
import com.example.foodie.presentation.login.FoodieTextFieldState
import com.example.foodie.presentation.login.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: LoginRepository
) : ViewModel() {

    private val _name = mutableStateOf(FoodieTextFieldState(hint = "Full Name"))
    val name: State<FoodieTextFieldState> = _name

    private val _email = mutableStateOf(FoodieTextFieldState(hint = "Email Address"))
    val email: State<FoodieTextFieldState> = _email

    private val _password = mutableStateOf(FoodieTextFieldState(hint = "Password"))
    val password: State<FoodieTextFieldState> = _password

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.EnteredName -> {
                _name.value = name.value.copy(text = event.value)
            }
            is RegisterEvent.EnteredEmail -> {
                _email.value = email.value.copy(text = event.value)
            }
            is RegisterEvent.EnteredPassword -> {
                _password.value = password.value.copy(text = event.value)
            }
            is RegisterEvent.PerformRegistration -> {
                if (name.value.text.isBlank() || email.value.text.isBlank() || password.value.text.isBlank()) {
                    viewModelScope.launch {
                        _eventFlow.emit(UiEvent.ShowSnackbar("Please fill all fields"))
                    }
                } else {
                    viewModelScope.launch {
                        repository.registerUser(
                            email = email.value.text,
                            password = password.value.text,
                            name = name.value.text
                        )
                        _eventFlow.emit(UiEvent.ShowSnackbar("Registration successful. Please login."))
                        event.onSuccess()
                    }
                }
            }
        }
    }
}
