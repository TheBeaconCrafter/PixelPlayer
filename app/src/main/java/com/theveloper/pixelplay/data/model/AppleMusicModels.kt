package com.theveloper.pixelplay.data.model

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

// Base response wrapper
@Serializable
data class AppleMusicResponse<T>(
    @SerializedName("data")
    val data: List<T> = emptyList(),
    @SerializedName("next")
    val next: String? = null,
    @SerializedName("meta")
    val meta: Meta? = null
)

@Serializable
data class Meta(
    @SerializedName("total")
    val total: Int? = null
)

// Apple Music Song
@Serializable
data class AppleMusicSong(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String = "songs",
    @SerializedName("attributes")
    val attributes: AppleMusicSongAttributes,
    @SerializedName("relationships")
    val relationships: AppleMusicSongRelationships? = null
)

@Serializable
data class AppleMusicSongAttributes(
    @SerializedName("name")
    val name: String,
    @SerializedName("artistName")
    val artistName: String,
    @SerializedName("albumName")
    val albumName: String,
    @SerializedName("durationInMillis")
    val durationInMillis: Long,
    @SerializedName("releaseDate")
    val releaseDate: String,
    @SerializedName("trackNumber")
    val trackNumber: Int? = null,
    @SerializedName("discNumber")
    val discNumber: Int? = null,
    @SerializedName("genreNames")
    val genreNames: List<String> = emptyList(),
    @SerializedName("artwork")
    val artwork: AppleMusicArtwork? = null,
    @SerializedName("playParams")
    val playParams: AppleMusicPlayParams? = null,
    @SerializedName("url")
    val url: String? = null
)

@Serializable
data class AppleMusicSongRelationships(
    @SerializedName("artists")
    val artists: AppleMusicRelationship<AppleMusicArtist>? = null,
    @SerializedName("albums")
    val albums: AppleMusicRelationship<AppleMusicAlbum>? = null
)

// Apple Music Album
@Serializable
data class AppleMusicAlbum(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String = "albums",
    @SerializedName("attributes")
    val attributes: AppleMusicAlbumAttributes,
    @SerializedName("relationships")
    val relationships: AppleMusicAlbumRelationships? = null
)

@Serializable
data class AppleMusicAlbumAttributes(
    @SerializedName("name")
    val name: String,
    @SerializedName("artistName")
    val artistName: String,
    @SerializedName("releaseDate")
    val releaseDate: String,
    @SerializedName("trackCount")
    val trackCount: Int,
    @SerializedName("genreNames")
    val genreNames: List<String> = emptyList(),
    @SerializedName("artwork")
    val artwork: AppleMusicArtwork? = null,
    @SerializedName("playParams")
    val playParams: AppleMusicPlayParams? = null,
    @SerializedName("url")
    val url: String? = null
)

@Serializable
data class AppleMusicAlbumRelationships(
    @SerializedName("artists")
    val artists: AppleMusicRelationship<AppleMusicArtist>? = null,
    @SerializedName("tracks")
    val tracks: AppleMusicRelationship<AppleMusicSong>? = null
)

// Apple Music Artist
@Serializable
data class AppleMusicArtist(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String = "artists",
    @SerializedName("attributes")
    val attributes: AppleMusicArtistAttributes
)

@Serializable
data class AppleMusicArtistAttributes(
    @SerializedName("name")
    val name: String,
    @SerializedName("genreNames")
    val genreNames: List<String> = emptyList(),
    @SerializedName("artwork")
    val artwork: AppleMusicArtwork? = null,
    @SerializedName("url")
    val url: String? = null
)

// Apple Music Playlist
@Serializable
data class AppleMusicPlaylist(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String = "playlists",
    @SerializedName("attributes")
    val attributes: AppleMusicPlaylistAttributes,
    @SerializedName("relationships")
    val relationships: AppleMusicPlaylistRelationships? = null
)

@Serializable
data class AppleMusicPlaylistAttributes(
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: AppleMusicDescription? = null,
    @SerializedName("trackCount")
    val trackCount: Int,
    @SerializedName("isPublic")
    val isPublic: Boolean = false,
    @SerializedName("artwork")
    val artwork: AppleMusicArtwork? = null,
    @SerializedName("playParams")
    val playParams: AppleMusicPlayParams? = null,
    @SerializedName("url")
    val url: String? = null
)

@Serializable
data class AppleMusicPlaylistRelationships(
    @SerializedName("tracks")
    val tracks: AppleMusicRelationship<AppleMusicSong>? = null,
    @SerializedName("curator")
    val curator: AppleMusicRelationship<AppleMusicCurator>? = null
)

@Serializable
data class AppleMusicCurator(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("attributes")
    val attributes: AppleMusicCuratorAttributes
)

@Serializable
data class AppleMusicCuratorAttributes(
    @SerializedName("name")
    val name: String,
    @SerializedName("artwork")
    val artwork: AppleMusicArtwork? = null
)

// Common types
@Serializable
data class AppleMusicArtwork(
    @SerializedName("width")
    val width: Int,
    @SerializedName("height")
    val height: Int,
    @SerializedName("url")
    val url: String,
    @SerializedName("bgColor")
    val bgColor: String? = null,
    @SerializedName("textColor1")
    val textColor1: String? = null,
    @SerializedName("textColor2")
    val textColor2: String? = null,
    @SerializedName("textColor3")
    val textColor3: String? = null,
    @SerializedName("textColor4")
    val textColor4: String? = null
) {
    fun getArtworkUrl(width: Int = 300, height: Int = 300): String {
        return url.replace("{w}", width.toString())
            .replace("{h}", height.toString())
    }
}

@Serializable
data class AppleMusicPlayParams(
    @SerializedName("id")
    val id: String,
    @SerializedName("kind")
    val kind: String
)

@Serializable
data class AppleMusicRelationship<T>(
    @SerializedName("data")
    val data: List<T> = emptyList()
)

@Serializable
data class AppleMusicDescription(
    @SerializedName("standard")
    val standard: String? = null,
    @SerializedName("short")
    val short: String? = null
)

// Search response
@Serializable
data class AppleMusicSearchResponse(
    @SerializedName("results")
    val results: AppleMusicSearchResults
)

@Serializable
data class AppleMusicSearchResults(
    @SerializedName("songs")
    val songs: AppleMusicResponse<AppleMusicSong>? = null,
    @SerializedName("albums")
    val albums: AppleMusicResponse<AppleMusicAlbum>? = null,
    @SerializedName("artists")
    val artists: AppleMusicResponse<AppleMusicArtist>? = null,
    @SerializedName("playlists")
    val playlists: AppleMusicResponse<AppleMusicPlaylist>? = null
)

// Authentication models
@Serializable
data class AppleMusicAuthResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("token")
    val token: String? = null,
    @SerializedName("refreshToken")
    val refreshToken: String? = null,
    @SerializedName("userId")
    val userId: String? = null,
    @SerializedName("error")
    val error: String? = null
)

@Serializable
data class AppleMusicAuthUrlResponse(
    @SerializedName("authUrl")
    val authUrl: String,
    @SerializedName("state")
    val state: String,
    @SerializedName("redirectUri")
    val redirectUri: String
)

@Serializable
data class AppleMusicRefreshTokenRequest(
    @SerializedName("refreshToken")
    val refreshToken: String
)

// Error response
@Serializable
data class AppleMusicErrorResponse(
    @SerializedName("error")
    val error: String,
    @SerializedName("details")
    val details: Map<String, Any>? = null
)