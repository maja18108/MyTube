package com.example.mytube.model

/**
 * Zamiana liczb na teksty pokazywane na ekranie.
 *
 * To należy do warstwy ekranów, a nie do ViewModelu. ViewModel wystawia
 * surowe dane (liczbę sekund, liczbę wyświetleń), a to, czy wyświetli się
 * "1,2 mln" czy "1 234 567", jest decyzją wyglądu.
 */

/**
 * Zamienia liczbę sekund na zapis minutowy albo godzinowy.
 *
 * @param sekundy  czas trwania filmu
 * @return         "4:07" dla krótkiego filmu, "1:12:30" dla długiego
 */
fun sformatujCzas(sekundy: Int): String {
    val godziny = sekundy / 3600
    val minuty = (sekundy % 3600) / 60
    val reszta = sekundy % 60

    return if (godziny > 0) {
        String.format("%d:%02d:%02d", godziny, minuty, reszta)
    } else {
        String.format("%d:%02d", minuty, reszta)
    }
}

/**
 * Skraca liczbę wyświetleń do postaci czytelnej na małym ekranie.
 *
 * @param liczba  liczba wyświetleń albo polubień
 * @return        "892", "12 tys.", "1,2 mln"
 */
fun sformatujLiczbe(liczba: Long): String {
    return when {
        liczba >= 1_000_000 -> {
            val miliony = liczba / 100_000 / 10.0
            String.format("%.1f mln", miliony).replace('.', ',')
        }
        liczba >= 1_000 -> "${liczba / 1_000} tys."
        else -> liczba.toString()
    }
}
