# CarAssistant – dokumentacja aplikacji

**Autorzy:** Michał Czajor, Mateusz Grzybek

## 1. Opis

CarAssistant to aplikacja na system Android, która zastępuje komputer pokładowy w samochodach bez systemu multimedialnego. Telefon umieszczony w uchwycie działa jak ekran samochodowy: ma duże przyciski i daje szybki dostęp do nawigacji, muzyki i telefonu. Aplikacja prowadzi też statystyki paliwa i przebiegu, przypomina o serwisie i pokazuje warunki pogodowe istotne dla bezpieczeństwa jazdy.

Interfejs jest w języku angielskim, działa na pełnym ekranie i dostosowuje się do orientacji poziomej i pionowej.

## 2. Funkcjonalność

### 2.1. Ekran główny

- **Skróty:** nawigacja (Google Maps), muzyka (Spotify), telefon (domyślna aplikacja telefoniczna), pogoda i asystent. Jeśli potrzebnej aplikacji zewnętrznej nie ma w telefonie, otwierana jest jej strona w Google Play.
- **Górny pasek:** zegar, wybór stylu i siatka aplikacji.
- **Dolny pasek:** tytuł i wykonawca utworu, poprzedni/następny utwór, odtwarzanie/pauza, głośność i wyciszenie. Sterowanie działa z dowolnym odtwarzaczem udostępniającym sesję multimedialną, nie tylko ze Spotify.

### 2.2. Siatka aplikacji

Użytkownik przypina do siatki dowolne zainstalowane aplikacje i uruchamia je z poziomu CarAssistant. Przytrzymanie ikony usuwa aplikację z siatki.

### 2.3. Pasek nakładkowy

Po uruchomieniu aplikacji zewnętrznej przy prawej krawędzi ekranu pojawia się wąski pasek. Pozwala wrócić do CarAssistant, sterować odtwarzaniem i zmieniać głośność bez opuszczania np. nawigacji.

### 2.4. Pogoda

- Aktualne warunki dla lokalizacji urządzenia: temperatura rzeczywista i odczuwalna, wiatr (prędkość, porywy, kierunek), widoczność, opady i ich prawdopodobieństwo, ciśnienie oraz wilgotność.
- Odświeżanie ręczne oraz automatyczne co 10 minut, gdy aplikacja jest otwarta.
- Ostrzeżenia na ekranie pogody: burze, marznące opady, oblodzenie, intensywny deszcz lub śnieg, silny wiatr (porywy od 60 km/h) i słaba widoczność (do 1 km). Wyświetlane jest jedno, najważniejsze ostrzeżenie.

### 2.5. Asystent

Widok asystenta składa się z trzech zakładek.

**Statystyki (Statistics)**

- Dodawanie tankowań, odczytów licznika i czynności serwisowych (wymiana oleju, przegląd).
- Przebieg: aktualny stan licznika, zarejestrowany dystans, dystans od ostatniego odczytu, średnia dzienna.
- Paliwo: średnie spalanie, koszt na 100 km, łączny koszt i ilość paliwa, średnia cena litra, liczba tankowań, czas od ostatniego tankowania.
- Daty ostatniej wymiany oleju i przeglądu oraz liczba uruchomień nawigacji.

Spalanie liczone jest metodą „od pełna do pełna”, więc wymaga co najmniej dwóch tankowań do pełna z podanym stanem licznika.

**Wpisy (Entries)** – lista tankowań, serwisów i odczytów licznika z możliwością usuwania zaznaczonych pozycji.

**Powiadomienia (Notifications)** – lista oczekujących przypomnień z możliwością dodawania i usuwania. Dostępne są trzy typy:

| Typ | Kiedy się pojawia |
|---|---|
| Czasowe | o wybranej dacie i godzinie |
| Wymiana oleju | po przejechaniu podanej liczby kilometrów |
| Przegląd | po podanej liczbie miesięcy od ostatniego przeglądu (lub od dziś, jeśli żadnego nie zapisano) |

Przypomnienia oparte na dacie są przywracane po ponownym uruchomieniu telefonu. Przypomnienie kilometrowe jest sprawdzane w widoku asystenta na podstawie wpisanego przebiegu, ponieważ aplikacja nie odczytuje go z samochodu.

### 2.6. Personalizacja

Dostępne są cztery style kolorystyczne (Aquamarine, Amber shift, Emerald core, Ruby dynamic), każdy w trybie dziennym i nocnym. Wybór jest zapamiętywany. Dopóki użytkownik nie wybierze trybu ręcznie, aplikacja stosuje ustawienie systemowe.

Przy włączonej opcji **Auto** w menu stylu aplikacja przełącza się z trybu dziennego na nocny, gdy czujnik światła wykryje ciemność, i wraca do dziennego, gdy znów jest jasno. Krótkotrwałe zmiany oświetlenia są ignorowane. Opcja jest domyślnie włączona. Ręczny wybór trybu ją wyłącza, a ciemny motyw systemowy zawsze oznacza tryb nocny, chyba że użytkownik ręcznie wybierze dzienny. Pasek nakładkowy zachowuje tryb z chwili jego wyświetlenia.

### 2.7. Uprawnienia

Przy uruchomieniu aplikacja pokazuje brakujące uprawnienia. Ekran ten można pominąć, ale powiązane funkcje nie będą wtedy działać.

| Uprawnienie | Zastosowanie |
|---|---|
| Lokalizacja | pogoda dla bieżącego miejsca |
| Wyświetlanie nad innymi aplikacjami | pasek nakładkowy |
| Dostęp do powiadomień | odczyt utworu i sterowanie multimediami |
| Powiadomienia | przypomnienia |

## 3. Technologie

| Obszar | Technologia |
|---|---|
| Język | Kotlin 2.4 |
| Platforma | Android 8.0 lub nowszy (minSdk 26, targetSdk 37) |
| Interfejs | Jetpack Compose, Material 3, Material Icons |
| Animacje pogodowe | Lottie, ikony Meteocons (licencja MIT) |
| Baza danych | Room (SQLite), KSP |
| Ustawienia wyglądu | SharedPreferences |
| Asynchroniczność | Kotlin Coroutines, Flow |
| Dane pogodowe | Open-Meteo API przez `HttpURLConnection` |
| Lokalizacja | `LocationManager`, `Geocoder` |
| Czujnik światła | `SensorManager` |
| Multimedia | `MediaSessionManager`, `AudioManager`, `NotificationListenerService` |
| Przypomnienia | `AlarmManager`, `BroadcastReceiver`, `NotificationManagerCompat` |
| Nakładka | `Service`, `WindowManager` |
| Budowanie | Gradle (Kotlin DSL), Android Gradle Plugin |
| Testy | JUnit 4, AndroidX Test, Room Testing |

### Struktura kodu

Kod znajduje się w pakiecie `com.github.gszp1.carassistant`:

| Pakiet | Zawartość |
|---|---|
| `data` | baza danych, encje, DAO, repozytoria, zapis ustawień |
| `launcher`, `navigation`, `music`, `phone` | uruchamianie aplikacji zewnętrznych, siatka aplikacji |
| `media` | sterowanie odtwarzaniem i głośnością |
| `notifications` | tworzenie, planowanie i wyświetlanie przypomnień |
| `overlay` | pasek nakładkowy |
| `permissions` | ekran i obsługa uprawnień |
| `sensors` | wykrywanie ciemności czujnikiem światła |
| `statistics` | modele i obliczenia statystyk |
| `weather` | pobieranie i prezentacja pogody |
| `ui` | ekrany, komponenty i motywy |

Statystyki, wpisy, przypomnienia i siatka aplikacji są przechowywane w lokalnej bazie na urządzeniu. Aplikacja nie ma własnego serwera ani kont użytkowników. Do Open-Meteo przesyłane są współrzędne potrzebne do pobrania pogody.

## 4. Potencjalne rozszerzenia

**Zaplanowane w README, jeszcze niezrealizowane (w całości lub częściowo):**

- zapamiętywanie miejsca parkowania (GPS) i nawigowanie do niego,
- ostrzeżenia pogodowe jako powiadomienia systemowe – obecnie widoczne są tylko na ekranie pogody.

**Dalsze propozycje:**

- połączenie z samochodem przez OBD-II (Bluetooth): automatyczny odczyt przebiegu i danych silnika tam, gdzie pojazd je udostępnia,
- prędkościomierz i rejestrowanie tras na podstawie GPS,
- wykresy spalania, kosztów i przebiegu w wybranym okresie,
- obsługa kilku pojazdów,
- więcej kategorii serwisowych i kosztów (opony, ubezpieczenie, naprawy),
- eksport danych do CSV oraz kopia zapasowa w chmurze,
- sterowanie głosowe ograniczające odrywanie uwagi od drogi,
- wybór domyślnej aplikacji do nawigacji i muzyki,
- polska wersja językowa interfejsu,
- prognoza pogody na kolejne godziny lub wzdłuż trasy.
