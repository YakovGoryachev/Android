package com.example.courseworkandroid.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.data.Playlist
import com.example.courseworkandroid.databinding.ItemPlaylistSelectionBinding

class PlaylistSelectionAdapter(
    private var playlists: List<Playlist>,
    private val onPlaylistSelected: (Int) -> Unit
) : RecyclerView.Adapter<PlaylistSelectionAdapter.PlaylistViewHolder>() {

    class PlaylistViewHolder(val binding: ItemPlaylistSelectionBinding) : RecyclerView.ViewHolder(binding.root)

    fun updatePlaylists(newPlaylists: List<Playlist>) {
        playlists = newPlaylists
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val binding = ItemPlaylistSelectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlaylistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        val playlist = playlists[position]
        holder.binding.playlistName.text = playlist.name
        holder.binding.playlistTracksCount.text = "${playlist.trackIds.size} треков"
        
        holder.itemView.setOnClickListener {
            onPlaylistSelected(playlist.id)
        }
    }

    override fun getItemCount() = playlists.size
}
