package com.example.mytube.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Przypisanie kolorów z Color.kt do ról w Material 3.
 *
 * Ekrany sięgają po kolory przez MaterialTheme.colorScheme, np.
 * colorScheme.primaryContainer, a nie przez nazwy z Color.kt. Dzięki temu
 * zmiana wyglądu odbywa się wyłącznie w tym pliku i w Color.kt.
 */
private val JasnaPaleta = lightColorScheme(
    primary = Koral,
    onPrimary = Color.White,
    primaryContainer = KoralJasny,
    onPrimaryContainer = NaKoralJasnym,

    secondary = Losos,
    onSecondary = NaLososJasnym,
    secondaryContainer = LososJasny,
    onSecondaryContainer = NaLososJasnym,

    tertiary = NaNiebieskimJasnym,
    onTertiary = Color.White,
    tertiaryContainer = NiebieskiJasny,
    onTertiaryContainer = NaNiebieskimJasnym,

    background = TloEkranu,
    onBackground = Tekst,

    surface = Powierzchnia,
    onSurface = Tekst,
    surfaceVariant = PowierzchniaWariant,
    onSurfaceVariant = TekstDrugorzedny,

    outline = ObrysWyrazny,
    outlineVariant = ObrysDelikatny,

    error = TekstLink,
    onError = Color.White,
    errorContainer = KoralJasny,
    onErrorContainer = NaKoralJasnym
)

/**
 * Motyw aplikacji. Jest tylko jasny, bez wersji ciemnej.
 */
@Composable
fun MyTubeTheme(content: @Composable () -> Unit) {

    // Tło jest jasne, więc ikony na pasku stanu (zegar, bateria) muszą być
    // ciemne. Bez tego przy ciemnym motywie telefonu byłyby białe na jasnym.
    val widok = LocalView.current
    if (!widok.isInEditMode) {
        SideEffect {
            val okno = (widok.context as Activity).window
            WindowCompat.getInsetsController(okno, widok).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = JasnaPaleta,
        typography = Typography,   // z pliku Type.kt
        content = content
    )
}
