package com.example.courseworkandroid.player

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException

class MusicPlayer private constructor(private val context: Context) {
    private val mediaPlayer = MediaPlayer()
    private val handler = Handler(Looper.getMainLooper())
    private var currentTrackUri: Uri? = null
    private val notificationManager = MediaNotificationManager(context)
    private var currentTrackTitle: String = ""
    private var currentArtistName: String = ""
    
    var onTrackNotFound: ((Int) -> Unit)? = null
    
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()
    
    private val _currentPosition = MutableStateFlow(0)
    val currentPosition: StateFlow<Int> = _currentPosition.asStateFlow()
    
    private val _duration = MutableStateFlow(0)
    val duration: StateFlow<Int> = _duration.asStateFlow()
    
    private val _currentTrackId = MutableStateFlow<Int?>(null)
    val currentTrackId: StateFlow<Int?> = _currentTrackId.asStateFlow()
    
    private val progressUpdateRunnable = object : Runnable {
        override fun run() {
            if (mediaPlayer.isPlaying) {
                _currentPosition.value = mediaPlayer.currentPosition
                handler.postDelayed(this, 100)
            }
        }
    }
    
    init {
        mediaPlayer.setOnCompletionListener {
            _isPlaying.value = false
            handler.removeCallbacks(progressUpdateRunnable)
        }
    }
    
    fun play(trackUriOrPath: String, trackId: Int, trackTitle: String = "", artistName: String = "") {
        try {
            val uri = if (trackUriOrPath.startsWith("content://")) {
                Uri.parse(trackUriOrPath)
            } else {
                Uri.parse("file://$trackUriOrPath")
            }
            
            if (currentTrackUri == uri && mediaPlayer.isPlaying) {
                return
            }
            
            if (currentTrackUri != uri) {
                mediaPlayer.reset()
                if (uri.scheme == "content") {
                    mediaPlayer.setDataSource(context, uri)
                } else if (uri.scheme == "file") {
                    mediaPlayer.setDataSource(trackUriOrPath)
                } else {
                    mediaPlayer.setDataSource(trackUriOrPath)
                }
                mediaPlayer.prepare()
                currentTrackUri = uri
                _currentTrackId.value = trackId
                _duration.value = mediaPlayer.duration
            }
            
            mediaPlayer.start()
            _isPlaying.value = true
            handler.post(progressUpdateRunnable)
            
            if (trackTitle.isNotEmpty()) {
                currentTrackTitle = trackTitle
                currentArtistName = artistName
            }
            updateNotification()
        } catch (e: IOException) {
            android.util.Log.e("MusicPlayer", "Failed to play URI: $trackUriOrPath", e)
            try {
                if (trackUriOrPath.startsWith("content://")) {
                    onTrackNotFound?.invoke(trackId)
                    return
                }
                mediaPlayer.reset()
                mediaPlayer.setDataSource(trackUriOrPath)
                mediaPlayer.prepare()
                currentTrackUri = Uri.parse("file://$trackUriOrPath")
                _currentTrackId.value = trackId
                _duration.value = mediaPlayer.duration
                mediaPlayer.start()
                _isPlaying.value = true
                handler.post(progressUpdateRunnable)
                
                if (trackTitle.isNotEmpty()) {
                    currentTrackTitle = trackTitle
                    currentArtistName = artistName
                }
                updateNotification()
            } catch (e2: Exception) {
                android.util.Log.e("MusicPlayer", "Failed to play track: $trackUriOrPath", e2)
                onTrackNotFound?.invoke(trackId)
            }
        } catch (e: Exception) {
            android.util.Log.e("MusicPlayer", "Unexpected error playing track: $trackUriOrPath", e)
        }
    }
    
    fun pause() {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.pause()
            _isPlaying.value = false
            handler.removeCallbacks(progressUpdateRunnable)
            updateNotification()
        }
    }
    
    fun resume() {
        if (!mediaPlayer.isPlaying && currentTrackUri != null) {
            mediaPlayer.start()
            _isPlaying.value = true
            handler.post(progressUpdateRunnable)
            updateNotification()
        }
    }
    
    fun stop() {
        mediaPlayer.stop()
        mediaPlayer.reset()
        _isPlaying.value = false
        _currentPosition.value = 0
        _duration.value = 0
        currentTrackUri = null
        _currentTrackId.value = null
        handler.removeCallbacks(progressUpdateRunnable)
        notificationManager.hideNotification()
    }
    
    private fun updateNotification() {
        if (currentTrackId.value != null && currentTrackTitle.isNotEmpty()) {
            val notification = notificationManager.createNotification(
                trackTitle = currentTrackTitle,
                artistName = currentArtistName,
                isPlaying = _isPlaying.value,
                onPlayPauseClick = {
                    if (_isPlaying.value) {
                        pause()
                    } else {
                        resume()
                    }
                },
                onNextClick = {
                },
                onPreviousClick = {
                }
            )
            notificationManager.showNotification(notification)
        }
    }
    
    fun setTrackInfo(trackTitle: String, artistName: String) {
        currentTrackTitle = trackTitle
        currentArtistName = artistName
        updateNotification()
    }
    
    fun seekTo(position: Int) {
        mediaPlayer.seekTo(position)
        _currentPosition.value = position
    }
    
    fun release() {
        handler.removeCallbacks(progressUpdateRunnable)
        mediaPlayer.release()
    }
    
    companion object {
        @Volatile
        private var INSTANCE: MusicPlayer? = null
        
        fun getInstance(context: Context): MusicPlayer {
            return INSTANCE ?: synchronized(this) {
                val instance = MusicPlayer(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}
