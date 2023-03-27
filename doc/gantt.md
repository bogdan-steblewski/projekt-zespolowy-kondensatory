```mermaid
gantt
    title Projekt Zespołowy - Kondensatory
    dateFormat  DD-MM-YYYY
    axisFormat  %d-%m-%y
    tickInterval 1week
    todayMarker stroke-width:2px,stroke:cyan,opacity:0.5

    section Dokumentacja
    Określenie funkcjonalności           :active, a1, 13-03-2023, 7d
    Tworzenie dokumentacji technicznej   :a2, 17-04-2023, 40d
                             
    section Projekt
    Projekt Układu                       :active, p1, after a1, 18d
    Programowanie miktrokontrolera       :p2, after p1, 23d
    Tworzenie aplikacji mobilnej         :p3, after p2, 20d

    section Testy
    Testy integracyjne                   :t1, after p3, 10d

    section Prezentacja
    Przygotowanie do prezentacji         :pr1, 05-06-2023, 5d
    Prezentacja                          :crit, pr2, after pr1, 1d
```