package com.theveloper.pixelplay.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.theveloper.pixelplay.data.model.AppleMusicSong
import com.theveloper.pixelplay.presentation.viewmodel.AppleMusicViewModel
import com.theveloper.pixelplay.presentation.viewmodel.PlayerViewModel
import kotlinx.coroutines.launch

// Extension function to convert database entity to API model (same as in ViewModel)
private fun com.theveloper.pixelplay.data.database.AppleMusicSongEntity.toApiModel(): AppleMusicSong {
    return AppleMusicSong(
        id = this.id,
        type = "songs",
        attributes = com.theveloper.pixelplay.data.model.AppleMusicSongAttributes(
            name = this.name,
            artistName = this.artistName,
            albumName = this.albumName,
            durationInMillis = this.durationInMillis,
            releaseDate = this.releaseDate,
            trackNumber = this.trackNumber,
            discNumber = this.discNumber,
            genreNames = this.genreNames,
            artwork = if (this.artworkUrl != null && this.artworkWidth != null && this.artworkHeight != null) {
                com.theveloper.pixelplay.data.model.AppleMusicArtwork(
                    width = this.artworkWidth,
                    height = this.artworkHeight,
                    url = this.artworkUrl,
                    bgColor = null,
                    textColor1 = null,
                    textColor2 = null,
                    textColor3 = null,
                    textColor4 = null
                )
            } else null,
            playParams = this.playParamsId?.let { com.theveloper.pixelplay.data.model.AppleMusicPlayParams(id = it, kind = "songs") },
            url = this.url
        ),
        relationships = null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppleMusicLibraryScreen(
    navController: NavController,
    playerViewModel: PlayerViewModel,
    viewModel: AppleMusicViewModel = hiltViewModel(),
    onNavigationIconClick: () -> Unit = { navController.popBackStack() }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val librarySongs by viewModel.librarySongs.collectAsState()
    val syncedSongs by viewModel.syncedSongs.collectAsState()
    val isLibraryLoading by viewModel.isLibraryLoading.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val error by viewModel.error.collectAsState()

    // Load library on first composition
    LaunchedEffect(Unit) {
        if (isAuthenticated && librarySongs.isEmpty()) {
            viewModel.loadLibrary()
        }
    }

    // Redirect to login if not authenticated
    LaunchedEffect(isAuthenticated) {
        if (!isAuthenticated) {
            navController.navigate("apple_music_login") {
                popUpTo("apple_music_library") { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apple Music Library") },
                navigationIcon = {
                    IconButton(onClick = onNavigationIconClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                !isAuthenticated -> {
                    // Should not reach here due to redirect, but just in case
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Please sign in to Apple Music first",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                isLibraryLoading && librarySongs.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                librarySongs.isEmpty() && !isLibraryLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No songs in your Apple Music library",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = { viewModel.loadLibrary(forceRefresh = true) }) {
                            Text("Refresh Library")
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Column {
                                Text(
                                    text = "${syncedSongs.size} synced songs",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )

                                if (isSyncing) {
                                    Row(
                                        modifier = Modifier.padding(top = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Syncing...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else if (syncedSongs.isNotEmpty()) {
                                    Text(
                                        text = "Last synced: ${java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(syncedSongs.first().lastSynced))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }

                        // Show synced songs if available, otherwise show remote songs
                        val songsToDisplay = if (syncedSongs.isNotEmpty()) {
                            syncedSongs.map { it.toApiModel() }
                        } else {
                            librarySongs
                        }

                        items(songsToDisplay, key = { it.id }) { song ->
                            AppleMusicSongItem(
                                song = song,
                                onClick = {
                                    viewModel.playAppleMusicSong(song, playerViewModel)
                                }
                            )
                        }

                        if (isLibraryLoading && songsToDisplay.isNotEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }

            // Error message
            error?.let { errorMessage ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Text(text = errorMessage)
                }
            }
        }
    }
}

@Composable
private fun AppleMusicSongItem(
    song: AppleMusicSong,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album artwork
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray),
                contentAlignment = Alignment.Center
            ) {
                song.attributes.artwork?.let { artwork ->
                    AsyncImage(
                        model = artwork.getArtworkUrl(48, 48),
                        contentDescription = "Album artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } ?: run {
                    Text(
                        text = "",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFC3C44)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Song info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = song.attributes.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = song.attributes.artistName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                song.attributes.albumName?.let { albumName ->
                    Text(
                        text = albumName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Play button
            IconButton(onClick = onClick) {
                Icon(
                    imageVector = Icons.Outlined.PlayArrow,
                    contentDescription = "Play",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}