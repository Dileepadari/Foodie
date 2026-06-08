 
package com.example.foodie.presentation.profile

import com.example.foodie.presentation.login.LoginEvent


sealed class ProfileEvent {
    data class PerformLogout(val onClick: () -> Unit) : ProfileEvent()
}