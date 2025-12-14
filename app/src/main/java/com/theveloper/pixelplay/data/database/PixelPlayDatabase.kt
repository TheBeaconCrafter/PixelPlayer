package com.theveloper.pixelplay.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        AlbumArtThemeEntity::class,
        SearchHistoryEntity::class,
        SongEntity::class,
        AlbumEntity::class,
        ArtistEntity::class,
        TransitionRuleEntity::class,
        AppleMusicSongEntity::class,
        AppleMusicAlbumEntity::class,
        AppleMusicArtistEntity::class,
        AppleMusicPlaylistEntity::class,
        AppleMusicPlaylistSongEntity::class
    ],
    version = 10, // Added Apple Music entities
    exportSchema = false
)
@TypeConverters(AppleMusicConverters::class)
abstract class PixelPlayDatabase : RoomDatabase() {
    abstract fun albumArtThemeDao(): AlbumArtThemeDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun musicDao(): MusicDao // Added MusicDao
    abstract fun transitionDao(): TransitionDao

    // Apple Music DAOs
    abstract fun appleMusicSongDao(): AppleMusicSongDao
    abstract fun appleMusicAlbumDao(): AppleMusicAlbumDao
    abstract fun appleMusicArtistDao(): AppleMusicArtistDao
    abstract fun appleMusicPlaylistDao(): AppleMusicPlaylistDao
    abstract fun appleMusicPlaylistSongDao(): AppleMusicPlaylistSongDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN parent_directory_path TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN lyrics TEXT")
            }
        }

//        val MIGRATION_6_7 = object : Migration(6, 7) {
//            override fun migrate(db: SupportSQLiteDatabase) {
//                db.execSQL("ALTER TABLE songs ADD COLUMN date_added INTEGER NOT NULL DEFAULT 0")
//            }
//        }
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN mime_type TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN bitrate INTEGER")
                db.execSQL("ALTER TABLE songs ADD COLUMN sample_rate INTEGER")
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Migration for adding Apple Music entities
                // No schema changes needed for existing tables
            }
        }
    }
}