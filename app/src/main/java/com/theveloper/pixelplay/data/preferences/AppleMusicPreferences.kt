package com.theveloper.pixelplay.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.theveloper.pixelplay.data.model.AppleMusicAuthResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appleMusicDataStore: DataStore<Preferences> by preferencesDataStore(name = "apple_music_prefs")

@Singleton
class AppleMusicPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.appleMusicDataStore

    companion object {
        private val AUTH_TOKEN = stringPreferencesKey("apple_music_auth_token")
        private val REFRESH_TOKEN = stringPreferencesKey("apple_music_refresh_token")
        private val USER_ID = stringPreferencesKey("apple_music_user_id")
        private val IS_AUTHENTICATED = booleanPreferencesKey("apple_music_is_authenticated")
        private val LAST_SYNC_TIME = longPreferencesKey("apple_music_last_sync_time")
        private val MUSIC_USER_TOKEN = stringPreferencesKey("apple_music_user_token")
        private val DEVELOPER_TOKEN = stringPreferencesKey("apple_music_developer_token")
    }

    // Authentication state
    val isAuthenticated: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_AUTHENTICATED] ?: false
    }

    val authToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[AUTH_TOKEN]
    }

    val refreshToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN]
    }

    val userId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_ID]
    }

    val musicUserToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[MUSIC_USER_TOKEN]
    }

    val lastSyncTime: Flow<Long> = dataStore.data.map { preferences ->
        preferences[LAST_SYNC_TIME] ?: 0L
    }

    // Synchronous getters for immediate access
    fun getAuthTokenSync(): String? = runBlocking {
        authToken.first()
    }

    fun getRefreshTokenSync(): String? = runBlocking {
        refreshToken.first()
    }

    fun getUserIdSync(): String? = runBlocking {
        userId.first()
    }

    fun getMusicUserTokenSync(): String? = runBlocking {
        musicUserToken.first()
    }

    fun isAuthenticatedSync(): Boolean = runBlocking {
        isAuthenticated.first()
    }

    // Setters
    suspend fun saveAuthResponse(response: AppleMusicAuthResponse) {
        dataStore.edit { preferences ->
            preferences[AUTH_TOKEN] = response.token ?: ""
            preferences[REFRESH_TOKEN] = response.refreshToken ?: ""
            preferences[USER_ID] = response.userId ?: ""
            preferences[IS_AUTHENTICATED] = response.success
        }
    }

    suspend fun saveMusicUserToken(token: String) {
        dataStore.edit { preferences ->
            preferences[MUSIC_USER_TOKEN] = token
        }
    }

    suspend fun updateLastSyncTime() {
        dataStore.edit { preferences ->
            preferences[LAST_SYNC_TIME] = System.currentTimeMillis()
        }
    }

    suspend fun setAuthenticated(authenticated: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_AUTHENTICATED] = authenticated
        }
    }

    suspend fun clearAuthData() {
        dataStore.edit { preferences ->
            preferences.remove(AUTH_TOKEN)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(USER_ID)
            preferences.remove(MUSIC_USER_TOKEN)
            preferences.remove(IS_AUTHENTICATED)
            preferences.remove(LAST_SYNC_TIME)
        }
    }
}