package com.example.courseworkandroid.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.courseworkandroid.MainActivity
import com.example.courseworkandroid.R

class MediaNotificationManager(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val channelId = "music_player_channel"
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Музыкальный плеер",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Уведомления о воспроизведении музыки"
                setShowBadge(false)
                setSound(null, null)
                enableLights(false)
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun createNotification(
        trackTitle: String,
        artistName: String,
        isPlaying: Boolean,
        onPlayPauseClick: () -> Unit,
        onNextClick: () -> Unit,
        onPreviousClick: () -> Unit
    ): Notification {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val playPauseIntent = Intent(context, MusicPlayerReceiver::class.java).apply {
            action = if (isPlaying) ACTION_PAUSE else ACTION_PLAY
        }
        val playPausePendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val nextIntent = Intent(context, MusicPlayerReceiver::class.java).apply {
            action = ACTION_NEXT
        }
        val nextPendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val previousIntent = Intent(context, MusicPlayerReceiver::class.java).apply {
            action = ACTION_PREVIOUS
        }
        val previousPendingIntent = PendingIntent.getBroadcast(
            context,
            2,
            previousIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val stopIntent = Intent(context, MusicPlayerReceiver::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            3,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val playPauseIcon = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        
        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(trackTitle)
            .setContentText(artistName)
            .setContentIntent(pendingIntent)
            .setDeleteIntent(stopPendingIntent)
            .setOngoing(false)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setStyle(
                androidx.media.app.NotificationCompat.MediaStyle()
                    .setShowActionsInCompactView(0, 1, 2)
                    .setShowCancelButton(true)
            )
            .addAction(
                android.R.drawable.ic_media_previous,
                "Предыдущий",
                previousPendingIntent
            )
            .addAction(
                playPauseIcon,
                if (isPlaying) "Пауза" else "Воспроизвести",
                playPausePendingIntent
            )
            .addAction(
                android.R.drawable.ic_media_next,
                "Следующий",
                nextPendingIntent
            )
            .build()
    }
    
    fun showNotification(notification: Notification) {
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    fun hideNotification() {
        notificationManager.cancel(NOTIFICATION_ID)
    }
    
    companion object {
        const val NOTIFICATION_ID = 1
        const val ACTION_PLAY = "com.example.courseworkandroid.PLAY"
        const val ACTION_PAUSE = "com.example.courseworkandroid.PAUSE"
        const val ACTION_NEXT = "com.example.courseworkandroid.NEXT"
        const val ACTION_PREVIOUS = "com.example.courseworkandroid.PREVIOUS"
        const val ACTION_STOP = "com.example.courseworkandroid.STOP"
    }
}
