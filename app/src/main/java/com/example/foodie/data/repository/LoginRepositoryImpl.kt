package com.example.foodie.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.foodie.domain.repository.LoginRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * The local account store.
 *
 * The password is kept as a salted PBKDF2 hash. It was previously written
 * verbatim, which made the DataStore file a copy of the user's password - and
 * that file is in the app's data directory, which auto-backup ships off the
 * device unless told otherwise (see res/xml/backup_rules.xml).
 */
class LoginRepositoryImpl(context: Context) :
    PrefsDataStore(context = context, PREF_LOGIN_STATE), LoginRepository {

    companion object {
        const val PREF_LOGIN_STATE = "user_login_state_pref"
        private val LOGIN_STATE_KEY = booleanPreferencesKey("user_login_state")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val PASSWORD_SALT_KEY = stringPreferencesKey("user_password_salt")
        private val PASSWORD_HASH_KEY = stringPreferencesKey("user_password_hash")

        /**
         * The old plain-text key. Still read once, so an account registered
         * before this change can still sign in - and is upgraded to a hash on
         * the way through rather than being left as it was.
         */
        private val LEGACY_PASSWORD_KEY = stringPreferencesKey("user_password")
    }

    override val loginState: Flow<Boolean>
        get() = mDataStore.data.map { preferences -> preferences[LOGIN_STATE_KEY] ?: false }

    override val userEmail: Flow<String?>
        get() = mDataStore.data.map { preferences -> preferences[USER_EMAIL_KEY] }

    override val userName: Flow<String?>
        get() = mDataStore.data.map { preferences -> preferences[USER_NAME_KEY] }

    override suspend fun toggleLoginState() {
        mDataStore.edit { preferences ->
            val loginState = preferences[LOGIN_STATE_KEY] ?: false
            preferences[LOGIN_STATE_KEY] = !loginState
        }
    }

    override suspend fun registerUser(email: String, password: String, name: String) {
        // Off the main thread: 120k PBKDF2 rounds is a few hundred milliseconds
        // on a desktop and can be a second or more on an older phone. Both call
        // sites launch in viewModelScope, which is Dispatchers.Main, so leaving
        // it here would freeze the UI for the duration.
        val salt = withContext(Dispatchers.Default) { PasswordHasher.newSalt() }
        val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(password, salt) }
        mDataStore.edit { preferences ->
            preferences[USER_EMAIL_KEY] = email
            preferences[USER_NAME_KEY] = name
            preferences[PASSWORD_SALT_KEY] = salt
            preferences[PASSWORD_HASH_KEY] = hash
            preferences.remove(LEGACY_PASSWORD_KEY)
        }
    }

    override suspend fun verifyCredentials(email: String, password: String): Boolean {
        val preferences = mDataStore.data.first()
        val storedEmail = preferences[USER_EMAIL_KEY]
        if (storedEmail.isNullOrEmpty() || storedEmail != email) return false

        val salt = preferences[PASSWORD_SALT_KEY]
        val hash = preferences[PASSWORD_HASH_KEY]
        if (!salt.isNullOrEmpty() && !hash.isNullOrEmpty()) {
            return withContext(Dispatchers.Default) { PasswordHasher.verify(password, salt, hash) }
        }

        // An account from before the hashing change. Accept it once, then store
        // it the new way so the plain-text copy does not survive this sign-in.
        val legacy = preferences[LEGACY_PASSWORD_KEY]
        if (!legacy.isNullOrEmpty() && legacy == password) {
            val newSalt = withContext(Dispatchers.Default) { PasswordHasher.newSalt() }
            val newHash = withContext(Dispatchers.Default) { PasswordHasher.hash(password, newSalt) }
            mDataStore.edit {
                it[PASSWORD_SALT_KEY] = newSalt
                it[PASSWORD_HASH_KEY] = newHash
                it.remove(LEGACY_PASSWORD_KEY)
            }
            return true
        }

        return false
    }
}

abstract class PrefsDataStore(context: Context, fileName: String) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(fileName)
    val mDataStore: DataStore<Preferences> = context.dataStore
}
