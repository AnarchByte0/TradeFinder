<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Logo de Trade Finder" width="96" height="96" />

# Trade Finder

### Buscador Moderno de Intercambios de Bibliotecarios para Minecraft

**Encuentra automáticamente los libros encantados exactos que quieres de los aldeanos bibliotecarios en Fabric y NeoForge (Minecraft 1.16.5–26.4.x) — 100 % del lado del cliente.**

Continuación gratuita y de código abierto de [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) con interfaz renovada con iconos, ordenación por categorías, presets de precio mínimo en un clic, **Auto-Buy**, **Auto-Disconnect**, retardo en ticks configurable, descuentos de aldeanos curados y **16 idiomas**.

[![Último lanzamiento](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#descarga-e-instalación)
[![Cargadores](https://img.shields.io/badge/Cargadores-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#descarga-e-instalación)
[![Lado](https://img.shields.io/badge/Entorno-Cliente-orange?style=for-the-badge)](#descarga-e-instalación)
[![Licencia: GPL-3.0](https://img.shields.io/badge/Licencia-GPL--3.0-green?style=for-the-badge)](#créditos-y-licencia)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Descarga e instalación](#descarga-e-instalación) • [Inicio rápido](#inicio-rápido) • [Por qué Trade Finder](#por-qué-trade-finder) • [Comandos y controles](#comandos-y-controles) • [Versiones compatibles](#versiones-compatibles) • [FAQ](#faq) • [Créditos y licencia](#créditos-y-licencia)

[English](README.md) • [Українська](README.uk.md) • [Deutsch](README.de.md) • **Español** • [Français](README.fr.md) • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

![Interfaz de Trade Finder](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Descarga e instalación

Descarga el archivo JAR para tu versión de Minecraft y cargador desde **[Modrinth](https://modrinth.com/project/tradefinder/versions)** o **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)**.

### Fabric (`1.16.5`–`26.4.1`)
1. Instala [Fabric Loader](https://fabricmc.net/) y [Fabric API](https://modrinth.com/mod/fabric-api) *(opcional: [Mod Menu](https://modrinth.com/mod/modmenu))*.
2. Coloca `tradefinder-<version>+mc<mc>-fabric.jar` en tu carpeta `mods/`.
3. Inicia Minecraft y pulsa **`C`** (o ejecuta `/tf`) para abrir la interfaz.

### NeoForge (`1.20.4`–`26.4.1`)
1. Instala [NeoForge](https://neoforged.net/) *(sin dependencias extra — incluye botón de configuración integrado)*.
2. Coloca `tradefinder-<version>+mc<mc>-neoforge.jar` en tu carpeta `mods/`.
3. Inicia Minecraft y pulsa **`C`** (o ejecuta `/tf`) para abrir la interfaz.

---

## Inicio rápido

1. Coloca un atril frente a un aldeano bibliotecario sin intercambios bloqueados (lleva atriles de repuesto en el inventario/mano secundaria y un hacha en la mano principal).
2. Pulsa **`C`** (o `/tf`) para abrir la configuración y elige encantamientos o un **Quick Preset**.
3. Pulsa **`I`** mirando al atril (o `/tf auto`) — si no seleccionas ninguno, Trade Finder detectará automáticamente el par más cercano al iniciar.
4. Pulsa **`O`** o haz clic en **Start Search**; detén la búsqueda en cualquier momento con **`O`**, **Stop Search** o `/tf stop`.

> **Nota:** Revisa las normas del servidor antes de usar automatización de intercambios en multijugador.

---

## Por qué Trade Finder

* **Explorador Moderno de Encantamientos:** Encantamientos agrupados en categorías (**General**, **Herramienta**, **Arma**, **Armadura**, **Arco/Ballesta**, **Tridente**, **Pesca**, **Maldiciones**, **Otros**) con iconos y acentos de color.
* **Activación rápida con clic izq./der. y precios:**
  * **Clic izquierdo** en una fila (fuera de las cajas de texto) activa o desactiva un encantamiento.
  * **Clic derecho** activa o desactiva — al activar, aplica automáticamente **nivel máximo y precio mínimo vanilla en esmeraldas**.
  * **Rueda del ratón** sobre precio/nivel para ajustar valores rápidamente.
  * **Tooltips dinámicos** con los rangos exactos de esmeraldas (incluyendo el 2× en tesoros).
* **Presets rápidos y personalizados:** Aplica paquetes en un clic (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`) o guarda/cambia (`▾`)/carga/elimina tus propios presets.
* **Fiabilidad y Watchdogs:** Evita romper el hacha por accidente, avisa si faltan atriles o estás fuera de alcance, incluye watchdogs de paquetes/profesión para no quedarse colgado, evita spam de paquetes y respeta los **descuentos de aldeanos curados** (`getCostA()`).
* **Funciones AFK:** **Auto-Buy** opcional (compra estrictamente 1 libro para fijar el oficio), **Auto-Disconnect**, **retardo configurable (0–100 ticks)**, **Máx. intentos**, **Match ANY / ALL**, barra de acción con el **último intercambio** y alertas sonoras.
* **16 idiomas nativos:** Inglés (US & UK), ucraniano, polaco, español (ES & MX), portugués (BR), francés, alemán, italiano, checo, turco, japonés, coreano y chino (simplificado y tradicional), usando las claves nativas de Minecraft.

### Trade Finder vs. Original Librarian Trade Finder

| Característica | Trade Finder | Original Librarian Trade Finder |
| :--- | :--- | :--- |
| **Versiones de Minecraft** | **`1.16.5`–`26.4.1`** | Se detiene en `26.1.2` |
| **Cargadores** | **Fabric + NeoForge** | Solo Fabric |
| **UI y Presets** | **Iconos, categorías, búsqueda, presets rápidos y propios** | Lista plana básica |
| **Descuentos de aldeanos curados** | **Corregido (`getCostA()`)** | Comprueba precio base |
| **Watchdogs de paquetes y profesión** | **Integrados (sin bloqueos)** | No incluidos |
| **Auto-Buy / Auto-DC / Tick Delay** | **Integrados** | No incluidos |
| **Traducciones** | **16 idiomas** | Limitadas |

---

## Comandos y controles

### Controles predeterminados
| Acción | Tecla predeterminada |
| :--- | :--- |
| **Seleccionar atril y bibliotecario** *(auto fallback)* | `I` |
| **Iniciar / Detener búsqueda** | `O` |
| **Abrir interfaz de configuración** | `C` |

### Comandos (`/tf` o `/tradefinder`)
| Comando | Descripción |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | Abrir la interfaz de configuración |
| `/tf help` | Mostrar resumen de comandos y teclas |
| `/tf status` | Ver estado actual, coordenadas/distancia y encantamientos activos |
| `/tf select [manual\|auto]` | Seleccionar atril y bibliotecario |
| `/tf auto` | Detectar automáticamente el bibliotecario y atril más cercanos |
| `/tf start` / `/tf search` | Iniciar búsqueda con los encantamientos activos |
| `/tf search <enchant> best\|min` | Buscar nivel máximo al precio mínimo |
| `/tf search <enchant> [lvl] [maxPrice]` | Buscar un encantamiento concreto |
| `/tf minmax` | Ajustar todos los seleccionados a nivel máximo y precio mínimo |
| `/tf delay <0-100>` | Ajustar retardo entre acciones en ticks |
| `/tf preset quick <id>` | Aplicar un preset rápido (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Gestionar presets propios (con autocompletado) |
| `/tf stop` | Detener la búsqueda |

---

## Versiones compatibles

| Cargador | Versiones de Minecraft | Dependencias |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api) (requerido), [Mod Menu](https://modrinth.com/mod/modmenu) (opcional) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | Ninguna (botón de configuración integrado) |

Consulta la tabla completa en [versions/README.md](versions/README.md).

---

## FAQ

**¿Es necesario instalar Trade Finder en el servidor?**
No. Funciona **100 % en el cliente**.

**¿Por qué Auto-Buy solo compra 1 libro?**
Auto-Buy realiza un único clic `PICKUP` en la casilla de resultado para fijar la profesión del bibliotecario con 1 solo libro sin malgastar esmeraldas.

**¿Cómo informo un error o pido una versión?**
[Abre un issue en GitHub](https://github.com/AnarchByte0/TradeFinder/issues/new/choose) indicando tu versión de Minecraft, cargador (`Fabric` / `NeoForge`) y `logs/latest.log`.

---

## Apoyo

Si **Trade Finder** te resulta útil, puedes apoyar su desarrollo:
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## Créditos y licencia

- **Proyecto original:** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) por **Greenman999**
- **Colaboradores e ideas de la comunidad (PRs/issues):** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **Código e incidencias:** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Reportar un error](https://github.com/AnarchByte0/TradeFinder/issues)
- **Licencia:** [GPL-3.0](LICENSE)
