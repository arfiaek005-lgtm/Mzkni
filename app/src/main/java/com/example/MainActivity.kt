package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.media3.exoplayer.ExoPlayer
import com.example.ui.components.BottomNavBar
import com.example.ui.components.MiniPlayer
import com.example.ui.components.Screen
import com.example.ui.screens.*
import com.example.ui.theme.SonoraTheme
import com.example.viewmodel.SonoraViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  private val viewModel: SonoraViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val exoPlayer = ExoPlayer.Builder(this).build()
    viewModel.setExoPlayer(exoPlayer)

    setContent {
      val isDarkTheme by viewModel.isDarkTheme.collectAsState()
      val currentSong by viewModel.currentSong.collectAsState()
      val isPlaying by viewModel.isPlaying.collectAsState()
      val songs by viewModel.songs.collectAsState()
      val favorites by viewModel.favorites.collectAsState()
      val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
      val audioOutputDevice by viewModel.audioOutputDevice.collectAsState()

      var currentRoute by remember { mutableStateOf<String>(Screen.Home.route) }
      var showSettings by remember { mutableStateOf(false) }

      var playbackPosition by remember { mutableStateOf(0L) }
      var playbackDuration by remember { mutableStateOf(0L) }

      val context = LocalContext.current

      // Permission launcher
      val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
      ) { isGranted ->
        if (isGranted) {
          viewModel.refreshLibrary(context)
        }
      }

      LaunchedEffect(Unit) {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          Manifest.permission.READ_MEDIA_AUDIO
        } else {
          Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
          permissionLauncher.launch(permission)
        }
      }

      // Track playback position
      LaunchedEffect(isPlaying) {
        while (isPlaying) {
          playbackPosition = exoPlayer.currentPosition
          playbackDuration = exoPlayer.duration.coerceAtLeast(0L)
          delay(500L)
        }
      }

      SonoraTheme(darkTheme = isDarkTheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          if (showSettings) {
            SettingsScreen(
              isDarkTheme = isDarkTheme,
              onToggleTheme = { viewModel.toggleTheme() },
              onRefreshLibrary = { viewModel.refreshLibrary(context) },
              onBackClick = { showSettings = false }
            )
          } else {
            Scaffold(
              bottomBar = {
                Column {
                  MiniPlayer(
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.skipNext() },
                    onClick = { currentRoute = Screen.Player.route }
                  )
                  BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { currentRoute = it }
                  )
                }
              },
              containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
              Box(modifier = Modifier.padding(innerPadding)) {
                when (currentRoute) {
                  Screen.Home.route -> HomeScreen(
                    songs = songs,
                    favorites = favorites,
                    recentlyPlayed = recentlyPlayed,
                    onSongClick = { song ->
                      viewModel.playSong(song)
                    },
                    onNavigateSettings = { showSettings = true },
                    onNavigateLibrary = { currentRoute = Screen.Library.route }
                  )
                  Screen.Library.route -> LibraryScreen(
                    songs = songs,
                    favorites = favorites,
                    onSongClick = { song ->
                      viewModel.playSong(song)
                    },
                    onFavoriteClick = { song ->
                      viewModel.toggleFavorite(song)
                    },
                    onRefreshLibrary = { viewModel.refreshLibrary(context) }
                  )
                  Screen.Player.route -> PlayerScreen(
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    playbackPosition = playbackPosition,
                    playbackDuration = playbackDuration,
                    audioOutputDevice = audioOutputDevice,
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onNextClick = { viewModel.skipNext() },
                    onPreviousClick = { viewModel.skipPrevious() },
                    onSeek = { pos ->
                      exoPlayer.seekTo(pos)
                      playbackPosition = pos
                    },
                    onFavoriteClick = {
                      currentSong?.let { viewModel.toggleFavorite(it) }
                    }
                  )
                  Screen.Sound.route -> SoundScreen(
                    audioEngine = viewModel.audioEngine
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
  }
}
