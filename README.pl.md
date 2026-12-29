<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Logo Trade Finder" width="96" height="96" />

# Trade Finder

### Nowoczesna Wyszukiwarka Ofert Bibliotekarza dla Minecraft

**Automatycznie znajduj dokładnie te zaklęte książki, których szukasz u osadników bibliotekarzy na Fabric i NeoForge (Minecraft 1.16.5–26.4.x) — w 100 % po stronie klienta.**

Darmowa, otwartoźródłowa kontynuacja [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) z odświeżonym interfejsem z ikonami, sortowaniem kategorii, presetami minimalnej ceny jednym kliknięciem, **Auto-Buy**, **Auto-Disconnect**, konfiguracją opóźnienia w tickach, zniżkami wyleczonych osadników i **16 językami**.

[![Najnowsze wydanie](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#pobieranie-i-instalacja)
[![Loadery](https://img.shields.io/badge/Loadery-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#pobieranie-i-instalacja)
[![Strona](https://img.shields.io/badge/Środowisko-Klient-orange?style=for-the-badge)](#pobieranie-i-instalacja)
[![Licencja: GPL-3.0](https://img.shields.io/badge/Licencja-GPL--3.0-green?style=for-the-badge)](#podziękowania-i-licencja)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Pobieranie i instalacja](#pobieranie-i-instalacja) • [Szybki start](#szybki-start) • [Dlaczego Trade Finder?](#dlaczego-trade-finder) • [Komendy i klawisze](#komendy-i-klawisze) • [Wspierane wersje](#wspierane-wersje) • [FAQ](#faq) • [Podziękowania i licencja](#podziękowania-i-licencja)

[English](README.md) • [Українська](README.uk.md) • [Deutsch](README.de.md) • [Español](README.es.md) • [Français](README.fr.md) • **Polski** • [中文](README.zh.md)

</div>

---

![Interfejs Trade Finder](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Pobieranie i instalacja

Pobierz plik JAR odpowiedni dla Twojej wersji Minecraft i loadera z **[Modrinth](https://modrinth.com/project/tradefinder/versions)** lub **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)**.

### Fabric (`1.16.5`–`26.4.1`)
1. Zainstaluj [Fabric Loader](https://fabricmc.net/) oraz [Fabric API](https://modrinth.com/mod/fabric-api) *(opcjonalnie: [Mod Menu](https://modrinth.com/mod/modmenu))*.
2. Umieść `tradefinder-<version>+mc<mc>-fabric.jar` w folderze `mods/`.
3. Uruchom Minecraft i naciśnij **`C`** (lub wpisz `/tf`), aby otworzyć interfejs.

### NeoForge (`1.20.4`–`26.4.1`)
1. Zainstaluj [NeoForge](https://neoforged.net/) *(brak dodatkowych zależności — wbudowany przycisk konfiguracji)*.
2. Umieść `tradefinder-<version>+mc<mc>-neoforge.jar` w folderze `mods/`.
3. Uruchom Minecraft i naciśnij **`C`** (lub wpisz `/tf`), aby otworzyć interfejs.

---

## Szybki start

1. Postaw pulpit przed osadnikiem bibliotekarzem bez zablokowanych ofert (miej zapasowe pulpity w ekwipunku/drugiej ręce i siekierę w głównej ręce).
2. Naciśnij **`C`** (lub `/tf`), aby otworzyć konfigurację i wybrać zaklęcia lub **Quick Preset**.
3. Naciśnij **`I`** patrząc na pulpit (lub `/tf auto`) — bez wyboru Trade Finder automatycznie wykryje najbliższą parę przy starcie.
4. Naciśnij **`O`** lub kliknij **Start Search**; zatrzymaj w dowolnej chwili za pomocą **`O`**, **Stop Search** lub `/tf stop`.

> **Uwaga:** Sprawdź regulamin serwera przed użyciem automatyzacji handlu na serwerach wieloosobowych.

---

## Dlaczego Trade Finder?

* **Nowoczesna Przeglądarka Zaklęć:** Zaklęcia pogrupowane w przejrzyste kategorie (**Ogólne**, **Narzędzia**, **Broń**, **Zbroja**, **Łuk/Kusza**, **Trójząb**, **Wędkarstwo**, **Klątwy**, **Inne**) z ikonami przedmiotów i akcentami kolorystycznymi.
* **Szybkie przełączanie LPM/PPM i podpowiedzi cen:**
  * **LPM** w wiersz (poza polami tekstowymi) włącza/wyłącza zaklęcie.
  * **PPM** włącza/wyłącza — przy włączeniu automatycznie ustawia **maksymalny poziom i minimalną cenę vanilla w szmaragdach**.
  * **Kółko myszy** nad polami ceny/poziomu szybko zmienia wartości.
  * **Dynamiczne tooltipy** pokazujące dokładne zakresy cen (w tym 2× dla zaklęć skarbów).
* **Szybkie i własne presety:** Jednym kliknięciem zastosuj zestaw (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) albo zapisuj/przełączaj (`▾`)/wczytuj/usuwaj własne presety.
* **Niezawodność i Watchdogi:** Chroni siekierę przed zniszczeniem, ostrzega o braku pulpitów lub zbyt dużej odległości, posiada watchdogi pakietów/profesji zapobiegające zawieszeniu, usuwa spam pakietów i uwzględnia **zniżki wyleczonych osadników** (`getCostA()`).
* **Funkcje AFK:** Opcjonalny **Auto-Buy** (kupuje dokładnie 1 książkę, aby zablokować ofertę), **Auto-Disconnect**, konfigurowalne **opóźnienie (0–100 ticków)**, **Maks. prób**, **Match ANY / ALL**, pasek akcji z **ostatnią ofertą** i powiadomienia dźwiękowe.
* **16 natywnych języków:** Angielski (US & UK), ukraiński, polski, hiszpański (ES & MX), portugalski (BR), francuski, niemiecki, włoski, czeski, turecki, japoński, koreański i chiński (uproszczony i tradycyjny) — z użyciem natywnych kluczy Minecrafta.

### Trade Finder vs. Original Librarian Trade Finder

| Funkcja | Trade Finder | Original Librarian Trade Finder |
| :--- | :--- | :--- |
| **Wersje Minecraft** | **`1.16.5`–`26.4.1`** | Kończy się na `26.1.2` |
| **Loadery** | **Fabric + NeoForge** | Tylko Fabric |
| **UI i Presety** | **Ikony, kategorie, wyszukiwanie, presety szybkie i własne** | Prosta płaska lista |
| **Zniżki wyleczonych osadników** | **Naprawione (`getCostA()`)** | Sprawdza cenę bazową |
| **Watchdogi pakietów i profesji** | **Wbudowane (bez zawieszeń)** | Brak |
| **Auto-Buy / Auto-DC / Opóźnienie** | **Wbudowane** | Brak |
| **Tłumaczenia** | **16 języków** | Ograniczone |

---

## Komendy i klawisze

### Domyślne klawisze
| Akcja | Domyślny klawisz |
| :--- | :--- |
| **Wybierz pulpit i bibliotekarza** *(auto fallback)* | `I` |
| **Uruchom / Zatrzymaj wyszukiwanie** | `O` |
| **Otwórz interfejs konfiguracji** | `C` |

### Komendy (`/tf` lub `/tradefinder`)
| Komenda | Opis |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | Otwórz interfejs konfiguracji |
| `/tf help` | Wyświetl podsumowanie komend i klawiszy |
| `/tf status` | Pokaż status, współrzędne/dystans i aktywne zaklęcia |
| `/tf select [manual\|auto]` | Wybierz pulpit i bibliotekarza |
| `/tf auto` | Automatycznie wykryj najbliższego bibliotekarza i pulpit |
| `/tf start` / `/tf search` | Rozpocznij wyszukiwanie włączonych zaklęć |
| `/tf search <enchant> best\|min` | Szukaj maks. poziomu w minimalnej cenie |
| `/tf search <enchant> [lvl] [maxPrice]` | Szukaj pojedynczego zaklęcia |
| `/tf minmax` | Ustaw wszystkie wybrane na maks. poziom i minimalną cenę |
| `/tf delay <0-100>` | Ustaw opóźnienie między akcjami w tickach |
| `/tf preset quick <id>` | Zastosuj szybki preset (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Zarządzaj własnymi presetami (z uzupełnianiem Tab) |
| `/tf stop` | Zatrzymaj wyszukiwanie |

---

## Wspierane wersje

| Loader | Wersje Minecraft | Zależności |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api) (wymagane), [Mod Menu](https://modrinth.com/mod/modmenu) (opcjonalne) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | Brak (wbudowany przycisk konfiguracji) |

Pełną tabelę kompatybilności znajdziesz w [versions/README.md](versions/README.md).

---

## FAQ

**Czy Trade Finder musi być zainstalowany na serwerze?**
Nie. Mod działa **w 100 % po stronie klienta**.

**Dlaczego Auto-Buy kupuje tylko 1 książkę?**
Auto-Buy wykonuje jedno kliknięcie `PICKUP` na slocie wyniku, aby zablokować profesję bibliotekarza jedną książką bez marnowania szmaragdów.

**Jak zgłosić błąd lub poprosić o nową wersję?**
[Otwórz zgłoszenie na GitHubie](https://github.com/AnarchByte0/TradeFinder/issues/new/choose), podając wersję Minecraft, loader (`Fabric` / `NeoForge`) oraz `logs/latest.log`.

---

## Wsparcie

Jeśli **Trade Finder** jest dla Ciebie pomocny, możesz wesprzeć rozwój projektu:
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## Podziękowania i licencja

- **Oryginalny projekt:** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) — **Greenman999**
- **Współtwórcy i pomysły społeczności (PRs/issues):** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **Kod źródłowy i błędy:** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Zgłoś błąd](https://github.com/AnarchByte0/TradeFinder/issues)
- **Licencja:** [GPL-3.0](LICENSE)
