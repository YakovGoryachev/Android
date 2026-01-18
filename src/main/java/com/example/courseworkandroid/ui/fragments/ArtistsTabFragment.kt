package com.example.courseworkandroid.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.courseworkandroid.data.toArtist
import com.example.courseworkandroid.databinding.FragmentArtistsTabBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.ArtistsAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ArtistsTabFragment : Fragment(), SearchableFragment {
    private var _binding: FragmentArtistsTabBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ArtistsAdapter
    private var repository: MusicRepository? = null
    private var currentSearchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArtistsTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = MusicRepository(requireContext())
        adapter = ArtistsAdapter(emptyList())
        binding.artistsRecyclerView.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.artistsRecyclerView.adapter = adapter
        
        loadArtists()
    }
    
    override fun setSearchQuery(query: String) {
        currentSearchQuery = query
        if (::adapter.isInitialized && repository != null) {
            loadArtists()
        }
    }
    
    private fun loadArtists() {
        val repo = repository ?: return
        lifecycleScope.launch {
            val artistsFlow = if (currentSearchQuery.isBlank()) {
                repo.getAllArtists()
            } else {
                repo.searchArtists(currentSearchQuery)
            }
            
            artistsFlow.collectLatest { artistEntities ->
                val uniqueArtists = artistEntities
                    .distinctBy { it.name }
                    .map { artistEntity ->
                        val allAlbums = repo.getAllAlbums().first()
                        val artistAlbums = allAlbums.filter { album ->
                            val group = repo.getGroupById(album.groupId)
                            group?.name == artistEntity.name
                        }
                        
                        val firstTrack = artistAlbums.firstOrNull()?.let { album ->
                            repo.getTracksByAlbumId(album.id).first()
                                .distinctBy { it.fileUrl }
                                .firstOrNull()
                        }
                        
                        artistEntity.toArtist().copy(
                            firstTrackFilepath = firstTrack?.filepath,
                            firstTrackFileUrl = firstTrack?.fileUrl
                        )
                    }
                adapter.updateArtists(uniqueArtists)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
