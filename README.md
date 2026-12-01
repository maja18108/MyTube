# Nazwa aplikacji

Aplikacja mobilna na platformę Android (Kotlin, Jetpack Compose) do przeglądania filmów z YouTube z filtrem produktywności. Projekt zaliczeniowy na kurs „Aplikacje mobilne na platformę Android".

## Funkcje
- Lista popularnych filmów z wybranych kategorii (region US), bez filmów krótszych niż ok. 3 minuty i bez filmów, których nie można osadzić
- Filtr produktywności (HardBlock) z timerem: po włączeniu widoczne są tylko filmy ocenione jako produktywne
- Wyszukiwarka z tymi samymi zasadami filtrowania
- Odtwarzacz osadzony w aplikacji, z wznawianiem od miejsca zatrzymania
- Lista „Do obejrzenia" i historia oglądania
- Praca offline na ostatnio pobranych danych
- Motyw jasny i ciemny

## Technologie
- Kotlin, Jetpack Compose
- Room (SQLite), SharedPreferences
- YouTube Data API v3


## Dane
- **Room:** tabele `video` (dane filmu, ocena produktywności, pozycja na liście, zapis, historia) i `category` (kategorie i ich wybór)
- **SharedPreferences:** `timer_minutes`, `block_until` (ustawienia HardBlock)

## Ograniczenia
- Brak logowania i funkcji wymagających konta Google
- Odtwarzanie wyłącznie przez osadzony odtwarzacz YouTube (bez odtwarzania w tle i pobierania)
- Aplikacja podlega dziennemu limitowi zapytań YouTube Data API
