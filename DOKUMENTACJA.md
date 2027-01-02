# CarAssistant – dokumentacja aplikacji

**Autorzy:** Michał Czajor, Mateusz Grzybek

## 1. Opis

CarAssistant to aplikacja na system Android, która zastępuje komputer pokładowy w samochodach bez systemu multimedialnego. Telefon umieszczony w uchwycie działa jak ekran samochodowy: ma duże przyciski i daje szybki dostęp do nawigacji, muzyki i telefonu. Aplikacja prowadzi też statystyki paliwa i przebiegu, przypomina o serwisie i pokazuje warunki pogodowe istotne dla bezpieczeństwa jazdy.

Interfejs jest w języku angielskim, działa na pełnym ekranie i dostosowuje się do orientacji poziomej i pionowej.

## 2. Funkcjonalność

### 2.1. Ekran główny

- **Skróty:** nawigacja (początkowo Google Maps), muzyka (początkowo Spotify), telefon (domyślna aplikacja telefoniczna), pogoda i asystent. Aplikację do nawigacji i muzyki można zmienić (patrz 2.2). Jeśli potrzebnej aplikacji zewnętrznej nie ma w telefonie, otwierana jest jej strona w Google Play.
- **Górny pasek:** zegar, wybór stylu i siatka aplikacji.
- **Dolny pasek:** tytuł i wykonawca utworu, poprzedni/następny utwór, odtwarzanie/pauza, głośność i wyciszenie. Sterowanie działa z dowolnym odtwarzaczem udostępniającym sesję multimedialną, nie tylko ze Spotify.

Widok poziomy:

![Ekran główny w orientacji poziomej](docs/screenshots/ekran-glowny-poziomy.png)

Widok pionowy:

<p>
  <img src="docs/screenshots/ekran-glowny-pionowy.png" alt="Ekran główny w orientacji pionowej" width="270">
</p>

### 2.2. Siatka i domyślne aplikacje

Użytkownik przypina do siatki dowolne zainstalowane aplikacje i uruchamia je z poziomu CarAssistant. Przytrzymanie ikony usuwa aplikację z siatki.

![Siatka aplikacji z przyciskami domyślnych aplikacji](docs/screenshots/siatka-aplikacji.png)

Przyciski pod siatką służą do wyboru domyślnej aplikacji do nawigacji (**Default navigation**) i muzyki (**Default music**). Lista zawiera wszystkie zainstalowane aplikacje, a obecny wybór jest wyróżniony ramką. Wybór jest zapamiętywany, a wskazaną aplikację otwiera odpowiedni skrót na ekranie głównym.

![Wybór domyślnej aplikacji do nawigacji](docs/screenshots/wybor-domyslnej-aplikacji.png)

### 2.3. Pasek nakładkowy

Po uruchomieniu aplikacji zewnętrznej przy prawej krawędzi ekranu pojawia się wąski pasek. Pozwala wrócić do CarAssistant, sterować odtwarzaniem i zmieniać głośność bez opuszczania np. nawigacji.

![Google Maps z paskiem nakładkowym CarAssistant](docs/screenshots/nawigacja-pasek-nakladkowy.png)

### 2.4. Pogoda

- Aktualne warunki dla lokalizacji urządzenia: temperatura rzeczywista i odczuwalna, wiatr (prędkość, porywy, kierunek), widoczność, opady i ich prawdopodobieństwo, ciśnienie oraz wilgotność.
- Odświeżanie ręczne oraz automatyczne co 10 minut, gdy aplikacja jest otwarta.
- Ostrzeżenia na ekranie pogody: burze, marznące opady, oblodzenie, intensywny deszcz lub śnieg, silny wiatr (porywy od 60 km/h) i słaba widoczność (do 1 km). Wyświetlane jest jedno, najważniejsze ostrzeżenie.

![Ekran pogody w orientacji poziomej, tryb nocny](docs/screenshots/pogoda-pozioma.png)

<p>
  <img src="docs/screenshots/pogoda-pionowa.png" alt="Ekran pogody w orientacji pionowej, tryb dzienny" width="270">
</p>

### 2.5. Asystent

Widok asystenta składa się z trzech zakładek. Dodawanie i usuwanie pozycji jest dostępne w menu w prawym górnym rogu.

**Statystyki (Statistics)**

- Dodawanie tankowań, odczytów licznika i czynności serwisowych (wymiana oleju, przegląd).
- Przebieg: aktualny stan licznika, zarejestrowany dystans, dystans od ostatniego odczytu, średnia dzienna.
- Paliwo: średnie spalanie, koszt na 100 km, łączny koszt i ilość paliwa, średnia cena litra, liczba tankowań, czas od ostatniego tankowania.
- Daty ostatniej wymiany oleju i przeglądu oraz liczba uruchomień nawigacji.

Spalanie liczone jest metodą „od pełna do pełna”, więc wymaga co najmniej dwóch tankowań do pełna z podanym stanem licznika.

<p>
  <img src="docs/screenshots/asystent-statystyki.png" alt="Zakładka statystyk" width="270">
  <img src="docs/screenshots/asystent-menu.png" alt="Menu dodawania w zakładce statystyk" width="270">
</p>

**Wpisy (Entries)** – lista tankowań, serwisów i odczytów licznika z możliwością usuwania zaznaczonych pozycji.

**Powiadomienia (Notifications)** – lista oczekujących przypomnień z możliwością dodawania i usuwania. Dostępne są trzy typy:

| Typ | Kiedy się pojawia |
|---|---|
| Czasowe | o wybranej dacie i godzinie |
| Wymiana oleju | po przejechaniu podanej liczby kilometrów |
| Przegląd | po podanej liczbie miesięcy od ostatniego przeglądu (lub od dziś, jeśli żadnego nie zapisano) |

Przypomnienia oparte na dacie są przywracane po ponownym uruchomieniu telefonu. Przypomnienie kilometrowe jest sprawdzane w widoku asystenta na podstawie wpisanego przebiegu, ponieważ aplikacja nie odczytuje go z samochodu.

<p>
  <img src="docs/screenshots/asystent-wpisy.png" alt="Zakładka wpisów" width="270">
  <img src="docs/screenshots/asystent-powiadomienia.png" alt="Zakładka powiadomień" width="270">
</p>

Dane na zrzutach ekranu są przykładowe.

### 2.6. Personalizacja

Dostępne są cztery style kolorystyczne (Aquamarine, Amber shift, Emerald core, Ruby dynamic), każdy w trybie dziennym i nocnym. Wybór jest zapamiętywany. Dopóki użytkownik nie wybierze trybu ręcznie, aplikacja stosuje ustawienie systemowe.

![Menu stylu](docs/screenshots/menu-stylu.png)

Przy włączonej opcji **Auto** w menu stylu aplikacja przełącza się z trybu dziennego na nocny, gdy czujnik światła wykryje ciemność, i wraca do dziennego, gdy znów jest jasno. Krótkotrwałe zmiany oświetlenia są ignorowane. Opcja jest domyślnie włączona. Ręczny wybór trybu ją wyłącza, a ciemny motyw systemowy zawsze oznacza tryb nocny, chyba że użytkownik ręcznie wybierze dzienny. Pasek nakładkowy zachowuje tryb z chwili jego wyświetlenia.

Tryb nocny w stylach Aquamarine, Ruby dynamic i Amber shift:

![Tryb nocny, styl Aquamarine](docs/screenshots/ekran-glowny-nocny.png)

![Tryb nocny, styl Ruby dynamic](docs/screenshots/styl-ruby-dynamic.png)

![Tryb nocny, styl Amber shift](docs/screenshots/styl-amber-shift.png)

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
| Ustawienia wyglądu i domyślne aplikacje | SharedPreferences |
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
| `launcher`, `navigation`, `music`, `phone` | uruchamianie aplikacji zewnętrznych, siatka i wybór domyślnych aplikacji |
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

- zapamiętywanie miejsca parkowania (GPS) i nawigowanie do niego,
- ostrzeżenia pogodowe jako powiadomienia systemowe – obecnie widoczne są tylko na ekranie pogody.
