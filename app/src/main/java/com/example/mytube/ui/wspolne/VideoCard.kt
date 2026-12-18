package com.example.mytube.ui.wspolne

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mytube.PrzykladoweDane
import com.example.mytube.R
import com.example.mytube.model.Video
import com.example.mytube.model.sformatujCzas
import com.example.mytube.model.sformatujLiczbe
import com.example.mytube.ui.theme.MyTubeTheme

/**
 * KARTA JEDNEGO FILMU.
 *
 * Element wspólny dla czterech ekranów: listy popularnych, wyników
 * wyszukiwania, listy „Do obejrzenia" i historii. Każdy z nich pokazuje
 * te same filmy, tylko z innego źródła, więc karta jest napisana raz.
 *
 * Układ jak w aplikacji YouTube na telefonie: duża miniatura na całą szerokość,
 * a pod nią w jednym rzędzie zdjęcie kanału, tytuł z podpisem i dwie ikony.
 *
 * Element jest BEZSTANOWY: dostaje film do wyświetlenia i funkcje do wywołania,
 * a decyzje podejmuje ten, kto go wywołał.
 *
 * @param video            film do wyświetlenia
 * @param onClick          wywoływane po kliknięciu karty
 * @param onToggleSaved    wywoływane po kliknięciu ikony zakładki
 * @param pokazZakladke    false ukrywa ikonę zakładki (przydatne w historii)
 * @param onMoreClick      wywoływane po kliknięciu trzech kropek
 * @param modifier         modyfikator podany z zewnątrz, zgodnie z konwencją
 */
@Composable
fun VideoCard(
    video: Video,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier,
    pokazZakladke: Boolean = true,
    onMoreClick: () -> Unit = { }
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {

        // MINIATURA z plakietką czasu trwania w prawym dolnym rogu
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)          // stały stosunek boków, jak na YouTube
                .clip(RoundedCornerShape(20.dp))
                .background(SzaryPlaceholder)   // widoczne, zanim obraz się wczyta
        ) {
            // AsyncImage pobiera obrazek z adresu URL w tle i sam go wyświetla,
            // gdy będzie gotowy. Pochodzi z biblioteki Coil.
            AsyncImage(
                model = video.thumbnailUrl,
                contentDescription = null,      // miniatura nic nie wnosi dla czytnika ekranu
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = sformatujCzas(video.durationSeconds),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2E2326).copy(alpha = 0.82f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // RZĄD POD MINIATURĄ
        Row(
            modifier = Modifier.padding(top = 12.dp, start = 2.dp),
            verticalAlignment = Alignment.Top
        ) {

            // Zdjęcie kanału. Model Video nie ma jeszcze adresu takiego zdjęcia,
            // więc jest szare koło. Gdy pole się pojawi, wystarczy w to miejsce
            // wstawić AsyncImage tak samo jak przy miniaturze.
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SzaryPlaceholder)
            )

            Column(
                modifier = Modifier
                    .weight(1f)                 // zajmij całe miejsce między kołem a ikonami
                    .padding(start = 12.dp, end = 4.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,               // długie tytuły nie rozpychają listy
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = video.channelTitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ZAKŁADKA — dodanie do listy „Do obejrzenia" albo usunięcie z niej
            if (pokazZakladke) {
                IconButton(
                    onClick = { onToggleSaved() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        // Dwie różne ikony zamiast jednej ze zmienianym kolorem:
                        // wypełniona oznacza film zapisany, obrysowana niezapisany
                        imageVector = if (video.isSaved) {
                            Icons.Default.Bookmark
                        } else {
                            Icons.Default.BookmarkBorder
                        },
                        contentDescription = if (video.isSaved) {
                            stringResource(R.string.usun_z_zapisanych)
                        } else {
                            stringResource(R.string.zapisz_film)
                        },
                        tint = if (video.isSaved) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onBackground
                        }
                    )
                }
            }

            // TRZY KROPKI
            IconButton(
                onClick = { onMoreClick() },
                modifier = Modifier.size(width = 32.dp, height = 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.wiecej_opcji),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun PodgladVideoCard() {
    MyTubeTheme {
        Column {
            VideoCard(
                video = PrzykladoweDane.filmy[0],
                onClick = { },
                onToggleSaved = { }
            )
            VideoCard(
                video = PrzykladoweDane.filmy[1],
                onClick = { },
                onToggleSaved = { }
            )
        }
    }
}
