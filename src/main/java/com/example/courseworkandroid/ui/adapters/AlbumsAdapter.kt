package com.example.courseworkandroid.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.data.Album
import com.example.courseworkandroid.databinding.ItemAlbumBinding
import com.example.courseworkandroid.ui.activities.AlbumActivity
import com.example.courseworkandroid.utils.ImageLoader

class AlbumsAdapter(
    private var albums: List<Album>
) : RecyclerView.Adapter<AlbumsAdapter.AlbumViewHolder>() {

    class AlbumViewHolder(val binding: ItemAlbumBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateAlbums(newAlbums: List<Album>) {
        albums = newAlbums
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val binding = ItemAlbumBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AlbumViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        val album = albums[position]
        holder.binding.albumTitle.text = album.title
        holder.binding.albumArtist.text = "${album.artist} • ${album.year}"
        holder.binding.albumTracksCount.text = "${album.trackIds.size} треков"
        
        ImageLoader.loadAlbumCover(
            holder.binding.albumCover,
            album.firstTrackFilepath,
            album.firstTrackFileUrl
        )
        
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, AlbumActivity::class.java)
            intent.putExtra("album_id", album.id)
            holder.itemView.context.startActivity(intent)
        }
        
        holder.binding.albumPlayButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, AlbumActivity::class.java)
            intent.putExtra("album_id", album.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = albums.size
}
