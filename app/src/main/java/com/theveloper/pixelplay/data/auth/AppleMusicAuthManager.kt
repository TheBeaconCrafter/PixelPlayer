package com.theveloper.pixelplay.data.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.theveloper.pixelplay.data.model.AppleMusicAuthResponse
import com.theveloper.pixelplay.data.model.AppleMusicAuthUrlResponse
import com.theveloper.pixelplay.data.preferences.AppleMusicPreferences
import com.theveloper.pixelplay.data.repository.AppleMusicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppleMusicAuthManager @Inject constructor(
    private val repository: AppleMusicRepository,
    private val preferences: AppleMusicPreferences,
    private val context: Context
) {
    companion object {
        private const val APPLE_MUSIC_PACKAGE = "com.apple.android.music"
        private const val APPLE_MUSIC_URL = "https://music.apple.com"
    }

    // Authentication state flows
    val isAuthenticated: Flow<Boolean> = combine(
        preferences.isAuthenticated,
        preferences.authToken
    ) { isAuth, token ->
        isAuth && !token.isNullOrBlank()
    }

    val userId: Flow<String?> = preferences.userId

    /**
     * Initiates Apple Music authentication by opening the Apple Music app or web interface
     */
    suspend fun startAuthentication(): Result<Unit> {
        return try {
            // Get authorization URL from backend
            val authUrlResult = repository.getAuthUrl()
            if (authUrlResult.isFailure) {
                return Result.failure(authUrlResult.exceptionOrNull()!!)
            }

            val authUrlResponse = authUrlResult.getOrNull()!!
            openAppleMusicAuth(authUrlResponse.authUrl)

            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to start Apple Music authentication")
            Result.failure(e)
        }
    }

    /**
     * Handles the authentication callback with the music user token
     */
    suspend fun handleAuthenticationCallback(musicUserToken: String): Result<AppleMusicAuthResponse> {
        return try {
            val authResult = repository.authenticate(musicUserToken)
            if (authResult.isSuccess) {
                val authResponse = authResult.getOrNull()!!
                preferences.saveAuthResponse(authResponse)
                preferences.saveMusicUserToken(musicUserToken)
                preferences.setAuthenticated(true)

                // Update repository with new tokens
                repository.setAuthToken(authResponse.token)
                repository.setRefreshToken(authResponse.refreshToken)
            }

            authResult
        } catch (e: Exception) {
            Timber.e(e, "Failed to handle authentication callback")
            Result.failure(e)
        }
    }

    /**
     * Refreshes the authentication token
     */
    suspend fun refreshAuthentication(): Result<Unit> {
        return try {
            val refreshToken = preferences.getRefreshTokenSync()
            if (refreshToken.isNullOrBlank()) {
                return Result.failure(IllegalStateException("No refresh token available"))
            }

            val refreshResult = repository.refreshToken(refreshToken)
            if (refreshResult.isSuccess) {
                val authResponse = refreshResult.getOrNull()!!
                preferences.saveAuthResponse(authResponse)
                repository.setAuthToken(authResponse.token)
                Result.success(Unit)
            } else {
                // Clear authentication on refresh failure
                logout()
                Result.failure(refreshResult.exceptionOrNull()!!)
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh authentication")
            Result.failure(e)
        }
    }

    /**
     * Logs out the user by clearing all authentication data
     */
    suspend fun logout() {
        try {
            preferences.clearAuthData()
            repository.clearTokens()
            Timber.d("Apple Music logout completed")
        } catch (e: Exception) {
            Timber.e(e, "Error during logout")
        }
    }

    /**
     * Checks if the user is authenticated and refreshes token if needed
     */
    suspend fun ensureAuthenticated(): Boolean {
        if (!preferences.isAuthenticatedSync()) {
            return false
        }

        // Try to refresh token if authentication exists
        val refreshResult = refreshAuthentication()
        return refreshResult.isSuccess
    }

    /**
     * Opens Apple Music for authentication
     */
    private fun openAppleMusicAuth(authUrl: String) {
        try {
            // Try to open Apple Music app first
            val intent = context.packageManager.getLaunchIntentForPackage(APPLE_MUSIC_PACKAGE)
            if (intent != null) {
                // Apple Music app is installed, try to open auth URL
                intent.data = Uri.parse(authUrl)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
                return
            }
        } catch (e: Exception) {
            Timber.w(e, "Failed to open Apple Music app, falling back to web")
        }

        // Fallback to Custom Tabs for web authentication
        try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()

            customTabsIntent.launchUrl(context, Uri.parse(APPLE_MUSIC_URL))
        } catch (e: Exception) {
            Timber.e(e, "Failed to open authentication URL")
            // Could show a toast or dialog here
        }
    }

    /**
     * Gets the current authentication token
     */
    fun getAuthToken(): String? = repository.getAuthToken()

    /**
     * Gets the current user ID
     */
    fun getUserId(): String? = preferences.getUserIdSync()

    /**
     * Checks if currently authenticated (synchronous)
     */
    fun isAuthenticatedSync(): Boolean = preferences.isAuthenticatedSync()
}