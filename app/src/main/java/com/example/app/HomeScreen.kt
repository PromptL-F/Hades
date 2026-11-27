package com.ludwin.lumen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ludwin.lumen.data.MusicRepository
import com.ludwin.lumen.ui.theme.AuroraBrush
import com.ludwin.lumen.ui.theme.GlowPink
import com.ludwin.lumen.ui.theme.GlowViolet
import com.ludwin.lumen.ui.theme.LumenBackground
import com.ludwin.lumen.ui.theme.LumenBackgroundGlow
import com.ludwin.lumen.ui.theme.glass
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    songs: List<Song>,
    repository: MusicRepository,
    player: MusicPlayer,
    favoriteIds: Set<Long>,
    onToggleFavorite: (Long) -> Unit,
    onOpenPlaylist: (Long) -> Unit
) {
    val scope = rememberCoroutineScope()
    val playlists by repository.getAllPlaylists().collectAsState(initial = emptyList())
    val userPlaylists = playlists.filter { !it.isFavorites && !it.isLibrary }
    val library = playlists.firstOrNull { it.isLibrary }
    var showCreateDialog by remember { mutableStateOf(false) }
    val featured = songs.take(8)
    val favorites = songs.filter { it.id in favoriteIds }.take(8)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(LumenBackgroundGlow, LumenBackground, LumenBackground)
                )
            ),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            HeaderBlock(
                onCreate = { showCreateDialog = true },
                onOpenLibrary = { library?.id?.let(onOpenPlaylist) }
            )
        }

        item {
            Text(
                text = "Tu espacio",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
            QuickActions(
                onLibrary = { library?.id?.let(onOpenPlaylist) },
                onFavorites = { player.playQueue(favorites) },
                onShuffle = { player.playQueue(songs.shuffled()) }
            )
        }

        if (featured.isNotEmpty()) {
            item {
                SectionTitle("Escuchado para ti", "Una selección rápida de tu biblioteca")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featured, key = { it.id }) { song ->
                        FeaturedSongCard(song = song, onClick = { player.playSong(song, songs) })
                    }
                }
            }
        }

        item {
            SectionTitle("Tus playlists", "Colecciones para cada momento")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LibraryCard(onClick = { library?.id?.let(onOpenPlaylist) })
                }
                items(userPlaylists, key = { it.id }) { playlist ->
                    PlaylistCard(
                        playlistId = playlist.id,
                        title = playlist.name,
                        songs = songs,
                        repository = repository,
                        onClick = { onOpenPlaylist(playlist.id) }
                    )
                }
                item {
                    CreateCard(onClick = { showCreateDialog = true })
                }
            }
        }

        if (favorites.isNotEmpty()) {
            item {
                SectionTitle("Tus favoritos", "Lo que has guardado últimamente")
                favorites.forEach { song ->
                    CompactSongRow(
                        song = song,
                        isFavorite = true,
                        onClick = { player.playSong(song, favorites) },
                        onFavorite = { onToggleFavorite(song.id) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Crear una playlist") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la colección") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) scope.launch { repository.createPlaylist(name.trim()) }
                    showCreateDialog = false
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun HeaderBlock(onCreate: () -> Unit, onOpenLibrary: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        GlowViolet.copy(alpha = 0.40f),
                        GlowPink.copy(alpha = 0.18f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .glass(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text("Lumen", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Text("Hola, Ludwin F.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onCreate) {
                Icon(Icons.Filled.Add, contentDescription = "Crear playlist")
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Tu música, a tu ritmo.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
        Text(
            "Una biblioteca limpia para encontrar algo que escuchar en segundos.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
        Button(
            onClick = onOpenLibrary,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Icon(Icons.Filled.LibraryMusic, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Abrir biblioteca")
        }
    }
}

@Composable
private fun QuickActions(onLibrary: () -> Unit, onFavorites: () -> Unit, onShuffle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionPill("Biblioteca", Icons.Filled.LibraryMusic, onLibrary, Modifier.weight(1f))
        ActionPill("Favoritos", Icons.Filled.Favorite, onFavorites, Modifier.weight(1f))
        ActionPill("Aleatorio", Icons.Filled.Shuffle, onShuffle, Modifier.weight(1f))
    }
}

@Composable
private fun ActionPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .glass(16.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FeaturedSongCard(song: Song, onClick: () -> Unit) {
    Column(modifier = Modifier.width(148.dp).clickable(onClick = onClick)) {
        SongArtwork(song, modifier = Modifier.fillMaxWidth().aspectRatio(1f), fixedSize = false)
        Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
        Text(song.artist.ifBlank { "Artista desconocido" }, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PlaylistCard(playlistId: Long, title: String, songs: List<Song>, repository: MusicRepository, onClick: () -> Unit) {
    val ids by repository.getSongIdsForPlaylist(playlistId).collectAsState(initial = emptyList())
    val coverSongs = ids.mapNotNull { id -> songs.firstOrNull { it.id == id } }.take(4)
    Column(modifier = Modifier.width(148.dp).clickable(onClick = onClick)) {
        CoverMosaic(coverSongs)
        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
        Text("Playlist", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LibraryCard(onClick: () -> Unit) {
    Column(modifier = Modifier.width(148.dp).clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(AuroraBrush)
                .glass(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.LibraryMusic, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
        }
        Text("Toda la música", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
        Text("Biblioteca", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CreateCard(onClick: () -> Unit) {
    Column(modifier = Modifier.width(148.dp).clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .glass(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Crear playlist", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        }
        Text("Nueva playlist", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
        Text("Crear", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CoverMosaic(songs: List<Song>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(LumenBackgroundGlow)
    ) {
        Row(Modifier.weight(1f)) {
            CoverCell(songs.getOrNull(0), Modifier.weight(1f))
            CoverCell(songs.getOrNull(1), Modifier.weight(1f))
        }
        Row(Modifier.weight(1f)) {
            CoverCell(songs.getOrNull(2), Modifier.weight(1f))
            CoverCell(songs.getOrNull(3), Modifier.weight(1f))
        }
    }
}

@Composable
private fun CoverCell(song: Song?, modifier: Modifier) {
    Box(modifier = modifier.padding(1.dp), contentAlignment = Alignment.Center) {
        if (song != null) SongArtwork(song, Modifier.fillMaxSize(), fixedSize = false)
        else Icon(Icons.Filled.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    }
}

@Composable
private fun CompactSongRow(song: Song, isFavorite: Boolean, onClick: () -> Unit, onFavorite: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SongArtwork(song, Modifier.size(52.dp), fixedSize = false)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
            Text(song.metadataLineOrNull() ?: "Sin metadatos", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onFavorite) {
            Icon(Icons.Filled.Favorite, contentDescription = "Quitar de favoritos", tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onClick) {
            Icon(Icons.Filled.PlayArrow, contentDescription = "Reproducir", tint = MaterialTheme.colorScheme.primary)
        }
    }
}
