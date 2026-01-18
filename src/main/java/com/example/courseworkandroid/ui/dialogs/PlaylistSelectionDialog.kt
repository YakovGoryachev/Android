package com.example.courseworkandroid.ui.dialogs

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.courseworkandroid.R
import com.example.courseworkandroid.data.toPlaylist
import com.example.courseworkandroid.databinding.DialogPlaylistSelectionBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.adapters.PlaylistSelectionAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlaylistSelectionDialog : DialogFragment() {
    private var _binding: DialogPlaylistSelectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: MusicRepository
    private lateinit var adapter: PlaylistSelectionAdapter
    
    private var trackId: Int = -1
    private var onTrackAdded: (() -> Unit)? = null

    companion object {
        fun newInstance(trackId: Int, onTrackAdded: (() -> Unit)? = null): PlaylistSelectionDialog {
            return PlaylistSelectionDialog().apply {
                this.trackId = trackId
                this.onTrackAdded = onTrackAdded
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        repository = MusicRepository(requireContext())
        
        _binding = DialogPlaylistSelectionBinding.inflate(layoutInflater)
        
        adapter = PlaylistSelectionAdapter(emptyList()) { playlistId ->
            lifecycleScope.launch {
                repository.addTrackToPlaylist(playlistId, trackId)
                Toast.makeText(requireContext(), "Трек добавлен в плейлист", Toast.LENGTH_SHORT).show()
                onTrackAdded?.invoke()
                dismiss()
            }
        }
        
        binding.playlistsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.playlistsRecyclerView.adapter = adapter
        
        loadPlaylists()
        
        binding.createNewPlaylistButton.setOnClickListener {
            showCreatePlaylistDialog()
        }

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle("Добавить в плейлист")
            .setView(binding.root)
            .setNegativeButton("Отмена") { _, _ -> dismiss() }
            .create()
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

    private fun showCreatePlaylistDialog() {
        val userId = com.example.courseworkandroid.utils.UserSession.getCurrentUserId(requireContext())
        if (userId == null) {
            Toast.makeText(requireContext(), "Войдите в аккаунт для создания плейлиста", Toast.LENGTH_SHORT).show()
            startActivity(android.content.Intent(requireContext(), com.example.courseworkandroid.LoginActivity::class.java))
            dismiss()
            return
        }
        
        val inputView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_create_playlist, null)
        val input = inputView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.playlistNameInput)
        
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Создать плейлист")
            .setView(inputView)
            .setPositiveButton("Создать") { _, _ ->
                val name = input?.text?.toString()
                if (!name.isNullOrEmpty()) {
                    lifecycleScope.launch {
                        val playlistId = repository.createPlaylist(name, userId)
                        if (playlistId != null) {
                            Toast.makeText(requireContext(), "Плейлист создан", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(), "Плейлист с таким именем уже существует", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
