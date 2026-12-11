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

Trzy wpisy poniżej to przykłady do usunięcia.

### 1. Analiza wymagań i domena projektu

- Narzędzie: Claude Code
- Cel: zrozumienie wymagań projektowych oraz wybranie tematu przewodniego projektu
- Co zrobiło AI: przeanalizowało wymagania projektowe, moją propozycję domeny oraz przedstawiło
dalsze kroki działania
- Moja praca i sprawdzenie: Pomysł domeny, przejrzenie wygenerowanych szkiców plików w formacie markdown
- Zapis rozmowy: `ai-log/01-analiza-wymagan.md` (eksport poleceniem `/export`)
- Commity: brak

