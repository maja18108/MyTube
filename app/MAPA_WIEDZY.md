# Mapa wiedzy: co trzeba umieć, żeby napisać MyTube

Spis rzeczy potrzebnych do napisania obecnego kodu projektu. Pominięte jest to,
co zna się już z Javy (klasy, obiektowość, typy generyczne, kolekcje jako pojęcie,
pakiety, importy, adnotacje) oraz z HTML/CSS (pojęcia marginesu, odstępu, układu
w wierszu i kolumnie, kolory szesnastkowe).

Przy każdym punkcie w nawiasie jest plik, w którym to występuje.

```
MyTube
├── 1. Kotlin (to, czego nie ma w Javie)
├── 2. Projekt Androida i Gradle
├── 3. Android: aplikacja, Activity, zasoby
├── 4. Jetpack Compose: podstawy
├── 5. Compose: układ i Modifier
├── 6. Compose: stan
├── 7. Compose: listy i przewijanie
├── 8. Material 3: komponenty
├── 9. Motyw: kolory, typografia
├── 10. Ikony i obrazki z sieci
├── 11. Nawigacja między ekranami
├── 12. Dostępność
├── 13. Architektura ekranów
├── 14. Narzędzia Android Studio
└── 15. Kolejne kroki (zapowiedziane w kodzie, jeszcze ich nie ma)
```

---

## 1. Kotlin (to, czego nie ma w Javie)

- **Deklaracje**
  - `val` (nie da się przypisać ponownie) i `var` (da się)
  - wnioskowanie typu: `val x = 5` bez podawania `Int`
  - `const val`, czyli stała znana w czasie kompilacji (`Nawigacja.kt`, `Trasy`)
  - funkcje i zmienne poza klasą, na najwyższym poziomie pliku (`Formatowanie.kt`, `Color.kt`, `Kolory.kt`)
  - `private` na poziomie pliku: widoczne tylko w tym pliku (`private fun` w ekranach)
  - typy Kotlina: `Int`, `Long`, `Float`, `Boolean`, `String` zamiast prymitywów i opakowań
  - zapis liczb z podkreśleniami: `1_240_000` (`PrzykladoweDane.kt`)
- **Null safety**
  - typ z `?`, np. `Long?`, `Boolean?`, `Video?`, może przyjąć `null` (`Video.kt`)
  - `?.` bezpieczne wywołanie: `film?.categoryId` (`Nawigacja.kt`)
  - `?:` operator Elvisa, wartość zastępcza: `film?.lastPositionSeconds ?: 0` (`Nawigacja.kt`)
  - smart cast: po `if (video.likeCount != null)` kompilator traktuje pole jako nie-null (`PlayerScreen.kt`)
  - `Boolean?` jako trzy stany: `true`, `false`, `null` = jeszcze nieocenione (`isProductive`)
- **Funkcje**
  - wyrażenia zamiast instrukcji: `if` i `when` zwracają wartość (`Formatowanie.kt`, ekrany)
  - `when` jako lepszy `switch`, z warunkami w gałęziach (`sformatujLiczbe`)
  - argumenty nazwane: `Category(id = 27, name = "…")`
  - wartości domyślne parametrów: `modifier: Modifier = Modifier` (`VideoCard.kt`, `PrzyciskKolko.kt`)
  - funkcja lokalna, zdefiniowana wewnątrz innej funkcji (`przelaczZapis` w `Nawigacja.kt`)
  - szablony tekstu: `"odtwarzacz/$videoId"`, `"${liczba / 1_000} tys."`
- **Lambdy**
  - typ funkcyjny: `() -> Unit`, `(Long) -> Unit`, `(Long?) -> Unit` (parametry ekranów)
  - trailing lambda: lambda jako ostatni argument idzie za nawias: `Column { … }`
  - `it`: domyślna nazwa jedynego parametru lambdy
  - przekazanie funkcji dalej bez opakowania: `onCheckedChange = onSetHardBlock`
  - typ `@Composable () -> Unit`, czyli lambda z kawałkiem interfejsu (sloty, `zawartosc()` w `FeedScreen.kt`)
- **Klasy**
  - `data class`: automatyczne `equals`, `hashCode`, `toString` (`Video.kt`, `Category.kt`)
  - `copy(...)`: kopia obiektu ze zmienionym jednym polem, bez zmiany oryginału (`film.copy(isSaved = …)`)
  - `object`: singleton zamiast klasy ze `static` (`PrzykladoweDane`, `Trasy`)
  - konstruktor główny w nagłówku klasy, `val` w nawiasie od razu tworzy pole
- **Kolekcje po kotlinowemu**
  - `listOf(...)`: lista tylko do odczytu
  - `map`, `filter`, `firstOrNull`, `sortedBy`, `take`, `forEach` (`Nawigacja.kt`, ekrany)
  - łańcuch kolejnych `filter` zamiast pętli z `if` (filtrowanie w `Nawigacja.kt`)
- **Inne**
  - zakresy: `15f..180f` (suwak w `SettingsScreen.kt`)
  - `roundToInt()` z `kotlin.math`
  - delegaty: `var x by remember { … }`, czyli słowo `by` (patrz punkt 6)
  - `String.format(...)` w Kotlinie (`Formatowanie.kt`)

---

## 2. Projekt Androida i Gradle

- **Struktura katalogów**
  - `app/src/main/java/...`: kod (w Kotlinie, mimo nazwy katalogu `java`)
  - `app/src/main/res/`: zasoby (teksty, ikony, motywy XML)
  - `AndroidManifest.xml`: opis aplikacji dla systemu
  - pakiet a katalogi: `com.example.mytube.ui.feed` = `.../mytube/ui/feed/`
- **Gradle w Kotlin DSL** (`app/build.gradle.kts`)
  - blok `plugins`
  - blok `android`: `namespace`, `applicationId`, `minSdk`, `targetSdk`, `compileSdk`
  - blok `dependencies`: `implementation`, `testImplementation`, `debugImplementation`
  - dopisanie biblioteki i **Sync Now**
- **Katalog wersji** (`gradle/libs.versions.toml`)
  - sekcje `[versions]`, `[libraries]`, `[plugins]`
  - odwołanie `libs.androidx.core.ktx` w `build.gradle.kts`
- **Compose BOM**
  - `platform(libs.androidx.compose.bom)` ustala wersje wszystkich bibliotek Compose naraz
  - dlatego `material-icons-extended` nie ma podanej wersji
- **Biblioteki zewnętrzne w projekcie**
  - Coil (`io.coil-kt:coil-compose`): obrazki z internetu
  - `material-icons-extended`: pełny zestaw ikon
  - `navigation-compose`: przechodzenie między ekranami
- **Budowanie z terminala**
  - `./gradlew :app:assembleDebug`, `./gradlew :app:compileDebugKotlin`

---

## 3. Android: aplikacja, Activity, zasoby

- **Manifest**
  - `<application>` i `<activity>`
  - `intent-filter` z `MAIN` i `LAUNCHER`, czyli ekran startowy z ikoną
  - uprawnienia: `<uses-permission android:name="android.permission.INTERNET" />`
- **Activity** (`MainActivity.kt`)
  - `ComponentActivity` i `onCreate(savedInstanceState: Bundle?)`
  - `setContent { … }`, czyli wejście do świata Compose
  - `enableEdgeToEdge()`: rysowanie pod paskiem stanu i nawigacji
- **Zasoby tekstowe**
  - `res/values/*.xml` i `<string name="…">` (`strings_ekrany.xml`)
  - wiele plików w `values/` łączy się w jeden zbiór
  - klasa `R` generowana automatycznie: `R.string.szukaj`
  - `stringResource(R.string.…)` w Compose
  - parametry w tekście: `%1$s`, `%1$d` i `stringResource(R.string.minut, timerMinutes)`
  - znaki specjalne w XML: `\n`, `…`
- **Okno i paski systemowe**
  - pasek stanu (zegar, bateria) i pasek nawigacji
  - `WindowCompat.getInsetsController(...).isAppearanceLightStatusBars` (`Theme.kt`)
  - `systemBarsPadding()`: odsunięcie treści od pasków (ekrany)

---

## 4. Jetpack Compose: podstawy

- **Myślenie deklaratywne**
  - interfejs to funkcja od danych: opisujesz, jak ma wyglądać przy danych X, a nie jak go zmieniać
  - brak odpowiednika `document.getElementById`: zmienia się dane, nie widok
  - różnica względem HTML: nie ma osobnego pliku z układem, wszystko jest w Kotlinie
- **Funkcje `@Composable`**
  - nazwa wielką literą, nic nie zwraca (`Unit`)
  - mogą wywoływać tylko inne funkcje `@Composable`
  - `if` w środku decyduje, czy dany element w ogóle powstaje (pasek błędu, polubienia)
  - `return` z funkcji composable, czyli wczesne wyjście dla wariantu ekranu (`PlayerScreen.kt`)
- **Rekompozycja**
  - zmiana stanu powoduje ponowne wywołanie funkcji, które go czytają
  - funkcja composable może się wykonać wiele razy, więc nie robi w niej skutków ubocznych
- **Efekty uboczne**
  - `SideEffect { … }`: kod wykonywany po każdej udanej kompozycji (`Theme.kt`)
  - `LocalView.current` i `isInEditMode`: rozpoznanie podglądu (`Theme.kt`)
- **CompositionLocal**
  - wartość przekazywana w dół drzewa bez parametrów
  - `MaterialTheme.colorScheme` i `MaterialTheme.typography` działają w ten sposób
  - `CompositionLocalProvider(LocalContentColor provides …)` (`FeedScreen.kt`)
- **Sloty**
  - parametr typu `@Composable () -> Unit`, do którego wywołujący wkłada dowolną zawartość
  - `Button { … }`, `IconButton { … }`, własny `zawartosc` w `FeedScreen.kt`

---

## 5. Compose: układ i Modifier

- **Kontenery**
  - `Column` (pionowo), `Row` (poziomo), `Box` (warstwy jedna na drugiej)
  - `Arrangement.spacedBy(8.dp)`: odstęp między dziećmi (jak `gap` w CSS)
  - `Alignment.CenterVertically`, `Alignment.TopStart`, `Alignment.BottomEnd`
  - `contentAlignment` w `Box` i `Modifier.align(...)` dla jednego dziecka
  - `FlowRow`: zawijanie do kolejnej linii (jak `flex-wrap`), wymaga `@OptIn(ExperimentalLayoutApi::class)` (`SettingsScreen.kt`)
- **Modifier**
  - łańcuch wywołań: `Modifier.fillMaxWidth().padding(16.dp)`
  - **kolejność ma znaczenie**: `padding` przed `background` daje coś innego niż po nim. W Compose nie ma `margin`: margines to `padding` przed tłem
  - rozmiar: `fillMaxSize`, `fillMaxWidth`, `size`, `height`, `width`, `aspectRatio(16f / 9f)`
  - `weight(1f)`: zajmij resztę miejsca w `Row`/`Column` (jak `flex: 1`)
  - wygląd: `background`, `border`, `clip(RoundedCornerShape(8.dp))`, `clip(CircleShape)`
  - interakcja: `clickable`, `selectable`
  - przewijanie: `verticalScroll(rememberScrollState())`
  - konwencja: komponent przyjmuje `modifier: Modifier = Modifier` z zewnątrz (`VideoCard.kt`, `PrzyciskKolko.kt`)
- **Jednostki**
  - `dp`: wymiary niezależne od gęstości ekranu (`16.dp`)
  - `sp`: rozmiar tekstu, skaluje się z ustawieniem czcionki w telefonie (`Type.kt`)
  - typ `Dp` jako parametr funkcji
- **Tekst**
  - `Text(text, style, color, fontWeight, maxLines, overflow, textAlign)`
  - `TextOverflow.Ellipsis`: wielokropek przy ucięciu
  - `maxLines = if (rozwiniety) Int.MAX_VALUE else 3`: zwijany opis (`PlayerScreen.kt`)

---

## 6. Compose: stan

- **Stan obserwowalny**
  - `mutableStateOf(...)`, `mutableIntStateOf(...)` (`Nawigacja.kt`)
  - `remember { … }`: zachowanie wartości między rekompozycjami
  - `var x by remember { mutableStateOf(...) }` i importy `getValue` / `setValue` do `by`
  - zmiana stanu przez przypisanie nowej wartości, a nie modyfikację w miejscu: `filmy = filmy.map { … }`
- **Stan, który zapamiętuje Compose**
  - `rememberScrollState()`: pozycja przewinięcia
  - `rememberNavController()`: stos ekranów
- **Gdzie trzymać stan (state hoisting)**
  - ekrany są **bezstanowe**: dostają dane w parametrach i zgłaszają zdarzenia przez lambdy
  - stan mieszka wyżej (`Nawigacja.kt`), a docelowo w ViewModelu
  - stan wyłącznie wyglądu (opis rozwinięty, pełny ekran) może być lokalny
  - kontrolki sterowane z zewnątrz: `Switch(checked, onCheckedChange)`, `Slider(value, onValueChange)` nie pamiętają same swojej wartości

---

## 7. Compose: listy i przewijanie

- `LazyColumn` / `LazyRow`: tworzą tylko widoczne wiersze (zamiast `RecyclerView`)
- `items(items = lista, key = { it.id }) { … }`: stała tożsamość wiersza (`FeedScreen.kt`)
- `item { … }`: pojedynczy element przed listą (chip „Wszystkie”)
- `contentPadding = PaddingValues(...)`: odstęp wewnątrz przewijanej listy
- kiedy `LazyColumn`, a kiedy `Column` + `verticalScroll`: długa lista albo krótka treść

---

## 8. Material 3: komponenty

- **Powierzchnia z tłem i kolorem treści**: `Surface` (pasek błędu w `FeedScreen.kt`)
- **Przyciski**: `Button`, `TextButton`, `IconButton`, `ButtonDefaults` (kolory, odstępy)
- **Wybór i ustawienia**: `Switch`, `Slider` z `steps` i `valueRange`, `SliderDefaults.colors`
- **Postęp**: `CircularProgressIndicator` (wczytywanie), `LinearProgressIndicator` (odświeżanie)
- **Podział**: `HorizontalDivider`
- **Ikony**: `Icon(imageVector, contentDescription, tint)`
- **`…Defaults`**: obiekty z domyślnymi kolorami i rozmiarami, które można nadpisać

---

## 9. Motyw: kolory, typografia

- **Material Theme**
  - `MaterialTheme(colorScheme, typography, content)` (`Theme.kt`)
  - własna funkcja motywu (`MyTubeTheme`) opakowuje cały interfejs (`MainActivity.kt`, podglądy)
- **Kolory**
  - `Color(0xFFE4666A)`: zapis ARGB (pierwsze `FF` to nieprzezroczystość)
  - `Color.White.copy(alpha = 0.85f)`: półprzezroczystość
  - paleta (`Color.kt`) oddzielona od ról (`Theme.kt`)
  - `lightColorScheme(...)` i role: `primary`/`onPrimary`, `primaryContainer`/`onPrimaryContainer`, `secondary`, `tertiary`, `background`, `surface`, `surfaceVariant`, `onSurfaceVariant`, `outline`, `outlineVariant`, `error`
  - zasada par `X` / `onX`: kolor tła i kolor tekstu na nim
  - ekrany używają ról (`MaterialTheme.colorScheme.primary`), a nie nazw z palety
  - kontrast WCAG: 4,5:1 dla tekstu, 3:1 dla ikon (opis w `Color.kt`)
- **Typografia** (`Type.kt`)
  - `Typography(...)` ze stylami `titleMedium`, `bodyMedium`, `bodySmall` itd.
  - `TextStyle`, `FontFamily`, `FontWeight`, rozmiar w `sp`
- **Motyw w XML** (`res/values/themes.xml`)
  - motyw okna przed startem Compose; odwołuje się do niego manifest

---

## 10. Ikony i obrazki z sieci

- **Ikony Material**
  - `Icons.Default.Search`, `Icons.Default.Bookmark`, `Icons.Default.BookmarkBorder` itd.
  - `Icons.AutoMirrored.Filled.ArrowBack`: ikona odwracana w językach pisanych od prawej
  - `ImageVector` jako typ parametru (`PrzyciskKolko.kt`)
  - pełny zestaw wymaga biblioteki `material-icons-extended`
- **Coil**
  - `AsyncImage(model = url, contentScale, …)` pobiera obrazek w tle (`VideoCard.kt`)
  - `ContentScale.Crop`: przycięcie do ramki (jak `object-fit: cover`)
  - adres miniatury YouTube: `https://i.ytimg.com/vi/<id>/hqdefault.jpg`
  - wymaga uprawnienia `INTERNET`
  - tło zastępcze, zanim obraz się wczyta (`SzaryPlaceholder` w `Kolory.kt`)

---

## 11. Nawigacja między ekranami (`Nawigacja.kt`)

- `rememberNavController()`: obiekt sterujący przejściami
- `NavHost(navController, startDestination) { … }`: mapa ekranów
- `composable(route = "…") { … }`: jeden ekran pod jednym adresem
- trasy jako tekst, trzymane w `object Trasy`
- argument w trasie: `"odtwarzacz/{videoId}"`
  - `navArgument("videoId") { type = NavType.LongType }`
  - odczyt: `wpisNaStosie.arguments?.getLong("videoId")`
- `kontroler.navigate(...)`: przejście dalej
- `kontroler.popBackStack()`: powrót
- stos ekranów, systemowy przycisk wstecz działa sam

---

## 12. Dostępność

- `contentDescription`: opis ikony dla czytnika ekranu (TalkBack)
- `contentDescription = null` dla elementów ozdobnych (miniatura, ikona obok tekstu)
- `Role.Button`, `Role.Tab` w `clickable` / `selectable`: czytnik wie, czym jest element
- `onClickLabel`: co się stanie po kliknięciu (`PrzyciskKolko.kt`)
- `selectable(selected = …)`: czytnik ogłasza „zaznaczone” (chipy)
- minimalny obszar dotyku: około 44–48 dp (`PrzyciskKolko.kt`)
- kontrast kolorów (punkt 9)

---

## 13. Architektura ekranów

- **Podział plików**
  - `model/`: czyste dane (`Video`, `Category`) i formatowanie
  - `ui/<ekran>/`: jeden plik na ekran
  - `ui/wspolne/`: elementy używane w kilku ekranach (`VideoCard`, `PrzyciskKolko`)
  - `ui/theme/`: wygląd
  - `PrzykladoweDane.kt`: dane do podglądów i do ręcznego klikania
- **Zasady**
  - ekran bezstanowy: dane w dół (parametry), zdarzenia w górę (lambdy)
  - ekrany operują na surowych danych, formatowanie (np. `1,2 mln`) jest w warstwie wyglądu
  - jeden komponent napisany raz i użyty w wielu miejscach (`VideoCard`)
  - warianty jednego ekranu: wczytywanie, pusta lista, błąd, pełny ekran

---

## 14. Narzędzia Android Studio

- **Podgląd**: `@Preview(showBackground, name, widthDp)`, widok Split / Design
- **Uruchamianie**: emulator (Device Manager) albo telefon z debugowaniem USB, przycisk Run
- **Gradle Sync** po każdej zmianie w `build.gradle.kts`
- **`@OptIn(...)`**: zgoda na użycie eksperymentalnego API
- czytanie błędów kompilacji (`e: file.kt:12:5 …`) i błędów „Unresolved reference” (zwykle brak Sync albo importu)

---

## 15. Kolejne kroki (zapowiedziane w kodzie, jeszcze ich nie ma)

- **ViewModel**
  - `ViewModel`, `viewModel()` w Compose
  - `StateFlow` / `collectAsStateWithLifecycle()`
  - `SavedStateHandle`: odczyt argumentu nawigacji w ViewModelu
- **Korutyny**
  - `suspend fun`, `viewModelScope.launch`, `Flow`
- **Room (baza danych)**
  - `@Entity`, `@PrimaryKey`, `@ColumnInfo`, `@Dao`, `@Query`, `@Database`
  - plugin KSP w Gradle
- **YouTube Data API**
  - klucz API, zapytania HTTP (np. Retrofit albo Ktor), JSON na obiekty Kotlina
- **Odtwarzacz**
  - biblioteka android-youtube-player
  - `AndroidView`: osadzenie klasycznego widoku Androida w Compose
- **Zapisywanie ustawień**
  - DataStore (kategorie, czas blokady, HardBlock po zamknięciu aplikacji)
