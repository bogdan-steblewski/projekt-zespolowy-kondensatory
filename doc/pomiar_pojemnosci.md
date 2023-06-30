# Wyznaczanie pojemności kondensatorów elektrolitycznych - Metody pomiarów

## Wyznaczanie pojemności metodą pomiaru czasu osiągnięcia zadanego napięcia

Napięcie na kondensatorze podczas ładowania zmienia się zgodnie z zależnością:

$$
\begin{equation}
V_C=V_S(1-e^{(\frac{-t}{RC})})
\end{equation}
$$

Ze wzoru $(1)$ wyznaczamy $C$:

$$
\begin{equation}
C=\frac{-t}{R \cdot ln(1-\frac{V_C}{V_S})}
\end{equation}
$$

Dla $V_C \approx 0.632 \cdot V_S$ otrzymamy stałą czasową 

$$
\begin{equation}
\tau = RC
\end{equation}
$$

Wartość $V_C$, dla którego będziemy mierzyć pojemność wybieramy arbitralnie. Może to być np połowa wartości $V_S$. System ładuje kondensator od zera poprzez rezystor $R$ napięciem $V_S$ i mierzy czas, po którym napięcie na kondensatorze wyniesie założone $V_C$. Jedyną niewiadomą jest pojemność kondensatora, którą łatwo obliczamy ze wzoru $(2)$.

Schmat układu przedstawiony jest na rysunku poniżej:

[Edit]: W ostatecznej wersji układu do ładowania użyty jest jedynie rezystor $R2$, a rezystor $R4$ ma wartość $330 \Omega$.

![image](images/miernik_pojemnosci_schemat.png "Schemat miernika pojemnosci")

Przykładowe czasy ładowania kondensatorów do napięcia $V_C \approx 0.632 \cdot V_S$ przedstawia tabela 1. oraz wykres 1.

![image](images/stale_czasowe.png "Stałe czasowe")

*Tabela 1. Stałe czasowe $\tau=RC$ dla różnych wielkości pojemności $C$ i rezystancji $R$.*

![image](images/czas_ladowania_pojemnosci.png)

*Wykres 1. Czas ładowania pojemności $C$ przez rezystancję $R$.*

## Wyznaczanie pojemności metodą pomiaru czasu rozładowania

Metoda pomiaru czasu rozładowania kondesatora jest analogiczna do omówionej wcześniej, jednak napięcia mierzy się podczas rozładowywania, zamiast ładowania kondensatora.

Na potrzeby projektu zostanie wykorzystana metoda pomiaru podczas ładowania kondensatora.

# Rozwiązania od strony elektronicznej, które mają wpłynąć na dokładność pomiaru
* filtry na zasilaniu (chociaż mogą być zbędne, bo na płytce rozwojowej już są zastosowane). Ogólnie USB chyba może trochę siać impulsami
* zewnętrzna antena IPEX (nie na PCB), co umożliwi odizolowanie układu od fal radiowych.
