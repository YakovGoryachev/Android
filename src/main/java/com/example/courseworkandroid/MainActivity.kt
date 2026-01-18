package com.example.courseworkandroid

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.courseworkandroid.databinding.ActivityMainBinding
import com.example.courseworkandroid.repository.MusicRepository
import com.example.courseworkandroid.ui.fragments.AlbumsTabFragment
import com.example.courseworkandroid.ui.fragments.ArtistsTabFragment
import com.example.courseworkandroid.ui.fragments.PlaylistsTabFragment
import com.example.courseworkandroid.ui.fragments.SearchableFragment
import com.example.courseworkandroid.ui.fragments.TracksTabFragment
import com.example.courseworkandroid.utils.PermissionHelper
import com.google.android.material.tabs.TabLayoutMediator
import android.text.TextWatcher
import android.text.Editable
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var permissionHelper: PermissionHelper
    private lateinit var musicRepository: MusicRepository
    private val fragments = mutableListOf<Fragment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        permissionHelper = PermissionHelper(this)
        musicRepository = MusicRepository(this)

        setupViewPager()
        setupProfileMenu()
        setupSearch()
        checkAndRequestPermissions()
    }
    
    private fun checkAndRequestPermissions() {
        if (!permissionHelper.hasMediaPermissions()) {
            permissionHelper.requestMediaPermissions { permissions ->
                val allGranted = permissions.values.all { it }
                if (allGranted) {
                    scanMusic()
                } else {
                    Toast.makeText(this, "Нужны разрешения для доступа к музыке", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            scanMusic()
        }
    }
    
    private fun scanMusic() {
        lifecycleScope.launch {
            try {
                val progressDialog = AlertDialog.Builder(this@MainActivity)
                    .setTitle("Сканирование музыки")
                    .setMessage("Идет поиск музыкальных файлов...")
                    .setCancelable(false)
                    .create()
                progressDialog.show()
                
                val count = musicRepository.scanAndImportMusic()
                
                progressDialog.dismiss()
                
                if (count > 0) {
                    Toast.makeText(this@MainActivity, "Найдено треков: $count", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Музыка не найдена", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Ошибка сканирования: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupViewPager() {
        fragments.clear()
        fragments.addAll(listOf(
            TracksTabFragment(),
            ArtistsTabFragment(),
            AlbumsTabFragment(),
            PlaylistsTabFragment()
        ))

        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = fragments.size
            override fun createFragment(position: Int) = fragments[position]
        }

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> getString(R.string.tabs_tracks)
                1 -> getString(R.string.tabs_artists)
                2 -> getString(R.string.tabs_albums)
                3 -> getString(R.string.tabs_playlists)
                else -> ""
            }
        }.attach()
    }

    private fun setupProfileMenu() {
        binding.profileButton.setOnClickListener { view ->
            if (!com.example.courseworkandroid.utils.UserSession.isLoggedIn(this)) {
                startActivity(Intent(this, LoginActivity::class.java))
                return@setOnClickListener
            }
            
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.profile_menu, popup.menu)
            popup.menu.add(0, 999, 0, "Сканировать музыку")
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_profile -> {
                        Toast.makeText(this, "Профиль", Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.menu_logout -> {
                        com.example.courseworkandroid.utils.UserSession.clearUser(this)
                        Toast.makeText(this, "Выход выполнен", Toast.LENGTH_SHORT).show()
                        true
                    }
                    999 -> {
                        checkAndRequestPermissions()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun setupSearch() {
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                updateCurrentFragmentSearch(query)
            }
        })
        
        binding.searchInput.setOnEditorActionListener { _, _, _ ->
            binding.searchInput.clearFocus()
            true
        }
        
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val query = binding.searchInput.text?.toString() ?: ""
                updateCurrentFragmentSearch(query)
            }
        })
    }
    
    private fun updateCurrentFragmentSearch(query: String) {
        val currentPosition = binding.viewPager.currentItem
        if (currentPosition < fragments.size) {
            val fragment = fragments[currentPosition]
            if (fragment is SearchableFragment) {
                fragment.setSearchQuery(query)
            }
        }
    }

    fun showMiniPlayer(show: Boolean) {
        binding.miniPlayer.visibility = if (show) View.VISIBLE else View.GONE
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        if (requestCode == com.example.courseworkandroid.repository.MusicRepository.REQUEST_CODE_DELETE_PERMISSION) {
            if (resultCode == RESULT_OK) {
                lifecycleScope.launch {
                    val deleted = musicRepository.retryPendingDelete(this@MainActivity)
                    if (deleted) {
                        Toast.makeText(this@MainActivity, "Трек удален с устройства", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "Не удалось удалить трек", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Разрешение на удаление не предоставлено", Toast.LENGTH_SHORT).show()
            }
        }
    }
}