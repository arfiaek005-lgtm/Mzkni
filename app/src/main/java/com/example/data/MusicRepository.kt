package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MusicRepository(context: Context) {
  private val database = SonoraDatabase.getDatabase(context)
  private val songDao = database.songDao()
  private val playlistDao = database.playlistDao()

  val allSongs: Flow<List<Song>> = songDao.getAllSongs().map { entities ->
    if (entities.isEmpty()) {
      val initial = MusicScanner.getSampleSongs()
      // insert sample entities
      // We can also trigger refresh later
      initial.map { it.toSongEntity() }
    }
    entities.map { it.toSong() }
  }

  val favoriteSongs: Flow<List<Song>> = songDao.getFavoriteSongs().map { entities ->
    entities.map { it.toSong() }
  }

  val recentlyPlayed: Flow<List<Song>> = songDao.getRecentlyPlayed().map { entities ->
    entities.map { it.toSong() }
  }

  val playlists: Flow<List<PlaylistEntity>> = playlistDao.getAllPlaylists()

  suspend fun refreshLibrary(context: Context) {
    withContext(Dispatchers.IO) {
      val scanned = MusicScanner.scanDeviceSongs(context)
      val entities = scanned.map { it.toSongEntity() }
      songDao.insertSongs(entities)
    }
  }

  suspend fun toggleFavorite(songId: Long, isFavorite: Boolean) {
    withContext(Dispatchers.IO) {
      songDao.setFavorite(songId, isFavorite)
    }
  }

  suspend fun recordPlay(songId: Long) {
    withContext(Dispatchers.IO) {
      songDao.recordPlay(songId)
    }
  }

  suspend fun createPlaylist(name: String): Long {
    return withContext(Dispatchers.IO) {
      playlistDao.insertPlaylist(PlaylistEntity(name = name))
    }
  }

  suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
    withContext(Dispatchers.IO) {
      playlistDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId, songId))
    }
  }

  fun getSongsForPlaylist(playlistId: Long): Flow<List<Song>> {
    return playlistDao.getSongsForPlaylist(playlistId).map { entities ->
      entities.map { it.toSong() }
    }
  }

  private fun Song.toSongEntity() = SongEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    duration = duration,
    dataUrl = dataUrl,
    albumArtUri = albumArtUri,
    isFavorite = isFavorite,
    playCount = playCount,
    lastPlayed = lastPlayed
  )
}
