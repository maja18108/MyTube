package com.example.mytube

import com.example.mytube.model.Category
import com.example.mytube.model.Video

/**
 * DANE ZASTĘPCZE.
 *
 * Istnieją po to, żeby ekrany dało się uruchomić i obejrzeć, zanim powstanie
 * baza i pobieranie z YouTube API. Nic poza ekranami z nich nie korzysta.
 *
 * Gdy warstwa danych będzie gotowa, ten plik można skasować w całości.
 * Ekrany tego nie zauważą, bo dostają listy z ViewModeli, a nie stąd.
 */
object PrzykladoweDane {

    val kategorie = listOf(
        Category(id = 27, name = "Edukacja", isSelected = true),
        Category(id = 28, name = "Nauka i technika", isSelected = true),
        Category(id = 26, name = "Poradniki", isSelected = true),
        Category(id = 25, name = "Wiadomości", isSelected = false),
        Category(id = 22, name = "Ludzie i blogi", isSelected = false)
    )

    val filmy = listOf(
        stworzFilm(
            id = 1,
            youtubeId = "dzUc9vrsldM",
            categoryId = 27,
            title = "Pełny kurs Kotlina dla początkujących",
            channel = "Philipp Lackner",
            views = 461_000,
            likes = 14_200,
            seconds = 11_510,
            productive = true,
            position = 0,
            saved = false
        ),
        stworzFilm(
            id = 2,
            youtubeId = "6_wK_Ud8--0",
            categoryId = 28,
            title = "Jetpack Compose od zera w 48 minut",
            channel = "Philipp Lackner",
            views = 521_000,
            likes = 18_900,
            seconds = 2_908,
            productive = true,
            position = 1,
            saved = true
        ),
        stworzFilm(
            id = 3,
            youtubeId = "bOd3wO0uFr8",
            categoryId = 28,
            title = "Baza danych Room w Androidzie — przewodnik",
            channel = "Philipp Lackner",
            views = 213_000,
            likes = 7_400,
            seconds = 2_839,
            productive = true,
            position = 2,
            saved = false
        ),
        stworzFilm(
            id = 4,
            youtubeId = "QSELS0H6aMg",
            categoryId = 26,
            title = "Jak zorganizować naukę, żeby cokolwiek z niej zostało",
            channel = "Nauka bez ściemy",
            views = 89_300,
            likes = 5_100,
            seconds = 1_042,
            productive = true,
            position = 3,
            saved = false
        ),
        stworzFilm(
            id = 5,
            youtubeId = "xh-AM7zipsE",
            categoryId = 22,
            title = "Zrobiłem sobie dzień bez telefonu i oto co się stało",
            channel = "Codzienny kanał",
            views = 1_240_000,
            likes = null,
            seconds = 743,
            productive = false,
            position = 4,
            saved = false
        ),
        stworzFilm(
            id = 6,
            youtubeId = "AIC_OFQ1r3k",
            categoryId = 25,
            title = "Co nowego w Androidzie — podsumowanie zmian",
            channel = "Android Weekly",
            views = 34_800,
            likes = 1_900,
            seconds = 603,
            productive = null,
            position = 5,
            saved = false
        )
    )

    /** Skraca tworzenie przykładowego filmu, żeby lista wyżej była czytelna. */
    private fun stworzFilm(
        id: Long,
        youtubeId: String,
        categoryId: Long,
        title: String,
        channel: String,
        views: Long,
        likes: Long?,
        seconds: Int,
        productive: Boolean?,
        position: Int,
        saved: Boolean
    ): Video {
        return Video(
            id = id,
            youtubeId = youtubeId,
            categoryId = categoryId,
            title = title,
            channelTitle = channel,
            thumbnailUrl = "https://i.ytimg.com/vi/$youtubeId/hqdefault.jpg",
            viewCount = views,
            likeCount = likes,
            description = "Opis filmu pobrany z YouTube Data API.\n\n" +
                "W tym miejscu znajdzie się pełny tekst opisu wraz z rozdziałami, " +
                "odnośnikami i wszystkim, co autor wpisał pod filmem. " +
                "Opis bywa długi, dlatego domyślnie jest zwinięty do trzech linijek " +
                "i rozwija się po kliknięciu.\n\n" +
                "0:00 Wstęp\n2:15 Pierwszy temat\n10:40 Drugi temat\n25:00 Podsumowanie",
            durationSeconds = seconds,
            isProductive = productive,
            checkedAt = if (productive != null) 1_765_000_000_000 else null,
            feedPosition = position,
            isSaved = saved,
            savedAt = if (saved) 1_765_000_000_000 else null,
            lastWatchedAt = if (id == 2L) 1_765_100_000_000 else null,
            lastPositionSeconds = if (id == 2L) 412 else 0
        )
    }
}
