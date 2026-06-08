 
package com.example.foodie.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.foodie.domain.repository.LoginRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class LoginRepositoryImpl(context: Context) : PrefsDataStore(context = context, PREF_LOGIN_STATE), LoginRepository  {


    companion object {
        const val PREF_LOGIN_STATE = "user_login_state_pref"
        private val LOGIN_STATE_KEY = booleanPreferencesKey("user_login_state")
        private val USER_EMAIL_KEY = androidx.datastore.preferences.core.stringPreferencesKey("user_email")
        private val USER_PASSWORD_KEY = androidx.datastore.preferences.core.stringPreferencesKey("user_password")
        private val USER_NAME_KEY = androidx.datastore.preferences.core.stringPreferencesKey("user_name")
    }

    override val loginState: Flow<Boolean>
        get() = mDataStore.data.map { preferences ->
            val uiMode = preferences[LOGIN_STATE_KEY] ?: false
            uiMode
        }

    override val userEmail: Flow<String?>
        get() = mDataStore.data.map { preferences ->
            preferences[USER_EMAIL_KEY]
        }

    override val userPassword: Flow<String?>
        get() = mDataStore.data.map { preferences ->
            preferences[USER_PASSWORD_KEY]
        }

    override val userName: Flow<String?>
        get() = mDataStore.data.map { preferences ->
            preferences[USER_NAME_KEY]
        }

    override suspend fun toggleLoginState() {
        mDataStore.edit { preferences ->
            val loginState = preferences[LOGIN_STATE_KEY] ?: false
            preferences[LOGIN_STATE_KEY] = !loginState
        }
    }

    override suspend fun registerUser(email: String, password: String, name: String) {
        mDataStore.edit { preferences ->
            preferences[USER_EMAIL_KEY] = email
            preferences[USER_PASSWORD_KEY] = password
            preferences[USER_NAME_KEY] = name
        }
    }




}

abstract class PrefsDataStore(context: Context, fileName: String) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(fileName)
    val mDataStore: DataStore<Preferences> = context.dataStore
}
