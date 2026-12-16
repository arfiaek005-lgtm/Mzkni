package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Song
import com.example.ui.components.GlassCard

@Composable
fun HomeScreen(
  songs: List<Song>,
  favorites: List<Song>,
  recentlyPlayed: List<Song>,
  onSongClick: (Song) -> Unit,
  onNavigateSettings: () -> Unit,
  onNavigateLibrary: () -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(vertical = 24.dp),
    verticalArrangement = Arrangement.spacedBy(24.dp)
  ) {
    // Header & Branding
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "SONORA",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 2.sp,
              color = MaterialTheme.colorScheme.primary
            )
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "A richer sound. A better experience.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }

        IconButton(
          onClick = onNavigateSettings,
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
        ) {
          Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }

    // Recently Played Section
    if (recentlyPlayed.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = "Recently Played",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(recentlyPlayed) { song ->
              GlassCard(
                modifier = Modifier
                  .width(140.dp)
                  .height(180.dp),
                cornerRadius = 16.dp,
                onClick = { onSongClick(song) }
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                  verticalArrangement = Arrangement.SpaceBetween
                ) {
                  if (!song.albumArtUri.isNullOrEmpty()) {
                    AsyncImage(
                      model = song.albumArtUri,
                      contentDescription = null,
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                    )
                  } else {
                    GlassCard(
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                      cornerRadius = 12.dp
                    ) {
                      Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                      )
                    }
                  }

                  Column {
                    Text(
                      text = song.title,
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = song.artist,
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      ),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Favorites Section
    if (favorites.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Favorites",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )
            )
            TextButton(onClick = onNavigateLibrary) {
              Text("View All")
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            favorites.take(4).forEach { song ->
              GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 12.dp,
                onClick = { onSongClick(song) }
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                  )
                  Spacer(modifier = Modifier.width(16.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = song.title,
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                      ),
                      maxLines = 1
                    )
                    Text(
                      text = song.artist,
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      ),
                      maxLines = 1
                    )
                  }
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = MaterialTheme.colorScheme.primary
                  )
                }
              }
            }
          }
        }
      }
    }

    // All Songs Quick List
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Discover Library",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          )
          TextButton(onClick = onNavigateLibrary) {
            Text("Browse All")
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          songs.take(5).forEach { song ->
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              cornerRadius = 12.dp,
              onClick = { onSongClick(song) }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                if (!song.albumArtUri.isNullOrEmpty()) {
                  AsyncImage(
                    model = song.albumArtUri,
                    contentDescription = null,
                    modifier = Modifier
                      .size(40.dp)
                      .clip(RoundedCornerShape(8.dp))
                  )
                } else {
                  GlassCard(
                    modifier = Modifier.size(40.dp),
                    cornerRadius = 8.dp
                  ) {
                    Icon(
                      imageVector = Icons.Default.MusicNote,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.align(Alignment.Center)
                    )
                  }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1
                  )
                  Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1
                  )
                }

                Icon(
                  imageVector = Icons.Default.PlayArrow,
                  contentDescription = "Play",
                  tint = MaterialTheme.colorScheme.primary
                )
              }
            }
          }
        }
      }
    }
  }
}
