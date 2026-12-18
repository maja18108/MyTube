# Wymagania funkcjonalne (wersja minimalna)

## Lista filmów

- **FR-01.** System pobiera z YouTube Data API popularne filmy z kilku kategorii zdefiniowanych w aplikacji dla regionu US.
- **FR-02.** System wyświetla filmy jako listę: miniatura, tytuł, kanał, liczba wyświetleń.
- **FR-03.** System pomija filmy krótsze niż ok. 3 minuty oraz filmy, których nie można osadzić.
- **FR-04.** Użytkownik odświeża listę przeciągnięciem w dół.
- **FR-05.** W przypadku błędu pobierania system wyświetla komunikat.
- **FR-06.** System zapisuje ostatnio pobraną listę lokalnie i wyświetla ją bez połączenia z internetem.
- **FR-07.** Użytkownik wybiera kategorie, z których pochodzi lista popularnych filmów.

## Filtr produktywności

- **FR-08.** System ocenia każdy film algorytmem produktywności jako produktywny albo nieprodukcyjny.
- **FR-09.** System zapisuje wynik oceny lokalnie i nie ocenia ponownie tego samego filmu.
- **FR-10.** Po włączeniu HardBlock system wyświetla wyłącznie filmy ocenione jako produktywne, zarówno na liście popularnych, jak i w wynikach wyszukiwania.
- **FR-11.** Użytkownik ustawia w Timerze czas trwania HardBlock, a po jego upływie blokada wyłącza się automatycznie.

## Wyszukiwarka

- **FR-12.** Użytkownik może wyszukać dowolną frazę, bez ograniczenia do kategorii.
- **FR-13.** Wyniki wyszukiwania podlegają tym samym zasadom filtrowania co lista popularnych filmów (pomijanie krótkich i nieosadzalnych filmów, filtr produktywności przy aktywnym HardBlock).
- **FR-14.** Użytkownik może wrócić z wyników wyszukiwania do listy popularnych filmów.

## Odtwarzacz

- **FR-15.** Wybór filmu otwiera ekran z osadzonym odtwarzaczem YouTube.
- **FR-16.** Ekran wyświetla tytuł, kanał, wyświetlenia, polubienia (lub myślnik, gdy niedostępne) i zwijany opis.
- **FR-17.** System zapisuje moment zatrzymania filmu i wznawia odtwarzanie od zapisanego momentu.

## Do obejrzenia

- **FR-18.** Użytkownik może dodać film do listy „Do obejrzenia" i usunąć go z niej, z listy filmów i z ekranu odtwarzacza.
- **FR-19.** System oznacza na liście filmów te, które są zapisane.
- **FR-20.** System udostępnia ekran „Do obejrzenia" z zapisanymi filmami, a wybór filmu otwiera odtwarzacz.
- **FR-21.** Zapisane filmy są przechowywane lokalnie i działają bez internetu.
- **FR-22.** Odświeżenie listy popularnych filmów nie usuwa zapisanych filmów.

## Historia

- **FR-23.** System zapisuje czas ostatniego oglądania każdego filmu.
- **FR-24.** System udostępnia ekran „History" z oglądanymi filmami, od ostatnio oglądanych, a wybór filmu otwiera odtwarzacz.

## Menu i wygląd

- **FR-25.** Pasek górny z polem wyszukiwania, przyciskiem odświeżania i menu: Categories, HardBlock, Timer, Saved, History.
- **FR-26.** Własny motyw kolorów, jasny i ciemny.

## Ograniczenia

- Brak logowania i funkcji wymagających konta Google.

# Model danych

Dane aplikacji są przechowywane w lokalnej bazie danych (Room / SQLite), a ustawienia w pamięci SharedPreferences.

## Baza danych (Room / SQLite)

### Tabela video

Filmy pobrane z YouTube Data API wraz z wynikiem oceny produktywności, pozycją na liście popularnych, stanem zapisu i historią oglądania.

### Tabela category

Kategorie zdefiniowane w aplikacji wraz z wyborem użytkownika.

## Ustawienia (SharedPreferences)

Ustawienia aplikacji przechowywane jako pary klucz–wartość, poza bazą danych.

- `timer_minutes` (Int): czas trwania blokady HardBlock wybrany w Timerze
- `block_until` (Long): znacznik czasu końca blokady, 0 gdy HardBlock wyłączony
- `allowed_categories` (List<Int>): kategorie dozwolone na czas blokady

## Relacje

- `video.category_id` → `category.id`
- Zbiór dostępnych kategorii jest zdefiniowany w kodzie aplikacji i zapisywany w tabeli `category`.
- Rekordy w `video` nie są usuwane, więc oceny, zapisane filmy i historia zostają po odświeżeniu listy.
- Film należy do bieżącej listy popularnych, gdy `feed_position` jest różne od `NULL`.
- Stan HardBlock wynika z wartości `block_until`: blokada jest aktywna, gdy `block_until` jest późniejsze niż bieżący czas.

## Operacje

# ViewModel

Aplikacja stosuje wzorzec MVVM. Każdy ekran ma własny ViewModel, który przechowuje stan ekranu, udostępnia go jako `StateFlow` i obsługuje akcje użytkownika. Dane ViewModel pobiera z repozytoriów (Room, YouTube Data API, SharedPreferences). Ekran obserwuje stan przez `collectAsStateWithLifecycle()` i przekazuje zdarzenia użytkownika do ViewModelu, który nie przechowuje referencji do elementów interfejsu.

## Zestawienie ViewModeli

## Repozytoria

## Przepływ danych

- Stan przepływa w jednym kierunku: repozytorium → ViewModel → ekran.
- Zdarzenia użytkownika przepływają w przeciwnym kierunku: ekran → ViewModel → repozytorium.
- Listy filmów pochodzą z zapytań Room zwracających `Flow`, które ViewModel przekształca w `StateFlow`. Zmiana w bazie (np. dodanie filmu do „Do obejrzenia") automatycznie odświeża wszystkie ekrany prezentujące ten film.
- Operacje sieciowe i zapisy do bazy są uruchamiane w `viewModelScope`.
- Stan HardBlock wynika z wartości `block_until`: blokada jest aktywna, gdy `block_until` jest późniejsze niż bieżący czas. `FeedViewModel` i `SearchViewModel` odczytują ten stan z `SettingsRepository` i na jego podstawie filtrują filmy nieprodukcyjne.
- `PlayerViewModel` otrzymuje identyfikator filmu jako argument nawigacji (`SavedStateHandle`).

# ViewModel

## Oznaczenia

- **Wejście:** stan należący do ekranu, np. czy trwa odświeżanie. Każda zmienna jest przechowywana w prywatnym `MutableStateFlow` (nazwa z podkreśleniem, np. `_isRefreshing`) i udostępniana widokowi jako `StateFlow` tylko do odczytu (np. `isRefreshing`).
- **Wyjście:** dane pochodzące z repozytoriów (Room, SharedPreferences). Repozytorium zwraca `Flow`, który ViewModel przekształca w `StateFlow` funkcją `stateIn` albo łączy z innymi strumieniami funkcją `combine`.
- **Metody:** operacje wywoływane przez widok w odpowiedzi na akcje użytkownika.

`Video` i `Category` to klasy odpowiadające tabelom `video` i `category`.

## Ekrany i ViewModele

### FeedViewModel

- **Ekran:** lista popularnych filmów z polem wyszukiwania, przyciskiem odświeżania i kategorii.
- **Zależności:** `VideoRepository`, `SettingsRepository`

#### Wejście

#### Wyjście

#### Metody

**Zachowanie:** przy utworzeniu wywołuje `refresh()`. `Flow` `videos` pochodzi z bazy, więc bez połączenia z internetem widoczna jest ostatnio zapisana lista.

### SearchViewModel

- **Ekran:** wyniki wyszukiwania.
- **Zależności:** `VideoRepository`, `SettingsRepository`

#### Wejście

#### Wyjście

#### Metody

**Zachowanie:** wyszukiwanie nie jest ograniczone do kategorii, a wyniki podlegają tym samym zasadom filtrowania co lista popularnych. Powrót do listy popularnych odbywa się przez nawigację wstecz.

### PlayerViewModel

- **Ekran:** odtwarzacz w układzie pionowym i pełnoekranowym.
- **Zależności:** `VideoRepository`, `SavedStateHandle`
- **Argument nawigacji:** `videoId: Long`

#### Wejście

#### Wyjście

#### Metody

**Zachowanie:** `savePosition` jest wywoływana przy pauzie i przy wyjściu z ekranu. Obrót urządzenia i przejście na pełny ekran nie przerywają odtwarzania, bo ViewModel zachowuje stan.

### SavedViewModel

- **Ekran:** lista „Do obejrzenia".
- **Zależności:** `VideoRepository`

#### Wejście

Brak.

#### Wyjście

#### Metody

**Zachowanie:** pusta lista powoduje wyświetlenie komunikatu. Wybór filmu otwiera odtwarzacz przez nawigację.

### HistoryViewModel

- **Ekran:** historia oglądania.
- **Zależności:** `VideoRepository`

#### Wejście

Brak.

#### Wyjście

#### Metody

Brak.

**Zachowanie:** pusta lista powoduje wyświetlenie komunikatu. Wybór filmu otwiera odtwarzacz przez nawigację, a film wznawia się od zapisanego momentu.

### SettingsViewModel

- **Ekran:** panel filtrowania wyświetlany nad listą popularnych filmów (Categories, HardBlock, Timer). Pozycje Saved i History w panelu otwierają osobne ekrany przez nawigację.
- **Zależności:** `SettingsRepository`

#### Wejście

Brak.

#### Wyjście

#### Metody

## Przepływ danych

- Widok odczytuje każdy `StateFlow` przez `collectAsStateWithLifecycle()` i wywołuje metody ViewModelu.
- Metody uruchamiają operacje repozytoriów w `viewModelScope`.
- Flowy z Room są przekształcane w `StateFlow` funkcją `stateIn` z parametrem `SharingStarted.WhileSubscribed(5000)`.
- Zmiana w bazie aktualizuje Flowy we wszystkich ViewModelach. Na przykład zapisanie filmu w odtwarzaczu zmienia ikonę zakładki na liście popularnych i dodaje film do ekranu „Do obejrzenia".

## Cykl życia

- ViewModel jest tworzony przy pierwszym otwarciu ekranu i zachowuje stan podczas zmiany konfiguracji (np. obrotu urządzenia).
- ViewModel jest usuwany po zdjęciu ekranu ze stosu nawigacji. Wywoływana jest wtedy metoda `onCleared()`, a zadania uruchomione w `viewModelScope` są anulowane.
- ViewModele otrzymują repozytoria przez konstruktor, dlatego są tworzone za pomocą fabryki (`ViewModelProvider.Factory`).
- Dane, które muszą przetrwać zamknięcie aplikacji, są przechowywane w Room i SharedPreferences, a nie w ViewModelu.
  
