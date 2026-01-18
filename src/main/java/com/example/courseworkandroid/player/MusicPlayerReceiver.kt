package com.example.courseworkandroid.player

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.repository.MusicRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MusicPlayerReceiver : BroadcastReceiver() {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val player = MusicPlayer.getInstance(context)
        val repository = MusicRepository(context)
        
        when (action) {
            MediaNotificationManager.ACTION_PLAY -> {
                player.resume()
            }
            MediaNotificationManager.ACTION_PAUSE -> {
                player.pause()
            }
            MediaNotificationManager.ACTION_NEXT -> {
                scope.launch {
                    playNextTrack(context, player, repository)
                }
            }
            MediaNotificationManager.ACTION_PREVIOUS -> {
                scope.launch {
                    playPreviousTrack(context, player, repository)
                }
            }
            MediaNotificationManager.ACTION_STOP -> {
                player.stop()
            }
        }
    }
    
    private suspend fun playNextTrack(
        context: Context,
        player: MusicPlayer,
        repository: MusicRepository
    ) {
        val queue = repository.getQueue().first().sortedBy { it.position }
        val currentTrackId = player.currentTrackId.value ?: return
        
        val currentIndex = queue.indexOfFirst { it.trackId == currentTrackId }
        if (currentIndex < 0 || currentIndex >= queue.size - 1) return
        
        val nextTrackId = queue[currentIndex + 1].trackId
        val trackEntity = repository.getTrackById(nextTrackId) ?: return
        
        val trackUriOrPath = trackEntity.fileUrl ?: trackEntity.filepath
        if (trackUriOrPath != null) {
            val album = repository.getAlbumById(trackEntity.albumId)
            val group = album?.let { repository.getGroupById(it.groupId) }
            val track = trackEntity.toTrack(
                artistName = group?.name ?: "Unknown Artist",
                albumTitle = album?.title ?: "Unknown Album"
            )
            player.play(trackUriOrPath, nextTrackId, track.title, track.artist)
            repository.incrementPlayCount(nextTrackId)
        }
    }
    
    private suspend fun playPreviousTrack(
        context: Context,
        player: MusicPlayer,
        repository: MusicRepository
    ) {
        val queue = repository.getQueue().first().sortedBy { it.position }
        val currentTrackId = player.currentTrackId.value ?: return
        
        val currentIndex = queue.indexOfFirst { it.trackId == currentTrackId }
        if (currentIndex <= 0) return
        
        val previousTrackId = queue[currentIndex - 1].trackId
        val trackEntity = repository.getTrackById(previousTrackId) ?: return
        
        val trackUriOrPath = trackEntity.fileUrl ?: trackEntity.filepath
        if (trackUriOrPath != null) {
            val album = repository.getAlbumById(trackEntity.albumId)
            val group = album?.let { repository.getGroupById(it.groupId) }
            val track = trackEntity.toTrack(
                artistName = group?.name ?: "Unknown Artist",
                albumTitle = album?.title ?: "Unknown Album"
            )
            player.play(trackUriOrPath, previousTrackId, track.title, track.artist)
            repository.incrementPlayCount(previousTrackId)
        }
    }
}
