<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Trade Finder logo" width="96" height="96" />

# Trade Finder

### Modern Librarian Villager Trade Finder for Minecraft

**Automatically find the exact enchanted book trades you want from Librarian Villagers on Fabric and NeoForge (Minecraft 1.16.5–26.4.x) — client-side only.**

Free, open-source continuation of [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) with a redesigned icon UI, category sorting, one-click minimum-price presets, **Auto-Buy**, **Auto-Disconnect**, configurable tick delay, cured villager discounts, and **16 native languages**.

[![Latest Release](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#download--install)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#download--install)
[![Side](https://img.shields.io/badge/Environment-Client--side-orange?style=for-the-badge)](#download--install)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-green?style=for-the-badge)](#credits--license)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Download & Install](#download--install) • [Quick Start](#quick-start) • [Why Players Use Trade Finder](#why-players-use-trade-finder) • [Commands & Keybindings](#commands--keybindings) • [Supported Versions](#supported-versions) • [FAQ](#faq) • [Credits & License](#credits--license)

**English** • [Українська](README.uk.md) • [Deutsch](README.de.md) • [Español](README.es.md) • [Français](README.fr.md) • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

![Trade Finder UI](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Download & Install

Download the matching JAR for your Minecraft version and loader from **[Modrinth](https://modrinth.com/project/tradefinder/versions)** or **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)**.

### Fabric (`1.16.5`–`26.4.1`)
1. Install [Fabric Loader](https://fabricmc.net/) and [Fabric API](https://modrinth.com/mod/fabric-api) *(optional: [Mod Menu](https://modrinth.com/mod/modmenu))*.
2. Drop `tradefinder-<version>+mc<mc>-fabric.jar` into your `mods/` folder.
3. Launch Minecraft and press **`C`** (or run `/tf`) to open the UI.

### NeoForge (`1.20.4`–`26.4.1`)
1. Install [NeoForge](https://neoforged.net/) *(no extra dependencies needed — built-in config button included)*.
2. Drop `tradefinder-<version>+mc<mc>-neoforge.jar` into your `mods/` folder.
3. Launch Minecraft and press **`C`** (or run `/tf`) to open the UI.

---

## Quick Start

1. Place a lectern in front of an unlocked Librarian Villager (keep spare lecterns in your inventory/off-hand and an axe in your main hand).
2. Press **`C`** (or run `/tf`) to open the config UI and pick enchantments or click a **Quick Preset**.
3. Press **`I`** while looking at the lectern (or run `/tf auto`) — if none is selected, Trade Finder automatically detects the nearest pair on start.
4. Press **`O`** or click **Start Search** to begin; press **`O`**, **Stop Search**, or `/tf stop` anytime to stop.

> **Note:** Check your server's rules before using trade automation mods on multiplayer servers.

---

## Why Players Use Trade Finder

* **Modern Enchantment Browser:** Enchantments grouped into clear categories (**General**, **Tool**, **Weapon**, **Armor**, **Bow/Crossbow**, **Trident**, **Fishing**, **Curses**, **Other**) with item icons and color-coded accents.
* **Fast LMB / RMB Toggle & Price Hints:**
  * **Left-click** anywhere on a row (outside input boxes) to toggle an enchantment on/off.
  * **Right-click** to toggle on/off — when enabling, automatically sets **max level & vanilla minimum emerald price**.
  * **Scroll** over price/level fields to adjust values quickly.
  * **Dynamic tooltips** showing exact vanilla emerald ranges (including 2× treasure book prices).
* **One-Click Quick Presets & Custom Presets:** Instantly apply bundles (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) or save/cycle (`▾`)/load/delete your own presets.
* **Reliability & Safety Watchdogs:** Prevents accidental axe breakage, warns when out of lecterns or out of range, includes packet/profession watchdogs so searching never hangs, stops packet spam while waiting, and respects **cured villager discounts** (`getCostA()`).
* **AFK Features:** Optional **Auto-Buy** (buys strictly 1 book to lock the trade), **Auto-Disconnect**, configurable **Delay (0–100 ticks)**, **Max tries**, **Match ANY / ALL**, live actionbar **last rolled trade**, and sound alerts.
* **16 Native Locales:** English (US & UK), Ukrainian, Polish, Spanish (ES & MX), Portuguese (BR), French, German, Italian, Czech, Turkish, Japanese, Korean, and Chinese (Simplified & Traditional) — using Minecraft's own language keys for enchantments, items, and toggles.

### Trade Finder vs. Original Librarian Trade Finder

| Feature | Trade Finder | Original Librarian Trade Finder |
| :--- | :--- | :--- |
| **Minecraft Versions** | **`1.16.5`–`26.4.1`** | Stops at `26.1.2` |
| **Mod Loaders** | **Fabric + NeoForge** | Fabric only |
| **UI & Presets** | **Icons, categories, search, Quick & Custom presets** | Basic flat list |
| **Cured Villager Discounts** | **Fixed (`getCostA()`)** | Checks base cost |
| **Packet & Profession Watchdogs** | **Built-in (no infinite hang)** | Not included |
| **Auto-Buy / Auto-DC / Tick Delay** | **Built-in** | Not included |
| **Translations** | **16 locales** | Limited |

---

## Commands & Keybindings

### Default Keybindings
| Action | Default Key |
| :--- | :--- |
| **Select Lectern & Librarian** *(auto fallback)* | `I` |
| **Start / Stop Search** | `O` |
| **Open Config UI** | `C` |

### Commands (`/tf` or `/tradefinder`)
| Command | Description |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | Open the settings UI |
| `/tf help` | Show command & keybind summary |
| `/tf status` | Show current state, target coordinates/distance, and active enchantments |
| `/tf select [manual\|auto]` | Select lectern & librarian |
| `/tf auto` | Auto-detect the nearest librarian & lectern |
| `/tf start` / `/tf search` | Start searching for enabled enchantments |
| `/tf search <enchant> best\|min` | Search max level at minimum emerald price |
| `/tf search <enchant> [lvl] [maxPrice]` | Search a single enchantment |
| `/tf minmax` | Set all selected enchantments to max level & minimum price |
| `/tf delay <0-100>` | Set delay between actions in ticks |
| `/tf preset quick <id>` | Apply a built-in quick preset (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Manage custom presets (with tab completion) |
| `/tf stop` | Stop searching |

---

## Supported Versions

| Loader | Minecraft Versions | Dependencies |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api) (required), [Mod Menu](https://modrinth.com/mod/modmenu) (optional) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | None (built-in config screen button) |

See the full compatibility table in [versions/README.md](versions/README.md).

---

## FAQ

**Does Trade Finder need to be installed on the server?**
No. It is **100% client-side**.

**Why did Trade Finder buy only 1 book with Auto-Buy?**
Auto-Buy uses a single `PICKUP` click on the result slot specifically to lock the librarian's profession with 1 book without wasting emeralds.

**How do I report a bug or request a version?**
[Open an issue on GitHub](https://github.com/AnarchByte0/TradeFinder/issues/new/choose) with your Minecraft version, loader (`Fabric` / `NeoForge`), and `logs/latest.log`.

---

## Support

If you find **Trade Finder** useful, consider supporting development:
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## Credits & License

- **Original project:** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) by **Greenman999**
- **Contributors & community ideas (upstream PRs/issues):** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **Source & Issues:** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Report a Bug](https://github.com/AnarchByte0/TradeFinder/issues)
- **License:** [GPL-3.0](LICENSE)
