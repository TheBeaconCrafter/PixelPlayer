package com.theveloper.pixelplay.data.sync

import com.theveloper.pixelplay.data.database.*
import com.theveloper.pixelplay.data.model.AppleMusicSong
import com.theveloper.pixelplay.data.repository.AppleMusicRepository
import kotlinx.coroutines.flow.first
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppleMusicSyncManager @Inject constructor(
    private val repository: AppleMusicRepository,
    private val songDao: AppleMusicSongDao,
    private val albumDao: AppleMusicAlbumDao,
    private val artistDao: AppleMusicArtistDao,
    private val playlistDao: AppleMusicPlaylistDao,
    private val playlistSongDao: AppleMusicPlaylistSongDao
) {

    suspend fun syncLibrary(): Result<SyncResult> {
        return try {
            Timber.d("Starting Apple Music library sync")

            // Get library songs from Apple Music
            val libraryResult = repository.getLibrary(limit = 1000) // Sync first 1000 songs
            if (libraryResult.isFailure) {
                return Result.failure(libraryResult.exceptionOrNull() ?: Exception("Failed to fetch library"))
            }

            val songs = libraryResult.getOrNull() ?: emptyList()
            Timber.d("Fetched ${songs.size} songs from Apple Music library")

            // Convert to database entities
            val songEntities = songs.map { it.toEntity() }

            // Insert/update songs in database
            songDao.insertSongs(songEntities)

            // Update last synced timestamp
            if (songs.isNotEmpty()) {
                songDao.updateLastSynced(songEntities.map { it.id })
            }

            val result = SyncResult(
                songsSynced = songs.size,
                timestamp = System.currentTimeMillis()
            )

            Timber.d("Apple Music library sync completed: $result")
            Result.success(result)
        } catch (e: Exception) {
            Timber.e(e, "Error syncing Apple Music library")
            Result.failure(e)
        }
    }

    suspend fun syncPlaylists(): Result<SyncResult> {
        return try {
            Timber.d("Starting Apple Music playlists sync")

            // Get playlists from Apple Music
            val playlistsResult = repository.getPlaylists(limit = 100)
            if (playlistsResult.isFailure) {
                return Result.failure(playlistsResult.exceptionOrNull() ?: Exception("Failed to fetch playlists"))
            }

            val playlists = playlistsResult.getOrNull() ?: emptyList()
            Timber.d("Fetched ${playlists.size} playlists from Apple Music")

            // Convert to database entities and insert
            val playlistEntities = playlists.map { it.toEntity() }
            playlistDao.insertPlaylists(playlistEntities)

            val result = SyncResult(
                playlistsSynced = playlists.size,
                timestamp = System.currentTimeMillis()
            )

            Timber.d("Apple Music playlists sync completed: $result")
            Result.success(result)
        } catch (e: Exception) {
            Timber.e(e, "Error syncing Apple Music playlists")
            Result.failure(e)
        }
    }

    suspend fun getSyncedSongs(): List<AppleMusicSongEntity> {
        return songDao.getAllSongs().first()
    }

    suspend fun getSyncedPlaylists(): List<AppleMusicPlaylistEntity> {
        return playlistDao.getAllPlaylists().first()
    }

    suspend fun clearLocalData() {
        try {
            songDao.deleteAllSongs()
            albumDao.deleteAllAlbums()
            artistDao.deleteAllArtists()
            playlistDao.deleteAllPlaylists()
            playlistSongDao.deleteAllPlaylistSongs()
            Timber.d("Cleared all local Apple Music data")
        } catch (e: Exception) {
            Timber.e(e, "Error clearing local Apple Music data")
        }
    }

    data class SyncResult(
        val songsSynced: Int = 0,
        val playlistsSynced: Int = 0,
        val timestamp: Long = System.currentTimeMillis()
    )
}

// Extension functions to convert API models to database entities
private fun AppleMusicSong.toEntity(): AppleMusicSongEntity {
    return AppleMusicSongEntity(
        id = this.id,
        name = this.attributes.name,
        artistName = this.attributes.artistName,
        albumName = this.attributes.albumName,
        durationInMillis = this.attributes.durationInMillis,
        releaseDate = this.attributes.releaseDate,
        trackNumber = this.attributes.trackNumber,
        discNumber = this.attributes.discNumber,
        genreNames = this.attributes.genreNames,
        artworkUrl = this.attributes.artwork?.url,
        artworkWidth = this.attributes.artwork?.width,
        artworkHeight = this.attributes.artwork?.height,
        playParamsId = this.attributes.playParams?.id,
        url = this.attributes.url,
        dateAdded = System.currentTimeMillis(),
        lastSynced = System.currentTimeMillis()
    )
}

private fun com.theveloper.pixelplay.data.model.AppleMusicPlaylist.toEntity(): AppleMusicPlaylistEntity {
    return AppleMusicPlaylistEntity(
        id = this.id,
        name = this.attributes.name,
        description = this.attributes.description?.standard,
        trackCount = this.attributes.trackCount,
        isPublic = this.attributes.isPublic,
        artworkUrl = this.attributes.artwork?.url,
        artworkWidth = this.attributes.artwork?.width,
        artworkHeight = this.attributes.artwork?.height,
        playParamsId = this.attributes.playParams?.id,
        url = this.attributes.url,
        curatorName = this.relationships?.curator?.data?.firstOrNull()?.attributes?.name,
        dateAdded = System.currentTimeMillis(),
        lastSynced = System.currentTimeMillis()
    )
}