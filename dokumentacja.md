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
- **FR-18.** Użytkownik może dodać film do listy „Do obejrzenia” i usunąć go z niej, z listy filmów i z ekranu odtwarzacza.
- **FR-19.** System oznacza na liście filmów te, które są zapisane.
- **FR-20.** System udostępnia ekran „Do obejrzenia” z zapisanymi filmami, a wybór filmu otwiera odtwarzacz.
- **FR-21.** Zapisane filmy są przechowywane lokalnie i działają bez internetu.
- **FR-22.** Odświeżenie listy popularnych filmów nie usuwa zapisanych filmów.

## Historia
- **FR-23.** System zapisuje czas ostatniego oglądania każdego filmu.
- **FR-24.** System udostępnia ekran „History” z oglądanymi filmami, od ostatnio oglądanych, a wybór filmu otwiera odtwarzacz.

## Menu i wygląd
- **FR-25.** Pasek górny z polem wyszukiwania, przyciskiem odświeżania i menu: Categories, HardBlock, Timer, Saved, History.
- **FR-26.** Własny motyw kolorów, jasny i ciemny.

## Ograniczenia
- Brak logowania i funkcji wymagających konta Google.

---

# Model danych

Dane aplikacji są przechowywane w lokalnej bazie danych (Room / SQLite), a ustawienia w pamięci SharedPreferences.

## Baza danych (Room / SQLite)

### Tabela `video`
Filmy pobrane z YouTube Data API wraz z wynikiem oceny produktywności, pozycją na liście popularnych, stanem zapisu i historią oglądania.

| Atrybut | Typ | Null | Opis |
|---|---|---|---|
| `id` | Long | nie | Klucz główny, nadawany automatycznie |
| `youtube_id` | String | nie | Identyfikator filmu w YouTube (unikalny) |
| `category_id` | Long | nie | Kategoria filmu, klucz obcy do `category.id` |
| `title` | String | nie | Tytuł filmu |
| `channel_title` | String | nie | Nazwa kanału |
| `thumbnail_url` | String | nie | Adres miniatury |
| `view_count` | Long | nie | Liczba wyświetleń |
| `like_count` | Long | tak | Liczba polubień (brak, gdy ukryta) |
| `description` | String | nie | Opis filmu |
| `duration_seconds` | Int | nie | Czas trwania w sekundach |
| `is_productive` | Boolean | tak | Wynik oceny: true produktywny, false nieprodukcyjny, NULL nieoceniony |
| `checked_at` | Long | tak | Znacznik czasu oceny |
| `feed_position` | Int | tak | Pozycja na ostatnio pobranej liście popularnych, NULL gdy filmu nie ma na liście |
| `is_saved` | Boolean | nie | true gdy film jest na liście „Do obejrzenia” (domyślnie false) |
| `saved_at` | Long | tak | Znacznik czasu dodania do „Do obejrzenia” |
| `last_watched_at` | Long | tak | Znacznik czasu ostatniego oglądania, NULL gdy film nie był oglądany |
| `last_position_seconds` | Int | nie | Moment zatrzymania filmu w sekundach (domyślnie 0) |

### Tabela `category`
Kategorie zdefiniowane w aplikacji wraz z wyborem użytkownika.

| Atrybut | Typ | Null | Opis |
|---|---|---|---|
| `id` | Long | nie | Identyfikator kategorii YouTube (klucz główny) |
| `name` | String | nie | Nazwa kategorii |
| `is_selected` | Boolean | nie | true gdy kategoria jest wybrana przez użytkownika |

## Ustawienia (SharedPreferences)
Ustawienia aplikacji przechowywane jako pary klucz–wartość, poza bazą danych.

- `timer_minutes` (Int): czas trwania blokady HardBlock wybrany w Timerze
- `block_until` (Long): znacznik czasu końca blokady, 0 gdy HardBlock wyłączony
- `allowed_categories` (List<Int>): kategorie dozwolone na czas blokady

## Relacje
- `video.category_id` → `category.id`
- Zbiór dostępnych kategorii jest zdefiniowany w kodzie aplikacji i zapisywany w tabeli `category`.
- Rekordy w `video` nie są usuwane, więc oceny, zapisane filmy i historia zostają po odświeżeniu listy.
- Film należy do bieżącej listy popularnych, gdy `feed_position` jest różne od NULL.
- Stan HardBlock wynika z wartości `block_until`: blokada jest aktywna, gdy `block_until` jest późniejsze niż bieżący czas.

## Operacje

| Operacja | Miejsce | Opis |
|---|---|---|
| Zapis filmu | `video` | Wstawienie nowego filmu (także z wyników wyszukiwania) lub aktualizacja liczników istniejącego filmu o tym samym `youtube_id`, bez zmiany oceny, zapisu i historii |
| Sprawdzenie oceny | `video` | Odczyt `is_productive` dla podanych wartości `youtube_id` |
| Zastąpienie listy popularnych | `video` | Ustawienie `feed_position` na NULL we wszystkich rekordach, a następnie nadanie pozycji filmom z nowej listy |
| Odczyt listy popularnych | `video`, `category` | Filmy z `feed_position` różnym od NULL z wybranych kategorii, sortowane rosnąco po `feed_position`; przy aktywnej blokadzie tylko z `is_productive = true` |
| Dodanie / usunięcie z „Do obejrzenia” | `video` | Ustawienie `is_saved` i `saved_at` |
| Odczyt listy zapisanych | `video` | Filmy z `is_saved = true`, sortowane malejąco po `saved_at` |
| Zapis postępu oglądania | `video` | Ustawienie `last_watched_at` i `last_position_seconds` |
| Odczyt historii | `video` | Filmy z `last_watched_at` różnym od NULL, sortowane malejąco po `last_watched_at` |
| Odczyt kategorii | `category` | Lista kategorii z informacją o wyborze |
| Zmiana wyboru kategorii | `category` | Ustawienie `is_selected` |
| Odczyt i zapis ustawień | SharedPreferences | Odczyt i zapis `timer_minutes`, `block_until` i `allowed_categories` |

---

# ViewModel

Aplikacja jest zbudowana zgodnie ze wzorcem MVVM. ViewModel pośredniczy między widokiem (ekranem w Jetpack Compose) a modelem (repozytoria, Room, SharedPreferences, YouTube Data API). Każdy ekran ma własny ViewModel, który przechowuje stan ekranu, udostępnia go widokowi i obsługuje akcje użytkownika. Pobieranie, filtrowanie i ocena filmów odbywają się w repozytoriach, a ViewModel wywołuje ich operacje.

## Oznaczenia
- **Zmienne stanu:** stan należący do ekranu, np. czy trwa odświeżanie. Każda zmienna jest przechowywana w prywatnym `MutableStateFlow` (nazwa z podkreśleniem, np. `_isRefreshing`) i udostępniana widokowi jako `StateFlow` tylko do odczytu (np. `isRefreshing`).
- **Flowy:** dane pochodzące z repozytoriów (Room, SharedPreferences). Repozytorium zwraca `Flow`, który ViewModel przekształca w `StateFlow` funkcją `stateIn` albo łączy z innymi strumieniami funkcją `combine`.
- **Metody:** operacje wywoływane przez widok w odpowiedzi na akcje użytkownika.
- `Video` i `Category` to klasy odpowiadające tabelom `video` i `category`.

## Ekrany i ViewModele

| Ekran | ViewModel | Wymagania |
|---|---|---|
| Lista popularnych filmów | `FeedViewModel` | FR-01–FR-06, FR-10, FR-18, FR-19, FR-25 |
| Wyniki wyszukiwania | `SearchViewModel` | FR-10, FR-12–FR-14 |
| Odtwarzacz (układ pionowy i pełnoekranowy) | `PlayerViewModel` | FR-15–FR-18, FR-23 |
| Do obejrzenia | `SavedViewModel` | FR-20 |
| Historia | `HistoryViewModel` | FR-24 |
| Panel filtrowania (Categories, HardBlock, Timer) | `SettingsViewModel` | FR-07, FR-10, FR-11 |

## FeedViewModel
**Ekran:** lista popularnych filmów z polem wyszukiwania, przyciskiem odświeżania i chipami kategorii.

**Zależności:** `VideoRepository`, `SettingsRepository`

**Zmienne stanu**

| Zmienna | Typ | Wartość początkowa | Opis |
|---|---|---|---|
| `activeCategoryId` | `StateFlow<Long?>` | `null` | Kategoria wybrana na chipie, `null` oznacza wszystkie wybrane kategorie |
| `isRefreshing` | `StateFlow<Boolean>` | `false` | Trwa odświeżanie listy |
| `errorMessage` | `StateFlow<String?>` | `null` | Komunikat błędu pobierania |

**Flowy**

| Flow | Typ | Źródło |
|---|---|---|
| `videos` | `StateFlow<List<Video>>` | `combine` z `VideoRepository.feedVideos`, `activeCategoryId` i `SettingsRepository.isHardBlockActive`: filmy z bieżącej listy popularnych, ograniczone do kategorii z chipa; przy aktywnym HardBlock tylko produktywne |
| `categories` | `StateFlow<List<Category>>` | `SettingsRepository.selectedCategories`: kategorie wyświetlane jako chipy |

**Metody**

| Metoda | Opis |
|---|---|
| `refresh()` | Ustawia `isRefreshing`, wywołuje `VideoRepository.refreshFeed()`, w razie błędu ustawia `errorMessage` |
| `selectCategory(categoryId: Long?)` | Zmienia `activeCategoryId` |
| `toggleSaved(videoId: Long)` | Dodaje film do „Do obejrzenia” albo go z niej usuwa |

**Zachowanie:** przy utworzeniu wywołuje `refresh()`. Flow `videos` pochodzi z bazy, więc bez połączenia z internetem widoczna jest ostatnio zapisana lista.

## SearchViewModel
**Ekran:** wyniki wyszukiwania.

**Zależności:** `VideoRepository`, `SettingsRepository`

**Zmienne stanu**

| Zmienna | Typ | Wartość początkowa | Opis |
|---|---|---|---|
| `query` | `StateFlow<String>` | pusty tekst | Wyszukiwana fraza |
| `_resultIds` | `MutableStateFlow<List<Long>>` | pusta lista | Identyfikatory filmów z ostatniego wyszukiwania w kolejności z API, używane tylko wewnątrz ViewModelu |
| `isLoading` | `StateFlow<Boolean>` | `false` | Trwa wyszukiwanie |
| `errorMessage` | `StateFlow<String?>` | `null` | Komunikat błędu wyszukiwania |

**Flowy**

| Flow | Typ | Źródło |
|---|---|---|
| `results` | `StateFlow<List<Video>>` | `_resultIds` przekazane do `VideoRepository.videosByIds` (`flatMapLatest`) i połączone (`combine`) z `SettingsRepository.isHardBlockActive`: filmy z wyników z aktualnym stanem zapisu; przy aktywnym HardBlock tylko produktywne |

**Metody**

| Metoda | Opis |
|---|---|
| `search(query: String)` | Ustawia `query` i `isLoading`, wywołuje `VideoRepository.search(query)` i zapisuje zwrócone identyfikatory w `_resultIds`; w razie błędu ustawia `errorMessage` |
| `toggleSaved(videoId: Long)` | Dodaje film do „Do obejrzenia” albo go z niej usuwa |

**Zachowanie:** wyszukiwanie nie jest ograniczone do kategorii, a wyniki podlegają tym samym zasadom filtrowania co lista popularnych. Powrót do listy popularnych odbywa się przez nawigację wstecz.

## PlayerViewModel
**Ekran:** odtwarzacz w układzie pionowym i pełnoekranowym.

**Zależności:** `VideoRepository`, `SavedStateHandle`

**Argument nawigacji:** `videoId: Long`

**Zmienne stanu**

| Zmienna | Typ | Wartość początkowa | Opis |
|---|---|---|---|
| `startPositionSeconds` | `StateFlow<Int>` | `0` | Moment wznowienia filmu, ustawiany raz przy otwarciu ekranu na wartość `last_position_seconds` |
| `isDescriptionExpanded` | `StateFlow<Boolean>` | `false` | Opis rozwinięty lub zwinięty |
| `isFullscreen` | `StateFlow<Boolean>` | `false` | Tryb pełnoekranowy |

**Flowy**

| Flow | Typ | Źródło |
|---|---|---|
| `video` | `StateFlow<Video?>` | `VideoRepository.video(videoId)`: dane filmu z aktualnym stanem zapisu, `null` do czasu odczytu z bazy |

**Metody**

| Metoda | Opis |
|---|---|
| `toggleDescription()` | Rozwija albo zwija opis |
| `toggleFullscreen()` | Przełącza tryb pełnoekranowy |
| `toggleSaved()` | Dodaje film do „Do obejrzenia” albo go z niej usuwa |
| `savePosition(seconds: Int)` | Zapisuje moment zatrzymania i czas ostatniego oglądania |

**Zachowanie:** `savePosition` jest wywoływana przy pauzie i przy wyjściu z ekranu. Obrót urządzenia i przejście na pełny ekran nie przerywają odtwarzania, bo ViewModel zachowuje stan.

## SavedViewModel
**Ekran:** lista „Do obejrzenia”.

**Zależności:** `VideoRepository`

**Zmienne stanu:** brak.

**Flowy**

| Flow | Typ | Źródło |
|---|---|---|
| `videos` | `StateFlow<List<Video>>` | `VideoRepository.savedVideos`: filmy z `is_saved = true`, malejąco po `saved_at` |

**Metody**

| Metoda | Opis |
|---|---|
| `removeFromSaved(videoId: Long)` | Usuwa film z listy „Do obejrzenia” |

**Zachowanie:** pusta lista powoduje wyświetlenie komunikatu. Wybór filmu otwiera odtwarzacz przez nawigację.

## HistoryViewModel
**Ekran:** historia oglądania.

**Zależności:** `VideoRepository`

**Zmienne stanu:** brak.

**Flowy**

| Flow | Typ | Źródło |
|---|---|---|
| `videos` | `StateFlow<List<Video>>` | `VideoRepository.history`: filmy z `last_watched_at` różnym od NULL, malejąco po `last_watched_at` |

**Metody:** brak.

**Zachowanie:** pusta lista powoduje wyświetlenie komunikatu. Wybór filmu otwiera odtwarzacz przez nawigację, a film wznawia się od zapisanego momentu.

## SettingsViewModel
**Ekran:** panel filtrowania wyświetlany nad listą popularnych filmów (Categories, HardBlock, Timer). Pozycje Saved i History w panelu otwierają osobne ekrany przez nawigację.

**Zależności:** `SettingsRepository`

**Zmienne stanu:** brak.

**Flowy**

| Flow | Typ | Źródło |
|---|---|---|
| `categories` | `StateFlow<List<Category>>` | `SettingsRepository.categories`: wszystkie kategorie z informacją o wyborze |
| `isHardBlockActive` | `StateFlow<Boolean>` | `SettingsRepository.isHardBlockActive`: `true`, gdy `block_until` jest późniejsze niż bieżący czas |
| `timerMinutes` | `StateFlow<Int>` | `SettingsRepository.timerMinutes`: czas trwania blokady |

**Metody**

| Metoda | Opis |
|---|---|
| `toggleCategory(categoryId: Long)` | Zaznacza albo odznacza kategorię |
| `setTimerMinutes(minutes: Int)` | Zmienia czas trwania blokady |
| `setHardBlock(enabled: Boolean)` | Włącza blokadę (`SettingsRepository.startHardBlock()`) albo ją wyłącza (`SettingsRepository.stopHardBlock()`) |

## Repozytoria

### VideoRepository

| Element | Typ | Opis |
|---|---|---|
| `feedVideos` | `Flow<List<Video>>` | Filmy z `feed_position` różnym od NULL z wybranych kategorii, rosnąco po `feed_position` |
| `videosByIds(ids)` | `Flow<List<Video>>` | Filmy o podanych identyfikatorach, w podanej kolejności |
| `video(id)` | `Flow<Video?>` | Jeden film |
| `savedVideos` | `Flow<List<Video>>` | Filmy z `is_saved = true`, malejąco po `saved_at` |
| `history` | `Flow<List<Video>>` | Filmy z `last_watched_at` różnym od NULL, malejąco po `last_watched_at` |
| `refreshFeed()` | `suspend` | Pobiera z API popularne filmy z wybranych kategorii, pomija filmy krótsze niż ok. 3 minuty i nieosadzalne, ocenia nieocenione przez `ProductivityClassifier`, zapisuje filmy i nadaje `feed_position` |
| `search(query)` | `suspend`, zwraca `List<Long>` | Pobiera wyniki wyszukiwania z API, stosuje te same zasady co `refreshFeed()`, zapisuje filmy i zwraca ich identyfikatory |
| `toggleSaved(id)` | `suspend` | Zmienia `is_saved` i `saved_at` |
| `saveProgress(id, seconds)` | `suspend` | Ustawia `last_position_seconds` i `last_watched_at` |

### SettingsRepository

| Element | Typ | Opis |
|---|---|---|
| `categories` | `Flow<List<Category>>` | Wszystkie kategorie |
| `selectedCategories` | `Flow<List<Category>>` | Kategorie z `is_selected = true` |
| `isHardBlockActive` | `Flow<Boolean>` | Stan blokady wyznaczany z `block_until`, emituje `false` po upływie czasu blokady |
| `timerMinutes` | `Flow<Int>` | Wartość `timer_minutes` |
| `setCategorySelected(id, selected)` | `suspend` | Ustawia `is_selected` |
| `setTimerMinutes(minutes)` | funkcja | Zapisuje `timer_minutes` |
| `startHardBlock()` | funkcja | Ustawia `block_until` na bieżący czas powiększony o `timer_minutes` |
| `stopHardBlock()` | funkcja | Ustawia `block_until` na 0 |

### ProductivityClassifier

| Element | Typ | Opis |
|---|---|---|
| `classify(video)` | `suspend`, zwraca `Boolean` | Ocenia film jako produktywny albo nieprodukcyjny. Używany przez `VideoRepository` |

## Przepływ danych
- Widok odczytuje każdy `StateFlow` przez `collectAsStateWithLifecycle()` i wywołuje metody ViewModelu.
- Metody uruchamiają operacje repozytoriów w `viewModelScope`.
- Flowy z Room są przekształcane w `StateFlow` funkcją `stateIn` z parametrem `SharingStarted.WhileSubscribed(5000)`.
- Zmiana w bazie aktualizuje Flowy we wszystkich ViewModelach. Na przykład zapisanie filmu w odtwarzaczu zmienia ikonę zakładki na liście popularnych i dodaje film do ekranu „Do obejrzenia”.

## Cykl życia
- ViewModel jest tworzony przy pierwszym otwarciu ekranu i zachowuje stan podczas zmiany konfiguracji (np. obrotu urządzenia).
- ViewModel jest usuwany po zdjęciu ekranu ze stosu nawigacji. Wywoływana jest wtedy metoda `onCleared()`, a zadania uruchomione w `viewModelScope` są anulowane.
- ViewModele otrzymują repozytoria przez konstruktor, dlatego są tworzone za pomocą fabryki (`ViewModelProvider.Factory`).
- Dane, które muszą przetrwać zamknięcie aplikacji, są przechowywane w Room i SharedPreferences, a nie w ViewModelu.
