package com.upb.soundvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM track_cache ORDER BY trackName COLLATE NOCASE ASC")
    fun observeCachedTracks(): Flow<List<TrackCacheEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<TrackCacheEntity>)
    @Query("DELETE FROM track_cache")
    suspend fun clearCache()
    @Transaction
    suspend fun replaceCache(tracks: List<TrackCacheEntity>) {
        clearCache()
        insertAll(tracks)
    }
}
