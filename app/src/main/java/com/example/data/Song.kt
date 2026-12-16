package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Song(
  val id: Long,
  val title: String,
  val artist: String,
  val album: String,
  val duration: Long,
  val dataUrl: String,
  val albumArtUri: String?,
  val isFavorite: Boolean = false,
  val playCount: Int = 0,
  val lastPlayed: Long = 0L
)

@Entity(tableName = "songs")
data class SongEntity(
  @PrimaryKey val id: Long,
  val title: String,
  val artist: String,
  val album: String,
  val duration: Long,
  val dataUrl: String,
  val albumArtUri: String?,
  val isFavorite: Boolean = false,
  val playCount: Int = 0,
  val lastPlayed: Long = 0L
) {
  fun toSong() = Song(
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

@Entity(tableName = "playlists")
data class PlaylistEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSongCrossRef(
  val playlistId: Long,
  val songId: Long
)
