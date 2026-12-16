package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

@Composable
fun MiniPlayer(
  currentSong: Song?,
  isPlaying: Boolean,
  onPlayPauseClick: () -> Unit,
  onNextClick: () -> Unit,
  onClick: () -> Unit
) {
  if (currentSong == null) return

  GlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .clickable(onClick = onClick),
    cornerRadius = 16.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (!currentSong.albumArtUri.isNullOrEmpty()) {
        AsyncImage(
          model = currentSong.albumArtUri,
          contentDescription = "Album art",
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
        )
      } else {
        GlassCard(
          modifier = Modifier.size(48.dp),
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

      Spacer(modifier = Modifier.width(12.dp))

      androidx.compose.foundation.layout.Column(
        modifier = Modifier.weight(1f)
      ) {
        Text(
          text = currentSong.title,
          style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = currentSong.artist,
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      IconButton(onClick = onPlayPauseClick, modifier = Modifier.size(48.dp)) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (isPlaying) "Pause" else "Play",
          tint = MaterialTheme.colorScheme.primary
        )
      }

      IconButton(onClick = onNextClick, modifier = Modifier.size(48.dp)) {
        Icon(
          imageVector = Icons.Default.SkipNext,
          contentDescription = "Next",
          tint = MaterialTheme.colorScheme.onSurface
        )
      }
    }
  }
}
