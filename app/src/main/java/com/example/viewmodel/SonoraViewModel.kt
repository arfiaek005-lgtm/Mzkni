package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.audio.SoundProfile
import com.example.audio.SonoraAudioEngine
import com.example.data.MusicRepository
import com.example.data.PlaylistEntity
import com.example.data.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SonoraViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = MusicRepository(application)
  val audioEngine = SonoraAudioEngine()

  private val _songs = MutableStateFlow<List<Song>>(emptyList())
  val songs: StateFlow<List<Song>> = _songs.asStateFlow()

  private val _favorites = MutableStateFlow<List<Song>>(emptyList())
  val favorites: StateFlow<List<Song>> = _favorites.asStateFlow()

  private val _recentlyPlayed = MutableStateFlow<List<Song>>(emptyList())
  val recentlyPlayed: StateFlow<List<Song>> = _recentlyPlayed.asStateFlow()

  private val _playlists = MutableStateFlow<List<PlaylistEntity>>(emptyList())
  val playlists: StateFlow<List<PlaylistEntity>> = _playlists.asStateFlow()

  private val _currentSong = MutableStateFlow<Song?>(null)
  val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

  private val _isPlaying = MutableStateFlow(false)
  val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

  private val _playbackPosition = MutableStateFlow(0L)
  val playbackPosition: StateFlow<Long> = _playbackPosition.asStateFlow()

  private val _playbackDuration = MutableStateFlow(0L)
  val playbackDuration: StateFlow<Long> = _playbackDuration.asStateFlow()

  private val _isDarkTheme = MutableStateFlow(true)
  val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

  private val _audioOutputDevice = MutableStateFlow("Phone Speaker")
  val audioOutputDevice: StateFlow<String> = _audioOutputDevice.asStateFlow()

  private var exoPlayer: ExoPlayer? = null

  init {
    viewModelScope.launch {
      repository.allSongs.collectLatest { list ->
        _songs.value = list
        if (_currentSong.value == null && list.isNotEmpty()) {
          // prep first song metadata without auto starting
        }
      }
    }
    viewModelScope.launch {
      repository.favoriteSongs.collectLatest { _favorites.value = it }
    }
    viewModelScope.launch {
      repository.recentlyPlayed.collectLatest { _recentlyPlayed.value = it }
    }
    viewModelScope.launch {
      repository.playlists.collectLatest { _playlists.value = it }
    }

    refreshLibrary(application)
    checkAudioOutput(application)
  }

  fun setExoPlayer(player: ExoPlayer) {
    if (exoPlayer == player) return
    exoPlayer = player
    player.addListener(object : Player.Listener {
      val listenerSessionId = player.audioSessionId
      override fun onIsPlayingChanged(isPlaying: Boolean) {
        _isPlaying.value = isPlaying
        if (isPlaying) {
          audioEngine.attachAudioSession(player.audioSessionId)
        }
      }

      override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        mediaItem?.mediaId?.toLongOrNull()?.let { id ->
          val found = _songs.value.find { it.id == id }
          if (found != null) {
            _currentSong.value = found
            viewModelScope.launch {
              repository.recordPlay(found.id)
            }
          }
        }
        audioEngine.attachAudioSession(player.audioSessionId)
      }
    })
  }

  fun playSong(song: Song) {
    val player = exoPlayer ?: return
    val mediaItem = MediaItem.Builder()
      .setUri(song.dataUrl)
      .setMediaId(song.id.toString())
      .setMediaMetadata(
        MediaMetadata.Builder()
          .setTitle(song.title)
          .setArtist(song.artist)
          .setAlbumTitle(song.album)
          .build()
      )
      .build()

    player.setMediaItem(mediaItem)
    player.prepare()
    player.play()
    _currentSong.value = song
    _isPlaying.value = true
    audioEngine.attachAudioSession(player.audioSessionId)
    viewModelScope.launch {
      repository.recordPlay(song.id)
    }
  }

  fun togglePlayPause() {
    val player = exoPlayer ?: return
    if (player.isPlaying) {
      player.pause()
      _isPlaying.value = false
    } else {
      if (player.mediaItemCount == 0 && _songs.value.isNotEmpty()) {
        playSong(_songs.value.first())
      } else {
        player.play()
        _isPlaying.value = true
      }
    }
  }

  fun seekTo(positionMs: Long) {
    exoPlayer?.seekTo(positionMs)
  }

  fun skipNext() {
    val current = _currentSong.value ?: return
    val list = _songs.value
    val index = list.indexOfFirst { it.id == current.id }
    if (index != -1 && list.isNotEmpty()) {
      val nextIndex = (index + 1) % list.size
      playSong(list[nextIndex])
    }
  }

  fun skipPrevious() {
    val current = _currentSong.value ?: return
    val list = _songs.value
    val index = list.indexOfFirst { it.id == current.id }
    if (index != -1 && list.isNotEmpty()) {
      val prevIndex = if (index - 1 < 0) list.size - 1 else index - 1
      playSong(list[prevIndex])
    }
  }

  fun toggleFavorite(song: Song) {
    viewModelScope.launch {
      val newFav = !song.isFavorite
      repository.toggleFavorite(song.id, newFav)
      if (_currentSong.value?.id == song.id) {
        _currentSong.value = _currentSong.value?.copy(isFavorite = newFav)
      }
    }
  }

  fun createPlaylist(name: String) {
    viewModelScope.launch {
      repository.createPlaylist(name)
    }
  }

  fun addSongToPlaylist(playlistId: Long, songId: Long) {
    viewModelScope.launch {
      repository.addSongToPlaylist(playlistId, songId)
    }
  }

  fun toggleTheme() {
    _isDarkTheme.value = !_isDarkTheme.value
  }

  fun refreshLibrary(context: Context) {
    viewModelScope.launch {
      repository.refreshLibrary(context)
    }
  }

  private fun checkAudioOutput(context: Context) {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    if (audioManager != null) {
      val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
      for (device in devices) {
        when (device.type) {
          AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> {
            _audioOutputDevice.value = device.productName.toString().ifEmpty { "Bluetooth Headphones" }
            return
          }
          AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_USB_HEADSET -> {
            _audioOutputDevice.value = "Wired Headphones"
            return
          }
        }
      }
    }
    _audioOutputDevice.value = "Phone Speaker"
  }

  override fun onCleared() {
    super.onCleared()
    audioEngine.release()
    exoPlayer?.release()
  }
}
