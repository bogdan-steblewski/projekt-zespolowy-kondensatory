Użytkownik wciskając odpowiednie przyciski w aplikacji, wysyła po BLE message do układu pomiarowego. Wiadomość, którą nadsyła telefon, to:
* "MEASURE CAPACITANCE"
* "MEASURE ESR"

Urządzenie pomiarowe, w przypadku poprawnego odczytania polecenia, potwierdza poprawne wykonanie zwrotną wiadomością "MIERZE POJEMNOSC" albo "MIERZE ESR". Wykonuje pomiar, i odpowiada wartością pomiaru w następnym messagu.

W przypadku, jeśli urządzenia nie są sparowane i połączone, układ ESP32 mruga wbudowaną niebieską diodą LED.

Jeśli urządzenia nie są połączone, istnieje możliwość wykonania pomiaru dając polecenie przyciskiem i odczytując wartość pomiarową komputerem po USB.
