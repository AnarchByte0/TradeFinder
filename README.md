# Trade Finder

A client-side Fabric & NeoForge mod that helps you find the exact enchanted book trades you want from Librarian Villagers — with a clean icon UI, category sorting, one-click min-price presets, Auto-Buy, Auto-Disconnect, configurable tick delay, cured villager discounts, and 16 languages.

> **Continuation / Fork:** Trade Finder is an active continuation of [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) by **Greenman999**, licensed under [GPL-3.0](https://github.com/AnarchByte0/TradeFinder/blob/main/LICENSE).  
> Compared to the original, this fork adds a redesigned UI with item icons and category sorting, one-click minimum-price presets, custom preset management, improved `/tf` commands with tab completion, smart auto-detection, safety checks, expanded localization, and multi-version Fabric & NeoForge support.

![Trade Finder UI](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Features

- **Modern Enchantment Browser** — Enchantments are organized into clear categories (**General**, **Tool**, **Weapon**, **Armor**, **Bow/Crossbow**, **Trident**, **Fishing**, **Curses**, **Other**) with item icons and color-coded accents.
- **Fast Selection & Price Hints**
  - **Left-click** to toggle an enchantment on/off.
  - **Right-click** to toggle an enchantment on/off — when enabling, sets **max level & vanilla minimum emerald price** automatically.
  - **Scroll** over price/level fields to adjust values quickly.
  - **Dynamic tooltips** showing exact vanilla emerald ranges (including 2× treasure book prices).
- **One-Click Quick Presets** — Instantly configure popular bundles (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) at max level and minimum price.
- **Custom Presets** — Save, cycle (`▾`), load, and delete your own presets in the UI or via `/tf preset`.
- **Smart Auto-Detect & Safety** — Automatically locates the nearest librarian and lectern when starting, prevents accidental axe breakage, warns when out of lecterns or out of range, includes packet/profession watchdogs so searching never hangs, respects cured villager discounts, and supports optional **Max tries**, **Match ANY / ALL**, **Auto-Buy** (locks trade with 1 book), **Auto-Disconnect**, configurable **Delay (ticks)**, live actionbar **last rolled trade**, and sound notifications.
- **Search & Filtering** — Filter by category or active selections, search by name/ID/category, and reset with one click (`×` / `Reset` / `Min$`).
- **Native Localization** — Built-in translations for **16 locales** (**English (US & UK)**, **Ukrainian**, **Polish**, **Spanish (ES & MX)**, **Portuguese (BR)**, **French**, **German**, **Italian**, **Czech**, **Turkish**, **Japanese**, **Korean**, and **Chinese (Simplified & Traditional)**), using Minecraft's own language keys for enchantments, items, and toggles.

---

## Quick Start

1. Place a lectern in front of an unlocked Librarian Villager (keep spare lecterns in your inventory/off-hand and an axe in your main hand).
2. Press **`C`** (or run `/tf`) to open the config screen and pick the enchantments or a quick preset.
3. Press **`I`** while looking at the lectern (or run `/tf auto`) to select your target — if none is selected, Trade Finder will auto-detect the nearest pair on start.
4. Press **`O`** or click **Start Search** to begin, and press **`O`** / **Stop Search** / `/tf stop` anytime to stop.

> **Note:** Check your server's rules before using trade automation mods on multiplayer servers.

---

## Requirements

- **Environment:** Client-side only (no server installation needed)
- **Mod Loader:** [Fabric](https://fabricmc.net/) or [NeoForge](https://neoforged.net/)
- **Fabric dependencies:** [Fabric API](https://modrinth.com/mod/fabric-api) (required), [Mod Menu](https://modrinth.com/mod/modmenu) (optional)
- **NeoForge dependencies:** None (built-in config screen button)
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
| `/tf delay <0-100>` | Set delay between actions in ticks |
| `/tf preset quick <id>` | Apply a built-in quick preset (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Manage custom presets (with tab completion) |
| `/tf stop` | Stop searching |

</details>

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
- **License:** [GPL-3.0](https://github.com/AnarchByte0/TradeFinder/blob/main/LICENSE)
