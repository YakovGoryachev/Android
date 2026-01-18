package com.example.courseworkandroid.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.R
import com.example.courseworkandroid.data.Track
import com.example.courseworkandroid.databinding.ItemTrackBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.activities.ArtistActivity
import com.example.courseworkandroid.ui.activities.TrackActivity
import com.example.courseworkandroid.ui.dialogs.PlaylistSelectionDialog
import com.example.courseworkandroid.utils.ImageLoader
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

class TracksAdapter(
    private var tracks: List<Track>
) : RecyclerView.Adapter<TracksAdapter.TrackViewHolder>() {

    class TrackViewHolder(val binding: ItemTrackBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateTracks(newTracks: List<Track>) {
        tracks = newTracks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val track = tracks[position]
        holder.binding.trackTitle.text = track.title
        holder.binding.trackArtist.text = track.artist
        holder.binding.trackDuration.text = track.duration
        
        ImageLoader.loadTrackCover(
            holder.binding.trackCover,
            track.filepath,
            track.fileUrl
        )
        
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, TrackActivity::class.java)
            intent.putExtra("track_id", track.id)
            holder.itemView.context.startActivity(intent)
        }
        
        holder.binding.trackCover.setOnClickListener { view ->
            val intent = Intent(view.context, TrackActivity::class.java)
            intent.putExtra("track_id", track.id)
            view.context.startActivity(intent)
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        holder.binding.trackArtist.setOnClickListener { view ->
            val intent = Intent(view.context, ArtistActivity::class.java)
            intent.putExtra("artist_id", track.artistId)
            view.context.startActivity(intent)
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        holder.binding.trackPlayButton.setOnClickListener { view ->
            val intent = Intent(view.context, TrackActivity::class.java)
            intent.putExtra("track_id", track.id)
            view.context.startActivity(intent)
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
        
        holder.binding.trackMoreButton.setOnClickListener { view ->
            showTrackMenu(view, track)
            view.parent?.requestDisallowInterceptTouchEvent(true)
        }
    }

    private fun showTrackMenu(view: android.view.View, track: Track) {
        val popup = PopupMenu(view.context, view)
        popup.menuInflater.inflate(R.menu.track_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_add_to_playlist -> {
                    val activity = view.context as? FragmentActivity
                    activity?.let {
                        val dialog = PlaylistSelectionDialog.newInstance(track.id) {
                        }
                        dialog.show(it.supportFragmentManager, "PlaylistSelectionDialog")
                    }
                    true
                }
                R.id.menu_play_next -> {
                    true
                }
                R.id.menu_add_to_queue -> {
                    val activity = view.context as? FragmentActivity
                    activity?.let {
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                            val repository = MusicRepository(it)
                            repository.addTrackToQueue(track.id)
                            Toast.makeText(it, "Трек добавлен в очередь", Toast.LENGTH_SHORT).show()
                        }
                    }
                    true
                }
                R.id.menu_delete_from_device -> {
                    val activity = view.context as? FragmentActivity
                    activity?.let {
                        android.app.AlertDialog.Builder(it)
                            .setTitle("Удаление трека")
                            .setMessage("Вы уверены, что хотите удалить \"${track.title}\" с устройства?")
                            .setPositiveButton("Удалить") { _, _ ->
                                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                                    val repository = MusicRepository(it)
                                    val deleted = repository.deleteTrackFromDevice(track.id, it)
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                        if (deleted) {
                                            Toast.makeText(it, "Трек удален с устройства", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(it, "Не удалось удалить трек. Возможно, требуется разрешение на удаление.", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            }
                            .setNegativeButton("Отмена", null)
                            .show()
                    }
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    override fun getItemCount() = tracks.size
}
