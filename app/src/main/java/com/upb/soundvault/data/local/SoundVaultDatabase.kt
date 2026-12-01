package com.upb.soundvault.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TrackCacheEntity::class, FavoriteTrackEntity::class], version = 2, exportSchema = false)
abstract class SoundVaultDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun favoriteTrackDao(): FavoriteTrackDao

    companion object {
        @Volatile private var instance: SoundVaultDatabase? = null
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS track_cache (trackId INTEGER NOT NULL PRIMARY KEY, trackName TEXT NOT NULL, artistName TEXT NOT NULL, collectionName TEXT, artworkUrl100 TEXT, previewUrl TEXT, primaryGenreName TEXT)")
            }
        }
        fun getInstance(context: Context): SoundVaultDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, SoundVaultDatabase::class.java, "soundvault.db")
                    .addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
