# Testy, którym można zaufać

Projekt startowy wspólnych laboratoriów 09-10. Wymagany jest JDK 17 lub 21.
Instrukcja zajęć: `09-unit-tests/tasks.md` w repozytorium kursu.

W PowerShellu uruchom:

```powershell
.\mvnw.cmd test
```

W systemach Linux i macOS uruchom:

```sh
./mvnw test
```

Przy pierwszym uruchomieniu Maven Wrapper pobiera Mavena i zależności, więc wymaga dostępu do Internetu. Początkowe testy celowo mają słabe asercje,
a kod zawiera błąd do znalezienia na podstawie specyfikacji.
Testy `PricingService` z mockiem `PriceCatalog` napiszesz w zadaniu 5.
Notatki uzupełniaj w `observations.md`. Materiał `review/` służy do oceny propozycji testów.
