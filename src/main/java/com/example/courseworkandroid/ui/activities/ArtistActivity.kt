package com.example.courseworkandroid.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.courseworkandroid.data.toArtist
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.databinding.ActivityArtistBinding
import com.example.courseworkandroid.player.MusicPlayer
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.TrackDetailAdapter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ArtistActivity : AppCompatActivity() {
    private lateinit var binding: ActivityArtistBinding
    private lateinit var repository: MusicRepository
    private lateinit var musicPlayer: MusicPlayer
    private var artistId: Int = -1
    private var artistTracks: List<com.example.courseworkandroid.data.Track> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityArtistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = MusicRepository(this)
        musicPlayer = MusicPlayer.getInstance(this)
        artistId = intent.getIntExtra("artist_id", -1)
        if (artistId == -1) {
            Toast.makeText(this, "Ошибка: артист не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadArtist()
        setupListeners()
    }

    private fun loadArtist() {
        lifecycleScope.launch {
            val artistEntity = repository.getArtistById(artistId)
            if (artistEntity == null) {
                Toast.makeText(this@ArtistActivity, "Артист не найден", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val artist = artistEntity.toArtist()

            val allAlbums = repository.getAllAlbums().first()
            val artistAlbums = allAlbums.filter { album ->
                val group = repository.getGroupById(album.groupId)
                group?.name == artist.name
            }
            
            val tracksList = mutableListOf<com.example.courseworkandroid.data.Track>()
            val seenFileUrls = mutableSetOf<String?>()
            
            artistAlbums.forEach { album ->
                val albumTracks = repository.getTracksByAlbumId(album.id).first()
                albumTracks.forEach { trackEntity ->
                    if (trackEntity.fileUrl !in seenFileUrls) {
                        seenFileUrls.add(trackEntity.fileUrl)
                        val group = repository.getGroupById(album.groupId)
                        tracksList.add(
                            trackEntity.toTrack(
                                artistName = group?.name ?: "Unknown Artist",
                                albumTitle = album.title
                            )
                        )
                    }
                }
            }

            artistTracks = tracksList

            val adapter = TrackDetailAdapter(artistTracks, showCover = true)
            binding.tracksRecyclerView.layoutManager = LinearLayoutManager(this@ArtistActivity)
            binding.tracksRecyclerView.adapter = adapter
            
            val firstTrack = tracksList.firstOrNull()
            setupArtist(artist, firstTrack)
        }
    }

    private fun setupArtist(artist: com.example.courseworkandroid.data.Artist, firstTrack: com.example.courseworkandroid.data.Track?) {
        binding.artistName.text = artist.name
        binding.artistFollowers.visibility = android.view.View.GONE
        binding.artistBio.text = artist.bio
        binding.verifiedBadge.visibility = if (artist.isVerified) android.view.View.VISIBLE else android.view.View.GONE
        
        if (firstTrack != null) {
            com.example.courseworkandroid.utils.ImageLoader.loadArtistCover(
                binding.artistImage,
                firstTrack.filepath,
                firstTrack.fileUrl
            )
        } else {
            com.example.courseworkandroid.utils.ImageLoader.loadDefault(binding.artistImage)
        }
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.shuffleButton.setOnClickListener {
            lifecycleScope.launch {
                if (artistTracks.isEmpty()) {
                    Toast.makeText(this@ArtistActivity, "Нет треков для воспроизведения", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val shuffledTracks = artistTracks.shuffled()
                val trackIds = shuffledTracks.map { it.id }
                
                repository.playTracks(trackIds)
                
                val firstTrack = shuffledTracks.first()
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

        binding.playArtistButton.setOnClickListener {
            lifecycleScope.launch {
                if (artistTracks.isEmpty()) {
                    Toast.makeText(this@ArtistActivity, "Нет треков для воспроизведения", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val trackIds = artistTracks.map { it.id }
                repository.playTracks(trackIds)
                
                val firstTrack = artistTracks.first()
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
