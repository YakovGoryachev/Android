package com.example.courseworkandroid.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.data.Track
import com.example.courseworkandroid.databinding.ItemTrackDetailBinding
import com.example.courseworkandroid.ui.activities.TrackActivity

class QueueAdapter(
    private var tracks: List<Track>,
    private val onRemove: (Int) -> Unit
) : RecyclerView.Adapter<QueueAdapter.QueueViewHolder>() {

    class QueueViewHolder(val binding: ItemTrackDetailBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateTracks(newTracks: List<Track>) {
        tracks = newTracks
        notifyDataSetChanged()
    }

    fun moveItem(fromPos: Int, toPos: Int) {
        if (fromPos < toPos) {
            for (i in fromPos until toPos) {
                tracks = tracks.toMutableList().apply {
                    val item = removeAt(i)
                    add(i + 1, item)
                }
                notifyItemMoved(i, i + 1)
            }
        } else {
            for (i in fromPos downTo toPos + 1) {
                tracks = tracks.toMutableList().apply {
                    val item = removeAt(i)
                    add(i - 1, item)
                }
                notifyItemMoved(i, i - 1)
            }
        }
    }

    fun getTrackIds(): List<Int> = tracks.map { it.id }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QueueViewHolder {
        val binding = ItemTrackDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return QueueViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QueueViewHolder, position: Int) {
        val track = tracks[position]
        holder.binding.trackTitle.text = track.title
        holder.binding.trackSubtitle.text = track.artist
        holder.binding.trackDuration.text = track.duration
        holder.binding.trackNumber.text = "${position + 1}"
        holder.binding.trackNumber.visibility = android.view.View.VISIBLE
        holder.binding.trackCover.visibility = android.view.View.GONE

        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, TrackActivity::class.java)
            intent.putExtra("track_id", track.id)
            it.context.startActivity(intent)
        }

        holder.binding.trackMoreButton.setOnClickListener { view ->
            android.widget.PopupMenu(view.context, view).apply {
                menuInflater.inflate(com.example.courseworkandroid.R.menu.queue_track_menu, menu)
                setOnMenuItemClickListener { item ->
                    when (item.itemId) {
                        com.example.courseworkandroid.R.id.menu_remove_from_queue -> {
                            onRemove(track.id)
                            true
                        }
                        else -> false
                    }
                }
                show()
            }
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
    }

    override fun getItemCount() = tracks.size
}
