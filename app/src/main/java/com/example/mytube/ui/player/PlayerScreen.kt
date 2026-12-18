package com.example.mytube.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mytube.PrzykladoweDane
import com.example.mytube.R
import com.example.mytube.model.Video
import com.example.mytube.model.sformatujCzas
import com.example.mytube.model.sformatujLiczbe
import com.example.mytube.ui.theme.Losos
import com.example.mytube.ui.theme.MyTubeTheme
import com.example.mytube.ui.theme.Tekst
import com.example.mytube.ui.theme.TekstLink
import com.example.mytube.ui.wspolne.PoleOdtwarzacza
import com.example.mytube.ui.wspolne.PrzyciskKolko
import com.example.mytube.ui.wspolne.SzaryPlaceholder

/**
 * EKRAN ODTWARZACZA.
 *
 * Ekran jest BEZSTANOWY: dostaje film, nazwę jego kategorii i wartości
 * opisujące, jak ma w tej chwili wyglądać, plus funkcje do wywołania po kliknięciu.
 *
 * Układ od góry: pole odtwarzacza, tytuł z liczbą wyświetleń, kanał z kategorią,
 * przycisk zapisu, opis, który się rozwija.
 *
 * @param video                   film do pokazania, null w trakcie wczytywania
 * @param categoryName            nazwa kategorii filmu, null gdy jej nie ma
 * @param startPositionSeconds    moment, od którego film ma ruszyć
 * @param isDescriptionExpanded   opis rozwinięty albo zwinięty do trzech linijek
 * @param isFullscreen            tryb pełnoekranowy
 * @param onToggleDescription     kliknięcie w opis
 * @param onToggleFullscreen      kliknięcie ikony pełnego ekranu
 * @param onToggleSaved           kliknięcie przycisku zapisu
 * @param onBack                  kliknięcie strzałki wstecz
 */
@Composable
fun PlayerScreen(
    video: Video?,
    categoryName: String?,
    startPositionSeconds: Int,
    isDescriptionExpanded: Boolean,
    isFullscreen: Boolean,
    onToggleDescription: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleSaved: () -> Unit,
    onBack: () -> Unit
) {

    // WARIANT 1: dane jeszcze nie przyszły z bazy
    if (video == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.laduje),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
        return
    }

    // WARIANT 2: pełny ekran, widać wyłącznie odtwarzacz
    if (isFullscreen) {
        ObszarOdtwarzacza(
            startPositionSeconds = startPositionSeconds,
            durationSeconds = video.durationSeconds,
            isFullscreen = true,
            onToggleFullscreen = onToggleFullscreen,
            onBack = null,                      // w pełnym ekranie nie ma strzałki wstecz
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    // WARIANT 3: układ pionowy
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            // Opis bywa długi, więc cała zawartość pod odtwarzaczem
            // musi dać się przewinąć.
            .verticalScroll(rememberScrollState())
    ) {

        ObszarOdtwarzacza(
            startPositionSeconds = startPositionSeconds,
            durationSeconds = video.durationSeconds,
            isFullscreen = false,
            onToggleFullscreen = onToggleFullscreen,
            onBack = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp)) {

            Text(
                text = video.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 28.sp
                ),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = stringResource(
                    R.string.liczba_wyswietlen,
                    sformatujLiczbe(video.viewCount)
                ),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            // KANAŁ I KATEGORIA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Zdjęcie kanału: model Video nie ma jeszcze jego adresu
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SzaryPlaceholder)
                )

                Text(
                    text = video.channelTitle,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                )

                // Kategoria pokazuje się tylko tu, na ekranie filmu, a nie na liście.
                // Gdy nazwy nie ma (null), element w ogóle nie powstaje.
                if (categoryName != null) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            // PRZYCISK ZAPISU
            Button(
                onClick = onToggleSaved,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = if (video.isSaved) {
                        Icons.Default.Bookmark
                    } else {
                        Icons.Default.BookmarkBorder
                    },
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (video.isSaved) {
                        stringResource(R.string.na_liscie)
                    } else {
                        stringResource(R.string.zapisz_film)
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // OPIS — kliknięcie w całą kartę rozwija i zwija
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onToggleDescription() }
                    .padding(16.dp)
            ) {
                Text(
                    text = video.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    // Tu jest cały mechanizm rozwijania: zwinięty opis ma limit
                    // trzech linijek, rozwinięty nie ma limitu żadnego.
                    maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isDescriptionExpanded) {
                            stringResource(R.string.pokaz_mniej)
                        } else {
                            stringResource(R.string.pokaz_wiecej)
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TekstLink
                    )
                    Icon(
                        imageVector = if (isDescriptionExpanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription = null,
                        tint = TekstLink,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(18.dp)
                    )
                }
            }
        }
    }
}

/**
 * OBSZAR ODTWARZACZA.
 *
 * Na razie ciemne pole z przyciskiem play, czasem i paskiem postępu.
 * Docelowo odtwarzacz z biblioteki android-youtube-player, osadzony przez AndroidView.
 *
 * @param startPositionSeconds  moment, od którego film ma ruszyć, pokazany też na pasku
 * @param durationSeconds       długość filmu
 * @param isFullscreen          decyduje, którą ikonę pokazać w rogu
 * @param onBack                strzałka wstecz w lewym górnym rogu, null ją ukrywa
 */
@Composable
private fun ObszarOdtwarzacza(
    startPositionSeconds: Int,
    durationSeconds: Int,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    // Jaka część filmu jest już za nami, liczba od 0 do 1
    val postep = if (durationSeconds > 0) {
        (startPositionSeconds.toFloat() / durationSeconds).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = modifier.background(PoleOdtwarzacza)
    ) {

        // Przycisk play na środku
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFF8F5).copy(alpha = 0.95f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = TekstLink,
                modifier = Modifier.size(36.dp)
            )
        }

        if (onBack != null) {
            PrzyciskKolko(
                ikona = Icons.AutoMirrored.Filled.ArrowBack,
                opis = stringResource(R.string.wroc),
                onClick = onBack,
                tlo = Color(0xFFFFF8F5).copy(alpha = 0.9f),
                kolorIkony = Tekst,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
        }

        // Czas
        Text(
            text = "${sformatujCzas(startPositionSeconds)} / ${sformatujCzas(durationSeconds)}",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 34.dp)
        )

        // Pełny ekran
        IconButton(
            onClick = onToggleFullscreen,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 22.dp)
        ) {
            Icon(
                imageVector = if (isFullscreen) {
                    Icons.Default.FullscreenExit
                } else {
                    Icons.Default.Fullscreen
                },
                contentDescription = if (isFullscreen) {
                    stringResource(R.string.wyjdz_z_pelnego_ekranu)
                } else {
                    stringResource(R.string.pelny_ekran)
                },
                tint = Color.White
            )
        }

        // Pasek postępu: tor i wypełnienie
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.35f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(postep)       // szerokość jako ułamek toru
                    .height(4.dp)
                    .background(Losos)
            )
        }
    }
}

// ---------- PODGLĄDY ----------

@Preview(showBackground = true, name = "Odtwarzacz, opis zwinięty")
@Composable
private fun PodgladPlayer() {
    MyTubeTheme {
        PlayerScreen(
            video = PrzykladoweDane.filmy[1],
            categoryName = "Edukacja",
            startPositionSeconds = 412,
            isDescriptionExpanded = false,
            isFullscreen = false,
            onToggleDescription = { },
            onToggleFullscreen = { },
            onToggleSaved = { },
            onBack = { }
        )
    }
}

@Preview(showBackground = true, name = "Odtwarzacz, opis rozwinięty")
@Composable
private fun PodgladPlayerRozwiniety() {
    MyTubeTheme {
        PlayerScreen(
            video = PrzykladoweDane.filmy[0],
            categoryName = "Edukacja",
            startPositionSeconds = 0,
            isDescriptionExpanded = true,
            isFullscreen = false,
            onToggleDescription = { },
            onToggleFullscreen = { },
            onToggleSaved = { },
            onBack = { }
        )
    }
}

@Preview(showBackground = true, name = "Wczytywanie")
@Composable
private fun PodgladPlayerLadowanie() {
    MyTubeTheme {
        PlayerScreen(
            video = null,
            categoryName = null,
            startPositionSeconds = 0,
            isDescriptionExpanded = false,
            isFullscreen = false,
            onToggleDescription = { },
            onToggleFullscreen = { },
            onToggleSaved = { },
            onBack = { }
        )
    }
}
