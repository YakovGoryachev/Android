package com.example.courseworkandroid.utils

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import com.example.courseworkandroid.database.entities.AlbumEntity
import com.example.courseworkandroid.database.entities.ArtistEntity
import com.example.courseworkandroid.database.entities.GroupEntity
import com.example.courseworkandroid.database.entities.TrackEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MediaScanner(private val context: Context) {

    data class ScannedTrack(
        val name: String,
        val artist: String,
        val album: String,
        val duration: String,
        val filepath: String,
        val fileUrl: String?,
        val albumArt: ByteArray?,
        val genre: String?,
        val albumArtist: String? = null,
        val year: Int? = null
    )

    suspend fun scanAllMusic(): List<ScannedTrack> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<ScannedTrack>()
        
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.DISPLAY_NAME} ASC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val genreColumn = cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn) ?: "Unknown"
                val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                val album = cursor.getString(albumColumn) ?: "Unknown Album"
                val duration = cursor.getLong(durationColumn)
                val filepath = cursor.getString(dataColumn) ?: continue

                val genre = if (genreColumn >= 0) {
                    cursor.getString(genreColumn)
                } else {
                    null
                }

                if (!File(filepath).exists()) continue

                val durationFormatted = formatDuration(duration)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )


                val metadata = extractMetadata(filepath)

                val finalArtist = metadata.artist?.takeIf { it.isNotBlank() } ?: artist.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown Artist"
                val finalAlbum = metadata.album?.takeIf { it.isNotBlank() } ?: album.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown Album"
                val finalName = metadata.title?.takeIf { it.isNotBlank() } ?: name.removeSuffix(".mp3").removeSuffix(".m4a").removeSuffix(".flac").removeSuffix(".wav")
                val finalGenre = metadata.genre?.takeIf { it.isNotBlank() } ?: genre
                val albumArtist = metadata.albumArtist?.takeIf { it.isNotBlank() }
                val year = metadata.year?.toIntOrNull()

                tracks.add(
                    ScannedTrack(
                        name = finalName,
                        artist = finalArtist,
                        album = finalAlbum,
                        duration = durationFormatted,
                        filepath = filepath,
                        fileUrl = contentUri.toString(),
                        albumArt = metadata.albumArt,
                        genre = finalGenre,
                        albumArtist = albumArtist,
                        year = year
                    )
                )
            }
        }

        tracks
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    private fun extractAlbumArt(filepath: String): ByteArray? {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(filepath)
            val art = retriever.embeddedPicture
            retriever.release()
            art
        } catch (e: Exception) {
            null
        }
    }

    private data class TrackMetadata(
        val title: String?,
        val artist: String?,
        val album: String?,
        val albumArtist: String?,
        val genre: String?,
        val year: String?,
        val albumArt: ByteArray?
    )

    private fun extractMetadata(filepath: String): TrackMetadata {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(filepath)
            
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val albumArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
            val genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
            val year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
            val albumArt = retriever.embeddedPicture
            
            retriever.release()
            
            TrackMetadata(
                title = title,
                artist = artist,
                album = album,
                albumArtist = albumArtist,
                genre = genre,
                year = year,
                albumArt = albumArt
            )
        } catch (e: Exception) {
            TrackMetadata(null, null, null, null, null, null, null)
        }
    }
}
