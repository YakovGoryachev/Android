package com.example.courseworkandroid.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.R
import com.example.courseworkandroid.data.Playlist
import com.example.courseworkandroid.databinding.ItemPlaylistBinding
import com.example.courseworkandroid.ui.activities.PlaylistActivity
import com.example.courseworkandroid.ui.activities.TrackActivity

class PlaylistsAdapter(
    private var playlists: List<Playlist>,
    private val onDeletePlaylist: ((Int) -> Unit)? = null
) : RecyclerView.Adapter<PlaylistsAdapter.PlaylistViewHolder>() {

    class PlaylistViewHolder(val binding: ItemPlaylistBinding) : RecyclerView.ViewHolder(binding.root)

    fun updatePlaylists(newPlaylists: List<Playlist>) {
        playlists = newPlaylists
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaylistViewHolder {
        val binding = ItemPlaylistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PlaylistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaylistViewHolder, position: Int) {
        val playlist = playlists[position]
        holder.binding.playlistName.text = playlist.name
        val tracksCount = playlist.trackIds.size
        holder.binding.playlistTracksCount.text = when {
            tracksCount == 0 -> "Плейлист пуст"
            tracksCount == 1 -> "1 трек"
            else -> "$tracksCount треков"
        }
        
        if (tracksCount == 0) {
            holder.binding.playlistPlaceholder.visibility = android.view.View.VISIBLE
            holder.binding.playlistCover.visibility = android.view.View.GONE
        } else {
            holder.binding.playlistPlaceholder.visibility = android.view.View.GONE
            holder.binding.playlistCover.visibility = android.view.View.VISIBLE
        }
        
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, PlaylistActivity::class.java)
            intent.putExtra("playlist_id", playlist.id)
            holder.itemView.context.startActivity(intent)
        }
        
        holder.binding.playlistPlayButton.setOnClickListener { view ->
            if (playlist.trackIds.isNotEmpty()) {
                val intent = Intent(view.context, PlaylistActivity::class.java)
                intent.putExtra("playlist_id", playlist.id)
                view.context.startActivity(intent)
            }
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        holder.itemView.setOnLongClickListener { view ->
            if (onDeletePlaylist != null) {
                PopupMenu(view.context, view).apply {
                    menuInflater.inflate(R.menu.playlist_menu, menu)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            R.id.menu_delete_playlist -> {
                                onDeletePlaylist(playlist.id)
                                true
                            }
                            else -> false
                        }
                    }
                    show()
                }
            }
            true
        }
    }

    override fun getItemCount() = playlists.size
}
