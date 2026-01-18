package com.example.courseworkandroid.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.courseworkandroid.data.toAlbum
import com.example.courseworkandroid.databinding.FragmentAlbumsTabBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.AlbumsAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlbumsTabFragment : Fragment(), SearchableFragment {
    private var _binding: FragmentAlbumsTabBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: AlbumsAdapter
    private var repository: MusicRepository? = null
    private var currentSearchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlbumsTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = MusicRepository(requireContext())
        adapter = AlbumsAdapter(emptyList())
        binding.albumsRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.albumsRecyclerView.adapter = adapter
        
        loadAlbums()
    }
    
    override fun setSearchQuery(query: String) {
        currentSearchQuery = query
        if (::adapter.isInitialized && repository != null) {
            loadAlbums()
        }
    }
    
    private fun loadAlbums() {
        val repo = repository ?: return
        lifecycleScope.launch {
            val albumsFlow = if (currentSearchQuery.isBlank()) {
                repo.getAllAlbums()
            } else {
                repo.searchAlbums(currentSearchQuery)
            }
            
            albumsFlow.collectLatest { albumEntities ->
                if (albumEntities.isEmpty()) {
                    adapter.updateAlbums(emptyList())
                    return@collectLatest
                }
                
                val groupsMap = repo.getAllGroups().first().associateBy { it.id }
                
                val albumsMap = mutableMapOf<String, com.example.courseworkandroid.database.entities.AlbumEntity>()
                for (entity in albumEntities) {
                    val group = groupsMap[entity.groupId]
                    val groupName = group?.name ?: "Unknown"
                    val albumKey = "${entity.title.lowercase().trim()}_${groupName.lowercase().trim()}"
                    
                    if (!albumsMap.containsKey(albumKey)) {
                        albumsMap[albumKey] = entity
                    } else {
                        val existing = albumsMap[albumKey]!!
                        if (entity.id < existing.id) {
                            albumsMap[albumKey] = entity
                        }
                    }
                }
                
                val albums = mutableListOf<com.example.courseworkandroid.data.Album>()
                for ((_, entity) in albumsMap) {
                    val group = groupsMap[entity.groupId]
                    val tracks = repo.getTracksByAlbumId(entity.id).first()
                        .distinctBy { it.fileUrl }
                    val trackIds = tracks.map { it.id }
                    val firstTrack = tracks.firstOrNull()
                    albums.add(
                        entity.toAlbum(groupName = group?.name ?: "Unknown").copy(
                            trackIds = trackIds,
                            firstTrackFilepath = firstTrack?.filepath,
                            firstTrackFileUrl = firstTrack?.fileUrl
                        )
                    )
                }
                adapter.updateAlbums(albums)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
