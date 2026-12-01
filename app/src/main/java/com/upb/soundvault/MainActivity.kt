package com.upb.soundvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.upb.soundvault.data.model.Track
import com.upb.soundvault.ui.MusicUiState
import com.upb.soundvault.ui.MusicViewModel

private val Ink = Color(0xFF17151F)
private val Violet = Color(0xFF8B5CF6)
private val SurfaceDark = Color(0xFF242130)

class MainActivity : ComponentActivity() {
    private val viewModel: MusicViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Violet, background = Ink, surface = SurfaceDark)) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                SoundVaultScreen(state, viewModel::updateQuery, viewModel::search, viewModel::toggleFavorite, viewModel::removeFavorite, viewModel::showFavorites)
            }
        }
    }
}

@Composable
fun SoundVaultScreen(state: MusicUiState, onQueryChange: (String) -> Unit, onSearch: () -> Unit, onToggleFavorite: (Track) -> Unit, onRemoveFavorite: (Track) -> Unit, onShowFavorites: (Boolean) -> Unit) {
    val displayed = if (state.showingFavorites) state.favorites else state.tracks
    Column(Modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(28.dp))
        Text("SOUNDVAULT", color = Violet, fontWeight = FontWeight.Bold)
        Text(if (state.showingFavorites) "Tu colección." else "Encuentra tu sonido.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = state.query, onValueChange = onQueryChange, modifier = Modifier.weight(1f), singleLine = true, label = { Text("Canción o artista") })
            Button(onClick = onSearch, modifier = Modifier.align(Alignment.CenterVertically)) { Text("Buscar") }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !state.showingFavorites, onClick = { onShowFavorites(false) }, label = { Text("Descubrir") })
            FilterChip(selected = state.showingFavorites, onClick = { onShowFavorites(true) }, label = { Text("Favoritos (${state.favorites.size})") })
        }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Violet)
        state.error?.let { Text(it, color = Color(0xFFFFB4AB), modifier = Modifier.padding(vertical = 8.dp)) }
        if (displayed.isEmpty() && !state.loading) {
            Text(if (state.showingFavorites) "Todavía no guardaste canciones." else "Busca algo para llenar tu biblioteca.", color = Color.LightGray, modifier = Modifier.padding(top = 32.dp))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
                items(displayed, key = { it.trackId }) { track ->
                    TrackRow(track, track.trackId in state.favoriteIds, state.showingFavorites) {
                        if (state.showingFavorites) onRemoveFavorite(track) else onToggleFavorite(track)
                    }
                }
            }
        }
    }
}

@Composable
fun TrackRow(track: Track, favorite: Boolean, showingFavorites: Boolean, onFavorite: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(SurfaceDark).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(model = track.artworkUrl100, contentDescription = "Portada de ${track.collectionName ?: track.trackName}", modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(track.trackName, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 2)
            Text(track.artistName, color = Color.LightGray, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            track.collectionName?.let { Text(it, color = Color.Gray, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
        }
        IconButton(onClick = onFavorite) {
            Text(if (favorite || showingFavorites) "♥" else "♡", color = if (favorite || showingFavorites) Color(0xFFFF6B91) else Color.LightGray, style = MaterialTheme.typography.headlineSmall)
        }
    }
}
