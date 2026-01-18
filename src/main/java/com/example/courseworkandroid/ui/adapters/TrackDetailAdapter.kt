package com.example.courseworkandroid.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.data.Track
import com.example.courseworkandroid.databinding.ItemTrackDetailBinding
import com.example.courseworkandroid.ui.activities.AlbumActivity
import com.example.courseworkandroid.ui.activities.ArtistActivity
import com.example.courseworkandroid.ui.activities.TrackActivity

class TrackDetailAdapter(
    private val tracks: List<Track>,
    private val showCover: Boolean = false,
    private val onRemoveFromPlaylist: ((Int) -> Unit)? = null,
    private val isPlaylistContext: Boolean = false
) : RecyclerView.Adapter<TrackDetailAdapter.TrackViewHolder>() {

    class TrackViewHolder(val binding: ItemTrackDetailBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val track = tracks[position]
        holder.binding.trackTitle.text = track.title
        holder.binding.trackDuration.text = track.duration
        
        if (showCover) {
            holder.binding.trackNumber.visibility = View.GONE
            holder.binding.trackCover.visibility = View.VISIBLE
            holder.binding.trackSubtitle.text = track.albumTitle
        } else {
            holder.binding.trackNumber.visibility = View.VISIBLE
            holder.binding.trackCover.visibility = View.GONE
            holder.binding.trackNumber.text = "${position + 1}"
            holder.binding.trackSubtitle.text = track.artist
        }
        
        holder.itemView.setOnClickListener { view ->
            val intent = Intent(view.context, TrackActivity::class.java)
            intent.putExtra("track_id", track.id)
            view.context.startActivity(intent)
        }
        
        holder.binding.trackSubtitle.setOnClickListener { view ->
            if (showCover) {
                val intent = Intent(view.context, AlbumActivity::class.java)
                intent.putExtra("album_id", track.albumId)
                view.context.startActivity(intent)
            } else {
                val intent = Intent(view.context, ArtistActivity::class.java)
                intent.putExtra("artist_id", track.artistId)
                view.context.startActivity(intent)
            }
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        holder.binding.trackPlayButton.setOnClickListener { view ->
            val intent = Intent(view.context, TrackActivity::class.java)
            intent.putExtra("track_id", track.id)
            view.context.startActivity(intent)
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        holder.binding.trackMoreButton.setOnClickListener { view ->
            if (isPlaylistContext && onRemoveFromPlaylist != null) {
                android.widget.PopupMenu(view.context, view).apply {
                    menuInflater.inflate(com.example.courseworkandroid.R.menu.track_detail_menu, menu)
                    setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            com.example.courseworkandroid.R.id.menu_remove_from_playlist -> {
                                onRemoveFromPlaylist(track.id)
                                true
                            }
                            else -> false
                        }
                    }
                    show()
                }
            } else {
            }
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        if (showCover) {
            holder.binding.trackCover.setOnClickListener { view ->
                val intent = Intent(view.context, TrackActivity::class.java)
                intent.putExtra("track_id", track.id)
                view.context.startActivity(intent)
                view.parent?.requestDisallowInterceptTouchEvent(true)
            }
        }
    }

    override fun getItemCount() = tracks.size
}
