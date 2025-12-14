package com.theveloper.pixelplay.data.remote

import com.theveloper.pixelplay.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface AppleMusicApiService {

    // Authentication endpoints
    @GET("auth/apple-music")
    suspend fun getAuthUrl(): Response<AppleMusicAuthUrlResponse>

    @POST("auth/callback")
    suspend fun authenticate(@Body request: Map<String, String>): Response<AppleMusicAuthResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: AppleMusicRefreshTokenRequest): Response<AppleMusicAuthResponse>

    // Library endpoints
    @GET("api/library")
    suspend fun getLibrary(
        @Header("Authorization") authToken: String,
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): Response<AppleMusicResponse<AppleMusicSong>>

    // Playlist endpoints
    @GET("api/playlists")
    suspend fun getPlaylists(
        @Header("Authorization") authToken: String,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): Response<AppleMusicResponse<AppleMusicPlaylist>>

    @POST("api/playlists")
    suspend fun createPlaylist(
        @Header("Authorization") authToken: String,
        @Body playlist: Map<String, String>
    ): Response<AppleMusicResponse<AppleMusicPlaylist>>

    // Search endpoints
    @GET("api/search")
    suspend fun search(
        @Header("Authorization") authToken: String,
        @Query("term") term: String,
        @Query("types") types: String = "songs,albums,artists,playlists",
        @Query("limit") limit: Int = 25
    ): Response<AppleMusicSearchResponse>

    // Library management
    @POST("api/library/songs")
    suspend fun addToLibrary(
        @Header("Authorization") authToken: String,
        @Body song: Map<String, String>
    ): Response<AppleMusicResponse<AppleMusicSong>>

    // Recently played
    @GET("api/recently-played")
    suspend fun getRecentlyPlayed(
        @Header("Authorization") authToken: String,
        @Query("limit") limit: Int = 10
    ): Response<AppleMusicResponse<AppleMusicSong>>

    companion object {
        const val BASE_URL = "http://10.0.2.2:3001/" // Android emulator localhost
        // For physical device, use your computer's IP: "http://192.168.1.xxx:3001/"
    }
}