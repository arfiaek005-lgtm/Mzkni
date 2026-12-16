package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundProfile
import com.example.audio.SonoraAudioEngine
import com.example.ui.components.GlassCard

@Composable
fun SoundScreen(audioEngine: SonoraAudioEngine) {
  val isBoostEnabled by audioEngine.isBoostEnabled.collectAsState()
  val boostLevel by audioEngine.boostLevel.collectAsState()
  val currentProfile by audioEngine.currentProfile.collectAsState()
  val bassLevel by audioEngine.bassLevel.collectAsState()
  val midLevel by audioEngine.midLevel.collectAsState()
  val trebleLevel by audioEngine.trebleLevel.collectAsState()

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(vertical = 24.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    item {
      Column {
        Text(
          text = "SONORA AUDIO ENGINE",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Intelligent Loudness Enhancement & DSP Equalizer",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )
      }
    }

    // Sonora Boost Section
    item {
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Sonora Boost",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              )
              Text(
                text = "Dynamic loudness enhancement",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              )
            }
            Switch(
              checked = isBoostEnabled,
              onCheckedChange = { audioEngine.setBoostEnabled(it) }
            )
          }

          if (isBoostEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(text = "Gain Level", style = MaterialTheme.typography.bodySmall)
                Text(text = "${boostLevel.toInt()}%", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
              }
              Slider(
                value = boostLevel,
                onValueChange = { audioEngine.setBoostLevel(it) },
                valueRange = 0f..100f
              )
            }
          }
        }
      }
    }

    // Sound Profiles
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Acoustic Profiles",
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SoundProfile.values().take(3).forEach { profile ->
            val isSelected = currentProfile == profile
            Button(
              onClick = { audioEngine.setSoundProfile(profile) },
              modifier = Modifier.weight(1f),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
              ),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(profile.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), maxLines = 1)
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SoundProfile.values().drop(3).forEach { profile ->
            val isSelected = currentProfile == profile
            Button(
              onClick = { audioEngine.setSoundProfile(profile) },
              modifier = Modifier.weight(1f),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
              ),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(profile.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), maxLines = 1)
            }
          }
        }
      }
    }

    // Equalizer Band Sliders
    item {
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Text(
            text = "Equalizer Bands",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          )

          // Bass
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Bass", style = MaterialTheme.typography.bodySmall)
              Text(sprintf("%.1f dB", bassLevel), style = MaterialTheme.typography.bodySmall)
            }
            Slider(
              value = bassLevel,
              onValueChange = { audioEngine.setCustomBandLevels(it, midLevel, trebleLevel) },
              valueRange = -15f..15f
            )
          }

          // Midrange
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Midrange", style = MaterialTheme.typography.bodySmall)
              Text(sprintf("%.1f dB", midLevel), style = MaterialTheme.typography.bodySmall)
            }
            Slider(
              value = midLevel,
              onValueChange = { audioEngine.setCustomBandLevels(bassLevel, it, trebleLevel) },
              valueRange = -15f..15f
            )
          }

          // Treble
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Treble", style = MaterialTheme.typography.bodySmall)
              Text(sprintf("%.1f dB", trebleLevel), style = MaterialTheme.typography.bodySmall)
            }
            Slider(
              value = trebleLevel,
              onValueChange = { audioEngine.setCustomBandLevels(bassLevel, midLevel, it) },
              valueRange = -15f..15f
            )
          }
        }
      }
    }
  }
}

private fun sprintf(format: String, vararg args: Any?): String {
  return String.format(format, *args)
}
