package com.example.courseworkandroid.data

import org.junit.Test
import org.junit.Assert.*

class ModelsTest {

    @Test
    fun `Track создается с корректными значениями`() {
        println("\n[TEST] Track создается с корректными значениями")
        val track = Track(
            id = 1,
            title = "Test Track",
            artist = "Test Artist",
            artistId = 10,
            albumId = 20,
            albumTitle = "Test Album",
            duration = "3:45",
            cover = "cover.jpg",
            isLiked = true,
            filepath = "/path/to/track.mp3",
            fileUrl = "content://media/track.mp3"
        )
        println("  Создание: Track(id=1, title='Test Track')")

        assertEquals(1, track.id)
        assertEquals("Test Track", track.title)
        assertEquals("Test Artist", track.artist)
        assertEquals(10, track.artistId)
        assertEquals(20, track.albumId)
        assertEquals("Test Album", track.albumTitle)
        assertEquals("3:45", track.duration)
        assertEquals("cover.jpg", track.cover)
        assertTrue(track.isLiked)
        assertEquals("/path/to/track.mp3", track.filepath)
        assertEquals("content://media/track.mp3", track.fileUrl)
        println("  ✓ Тест пройден успешно: все поля Track корректны")
    }

    @Test
    fun `Track создается с дефолтными значениями`() {
        println("\n[TEST] Track создается с дефолтными значениями")
        val track = Track(
            id = 1,
            title = "Track",
            artist = "Artist",
            artistId = 1,
            albumId = 1,
            albumTitle = "Album",
            duration = "0:00",
            cover = ""
        )
        println("  Создание: Track с дефолтными значениями")

        assertFalse(track.isLiked)
        assertNull(track.filepath)
        assertNull(track.fileUrl)
        println("  ✓ Тест пройден успешно: дефолтные значения применены")
    }

    @Test
    fun `Track позволяет изменять isLiked`() {
        println("\n[TEST] Track позволяет изменять isLiked")
        val track = Track(
            id = 1,
            title = "Track",
            artist = "Artist",
            artistId = 1,
            albumId = 1,
            albumTitle = "Album",
            duration = "0:00",
            cover = "",
            isLiked = false
        )
        println("  Подготовка: Track с isLiked=false")

        track.isLiked = true
        println("  Выполнение: изменение isLiked на true")

        assertTrue(track.isLiked)
        println("  ✓ Тест пройден успешно: isLiked изменен корректно")
    }

    @Test
    fun `Artist создается с корректными значениями`() {
        println("\n[TEST] Artist создается с корректными значениями")
        val artist = Artist(
            id = 1,
            name = "Test Artist",
            followers = "1000",
            image = "avatar.jpg",
            isVerified = true,
            isFollowing = true,
            bio = "Test bio",
            firstTrackFilepath = "/path/to/track.mp3",
            firstTrackFileUrl = "content://media/track.mp3"
        )
        println("  Создание: Artist(id=1, name='Test Artist')")
        assertEquals(1, artist.id)
        assertEquals("Test Artist", artist.name)
        assertEquals("1000", artist.followers)
        assertEquals("avatar.jpg", artist.image)
        assertTrue(artist.isVerified)
        assertTrue(artist.isFollowing)
        assertEquals("Test bio", artist.bio)
        assertEquals("/path/to/track.mp3", artist.firstTrackFilepath)
        assertEquals("content://media/track.mp3", artist.firstTrackFileUrl)
        println("  ✓ Тест пройден успешно: все поля Artist корректны")
    }

    @Test
    fun `Artist создается с дефолтными значениями`() {
        println("\n[TEST] Artist создается с дефолтными значениями")
        val artist = Artist(
            id = 1,
            name = "Artist",
            followers = "0",
            image = "",
            isVerified = false,
            isFollowing = false,
            bio = ""
        )
        println("  Создание: Artist с дефолтными значениями")
        assertFalse(artist.isVerified)
        assertFalse(artist.isFollowing)
        assertNull(artist.firstTrackFilepath)
        assertNull(artist.firstTrackFileUrl)
        println("  ✓ Тест пройден успешно: дефолтные значения применены")
    }

    @Test
    fun `Artist позволяет изменять isFollowing`() {
        println("\n[TEST] Artist позволяет изменять isFollowing")
        val artist = Artist(
            id = 1,
            name = "Artist",
            followers = "0",
            image = "",
            isVerified = false,
            isFollowing = false,
            bio = ""
        )
        println("  Подготовка: Artist с isFollowing=false")
        artist.isFollowing = true
        println("  Выполнение: изменение isFollowing на true")

        assertTrue(artist.isFollowing)
        println("  ✓ Тест пройден успешно: isFollowing изменен корректно")
    }

    @Test
    fun `Album создается с корректными значениями`() {
        println("\n[TEST] Album создается с корректными значениями")
        val album = Album(
            id = 1,
            title = "Test Album",
            artist = "Test Artist",
            artistId = 10,
            year = 2023,
            cover = "cover.jpg",
            trackIds = listOf(1, 2, 3),
            firstTrackFilepath = "/path/to/track.mp3",
            firstTrackFileUrl = "content://media/track.mp3"
        )
        println("  Создание: Album(id=1, title='Test Album', trackIds=3)")
        assertEquals(1, album.id)
        assertEquals("Test Album", album.title)
        assertEquals("Test Artist", album.artist)
        assertEquals(10, album.artistId)
        assertEquals(2023, album.year)
        assertEquals("cover.jpg", album.cover)
        assertEquals(3, album.trackIds.size)
        assertEquals(listOf(1, 2, 3), album.trackIds)
        assertEquals("/path/to/track.mp3", album.firstTrackFilepath)
        assertEquals("content://media/track.mp3", album.firstTrackFileUrl)
        println("  ✓ Тест пройден успешно: все поля Album корректны")
    }

    @Test
    fun `Album создается с пустым списком треков`() {
        println("\n[TEST] Album создается с пустым списком треков")
        val album = Album(
            id = 1,
            title = "Empty Album",
            artist = "Artist",
            artistId = 1,
            year = 2024,
            cover = "",
            trackIds = emptyList()
        )
        println("  Создание: Album с пустым списком треков")
        assertTrue(album.trackIds.isEmpty())
        assertNull(album.firstTrackFilepath)
        assertNull(album.firstTrackFileUrl)
        println("  ✓ Тест пройден успешно: пустой список треков обработан")
    }

    @Test
    fun `Playlist создается с корректными значениями`() {
        println("\n[TEST] Playlist создается с корректными значениями")
        val playlist = Playlist(
            id = 1,
            name = "Test Playlist",
            cover = "cover.jpg",
            trackIds = listOf(1, 2, 3, 4, 5),
            isUserCreated = true
        )
        println("  Создание: Playlist(id=1, name='Test Playlist', trackIds=5)")
        assertEquals(1, playlist.id)
        assertEquals("Test Playlist", playlist.name)
        assertEquals("cover.jpg", playlist.cover)
        assertEquals(5, playlist.trackIds.size)
        assertEquals(listOf(1, 2, 3, 4, 5), playlist.trackIds)
        assertTrue(playlist.isUserCreated)
        println("  ✓ Тест пройден успешно: все поля Playlist корректны")
    }

    @Test
    fun `Playlist создается с пустым списком треков`() {
        println("\n[TEST] Playlist создается с пустым списком треков")
        val playlist = Playlist(
            id = 1,
            name = "Empty Playlist",
            cover = "",
            trackIds = emptyList(),
            isUserCreated = false
        )
        println("  Создание: Playlist с пустым списком треков")
        assertTrue(playlist.trackIds.isEmpty())
        assertFalse(playlist.isUserCreated)
        println("  ✓ Тест пройден успешно: пустой список треков обработан")
    }

    @Test
    fun `все модели данных являются data классами`() {
        println("\n[TEST] все модели данных являются data классами")
        val track1 = Track(
            id = 1,
            title = "Track",
            artist = "Artist",
            artistId = 1,
            albumId = 1,
            albumTitle = "Album",
            duration = "0:00",
            cover = ""
        )
        val track2 = Track(
            id = 1,
            title = "Track",
            artist = "Artist",
            artistId = 1,
            albumId = 1,
            albumTitle = "Album",
            duration = "0:00",
            cover = ""
        )
        println("  Подготовка: два одинаковых Track объекта")
        assertEquals(track1, track2)
        assertEquals(track1.hashCode(), track2.hashCode())
        println("  ✓ Тест пройден успешно: модели сравниваются по значению")
    }

    @Test
    fun `модели данных корректно копируются`() {
        println("\n[TEST] модели данных корректно копируются")
        val originalTrack = Track(
            id = 1,
            title = "Original",
            artist = "Artist",
            artistId = 1,
            albumId = 1,
            albumTitle = "Album",
            duration = "3:00",
            cover = "cover.jpg",
            isLiked = false
        )
        println("  Подготовка: оригинальный Track")
        val copiedTrack = originalTrack.copy(
            title = "Copied",
            isLiked = true
        )
        println("  Выполнение: копирование с изменением полей")
        assertEquals("Copied", copiedTrack.title)
        assertTrue(copiedTrack.isLiked)
        assertEquals(originalTrack.id, copiedTrack.id)
        assertEquals(originalTrack.artist, copiedTrack.artist)
        assertEquals(originalTrack.duration, copiedTrack.duration)
        println("  ✓ Тест пройден успешно: копирование работает корректно")
    }
}