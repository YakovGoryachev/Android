package com.example.courseworkandroid.data

import com.example.courseworkandroid.database.entities.*
import org.junit.Test
import org.junit.Assert.*

class MappersTest {

    @Test
    fun `toTrack преобразует TrackEntity в Track с дефолтными значениями`() {
        println("\n[TEST] toTrack преобразует TrackEntity в Track с дефолтными значениями")
        val trackEntity = TrackEntity(
            id = 1,
            name = "Test Track",
            albumId = 10,
            duration = "3:45",
            filepath = "/path/to/track.mp3",
            fileUrl = "content://media/track.mp3",
            playCount = 5,
            avatar = "cover.jpg",
            genre = "Rock"
        )
        println("  Подготовка: TrackEntity(id=1, name='Test Track')")

        val result = trackEntity.toTrack()
        println("  Выполнение: преобразование TrackEntity -> Track")


        assertEquals(1, result.id)
        assertEquals("Test Track", result.title)
        assertEquals("Unknown", result.artist)
        assertEquals(0, result.artistId)
        assertEquals(10, result.albumId)
        assertEquals("Unknown", result.albumTitle)
        assertEquals("3:45", result.duration)
        assertEquals("cover.jpg", result.cover)
        assertFalse(result.isLiked)
        assertEquals("/path/to/track.mp3", result.filepath)
        assertEquals("content://media/track.mp3", result.fileUrl)
        println("  ✓ Тест пройден успешно: все поля преобразованы корректно")
    }

    @Test
    fun `toTrack преобразует TrackEntity с переданными artistName и albumTitle`() {
        println("\n[TEST] toTrack преобразует TrackEntity с переданными artistName и albumTitle")
        val trackEntity = TrackEntity(
            id = 2,
            name = "Another Track",
            albumId = 20,
            duration = "4:12"
        )
        println("  Подготовка: TrackEntity с параметрами artistName и albumTitle")

        val result = trackEntity.toTrack(artistName = "Test Artist", albumTitle = "Test Album")
        println("  Выполнение: преобразование с параметрами")

        assertEquals(2, result.id)
        assertEquals("Another Track", result.title)
        assertEquals("Test Artist", result.artist)
        assertEquals("Test Album", result.albumTitle)
        println("  ✓ Тест пройден успешно: параметры применены корректно")
    }

    @Test
    fun `toTrack обрабатывает null avatar как пустую строку`() {
        println("\n[TEST] toTrack обрабатывает null avatar как пустую строку")
        val trackEntity = TrackEntity(
            id = 3,
            name = "Track Without Cover",
            albumId = 30,
            duration = "2:30",
            avatar = null
        )
        println("  Подготовка: TrackEntity с null avatar")

        val result = trackEntity.toTrack()
        println("  Выполнение: преобразование с null значением")

        assertEquals("", result.cover)
        println("  ✓ Тест пройден успешно: null обработан как пустая строка")
    }

    @Test
    fun `toTrack обрабатывает null filepath и fileUrl`() {
        println("\n[TEST] toTrack обрабатывает null filepath и fileUrl")
        val trackEntity = TrackEntity(
            id = 4,
            name = "Track Without File",
            albumId = 40,
            duration = "3:00",
            filepath = null,
            fileUrl = null
        )
        println("  Подготовка: TrackEntity с null filepath и fileUrl")

        val result = trackEntity.toTrack()
        println("  Выполнение: преобразование с null filepath и fileUrl")

        assertNull(result.filepath)
        assertNull(result.fileUrl)
        println("  ✓ Тест пройден успешно: null filepath и fileUrl обработаны корректно")
    }

    @Test
    fun `toTrack использует только artistName без albumTitle`() {
        println("\n[TEST] toTrack использует только artistName без albumTitle")
        val trackEntity = TrackEntity(
            id = 5,
            name = "Track With Artist Only",
            albumId = 50,
            duration = "2:45"
        )
        println("  Подготовка: TrackEntity с только artistName")

        val result = trackEntity.toTrack(artistName = "Solo Artist")
        println("  Выполнение: преобразование с только artistName")

        assertEquals("Solo Artist", result.artist)
        assertEquals("Unknown", result.albumTitle) // albumTitle остается дефолтным
        println("  ✓ Тест пройден успешно: только artistName применен, albumTitle остался дефолтным")
    }

    @Test
    fun `toTrack использует только albumTitle без artistName`() {
        println("\n[TEST] toTrack использует только albumTitle без artistName")
        val trackEntity = TrackEntity(
            id = 6,
            name = "Track With Album Only",
            albumId = 60,
            duration = "3:15"
        )
        println("  Подготовка: TrackEntity с только albumTitle")

        val result = trackEntity.toTrack(albumTitle = "Solo Album")
        println("  Выполнение: преобразование с только albumTitle")

        assertEquals("Unknown", result.artist) // artist остается дефолтным
        assertEquals("Solo Album", result.albumTitle)
        println("  ✓ Тест пройден успешно: только albumTitle применен, artist остался дефолтным")
    }

    @Test
    fun `toAlbum преобразует AlbumEntity в Album с дефолтным groupName`() {
        println("\n[TEST] toAlbum преобразует AlbumEntity в Album с дефолтным groupName")
        val albumEntity = AlbumEntity(
            id = 1,
            title = "Test Album",
            groupId = 100,
            photoUrl = "album_cover.jpg",
            year = 2023
        )
        println("  Подготовка: AlbumEntity(id=1, title='Test Album')")

        val result = albumEntity.toAlbum()
        println("  Выполнение: преобразование AlbumEntity -> Album")

        assertEquals(1, result.id)
        assertEquals("Test Album", result.title)
        assertEquals("Unknown", result.artist)
        assertEquals(0, result.artistId)
        assertEquals(2023, result.year)
        assertEquals("album_cover.jpg", result.cover)
        assertTrue(result.trackIds.isEmpty())
        println("  ✓ Тест пройден успешно: альбом преобразован корректно")
    }

    @Test
    fun `toAlbum преобразует AlbumEntity с переданным groupName`() {
        println("\n[TEST] toAlbum преобразует AlbumEntity с переданным groupName")
        val albumEntity = AlbumEntity(
            id = 2,
            title = "Another Album",
            groupId = 200,
            year = 2024
        )
        println("  Подготовка: AlbumEntity с groupName")

        val result = albumEntity.toAlbum(groupName = "Test Group")
        println("  Выполнение: преобразование с groupName='Test Group'")

        assertEquals(2, result.id)
        assertEquals("Another Album", result.title)
        assertEquals("Test Group", result.artist)
        println("  ✓ Тест пройден успешно: groupName применен корректно")
    }

    @Test
    fun `toAlbum обрабатывает null year как 0`() {
        println("\n[TEST] toAlbum обрабатывает null year как 0")
        val albumEntity = AlbumEntity(
            id = 3,
            title = "Album Without Year",
            groupId = 300,
            year = null
        )
        println("  Подготовка: AlbumEntity с null year")

        val result = albumEntity.toAlbum()
        println("  Выполнение: преобразование с null значением")

        assertEquals(0, result.year)
        println("  ✓ Тест пройден успешно: null year обработан как 0")
    }

    @Test
    fun `toAlbum обрабатывает null photoUrl как пустую строку`() {
        println("\n[TEST] toAlbum обрабатывает null photoUrl как пустую строку")
        val albumEntity = AlbumEntity(
            id = 4,
            title = "Album Without Cover",
            groupId = 400,
            photoUrl = null
        )
        println("  Подготовка: AlbumEntity с null photoUrl")

        val result = albumEntity.toAlbum()
        println("  Выполнение: преобразование с null значением")

        assertEquals("", result.cover)
        println("  ✓ Тест пройден успешно: null photoUrl обработан как пустая строка")
    }

    @Test
    fun `toAlbum всегда устанавливает artistId в 0 и trackIds в emptyList`() {
        println("\n[TEST] toAlbum всегда устанавливает artistId в 0 и trackIds в emptyList")
        val albumEntity = AlbumEntity(
            id = 5,
            title = "Test Album",
            groupId = 500,
            year = 2024
        )
        println("  Подготовка: AlbumEntity")

        val result = albumEntity.toAlbum()
        println("  Выполнение: преобразование AlbumEntity")

        assertEquals(0, result.artistId)
        assertTrue(result.trackIds.isEmpty())
        println("  ✓ Тест пройден успешно: artistId=0 и trackIds пустой")
    }

    @Test
    fun `toArtist преобразует ArtistEntity в Artist`() {
        println("\n[TEST] toArtist преобразует ArtistEntity в Artist")
        val artistEntity = ArtistEntity(
            id = 1,
            name = "Test Artist",
            avatarUrl = "artist_avatar.jpg"
        )
        println("  Подготовка: ArtistEntity(id=1, name='Test Artist')")

        val result = artistEntity.toArtist()
        println("  Выполнение: преобразование ArtistEntity -> Artist")

        assertEquals(1, result.id)
        assertEquals("Test Artist", result.name)
        assertEquals("0", result.followers)
        assertEquals("artist_avatar.jpg", result.image)
        assertFalse(result.isVerified)
        assertFalse(result.isFollowing)
        assertEquals("", result.bio)
        println("  ✓ Тест пройден успешно: артист преобразован корректно")
    }

    @Test
    fun `toArtist обрабатывает null avatarUrl как пустую строку`() {
        println("\n[TEST] toArtist обрабатывает null avatarUrl как пустую строку")
        val artistEntity = ArtistEntity(
            id = 2,
            name = "Artist Without Avatar",
            avatarUrl = null
        )
        println("  Подготовка: ArtistEntity с null avatarUrl")

        val result = artistEntity.toArtist()
        println("  Выполнение: преобразование с null значением")

        assertEquals("", result.image)
        println("  ✓ Тест пройден успешно: null avatarUrl обработан как пустая строка")
    }

    @Test
    fun `toArtist всегда устанавливает дефолтные значения для followers, isVerified, isFollowing, bio`() {
        println("\n[TEST] toArtist всегда устанавливает дефолтные значения")
        val artistEntity = ArtistEntity(
            id = 3,
            name = "Default Artist"
        )
        println("  Подготовка: ArtistEntity")

        val result = artistEntity.toArtist()
        println("  Выполнение: преобразование ArtistEntity")

        assertEquals("0", result.followers)
        assertFalse(result.isVerified)
        assertFalse(result.isFollowing)
        assertEquals("", result.bio)
        println("  ✓ Тест пройден успешно: все дефолтные значения установлены корректно")
    }

    @Test
    fun `toPlaylist преобразует PlaylistEntity в Playlist с пустым списком треков`() {
        println("\n[TEST] toPlaylist преобразует PlaylistEntity в Playlist с пустым списком треков")
        val playlistEntity = PlaylistEntity(
            id = 1,
            userId = 10,
            name = "Test Playlist",
            description = "Test Description",
            isPublic = true,
            photoUrl = "playlist_cover.jpg"
        )
        println("  Подготовка: PlaylistEntity(id=1, name='Test Playlist')")

        val result = playlistEntity.toPlaylist()
        println("  Выполнение: преобразование PlaylistEntity -> Playlist")

        assertEquals(1, result.id)
        assertEquals("Test Playlist", result.name)
        assertEquals("playlist_cover.jpg", result.cover)
        assertTrue(result.trackIds.isEmpty())
        assertTrue(result.isUserCreated)
        println("  ✓ Тест пройден успешно: плейлист преобразован корректно")
    }

    @Test
    fun `toPlaylist преобразует PlaylistEntity с переданным списком треков`() {
        println("\n[TEST] toPlaylist преобразует PlaylistEntity с переданным списком треков")
        val playlistEntity = PlaylistEntity(
            id = 2,
            userId = 20,
            name = "Playlist With Tracks",
            photoUrl = "cover.jpg"
        )
        val trackIds = listOf(1, 2, 3, 4, 5)
        println("  Подготовка: PlaylistEntity с ${trackIds.size} треками")

        val result = playlistEntity.toPlaylist(trackIds = trackIds)
        println("  Выполнение: преобразование с trackIds")

        assertEquals(2, result.id)
        assertEquals("Playlist With Tracks", result.name)
        assertEquals(trackIds, result.trackIds)
        assertEquals(5, result.trackIds.size)
        println("  ✓ Тест пройден успешно: список треков применен корректно")
    }

    @Test
    fun `toPlaylist обрабатывает null photoUrl как пустую строку`() {
        println("\n[TEST] toPlaylist обрабатывает null photoUrl как пустую строку")
        val playlistEntity = PlaylistEntity(
            id = 3,
            userId = 30,
            name = "Playlist Without Cover",
            photoUrl = null
        )
        println("  Подготовка: PlaylistEntity с null photoUrl")

        val result = playlistEntity.toPlaylist()
        println("  Выполнение: преобразование с null значением")

        assertEquals("", result.cover)
        println("  ✓ Тест пройден успешно: null photoUrl обработан как пустая строка")
    }

    @Test
    fun `все мапперы корректно обрабатывают минимальные данные`() {
        println("\n[TEST] все мапперы корректно обрабатывают минимальные данные")
        val trackEntity = TrackEntity(
            id = 1,
            name = "Min Track",
            albumId = 1,
            duration = "0:00"
        )
        val albumEntity = AlbumEntity(
            id = 1,
            title = "Min Album",
            groupId = 1
        )
        val artistEntity = ArtistEntity(
            id = 1,
            name = "Min Artist"
        )
        val playlistEntity = PlaylistEntity(
            id = 1,
            userId = 1,
            name = "Min Playlist"
        )
        println("  Подготовка: entities с минимальными данными")

        val track = trackEntity.toTrack()
        val album = albumEntity.toAlbum()
        val artist = artistEntity.toArtist()
        val playlist = playlistEntity.toPlaylist()
        println("  Выполнение: преобразование всех entities")

        assertNotNull(track)
        assertNotNull(album)
        assertNotNull(artist)
        assertNotNull(playlist)
        
        assertEquals("Min Track", track.title)
        assertEquals("Min Album", album.title)
        assertEquals("Min Artist", artist.name)
        assertEquals("Min Playlist", playlist.name)
        println("  ✓ Тест пройден успешно: все мапперы работают с минимальными данными")
    }

    @Test
    fun `toPlaylist всегда устанавливает isUserCreated в true`() {
        println("\n[TEST] toPlaylist всегда устанавливает isUserCreated в true")
        val playlistEntity = PlaylistEntity(
            id = 4,
            userId = 40,
            name = "Test Playlist",
            isPublic = false
        )
        println("  Подготовка: PlaylistEntity")

        val result = playlistEntity.toPlaylist()
        println("  Выполнение: преобразование PlaylistEntity")

        assertTrue(result.isUserCreated)
        println("  ✓ Тест пройден успешно: isUserCreated всегда true")
    }
}