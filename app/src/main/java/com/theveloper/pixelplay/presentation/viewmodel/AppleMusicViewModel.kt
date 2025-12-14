package com.theveloper.pixelplay.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.theveloper.pixelplay.data.auth.AppleMusicAuthManager
import com.theveloper.pixelplay.data.database.AppleMusicSongEntity
import com.theveloper.pixelplay.data.model.*
import com.theveloper.pixelplay.presentation.viewmodel.PlayerViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// Extension function to convert database entity to API model
private fun AppleMusicSongEntity.toApiModel(): AppleMusicSong {
    return AppleMusicSong(
        id = this.id,
        type = "songs",
        attributes = AppleMusicSongAttributes(
            name = this.name,
            artistName = this.artistName,
            albumName = this.albumName,
            durationInMillis = this.durationInMillis,
            releaseDate = this.releaseDate,
            trackNumber = this.trackNumber,
            discNumber = this.discNumber,
            genreNames = this.genreNames,
            artwork = if (this.artworkUrl != null && this.artworkWidth != null && this.artworkHeight != null) {
                AppleMusicArtwork(
                    width = this.artworkWidth,
                    height = this.artworkHeight,
                    url = this.artworkUrl,
                    bgColor = null,
                    textColor1 = null,
                    textColor2 = null,
                    textColor3 = null,
                    textColor4 = null
                )
            } else null,
            playParams = this.playParamsId?.let { AppleMusicPlayParams(id = it, kind = "songs") },
            url = this.url
        ),
        relationships = null
    )
}

@HiltViewModel
class AppleMusicViewModel @Inject constructor(
    private val authManager: AppleMusicAuthManager,
    private val repository: AppleMusicRepository,
    private val syncManager: AppleMusicSyncManager
) : ViewModel() {

    // Authentication state
    val isAuthenticated = authManager.isAuthenticated

    // UI state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Library state
    private val _librarySongs = MutableStateFlow<List<AppleMusicSong>>(emptyList())
    val librarySongs: StateFlow<List<AppleMusicSong>> = _librarySongs.asStateFlow()

    private val _syncedSongs = MutableStateFlow<List<AppleMusicSongEntity>>(emptyList())
    val syncedSongs: StateFlow<List<AppleMusicSongEntity>> = _syncedSongs.asStateFlow()

    private val _isLibraryLoading = MutableStateFlow(false)
    val isLibraryLoading: StateFlow<Boolean> = _isLibraryLoading.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun startAuthentication(context: Context) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val result = authManager.startAuthentication()
                if (result.isFailure) {
                    _error.value = result.exceptionOrNull()?.message ?: "Authentication failed"
                }
                // Success case will be handled by navigation when isAuthenticated becomes true
            } catch (e: Exception) {
                Timber.e(e, "Error starting authentication")
                _error.value = e.message ?: "Authentication failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun handleAuthenticationCallback(musicUserToken: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val result = authManager.handleAuthenticationCallback(musicUserToken)
                if (result.isFailure) {
                    _error.value = result.exceptionOrNull()?.message ?: "Authentication failed"
                }
            } catch (e: Exception) {
                Timber.e(e, "Error handling authentication callback")
                _error.value = e.message ?: "Authentication failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authManager.logout()
                _librarySongs.value = emptyList()
                _error.value = null
            } catch (e: Exception) {
                Timber.e(e, "Error logging out")
                _error.value = e.message ?: "Logout failed"
            }
        }
    }

    fun loadLibrary(forceRefresh: Boolean = false) {
        if (!authManager.isAuthenticatedSync()) {
            _error.value = "Not authenticated"
            return
        }

        viewModelScope.launch {
            try {
                _isLibraryLoading.value = true
                _error.value = null

                // Load local synced data first
                val localSongs = syncManager.getSyncedSongs()
                _syncedSongs.value = localSongs

                // If force refresh or no local data, sync from Apple Music
                if (forceRefresh || localSongs.isEmpty()) {
                    _isSyncing.value = true

                    val syncResult = syncManager.syncLibrary()
                    if (syncResult.isSuccess) {
                        // Reload local data after sync
                        val updatedSongs = syncManager.getSyncedSongs()
                        _syncedSongs.value = updatedSongs

                        // Also load current remote data for immediate display
                        val result = repository.getLibrary(limit = 100, offset = 0)
                        if (result.isSuccess) {
                            _librarySongs.value = result.getOrNull() ?: emptyList()
                        }
                    } else {
                        _error.value = syncResult.exceptionOrNull()?.message ?: "Failed to sync library"
                    }

                    _isSyncing.value = false
                } else {
                    // Convert local entities to API models for display
                    _librarySongs.value = localSongs.map { it.toApiModel() }
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading library")
                _error.value = e.message ?: "Failed to load library"
            } finally {
                _isLibraryLoading.value = false
            }
        }
    }

    fun syncLibrary() {
        if (!authManager.isAuthenticatedSync()) {
            _error.value = "Not authenticated"
            return
        }

        viewModelScope.launch {
            try {
                _isSyncing.value = true
                _error.value = null

                val result = syncManager.syncLibrary()
                if (result.isSuccess) {
                    // Reload local data after sync
                    val updatedSongs = syncManager.getSyncedSongs()
                    _syncedSongs.value = updatedSongs
                    _librarySongs.value = updatedSongs.map { it.toApiModel() }
                } else {
                    _error.value = result.exceptionOrNull()?.message ?: "Failed to sync library"
                }
            } catch (e: Exception) {
                Timber.e(e, "Error syncing library")
                _error.value = e.message ?: "Failed to sync library"
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    // Note: Apple Music streaming integration requires MusicKit JS web implementation
    // This is a placeholder for future implementation
    fun playAppleMusicSong(song: AppleMusicSong, playerViewModel: PlayerViewModel) {
        // For now, show a message that Apple Music streaming isn't implemented yet
        // In a full implementation, you would:
        // 1. Use MusicKit JS in a WebView or integrated web player
        // 2. Handle authentication and streaming through Apple's infrastructure
        // 3. Integrate with the existing player UI

        _error.value = "Apple Music streaming playback is not yet implemented. " +
                      "This would require MusicKit JS integration for authenticated streaming."
    }

    fun playAppleMusicSongs(songs: List<AppleMusicSong>, startSong: AppleMusicSong, playerViewModel: PlayerViewModel) {
        // Similar to above - placeholder for future MusicKit JS integration
        _error.value = "Apple Music streaming playback is not yet implemented. " +
                      "This would require MusicKit JS integration for authenticated streaming."
    }

    fun refreshAuthentication() {
        viewModelScope.launch {
            try {
                val result = authManager.ensureAuthenticated()
                if (!result) {
                    _error.value = "Authentication expired. Please sign in again."
                }
            } catch (e: Exception) {
                Timber.e(e, "Error refreshing authentication")
                _error.value = "Failed to refresh authentication"
            }
        }
    }
}