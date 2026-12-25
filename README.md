# TradeFinder

A client-side Fabric mod that automates finding librarian villager book trades — redesigned UI with item icons, category sorting, 1-click quick presets, smart auto-detection, and native Minecraft localization across multiple Minecraft versions.

> **Continuation of [LibrarianTradeFinder](https://github.com/Greeenman999/LibrarianTradeFinder) by Greenman999.**

[![Modrinth](https://img.shields.io/badge/Modrinth-TradeFinder-1bd96a?logo=modrinth&logoColor=white)](https://modrinth.com/project/tradefinder)

## Download & Installation

Download the matching JAR for your Minecraft version from [Modrinth Versions](https://modrinth.com/project/tradefinder/versions) or [GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases) (includes `SHA256SUMS.txt`).

- **Loader:** Fabric
- **Required:** Fabric API
- **Optional:** Mod Menu
- **Supported versions:** multiple Minecraft Fabric releases (from legacy to the latest). See [versions/README.md](https://github.com/AnarchByte0/TradeFinder/blob/main/versions/README.md) for the full compatibility matrix.

## Key Features

- **Organized enchantment browser**: sorted into **General (`Mending`, `Unbreaking`)**, **Tool**, **Weapon** (Sword → Mace → Spear), **Armor** (General → Helmet → Leggings → Boots), **Bow/Crossbow**, **Trident**, **Fishing**, **Curses**, and **Other**, with Minecraft item icons and color-coded accents.
- **Fast selection**:
  - **Left-click** an enchantment to toggle it on/off.
  - **Right-click** an enchantment to enable it instantly with **max level & vanilla minimum emerald price**.
  - **Mouse wheel** over price/level fields to adjust values.
  - **Dynamic price tooltips** showing exact vanilla emerald ranges (including 2× treasure prices for `Mending`, `Frost Walker`, curses, etc.).
- **Search, Filter & Quick Reset**: live search by name/id/category, category filter button, `×` clear button, `Min$` bulk setter, and `Reset`.
- **1-Click Built-in Quick Presets**: `Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace` (all set to max level + minimum emerald price).
- **Custom Presets**: save, cycle (`▾`), load, and delete custom presets (with tab completion in commands).
- **Live Status & Controls panel** + dynamic **Start / Stop** button right inside the UI.
- **Smart Safety & Auto-Detect**: automatically finds the nearest librarian & lectern on start if none selected, and stops cleanly when axe durability is low, out of lecterns, max tries reached, or out of range.
- **Localization**: Ukrainian (`uk_ua`), English (`en_us`), Russian (`ru_ru`), German (`de_de`), Chinese (`zh_cn`), plus Minecraft's built-in translation keys (`options.on`, `options.off`, emerald/book names, live enchantment names).

## Keybindings (configurable)

| Action | Default |
| --- | --- |
| Select Lectern & Librarian (auto fallback) | `I` |
| Start / Stop Search | `O` |
| Open Config UI | `C` |

## Commands (`/tf` or `/tradefinder`)

| Command | Description |
| --- | --- |
| `/tf` / `/tf ui` / `/tf config` | Open the settings UI |
| `/tf help` | Show command & keybind summary |
| `/tf status` | Show state, target coordinates/distance, active enchantments & mode |
| `/tf select [manual\|auto]` | Select lectern & librarian (auto-detects nearby if not looking at a lectern) |
| `/tf auto` | Auto-detect nearest librarian & lectern |
| `/tf start` / `/tf search` | Start searching for enabled enchantments |
| `/tf search <enchant> best\|min` | Search max level at vanilla minimum emerald price |
| `/tf search <enchant> [lvl] [maxPrice]` | Search a single enchantment |
| `/tf minmax` | Set all selected enchantments to max level & minimum price |
| `/tf preset quick <id>` | Apply built-in preset (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Manage custom presets (tab-completed) |
| `/tf stop` | Stop searching |

## Building from Source

```bash
# Latest supported version (root project)
./gradlew build

# Specific version folder
cd versions/<minecraft-version>
./gradlew build
```

Output JARs are written to `build/libs/tradefinder-<version>-<mc>.jar`.

## License

[GPL-3.0](LICENSE) (same as the original project).
