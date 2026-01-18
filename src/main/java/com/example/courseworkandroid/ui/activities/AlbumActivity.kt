package com.example.courseworkandroid.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.courseworkandroid.data.toAlbum
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.databinding.ActivityAlbumBinding
import com.example.courseworkandroid.player.MusicPlayer
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.TrackDetailAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlbumActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAlbumBinding
    private lateinit var repository: MusicRepository
    private lateinit var musicPlayer: MusicPlayer
    private var albumId: Int = -1
    private var albumTracks: List<com.example.courseworkandroid.data.Track> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlbumBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = MusicRepository(this)
        musicPlayer = MusicPlayer.getInstance(this)
        albumId = intent.getIntExtra("album_id", -1)
        if (albumId == -1) {
            Toast.makeText(this, "Ошибка: альбом не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadAlbum()
        setupListeners()
    }

    private fun loadAlbum() {
        lifecycleScope.launch {
            val albumEntity = repository.getAlbumById(albumId)
            if (albumEntity == null) {
                Toast.makeText(this@AlbumActivity, "Альбом не найден", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val group = repository.getGroupById(albumEntity.groupId)
            val album = albumEntity.toAlbum(groupName = group?.name ?: "Unknown")
            
            val tracksList = repository.getTracksByAlbumId(albumId).first()
                .distinctBy { it.fileUrl }
                .map { trackEntity ->
                    trackEntity.toTrack(
                        artistName = group?.name ?: "Unknown Artist",
                        albumTitle = album.title
                    )
                }

            albumTracks = tracksList
            
            val firstTrack = tracksList.firstOrNull()
            setupAlbum(album, firstTrack)

            val adapter = TrackDetailAdapter(albumTracks, showCover = false)
            binding.tracksRecyclerView.layoutManager = LinearLayoutManager(this@AlbumActivity)
            binding.tracksRecyclerView.adapter = adapter
        }
    }

    private fun setupAlbum(album: com.example.courseworkandroid.data.Album, firstTrack: com.example.courseworkandroid.data.Track?) {
        binding.albumTitle.text = album.title
        binding.albumArtist.text = album.artist
        binding.albumInfo.text = "${album.year} • ${album.trackIds.size} треков"
        
        if (firstTrack != null) {
            com.example.courseworkandroid.utils.ImageLoader.loadAlbumCover(
                binding.albumCover,
                firstTrack.filepath,
                firstTrack.fileUrl
            )
        } else {
            com.example.courseworkandroid.utils.ImageLoader.loadDefault(binding.albumCover)
        }
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.albumArtist.setOnClickListener {
            lifecycleScope.launch {
                val albumEntity = repository.getAlbumById(albumId) ?: return@launch
                val group = repository.getGroupById(albumEntity.groupId) ?: return@launch
                
                val artists = repository.getAllArtists().first()
                val artist = artists.find { it.name == group.name }
                artist?.let {
                    val intent = Intent(this@AlbumActivity, ArtistActivity::class.java)
                    intent.putExtra("artist_id", it.id)
                    startActivity(intent)
                }
            }
        }

        binding.playAlbumButton.setOnClickListener {
            lifecycleScope.launch {
                if (albumTracks.isEmpty()) {
                    Toast.makeText(this@AlbumActivity, "Нет треков для воспроизведения", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val trackIds = albumTracks.map { it.id }
                repository.playTracks(trackIds)
                
                val firstTrack = albumTracks.first()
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
