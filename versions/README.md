# versions

This repository contains per-version Trade Finder `3.2.2` builds and sources for **16 Fabric versions** (`1.16.5`–`26.4.1`, under `versions/fabric/`) and **10 NeoForge versions** (`1.20.4`–`26.4.1`, under `versions/neoforge/`).

The base `mod_version` is defined once in the root `gradle.properties` (single source of truth, matching Atom style). Every build appends `+mc<minecraft_version>-fabric` on Fabric JARs and `+mc<minecraft_version>-neoforge` on NeoForge JARs (matching LazyLoader style).

## Fabric versions (16 targets)

| Minecraft | Java | Loader | Fabric API | Output JAR |
| --- | --- | --- | --- | --- |
| `26.4.1` | 25 | `>=0.20.1` | `0.170.1+26.4.1` | `tradefinder-3.2.2+mc26.4.1-fabric.jar` |
| `26.3` | 25 | `>=0.20.1` | matching 26.3 | `tradefinder-3.2.2+mc26.3-fabric.jar` |
| `26.2` | 25 | `>=0.20.1` | `0.161.2+26.2` | `tradefinder-3.2.2+mc26.2-fabric.jar` |
| `26.1.2` | 25 | `>=0.19.2` | matching 26.1.2 | `tradefinder-3.2.2+mc26.1.2-fabric.jar` |
| `1.21.11` | 21 | `>=0.18.1` | `0.139.4+1.21.11` | `tradefinder-3.2.2+mc1.21.11-fabric.jar` |
| `1.21.8` | 21 | `>=0.16.14` | `0.129.0+1.21.8` | `tradefinder-3.2.2+mc1.21.8-fabric.jar` |
| `1.21.4` | 21 | `>=0.16.9` | `0.111.0+1.21.4` | `tradefinder-3.2.2+mc1.21.4-fabric.jar` |
| `1.21.1` | 21 | `>=0.16.9` | `0.102.1+1.21.1` | `tradefinder-3.2.2+mc1.21.1-fabric.jar` |
| `1.20.6` | 21 | `>=0.16.9` | `0.100.4+1.20.6` | `tradefinder-3.2.2+mc1.20.6-fabric.jar` |
| `1.20.4` | 17 | `>=0.16.9` | `0.97.0+1.20.4` | `tradefinder-3.2.2+mc1.20.4-fabric.jar` |
| `1.20.1` | 17 | `>=0.16.9` | `0.92.2+1.20.1` | `tradefinder-3.2.2+mc1.20.1-fabric.jar` |
| `1.19.4` | 17 | `>=0.16.9` | `0.87.2+1.19.4` | `tradefinder-3.2.2+mc1.19.4-fabric.jar` |
| `1.19.2` | 17 | `>=0.16.9` | `0.77.0+1.19.2` | `tradefinder-3.2.2+mc1.19.2-fabric.jar` |
| `1.18.2` | 17 | `>=0.16.9` | `0.77.0+1.18.2` | `tradefinder-3.2.2+mc1.18.2-fabric.jar` |
| `1.17.1` | 17 | `>=0.16.9` | `0.46.1+1.17` | `tradefinder-3.2.2+mc1.17.1-fabric.jar` |
| `1.16.5` | 8 | `>=0.16.9` | `0.42.0+1.16` | `tradefinder-3.2.2+mc1.16.5-fabric.jar` |

## NeoForge versions (10 targets, in `versions/neoforge/`)

| Minecraft | Java | NeoForge | Output JAR |
| --- | --- | --- | --- |
| `26.4.1` | 25 | `26.4.1.5-beta` | `tradefinder-3.2.2+mc26.4.1-neoforge.jar` |
| `26.3` | 25 | `26.3.0.119` | `tradefinder-3.2.2+mc26.3-neoforge.jar` |
| `26.2` | 25 | `26.2.0.95` | `tradefinder-3.2.2+mc26.2-neoforge.jar` |
| `26.1.2` | 25 | `26.1.2.130` | `tradefinder-3.2.2+mc26.1.2-neoforge.jar` |
| `1.21.11` | 21 | `21.11.48` | `tradefinder-3.2.2+mc1.21.11-neoforge.jar` |
| `1.21.8` | 21 | `21.8.57` | `tradefinder-3.2.2+mc1.21.8-neoforge.jar` |
| `1.21.4` | 21 | `21.4.161` | `tradefinder-3.2.2+mc1.21.4-neoforge.jar` |
| `1.21.1` | 21 | `21.1.268` | `tradefinder-3.2.2+mc1.21.1-neoforge.jar` |
| `1.20.6` | 21 | `20.6.144` | `tradefinder-3.2.2+mc1.20.6-neoforge.jar` |
| `1.20.4` | 17 | `20.4.253` | `tradefinder-3.2.2+mc1.20.4-neoforge.jar` |

## Notes

- All 26 targets include the full Trade Finder `3.2.2` feature set: redesigned UI with item icons, category sorting, search & filtering, custom presets, 1-click built-in quick presets (max level + vanilla minimum emerald price), auto-detect, max tries, match mode (ANY/ALL), **Auto-Buy**, **Auto-Disconnect**, configurable tick **Delay**, live actionbar **last rolled trade**, cured villager discount support, packet/profession watchdogs, registry-key enchantment lookup, sound notification, and **16 translations** (`en_us`, `en_gb`, `uk_ua`, `pl_pl`, `es_es`, `es_mx`, `pt_br`, `fr_fr`, `de_de`, `it_it`, `cs_cz`, `tr_tr`, `ja_jp`, `ko_kr`, `zh_cn`, `zh_tw`) plus game-native translation keys (`options.on`, `options.off`, `item.minecraft.emerald`, `item.minecraft.book`, live enchantment names).
- Release assets include all 26 JARs plus `SHA256SUMS.txt` and `manifest.json`.
- Root project targets Minecraft `26.4.1` (Fabric).
