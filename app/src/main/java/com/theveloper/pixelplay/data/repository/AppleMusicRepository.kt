package com.theveloper.pixelplay.data.repository

import com.theveloper.pixelplay.data.model.*
import com.theveloper.pixelplay.data.remote.AppleMusicApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

interface AppleMusicRepository {
    // Authentication
    suspend fun getAuthUrl(): Result<AppleMusicAuthUrlResponse>
    suspend fun authenticate(musicUserToken: String): Result<AppleMusicAuthResponse>
    suspend fun refreshToken(refreshToken: String): Result<AppleMusicAuthResponse>

    // Library operations
    suspend fun getLibrary(limit: Int = 100, offset: Int = 0): Result<List<AppleMusicSong>>
    suspend fun getPlaylists(limit: Int = 50, offset: Int = 0): Result<List<AppleMusicPlaylist>>
    suspend fun createPlaylist(name: String, description: String?): Result<AppleMusicPlaylist>

    // Search
    suspend fun search(term: String, types: String = "songs,albums,artists,playlists"): Result<AppleMusicSearchResponse>

    // Library management
    suspend fun addToLibrary(songId: String): Result<AppleMusicSong>

    // Recently played
    suspend fun getRecentlyPlayed(limit: Int = 10): Result<List<AppleMusicSong>>

    // Token management
    fun setAuthToken(token: String?)
    fun getAuthToken(): String?
    fun setRefreshToken(token: String?)
    fun getRefreshToken(): String?
    fun clearTokens()
    fun isAuthenticated(): Boolean
}

@Singleton
class AppleMusicRepositoryImpl @Inject constructor(
    private val apiService: AppleMusicApiService
) : AppleMusicRepository {

    private var authToken: String? = null
    private var refreshToken: String? = null

    override fun setAuthToken(token: String?) {
        authToken = token
    }

    override fun getAuthToken(): String? = authToken

    override fun setRefreshToken(token: String?) {
        refreshToken = token
    }

    override fun getRefreshToken(): String? = refreshToken

    override fun clearTokens() {
        authToken = null
        refreshToken = null
    }

    override fun isAuthenticated(): Boolean = authToken != null

    override suspend fun getAuthUrl(): Result<AppleMusicAuthUrlResponse> {
        return try {
            val response = apiService.getAuthUrl()
            handleResponse(response)
        } catch (e: Exception) {
            Timber.e(e, "Error getting auth URL")
            Result.failure(e)
        }
    }

    override suspend fun authenticate(musicUserToken: String): Result<AppleMusicAuthResponse> {
        return try {
            val request = mapOf("musicUserToken" to musicUserToken)
            val response = apiService.authenticate(request)
            handleResponse(response).onSuccess { authResponse ->
                if (authResponse.success && authResponse.token != null) {
                    setAuthToken(authResponse.token)
                    setRefreshToken(authResponse.refreshToken)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error authenticating")
            Result.failure(e)
        }
    }

    override suspend fun refreshToken(refreshToken: String): Result<AppleMusicAuthResponse> {
        return try {
            val request = AppleMusicRefreshTokenRequest(refreshToken)
            val response = apiService.refreshToken(request)
            handleResponse(response).onSuccess { authResponse ->
                if (authResponse.success && authResponse.token != null) {
                    setAuthToken(authResponse.token)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Error refreshing token")
            Result.failure(e)
        }
    }

    override suspend fun getLibrary(limit: Int, offset: Int): Result<List<AppleMusicSong>> {
        return performAuthenticatedRequest {
            val response = apiService.getLibrary("Bearer $it", limit, offset)
            handleResponse(response).map { appleMusicResponse ->
                appleMusicResponse.data
            }
        }
    }

    override suspend fun getPlaylists(limit: Int, offset: Int): Result<List<AppleMusicPlaylist>> {
        return performAuthenticatedRequest {
            val response = apiService.getPlaylists("Bearer $it", limit, offset)
            handleResponse(response).map { appleMusicResponse ->
                appleMusicResponse.data
            }
        }
    }

    override suspend fun createPlaylist(name: String, description: String?): Result<AppleMusicPlaylist> {
        return performAuthenticatedRequest {
            val request = mutableMapOf("name" to name)
            description?.let { request["description"] = it }

            val response = apiService.createPlaylist("Bearer $it", request)
            handleResponse(response).map { appleMusicResponse ->
                appleMusicResponse.data.firstOrNull()
                    ?: throw IllegalStateException("No playlist returned from creation")
            }
        }
    }

    override suspend fun search(term: String, types: String): Result<AppleMusicSearchResponse> {
        return performAuthenticatedRequest {
            val response = apiService.search("Bearer $it", term, types)
            handleResponse(response)
        }
    }

    override suspend fun addToLibrary(songId: String): Result<AppleMusicSong> {
        return performAuthenticatedRequest {
            val request = mapOf("id" to songId)
            val response = apiService.addToLibrary("Bearer $it", request)
            handleResponse(response).map { appleMusicResponse ->
                appleMusicResponse.data.firstOrNull()
                    ?: throw IllegalStateException("No song returned from add to library")
            }
        }
    }

    override suspend fun getRecentlyPlayed(limit: Int): Result<List<AppleMusicSong>> {
        return performAuthenticatedRequest {
            val response = apiService.getRecentlyPlayed("Bearer $it", limit)
            handleResponse(response).map { appleMusicResponse ->
                appleMusicResponse.data
            }
        }
    }

    private suspend fun <T> performAuthenticatedRequest(
        block: suspend (String) -> Result<T>
    ): Result<T> {
        val token = getAuthToken()
        if (token == null) {
            return Result.failure(IllegalStateException("Not authenticated"))
        }

        return try {
            block(token)
        } catch (e: Exception) {
            // Try to refresh token if request fails
            if (isTokenExpiredError(e) && refreshToken != null) {
                val refreshResult = refreshToken(refreshToken!!)
                if (refreshResult.isSuccess) {
                    val newToken = refreshResult.getOrNull()?.token
                    if (newToken != null) {
                        return block(newToken)
                    }
                }
            }
            Timber.e(e, "Error performing authenticated request")
            Result.failure(e)
        }
    }

    private fun isTokenExpiredError(error: Exception): Boolean {
        // Check if the error indicates token expiration
        return error.message?.contains("401") == true ||
               error.message?.contains("token") == true ||
               error.message?.contains("unauthorized") == true
    }

    private fun <T> handleResponse(response: Response<T>): Result<T> {
        return if (response.isSuccessful) {
            response.body()?.let { Result.success(it) }
                ?: Result.failure(IllegalStateException("Empty response body"))
        } else {
            val errorBody = response.errorBody()?.string()
            Timber.e("API Error: ${response.code()} - $errorBody")
            Result.failure(Exception("API Error: ${response.code()} - $errorBody"))
        }
    }
}