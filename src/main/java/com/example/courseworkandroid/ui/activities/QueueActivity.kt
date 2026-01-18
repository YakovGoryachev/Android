package com.example.courseworkandroid.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.databinding.ActivityQueueBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.QueueAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class QueueActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQueueBinding
    private lateinit var repository: MusicRepository
    private lateinit var adapter: QueueAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQueueBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = MusicRepository(this)
        adapter = QueueAdapter(emptyList()) { trackId ->
            lifecycleScope.launch {
                repository.removeTrackFromQueue(trackId)
            }
        }
        binding.queueRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.queueRecyclerView.adapter = adapter

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.adapterPosition
                val toPos = target.adapterPosition
                adapter.moveItem(fromPos, toPos)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
            }

            override fun onMoved(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                fromPos: Int,
                target: RecyclerView.ViewHolder,
                toPos: Int,
                x: Int,
                y: Int
            ) {
                super.onMoved(recyclerView, viewHolder, fromPos, target, toPos, x, y)
                lifecycleScope.launch {
                    val trackIds = adapter.getTrackIds()
                    repository.reorderQueue(trackIds)
                }
            }
        })
        itemTouchHelper.attachToRecyclerView(binding.queueRecyclerView)

        loadQueue()
        setupListeners()
    }

    private fun loadQueue() {
        lifecycleScope.launch {
            repository.getQueue().collectLatest { queueItems ->
                val allTracks = repository.getAllTracks().first()
                val tracks = queueItems.sortedBy { it.position }.mapNotNull { queueItem ->
                    val trackEntity = allTracks.find { it.id == queueItem.trackId } ?: return@mapNotNull null
                    val album = repository.getAlbumById(trackEntity.albumId)
                    val group = album?.let { repository.getGroupById(it.groupId) }
                    trackEntity.toTrack(
                        artistName = group?.name ?: "Unknown Artist",
                        albumTitle = album?.title ?: "Unknown Album"
                    )
                }
                adapter.updateTracks(tracks)
            }
        }
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.clearQueueButton.setOnClickListener {
            lifecycleScope.launch {
                repository.clearQueue()
                Toast.makeText(this@QueueActivity, "Очередь очищена", Toast.LENGTH_SHORT).show()
            }
        }

        binding.shuffleQueueButton.setOnClickListener {
            lifecycleScope.launch {
                repository.shuffleQueue()
                Toast.makeText(this@QueueActivity, "Очередь перемешана", Toast.LENGTH_SHORT).show()
            }
        }

        binding.playQueueButton.setOnClickListener {
            lifecycleScope.launch {
                val queue = repository.getQueue().first().sortedBy { it.position }
                if (queue.isNotEmpty()) {
                    val firstTrackId = queue.first().trackId
                    val firstTrackEntity = repository.getTrackById(firstTrackId)
                    val trackUriOrPath = firstTrackEntity?.fileUrl ?: firstTrackEntity?.filepath
                    if (trackUriOrPath != null && firstTrackEntity != null) {
                        val musicPlayer = com.example.courseworkandroid.player.MusicPlayer.getInstance(this@QueueActivity)
                        val album = repository.getAlbumById(firstTrackEntity.albumId)
                        val group = album?.let { repository.getGroupById(it.groupId) }
                        val track = firstTrackEntity.toTrack(
                            artistName = group?.name ?: "Unknown Artist",
                            albumTitle = album?.title ?: "Unknown Album"
                        )
                        musicPlayer.play(trackUriOrPath, firstTrackId, track.title, track.artist)
                        lifecycleScope.launch {
                            repository.incrementPlayCount(firstTrackId)
                        }
                        val intent = android.content.Intent(this@QueueActivity, TrackActivity::class.java)
                        intent.putExtra("track_id", firstTrackId)
                        startActivity(intent)
                    } else {
                        Toast.makeText(this@QueueActivity, "Файл трека не найден", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@QueueActivity, "Очередь пуста", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
