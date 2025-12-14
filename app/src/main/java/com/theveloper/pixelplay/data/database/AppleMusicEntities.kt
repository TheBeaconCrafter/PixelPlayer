package com.theveloper.pixelplay.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.theveloper.pixelplay.data.database.converters.AppleMusicConverters

@Entity(tableName = "apple_music_songs")
@TypeConverters(AppleMusicConverters::class)
data class AppleMusicSongEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val artistName: String,
    val albumName: String?,
    val durationInMillis: Long,
    val releaseDate: String,
    val trackNumber: Int?,
    val discNumber: Int?,
    val genreNames: List<String>,
    val artworkUrl: String?,
    val artworkWidth: Int?,
    val artworkHeight: Int?,
    val playParamsId: String?,
    val url: String?,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastSynced: Long = System.currentTimeMillis()
)

@Entity(tableName = "apple_music_albums")
@TypeConverters(AppleMusicConverters::class)
data class AppleMusicAlbumEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val artistName: String,
    val releaseDate: String,
    val trackCount: Int,
    val genreNames: List<String>,
    val artworkUrl: String?,
    val artworkWidth: Int?,
    val artworkHeight: Int?,
    val playParamsId: String?,
    val url: String?,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastSynced: Long = System.currentTimeMillis()
)

@Entity(tableName = "apple_music_artists")
@TypeConverters(AppleMusicConverters::class)
data class AppleMusicArtistEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val genreNames: List<String>,
    val artworkUrl: String?,
    val artworkWidth: Int?,
    val artworkHeight: Int?,
    val url: String?,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastSynced: Long = System.currentTimeMillis()
)

@Entity(tableName = "apple_music_playlists")
@TypeConverters(AppleMusicConverters::class)
data class AppleMusicPlaylistEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String?,
    val trackCount: Int,
    val isPublic: Boolean,
    val artworkUrl: String?,
    val artworkWidth: Int?,
    val artworkHeight: Int?,
    val playParamsId: String?,
    val url: String?,
    val curatorName: String?,
    val dateAdded: Long = System.currentTimeMillis(),
    val lastSynced: Long = System.currentTimeMillis()
)

@Entity(tableName = "apple_music_playlist_songs")
data class AppleMusicPlaylistSongEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playlistId: String,
    val songId: String,
    val position: Int,
    val dateAdded: Long = System.currentTimeMillis()
)