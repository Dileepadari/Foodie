 
package com.example.foodie.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodie.domain.repository.LoginRepository
import com.example.foodie.presentation.login.LoginEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: LoginRepository
) : ViewModel() {
    val userName = androidx.compose.runtime.mutableStateOf("Foodie User")
    val userEmail = androidx.compose.runtime.mutableStateOf("hello@foodie.com")

    init {
        viewModelScope.launch {
            repository.userName.collect { name ->
                if (!name.isNullOrEmpty()) userName.value = name
            }
        }
        viewModelScope.launch {
            repository.userEmail.collect { email ->
                if (!email.isNullOrEmpty()) userEmail.value = email
            }
        }
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.PerformLogout -> {
              viewModelScope.launch()  {
                    repository.toggleLoginState()
                    event.onClick()
                }
            }
        }
    }
}