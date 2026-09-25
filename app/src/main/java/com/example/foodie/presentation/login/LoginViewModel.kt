 
package com.example.foodie.presentation.login

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.domain.repository.LoginRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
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
                    // The comparison happens in the repository, against a salted
                    // hash. This used to read the stored password back and
                    // compare strings here, which is why it had to be stored in
                    // the clear.
                    //
                    // There was also a second branch accepting a fixed
                    // email and password "for testing". It shipped in release
                    // builds of a public repository, so anyone who read the
                    // source could sign into anyone's installation.
                    if (repository.verifyCredentials(email.value.text, password.value.text)) {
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