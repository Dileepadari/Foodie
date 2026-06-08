package com.example.foodie.presentation.register

sealed class RegisterEvent {
    data class EnteredName(val value: String) : RegisterEvent()
    data class EnteredEmail(val value: String) : RegisterEvent()
    data class EnteredPassword(val value: String) : RegisterEvent()
    data class PerformRegistration(val onSuccess: () -> Unit) : RegisterEvent()
}
