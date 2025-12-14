package com.theveloper.pixelplay.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import coil.ImageLoader
import com.theveloper.pixelplay.PixelPlayApplication
import com.theveloper.pixelplay.data.database.*
import com.theveloper.pixelplay.data.preferences.UserPreferencesRepository
import com.theveloper.pixelplay.data.preferences.dataStore
import com.theveloper.pixelplay.data.media.SongMetadataEditor
import com.theveloper.pixelplay.data.auth.AppleMusicAuthManager
import com.theveloper.pixelplay.data.network.lyrics.LrcLibApiService
import com.theveloper.pixelplay.data.preferences.AppleMusicPreferences
import com.theveloper.pixelplay.data.remote.AppleMusicApiService
import com.theveloper.pixelplay.data.repository.AppleMusicRepository
import com.theveloper.pixelplay.data.repository.AppleMusicRepositoryImpl
import com.theveloper.pixelplay.data.sync.AppleMusicSyncManager
import com.theveloper.pixelplay.data.repository.LyricsRepository
import com.theveloper.pixelplay.data.repository.LyricsRepositoryImpl
import com.theveloper.pixelplay.data.repository.MusicRepository
import com.theveloper.pixelplay.data.repository.MusicRepositoryImpl
import com.theveloper.pixelplay.data.repository.TransitionRepository
import com.theveloper.pixelplay.data.repository.TransitionRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideApplication(@ApplicationContext app: Context): PixelPlayApplication {
        return app as PixelPlayApplication
    }

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.dataStore

    @Singleton
    @Provides
    fun provideJson(): Json { // Proveer Json
        return Json {
            isLenient = true
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    @Singleton
    @Provides
    fun providePixelPlayDatabase(@ApplicationContext context: Context): PixelPlayDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            PixelPlayDatabase::class.java,
            "pixelplay_database"
        ).addMigrations(
            PixelPlayDatabase.MIGRATION_3_4,
            PixelPlayDatabase.MIGRATION_4_5,
            PixelPlayDatabase.MIGRATION_6_7,
            PixelPlayDatabase.MIGRATION_9_10
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Singleton
    @Provides
    fun provideAlbumArtThemeDao(database: PixelPlayDatabase): AlbumArtThemeDao {
        return database.albumArtThemeDao()
    }

    @Singleton
    @Provides
    fun provideSearchHistoryDao(database: PixelPlayDatabase): SearchHistoryDao { // NUEVO MÉTODO
        return database.searchHistoryDao()
    }

    @Singleton
    @Provides
    fun provideMusicDao(database: PixelPlayDatabase): MusicDao { // Proveer MusicDao
        return database.musicDao()
    }

    @Singleton
    @Provides
    fun provideTransitionDao(database: PixelPlayDatabase): TransitionDao {
        return database.transitionDao()
    }

    // Apple Music DAOs
    @Singleton
    @Provides
    fun provideAppleMusicSongDao(database: PixelPlayDatabase): AppleMusicSongDao {
        return database.appleMusicSongDao()
    }

    @Singleton
    @Provides
    fun provideAppleMusicAlbumDao(database: PixelPlayDatabase): AppleMusicAlbumDao {
        return database.appleMusicAlbumDao()
    }

    @Singleton
    @Provides
    fun provideAppleMusicArtistDao(database: PixelPlayDatabase): AppleMusicArtistDao {
        return database.appleMusicArtistDao()
    }

    @Singleton
    @Provides
    fun provideAppleMusicPlaylistDao(database: PixelPlayDatabase): AppleMusicPlaylistDao {
        return database.appleMusicPlaylistDao()
    }

    @Singleton
    @Provides
    fun provideAppleMusicPlaylistSongDao(database: PixelPlayDatabase): AppleMusicPlaylistSongDao {
        return database.appleMusicPlaylistSongDao()
    }

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context
    ): ImageLoader {
        return ImageLoader.Builder(context)
            .dispatcher(Dispatchers.Default) // Use CPU-bound dispatcher for decoding
            .allowHardware(true) // Re-enable hardware bitmaps for better performance
            .build()
    }

    @Provides
    @Singleton
    fun provideLyricsRepository(
        @ApplicationContext context: Context,
        lrcLibApiService: LrcLibApiService,
        musicDao: MusicDao
    ): LyricsRepository {
        return LyricsRepositoryImpl(
            context = context,
            lrcLibApiService = lrcLibApiService,
            musicDao = musicDao
        )
    }

    @Provides
    @Singleton
    fun provideMusicRepository(
        @ApplicationContext context: Context,
        userPreferencesRepository: UserPreferencesRepository,
        searchHistoryDao: SearchHistoryDao,
        musicDao: MusicDao, // Añadir MusicDao como parámetro
        lyricsRepository: LyricsRepository
    ): MusicRepository {
        return MusicRepositoryImpl(
            context = context,
            userPreferencesRepository = userPreferencesRepository,
            searchHistoryDao = searchHistoryDao,
            musicDao = musicDao,
            lyricsRepository = lyricsRepository
        )
    }

    @Provides
    @Singleton
    fun provideTransitionRepository(
        transitionRepositoryImpl: TransitionRepositoryImpl
    ): TransitionRepository {
        return transitionRepositoryImpl
    }

    @Singleton
    @Provides
    fun provideSongMetadataEditor(@ApplicationContext context: Context, musicDao: MusicDao): SongMetadataEditor {
        return SongMetadataEditor(context, musicDao)
    }

    /**
     * Provee una instancia singleton de OkHttpClient con un interceptor de logging.
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor()
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /**
     * Provee una instancia singleton de Retrofit para la API de LRCLIB.
     */
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://lrclib.net/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Provee una instancia singleton del servicio de la API de LRCLIB.
     */
    @Provides
    @Singleton
    fun provideLrcLibApiService(retrofit: Retrofit): LrcLibApiService {
        return retrofit.create(LrcLibApiService::class.java)
    }

    /**
     * Provee una instancia singleton de AppleMusicPreferences.
     */
    @Provides
    @Singleton
    fun provideAppleMusicPreferences(@ApplicationContext context: Context): AppleMusicPreferences {
        return AppleMusicPreferences(context)
    }

    /**
     * Provee una instancia singleton de Retrofit para Apple Music API.
     */
    @Provides
    @Singleton
    fun provideAppleMusicRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(AppleMusicApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Provee una instancia singleton del servicio de la API de Apple Music.
     */
    @Provides
    @Singleton
    fun provideAppleMusicApiService(appleMusicRetrofit: Retrofit): AppleMusicApiService {
        return appleMusicRetrofit.create(AppleMusicApiService::class.java)
    }

    /**
     * Provee una instancia singleton de AppleMusicRepository.
     */
    @Provides
    @Singleton
    @Provides
    fun provideAppleMusicRepositoryImpl(apiService: AppleMusicApiService): AppleMusicRepositoryImpl {
        return AppleMusicRepositoryImpl(apiService)
    }

    @Singleton
    @Provides
    fun provideAppleMusicRepository(
        impl: AppleMusicRepositoryImpl,
        preferences: AppleMusicPreferences
    ): AppleMusicRepository {
        // Initialize repository with stored tokens
        impl.setAuthToken(preferences.getAuthTokenSync())
        impl.setRefreshToken(preferences.getRefreshTokenSync())

        return impl
    }

    /**
     * Provee una instancia singleton de AppleMusicAuthManager.
     */
    @Provides
    @Singleton
    fun provideAppleMusicAuthManager(
        repository: AppleMusicRepository,
        preferences: AppleMusicPreferences,
        @ApplicationContext context: Context
    ): AppleMusicAuthManager {
        return AppleMusicAuthManager(repository, preferences, context)
    }

    /**
     * Provee una instancia singleton de AppleMusicSyncManager.
     */
    @Provides
    @Singleton
    fun provideAppleMusicSyncManager(
        repository: AppleMusicRepository,
        songDao: AppleMusicSongDao,
        albumDao: AppleMusicAlbumDao,
        artistDao: AppleMusicArtistDao,
        playlistDao: AppleMusicPlaylistDao,
        playlistSongDao: AppleMusicPlaylistSongDao
    ): AppleMusicSyncManager {
        return AppleMusicSyncManager(
            repository, songDao, albumDao, artistDao, playlistDao, playlistSongDao
        )
    }
}