package com.example.mytube.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mytube.PrzykladoweDane
import com.example.mytube.ui.feed.FeedScreen
import com.example.mytube.ui.player.PlayerScreen
import com.example.mytube.ui.settings.SettingsScreen

/**
 * ADRESY EKRANÓW.
 */
object Trasy {

    const val FEED = "feed"
    const val USTAWIENIA = "ustawienia"

    /** Wzorzec adresu odtwarzacza. Fragment w klamrach to miejsce na numer filmu. */
    const val ODTWARZACZ = "odtwarzacz/{videoId}"

    /** Buduje gotowy adres odtwarzacza, na przykład "odtwarzacz/3". */
    fun odtwarzacz(videoId: Long): String {
        return "odtwarzacz/$videoId"
    }
}

/**
 * NAWIGACJA I TYMCZASOWE PODŁĄCZENIE EKRANÓW.
 *
 * Ten plik robi dwie rzeczy:
 *
 * 1. Przechodzenie między ekranami — to zostaje na stałe.
 * 2. Podaje ekranom dane i obsługuje kliknięcia — to jest TYMCZASOWE.
 *    Wszystko siedzi w pamięci, na zmiennych remember, żeby ekrany dało się
 *    uruchomić i poklikać. Po zamknięciu aplikacji zmiany znikają.
 *
 * Docelowo każdy ekran dostanie swój ViewModel i wtedy cały stan z tego pliku
 * znika. Zostaje samo NavHost z wywołaniami ekranów, a zamiast przekazywania
 * danych i funkcji ręcznie — jedna linijka odczytu z ViewModelu w każdym ekranie.
 *
 * Same ekrany są już na to gotowe: nie wiedzą, skąd biorą dane, więc podmiana
 * źródła nie zmieni w nich ani jednej linijki.
 */
@Composable
fun Nawigacja() {

    val kontroler = rememberNavController()

    // ---------- STAN TYMCZASOWY ----------
    // Zastępuje warstwę danych. Do wyrzucenia razem z pojawieniem się ViewModeli.

    var filmy by remember { mutableStateOf(PrzykladoweDane.filmy) }
    var kategorie by remember { mutableStateOf(PrzykladoweDane.kategorie) }
    var wybranaKategoria by remember { mutableStateOf<Long?>(null) }
    var blokadaWlaczona by remember { mutableStateOf(false) }
    var minutyBlokady by remember { mutableIntStateOf(45) }

    /** Odwraca stan zapisu filmu o podanym numerze. */
    fun przelaczZapis(videoId: Long) {
        filmy = filmy.map { film ->
            if (film.id == videoId) {
                film.copy(isSaved = !film.isSaved)
            } else {
                film
            }
        }
    }

    NavHost(
        navController = kontroler,
        startDestination = Trasy.FEED
    ) {

        // ---------- LISTA POPULARNYCH ----------
        composable(route = Trasy.FEED) {

            // Filtrowanie listy. Docelowo robi to zapytanie do bazy,
            // a ekran dostaje gotowy wynik.
            val widoczneFilmy = filmy
                .filter { film -> film.feedPosition != null }
                .filter { film -> wybranaKategoria == null || film.categoryId == wybranaKategoria }
                .filter { film -> !blokadaWlaczona || film.isProductive == true }
                .sortedBy { film -> film.feedPosition }

            FeedScreen(
                videos = widoczneFilmy,
                categories = kategorie.filter { kategoria -> kategoria.isSelected },
                activeCategoryId = wybranaKategoria,
                isRefreshing = false,
                errorMessage = null,
                onRefresh = { },
                onSelectCategory = { id -> wybranaKategoria = id },
                onToggleSaved = { id -> przelaczZapis(id) },
                onVideoClick = { videoId ->
                    kontroler.navigate(Trasy.odtwarzacz(videoId))
                },
                onSearchClick = {
                    // MIEJSCE NA EKRAN WYSZUKIWANIA
                },
                onSettingsClick = {
                    kontroler.navigate(Trasy.USTAWIENIA)
                }
            )
        }

        // ---------- ODTWARZACZ ----------
        composable(
            route = Trasy.ODTWARZACZ,
            arguments = listOf(
                navArgument("videoId") {
                    // Typ pilnuje, żeby z adresu "odtwarzacz/3" powstała
                    // liczba 3, a nie tekst "3"
                    type = NavType.LongType
                }
            )
        ) { wpisNaStosie ->

            // Odczyt numeru filmu przekazanego przez nawigację.
            // Docelowo robi to PlayerViewModel przez SavedStateHandle
            // i ten fragment stąd znika.
            val videoId = wpisNaStosie.arguments?.getLong("videoId") ?: 0L
            val film = filmy.firstOrNull { it.id == videoId }

            // Stan należący wyłącznie do wyglądu tego ekranu
            var opisRozwiniety by remember { mutableStateOf(false) }
            var pelnyEkran by remember { mutableStateOf(false) }

            // Nazwa kategorii filmu, pokazywana na ekranie odtwarzacza.
            // Docelowo dostarcza ją PlayerViewModel.
            val nazwaKategorii = kategorie.firstOrNull { it.id == film?.categoryId }?.name

            PlayerScreen(
                video = film,
                categoryName = nazwaKategorii,
                startPositionSeconds = film?.lastPositionSeconds ?: 0,
                isDescriptionExpanded = opisRozwiniety,
                isFullscreen = pelnyEkran,
                onToggleDescription = { opisRozwiniety = !opisRozwiniety },
                onToggleFullscreen = { pelnyEkran = !pelnyEkran },
                onToggleSaved = { przelaczZapis(videoId) },
                onBack = { kontroler.popBackStack() }
            )
        }

        // ---------- PANEL FILTROWANIA ----------
        composable(route = Trasy.USTAWIENIA) {

            SettingsScreen(
                categories = kategorie,
                isHardBlockActive = blokadaWlaczona,
                timerMinutes = minutyBlokady,
                onToggleCategory = { id ->
                    kategorie = kategorie.map { kategoria ->
                        if (kategoria.id == id) {
                            kategoria.copy(isSelected = !kategoria.isSelected)
                        } else {
                            kategoria
                        }
                    }
                },
                onSetTimerMinutes = { minuty -> minutyBlokady = minuty },
                onSetHardBlock = { wlaczona -> blokadaWlaczona = wlaczona },
                onOpenSaved = {
                    // MIEJSCE NA EKRAN „DO OBEJRZENIA"
                },
                onOpenHistory = {
                    // MIEJSCE NA EKRAN HISTORII
                },
                onBack = { kontroler.popBackStack() }
            )
        }
    }
}
