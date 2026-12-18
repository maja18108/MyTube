package com.example.mytube.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mytube.PrzykladoweDane
import com.example.mytube.R
import com.example.mytube.model.Category
import com.example.mytube.model.Video
import com.example.mytube.ui.theme.MyTubeTheme
import com.example.mytube.ui.wspolne.PrzyciskKolko
import com.example.mytube.ui.wspolne.VideoCard

/**
 * EKRAN LISTY POPULARNYCH FILMÓW.
 *
 * Ekran jest BEZSTANOWY. Nie trzyma żadnych danych, nie pobiera ich i nie
 * decyduje, co się stanie po kliknięciu. Dostaje gotowe dane do wyświetlenia
 * i funkcje, które ma wywołać, gdy użytkownik czegoś dotknie.
 *
 * Układ od góry: rząd z filtrami, polem szukania i odświeżaniem, potem chipy
 * kategorii, potem lista kart z filmami.
 *
 * @param videos            filmy do wyświetlenia, już przefiltrowane
 * @param categories        kategorie pokazywane jako chipy
 * @param activeCategoryId  numer wybranej kategorii, null oznacza wszystkie
 * @param isRefreshing      true rysuje pasek postępu pod górnym rzędem
 * @param errorMessage      treść błędu albo null, gdy błędu nie ma
 * @param onVideoClick      kliknięcie filmu, przekazuje jego numer
 * @param onSearchClick     kliknięcie pola szukania
 * @param onSettingsClick   kliknięcie ikony filtrów
 */
@Composable
fun FeedScreen(
    videos: List<Video>,
    categories: List<Category>,
    activeCategoryId: Long?,
    isRefreshing: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onToggleSaved: (Long) -> Unit,
    onVideoClick: (Long) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()        // odsuwa zawartość od paska stanu i paska nawigacji
    ) {

        PasekGorny(
            onSettingsClick = onSettingsClick,
            onSearchClick = onSearchClick,
            onRefresh = onRefresh
        )

        // PASEK POSTĘPU — powstaje tylko w trakcie odświeżania
        if (isRefreshing) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        // CHIPY KATEGORII
        ChipyKategorii(
            categories = categories,
            activeCategoryId = activeCategoryId,
            onSelectCategory = onSelectCategory
        )

        // PASEK BŁĘDU — powstaje tylko wtedy, gdy errorMessage nie jest null
        if (errorMessage != null) {
            PasekBledu(
                tresc = errorMessage,
                onRetry = onRefresh
            )
        }

        if (videos.isEmpty()) {

            // WARIANT PUSTEJ LISTY
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.lista_pusta),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            // WARIANT Z FILMAMI
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
            ) {
                items(
                    items = videos,
                    key = { video -> video.id }   // stała tożsamość wiersza
                ) { video ->
                    VideoCard(
                        video = video,
                        onClick = { onVideoClick(video.id) },
                        onToggleSaved = { onToggleSaved(video.id) }
                    )
                }
            }
        }
    }
}

/**
 * GÓRNY RZĄD: filtry, pole szukania, odświeżanie.
 *
 * Pole szukania nie jest tu prawdziwym polem tekstowym. To klikalny kształt,
 * który otwiera osobny ekran wyszukiwania, więc nie ma w nim stanu.
 */
@Composable
private fun PasekGorny(
    onSettingsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        PrzyciskKolko(
            ikona = Icons.Default.FilterList,
            opis = stringResource(R.string.ustawienia),
            onClick = onSettingsClick
        )

        Row(
            modifier = Modifier
                .weight(1f)                     // pole szukania zajmuje całą wolną szerokość
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(
                    onClickLabel = stringResource(R.string.szukaj),
                    role = Role.Button,
                    onClick = onSearchClick
                )
                .padding(start = 20.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.szukaj_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,      // opis jest już na całym polu
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrzyciskKolko(
            ikona = Icons.Default.Refresh,
            opis = stringResource(R.string.odswiez),
            onClick = onRefresh
        )
    }
}

/**
 * POZIOMY PASEK CHIPÓW Z KATEGORIAMI.
 *
 * Pierwszy chip, z ikoną kompasu, oznacza brak filtra i odpowiada wartości null.
 * Pozostałe to kategorie wybrane przez użytkownika w panelu filtrowania.
 *
 * LazyRow, a nie Row, bo kategorii może być więcej, niż mieści się na ekranie,
 * i pasek ma się dać przewijać w bok.
 */
@Composable
private fun ChipyKategorii(
    categories: List<Category>,
    activeCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        // item() dodaje pojedynczy element, w odróżnieniu od items() dla listy
        item {
            ChipKategorii(
                wybrany = activeCategoryId == null,
                onClick = { onSelectCategory(null) },
                odstepPoziomy = 14.dp
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = stringResource(R.string.wszystkie_kategorie)
                )
            }
        }

        items(
            items = categories,
            key = { category -> category.id }
        ) { category ->
            ChipKategorii(
                wybrany = activeCategoryId == category.id,
                onClick = {
                    // Kliknięcie w już wybraną kategorię zdejmuje filtr.
                    // Dzięki temu nie trzeba celować w chip z kompasem.
                    if (activeCategoryId == category.id) {
                        onSelectCategory(null)
                    } else {
                        onSelectCategory(category.id)
                    }
                }
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * JEDEN CHIP KATEGORII.
 *
 * Wybrany ma jasnokoralowe tło, niewybrany jasnobeżowe. Zawartość (tekst albo
 * ikona) dostaje kolor dobrany do tła przez LocalContentColor, dzięki czemu
 * Text i Icon w środku nie muszą nic o kolorze wiedzieć.
 *
 * @param wybrany         czy chip jest aktualnie wybrany
 * @param odstepPoziomy   odstęp od krawędzi chipa do zawartości
 * @param zawartosc       to, co jest w środku chipa
 */
@Composable
private fun ChipKategorii(
    wybrany: Boolean,
    onClick: () -> Unit,
    odstepPoziomy: Dp = 16.dp,
    zawartosc: @Composable () -> Unit
) {
    val tlo = if (wybrany) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val kolorZawartosci = if (wybrany) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tlo)
            .selectable(selected = wybrany, onClick = onClick, role = Role.Tab)
            .padding(horizontal = odstepPoziomy),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides kolorZawartosci) {
            zawartosc()
        }
    }
}

/**
 * PASEK Z KOMUNIKATEM BŁĘDU I PRZYCISKIEM PONOWIENIA.
 */
@Composable
private fun PasekBledu(
    tresc: String,
    onRetry: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tresc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) {
                Text(text = stringResource(R.string.odswiez))
            }
        }
    }
}

// ---------- PODGLĄDY ----------

@Preview(showBackground = true, name = "Lista z filmami")
@Composable
private fun PodgladFeed() {
    MyTubeTheme {
        FeedScreen(
            videos = PrzykladoweDane.filmy,
            categories = PrzykladoweDane.kategorie.filter { it.isSelected },
            activeCategoryId = null,
            isRefreshing = false,
            errorMessage = null,
            onRefresh = { },
            onSelectCategory = { },
            onToggleSaved = { },
            onVideoClick = { },
            onSearchClick = { },
            onSettingsClick = { }
        )
    }
}

@Preview(showBackground = true, name = "Odświeżanie i błąd")
@Composable
private fun PodgladFeedBlad() {
    MyTubeTheme {
        FeedScreen(
            videos = PrzykladoweDane.filmy.take(2),
            categories = PrzykladoweDane.kategorie.filter { it.isSelected },
            activeCategoryId = 27,
            isRefreshing = true,
            errorMessage = "Brak połączenia z internetem. Widoczna jest ostatnio zapisana lista.",
            onRefresh = { },
            onSelectCategory = { },
            onToggleSaved = { },
            onVideoClick = { },
            onSearchClick = { },
            onSettingsClick = { }
        )
    }
}

@Preview(showBackground = true, name = "Pusta lista")
@Composable
private fun PodgladFeedPusty() {
    MyTubeTheme {
        FeedScreen(
            videos = emptyList(),
            categories = PrzykladoweDane.kategorie.filter { it.isSelected },
            activeCategoryId = null,
            isRefreshing = false,
            errorMessage = null,
            onRefresh = { },
            onSelectCategory = { },
            onToggleSaved = { },
            onVideoClick = { },
            onSearchClick = { },
            onSettingsClick = { }
        )
    }
}
