# TradeFinder

A client-side Fabric mod that helps you find the exact enchanted book trades you want from Librarian Villagers — with a clean icon UI, category sorting, one-click presets, and native game translations.

> **Continuation / Fork:** TradeFinder is an active continuation of [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) by **Greenman999**, licensed under [GPL-3.0](https://github.com/AnarchByte0/TradeFinder/blob/main/LICENSE).  
> Compared to the original, this fork adds a redesigned UI with item icons and category sorting, one-click minimum-price presets, custom preset management, improved `/tf` commands with tab completion, smart auto-detection, safety checks, expanded localization, and multi-version Fabric support.

![TradeFinder UI](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd_350.webp)

---

## Features

- **Modern Enchantment Browser** — Enchantments are organized into clear categories (**General**, **Tool**, **Weapon**, **Armor**, **Bow/Crossbow**, **Trident**, **Fishing**, **Curses**, **Other**) with item icons and color-coded accents.
- **Fast Selection & Price Hints**
  - **Left-click** to toggle an enchantment.
  - **Right-click** to enable it instantly at **max level & vanilla minimum emerald price**.
  - **Scroll** over price/level fields to adjust values quickly.
  - **Dynamic tooltips** showing exact vanilla emerald ranges (including 2× treasure book prices).
- **One-Click Quick Presets** — Instantly configure popular bundles (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) at max level and minimum price.
- **Custom Presets** — Save, cycle (`▾`), load, and delete your own presets in the UI or via `/tf preset`.
- **Smart Auto-Detect & Safety** — Automatically locates the nearest librarian and lectern when starting, prevents accidental axe breakage, warns when out of lecterns or out of range, and supports optional **Max tries**, **Match ANY / ALL**, and sound notifications.
- **Search & Filtering** — Filter by category or active selections, search by name/ID/category, and reset with one click (`×` / `Reset` / `Min$`).
- **Native Localization** — Built-in translations for **English**, **Ukrainian**, **Russian**, **German**, and **Chinese**, using Minecraft's own language keys for enchantments, items, and toggles.

---

## Quick Start

1. Place a lectern in front of an unlocked Librarian Villager (keep spare lecterns in your inventory/off-hand and an axe in your main hand).
2. Press **`C`** (or run `/tf`) to open the config screen and pick the enchantments or a quick preset.
3. Press **`I`** while looking at the lectern (or run `/tf auto`) to select your target — if none is selected, TradeFinder will auto-detect the nearest pair on start.
4. Press **`O`** or click **Start Search** to begin, and press **`O`** / **Stop Search** / `/tf stop` anytime to stop.

> **Note:** Check your server's rules before using trade automation mods on multiplayer servers.

---

## Requirements

- **Environment:** Client-side only (no server installation needed)
- **Mod Loader:** [Fabric](https://fabricmc.net/)
- **Required:** [Fabric API](https://modrinth.com/mod/fabric-api)
- **Optional:** [Mod Menu](https://modrinth.com/mod/modmenu) (adds a button to open TradeFinder settings from the Mods menu)
- **Supported Versions:** Download the matching JAR from the [Versions](https://modrinth.com/project/tradefinder/versions) tab (see the full compatibility table on [GitHub](https://github.com/AnarchByte0/TradeFinder/blob/main/versions/README.md)).

---

<details>
<summary><b>Commands &amp; Keybindings</b></summary>

### Default Keybindings
- **`I`** — Select Lectern & Librarian (auto fallback)
- **`O`** — Start / Stop Search
- **`C`** — Open Config UI

### Commands (`/tf` or `/tradefinder`)
| Command | Description |
| --- | --- |
| `/tf` / `/tf ui` / `/tf config` | Open the settings UI |
| `/tf help` | Show command & keybind summary |
| `/tf status` | Show current state, target coordinates/distance, and active enchantments |
| `/tf select [manual\|auto]` | Select lectern & librarian |
| `/tf auto` | Auto-detect the nearest librarian & lectern |
| `/tf start` / `/tf search` | Start searching for enabled enchantments |
| `/tf search <enchant> best\|min` | Search max level at minimum emerald price |
| `/tf search <enchant> [lvl] [maxPrice]` | Search a single enchantment |
| `/tf minmax` | Set all selected enchantments to max level & minimum price |
| `/tf preset quick <id>` | Apply a built-in quick preset (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Manage custom presets (with tab completion) |
| `/tf stop` | Stop searching |

</details>

---

## Credits & License

- **Original project:** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) by **Greenman999**
- **Source & Issues:** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Report a Bug](https://github.com/AnarchByte0/TradeFinder/issues)
- **License:** [GPL-3.0](https://github.com/AnarchByte0/TradeFinder/blob/main/LICENSE)
