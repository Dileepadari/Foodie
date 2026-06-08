 
package com.example.foodie.domain.repository

import kotlinx.coroutines.flow.Flow

interface LoginRepository {
    suspend fun toggleLoginState()
    val loginState: Flow<Boolean>

    suspend fun registerUser(email: String, password: String, name: String)
    val userEmail: Flow<String?>
    val userPassword: Flow<String?>
    val userName: Flow<String?>
}