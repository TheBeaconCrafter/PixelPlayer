package com.theveloper.pixelplay.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppleMusicSongDao {
    @Query("SELECT * FROM apple_music_songs ORDER BY dateAdded DESC")
    fun getAllSongs(): Flow<List<AppleMusicSongEntity>>

    @Query("SELECT * FROM apple_music_songs WHERE id = :songId")
    suspend fun getSongById(songId: String): AppleMusicSongEntity?

    @Query("SELECT COUNT(*) FROM apple_music_songs")
    suspend fun getSongCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: AppleMusicSongEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<AppleMusicSongEntity>)

    @Update
    suspend fun updateSong(song: AppleMusicSongEntity)

    @Delete
    suspend fun deleteSong(song: AppleMusicSongEntity)

    @Query("DELETE FROM apple_music_songs")
    suspend fun deleteAllSongs()

    @Query("UPDATE apple_music_songs SET lastSynced = :timestamp WHERE id IN (:songIds)")
    suspend fun updateLastSynced(songIds: List<String>, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface AppleMusicAlbumDao {
    @Query("SELECT * FROM apple_music_albums ORDER BY dateAdded DESC")
    fun getAllAlbums(): Flow<List<AppleMusicAlbumEntity>>

    @Query("SELECT * FROM apple_music_albums WHERE id = :albumId")
    suspend fun getAlbumById(albumId: String): AppleMusicAlbumEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbum(album: AppleMusicAlbumEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlbums(albums: List<AppleMusicAlbumEntity>)

    @Update
    suspend fun updateAlbum(album: AppleMusicAlbumEntity)

    @Delete
    suspend fun deleteAlbum(album: AppleMusicAlbumEntity)

    @Query("DELETE FROM apple_music_albums")
    suspend fun deleteAllAlbums()
}

@Dao
interface AppleMusicArtistDao {
    @Query("SELECT * FROM apple_music_artists ORDER BY dateAdded DESC")
    fun getAllArtists(): Flow<List<AppleMusicArtistEntity>>

    @Query("SELECT * FROM apple_music_artists WHERE id = :artistId")
    suspend fun getArtistById(artistId: String): AppleMusicArtistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtist(artist: AppleMusicArtistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtists(artists: List<AppleMusicArtistEntity>)

    @Update
    suspend fun updateArtist(artist: AppleMusicArtistEntity)

    @Delete
    suspend fun deleteArtist(artist: AppleMusicArtistEntity)

    @Query("DELETE FROM apple_music_artists")
    suspend fun deleteAllArtists()
}

@Dao
interface AppleMusicPlaylistDao {
    @Query("SELECT * FROM apple_music_playlists ORDER BY dateAdded DESC")
    fun getAllPlaylists(): Flow<List<AppleMusicPlaylistEntity>>

    @Query("SELECT * FROM apple_music_playlists WHERE id = :playlistId")
    suspend fun getPlaylistById(playlistId: String): AppleMusicPlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: AppleMusicPlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylists(playlists: List<AppleMusicPlaylistEntity>)

    @Update
    suspend fun updatePlaylist(playlist: AppleMusicPlaylistEntity)

    @Delete
    suspend fun deletePlaylist(playlist: AppleMusicPlaylistEntity)

    @Query("DELETE FROM apple_music_playlists")
    suspend fun deleteAllPlaylists()
}

@Dao
interface AppleMusicPlaylistSongDao {
    @Query("""
        SELECT s.* FROM apple_music_songs s
        INNER JOIN apple_music_playlist_songs ps ON s.id = ps.songId
        WHERE ps.playlistId = :playlistId
        ORDER BY ps.position ASC
    """)
    fun getSongsForPlaylist(playlistId: String): Flow<List<AppleMusicSongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSong(playlistSong: AppleMusicPlaylistSongEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistSongs(playlistSongs: List<AppleMusicPlaylistSongEntity>)

    @Query("DELETE FROM apple_music_playlist_songs WHERE playlistId = :playlistId")
    suspend fun deleteSongsForPlaylist(playlistId: String)

    @Query("DELETE FROM apple_music_playlist_songs")
    suspend fun deleteAllPlaylistSongs()
}