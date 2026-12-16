package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
  @Query("SELECT * FROM songs")
  fun getAllSongs(): Flow<List<SongEntity>>

  @Query("SELECT * FROM songs WHERE isFavorite = 1")
  fun getFavoriteSongs(): Flow<List<SongEntity>>

  @Query("SELECT * FROM songs ORDER BY lastPlayed DESC LIMIT 20")
  fun getRecentlyPlayed(): Flow<List<SongEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSongs(songs: List<SongEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSong(song: SongEntity)

  @Query("UPDATE songs SET isFavorite = :isFavorite WHERE id = :songId")
  suspend fun setFavorite(songId: Long, isFavorite: Boolean)

  @Query("UPDATE songs SET playCount = playCount + 1, lastPlayed = :timestamp WHERE id = :songId")
  suspend fun recordPlay(songId: Long, timestamp: Long = System.currentTimeMillis())
}

@Dao
interface PlaylistDao {
  @Query("SELECT * FROM playlists")
  fun getAllPlaylists(): Flow<List<PlaylistEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylist(playlist: PlaylistEntity): Long

  @Query("DELETE FROM playlists WHERE id = :playlistId")
  suspend fun deletePlaylist(playlistId: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef)

  @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
  suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

  @Query("SELECT s.* FROM songs s INNER JOIN playlist_songs p ON s.id = p.songId WHERE p.playlistId = :playlistId")
  fun getSongsForPlaylist(playlistId: Long): Flow<List<SongEntity>>
}

@Database(entities = [SongEntity::class, PlaylistEntity::class, PlaylistSongCrossRef::class], version = 1, exportSchema = false)
abstract class SonoraDatabase : RoomDatabase() {
  abstract fun songDao(): SongDao
  abstract fun playlistDao(): PlaylistDao

  companion object {
    @Volatile
    private var INSTANCE: SonoraDatabase? = null

    fun getDatabase(context: Context): SonoraDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          SonoraDatabase::class.java,
          "sonora_database"
        ).build()
        INSTANCE = instance
        instance
      }
    }
  }
}
