<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Trade Finder Logo" width="96" height="96" />

# Trade Finder

### Moderner Bibliothekar-Dorfbewohner-Handelsfinder für Minecraft

**Finde automatisch genau die verzauberten Bücher, die du von Bibliothekaren möchtest — für Fabric und NeoForge (Minecraft 1.16.5–26.4.x), 100 % clientseitig.**

Kostenlose Open-Source-Fortsetzung von [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) mit überarbeiteter Icon-UI, Kategoriesortierung, Ein-Klick-Mindestpreis-Presets, **Auto-Buy**, **Auto-Disconnect**, konfigurierbarem Tick-Delay, Rabatten geheilter Dorfbewohner und **16 Sprachen**.

[![Neuestes Release](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#download--installation)
[![Loader](https://img.shields.io/badge/Loader-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#download--installation)
[![Seite](https://img.shields.io/badge/Umgebung-Clientseitig-orange?style=for-the-badge)](#download--installation)
[![Lizenz: GPL-3.0](https://img.shields.io/badge/Lizenz-GPL--3.0-green?style=for-the-badge)](#danksagung--lizenz)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Download & Installation](#download--installation) • [Schnellstart](#schnellstart) • [Warum Trade Finder?](#warum-trade-finder) • [Befehle & Tastenbelegung](#befehle--tastenbelegung) • [Unterstützte Versionen](#unterstützte-versionen) • [FAQ](#faq) • [Danksagung & Lizenz](#danksagung--lizenz)

[English](README.md) • [Українська](README.uk.md) • **Deutsch** • [Español](README.es.md) • [Français](README.fr.md) • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

![Trade Finder UI](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Download & Installation

Lade die passende JAR-Datei für deine Minecraft-Version und deinen Loader von **[Modrinth](https://modrinth.com/project/tradefinder/versions)** oder **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)** herunter.

### Fabric (`1.16.5`–`26.4.1`)
1. Installiere [Fabric Loader](https://fabricmc.net/) und [Fabric API](https://modrinth.com/mod/fabric-api) *(optional: [Mod Menu](https://modrinth.com/mod/modmenu))*.
2. Lege `tradefinder-<version>+mc<mc>-fabric.jar` in deinen `mods/`-Ordner.
3. Starte Minecraft und drücke **`C`** (oder führe `/tf` aus), um die Oberfläche zu öffnen.

### NeoForge (`1.20.4`–`26.4.1`)
1. Installiere [NeoForge](https://neoforged.net/) *(keine zusätzlichen Abhängigkeiten nötig — eingebauter Konfigurationsbutton inklusive)*.
2. Lege `tradefinder-<version>+mc<mc>-neoforge.jar` in deinen `mods/`-Ordner.
3. Starte Minecraft und drücke **`C`** (oder führe `/tf` aus), um die Oberfläche zu öffnen.

---

## Schnellstart

1. Platziere ein Lesepult vor einem noch nicht gehandelten Bibliothekar (behalte Ersatz-Lesepulte im Inventar/in der Nebenhand und eine Axt in der Haupthand).
2. Drücke **`C`** (oder `/tf`), um die Einstellungen zu öffnen, und wähle Verzauberungen oder ein **Quick Preset**.
3. Drücke **`I`**, während du auf das Lesepult schaust (oder `/tf auto`) — ohne Auswahl erkennt Trade Finder das nächste Paar beim Start automatisch.
4. Drücke **`O`** oder klicke auf **Start Search**; stoppe jederzeit mit **`O`**, **Stop Search** oder `/tf stop`.

> **Hinweis:** Prüfe auf Mehrspieler-Servern immer zuerst die Serverregeln, bevor du Handels-Automatisierung nutzt.

---

## Warum Trade Finder?

* **Moderner Verzauberungs-Browser:** Verzauberungen übersichtlich sortiert (**Allgemein**, **Werkzeug**, **Waffe**, **Rüstung**, **Bogen/Armbrust**, **Dreizack**, **Angeln**, **Flüche**, **Sonstiges**) mit Item-Icons und Farbakzenten.
* **Schnelles LMB/RMB-Umschalten & Preishinweise:**
  * **Linksklick** auf eine Zeile (außerhalb der Eingabefelder) schaltet eine Verzauberung ein/aus.
  * **Rechtsklick** schaltet ein/aus — beim Aktivieren werden automatisch **maximales Level & Vanilla-Mindestpreis in Smaragden** gesetzt.
  * **Mausrad** über Preis-/Levelfeldern ändert Werte blitzschnell.
  * **Dynamische Tooltips** zeigen exakte Vanilla-Smaragdspannen (inkl. 2× Preis für Schatzverzauberungen).
* **Ein-Klick-Quick-Presets & Eigene Presets:** Wende sofort Pakete an (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) oder speichere/wechsle (`▾`)/lade/lösche eigene Presets.
* **Zuverlässigkeit & Watchdogs:** Verhindert versehentliches Zerbrechen der Axt, warnt bei fehlenden Lesepulten oder zu großer Entfernung, enthält Paket-/Berufs-Watchdogs gegen endloses Warten, verhindert Paket-Spam und berücksichtigt **Rabatte geheilter Dorfbewohner** (`getCostA()`).
* **AFK-Funktionen:** Optionales **Auto-Buy** (kauft genau 1 Buch zum Sperren des Handels), **Auto-Disconnect**, konfigurierbare **Verzögerung (0–100 Ticks)**, **Max. Versuche**, **Match ANY / ALL**, Live-Actionbar mit dem **zuletzt gewürfelten Handel** und Sound-Benachrichtigungen.
* **16 native Sprachen:** Englisch (US & UK), Ukrainisch, Polnisch, Spanisch (ES & MX), Portugiesisch (BR), Französisch, Deutsch, Italienisch, Tschechisch, Türkisch, Japanisch, Koreanisch und Chinesisch (Vereinfacht & Traditionell) — nutzt Minecrafts eigene Sprachschlüssel.

### Trade Finder vs. Original Librarian Trade Finder

| Funktion | Trade Finder | Original Librarian Trade Finder |
| :--- | :--- | :--- |
| **Minecraft-Versionen** | **`1.16.5`–`26.4.1`** | Endet bei `26.1.2` |
| **Mod-Loader** | **Fabric + NeoForge** | Nur Fabric |
| **UI & Presets** | **Icons, Kategorien, Suche, Quick- & Custom-Presets** | Einfache flache Liste |
| **Rabatte geheilter Dorfbewohner** | **Behoben (`getCostA()`)** | Prüft Grundpreis |
| **Paket- & Berufs-Watchdogs** | **Integriert (kein Hängenbleiben)** | Nicht enthalten |
| **Auto-Buy / Auto-DC / Tick-Delay** | **Integriert** | Nicht enthalten |
| **Übersetzungen** | **16 Sprachen** | Begrenzt |

---

## Befehle & Tastenbelegung

### Standard-Tastenbelegung
| Aktion | Standardtaste |
| :--- | :--- |
| **Lesepult & Bibliothekar auswählen** *(Auto-Fallback)* | `I` |
| **Suche starten / stoppen** | `O` |
| **Einstellungen öffnen** | `C` |

### Befehle (`/tf` oder `/tradefinder`)
| Befehl | Beschreibung |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | Einstellungen öffnen |
| `/tf help` | Übersicht über Befehle & Tasten |
| `/tf status` | Aktueller Status, Koordinaten/Entfernung & aktive Verzauberungen |
| `/tf select [manual\|auto]` | Lesepult & Bibliothekar auswählen |
| `/tf auto` | Nächsten Bibliothekar & Lesepult automatisch erkennen |
| `/tf start` / `/tf search` | Suche für aktivierte Verzauberungen starten |
| `/tf search <enchant> best\|min` | Maximales Level zum Mindestpreis suchen |
| `/tf search <enchant> [lvl] [maxPrice]` | Eine einzelne Verzauberung suchen |
| `/tf minmax` | Alle gewählten Verzauberungen auf Max-Level & Mindestpreis setzen |
| `/tf delay <0-100>` | Verzögerung zwischen Aktionen in Ticks setzen |
| `/tf preset quick <id>` | Integriertes Preset anwenden (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Eigene Presets verwalten (mit Tab-Vervollständigung) |
| `/tf stop` | Suche stoppen |

---

## Unterstützte Versionen

| Loader | Minecraft-Versionen | Abhängigkeiten |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api) (erforderlich), [Mod Menu](https://modrinth.com/mod/modmenu) (optional) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | Keine (eingebauter Konfigurationsbutton) |

Die vollständige Kompatibilitätstabelle findest du in [versions/README.md](versions/README.md).

---

## FAQ

**Muss Trade Finder auf dem Server installiert sein?**
Nein. Die Mod ist **100 % clientseitig**.

**Warum kauft Auto-Buy nur 1 Buch?**
Auto-Buy führt genau einen `PICKUP`-Klick auf den Ergebnis-Slot aus, um den Beruf des Bibliothekars mit nur 1 Buch zu sperren, ohne Smaragde zu verschwenden.

**Wie melde ich einen Fehler oder wünsche eine Version?**
[Erstelle ein Issue auf GitHub](https://github.com/AnarchByte0/TradeFinder/issues/new/choose) mit Minecraft-Version, Loader (`Fabric` / `NeoForge`) und `logs/latest.log`.

---

## Unterstützung

Wenn dir **Trade Finder** gefällt, kannst du die Entwicklung unterstützen:
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## Danksagung & Lizenz

- **Originalprojekt:** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) von **Greenman999**
- **Mitwirkende & Community-Ideen (Upstream-PRs/Issues):** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **Quellcode & Issues:** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Fehler melden](https://github.com/AnarchByte0/TradeFinder/issues)
- **Lizenz:** [GPL-3.0](LICENSE)
