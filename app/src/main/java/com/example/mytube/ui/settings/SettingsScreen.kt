package com.example.mytube.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mytube.PrzykladoweDane
import com.example.mytube.R
import com.example.mytube.model.Category
import com.example.mytube.ui.theme.MyTubeTheme
import com.example.mytube.ui.theme.TekstLink
import com.example.mytube.ui.wspolne.PrzyciskKolko
import kotlin.math.roundToInt

/**
 * PANEL FILTROWANIA.
 *
 * Ekran jest BEZSTANOWY: dostaje gotowe wartości ustawień i funkcje,
 * które ma wywołać, gdy użytkownik coś przestawi.
 *
 * Układ od góry: kategorie jako małe chipy, karta HardBlock z przełącznikiem
 * i suwakiem czasu, dwa przejścia na inne ekrany.
 *
 * @param categories        wszystkie kategorie wraz z informacją o wyborze
 * @param isHardBlockActive czy blokada jest w tej chwili włączona
 * @param timerMinutes      wybrany czas trwania blokady
 * @param onToggleCategory  kliknięcie chipa kategorii, przekazuje jej numer
 * @param onSetTimerMinutes przesunięcie suwaka, przekazuje liczbę minut
 * @param onSetHardBlock    przestawienie przełącznika
 * @param onOpenSaved       kliknięcie pozycji „Do obejrzenia"
 * @param onOpenHistory     kliknięcie pozycji Historia
 * @param onBack            kliknięcie strzałki wstecz
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    categories: List<Category>,
    isHardBlockActive: Boolean,
    timerMinutes: Int,
    onToggleCategory: (Long) -> Unit,
    onSetTimerMinutes: (Int) -> Unit,
    onSetHardBlock: (Boolean) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {

        // ---------- GÓRNY RZĄD ----------

        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrzyciskKolko(
                ikona = Icons.AutoMirrored.Filled.ArrowBack,
                opis = stringResource(R.string.wroc),
                onClick = onBack
            )
            Text(
                text = stringResource(R.string.tytul_filtrow),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        // ---------- KATEGORIE ----------

        NaglowekSekcji(
            tekst = stringResource(R.string.sekcja_kategorie),
            odstepGorny = 24.dp
        )

        // FlowRow układa chipy w rzędzie i przenosi je do kolejnej linii,
        // gdy zabraknie miejsca. Zwykły Row wypchnąłby je poza ekran.
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                MalyChipKategorii(
                    tekst = category.name,
                    wybrany = category.isSelected,
                    onClick = { onToggleCategory(category.id) }
                )
            }
        }

        // ---------- HARDBLOCK ----------

        NaglowekSekcji(
            tekst = stringResource(R.string.sekcja_hardblock),
            odstepGorny = 28.dp
        )

        KartaHardBlock(
            isHardBlockActive = isHardBlockActive,
            timerMinutes = timerMinutes,
            onSetTimerMinutes = onSetTimerMinutes,
            onSetHardBlock = onSetHardBlock
        )

        // ---------- PRZEJŚCIA NA INNE EKRANY ----------

        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PozycjaMenu(
                ikona = Icons.Default.Bookmark,
                tekst = stringResource(R.string.do_obejrzenia),
                tloIkony = MaterialTheme.colorScheme.primaryContainer,
                kolorIkony = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = onOpenSaved
            )

            PozycjaMenu(
                ikona = Icons.Default.History,
                tekst = stringResource(R.string.historia),
                tloIkony = MaterialTheme.colorScheme.tertiaryContainer,
                kolorIkony = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = onOpenHistory
            )
        }
    }
}

/**
 * KARTA HARDBLOCK: przełącznik blokady i suwak jej czasu.
 *
 * Switch i Slider działają tak samo jak pole tekstowe: nie pamiętają swojego
 * położenia, tylko pokazują to, co dostały, i zgłaszają zmianę na zewnątrz.
 */
@Composable
private fun KartaHardBlock(
    isHardBlockActive: Boolean,
    timerMinutes: Int,
    onSetTimerMinutes: (Int) -> Unit,
    onSetHardBlock: (Boolean) -> Unit
) {
    val ksztalt = RoundedCornerShape(24.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp)
            .clip(ksztalt)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, ksztalt)
            .padding(20.dp)
    ) {

        // Ikona tarczy, tytuł z opisem i przełącznik
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    text = if (isHardBlockActive) {
                        stringResource(R.string.hardblock_aktywny)
                    } else {
                        stringResource(R.string.hardblock_nieaktywny)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.opis_hardblock),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Switch(
                checked = isHardBlockActive,
                onCheckedChange = onSetHardBlock
            )
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 20.dp)
        )

        // Czas blokady: podpis po lewej, wybrana wartość po prawej
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = stringResource(R.string.sekcja_timer),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.minut, timerMinutes),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TekstLink
            )
        }

        Slider(
            value = timerMinutes.toFloat(),
            onValueChange = { nowa ->
                // Suwak podaje liczbę zmiennoprzecinkową,
                // a ustawienie trzyma minuty jako liczbę całkowitą
                onSetTimerMinutes(nowa.roundToInt())
            },
            valueRange = 15f..120f,
            steps = 6,              // 8 możliwych wartości co 15 minut: 15, 30, ... 120
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline,
                // Kropki na torze ukryte, bo z nimi suwak wygląda na zatłoczony
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            modifier = Modifier.padding(top = 8.dp)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.minut, 15),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.minut, 120),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * MAŁY CHIP KATEGORII.
 *
 * Wybrany jest jasnoniebieski z ptaszkiem. Niewybrany ma tylko ramkę,
 * dzięki czemu stan widać nie tylko po kolorze.
 */
@Composable
private fun MalyChipKategorii(
    tekst: String,
    wybrany: Boolean,
    onClick: () -> Unit
) {
    val ksztalt = RoundedCornerShape(10.dp)

    // Wybrany dostaje tło, niewybrany ramkę. Reszta modyfikatora jest wspólna.
    val wyglad = if (wybrany) {
        Modifier.background(MaterialTheme.colorScheme.tertiaryContainer, ksztalt)
    } else {
        Modifier.border(1.dp, MaterialTheme.colorScheme.outline, ksztalt)
    }

    Row(
        modifier = Modifier
            .height(32.dp)
            .then(wyglad)
            .clip(ksztalt)
            .selectable(selected = wybrany, onClick = onClick, role = Role.Checkbox)
            .padding(start = if (wybrany) 8.dp else 12.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (wybrany) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .size(14.dp)
            )
        }
        Text(
            text = tekst,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (wybrany) {
                MaterialTheme.colorScheme.onTertiaryContainer
            } else {
                MaterialTheme.colorScheme.onBackground
            }
        )
    }
}

/** Nagłówek oddzielający sekcje panelu, wielkimi literami. */
@Composable
private fun NaglowekSekcji(
    tekst: String,
    odstepGorny: androidx.compose.ui.unit.Dp
) {
    Text(
        text = tekst.uppercase(),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = odstepGorny)
    )
}

/** Klikalny wiersz prowadzący na inny ekran. */
@Composable
private fun PozycjaMenu(
    ikona: ImageVector,
    tekst: String,
    tloIkony: Color,
    kolorIkony: Color,
    onClick: () -> Unit
) {
    val ksztalt = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(ksztalt)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, ksztalt)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tloIkony),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ikona,
                contentDescription = null,
                tint = kolorIkony
            )
        }
        Text(
            text = tekst,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ---------- PODGLĄDY ----------

@Preview(showBackground = true, name = "Panel, blokada włączona")
@Composable
private fun PodgladSettingsBlokada() {
    MyTubeTheme {
        SettingsScreen(
            categories = PrzykladoweDane.kategorie,
            isHardBlockActive = true,
            timerMinutes = 45,
            onToggleCategory = { },
            onSetTimerMinutes = { },
            onSetHardBlock = { },
            onOpenSaved = { },
            onOpenHistory = { },
            onBack = { }
        )
    }
}

@Preview(showBackground = true, name = "Panel, blokada wyłączona")
@Composable
private fun PodgladSettings() {
    MyTubeTheme {
        SettingsScreen(
            categories = PrzykladoweDane.kategorie,
            isHardBlockActive = false,
            timerMinutes = 90,
            onToggleCategory = { },
            onSetTimerMinutes = { },
            onSetHardBlock = { },
            onOpenSaved = { },
            onOpenHistory = { },
            onBack = { }
        )
    }
}
