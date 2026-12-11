# PLAN – Aplikacje przemysłowe (back-office księgi, Java & Spring Boot)

Cel: 100% (komplet poziomów 1–5)

## Jak czytać ten plik

- `[ ]` do zrobienia, `[~]` w trakcie, `[x]` zrobione i sprawdzone
- Tag przy pozycji: [P1]–[P5] to poziom wymagań, bez tagu – reszta (start, oddanie). Wyższy poziom liczy się tylko przy komplecie niższych, a bez pełnego [P1] nie ma obrony
- Każda pozycja: kod wymagania – co konkretnie robię → po czym poznam, że działa
- Commit opisuje jedną funkcję, np. `[P1] R1.3: dodanie rachunku zwraca 201 z Location`

## Start projektu

- [ ] Szkielet Spring Boot 4.1 (Java 21, Gradle z wrapperem, `build.gradle` w Groovy DSL) → `./gradlew build` przechodzi
- [ ] PostgreSQL z `compose.yaml` → `docker compose up -d` uruchamia bazę, a `./gradlew bootRun` łączy się z nią bez błędów
- [ ] `.gitignore` pomija `build/` i `.gradle/` → `git status` po buildzie ich nie pokazuje
- [ ] Wymyślone dane startowe w bazie

## Poziom 1 [P1] – 60% (laby 06–09 i 13)

- [ ] [P1] R1.2 Lista i rachunek po id – `GET /api/accounts/5` zwraca DTO rachunku → nieznany id daje 404, a endpoint widać w Swagger UI
- [ ] ...

## Poziom 2 [P2] – +10% (laby 09–10)

- [ ] ...

## Poziom 3 [P3] – +10% (lab 11)

- [ ] ...

## Poziom 4 [P4] – +10% (laby 12–13)

- [ ] ...

## Poziom 5 [P5] – +10% (laby 04, 06, 09, 11, 14)

- [ ] ...

## Oddanie

- [ ] README.md: polecenia uruchomienia, obie encje z regułami, reguła biznesowa z R1.5, operacja z R3.1, zasady plików z R4.1, role z R5.4, lista spełnionych wymagań (kody)
- [ ] `DEKLARACJA_AI.md` wypełniona i w katalogu głównym repozytorium, `ai-log/README.md` aktualny
- [ ] `./gradlew test` i `./gradlew build` przechodzą na czysto
- [ ] ...

## Decyzje

Format: decyzja – dlaczego.

- Kontroler tylko woła serwis, logika stoi w serwisie – API i panel Thymeleaf korzystają z tego samego serwisu (R1.3, R1.6).
- ...

## Notatki z sesji

Krótko, po każdej sesji: gdzie skończyłem i od czego zacząć następnym razem.

- __.12 – ...
