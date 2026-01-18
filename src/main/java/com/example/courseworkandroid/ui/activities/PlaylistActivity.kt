package com.example.courseworkandroid.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.courseworkandroid.data.toPlaylist
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.databinding.ActivityPlaylistBinding
import com.example.courseworkandroid.player.MusicPlayer
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.TrackDetailAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlaylistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlaylistBinding
    private lateinit var repository: MusicRepository
    private lateinit var musicPlayer: MusicPlayer
    private var playlistId: Int = -1
    private var playlistTracks: List<com.example.courseworkandroid.data.Track> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlaylistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = MusicRepository(this)
        musicPlayer = MusicPlayer.getInstance(this)
        playlistId = intent.getIntExtra("playlist_id", -1)
        if (playlistId == -1) {
            Toast.makeText(this, "Ошибка: плейлист не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadPlaylist()
        setupListeners()
    }

    private fun loadPlaylist() {
        lifecycleScope.launch {
            val playlistEntity = repository.getPlaylistById(playlistId)
            if (playlistEntity == null) {
                Toast.makeText(this@PlaylistActivity, "Плейлист не найден", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val playlistTrackEntities = repository.getTracksByPlaylistId(playlistId).first()
            val trackIds = playlistTrackEntities.map { it.trackId }
            val playlist = playlistEntity.toPlaylist(trackIds = trackIds)
            
            setupPlaylist(playlist)

            if (trackIds.isEmpty()) {
                binding.emptyPlaylistText.visibility = android.view.View.VISIBLE
                binding.tracksRecyclerView.visibility = android.view.View.GONE
                binding.playlistButtonsContainer.visibility = android.view.View.GONE
            } else {
                binding.emptyPlaylistText.visibility = android.view.View.GONE
                binding.tracksRecyclerView.visibility = android.view.View.VISIBLE
                binding.playlistButtonsContainer.visibility = android.view.View.VISIBLE
                
                val allTracks = repository.getAllTracks().first()
                val tracks = allTracks
                    .filter { trackIds.contains(it.id) }
                    .map { trackEntity ->
                        val album = repository.getAlbumById(trackEntity.albumId)
                        val group = album?.let { repository.getGroupById(it.groupId) }
                        trackEntity.toTrack(
                            artistName = group?.name ?: "Unknown Artist",
                            albumTitle = album?.title ?: "Unknown Album"
                        )
                    }

                playlistTracks = tracks

                val adapter = TrackDetailAdapter(
                    tracks, 
                    showCover = true,
                    onRemoveFromPlaylist = { trackId ->
                        lifecycleScope.launch {
                            repository.removeTrackFromPlaylist(playlistId, trackId)
                            Toast.makeText(this@PlaylistActivity, "Трек удален из плейлиста", Toast.LENGTH_SHORT).show()
                            loadPlaylist()
                        }
                    },
                    isPlaylistContext = true
                )
                binding.tracksRecyclerView.layoutManager = LinearLayoutManager(this@PlaylistActivity)
                binding.tracksRecyclerView.adapter = adapter
            }
        }
    }

    private fun setupPlaylist(playlist: com.example.courseworkandroid.data.Playlist) {
        binding.playlistName.text = playlist.name
        
        val tracksCount = playlist.trackIds.size
        val tracksText = when {
            tracksCount == 0 -> "Плейлист пуст"
            tracksCount == 1 -> "1 трек"
            else -> "$tracksCount треков"
        }
        binding.playlistTracksCount.text = tracksText
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.playPlaylistButton.setOnClickListener {
            lifecycleScope.launch {
                if (playlistTracks.isEmpty()) {
                    Toast.makeText(this@PlaylistActivity, "Нет треков для воспроизведения", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val trackIds = playlistTracks.map { it.id }
                repository.playTracks(trackIds)
                
                val firstTrack = playlistTracks.first()
                val trackEntity = repository.getTrackById(firstTrack.id)
                if (trackEntity != null) {
                    val trackUriOrPath = trackEntity.fileUrl ?: trackEntity.filepath
                    if (trackUriOrPath != null) {
                        musicPlayer.play(trackUriOrPath, firstTrack.id, firstTrack.title, firstTrack.artist)
                        repository.incrementPlayCount(firstTrack.id)
                    }
                }
            }
        }

        binding.viewQueueButton.setOnClickListener {
            val intent = Intent(this, QueueActivity::class.java)
            startActivity(intent)
        }
    }
}
