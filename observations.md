# Notatki z laboratorium

## Ocena początkowego testu

- Wszystkie 4 testy przeszły. Dla SILVER bez abonamentu cena 1000 gr po rabacie wynosi 900 gr. Test sprawdza tylko, czy cena jest nieujemna. Zarówno 900 gr, jak i błędne 1000 gr spełniają ten warunek, więc test nie wykryje pominięcia rabatu.

## Przypadki przed pisaniem testów

| Dane wejściowe | Oczekiwany wynik ze specyfikacji | Wykrywany błąd |
| --- | --- | --- |
| 4999 gr, STANDARD, bez abonamentu | 4999 gr | Odjęcie 500 gr poniżej progu |
| 5000 gr, STANDARD, bez abonamentu | 4500 gr | Brak obniżki o 500 gr dokładnie na progu |
| 5001 gr, STANDARD, bez abonamentu | 4501 gr | Brak obniżki o 500 gr powyżej progu |
| 1000 gr, SILVER, bez abonamentu | 900 gr | Brak rabatu 10% lub zła stawka |
| 5000 gr, SILVER, bez abonamentu | 4000 gr | Porównanie z progiem ceny po rabacie (4500 gr) zamiast ceny bazowej (5000 gr) |
| 101 gr, SILVER, bez abonamentu | 90 gr | Zaokrąglenie 90,9 gr do 91 gr |
| 1000 gr, GOLD, bez abonamentu | 800 gr | Brak rabatu 20% lub zła stawka |
| 4999 gr, STANDARD, z abonamentem | 0 gr | Naliczenie opłaty abonentowi za zakup, który bez abonamentu kosztuje 4999 gr |
| 0 gr, STANDARD, bez abonamentu | 0 gr | Odrzucenie dolnej dozwolonej granicy |
| 1 000 000 gr, STANDARD, bez abonamentu | 999 500 gr | Odrzucenie górnej dozwolonej granicy |
| −1 gr, STANDARD, bez abonamentu | IllegalArgumentException | Przyjęcie ceny poniżej dozwolonego zakresu |
| 1 000 001 gr, STANDARD, bez abonamentu | IllegalArgumentException | Przyjęcie ceny powyżej dozwolonego zakresu |
| −1 gr, STANDARD, z abonamentem | IllegalArgumentException | Zwrócenie 0 przed sprawdzeniem ceny abonenta |
| 1 000 001 gr, STANDARD, z abonamentem | IllegalArgumentException | Pominięcie górnej granicy dla abonenta |

## Naprawa błędu

- Reguła naruszona przez kod: rabat 500 gr obowiązuje od ceny bazowej 5000 gr włącznie.
- Test, który był czerwony przed poprawką: standardCustomerGetsFixedDiscountStartingAtThreshold (5000 gr) i silverCustomerQualifiesForFixedDiscountBasedOnBasePrice.
- Wynik oczekiwany i otrzymany przed poprawką: STANDARD 4500 i 5000 gr, SILVER 4000 i 4500 gr.

## Przegląd propozycji testów

| Propozycja | Oczekiwany wynik ze specyfikacji | Decyzja i uzasadnienie |
| --- | --- | --- |
| silverAtThreshold | 4000 gr (4500 − 500) | Asercja odrzuca poprawne 4000 gr i akceptuje 4500 gr bez dodatkowej obniżki. Już istnieje.|
| goldGetsDiscount | 4300 gr (4800 − 500) | Poprawić. Sprawdzić dokładną cenę po obu rabatach, bo obecny test GOLD jest poniżej progu. |
| subscriberPaysNothing | 0 gr (bez abonamentu 4300 gr) | Asercja odrzuca każdą cenę inną niż 0, a darmowy zakup abonenta już sprawdza. |

- Błędna cena, którą przepuściłaby słaba asercja (jeśli dotyczy): 4800 gr przechodzi warunek ceny poniżej 6000 gr, choć brakuje obniżki o 500 gr.
- Dodany przypadek lub istniejące testy sprawdzające te same zachowania: dodałem goldCustomerGetsBothDiscountsAboveThreshold. Pozostałe przypadki sprawdzają silverCustomerQualifiesForFixedDiscountBasedOnBasePrice i subscriberPaysZeroForAnOtherwisePaidAudiobook.

## Mockito

- Co daje verify ponad asercję wyniku: sprawdza, czy katalog dostał dokładnie jedno zapytanie o book-42, także przy błędnej cenie abonenta.
- Czego te testy nie dowodzą o prawdziwym katalogu: czy można się z nim połączyć i czy zwraca prawidłową cenę w groszach.
- Propozycja testu integracyjnego: zapisać book-42 z ceną 6000 gr w testowym katalogu i sprawdzić, czy wycena SILVER przez rzeczywisty katalog wynosi 4900 gr.
