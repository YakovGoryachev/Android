package com.example.courseworkandroid.data

import com.example.courseworkandroid.database.entities.*

fun TrackEntity.toTrack(artistName: String = "Unknown", albumTitle: String = "Unknown"): Track {
    return Track(
        id = this.id,
        title = this.name,
        artist = artistName,
        artistId = 0, // TODO: Получать из связи
        albumId = this.albumId,
        albumTitle = albumTitle,
        duration = this.duration,
        cover = this.avatar ?: "",
        isLiked = false,
        filepath = this.filepath,
        fileUrl = this.fileUrl
    )
}

fun AlbumEntity.toAlbum(groupName: String = "Unknown"): Album {
    return Album(
        id = this.id,
        title = this.title,
        artist = groupName,
        artistId = 0, // TODO: Получать из связи
        year = this.year ?: 0, // Используем год из метаданных
        cover = this.photoUrl ?: "",
        trackIds = emptyList() // TODO: Получать из связи
    )
}

fun ArtistEntity.toArtist(): Artist {
    return Artist(
        id = this.id,
        name = this.name,
        followers = "0", // TODO: Считать из статистики
        image = this.avatarUrl ?: "",
        isVerified = false,
        isFollowing = false,
        bio = ""
    )
}

fun PlaylistEntity.toPlaylist(trackIds: List<Int> = emptyList()): Playlist {
    return Playlist(
        id = this.id,
        name = this.name,
        cover = this.photoUrl ?: "",
        trackIds = trackIds,
        isUserCreated = true
    )
}
