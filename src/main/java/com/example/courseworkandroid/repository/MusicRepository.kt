package com.example.courseworkandroid.repository

import android.content.Context
import com.example.courseworkandroid.database.DatabaseModule
import com.example.courseworkandroid.database.MusicDatabase
import com.example.courseworkandroid.database.entities.*
import com.example.courseworkandroid.utils.MediaScanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MusicRepository private constructor(
    private val context: Context?,
    private val database: MusicDatabase,
    private val mediaScanner: MediaScanner
) {
    constructor(context: Context) : this(
        context = context.applicationContext,
        database = DatabaseModule.getDatabase(context.applicationContext),
        mediaScanner = MediaScanner(context.applicationContext)
    )
    
    internal constructor(
        database: MusicDatabase,
        mediaScanner: MediaScanner,
        testContext: Context? = null
    ) : this(
        context = testContext?.applicationContext,
        database = database,
        mediaScanner = mediaScanner
    )

    fun getAllTracks(): Flow<List<TrackEntity>> = database.trackDao().getAllTracks()
    suspend fun getTrackById(id: Int): TrackEntity? = database.trackDao().getTrackById(id)
    suspend fun getTracksByAlbumId(albumId: Int): Flow<List<TrackEntity>> = database.trackDao().getTracksByAlbumId(albumId)
    suspend fun incrementPlayCount(trackId: Int) = database.trackDao().incrementPlayCount(trackId)
    fun searchTracks(query: String): Flow<List<TrackEntity>> = database.trackDao().searchTracks(query)
    
    suspend fun removeTrackFromDatabase(trackId: Int) {
        val track = getTrackById(trackId) ?: return
        
        val albumId = track.albumId
        val album = getAlbumById(albumId)
        val groupId = album?.groupId
        
        database.queueDao().deleteQueueItemByTrackId(trackId)
        
        database.trackDao().deleteTrackById(trackId)
        
        if (albumId != null) {
            val remainingTracks = database.trackDao().getTracksByAlbumIdSync(albumId)
            if (remainingTracks.isEmpty()) {
                database.albumDao().deleteAlbumById(albumId)
                android.util.Log.d("MusicRepository", "Deleted empty album: $albumId")
                
                if (groupId != null) {
                    val remainingAlbums = database.albumDao().getAlbumsByGroupId(groupId).first()
                    if (remainingAlbums.isEmpty()) {
                        val group = getGroupById(groupId)
                        if (group != null) {
                            val allAlbums = getAllAlbums().first()
                            val artistAlbums = allAlbums.filter { album ->
                                val albumGroup = getGroupById(album.groupId)
                                albumGroup?.name == group.name
                            }
                            
                            var hasTracks = false
                            for (artistAlbum in artistAlbums) {
                                val tracks = database.trackDao().getTracksByAlbumIdSync(artistAlbum.id)
                                if (tracks.isNotEmpty()) {
                                    hasTracks = true
                                    break
                                }
                            }
                            
                            if (!hasTracks) {
                                val artist = database.artistDao().getArtistByName(group.name)
                                if (artist != null) {
                                    database.artistDao().deleteArtistById(artist.id)
                                    android.util.Log.d("MusicRepository", "Deleted artist: ${artist.name}")
                                }
                                
                                val allGroups = getAllGroups().first()
                                allGroups.filter { it.name == group.name }.forEach { g ->
                                    database.groupDao().deleteGroupById(g.id)
                                    android.util.Log.d("MusicRepository", "Deleted group: ${g.name}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    suspend fun deleteTrackFromDevice(trackId: Int, activity: android.app.Activity? = null): Boolean {
        val track = getTrackById(trackId) ?: return false
        
        android.util.Log.d("MusicRepository", "Attempting to delete track: ${track.name}, filepath: ${track.filepath}, fileUrl: ${track.fileUrl}")
        
        var deleted = false
        
        if (track.filepath != null) {
            android.util.Log.d("MusicRepository", "Trying to delete via direct file path first: ${track.filepath}")
            deleted = deleteFileByPath(track.filepath)
            if (deleted) {
                android.util.Log.d("MusicRepository", "File deleted successfully via direct path")
                if (track.fileUrl != null) {
                    try {
                        val uri = android.net.Uri.parse(track.fileUrl)
                        context?.contentResolver?.delete(uri, null, null)
                        android.util.Log.d("MusicRepository", "Removed MediaStore entry: ${track.fileUrl}")
                    } catch (e: Exception) {
                        android.util.Log.w("MusicRepository", "Failed to remove MediaStore entry: ${e.message}")
                    }
                }
            }
        }
        
        if (!deleted && track.fileUrl != null) {
            try {
                val uri = android.net.Uri.parse(track.fileUrl)
                android.util.Log.d("MusicRepository", "Trying to delete via ContentResolver: $uri")
                val deletedRows = context?.contentResolver?.delete(uri, null, null) ?: 0
                deleted = deletedRows > 0
                if (deleted) {
                    android.util.Log.d("MusicRepository", "MediaStore entry deleted via ContentResolver: ${track.fileUrl}")
                    if (track.filepath != null) {
                        kotlinx.coroutines.delay(200)
                        val fileDeleted = deleteFileByPath(track.filepath)
                        if (fileDeleted) {
                            android.util.Log.d("MusicRepository", "File deleted after MediaStore entry removal")
                        } else {
                            android.util.Log.w("MusicRepository", "File still exists after MediaStore entry removal: ${track.filepath}")
                            deleted = true
                        }
                    }
                } else {
                    android.util.Log.w("MusicRepository", "ContentResolver.delete returned 0 rows")
                }
            } catch (e: android.app.RecoverableSecurityException) {
                android.util.Log.d("MusicRepository", "RecoverableSecurityException: ${e.message}")
                if (activity != null && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    try {
                        activity.startIntentSenderForResult(
                            e.userAction.actionIntent.intentSender,
                            REQUEST_CODE_DELETE_PERMISSION,
                            null,
                            0,
                            0,
                            0,
                            null
                        )
                        android.util.Log.d("MusicRepository", "Requested delete permission via Intent")
                        pendingDelete = PendingDelete(
                            trackId = trackId,
                            fileUrl = track.fileUrl,
                            filepath = track.filepath
                        )
                        return false
                    } catch (e2: Exception) {
                        android.util.Log.e("MusicRepository", "Failed to request delete permission: ${e2.message}", e2)
                    }
                } else {
                    android.util.Log.e("MusicRepository", "RecoverableSecurityException but no Activity provided: ${e.message}")
                }
                deleted = false
            } catch (e: SecurityException) {
                android.util.Log.e("MusicRepository", "SecurityException: ${e.message}")
                deleted = false
            } catch (e: Exception) {
                android.util.Log.e("MusicRepository", "Exception during ContentResolver.delete: ${e.message}", e)
                deleted = false
            }
        }
        
        if (!deleted && track.filepath != null) {
            android.util.Log.d("MusicRepository", "Trying to delete via direct file path: ${track.filepath}")
            deleted = deleteFileByPath(track.filepath)
            if (deleted) {
                android.util.Log.d("MusicRepository", "File deleted successfully via direct path")
            }
        }
        
        if (deleted) {
            kotlinx.coroutines.delay(100)
            
            val fileStillExists = when {
                track.filepath != null -> {
                    val file = java.io.File(track.filepath)
                    val exists = file.exists()
                    if (exists) {
                        android.util.Log.w("MusicRepository", "File still exists at path: ${track.filepath}")
                    }
                    exists
                }
                else -> false
            }
            
            if (fileStillExists) {
                android.util.Log.e("MusicRepository", "File still exists after deletion attempt! Not removing from database.")
                if (track.filepath != null) {
                    val retryDeleted = deleteFileByPath(track.filepath)
                    if (!retryDeleted) {
                        android.util.Log.e("MusicRepository", "Retry deletion also failed. File: ${track.filepath}")
                        return false
                    }
                } else {
                    return false
                }
            }
            
            android.util.Log.d("MusicRepository", "File confirmed deleted, removing from database")
            
            val albumId = track.albumId
            val album = getAlbumById(albumId)
            val groupId = album?.groupId
            
            database.queueDao().deleteQueueItemByTrackId(trackId)
            
            database.trackDao().deleteTrackById(trackId)
            pendingDelete = null
            
            if (albumId != null) {
                val remainingTracks = database.trackDao().getTracksByAlbumIdSync(albumId)
                if (remainingTracks.isEmpty()) {
                    database.albumDao().deleteAlbumById(albumId)
                    android.util.Log.d("MusicRepository", "Deleted empty album: $albumId")
                    
                    if (groupId != null) {
                        val remainingAlbums = database.albumDao().getAlbumsByGroupId(groupId).first()
                        if (remainingAlbums.isEmpty()) {
                            val group = getGroupById(groupId)
                            if (group != null) {
                                val allAlbums = getAllAlbums().first()
                                val artistAlbums = allAlbums.filter { album ->
                                    val albumGroup = getGroupById(album.groupId)
                                    albumGroup?.name == group.name
                                }
                                
                                var hasTracks = false
                                for (artistAlbum in artistAlbums) {
                                    val tracks = database.trackDao().getTracksByAlbumIdSync(artistAlbum.id)
                                    if (tracks.isNotEmpty()) {
                                        hasTracks = true
                                        break
                                    }
                                }
                                
                                if (!hasTracks) {
                                    val artist = database.artistDao().getArtistByName(group.name)
                                    if (artist != null) {
                                        database.artistDao().deleteArtistById(artist.id)
                                        android.util.Log.d("MusicRepository", "Deleted artist: ${artist.name}")
                                    }
                                    
                                    val allGroups = getAllGroups().first()
                                    allGroups.filter { it.name == group.name }.forEach { g ->
                                        database.groupDao().deleteGroupById(g.id)
                                        android.util.Log.d("MusicRepository", "Deleted group: ${g.name}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        return deleted
    }
    
    private data class PendingDelete(
        val trackId: Int,
        val fileUrl: String?,
        val filepath: String?
    )
    private var pendingDelete: PendingDelete? = null
    
    companion object {
        const val REQUEST_CODE_DELETE_PERMISSION = 1001
    }
    
    suspend fun retryPendingDelete(activity: android.app.Activity? = null): Boolean {
        val pending = pendingDelete ?: return false
        val trackId = pending.trackId
        
        android.util.Log.d("MusicRepository", "Retrying delete after permission granted: trackId=$trackId, fileUrl=${pending.fileUrl}, filepath=${pending.filepath}")
        
        var deleted = false
        
        if (pending.fileUrl != null) {
            try {
                val uri = android.net.Uri.parse(pending.fileUrl)
                android.util.Log.d("MusicRepository", "Deleting via ContentResolver after permission: $uri")
                val deletedRows = context?.contentResolver?.delete(uri, null, null) ?: 0
                deleted = deletedRows > 0
                if (deleted) {
                    android.util.Log.d("MusicRepository", "File deleted successfully via ContentResolver after permission")
                } else {
                    android.util.Log.w("MusicRepository", "ContentResolver.delete returned 0 rows after permission")
                }
            } catch (e: Exception) {
                android.util.Log.e("MusicRepository", "Exception during ContentResolver.delete after permission: ${e.message}", e)
                deleted = false
            }
        }
        
        if (!deleted && pending.filepath != null) {
            android.util.Log.d("MusicRepository", "Trying direct file deletion after permission: ${pending.filepath}")
            deleted = deleteFileByPath(pending.filepath)
        }
        
        if (deleted) {
            kotlinx.coroutines.delay(200)
            
            val fileStillExists = when {
                pending.filepath != null -> {
                    val file = java.io.File(pending.filepath)
                    val exists = file.exists()
                    if (exists) {
                        android.util.Log.w("MusicRepository", "File still exists after deletion: ${pending.filepath}")
                    }
                    exists
                }
                else -> false
            }
            
            if (fileStillExists) {
                android.util.Log.e("MusicRepository", "File still exists after deletion attempt with permission")
                if (pending.filepath != null) {
                    deleted = deleteFileByPath(pending.filepath)
                }
            }
            
            if (deleted || !fileStillExists) {
                android.util.Log.d("MusicRepository", "File confirmed deleted, removing from database")
                val track = getTrackById(trackId)
                if (track != null) {
                    removeTrackFromDatabase(trackId)
                } else {
                    android.util.Log.w("MusicRepository", "Track not found in database: $trackId")
                }
                pendingDelete = null
                return true
            }
        }
        
        pendingDelete = null
        return false
    }
    
    private fun deleteFileByPath(filepath: String?): Boolean {
        if (filepath == null) {
            android.util.Log.w("MusicRepository", "Filepath is null")
            return false
        }
        return try {
            val file = java.io.File(filepath)
            if (file.exists()) {
                val deleted = file.delete()
                if (deleted) {
                    if (file.exists()) {
                        android.util.Log.w("MusicRepository", "File still exists after delete() call: $filepath")
                        return false
                    }
                    android.util.Log.d("MusicRepository", "File deleted successfully: $filepath")
                    true
                } else {
                    android.util.Log.w("MusicRepository", "File.delete() returned false: $filepath")
                    false
                }
            } else {
                android.util.Log.w("MusicRepository", "File does not exist: $filepath")
                true
            }
        } catch (e: SecurityException) {
            android.util.Log.e("MusicRepository", "SecurityException when deleting file: ${e.message}", e)
            false
        } catch (e: Exception) {
            android.util.Log.e("MusicRepository", "Exception when deleting file by path: ${e.message}", e)
            false
        }
    }

    fun getAllAlbums(): Flow<List<AlbumEntity>> = database.albumDao().getAllAlbums()
    suspend fun getAlbumById(id: Int): AlbumEntity? = database.albumDao().getAlbumById(id)
    fun getAlbumsByGroupId(groupId: Int): Flow<List<AlbumEntity>> = database.albumDao().getAlbumsByGroupId(groupId)
    fun searchAlbums(query: String): Flow<List<AlbumEntity>> = database.albumDao().searchAlbums(query)

    fun getAllArtists(): Flow<List<ArtistEntity>> = database.artistDao().getAllArtists()
    suspend fun getArtistById(id: Int): ArtistEntity? = database.artistDao().getArtistById(id)
    fun searchArtists(query: String): Flow<List<ArtistEntity>> = database.artistDao().searchArtists(query)

    fun getAllGroups(): Flow<List<GroupEntity>> = database.groupDao().getAllGroups()
    suspend fun getGroupById(id: Int): GroupEntity? = database.groupDao().getGroupById(id)

    fun getAllPlaylists(): Flow<List<PlaylistEntity>> = database.playlistDao().getAllPlaylists()
    suspend fun getPlaylistById(id: Int): PlaylistEntity? = database.playlistDao().getPlaylistById(id)
    fun getPlaylistsByUserId(userId: Int): Flow<List<PlaylistEntity>> = database.playlistDao().getPlaylistsByUserId(userId)

    fun getTracksByPlaylistId(playlistId: Int): Flow<List<PlaylistTrackEntity>> = 
        database.playlistTrackDao().getTracksByPlaylistId(playlistId)
    
    fun getQueue(): Flow<List<QueueEntity>> = database.queueDao().getAllQueueItems()
    suspend fun addTrackToQueue(trackId: Int) {
        val queueItems = database.queueDao().getAllQueueItemsSync()
        val maxPosition = queueItems.maxOfOrNull { it.position } ?: -1
        val queueItem = QueueEntity(
            trackId = trackId,
            position = maxPosition + 1
        )
        database.queueDao().insertQueueItem(queueItem)
    }
    suspend fun removeTrackFromQueue(trackId: Int) {
        database.queueDao().deleteQueueItemByTrackId(trackId)
        val queueItems = database.queueDao().getAllQueueItemsSync()
        queueItems.sortedBy { it.position }.forEachIndexed { index, item ->
            if (item.position != index) {
                database.queueDao().updatePosition(item.id, index)
            }
        }
    }
    suspend fun clearQueue() {
        database.queueDao().clearQueue()
    }
    suspend fun reorderQueue(trackIds: List<Int>) {
        database.queueDao().clearQueue()
        val items = trackIds.mapIndexed { index, trackId ->
            QueueEntity(trackId = trackId, position = index)
        }
        database.queueDao().insertQueueItems(items)
    }
    suspend fun shuffleQueue() {
        val queueItems = database.queueDao().getAllQueueItemsSync()
        if (queueItems.size <= 1) return
        
        val shuffled = queueItems.shuffled()
        database.queueDao().clearQueue()
        val items = shuffled.mapIndexed { index, item ->
            QueueEntity(trackId = item.trackId, position = index)
        }
        database.queueDao().insertQueueItems(items)
    }
    
    suspend fun playTracks(trackIds: List<Int>) {
        if (trackIds.isEmpty()) return
        
        database.queueDao().clearQueue()
        val items = trackIds.mapIndexed { index, trackId ->
            QueueEntity(trackId = trackId, position = index)
        }
        database.queueDao().insertQueueItems(items)
    }
    
    suspend fun addTrackToPlaylist(playlistId: Int, trackId: Int) {
        val playlistTrack = PlaylistTrackEntity(
            playlistId = playlistId,
            trackId = trackId
        )
        database.playlistTrackDao().insertPlaylistTrack(playlistTrack)
    }
    
    suspend fun removeTrackFromPlaylist(playlistId: Int, trackId: Int) {
        database.playlistTrackDao().deletePlaylistTrack(playlistId, trackId)
    }
    
    suspend fun createPlaylist(name: String, userId: Int): Long? {
        val user = database.userDao().getUserById(userId)
        if (user == null) {
            android.util.Log.e("MusicRepository", "User not found: $userId")
            return null
        }
        
        val actualUserId = userId
        
        val existingPlaylist = database.playlistDao().getPlaylistByName(name, actualUserId)
        if (existingPlaylist != null) {
            return null
        }
        
        val playlist = PlaylistEntity(
            userId = actualUserId,
            name = name,
            description = null,
            isPublic = false,
            photoUrl = null
        )
        return database.playlistDao().insertPlaylist(playlist)
    }
    
    suspend fun deletePlaylist(playlistId: Int) {
        database.playlistDao().deletePlaylistById(playlistId)
    }

    suspend fun scanAndImportMusic(): Int {
        val scannedTracks = mediaScanner.scanAllMusic()
        
        val scannedFileUrls = scannedTracks.mapNotNull { it.fileUrl }.toSet()
        
        var existingTracks = database.trackDao().getAllTracks().first()
        var existingFileUrls = existingTracks.mapNotNull { it.fileUrl }.toSet()
        
        val tracksToRemove = existingTracks.filter { track ->
            track.fileUrl != null && track.fileUrl !in scannedFileUrls
        }
        
        android.util.Log.d("MusicRepository", "Found ${scannedTracks.size} tracks in MediaStore, ${existingTracks.size} in database, removing ${tracksToRemove.size} missing tracks")
        
        tracksToRemove.forEach { track ->
            android.util.Log.d("MusicRepository", "Removing track not found in MediaStore: ${track.name}, fileUrl: ${track.fileUrl}")
            removeTrackFromDatabase(track.id)
        }
        
        existingTracks = database.trackDao().getAllTracks().first()
        existingFileUrls = existingTracks.mapNotNull { it.fileUrl }.toSet()
        
        if (scannedTracks.isEmpty()) {
            if (existingTracks.isNotEmpty()) {
                android.util.Log.d("MusicRepository", "No tracks found in MediaStore, but ${existingTracks.size} tracks in database")
            }
            return 0
        }

        val artistsMap = mutableMapOf<String, ArtistEntity>()
        val albumsMap = mutableMapOf<String, AlbumEntity>()
        val groupsMap = mutableMapOf<String, GroupEntity>()

        val existingArtists = database.artistDao().getAllArtists().first().associateBy { it.name }
        val existingGroups = database.groupDao().getAllGroups().first().associateBy { it.name }

        scannedTracks.forEach { track ->
            if (!artistsMap.containsKey(track.artist)) {
                val existingArtist = existingArtists[track.artist]
                if (existingArtist != null) {
                    artistsMap[track.artist] = existingArtist
                } else {
                    val artist = ArtistEntity(
                        name = track.artist,
                        avatarUrl = null
                    )
                    artistsMap[track.artist] = artist
                }
            }

            if (!groupsMap.containsKey(track.artist)) {
                val existingGroup = existingGroups[track.artist]
                if (existingGroup != null) {
                    groupsMap[track.artist] = existingGroup
                } else {
                    val group = GroupEntity(
                        name = track.artist,
                        cover = null
                    )
                    groupsMap[track.artist] = group
                }
            }
        }

        val savedArtists = mutableMapOf<String, ArtistEntity>()
        artistsMap.values.forEach { artist ->
            val existing = existingArtists[artist.name]
            if (existing != null) {
                savedArtists[artist.name] = existing
            } else {
                val id = database.artistDao().insertArtist(artist)
                savedArtists[artist.name] = artist.copy(id = id.toInt())
            }
        }

        val savedGroups = mutableMapOf<String, GroupEntity>()
        groupsMap.values.forEach { group ->
            val existing = existingGroups[group.name]
            if (existing != null) {
                savedGroups[group.name] = existing
            } else {
                val id = database.groupDao().insertGroup(group)
                savedGroups[group.name] = group.copy(id = id.toInt())
            }
        }

        val existingAlbums = database.albumDao().getAllAlbums().first()
        val existingAlbumsMap = existingAlbums.associateBy { "${it.title}_${it.groupId}" }

        scannedTracks.forEach { track ->
            val albumArtist = track.albumArtist ?: track.artist
            val albumKey = "${albumArtist}_${track.album}"
            
            if (!albumsMap.containsKey(albumKey)) {
                if (!savedGroups.containsKey(albumArtist)) {
                    val existingGroup = existingGroups[albumArtist]
                    if (existingGroup != null) {
                        savedGroups[albumArtist] = existingGroup
                    } else {
                        val group = GroupEntity(
                            name = albumArtist,
                            cover = null
                        )
                        val groupId = database.groupDao().insertGroup(group)
                        savedGroups[albumArtist] = group.copy(id = groupId.toInt())
                    }
                }
                
                val group = savedGroups[albumArtist] ?: return@forEach
                val albumMapKey = "${track.album}_${group.id}"
                
                val existingAlbum = existingAlbumsMap[albumMapKey]
                if (existingAlbum != null) {
                    albumsMap[albumKey] = existingAlbum
                } else {
                    val album = AlbumEntity(
                        title = track.album,
                        groupId = group.id,
                        photoUrl = null,
                        year = track.year
                    )
                    albumsMap[albumKey] = album
                }
            }
        }

        val savedAlbums = mutableMapOf<String, AlbumEntity>()
        albumsMap.forEach { (key, album) ->
            val albumMapKey = "${album.title}_${album.groupId}"
            val existing = existingAlbumsMap[albumMapKey]
            if (existing != null) {
                savedAlbums[key] = existing
            } else {
                val id = database.albumDao().insertAlbum(album)
                savedAlbums[key] = album.copy(id = id.toInt())
            }
        }

        val tracksToInsert = scannedTracks
            .filter { scanned -> 
                scanned.fileUrl == null || scanned.fileUrl !in existingFileUrls
            }
            .mapNotNull { scanned ->
                val albumArtist = scanned.albumArtist ?: scanned.artist
                val albumKey = "${albumArtist}_${scanned.album}"
                val album = savedAlbums[albumKey] ?: return@mapNotNull null

                TrackEntity(
                    name = scanned.name,
                    albumId = album.id,
                    duration = scanned.duration,
                    fileUrl = scanned.fileUrl,
                    filepath = scanned.filepath,
                    playCount = 0,
                    avatar = null,
                    genre = scanned.genre
                )
            }

        val newTracksCount = tracksToInsert.size
        if (tracksToInsert.isNotEmpty()) {
            database.trackDao().insertTracks(tracksToInsert)
            android.util.Log.d("MusicRepository", "Inserted $newTracksCount new tracks")
        }

        return newTracksCount
    }

    suspend fun clearAllData() {
        database.trackDao().getAllTracks().first().forEach {
            database.trackDao().deleteTrack(it)
        }
        database.albumDao().getAllAlbums().first().forEach {
            database.albumDao().deleteAlbum(it)
        }
        database.artistDao().getAllArtists().first().forEach {
            database.artistDao().deleteArtist(it)
        }
        database.groupDao().getAllGroups().first().forEach {
            database.groupDao().deleteGroup(it)
        }
    }
    
    suspend fun getUserByEmail(email: String): UserEntity? {
        return database.userDao().getUserByEmail(email)
    }
    
    suspend fun getUserById(id: Int): UserEntity? {
        return database.userDao().getUserById(id)
    }
    
    suspend fun createUser(login: String, email: String, password: String): Long {
        val user = UserEntity(
            login = login,
            email = email,
            password = password
        )
        return database.userDao().insertUser(user)
    }
}
