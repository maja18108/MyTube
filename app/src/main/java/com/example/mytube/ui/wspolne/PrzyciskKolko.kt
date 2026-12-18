package com.example.mytube.ui.wspolne

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * OKRĄGŁY PRZYCISK Z IKONĄ.
 *
 * Używany w trzech miejscach: filtry i odświeżanie na liście, strzałka
 * wstecz w odtwarzaczu i w panelu filtrów.
 *
 * @param ikona         ikona w środku
 * @param opis          opis dla czytnika ekranu, ikona sama nic nie mówi
 * @param onClick       wywoływane po kliknięciu
 * @param tlo           kolor koła
 * @param kolorIkony    kolor ikony
 */
@Composable
fun PrzyciskKolko(
    ikona: ImageVector,
    opis: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tlo: Color = MaterialTheme.colorScheme.surfaceVariant,
    kolorIkony: Color = MaterialTheme.colorScheme.onBackground
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(tlo)
            .clickable(onClickLabel = opis, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ikona,
            contentDescription = opis,
            tint = kolorIkony
        )
    }
}
