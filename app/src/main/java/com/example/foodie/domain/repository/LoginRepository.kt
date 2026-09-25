package com.example.foodie.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * The single locally stored account, and whether it is signed in.
 *
 * There is deliberately no way to read the password back. It used to be exposed
 * as a Flow so the login screen could compare strings itself, which meant the
 * stored value had to be the password verbatim; verification happens in the
 * repository now, against a salted hash.
 */
interface LoginRepository {
    suspend fun toggleLoginState()
    val loginState: Flow<Boolean>

    suspend fun registerUser(email: String, password: String, name: String)

    /** Whether an account exists with this email and password. */
    suspend fun verifyCredentials(email: String, password: String): Boolean

    val userEmail: Flow<String?>
    val userName: Flow<String?>
}
