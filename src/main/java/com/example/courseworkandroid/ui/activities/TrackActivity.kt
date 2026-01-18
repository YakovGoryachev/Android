package com.example.courseworkandroid.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.courseworkandroid.R
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.databinding.ActivityTrackBinding
import com.example.courseworkandroid.player.MusicPlayer
import com.example.courseworkandroid.repository.MusicRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest

class TrackActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTrackBinding
    private lateinit var repository: MusicRepository
    private lateinit var musicPlayer: MusicPlayer
    private var trackId: Int = -1
    private var currentTrackPath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrackBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = MusicRepository(this)
        musicPlayer = MusicPlayer.getInstance(this)
        trackId = intent.getIntExtra("track_id", -1)
        if (trackId == -1) {
            Toast.makeText(this, "Ошибка: трек не найден", Toast.LENGTH_SHORT).show()
            finish()
            return
        }


        musicPlayer.onTrackNotFound = { unavailableTrackId ->
            lifecycleScope.launch {
                Toast.makeText(this@TrackActivity, "Файл трека недоступен. Трек будет удален из базы данных.", Toast.LENGTH_LONG).show()
                repository.removeTrackFromDatabase(unavailableTrackId)
                finish()
            }
        }

        loadTrack()
        setupListeners()
        observePlayerState()
    }

    private fun loadTrack() {
        lifecycleScope.launch {
            val trackEntity = repository.getTrackById(trackId)
            if (trackEntity == null) {
                Toast.makeText(this@TrackActivity, "Трек не найден", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            val album = trackEntity.albumId.let { repository.getAlbumById(it) }
            val group = album?.let { repository.getGroupById(it.groupId) }
            val track = trackEntity.toTrack(
                artistName = group?.name ?: "Unknown Artist",
                albumTitle = album?.title ?: "Unknown Album"
            )


            currentTrackPath = trackEntity.fileUrl ?: trackEntity.filepath
            setupTrack(track, trackEntity)
            

            if (musicPlayer.currentTrackId.value == trackId) {
                updatePlayPauseButton(musicPlayer.isPlaying.value)
                wasPlaying = musicPlayer.isPlaying.value
                val currentPosition = musicPlayer.currentPosition.value
                val duration = musicPlayer.duration.value
                binding.trackCurrentTime.text = formatDurationMs(currentPosition)
                if (duration > 0) {
                    binding.trackDuration.text = formatDurationMs(duration)
                    val progress = (currentPosition * 100 / duration).coerceIn(0, 100)
                    binding.trackProgress.progress = progress
                }
            }
        }
    }

    private fun setupTrack(track: com.example.courseworkandroid.data.Track, trackEntity: com.example.courseworkandroid.database.entities.TrackEntity? = null) {
        binding.trackTitle.text = track.title
        binding.trackArtist.text = track.artist
        binding.trackAlbum.text = "Альбом: ${track.albumTitle}"
        binding.trackDuration.text = track.duration
        binding.trackCurrentTime.text = "0:00"
        binding.trackProgress.progress = 0

        com.example.courseworkandroid.utils.ImageLoader.loadTrackCover(
            binding.trackCover,
            track.filepath,
            track.fileUrl
        )
    }
    
    private fun formatDurationMs(milliseconds: Int): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    private fun setupListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.trackArtist.setOnClickListener {
            lifecycleScope.launch {
                val trackEntity = repository.getTrackById(trackId) ?: return@launch
                val album = repository.getAlbumById(trackEntity.albumId) ?: return@launch
                val group = repository.getGroupById(album.groupId) ?: return@launch

                val artists = repository.getAllArtists().first()
                val artist = artists.find { it.name == group.name }
                artist?.let {
                    val intent = android.content.Intent(this@TrackActivity, ArtistActivity::class.java)
                    intent.putExtra("artist_id", it.id)
                    startActivity(intent)
                }
            }
        }

        binding.trackAlbum.setOnClickListener {
            lifecycleScope.launch {
                val trackEntity = repository.getTrackById(trackId) ?: return@launch
                val intent = android.content.Intent(this@TrackActivity, AlbumActivity::class.java)
                intent.putExtra("album_id", trackEntity.albumId)
                startActivity(intent)
            }
        }

        binding.playPauseButton.setOnClickListener {
            lifecycleScope.launch {
                val trackEntity = repository.getTrackById(trackId)
                if (trackEntity == null) {
                    Toast.makeText(this@TrackActivity, "Трек не найден", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val trackUriOrPath = trackEntity.fileUrl ?: trackEntity.filepath
                if (trackUriOrPath == null) {
                    Toast.makeText(this@TrackActivity, "Путь к файлу не найден", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                if (musicPlayer.currentTrackId.value == trackId && musicPlayer.isPlaying.value) {
                    musicPlayer.pause()
                } else {
                    val track = trackEntity.toTrack(
                        artistName = repository.getGroupById(repository.getAlbumById(trackEntity.albumId)?.groupId ?: -1)?.name ?: "Unknown Artist",
                        albumTitle = repository.getAlbumById(trackEntity.albumId)?.title ?: "Unknown Album"
                    )
                    musicPlayer.play(trackUriOrPath, trackId, track.title, track.artist)
                    lifecycleScope.launch {
                        repository.incrementPlayCount(trackId)
                    }
                }
            }
        }

        binding.previousButton.setOnClickListener {
            lifecycleScope.launch {
                val queue = repository.getQueue().first().sortedBy { it.position }
                val currentIndex = queue.indexOfFirst { it.trackId == trackId }
                if (currentIndex > 0) {
                    val previousTrackId = queue[currentIndex - 1].trackId
                    val previousTrack = repository.getTrackById(previousTrackId)
                    val trackUriOrPath = previousTrack?.fileUrl ?: previousTrack?.filepath
                    if (trackUriOrPath != null && previousTrack != null) {
                        val album = repository.getAlbumById(previousTrack.albumId)
                        val group = album?.let { repository.getGroupById(it.groupId) }
                        val track = previousTrack.toTrack(
                            artistName = group?.name ?: "Unknown Artist",
                            albumTitle = album?.title ?: "Unknown Album"
                        )
                        musicPlayer.play(trackUriOrPath, previousTrackId, track.title, track.artist)
                        lifecycleScope.launch {
                            repository.incrementPlayCount(previousTrackId)
                        }
                        val intent = android.content.Intent(this@TrackActivity, TrackActivity::class.java)
                        intent.putExtra("track_id", previousTrackId)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@TrackActivity, "Файл трека не найден", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@TrackActivity, "Это первый трек в очереди", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.nextButton.setOnClickListener {
            lifecycleScope.launch {
                val queue = repository.getQueue().first().sortedBy { it.position }
                val currentIndex = queue.indexOfFirst { it.trackId == trackId }
                if (currentIndex >= 0 && currentIndex < queue.size - 1) {
                    val nextTrackId = queue[currentIndex + 1].trackId
                    val nextTrack = repository.getTrackById(nextTrackId)
                    val trackUriOrPath = nextTrack?.fileUrl ?: nextTrack?.filepath
                    if (trackUriOrPath != null && nextTrack != null) {
                        val album = repository.getAlbumById(nextTrack.albumId)
                        val group = album?.let { repository.getGroupById(it.groupId) }
                        val track = nextTrack.toTrack(
                            artistName = group?.name ?: "Unknown Artist",
                            albumTitle = album?.title ?: "Unknown Album"
                        )
                        musicPlayer.play(trackUriOrPath, nextTrackId, track.title, track.artist)
                        lifecycleScope.launch {
                            repository.incrementPlayCount(nextTrackId)
                        }
                        val intent = android.content.Intent(this@TrackActivity, TrackActivity::class.java)
                        intent.putExtra("track_id", nextTrackId)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@TrackActivity, "Файл трека не найден", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@TrackActivity, "Это последний трек в очереди", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.viewQueueButton.setOnClickListener {
            val intent = android.content.Intent(this, QueueActivity::class.java)
            startActivity(intent)
        }

        binding.trackProgress.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser && musicPlayer.currentTrackId.value == trackId) {
                    val duration = musicPlayer.duration.value
                    if (duration > 0) {
                        val seekPosition = (progress * duration / 100).coerceIn(0, duration)
                        musicPlayer.seekTo(seekPosition)
                    }
                }
            }
            
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {

            }
            
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {

            }
        })
    }
    
    private var wasPlaying = false
    
    private fun observePlayerState() {
        lifecycleScope.launch {
            musicPlayer.isPlaying.collectLatest { isPlaying ->
                if (musicPlayer.currentTrackId.value == trackId) {
                    updatePlayPauseButton(isPlaying)
                    

                    if (wasPlaying && !isPlaying && musicPlayer.currentTrackId.value == trackId) {
                        val duration = musicPlayer.duration.value
                        val position = musicPlayer.currentPosition.value
                        if (duration > 0 && position >= duration - 500) { // Завершился (с небольшой погрешностью)
                            playNextTrack()
                        }
                    }
                    wasPlaying = isPlaying
                }
            }
        }
        
        lifecycleScope.launch {
            musicPlayer.currentPosition.collectLatest { position ->
                if (musicPlayer.currentTrackId.value == trackId) {
                    binding.trackCurrentTime.text = formatDurationMs(position)
                    val duration = musicPlayer.duration.value
                    if (duration > 0) {
                        val progress = (position * 100 / duration).coerceIn(0, 100)

                        if (!binding.trackProgress.isPressed) {
                            binding.trackProgress.progress = progress
                        }
                    }
                }
            }
        }
        
        lifecycleScope.launch {
            musicPlayer.duration.collectLatest { duration ->
                if (musicPlayer.currentTrackId.value == trackId && duration > 0) {
                    binding.trackDuration.text = formatDurationMs(duration)
                }
            }
        }
    }
    
    private fun playNextTrack() {
        lifecycleScope.launch {
            val queue = repository.getQueue().first().sortedBy { it.position }
            val currentIndex = queue.indexOfFirst { it.trackId == trackId }
            if (currentIndex >= 0 && currentIndex < queue.size - 1) {
                val nextTrackId = queue[currentIndex + 1].trackId
                val nextTrack = repository.getTrackById(nextTrackId)
                val trackUriOrPath = nextTrack?.fileUrl ?: nextTrack?.filepath
                if (trackUriOrPath != null && nextTrack != null) {
                    val album = repository.getAlbumById(nextTrack.albumId)
                    val group = album?.let { repository.getGroupById(it.groupId) }
                    val track = nextTrack.toTrack(
                        artistName = group?.name ?: "Unknown Artist",
                        albumTitle = album?.title ?: "Unknown Album"
                    )
                    musicPlayer.play(trackUriOrPath, nextTrackId, track.title, track.artist)
                    repository.incrementPlayCount(nextTrackId)

                    trackId = nextTrackId
                    loadTrack()
                }
            }
        }
    }
    
    private fun updatePlayPauseButton(isPlaying: Boolean) {
        val icon = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        binding.playPauseButton.setIconResource(icon)
    }
    
    override fun onDestroy() {
        super.onDestroy()
    }
}
