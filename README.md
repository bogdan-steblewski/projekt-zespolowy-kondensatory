# System mikrokontrolerowy do pomiaru wybranych parametrów kondensatorów

## Zarys funkcjonalności

W funkcjonalności projektu zawierać się będzie układ mikrokontrolerowy,
którego zadaniem będzie zmierzenie wybranych parametrów wybranego przez 
użytkownika kondensatora. Układ będzie w stanie poprawnie zmierzyć parametry 
kondensatora niezależnie od jego polaryzacji. 

Do wartości mierzonych należeć będą: pojemność, rezystancja, indukcyjność,
czas trwania pomiaru

Na bazie zmierzonych wartości można również określić różnicę między pojemnością 
nominalną a rzeczywistą, szacując w ten sposób degradację i dokładność
wykonania kondensatora (tj. czy mieści się w podanej przez producenta
tolerancji).

Częścią projektu będzie również aplikacja mobilna agregująca oraz 
przedstawiająca wyniki pomiarów. Układ będzie parowany z aplikacją mobilną tak, 
aby możliwa była komunikacja i pobieranie wyników.

## Elementy układu

```mermaid
graph TB
    ps((Źródło zasilania<br>USB)) --> sq
    sq[Mikrokontroler klasy ESP32] --> ci(((Kondensator)))
    sq --> app[Aplikacja moblina]

```

## Sposób działania

Pomiar będzie rozpoczynany po naciśnięciu przez użytkownika przycisku 'START'.
Po pewnym określonym czasie wyniki pomiarów będą przesyłane do aplikacji
mobilnej. Będą możliwe dwa tryby pracy: pomiar jednostkowy oraz pomiar ciągły,
wybór sterowany będzie za pomocą przełącznika.

## Mierzone parametry

System umożliwia pomiar wybranych parametrów kondensatora:
* pojemność C - [opis metody](doc/pomiar_pojemnosci.md)
* zastępcza rezystancja szeregowa ESR (ang. equivalent series resistance) - [opis metody](doc/pomiar_ESR.md)

## Układ pomiarowy

Układ pomiarowy zostanie oparty o płytkę ESP32-WROOM-32UE zasilaną napięciem 3.3V. Płytka posiada moduł Bluetooth oraz Wi-Fi i umożliwia podłączenie zewnętrznej anteny.
