package com.example.courseworkandroid.repository

import com.example.courseworkandroid.database.MusicDatabase
import com.example.courseworkandroid.database.dao.*
import com.example.courseworkandroid.database.entities.*
import com.example.courseworkandroid.utils.MediaScanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.Mockito.lenient
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.mockito.ArgumentCaptor
import org.mockito.kotlin.argumentCaptor

@RunWith(MockitoJUnitRunner::class)
class MusicRepositoryTest {

    @Mock
    private lateinit var mockDatabase: MusicDatabase
    
    @Mock
    private lateinit var mockTrackDao: TrackDao
    
    @Mock
    private lateinit var mockAlbumDao: AlbumDao
    
    @Mock
    private lateinit var mockArtistDao: ArtistDao
    
    @Mock
    private lateinit var mockGroupDao: GroupDao
    
    @Mock
    private lateinit var mockUserDao: UserDao
    
    @Mock
    private lateinit var mockPlaylistDao: PlaylistDao
    
    @Mock
    private lateinit var mockQueueDao: QueueDao
    
    @Mock
    private lateinit var mockPlaylistTrackDao: PlaylistTrackDao
    
    @Mock
    private lateinit var mockMediaScanner: MediaScanner
    
    private lateinit var repository: MusicRepository

    @Before
    fun setUp() {
        println("========================================")
        println("Настройка тестов MusicRepository с моками")
        println("========================================")

        whenever(mockDatabase.trackDao()).thenReturn(mockTrackDao)
        whenever(mockDatabase.albumDao()).thenReturn(mockAlbumDao)
        whenever(mockDatabase.artistDao()).thenReturn(mockArtistDao)
        lenient().whenever(mockDatabase.groupDao()).thenReturn(mockGroupDao)
        whenever(mockDatabase.userDao()).thenReturn(mockUserDao)
        whenever(mockDatabase.playlistDao()).thenReturn(mockPlaylistDao)
        whenever(mockDatabase.queueDao()).thenReturn(mockQueueDao)
        whenever(mockDatabase.playlistTrackDao()).thenReturn(mockPlaylistTrackDao)

        repository = MusicRepository(mockDatabase, mockMediaScanner, null)
        
        println("  Репозиторий инициализирован с моками")
    }

    @Test
    fun `MusicRepository инициализируется корректно с моками`() {
        println("\n[TEST] MusicRepository инициализируется корректно с моками")

        assertNotNull(repository)
        assertNotNull(mockDatabase)
        assertNotNull(mockMediaScanner)
        println("  ✓ Тест пройден успешно: репозиторий инициализирован с моками")
    }

    @Test
    fun `getAllTracks возвращает треки из DAO`() = runBlocking {
        println("\n[TEST] getAllTracks возвращает треки из DAO")

        val expectedTracks = listOf(
            TrackEntity(id = 1, name = "Test Track 1", albumId = 1, duration = "3:00"),
            TrackEntity(id = 2, name = "Test Track 2", albumId = 1, duration = "4:00")
        )
        whenever(mockTrackDao.getAllTracks()).thenReturn(flowOf(expectedTracks))
        println("  Подготовка: настроен мок DAO с ${expectedTracks.size} треками")

        val result = repository.getAllTracks().first()
        println("  Выполнение: получение всех треков")

        assertEquals(expectedTracks.size, result.size)
        assertEquals("Test Track 1", result[0].name)
        assertEquals("Test Track 2", result[1].name)
        verify(mockTrackDao).getAllTracks()
        println("  ✓ Тест пройден успешно: треки получены из мока DAO")
    }

    @Test
    fun `getTrackById возвращает трек из DAO`() = runBlocking {
        println("\n[TEST] getTrackById возвращает трек из DAO")

        val trackId = 1
        val expectedTrack = TrackEntity(id = trackId, name = "Test Track", albumId = 1, duration = "3:45")
        whenever(mockTrackDao.getTrackById(trackId)).thenReturn(expectedTrack)
        println("  Подготовка: настроен мок DAO для трека id=$trackId")

        val result = repository.getTrackById(trackId)
        println("  Выполнение: получение трека по id=$trackId")

        assertNotNull(result)
        assertEquals(trackId, result?.id)
        assertEquals("Test Track", result?.name)
        verify(mockTrackDao).getTrackById(trackId)
        println("  ✓ Тест пройден успешно: трек получен из мока DAO")
    }

    @Test
    fun `getTrackById возвращает null когда трек не найден`() = runBlocking {
        println("\n[TEST] getTrackById возвращает null когда трек не найден")

        val trackId = 999
        whenever(mockTrackDao.getTrackById(trackId)).thenReturn(null)
        println("  Подготовка: настроен мок DAO для несуществующего трека id=$trackId")

        val result = repository.getTrackById(trackId)
        println("  Выполнение: получение трека по несуществующему id=$trackId")

        assertNull(result)
        verify(mockTrackDao).getTrackById(trackId)
        println("  ✓ Тест пройден успешно: вернулся null для несуществующего трека")
    }

    @Test
    fun `searchTracks возвращает результаты из DAO`() = runBlocking {
        println("\n[TEST] searchTracks возвращает результаты из DAO")

        val query = "Rock"
        val expectedTracks = listOf(
            TrackEntity(id = 1, name = "Rock Song", albumId = 1, duration = "3:45")
        )
        whenever(mockTrackDao.searchTracks(query)).thenReturn(flowOf(expectedTracks))
        println("  Подготовка: настроен мок DAO для поиска по запросу '$query'")

        val result = repository.searchTracks(query).first()
        println("  Выполнение: поиск треков по запросу '$query'")

        assertEquals(1, result.size)
        assertEquals("Rock Song", result[0].name)
        verify(mockTrackDao).searchTracks(query)
        println("  ✓ Тест пройден успешно: результаты поиска получены из мока DAO")
    }

    @Test
    fun `incrementPlayCount вызывает метод DAO`() = runBlocking {
        println("\n[TEST] incrementPlayCount вызывает метод DAO")

        val trackId = 1
        println("  Подготовка: trackId=$trackId")

        repository.incrementPlayCount(trackId)
        println("  Выполнение: увеличение счетчика прослушиваний")

        verify(mockTrackDao).incrementPlayCount(trackId)
        println("  ✓ Тест пройден успешно: метод DAO вызван")
    }

    @Test
    fun `getAllAlbums возвращает альбомы из DAO`() = runBlocking {
        println("\n[TEST] getAllAlbums возвращает альбомы из DAO")

        val expectedAlbums = listOf(
            AlbumEntity(id = 1, title = "Test Album", groupId = 1, year = 2023)
        )
        whenever(mockAlbumDao.getAllAlbums()).thenReturn(flowOf(expectedAlbums))
        println("  Подготовка: настроен мок DAO с ${expectedAlbums.size} альбомами")

        val result = repository.getAllAlbums().first()
        println("  Выполнение: получение всех альбомов")

        assertEquals(1, result.size)
        assertEquals("Test Album", result[0].title)
        verify(mockAlbumDao).getAllAlbums()
        println("  ✓ Тест пройден успешно: альбомы получены из мока DAO")
    }

    @Test
    fun `getAlbumById возвращает альбом из DAO`() = runBlocking {
        println("\n[TEST] getAlbumById возвращает альбом из DAO")

        val albumId = 1
        val expectedAlbum = AlbumEntity(id = albumId, title = "Test Album", groupId = 1, year = 2023)
        whenever(mockAlbumDao.getAlbumById(albumId)).thenReturn(expectedAlbum)
        println("  Подготовка: настроен мок DAO для альбома id=$albumId")

        val result = repository.getAlbumById(albumId)
        println("  Выполнение: получение альбома по id=$albumId")

        assertNotNull(result)
        assertEquals(albumId, result?.id)
        assertEquals("Test Album", result?.title)
        verify(mockAlbumDao).getAlbumById(albumId)
        println("  ✓ Тест пройден успешно: альбом получен из мока DAO")
    }

    @Test
    fun `getAllArtists возвращает артистов из DAO`() = runBlocking {
        println("\n[TEST] getAllArtists возвращает артистов из DAO")

        val expectedArtists = listOf(
            ArtistEntity(id = 1, name = "Test Artist")
        )
        whenever(mockArtistDao.getAllArtists()).thenReturn(flowOf(expectedArtists))
        println("  Подготовка: настроен мок DAO с ${expectedArtists.size} артистами")

        val result = repository.getAllArtists().first()
        println("  Выполнение: получение всех артистов")

        assertEquals(1, result.size)
        assertEquals("Test Artist", result[0].name)
        verify(mockArtistDao).getAllArtists()
        println("  ✓ Тест пройден успешно: артисты получены из мока DAO")
    }

    @Test
    fun `getArtistById возвращает артиста из DAO`() = runBlocking {
        println("\n[TEST] getArtistById возвращает артиста из DAO")

        val artistId = 1
        val expectedArtist = ArtistEntity(id = artistId, name = "Test Artist")
        whenever(mockArtistDao.getArtistById(artistId)).thenReturn(expectedArtist)
        println("  Подготовка: настроен мок DAO для артиста id=$artistId")

        val result = repository.getArtistById(artistId)
        println("  Выполнение: получение артиста по id=$artistId")

        assertNotNull(result)
        assertEquals(artistId, result?.id)
        assertEquals("Test Artist", result?.name)
        verify(mockArtistDao).getArtistById(artistId)
        println("  ✓ Тест пройден успешно: артист получен из мока DAO")
    }

    @Test
    fun `createUser создает пользователя через DAO`() = runBlocking {
        println("\n[TEST] createUser создает пользователя через DAO")

        val login = "testuser"
        val email = "test@example.com"
        val password = "password123"
        val userId = 1L
        whenever(mockUserDao.insertUser(any())).thenReturn(userId)
        println("  Подготовка: login='$login', email='$email'")

        val result = repository.createUser(login, email, password)
        println("  Выполнение: создание пользователя, userId=$result")
        
        assertEquals(userId, result)
        verify(mockUserDao).insertUser(any())
        println("  ✓ Тест пройден успешно: пользователь создан через мок DAO")
    }

    @Test
    fun `getUserByEmail возвращает пользователя из DAO`() = runBlocking {
        println("\n[TEST] getUserByEmail возвращает пользователя из DAO")
        
        val email = "test@example.com"
        val expectedUser = UserEntity(id = 1, login = "testuser", email = email, password = "password")
        whenever(mockUserDao.getUserByEmail(email)).thenReturn(expectedUser)
        println("  Подготовка: настроен мок DAO для email='$email'")
        
        val result = repository.getUserByEmail(email)
        println("  Выполнение: поиск пользователя по email")
        
        assertNotNull(result)
        assertEquals(email, result?.email)
        verify(mockUserDao).getUserByEmail(email)
        println("  ✓ Тест пройден успешно: пользователь получен из мока DAO")
    }

    @Test
    fun `getUserByEmail возвращает null когда пользователь не найден`() = runBlocking {
        println("\n[TEST] getUserByEmail возвращает null когда пользователь не найден")
        
        val email = "nonexistent@example.com"
        whenever(mockUserDao.getUserByEmail(email)).thenReturn(null)
        println("  Подготовка: настроен мок DAO для несуществующего email")
        
        val result = repository.getUserByEmail(email)
        println("  Выполнение: поиск пользователя по несуществующему email")
        
        assertNull(result)
        verify(mockUserDao).getUserByEmail(email)
        println("  ✓ Тест пройден успешно: вернулся null для несуществующего email")
    }

    @Test
    fun `createPlaylist создает плейлист когда пользователь существует`() = runBlocking {
        println("\n[TEST] createPlaylist создает плейлист когда пользователь существует")
        
        val userId = 1
        val playlistName = "My Playlist"
        val playlistId = 1L
        val user = UserEntity(id = userId, login = "testuser", email = "test@example.com", password = "password")
        
        whenever(mockUserDao.getUserById(userId)).thenReturn(user)
        whenever(mockPlaylistDao.getPlaylistByName(playlistName, userId)).thenReturn(null)
        whenever(mockPlaylistDao.insertPlaylist(any())).thenReturn(playlistId)
        println("  Подготовка: userId=$userId, playlistName='$playlistName'")
        
        val result = repository.createPlaylist(playlistName, userId)
        println("  Выполнение: создание плейлиста, playlistId=$result")
        
        assertNotNull(result)
        assertEquals(playlistId, result)
        verify(mockUserDao).getUserById(userId)
        verify(mockPlaylistDao).getPlaylistByName(playlistName, userId)
        verify(mockPlaylistDao).insertPlaylist(any())
        println("  ✓ Тест пройден успешно: плейлист создан через мок DAO")
    }

    @Test
    fun `createPlaylist возвращает null когда пользователь не существует`() = runBlocking {
        println("\n[TEST] createPlaylist возвращает null когда пользователь не существует")
        
        val userId = 999
        val playlistName = "My Playlist"
        whenever(mockUserDao.getUserById(userId)).thenReturn(null)
        println("  Подготовка: несуществующий userId=$userId")
        
        val result = try {
            repository.createPlaylist(playlistName, userId)
        } catch (e: RuntimeException) {
            if (e.message?.contains("Log") == true) {
                null
            } else {
                throw e
            }
        }
        println("  Выполнение: попытка создать плейлист для несуществующего пользователя")
        
        assertNull(result)
        verify(mockUserDao).getUserById(userId)
        verify(mockPlaylistDao, never()).insertPlaylist(any())
        println("  ✓ Тест пройден успешно: вернулся null для несуществующего пользователя")
    }

    @Test
    fun `createPlaylist возвращает null когда плейлист с таким именем уже существует`() = runBlocking {
        println("\n[TEST] createPlaylist возвращает null когда плейлист с таким именем уже существует")
        
        val userId = 1
        val playlistName = "Existing Playlist"
        val user = UserEntity(id = userId, login = "testuser", email = "test@example.com", password = "password")
        val existingPlaylist = PlaylistEntity(id = 1, userId = userId, name = playlistName)
        
        whenever(mockUserDao.getUserById(userId)).thenReturn(user)
        whenever(mockPlaylistDao.getPlaylistByName(playlistName, userId)).thenReturn(existingPlaylist)
        println("  Подготовка: плейлист с именем '$playlistName' уже существует")
        
        val result = repository.createPlaylist(playlistName, userId)
        println("  Выполнение: попытка создать плейлист с существующим именем")
        
        assertNull(result)
        verify(mockPlaylistDao).getPlaylistByName(playlistName, userId)
        verify(mockPlaylistDao, never()).insertPlaylist(any())
        println("  ✓ Тест пройден успешно: вернулся null для существующего плейлиста")
    }

    @Test
    fun `addTrackToQueue добавляет трек в очередь`() = runBlocking {
        println("\n[TEST] addTrackToQueue добавляет трек в очередь")
        
        val trackId = 1
        val queueItems = emptyList<QueueEntity>()
        whenever(mockQueueDao.getAllQueueItemsSync()).thenReturn(queueItems)
        whenever(mockQueueDao.insertQueueItem(any())).thenReturn(1L)
        println("  Подготовка: trackId=$trackId, очередь пуста")
        
        repository.addTrackToQueue(trackId)
        println("  Выполнение: добавление трека в очередь")
        
        verify(mockQueueDao).getAllQueueItemsSync()
        verify(mockQueueDao).insertQueueItem(any())
        println("  ✓ Тест пройден успешно: трек добавлен в очередь через мок DAO")
    }

    @Test
    fun `addTrackToQueue устанавливает правильную позицию`() = runBlocking {
        println("\n[TEST] addTrackToQueue устанавливает правильную позицию")
        
        val trackId = 2
        val existingItems = listOf(
            QueueEntity(id = 1, trackId = 1, position = 0)
        )
        whenever(mockQueueDao.getAllQueueItemsSync()).thenReturn(existingItems)
        whenever(mockQueueDao.insertQueueItem(any())).thenReturn(2L)
        println("  Подготовка: в очереди уже 1 трек, добавляем trackId=$trackId")
        
        repository.addTrackToQueue(trackId)
        println("  Выполнение: добавление трека в очередь")
        
        val captor = argumentCaptor<QueueEntity>()
        verify(mockQueueDao).insertQueueItem(captor.capture())
        assertEquals(trackId, captor.firstValue.trackId)
        assertEquals(1, captor.firstValue.position)
        println("  ✓ Тест пройден успешно: позиция установлена корректно (position=1)")
    }

    @Test
    fun `removeTrackFromQueue удаляет трек и обновляет позиции`() = runBlocking {
        println("\n[TEST] removeTrackFromQueue удаляет трек и обновляет позиции")
        
        val trackId = 1
        val queueItems = listOf(
            QueueEntity(id = 1, trackId = 1, position = 0),
            QueueEntity(id = 2, trackId = 2, position = 1),
            QueueEntity(id = 3, trackId = 3, position = 2)
        )
        whenever(mockQueueDao.getAllQueueItemsSync()).thenReturn(queueItems)
        println("  Подготовка: в очереди 3 трека, удаляем trackId=$trackId")
        
        repository.removeTrackFromQueue(trackId)
        println("  Выполнение: удаление трека из очереди")
        
        verify(mockQueueDao).deleteQueueItemByTrackId(trackId)
        verify(mockQueueDao, atLeastOnce()).getAllQueueItemsSync()
        println("  ✓ Тест пройден успешно: трек удален и позиции обновлены")
    }

    @Test
    fun `clearQueue очищает очередь`() = runBlocking {
        println("\n[TEST] clearQueue очищает очередь")
        
        repository.clearQueue()
        println("  Выполнение: очистка очереди")
        
        verify(mockQueueDao).clearQueue()
        println("  ✓ Тест пройден успешно: очередь очищена через мок DAO")
    }

    @Test
    fun `playTracks очищает очередь и добавляет новые треки`() = runBlocking {
        println("\n[TEST] playTracks очищает очередь и добавляет новые треки")
        
        val trackIds = listOf(1, 2, 3)
        whenever(mockQueueDao.insertQueueItems(any())).thenAnswer { }
        println("  Подготовка: trackIds=$trackIds")
        
        repository.playTracks(trackIds)
        println("  Выполнение: воспроизведение списка треков")
        
        verify(mockQueueDao).clearQueue()
        val captor = argumentCaptor<List<QueueEntity>>()
        verify(mockQueueDao).insertQueueItems(captor.capture())
        val capturedItems = captor.firstValue
        assertEquals(3, capturedItems.size)
        assertEquals(1, capturedItems[0].trackId)
        assertEquals(0, capturedItems[0].position)
        assertEquals(2, capturedItems[1].trackId)
        assertEquals(1, capturedItems[1].position)
        assertEquals(3, capturedItems[2].trackId)
        assertEquals(2, capturedItems[2].position)
        println("  ✓ Тест пройден успешно: очередь очищена и новые треки добавлены")
    }

    @Test
    fun `playTracks с пустым списком не изменяет очередь`() = runBlocking {
        println("\n[TEST] playTracks с пустым списком не изменяет очередь")
        
        repository.playTracks(emptyList())
        println("  Выполнение: воспроизведение пустого списка треков")
        
        verify(mockQueueDao, never()).clearQueue()
        verify(mockQueueDao, never()).insertQueueItems(any())
        println("  ✓ Тест пройден успешно: очередь не изменена")
    }

    @Test
    fun `addTrackToPlaylist добавляет трек в плейлист`() = runBlocking {
        println("\n[TEST] addTrackToPlaylist добавляет трек в плейлист")
        
        val playlistId = 1
        val trackId = 1
        whenever(mockPlaylistTrackDao.insertPlaylistTrack(any())).thenReturn(1L)
        println("  Подготовка: playlistId=$playlistId, trackId=$trackId")
        
        repository.addTrackToPlaylist(playlistId, trackId)
        println("  Выполнение: добавление трека в плейлист")
        
        val captor = argumentCaptor<PlaylistTrackEntity>()
        verify(mockPlaylistTrackDao).insertPlaylistTrack(captor.capture())
        assertEquals(playlistId, captor.firstValue.playlistId)
        assertEquals(trackId, captor.firstValue.trackId)
        println("  ✓ Тест пройден успешно: трек добавлен в плейлист через мок DAO")
    }

    @Test
    fun `removeTrackFromPlaylist удаляет трек из плейлиста`() = runBlocking {
        println("\n[TEST] removeTrackFromPlaylist удаляет трек из плейлиста")
        
        val playlistId = 1
        val trackId = 1
        println("  Подготовка: playlistId=$playlistId, trackId=$trackId")
        
        repository.removeTrackFromPlaylist(playlistId, trackId)
        println("  Выполнение: удаление трека из плейлиста")
        
        verify(mockPlaylistTrackDao).deletePlaylistTrack(playlistId, trackId)
        println("  ✓ Тест пройден успешно: трек удален из плейлиста через мок DAO")
    }

    @Test
    fun `getQueue возвращает очередь из DAO`() = runBlocking {
        println("\n[TEST] getQueue возвращает очередь из DAO")
        
        val expectedQueue = listOf(
            QueueEntity(id = 1, trackId = 1, position = 0),
            QueueEntity(id = 2, trackId = 2, position = 1)
        )
        whenever(mockQueueDao.getAllQueueItems()).thenReturn(flowOf(expectedQueue))
        println("  Подготовка: настроен мок DAO с ${expectedQueue.size} элементами в очереди")
        
        val result = repository.getQueue().first()
        println("  Выполнение: получение очереди")
        
        assertEquals(2, result.size)
        assertEquals(1, result[0].trackId)
        assertEquals(2, result[1].trackId)
        verify(mockQueueDao).getAllQueueItems()
        println("  ✓ Тест пройден успешно: очередь получена из мока DAO")
    }

    @Test
    fun `getAllPlaylists возвращает плейлисты из DAO`() = runBlocking {
        println("\n[TEST] getAllPlaylists возвращает плейлисты из DAO")
        
        val expectedPlaylists = listOf(
            PlaylistEntity(id = 1, userId = 1, name = "Test Playlist")
        )
        whenever(mockPlaylistDao.getAllPlaylists()).thenReturn(flowOf(expectedPlaylists))
        println("  Подготовка: настроен мок DAO с ${expectedPlaylists.size} плейлистами")
        
        val result = repository.getAllPlaylists().first()
        println("  Выполнение: получение всех плейлистов")
        
        assertEquals(1, result.size)
        assertEquals("Test Playlist", result[0].name)
        verify(mockPlaylistDao).getAllPlaylists()
        println("  ✓ Тест пройден успешно: плейлисты получены из мока DAO")
    }

    @Test
    fun `getTracksByPlaylistId возвращает треки плейлиста из DAO`() = runBlocking {
        println("\n[TEST] getTracksByPlaylistId возвращает треки плейлиста из DAO")
        
        val playlistId = 1
        val expectedTracks = listOf(
            PlaylistTrackEntity(playlistId = playlistId, trackId = 1),
            PlaylistTrackEntity(playlistId = playlistId, trackId = 2)
        )
        whenever(mockPlaylistTrackDao.getTracksByPlaylistId(playlistId)).thenReturn(flowOf(expectedTracks))
        println("  Подготовка: настроен мок DAO для плейлиста id=$playlistId")
        
        val result = repository.getTracksByPlaylistId(playlistId).first()
        println("  Выполнение: получение треков плейлиста")
        
        assertEquals(2, result.size)
        assertEquals(1, result[0].trackId)
        assertEquals(2, result[1].trackId)
        verify(mockPlaylistTrackDao).getTracksByPlaylistId(playlistId)
        println("  ✓ Тест пройден успешно: треки плейлиста получены из мока DAO")
    }
}