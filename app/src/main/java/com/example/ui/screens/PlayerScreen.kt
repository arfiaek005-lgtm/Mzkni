package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun PlayerScreen(
  currentSong: Song?,
  isPlaying: Boolean,
  playbackPosition: Long,
  playbackDuration: Long,
  audioOutputDevice: String,
  onPlayPauseClick: () -> Unit,
  onNextClick: () -> Unit,
  onPreviousClick: () -> Unit,
  onSeek: (Long) -> Unit,
  onFavoriteClick: () -> Unit
) {
  if (currentSong == null) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "No track currently playing",
        style = MaterialTheme.typography.bodyLarge.copy(
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      )
    }
    return
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    // Top Bar
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "NOW PLAYING",
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 2.sp,
          color = MaterialTheme.colorScheme.primary
        )
      )
      Spacer(modifier = Modifier.height(4.dp))
      GlassCard(
        cornerRadius = 16.dp
      ) {
        Text(
          text = "Output: $audioOutputDevice",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          ),
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
      }
    }

    // Large Album Artwork
    GlassCard(
      modifier = Modifier
        .size(280.dp)
        .padding(8.dp),
      cornerRadius = 32.dp
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        if (!currentSong.albumArtUri.isNullOrEmpty()) {
          AsyncImage(
            model = currentSong.albumArtUri,
            contentDescription = "Album Art",
            modifier = Modifier.fillMaxSize()
          )
        } else {
          Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .size(96.dp)
              .align(Alignment.Center)
          )
        }
      }
    }

    // Song Title & Artist + Favorite
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = currentSong.title,
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = currentSong.artist,
          style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      IconButton(
        onClick = onFavoriteClick,
        modifier = Modifier.size(48.dp)
      ) {
        Icon(
          imageVector = if (currentSong.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
          contentDescription = "Favorite",
          tint = if (currentSong.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Progress Bar & Durations
    Column(modifier = Modifier.fillMaxWidth()) {
      val sliderPosition = if (playbackDuration > 0) playbackPosition.toFloat() else 0f
      val sliderMax = if (playbackDuration > 0) playbackDuration.toFloat() else 1f

      Slider(
        value = sliderPosition,
        onValueChange = { onSeek(it.toLong()) },
        valueRange = 0f..sliderMax,
        colors = SliderDefaults.colors(
          thumbColor = MaterialTheme.colorScheme.primary,
          activeTrackColor = MaterialTheme.colorScheme.primary
        )
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = formatTime(playbackPosition),
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )
        Text(
          text = formatTime(playbackDuration),
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )
      }
    }

    // Playback Controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = onPreviousClick, modifier = Modifier.size(56.dp)) {
        Icon(
          imageVector = Icons.Default.SkipPrevious,
          contentDescription = "Previous",
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(32.dp)
        )
      }

      GlassCard(
        modifier = Modifier.size(72.dp),
        cornerRadius = 36.dp,
        onClick = onPlayPauseClick
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (isPlaying) "Pause" else "Play",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier
            .size(36.dp)
            .align(Alignment.Center)
        )
      }

      IconButton(onClick = onNextClick, modifier = Modifier.size(56.dp)) {
        Icon(
          imageVector = Icons.Default.SkipNext,
          contentDescription = "Next",
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(32.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

private fun formatTime(ms: Long): String {
  val totalSeconds = ms / 1000
  val minutes = totalSeconds / 60
  val seconds = totalSeconds % 60
  return String.format("%d:%02d", minutes, seconds)
}
