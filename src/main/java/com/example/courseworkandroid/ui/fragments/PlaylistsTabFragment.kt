package com.example.courseworkandroid.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.courseworkandroid.data.toPlaylist
import com.example.courseworkandroid.databinding.FragmentPlaylistsTabBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.PlaylistsAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlaylistsTabFragment : Fragment() {
    private var _binding: FragmentPlaylistsTabBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PlaylistsAdapter
    private lateinit var repository: MusicRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlaylistsTabBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        repository = MusicRepository(requireContext())
        adapter = PlaylistsAdapter(emptyList()) { playlistId ->
            lifecycleScope.launch {
                repository.deletePlaylist(playlistId)
                Toast.makeText(requireContext(), "Плейлист удален", Toast.LENGTH_SHORT).show()
            }
        }
        binding.playlistsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.playlistsRecyclerView.adapter = adapter

        loadPlaylists()

        binding.createPlaylistButton.setOnClickListener {
            val userId = com.example.courseworkandroid.utils.UserSession.getCurrentUserId(requireContext())
            if (userId == null) {
                Toast.makeText(requireContext(), "Войдите в аккаунт для создания плейлиста", Toast.LENGTH_SHORT).show()
                startActivity(android.content.Intent(requireContext(), com.example.courseworkandroid.LoginActivity::class.java))
                return@setOnClickListener
            }
            
            binding.createPlaylistLayout.visibility = View.VISIBLE
        }

        binding.confirmCreateButton.setOnClickListener {
            val userId = com.example.courseworkandroid.utils.UserSession.getCurrentUserId(requireContext())
            if (userId == null) {
                Toast.makeText(requireContext(), "Войдите в аккаунт для создания плейлиста", Toast.LENGTH_SHORT).show()
                startActivity(android.content.Intent(requireContext(), com.example.courseworkandroid.LoginActivity::class.java))
                return@setOnClickListener
            }
            
            val name = binding.playlistNameInput.text.toString()
            if (name.isNotEmpty()) {
                lifecycleScope.launch {
                    val playlistId = repository.createPlaylist(name, userId)
                    if (playlistId != null) {
                        binding.createPlaylistLayout.visibility = View.GONE
                        binding.playlistNameInput.text?.clear()
                        Toast.makeText(requireContext(), "Плейлист создан", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Плейлист с таким именем уже существует", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.cancelCreateButton.setOnClickListener {
            binding.createPlaylistLayout.visibility = View.GONE
            binding.playlistNameInput.text?.clear()
        }
    }
    
    private fun loadPlaylists() {
        lifecycleScope.launch {
            val userId = com.example.courseworkandroid.utils.UserSession.getCurrentUserId(requireContext())
            if (userId == null) {
                adapter.updatePlaylists(emptyList())
                return@launch
            }
            
            repository.getAllPlaylists().collectLatest { playlistEntities ->
                val userPlaylists = playlistEntities.filter { it.userId == userId }
                val playlists = userPlaylists.map { entity ->
                    val trackIds = repository.getTracksByPlaylistId(entity.id).first().map { it.trackId }
                    entity.toPlaylist(trackIds = trackIds)
                }
                adapter.updatePlaylists(playlists)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
