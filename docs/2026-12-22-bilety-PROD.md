# HelloTicket 2.0.20.5 • przygotowanie wydania

Zachowałem poprawkę dostępności z 2 grudnia z działającej wersji 2.0.20.4. Brak puli w definicji niecyklicznej pozwala nadal zwrócić dostępne oferty. Odtworzenie na JDK 25 z docelową wersją Java 21 dało 166 klas identycznych z produkcyjnym WAR.

Przy wysyłce biletu i jego kopii wczytuję opcjonalne załączniki przed przekazaniem wiadomości do SMTP. Pomijam brakujący lub nieczytelny PDF partnera i zapisuję ostrzeżenie. Pozostałe PDF-y i kod QR zostają w wiadomości. W razie braku oryginalnej nazwy używam nazwy pliku. Błędy tworzenia biletów i SMTP nadal wymagają obsługi.

Testy lokalne obejmują zapis i odczyt wiadomości z kodem QR, zniknięcie pliku, brak prawidłowych PDF-ów, brak nazwy i dostępność ofert. Nie wysyłają poczty. Nie ma migracji ani zmiany konfiguracji HT.

Operator sprawdza sumę poprzedniego WAR na hoście i w kontenerze, zachowuje jego kopię i dopiero wtedy wymienia plik przy zatrzymanym HT. Po starcie sprawdza sumę, WildFly, HTTP i po synchronizacji katalog HP. Wycofanie wymaga przywrócenia poprzedniego pliku przy zatrzymanym HT. Obraz pozostaje bez zmian.
