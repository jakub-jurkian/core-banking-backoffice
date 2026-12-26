# Dziennik użycia AI

Dziennik prowadzi się na bieżąco, w trakcie pracy nad projektem, a nie dopiero przed oddaniem. Leży
w katalogu `ai-log/` repozytorium, wchodzi do oddawanej wersji i jest podstawą deklaracji wykorzystania AI.
Bieżącą dokumentację przewidują Wytyczne UG o AI w pracach dyplomowych (część II pkt 3), a zarządzenie
nr 109/R/26 pozwala prowadzącemu wymagać jej przy projektach (§ 5 ust. 2 pkt 4).

## Zasady

- Jeden wpis to jedna rozmowa albo jedna sesja z narzędziem AI, niezależnie od tego, ile plików się
  zmieniło. Plików w dzienniku się nie wypisuje, bo pokazuje je git.
- Commit z kodem, który powstał z udziałem AI, ma w opisie stopkę z numerem wpisu:

  ```bash
  git commit -m "Add GitHub login" -m "AI-Assisted: Claude Code, wpis 3"
  ```

  Stopki dodane przez agenta, np. `Co-Authored-By: Claude …`, zostawia się bez zmian.
- Zapis rozmowy to link do udostępnionej rozmowy albo plik w tym katalogu: eksport sesji agenta
  (w Claude Code polecenie `/export`) albo zrzuty ekranu w podkatalogu z numerem wpisu, np. `ai-log/03/`.
  Eksport przegląda się przed commitem, bo agent mógł w nim zapisać hasła albo klucze odczytane z plików
  projektu.
- Podpowiedzi w edytorze, np. GitHub Copilot, opisuje jeden wpis zbiorczy na cały projekt. Commity
  z samymi podpowiedziami nie dostają stopki.
- Rozmowa bez kodu w projekcie, np. wyjaśnienie błędu albo biblioteki, też jest wpisem, jeżeli odpowiedź
  wpłynęła na rozwiązanie.
- W projekcie zespołowym zespół prowadzi jeden dziennik, a przy każdym wpisie podaje autora.

Prowadzący sprawdza dziennik razem z historią repozytorium:

```bash
git log --oneline --grep="AI-Assisted"   # commity z kodem z AI
git log --stat --grep="AI-Assisted"      # te same commity z listą zmienionych plików
```

## Wpisy

### 1. Analiza wymagań i domena projektu

- Narzędzie: Claude Code
- Cel: zrozumienie wymagań projektowych oraz wybranie tematu przewodniego projektu
- Co zrobiło AI: przeanalizowało wymagania projektowe, moją propozycję domeny oraz przedstawiło
dalsze kroki działania
- Moja praca i sprawdzenie: Pomysł domeny, przejrzenie wygenerowanych szkiców plików w formacie markdown
- Zapis rozmowy: `ai-log/01-analiza-wymagan.md` (eksport poleceniem `/export`)
- Commity: brak

### 2. Encje JPA i dane startowe

- Narzędzie: Claude Code
- Cel: wybór sposobu tworzenia tabel (bez migracji, zgodnie z R1.1), konfiguracja zależności JPA,
przegląd encji, projekt pól dziennika audytu i sposób ładowania danych startowych
- Co zrobiło AI: zaproponowało tworzenie tabel przez Hibernate (`ddl-auto=update`) i dane startowe
ładowane klasą w Javie; wyjaśniło działanie `@Entity`; dwa razy przejrzało moje encje i wskazało błędy
(zły import `@Version`, `mappedBy`, brak `not null`, nazwy enumów); zaproponowało pola encji `AuditLog`;
napisało całą klasę `DataSeeder` i sprawdziło ją na kopii projektu z tymczasową bazą
- Moja praca i sprawdzenie: encje `Account`, `Transaction`, `AuditLog` i enumy oraz ich poprawki po
przeglądzie; repozytoria `AccountRepository` i `TransactionRepository`; konstruktory i metody publiczne
encji; poprawienie błędów w `deposit`/`withdraw` i w konstruktorze `Transaction`; uruchomienie seedera
i sprawdzenie danych w bazie
- Zapis rozmowy: `ai-log/02-encje-jpa-i-dane-startowe.md` (eksport sesji)
- Commity: `c2969de` (kod z AI: `DataSeeder`; repozytoria, konstruktory i metody encji napisałem sam),
`64c38a4` (encje napisane samodzielnie według wskazówek AI, bez kodu z AI)

### 3. Endpointy R1.2: lista, rachunek po id, DTO i OpenAPI

- Narzędzie: Claude Code
- Cel: decyzja, czy encja `Account` ma mieć gettery i gdzie mapować encję na DTO; przegląd R1.2
- Co zrobiło AI: doradziło gettery bez setterów i mapowanie w serwisie przez `AccountDto.from`;
dopisało gettery w `Account`; wskazało brak `@Service` i nieużywany import; sprawdziło build, testy
i endpointy (lista 200, po id 200, nieznany id 404, oba endpointy w `/v3/api-docs` i Swagger UI)
- Moja praca i sprawdzenie: `AccountController`, `AccountService`, `AccountDto` z metodą `from`,
endpoint `GET /api/accounts/{id}` z 404, dodanie springdoc
- Zapis rozmowy: `ai-log/03-endpointy-r1-2.md` (eksport sesji)
- Commity: `4ae0c12` (gettery w `Account` z AI, reszta moja), `88aa85f` i commit ze springdoc (bez kodu z AI)

### 4. Przegląd R1.2 i R1.3: dodanie, zmiana i usunięcie rachunku

- Narzędzie: Claude Code
- Cel: sprawdzenie samodzielnie napisanych endpointów R1.2 i R1.3 względem wymagań; sposób zablokowania
usunięcia rachunku, który ma transakcje
- Co zrobiło AI: przejrzało kontroler, serwis, encję i DTO; wskazało błąd 500 przy `DELETE` rachunku
z transakcjami (klucz obcy `account_id`), 204 zamiast 404 dla nieznanego id (`deleteById` w Spring Data 3
nie rzuca wyjątku), wyjątek HTTP w serwisie i nieużywany kod; opisało cztery sposoby blokady usunięcia
i poleciło zapytanie `existsByAccountId`; po mojej poprawce wskazało, że zwykły `Exception` daje 500
i nie wycofuje transakcji, oraz podwójne pobieranie rachunku; skompilowało projekt
- Moja praca i sprawdzenie: `POST`, `PUT` i `DELETE` w `AccountController`, metody `addAccount`,
`editAccount`, `deleteAccount` w `AccountService`, `AccountCreateDto`, `AccountEditDto`,
`Account.editAccount`, `existsByAccountId` w `TransactionRepository` i poprawki po przeglądzie;
sprawdzenie endpointów w Swagger UI
- Zapis rozmowy: `ai-log/04-endpointy-r1-3.md` (eksport sesji)
- Commity: brak (kod napisany samodzielnie, AI tylko przeglądało)

### 5. Walidacja trzech pól R1.4

- Narzędzie: Claude Code
- Cel: obsługa błędów walidacji w kontrolerze (przed globalną obsługą z R1.5) i sposób, żeby nowy
rachunek mógł mieć tylko status `ACTIVE` albo `FROZEN`, a przy zmianie dowolny; sprawdzenie R1.4
przed commitem
- Co zrobiło AI: wyjaśniło `@ExceptionHandler` dla `MethodArgumentNotValidException` w kontrolerze
i pokazało przykład zwracający 400 z mapą pole → komunikat; zwróciło uwagę, że zła wartość enuma kończy
się `HttpMessageNotReadableException`, a nie błędem walidacji; zaproponowało własną adnotację
`@AllowedStatus` z walidatorem `ConstraintValidator` tylko w `AccountCreateDto`; dopisało reguły walidacji
w `README.md` projektu (według mojej treści);
- Moja praca i sprawdzenie: adnotacje Bean Validation w `AccountCreateDto` i `AccountEditDto`, zależność
`spring-boot-starter-validation`, status w konstruktorze i `editAccount` encji `Account`, treść reguł
walidacji; przepisanie handlera i adnotacji `@AllowedStatus` do projektu;
- Zapis rozmowy: `ai-log/05-walidacja-r1-4.md` (eksport sesji)
- Commity: `ce452c9` (kod z AI: reguły walidacji w `README.md`; handler i `@AllowedStatus` przepisane
według przykładu AI)

### 6. Problem Details i reguła biznesowa 409 R1.5

- Narzędzie: Claude Code
- Cel: wybór reguły biznesowej dającej 409 i miejsca jej sprawdzania; przegląd implementacji R1.5;
wyjaśnienie `server.error.include-stacktrace`; decyzja, kiedy pisać testy
- Co zrobiło AI: zaproponowało regułę „zamkniętego rachunku nie można zmienić”, sprawdzanie jej w encji
`Account` i własne wyjątki zamiast `ResponseStatusException` w serwisie; przejrzało moją implementację
i wskazało `ResponseStatusException` pozostały w `deleteAccount`, stały tekst `detail` zamiast
`ex.getMessage()`, brak logowania w handlerze `Exception` i to, że `@RestControllerAdvice` obejmie
też kontrolery Thymeleaf z R1.6; skompilowało projekt; wyjaśniło ścieżkę `/error` i działanie
`include-stacktrace`; doradziło odłożenie testów do poziomu 5 (R5.1, R5.2)
- Moja praca i sprawdzenie: `GlobalExceptionHandler` z obsługą walidacji, 404, 409 i błędów
nieoczekiwanych, `AccountClosedException`, `NotFoundException`, sprawdzenie reguły w
`Account.editAccount`, zmiany w `AccountService` i `AccountController`, `include-stacktrace: never`,
opis reguły w `README.md` projektu
- Zapis rozmowy: `ai-log/06-problem-details-r1-5.md` (eksport sesji)
- Commity: `7c9dc12` (kod napisany samodzielnie, AI tylko doradzało i przeglądało)

### 7. Panel Thymeleaf z formularzem R1.6

- Narzędzie: Claude Code
- Cel: przegląd samodzielnie napisanego panelu Thymeleaf (lista rachunków, formularz dodania,
sortowanie) względem wymagań R1.6 i propozycje, co jeszcze dodać
- Co zrobiło AI: przejrzało `AccountViewController`, szablony i konfigurację; zaproponowało tabelę
zamiast listy w `accounts.html`; sprawdziło R1.6 tymczasowym testem `@WebMvcTest` (usuniętym po
sprawdzeniu) i wykryło błąd 500 przy nieliczbowym limicie wypłat (rekord DTO nie powstaje, a
`th:value="${account.ownerName()}"` odwołuje się do `null`); zaproponowało `th:field` i sprawdziło, że
usuwa błąd; wskazało `CLOSED` na liście statusów, `System.out.println`, brak klasy `error` i linku
powrotnego; zaproponowało testy panelu, komunikat flash po przekierowaniu i ograniczenie
`@RestControllerAdvice` do kontrolerów REST
- Moja praca i sprawdzenie: zależność Thymeleaf, `AccountViewController` z listą, formularzem i
zapisem (Post/Redirect/Get), szablony `accounts.html` i `account-form.html`, `style.css`, sortowanie
po id w `AccountService`, poprawki po przeglądzie
- Zapis rozmowy: `ai-log/07-panel-thymeleaf-r1-6.md` (eksport sesji)
- Commity: `e7b690a` (kod z AI: tabela w `accounts.html`, formularz z `th:field` i
`@RestControllerAdvice(annotations = RestController.class)` według przykładu AI; reszta napisana
samodzielnie)

### 8. Encja podrzędna i relacja 1:N R2.1

- Narzędzie: Claude Code
- Cel: przegląd napisanej encji podrzędnej `Transaction` i endpointów transakcji
względem wymagań R2.1; decyzja, czy dodawać teraz reguły biznesowe dla transakcji
- Co zrobiło AI: przejrzało encje, kontroler, serwis, DTO i repozytorium transakcji; potwierdziło
`@ManyToOne`/`@OneToMany(mappedBy)`, listę transakcji rachunku, dodanie transakcji i 404; wskazało brak
walidacji `TransactionCreateRequest` (500 przy `type: null`, ujemne kwoty), brak opisu encji w
`README.md`, nieużywany import, brak `@Transactional(readOnly = true)` przy leniwym `account`,
`Location` wskazujący nieistniejący adres i drobne poprawki stylu; doradziło odłożenie reguł
biznesowych transakcji do R3.1; przy ponownym przeglądzie wykryło, że `POST` przestał wołać serwis
(201 bez zapisu i bez 404) oraz ukośnik na końcu `Location`; skompilowało projekt
- Moja praca i sprawdzenie: `TransactionController`, `TransactionService`, `TransactionCreateRequest`,
`TransactionResponse`, gettery w `Transaction`, `findByAccountId` i poprawki po obu przeglądach
- Zapis rozmowy: `ai-log/08-relacja-1n-r2-1.md` (eksport sesji)
- Commity: `0a32d4e` (kod napisany samodzielnie, AI tylko przeglądało)

### 9. Lista podrzędnych bez N+1 R2.2

- Narzędzie: Claude Code
- Cel: sprawdzenie, czy samodzielnie napisana lista wszystkich transakcji spełnia R2.2 (pole tekstowe
rachunku na liście, liczba zapytań SQL niezależna od liczby transakcji)
- Co zrobiło AI: przejrzało `TransactionRepository`, `TransactionService`, `TransactionController`,
`TransactionResponse` i `application.yml`; potwierdziło, że `@EntityGraph(attributePaths = "account")`
na `findAll()` ładuje transakcje z rachunkami jednym zapytaniem z `LEFT JOIN`, a lista transakcji
jednego rachunku też nie ma N+1; wskazało niezgodność pakietu `AccountClosedException` z katalogiem
`exception/`, globalny skutek nadpisania `findAll()` (propozycja nazwanej metody z sortowaniem) i
zmiany spoza R2.2 na gałęzi; skompilowało projekt; podało sposób pokazania jednego zapytania w logu SQL
- Moja praca i sprawdzenie: endpoint `GET /api/transactions`, `getAllTransactions`, `@EntityGraph` na
`findAll()`, logowanie SQL w `application.yml`; uwag z przeglądu nie wprowadzałem (nieistotne dla R2.2)
- Zapis rozmowy: `ai-log/09-lista-bez-n-plus-1-r2-2.md` (eksport sesji)
- Commity: `c10f7c9` (kod napisany samodzielnie, AI tylko przeglądało)

### 10. Stronicowanie i filtr w bazie R2.3

- Narzędzie: Claude Code
- Cel: sposób jawnego ustawienia domyślnego rozmiaru strony i górnego limitu; przegląd stronicowania
i filtra po statusie; wyjaśnienie błędu Thymeleaf w formularzu filtra; stronicowanie w panelu
- Co zrobiło AI: przejrzało zmiany i wskazało `PagedModel` w serwisie, utratę sortowania po id,
zbędne nadpisanie `findAll(Pageable)`, brak filtra i zepsuty szablon listy; doradziło
`spring.data.web.pageable.default-page-size`/`max-page-size` w `application.yml` z
`@PageableDefault(sort = "id")` i opisało, jak Spring obcina zbyt duży rozmiar; zaproponowało
`findByStatus(status, pageable)`; uruchomiło kopię aplikacji na porcie 8081 i sprawdziło rozmiar
domyślny, limit 50, filtr (liczba elementów z filtrem, `WHERE` w zapytaniu `count`), 400 dla złego
statusu i 500 dla `?sort=foo`; wyjaśniło błąd `th:field` bez `th:object` i podało `<select name="status">`
z `th:selected`; rozpisało plan stronicowania w Thymeleaf i napisało je w `accounts.html` (licznik
wyników, poprzednia/następna, numery stron, ukryte pole `size`), sprawdzone w przeglądarce
- Moja praca i sprawdzenie: konfiguracja w `application.yml`, `@PageableDefault` i parametr `status`
w obu kontrolerach, `findByStatus` w `AccountRepository`, `getAllAccounts(status, pageable)` zwracające
`Page`, `PagedModel` w `AccountController`, formularz filtra w `accounts.html`, obsługa
`PropertyReferenceException` (400) w `GlobalExceptionHandler`
- Zapis rozmowy: `ai-log/10-stronicowanie-i-filtr-r2-3.md` (eksport sesji)
- Commity: `7c629d3` (kod z AI: stronicowanie w `accounts.html`, formularz filtra według przykładu AI;
reszta napisana samodzielnie)

### 11. Operacja na dwóch tabelach w jednej transakcji R3.1

- Narzędzie: Claude Code
- Cel: sprawdzenie, czy samodzielnie napisane dodawanie transakcji (wiersz w `transactions` i saldo w
`account`) spełnia R3.1; dokończenie opisu operacji w `README.md` projektu
- Co zrobiło AI: przejrzało `Account`, `TransactionService` i `GlobalExceptionHandler`; wskazało brak
opisu operacji w `README.md`, przepuszczanie kwoty zero przez `== -1`, brak sprawdzania limitu wypłaty
i statusu rachunku oraz błędny hash we wpisie 10; po przeniesieniu `save()` za `deposit()`/`withdraw()`
doradziło powrót do zapisu na początku, żeby wycofanie po pierwszym zapisie dało się pokazać;
dokończyło sekcję „One operation, two tables" na podstawie mojego szkicu; uruchomiło kopię aplikacji na
osobnej, tymczasowej bazie i sprawdziło 201, 400, 404, 409 przy braku środków (`INSERT` w logu SQL, po
wycofaniu brak wiersza i saldo bez zmian) oraz 409 przy dwóch jednoczesnych wpłatach
- Moja praca i sprawdzenie: `InsufficientFundsException` i jego obsługa (409) w
`GlobalExceptionHandler`, sprawdzanie kwoty i salda w `Account.deposit` i `Account.withdraw`, szkic
sekcji w `README.md`, poprawki po przeglądzie; limit wypłaty i status rachunku odłożyłem na później
(niewymagane w R3.1)
- Zapis rozmowy: `ai-log/11-transakcja-dwie-tabele-r3-1.md` (eksport sesji)
- Commity: `<hash>` (tekst z AI: sekcja „One operation, two tables" w `README.md` według mojego szkicu;
kod napisany samodzielnie, AI tylko przeglądało i testowało)

### 12. Wersja encji i konflikt 409 R3.2

- Narzędzie: Claude Code
- Cel: sprawdzenie, czy samodzielnie napisana obsługa wersji rachunku spełnia R3.2; opis tej reguły
w `README.md` projektu
- Co zrobiło AI: przejrzało zmiany i potwierdziło, że spełniają wymaganie; uruchomiło kopię aplikacji na
osobnej, tymczasowej bazie i sprawdziło 200 dla aktualnej wersji, 409 dla nieaktualnej (także po
wpłacie), 400 bez `version`, 404, 409 dla zamkniętego rachunku oraz 20 równoległych PUT z tą samą wersją
(jeden 200, dziewiętnaście 409); wskazało brak opisu w `README.md` i dopisało go; wyjaśniło, po co jest
i ręczne porównanie wersji, i `@Version`
- Moja praca i sprawdzenie: pole `version` w `AccountResponse` i `AccountUpdateRequest`, `getVersion` w
`Account`, porównanie wersji w `AccountService.editAccount`
- Zapis rozmowy: `ai-log/12-wersja-encji-409-r3-2.md` (eksport sesji)
- Commity: `<hash>` (tekst z AI: opis `version` i reguły 409 w `README.md`; kod napisany samodzielnie, AI
tylko przeglądało i testowało)

### 13. Eksport CSV R4.2

- Narzędzie: Grok Build (model Claude Opus 5.6)
- Cel: sposób dodania eksportu rachunków do CSV w Spring Boot i sprawdzenie, czy są do tego wbudowane klasy
- Co zrobiło AI: przejrzało wymagania i kod rachunków; wyjaśniło, że Spring Boot nie ma wbudowanego zapisu
CSV, i zaproponowało Apache Commons CSV; podało gotowy kod `AccountCsvExporter`, `exportAccountsCsv`,
endpointu `GET /api/accounts/export` i linku w panelu; wyjaśniło zapis przecinków i cudzysłowów w CSV
- Moja praca i sprawdzenie: ręczne przeniesienie kodu do projektu i sprawdzenie, że eksport działa
- Zapis rozmowy: `ai-log/13-eksport-csv-r4-2.md` (eksport sesji)
- Commity: `<hash>` (kod eksportu według przykładu AI, dodany ręcznie)
