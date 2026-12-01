package com.upb.soundvault.data

import com.upb.soundvault.data.local.FavoriteTrackDao
import com.upb.soundvault.data.local.TrackDao
import com.upb.soundvault.data.model.Track
import com.upb.soundvault.data.remote.MusicApiService
import kotlinx.coroutines.flow.map

class MusicRepository(private val trackDao: TrackDao, private val favoriteDao: FavoriteTrackDao, private val api: MusicApiService) {
    fun observeTracks() = trackDao.observeCachedTracks().map { rows -> rows.map { it.toTrack() } }
    fun observeFavorites() = favoriteDao.observeFavorites().map { rows -> rows.map { it.toTrack() } }
    fun observeFavoriteIds() = favoriteDao.observeFavoriteIds().map { it.toSet() }

    suspend fun search(term: String): Result<Int> = runCatching {
        val tracks = api.searchSongs(term.trim()).results
        trackDao.replaceCache(tracks.map { it.toCacheEntity() })
        tracks.size
    }

    suspend fun toggleFavorite(track: Track, isFavorite: Boolean) {
        if (isFavorite) favoriteDao.deleteById(track.trackId)
        else favoriteDao.insert(track.toFavoriteEntity())
    }
    suspend fun removeFavorite(id: Long) = favoriteDao.deleteById(id)
}
