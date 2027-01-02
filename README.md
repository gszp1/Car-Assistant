# Aplikacja asystent samochodowy
Skład grupy: Michał Czajor, Mateusz Grzybek  
## Opis
Aplikacja, która zastępuje komputer pokładowy w autach bez systemu multimedialnego: telefon umieszczony w uchwycie działa jak ekran samochodowy z dużymi przyciskami i szybkim dostępem do nawigacji, muzyki i połączeń przez zewnętrzne aplikacje. Aplikacja jest również wyposażona w statystki takie jak np. Średnie zużycie paliwa, przejechany dystans w danym okresie. Przypomina też o serwisie według daty lub przebiegu i pokazuje informacje pogodowe istotne dla bezpieczeństwa jazdy.  
## Technologia
Kotlin  
Android Jetpack  
## Planowana funkcjonalność
Uruchamianie nawigacji, aplikacji do odtwarzania muzyki  
Statystyki związane z korzystaniem z samochodu  
Poziome GUI wygodne w użytku w czasie jazdy  
## Opcjonalne rozszerzenia
Panel pogodowy  
System powiadomień(ostrzeżenia pogodowe, konfigurowalne powiadomienia)  
Automatyczna zmiana między trybem dziennym a nocnym  
Zapamiętanie miejsca parkowania(GPS)  
## Grafika
Ikony pogodowe: [Meteocons](https://github.com/basmilius/meteocons) autorstwa Basa Miliusa (licencja MIT, kopia w `third_party/meteocons/LICENSE`).
Warunki pogodowe są animowane (Lottie, `res/raw/`), ikony przy pomiarach są statyczne (vector drawable, `res/drawable/`).
Import obu zestawów: `python3 tools/import_meteocons.py`

## Postępy w realizacji
### 16.10.2026-23.10.2026
- Rozpoczęcie prac nad implementacją projektu  
- Utworzenie projektu android studio  
- Implementacja szkieletu widoku poziomego  
### 24.10.2026-30.10.2026
- Definicja stylizacji widoku poziomego
- Implementacja stylizacji
- Układ przycisków w widoku poziomym
### 31.10.2026-06.11.2026
- Dodanie trybu nocnego i dziennego
- Zdefiniowanie 4 stylów interfejsu graficznego
- Implementacja okienka do personalizacji wyglądu aplikacji
- Podniesienie wersji kotlin i composeBom
- Wzbogacenie interfejsu o ikony z Material Icons
- Uruchamianie nawigacji (google maps) z poziomu aplikacji
### 07.11.2026-13.11.2026
- Zarządzanie multimediami z poziomu głównego widoku: (zatrzymanie/wznowienie, przejście do poprzedniego/następnego utworu, zmiana głośności i wyciszenie)
- Dodanie integracji z aplikacją odtwarzającą muzyke(Spotify)  
- Integracja z aplikacją książki telefonicznej
- widok uprawnień przy uruchamianiu aplikacji
### 14.11.2026-20.11.2026
- Widok warunków pogodowych
- Siatka szybkiego dostępu do aplikacji
- Integracja z lokalną bazą danych (Room)
### 21.11.2026-27.11.2026
- Poprawki dla funkcjonalności widoku poziomego
### 28.11.2026-04.12.2026
- Dodanie widoku pionowego (assistant)
- Układ interfejsu graficznego
- Podział widoku na powiadomienia i statystyki
### 05.12.2026-11.12.2026
- Dodanie wyświetlania powiadomień
- Dodanie możliwości dodawania i usuwania powiadomień
### 12.12.2026-18.12.2026
- Uruchomienie i testowanie aplikacji na telefonie
### 19.12.2026-25.12.2026
- Statystyki paliwowe: spalanie, koszty, średnia cena litra
- Statystyki przebiegu oraz daty wymiany oleju i przeglądu
- Zakładka wpisów z możliwością ich usuwania
- Powiadomienia serwisowe: po kilometrach i po miesiącach
- Usunięcie podziału na widok poziomy i pionowy ze statystykami
- Dostosowanie widoków tworzonych pod układ poziomy, do wyświetlania w widoku pionowym
### 26.12.2026-03.01.2026
- Automatyczna zmiana motywu na ciemny gdy jest ciemno
- Możliwość wyboru aplikacji która sie odpala po wciśnięciu przycisku
- Rozpoczęcie prac nad dokumentacja