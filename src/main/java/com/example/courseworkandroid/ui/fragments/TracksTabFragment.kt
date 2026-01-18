package com.example.courseworkandroid.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.courseworkandroid.data.toTrack
import com.example.courseworkandroid.databinding.FragmentTracksTabBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.TracksAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

class TracksTabFragment : Fragment(), SearchableFragment {
    private var _binding: FragmentTracksTabBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TracksAdapter
    private var repository: MusicRepository? = null
    private var currentSearchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTracksTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = MusicRepository(requireContext())
        adapter = TracksAdapter(emptyList())
        binding.tracksRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.tracksRecyclerView.adapter = adapter
        
        loadTracks()
    }
    
    override fun setSearchQuery(query: String) {
        currentSearchQuery = query
        if (::adapter.isInitialized && repository != null) {
            loadTracks()
        }
    }
    
    private fun loadTracks() {
        val repo = repository ?: return
        lifecycleScope.launch {
            val tracksFlow = if (currentSearchQuery.isBlank()) {
                repo.getAllTracks()
            } else {
                repo.searchTracks(currentSearchQuery)
            }
            
            tracksFlow.collectLatest { trackEntities ->
                val uniqueTracks = trackEntities
                    .distinctBy { it.fileUrl }
                    .filter { entity ->
                        val fileExists = when {
                            entity.filepath != null -> {
                                val file = java.io.File(entity.filepath)
                                file.exists()
                            }
                            entity.fileUrl != null -> {
                                try {
                                    val uri = android.net.Uri.parse(entity.fileUrl)
                                    val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
                                    val exists = cursor != null && cursor.count > 0
                                    cursor?.close()
                                    exists
                                } catch (e: Exception) {
                                    false
                                }
                            }
                            else -> false
                        }
                        
                        if (!fileExists && (entity.filepath != null || entity.fileUrl != null)) {
                            lifecycleScope.launch {
                                repo.removeTrackFromDatabase(entity.id)
                            }
                            false
                        } else {
                            true
                        }
                    }
                    .map { entity ->
                        val album = repo.getAlbumById(entity.albumId)
                        val group = album?.let { repo.getGroupById(it.groupId) }
                        
                        entity.toTrack(
                            artistName = group?.name ?: "Unknown Artist",
                            albumTitle = album?.title ?: "Unknown Album"
                        )
                    }
                adapter.updateTracks(uniqueTracks)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
