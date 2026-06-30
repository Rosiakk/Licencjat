# Osobisty Asystent Finansowy

Aplikacja webowa typu Single Page Application (SPA) wspomagająca użytkowników w zarządzaniu finansami osobistymi. System umożliwia definiowanie budżetów, kategoryzację bieżących wydatków, odkładanie środków na cele oszczędnościowe oraz generowanie analitycznych raportów miesięcznych.


## 🛠 Stos technologiczny

### Backend
* **Język:** Java
* **Framework:** Spring Boot
* **Baza danych:** PostgreSQL
* **Architektura:** REST API
* **Bezpieczeństwo:** Spring Security, autoryzacja oparta na tokenach JWT
* **Mapowanie obiektowo-relacyjne:** Spring Data JPA / Hibernate

### Frontend
* **Biblioteka główna:** React.js
* **Komunikacja z API:** Axios
* **Wizualizacja danych:** Recharts (interaktywne wykresy wydatków)
* **Zarządzanie stanem:** React Hooks (`useState`, `useEffect`)

---

## Główne funkcjonalności systemu

Zgodnie z podziałem przyjętym w metodyce FDD, system realizuje następujące grupy cech:
1. **Zarządzanie dostępem:** Bezpieczna rejestracja i logowanie użytkowników.
2. **Konfiguracja budżetu:** Definiowanie miesięcznego przychodu oraz tworzenie spersonalizowanych kategorii wydatków.
3. **Ewidencja kosztów:** Rejestrowanie bieżących wydatków i przypisywanie ich do odpowiednich kategorii.
4. **Cele oszczędnościowe:** Tworzenie wirtualnych celów finansowych i bezpieczna alokacja zgromadzonych na nich środków 
5. **Moduł analityczny:** Generowanie podsumowań kosztów i interaktywnych wykresów w ujęciu miesięcznym.

---

## Instrukcja uruchomienia 

Aby uruchomić aplikację w środowisku lokalnym, upewnij się, że posiadasz zainstalowane:
* **Java Development Kit (JDK)** (wersja 17 lub nowsza)
* **Node.js** oraz menedżer pakietów **npm**
* **PostgreSQL** (działający lokalnie na domyślnym porcie `5432`)

### 1. Konfiguracja bazy danych (PostgreSQL)
Utwórz nową, pustą bazę danych w PostgreSQL o nazwie `asystent_finansowy`. Dzięki wykorzystaniu mechanizmu Hibernate (ORM), struktura tabel zostanie wygenerowana automatycznie przy pierwszym uruchomieniu serwera.

W pliku konfiguracyjnym backendu `application.properties` (lub `application.yml`) znajdują się domyślne poświadczenia:
spring.datasource.url=jdbc:postgresql://localhost:5432/asystent_finansowy
spring.datasource.username=admin
spring.datasource.password=admin
spring.jpa.hibernate.ddl-auto=update

### 2. Uruchomienie części serwerowej (Backend)
1. Otwórz terminal i przejdź do katalogu głównego backendu:
   cd backend/asystent_finansowy

2. Zbuduj i uruchom aplikację wykorzystując wbudowanego wrappera Maven:
   ./mvnw spring-boot:run
   *(Dla środowiska Windows użyj polecenia: `mvnw.cmd spring-boot:run`)*

3. Serwer uruchomi się pomyślnie i będzie nasłuchiwał na porcie `8080`.

### 3. Uruchomienie interfejsu użytkownika (Frontend)
1. Otwórz nową kartę terminala i przejdź do katalogu głównego frontendu:
   cd frontend

2. Pobierz i zainstaluj niezbędne zależności zdefiniowane w pliku `package.json`:
   npm install

3. Uruchom serwer deweloperski React:
   npm run dev

4. Aplikacja kliencka zostanie uruchomiona w domyślnej przeglądarce pod adresem `http://localhost:5173`.

---

## Użytkowanie systemu (Testowanie)
1. Po uruchomieniu obu środowisk, przejdź pod adres `http://localhost:5173`.
2. Skorzystaj z panelu rejestracji, aby utworzyć konto testowe.
3. Zaloguj się – otrzymany z serwera token JWT zostanie bezpiecznie zapisany w `localStorage` przeglądarki.
4. Utwórz pierwszy budżet, dodaj własne kategorie i zacznij zarządzać wydatkami.

---

## Autor
**Daniel Rosiński**
* Numer albumu: 318676
* Kierunek: Informatyka
* Wydział Matematyki, Fizyki i Informatyki, UMCS w Lublinie