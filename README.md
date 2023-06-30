# System mikrokontrolerowy do pomiaru wybranych parametrów kondensatorów

## Zarys funkcjonalności

W funkcjonalności projektu zawiera się układ mikrokontrolerowy,
którego zadaniem jest mierzenie wybranych parametrów kondensatora wybranego przez 
użytkownika. 

Na bazie zmierzonych wartości można również określić różnicę między pojemnością 
nominalną a rzeczywistą, szacując w ten sposób degradację i dokładność
wykonania kondensatora (tj. czy mieści się w podanej przez producenta
tolerancji).

Częścią projektu jest również aplikacja mobilna agregująca oraz 
przedstawiająca wyniki pomiarów. Układ paruje się z aplikacją mobilną tak, 
aby możliwe było wysyłanie żadania użytkowinika i pobieranie wyników po komunikacji.

## Elementy układu

```mermaid
graph TB
    ps((Źródło zasilania<br>USB)) --> sq
    sq[Mikrokontroler klasy ESP32] --> ci(((Kondensator)))
    sq --> app[Aplikacja moblina]

```

## Sposób działania

Wykonywanie pomiarów jest sterowane za pomocą aplikacji mobilnej. Komunikacja pomiędzy aplikacją i płytką odbywa się
za pomocą Bluetooth. Wybrany pomiar rozpocznie się po naciśnięciu przez użytkownika odpowiedniego przycisku.
Po pewnym czasie wyniki pomiarów zostaną wyświetlone na ekranie telefonu.

## Mierzone parametry

System umożliwia pomiar wybranych parametrów kondensatora:
* pojemność C - [opis metody](doc/pomiar_pojemnosci.md)
* zastępcza rezystancja szeregowa ESR (ang. equivalent series resistance) - [opis metody](doc/pomiar_ESR.md)

## Układ pomiarowy

Układ pomiarowy jest oparty o płytkę *ESP32-WROOM-32UE* zasilaną napięciem 3.3V. 
Płytka posiada moduł Bluetooth oraz Wi-Fi i umożliwia podłączenie zewnętrznej anteny. 
Poniżej zdjęcie prototypowego układu umożliwiającego pomiar pojemności. 
Kod źródłowy wykorzystany do pomiaru znajduje się w katalogu *src/*.

![image](doc/images/board_medium.png)

Poniżej przedstawione jest rozmieszczenie pinów na zastosowanej płytce.

![image](doc/images/pinout_esp32.png)
