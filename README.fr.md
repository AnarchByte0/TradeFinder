<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Logo Trade Finder" width="96" height="96" />

# Trade Finder

### Recherche Moderne d'Échanges de Bibliothécaire pour Minecraft

**Trouvez automatiquement les livres enchantés exacts auprès des villageois bibliothécaires sur Fabric et NeoForge (Minecraft 1.16.5–26.4.x) — 100 % côté client.**

Continuation gratuite et open-source de [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) avec une interface à icônes repensée, le tri par catégories, des préréglages au prix minimum en un clic, **Auto-Buy**, **Auto-Disconnect**, un délai en ticks configurable, la prise en compte des villageois soignés et **16 langues**.

[![Dernière version](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#téléchargement--installation)
[![Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#téléchargement--installation)
[![Côté](https://img.shields.io/badge/Environnement-Client-orange?style=for-the-badge)](#téléchargement--installation)
[![Licence : GPL-3.0](https://img.shields.io/badge/Licence-GPL--3.0-green?style=for-the-badge)](#crédits--licence)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Téléchargement & Installation](#téléchargement--installation) • [Démarrage rapide](#démarrage-rapide) • [Pourquoi Trade Finder ?](#pourquoi-trade-finder) • [Commandes & Touches](#commandes--touches) • [Versions prises en charge](#versions-prises-en-charge) • [FAQ](#faq) • [Crédits & Licence](#crédits--licence)

[English](README.md) • [Українська](README.uk.md) • [Deutsch](README.de.md) • [Español](README.es.md) • **Français** • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

![Interface Trade Finder](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Téléchargement & Installation

Téléchargez le fichier JAR correspondant à votre version de Minecraft et à votre loader depuis **[Modrinth](https://modrinth.com/project/tradefinder/versions)** ou **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)**.

### Fabric (`1.16.5`–`26.4.1`)
1. Installez [Fabric Loader](https://fabricmc.net/) et [Fabric API](https://modrinth.com/mod/fabric-api) *(optionnel : [Mod Menu](https://modrinth.com/mod/modmenu))*.
2. Placez `tradefinder-<version>+mc<mc>-fabric.jar` dans votre dossier `mods/`.
3. Lancez Minecraft et appuyez sur **`C`** (ou exécutez `/tf`) pour ouvrir l'interface.

### NeoForge (`1.20.4`–`26.4.1`)
1. Installez [NeoForge](https://neoforged.net/) *(aucune dépendance requise — bouton de configuration intégré)*.
2. Placez `tradefinder-<version>+mc<mc>-neoforge.jar` dans votre dossier `mods/`.
3. Lancez Minecraft et appuyez sur **`C`** (ou exécutez `/tf`) pour ouvrir l'interface.

---

## Démarrage rapide

1. Placez un pupitre devant un villageois bibliothécaire non verrouillé (gardez des pupitres de rechange dans l'inventaire/main secondaire et une hache en main principale).
2. Appuyez sur **`C`** (ou `/tf`) pour ouvrir l'interface et choisir des enchantements ou un **Quick Preset**.
3. Appuyez sur **`I`** en regardant le pupitre (ou `/tf auto`) — sans sélection, Trade Finder détecte automatiquement la paire la plus proche au démarrage.
4. Appuyez sur **`O`** ou cliquez sur **Start Search** ; arrêtez à tout moment avec **`O`**, **Stop Search** ou `/tf stop`.

> **Note :** Vérifiez les règles de votre serveur avant d'utiliser l'automatisation des échanges en multijoueur.

---

## Pourquoi Trade Finder ?

* **Navigateur d'Enchantements Moderne :** Enchantements classés par catégories (**Général**, **Outil**, **Arme**, **Armure**, **Arc/Arbalète**, **Trident**, **Pêche**, **Malédictions**, **Autres**) avec icônes et accents colorés.
* **Bascule rapide clic gauche/droit & infos de prix :**
  * **Clic gauche** sur une ligne (hors champs de saisie) active/désactive un enchantement.
  * **Clic droit** active/désactive — à l'activation, applique automatiquement **niveau max & prix minimum vanilla en émeraudes**.
  * **Molette** sur les champs de prix/niveau pour ajuster rapidement.
  * **Infobulles dynamiques** affichant les plages exactes d'émeraudes (y compris le 2× pour les trésors).
* **Presets rapides et personnalisés :** Appliquez des packs en un clic (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) ou enregistrez/alternez (`▾`)/chargez/supprimez vos propres presets.
* **Fiabilité & Watchdogs :** Empêche de casser sa hache par erreur, avertit s'il manque des pupitres ou si vous êtes trop loin, inclut des watchdogs paquets/profession contre les blocages, stoppe le spam de paquets et respecte les **réductions des villageois soignés** (`getCostA()`).
* **Fonctions AFK :** **Auto-Buy** optionnel (achète strictement 1 livre pour verrouiller le métier), **Auto-Disconnect**, **délai configurable (0–100 ticks)**, **Max tentatives**, **Match ANY / ALL**, barre d'action affichant le **dernier échange** et alertes sonores.
* **16 langues natives :** Anglais (US & UK), ukrainien, polonais, espagnol (ES & MX), portugais (BR), français, allemand, italien, tchèque, turc, japonais, coréen et chinois (simplifié & traditionnel), via les clés natives de Minecraft.

### Trade Finder vs. Original Librarian Trade Finder

| Fonctionnalité | Trade Finder | Original Librarian Trade Finder |
| :--- | :--- | :--- |
| **Versions Minecraft** | **`1.16.5`–`26.4.1`** | S'arrête à `26.1.2` |
| **Loaders** | **Fabric + NeoForge** | Fabric uniquement |
| **Interface & Presets** | **Icônes, catégories, recherche, presets rapides & perso** | Liste simple |
| **Réductions villageois soignés** | **Corrigé (`getCostA()`)** | Vérifie le prix de base |
| **Watchdogs paquets & profession** | **Intégrés (sans blocage)** | Non inclus |
| **Auto-Buy / Auto-DC / Délai** | **Intégrés** | Non inclus |
| **Traductions** | **16 langues** | Limitées |

---

## Commandes & Touches

### Touches par défaut
| Action | Touche par défaut |
| :--- | :--- |
| **Sélectionner pupitre & bibliothécaire** *(auto fallback)* | `I` |
| **Démarrer / Arrêter la recherche** | `O` |
| **Ouvrir l'interface de configuration** | `C` |

### Commandes (`/tf` ou `/tradefinder`)
| Commande | Description |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | Ouvrir l'interface de configuration |
| `/tf help` | Afficher le résumé des commandes et touches |
| `/tf status` | Voir l'état actuel, coordonnées/distance et enchantements actifs |
| `/tf select [manual\|auto]` | Sélectionner pupitre & bibliothécaire |
| `/tf auto` | Détecter automatiquement le bibliothécaire et pupitre les plus proches |
| `/tf start` / `/tf search` | Démarrer la recherche des enchantements activés |
| `/tf search <enchant> best\|min` | Rechercher le niveau max au prix minimum |
| `/tf search <enchant> [lvl] [maxPrice]` | Rechercher un seul enchantement |
| `/tf minmax` | Mettre tous les sélectionnés au niveau max & prix minimum |
| `/tf delay <0-100>` | Définir le délai entre actions en ticks |
| `/tf preset quick <id>` | Appliquer un preset rapide (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Gérer vos presets personnalisés (avec complétion Tab) |
| `/tf stop` | Arrêter la recherche |

---

## Versions prises en charge

| Loader | Versions Minecraft | Dépendances |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api) (requis), [Mod Menu](https://modrinth.com/mod/modmenu) (optionnel) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | Aucune (bouton de configuration intégré) |

Consultez le tableau complet dans [versions/README.md](versions/README.md).

---

## FAQ

**Trade Finder doit-il être installé sur le serveur ?**
Non. Il est **100 % côté client**.

**Pourquoi Auto-Buy n'achète-t-il qu'un seul livre ?**
Auto-Buy effectue un seul clic `PICKUP` sur le slot de résultat pour verrouiller le métier du bibliothécaire avec 1 livre sans gaspiller d'émeraudes.

**Comment signaler un bug ou demander une version ?**
[Ouvrez une issue sur GitHub](https://github.com/AnarchByte0/TradeFinder/issues/new/choose) avec votre version de Minecraft, votre loader (`Fabric` / `NeoForge`) et `logs/latest.log`.

---

## Soutien

Si **Trade Finder** vous est utile, vous pouvez soutenir son développement :
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## Crédits & Licence

- **Projet original :** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) par **Greenman999**
- **Contributeurs & idées de la communauté (PRs/issues) :** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **Source & Issues :** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Signaler un bug](https://github.com/AnarchByte0/TradeFinder/issues)
- **Licence :** [GPL-3.0](LICENSE)
