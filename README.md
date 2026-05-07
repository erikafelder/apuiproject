# Peripheral Sound Classifier

Studentský projekt pro předmět Aplikace umělé inteligence.

Program rozpoznává krátké zvuky počítačových periferií a okolního hardwaru.
Používá jednoduchou klasifikaci podle vlastností zvuku, ne neuronovou síť.

## Rozpoznávané kategorie

- fast_typing
- slow_typing
- space
- esc
- mouse_click
- silence
- cable_plug
- laptop_close

## Jak připravit data

Do složky `data/train` vlož vlastní WAV soubory podle kategorií:

```text
data/train/fast_typing/*.wav
data/train/slow_typing/*.wav
data/train/space/*.wav
data/train/esc/*.wav
data/train/mouse_click/*.wav
data/train/silence/*.wav
data/train/cable_plug/*.wav
data/train/laptop_close/*.wav
```

Doporučení:

- každý zvuk nahrávej jako krátký WAV soubor, ideálně 1 až 3 sekundy
- pro každou kategorii měj aspoň 8 až 15 ukázek
- nahrávej přibližně ze stejné vzdálenosti od mikrofonu
- testovací zvuky dej do `data/test`

## Jak spustit

V IntelliJ otevři celý projekt jako Maven projekt a spusť třídu:

```text
cz.osu.audio.app.Main
```

Program nejdřív načte trénovací data a potom nabídne menu.

## Princip

Z každého WAV souboru se vypočítají jednoduché příznaky:

- RMS hlasitost
- maximální hlasitost
- počet průchodů nulou
- délka zvuku
- rychlost nástupu zvuku
- jednoduchý odhad frekvenčního středu
- počet zvukových špiček za sekundu

Klasifikátor potom porovná neznámý zvuk s trénovacími ukázkami pomocí vzdálenosti příznaků a vybere nejbližší kategorii.
