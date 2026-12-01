package com.upb.soundvault.data

import com.upb.soundvault.data.local.FavoriteTrackEntity
import com.upb.soundvault.data.local.TrackCacheEntity
import com.upb.soundvault.data.model.Track

fun Track.toCacheEntity() = TrackCacheEntity(trackId, trackName, artistName, collectionName, artworkUrl100, previewUrl, primaryGenreName)
fun TrackCacheEntity.toTrack() = Track(trackId, trackName, artistName, collectionName, artworkUrl100, previewUrl, primaryGenreName)
fun Track.toFavoriteEntity() = FavoriteTrackEntity(trackId, trackName, artistName, collectionName, artworkUrl100, previewUrl, primaryGenreName)
fun FavoriteTrackEntity.toTrack() = Track(trackId, trackName, artistName, collectionName, artworkUrl100, previewUrl, primaryGenreName)
