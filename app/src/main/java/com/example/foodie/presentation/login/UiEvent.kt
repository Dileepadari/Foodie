 
package com.example.foodie.presentation.login

sealed class UiEvent {
    data class ShowSnackbar(val message: String): UiEvent()
}