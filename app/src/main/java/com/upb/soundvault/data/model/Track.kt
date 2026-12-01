package com.upb.soundvault.data.model

data class Track(
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val collectionName: String?,
    val artworkUrl100: String?,
    val previewUrl: String?,
    val primaryGenreName: String?
)
data class SearchResponse(val resultCount: Int, val results: List<Track>)
