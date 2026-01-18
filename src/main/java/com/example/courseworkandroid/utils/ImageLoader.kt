package com.example.courseworkandroid.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.courseworkandroid.R
import java.io.File

object ImageLoader {
    
    /**
     * Загружает обложку трека из метаданных файла
     * @param imageView ImageView для отображения
     * @param filepath Путь к файлу трека
     * @param fileUrl URI файла (для Android 10+)
     */
    fun loadTrackCover(imageView: ImageView, filepath: String?, fileUrl: String?) {
        if (filepath == null && fileUrl == null) {
            loadDefault(imageView)
            return
        }
        
        val albumArt = try {
            extractAlbumArt(filepath, fileUrl, imageView.context)
        } catch (e: Exception) {
            null
        }
        
        if (albumArt != null) {
            Glide.with(imageView.context)
                .asBitmap()
                .load(albumArt)
                .apply(
                    RequestOptions()
                        .placeholder(R.drawable.default_album_art)
                        .error(R.drawable.default_album_art)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .skipMemoryCache(false)
                )
                .into(imageView)
        } else {
            loadDefault(imageView)
        }
    }
    
    /**
     * Загружает обложку альбома из первого трека альбома
     */
    fun loadAlbumCover(imageView: ImageView, trackFilepath: String?, trackFileUrl: String?) {
        loadTrackCover(imageView, trackFilepath, trackFileUrl)
    }
    
    /**
     * Загружает обложку артиста из первого трека артиста
     */
    fun loadArtistCover(imageView: ImageView, trackFilepath: String?, trackFileUrl: String?) {
        loadTrackCover(imageView, trackFilepath, trackFileUrl)
    }
    
    /**
     * Загружает дефолтную обложку
     */
    fun loadDefault(imageView: ImageView) {
        Glide.with(imageView.context)
            .load(R.drawable.default_album_art)
            .apply(
                RequestOptions()
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
            )
            .into(imageView)
    }
    
    /**
     * Извлекает обложку из метаданных трека
     */
    private fun extractAlbumArt(filepath: String?, fileUrl: String?, context: android.content.Context? = null): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            when {
                filepath != null && File(filepath).exists() -> {
                    retriever.setDataSource(filepath)
                }
                fileUrl != null && context != null -> {
                    retriever.setDataSource(context, Uri.parse(fileUrl))
                }
                else -> return null
            }
            val albumArt = retriever.embeddedPicture
            albumArt
        } catch (e: Exception) {
            null
        } finally {
            retriever.release()
        }
    }
}
