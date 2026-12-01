package com.upb.soundvault.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteTrackDao {
    @Query("SELECT * FROM favorite_tracks ORDER BY savedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteTrackEntity>>
    @Query("SELECT trackId FROM favorite_tracks")
    fun observeFavoriteIds(): Flow<List<Long>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(track: FavoriteTrackEntity)
    @Query("DELETE FROM favorite_tracks WHERE trackId = :id")
    suspend fun deleteById(id: Long)
}
