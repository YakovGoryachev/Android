package com.example.courseworkandroid.data

object MusicData {
    val tracks = listOf(
        Track(1, "Blinding Lights", "The Weeknd", 1, 1, "After Hours", "3:20", "neon-city-lights-album-cover.jpg", true),
        Track(2, "Shape of You", "Ed Sheeran", 2, 2, "÷ (Divide)", "3:53", "orange-geometric-album-cover.jpg", false),
        Track(3, "Dance Monkey", "Tones and I", 7, 7, "The Kids Are Coming", "3:29", "colorful-dance-album-cover.jpg", true),
        Track(4, "Someone You Loved", "Lewis Capaldi", 8, 8, "Divinely Uninspired", "3:02", "emotional-blue-album-cover.jpg", false),
        Track(5, "Bad Guy", "Billie Eilish", 3, 5, "When We All Fall Asleep", "3:14", "green-dark-aesthetic-album-cover.jpg", true),
        Track(6, "Watermelon Sugar", "Harry Styles", 5, 4, "Fine Line", "2:54", "summer-colorful-album-cover.jpg", false),
        Track(7, "Levitating", "Dua Lipa", 4, 3, "Future Nostalgia", "3:23", "disco-space-album-cover.jpg", true),
        Track(8, "Peaches", "Justin Bieber", 9, 9, "Justice", "3:18", "peach-pink-album-cover.jpg", false),
        Track(9, "Save Your Tears", "The Weeknd", 1, 1, "After Hours", "3:35", "neon-city-lights-album-cover.jpg", true),
        Track(10, "Heartless", "The Weeknd", 1, 1, "After Hours", "3:18", "neon-city-lights-album-cover.jpg", false),
        Track(11, "Don't Start Now", "Dua Lipa", 4, 3, "Future Nostalgia", "3:03", "disco-space-album-cover.jpg", true),
        Track(12, "Physical", "Dua Lipa", 4, 3, "Future Nostalgia", "3:13", "disco-space-album-cover.jpg", false),
    )

    val artists = listOf(
        Artist(1, "The Weeknd", "85.2M", "male-singer-dark-aesthetic-portrait.jpg", true, true, "Abel Makkonen Tesfaye, известный как The Weeknd — канадский певец, автор песен и продюсер."),
        Artist(2, "Ed Sheeran", "78.4M", "male-singer-red-hair-portrait.jpg", true, false, "Эдвард Кристофер Ширан — английский певец, автор песен и музыкант."),
        Artist(3, "Billie Eilish", "62.1M", "female-singer-green-hair-portrait.jpg", true, true, "Билли Айлиш Пайрат Бэрд О'Коннелл — американская певица и автор песен."),
        Artist(4, "Dua Lipa", "55.8M", "female-singer-glamour-portrait.jpg", true, false, "Дуа Липа — английская певица и автор песен албанского происхождения."),
        Artist(5, "Harry Styles", "52.3M", "male-singer-stylish-portrait.jpg", true, false, "Гарри Эдвард Стайлс — английский певец, автор песен и актёр."),
        Artist(6, "Taylor Swift", "89.7M", "female-singer-blonde-portrait.jpg", true, true, "Тейлор Элисон Свифт — американская певица, автор песен и продюсер."),
    )

    val albums = listOf(
        Album(1, "After Hours", "The Weeknd", 1, 2020, "neon-red-city-album-cover.jpg", listOf(1, 9, 10)),
        Album(2, "÷ (Divide)", "Ed Sheeran", 2, 2017, "orange-geometric-album-cover.jpg", listOf(2)),
        Album(3, "Future Nostalgia", "Dua Lipa", 4, 2020, "disco-space-album-cover.jpg", listOf(7, 11, 12)),
        Album(4, "Fine Line", "Harry Styles", 5, 2019, "summer-colorful-album-cover.jpg", listOf(6)),
        Album(5, "Happier Than Ever", "Billie Eilish", 3, 2021, "green-dark-aesthetic-album-cover.jpg", listOf(5)),
        Album(6, "Midnights", "Taylor Swift", 6, 2022, "emotional-blue-album-cover.jpg", emptyList()),
    )

    val playlists = listOf(
        Playlist(1, "Мои любимые", "heart-playlist-cover.jpg", listOf(1, 5, 7), true),
        Playlist(2, "Для тренировки", "workout-gym-playlist.jpg", listOf(3, 7, 11, 12), true),
        Playlist(3, "Вечерний чилл", "chill-evening-relaxing-playlist.jpg", listOf(4, 6, 8), true),
        Playlist(4, "Хиты 2020", "2020-hits-music-playlist.jpg", listOf(1, 7, 9, 11), false),
    )
}
