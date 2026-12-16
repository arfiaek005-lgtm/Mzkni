package com.example.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import android.util.Log

object MusicScanner {
  fun scanDeviceSongs(context: Context): List<Song> {
    val songs = mutableListOf<Song>()
    val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
      MediaStore.Audio.Media._ID,
      MediaStore.Audio.Media.TITLE,
      MediaStore.Audio.Media.ARTIST,
      MediaStore.Audio.Media.ALBUM,
      MediaStore.Audio.Media.DURATION,
      MediaStore.Audio.Media.DATA,
      MediaStore.Audio.Media.ALBUM_ID
    )
    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

    try {
      context.contentResolver.query(
        collection,
        projection,
        selection,
        null,
        "${MediaStore.Audio.Media.TITLE} ASC"
      )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
        val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

        while (cursor.moveToNext()) {
          val id = cursor.getLong(idColumn)
          val title = cursor.getString(titleColumn) ?: "Unknown Track"
          val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
          val album = cursor.getString(albumColumn) ?: "Unknown Album"
          val duration = cursor.getLong(durationColumn)
          val dataUrl = cursor.getString(dataColumn) ?: ""
          val albumId = cursor.getLong(albumIdColumn)
          val albumArtUri = ContentUris.withAppendedId(
            android.net.Uri.parse("content://media/external/audio/albumart"),
            albumId
          ).toString()

          songs.add(
            Song(
              id = id,
              title = title,
              artist = artist,
              album = album,
              duration = duration,
              dataUrl = dataUrl,
              albumArtUri = albumArtUri
            )
          )
        }
      }
    } catch (e: Exception) {
      Log.e("MusicScanner", "Error scanning MediaStore", e)
    }

    // If no local songs found (e.g. fresh emulator without local mp3s), supply exquisite sample tracks
    if (songs.isEmpty()) {
      songs.addAll(getSampleSongs())
    }

    return songs
  }

  fun getSampleSongs(): List<Song> {
    return listOf(
      Song(
        id = 1001L,
        title = "Glass Horizon",
        artist = "Aetherium Sound",
        album = "Reflections in Glass",
        duration = 214000L,
        dataUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
        albumArtUri = null,
        isFavorite = true
      ),
      Song(
        id = 1002L,
        title = "Obsidian Echoes",
        artist = "Kaelen Voss",
        album = "Midnight Resonance",
        duration = 185000L,
        dataUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
        albumArtUri = null,
        isFavorite = true
      ),
      Song(
        id = 1003L,
        title = "Prismatic Drift",
        artist = "Lumina Phase",
        album = "Spectrum",
        duration = 240000L,
        dataUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
        albumArtUri = null,
        isFavorite = false
      ),
      Song(
        id = 1004L,
        title = "Silken Resonance",
        artist = "Aetherium Sound",
        album = "Reflections in Glass",
        duration = 198000L,
        dataUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
        albumArtUri = null,
        isFavorite = false
      ),
      Song(
        id = 1005L,
        title = "Velvet Pulse",
        artist = "Nocturne Audio",
        album = "Deep State",
        duration = 225000L,
        dataUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
        albumArtUri = null,
        isFavorite = true
      )
    )
  }
}
