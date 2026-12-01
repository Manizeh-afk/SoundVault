package com.upb.soundvault.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.soundvault.data.MusicRepository
import com.upb.soundvault.data.local.SoundVaultDatabase
import com.upb.soundvault.data.model.Track
import com.upb.soundvault.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MusicUiState(
    val tracks: List<Track> = emptyList(),
    val favorites: List<Track> = emptyList(),
    val favoriteIds: Set<Long> = emptySet(),
    val loading: Boolean = false,
    val error: String? = null,
    val showingFavorites: Boolean = false,
    val query: String = ""
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val database = SoundVaultDatabase.getInstance(application)
    private val repository = MusicRepository(database.trackDao(), database.favoriteTrackDao(), RetrofitClient.api)
    private val screenState = MutableStateFlow(MusicUiState())

    val uiState = combine(screenState, repository.observeTracks(), repository.observeFavorites(), repository.observeFavoriteIds()) { state, tracks, favorites, ids ->
        state.copy(tracks = tracks, favorites = favorites, favoriteIds = ids)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MusicUiState())

    fun updateQuery(value: String) { screenState.update { it.copy(query = value, error = null) } }
    fun search() {
        val term = screenState.value.query.trim()
        if (term.isBlank()) {
            screenState.update { it.copy(error = "Escribe una canción o artista para buscar.") }
            return
        }
        viewModelScope.launch {
            screenState.update { it.copy(loading = true, error = null, showingFavorites = false) }
            repository.search(term).onFailure {
                screenState.update { it.copy(loading = false, error = "No se pudo conectar. Se conserva la última búsqueda guardada.") }
            }.onSuccess { screenState.update { it.copy(loading = false) } }
        }
    }
    fun toggleFavorite(track: Track) {
        viewModelScope.launch { repository.toggleFavorite(track, track.trackId in uiState.value.favoriteIds) }
    }
    fun removeFavorite(track: Track) { viewModelScope.launch { repository.removeFavorite(track.trackId) } }
    fun showFavorites(show: Boolean) { screenState.update { it.copy(showingFavorites = show) } }
}
