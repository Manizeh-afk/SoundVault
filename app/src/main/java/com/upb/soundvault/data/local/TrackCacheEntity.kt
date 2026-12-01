package com.upb.soundvault.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "track_cache")
data class TrackCacheEntity(
    @PrimaryKey val trackId: Long,
    val trackName: String,
    val artistName: String,
    val collectionName: String?,
    val artworkUrl100: String?,
    val previewUrl: String?,
    val primaryGenreName: String?
)
