package com.example.courseworkandroid.data

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val artistId: Int,
    val albumId: Int,
    val albumTitle: String,
    val duration: String,
    val cover: String,
    var isLiked: Boolean = false,
    val filepath: String? = null,
    val fileUrl: String? = null
)

data class Artist(
    val id: Int,
    val name: String,
    val followers: String,
    val image: String,
    val isVerified: Boolean,
    var isFollowing: Boolean,
    val bio: String,
    val firstTrackFilepath: String? = null,
    val firstTrackFileUrl: String? = null
)

data class Album(
    val id: Int,
    val title: String,
    val artist: String,
    val artistId: Int,
    val year: Int,
    val cover: String,
    val trackIds: List<Int>,
    val firstTrackFilepath: String? = null,
    val firstTrackFileUrl: String? = null
)

data class Playlist(
    val id: Int,
    val name: String,
    val cover: String,
    val trackIds: List<Int>,
    val isUserCreated: Boolean
)
