<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Логотип Trade Finder" width="96" height="96" />

# Trade Finder

### Сучасний пошук торгів бібліотекаря для Minecraft

**Автоматично знаходьте потрібні зачаровані книги у селян-бібліотекарів на Fabric та NeoForge (Minecraft 1.16.5–26.4.x) — повністю на стороні клієнта.**

Безкоштовне open-source продовження [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) з оновленим інтерфейсом з іконками, сортуванням за категоріями, пресетами мінімальної ціни в 1 клік, **Auto-Buy**, **Auto-Disconnect**, налаштовуваною затримкою в тіках, підтримкою знижок вилікуваних селян і **16 мовами**.

[![Останній реліз](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#завантаження-та-встановлення)
[![Завантажувачі](https://img.shields.io/badge/Loaders-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#завантаження-та-встановлення)
[![Середовище](https://img.shields.io/badge/Environment-Client--side-orange?style=for-the-badge)](#завантаження-та-встановлення)
[![Ліцензія: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-green?style=for-the-badge)](#подяки-та-ліцензія)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[Завантаження](#завантаження-та-встановлення) • [Швидкий старт](#швидкий-старт) • [Можливості](#можливості) • [Команди та клавіші](#команди-та-клавіші) • [Підтримувані версії](#підтримувані-версії) • [FAQ](#faq) • [Ліцензія](#подяки-та-ліцензія)

[English](README.md) • **Українська** • [Deutsch](README.de.md) • [Español](README.es.md) • [Français](README.fr.md) • [Polski](README.pl.md) • [中文](README.zh.md)

</div>

---

![Інтерфейс Trade Finder](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## Завантаження та встановлення

Завантажте потрібний JAR під вашу версію Minecraft і лоадер на **[Modrinth](https://modrinth.com/project/tradefinder/versions)** або **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)**.

### Fabric (`1.16.5`–`26.4.1`)
1. Встановіть [Fabric Loader](https://fabricmc.net/) і [Fabric API](https://modrinth.com/mod/fabric-api) *(опційно: [Mod Menu](https://modrinth.com/mod/modmenu))*.
2. Покладіть `tradefinder-<version>+mc<mc>-fabric.jar` у папку `mods/`.
3. Запустіть Minecraft і натисніть **`C`** (або `/tf`), щоб відкрити меню.

### NeoForge (`1.20.4`–`26.4.1`)
1. Встановіть [NeoForge](https://neoforged.net/) *(додаткові залежності не потрібні — кнопка налаштувань вбудована)*.
2. Покладіть `tradefinder-<version>+mc<mc>-neoforge.jar` у папку `mods/`.
3. Запустіть Minecraft і натисніть **`C`** (або `/tf`), щоб відкрити меню.

---

## Швидкий старт

1. Поставте кафедру перед селянином-бібліотекарем без зафіксованих торгів (тримайте запасні кафедри в інвентарі/лівій руці, а сокиру — в основній).
2. Натисніть **`C`** (або `/tf`), виберіть потрібні чари або готовий **швидкий пресет**.
3. Натисніть **`I`**, дивлячись на кафедру (або `/tf auto`) — якщо нічого не вибрано, мод автоматично знайде найближчу пару при старті.
4. Натисніть **`O`** або **Start Search**; зупинити можна будь-коли через **`O`**, **Stop Search** або `/tf stop`.

> **Увага:** перед використанням автоматизації торгів на серверах перевірте їхні правила.

---

## Можливості

* **Зручний каталог зачарувань:** групування за категоріями (**Загальні**, **Інструменти**, **Зброя**, **Броня**, **Лук/Арбалет**, **Тризуб**, **Риболовля**, **Прокляття**, **Інше**) з іконками й кольоровими акцентами.
* **Швидке керування ЛКМ / ПКМ та підказки цін:**
  * **ЛКМ** по рядку (поза полями вводу) — вмикає або вимикає зачарування.
  * **ПКМ** — також вмикає/вимикає; при увімкненні одразу ставить **максимальний рівень і мінімальну ванільну ціну**.
  * **Коліщатко миші** над полями рівня/ціни — швидка зміна значень.
  * **Динамічні тултіпи** з точними ванільними діапазонами смарагдів (включно з 2× цінами скарбових книг).
* **Готові й власні пресети:** миттєве налаштування (`Mending`, `Best Tools`, `Best Armor`, `Best Sword`, `Best Bow`, `Trident/Mace`), збереження/перемикання (`▾`)/видалення своїх пресетів.
* **Надійність і захист:** захист від зламу сокири, перевірка кафедр і дистанції, watchdog-таймери проти зависань пакетів/професії, відсутність спаму пакетами та підтримка **знижок вилікуваних селян** (`getCostA()`).
* **Функції для AFK:** опційні **Auto-Buy** (купує рівно 1 книгу для фіксації торгу), **Auto-Disconnect**, власна затримка **Delay (0–100 тіків)**, **Max tries**, режим **Match ANY / ALL**, показ останнього торгу в actionbar і звукове сповіщення.
* **16 мов:** англійська (US/UK), українська, польська, іспанська (ES/MX), португальська (BR), французька, німецька, італійська, чеська, турецька, японська, корейська та китайська (спрощена й традиційна).

### Порівняння з оригінальним Librarian Trade Finder

| Можливість | Trade Finder | Оригінал |
| :--- | :--- | :--- |
| **Версії Minecraft** | **`1.16.5`–`26.4.1`** | Зупинився на `26.1.2` |
| **Лоадери** | **Fabric + NeoForge** | Тільки Fabric |
| **Інтерфейс і пресети** | **Іконки, категорії, пошук, Quick/Custom пресети** | Простий список |
| **Знижки вилікуваних селян** | **Виправлено (`getCostA()`)** | Перевіряв базову ціну |
| **Watchdog-таймери** | **Вбудовано (без зависань)** | Немає |
| **Auto-Buy / Auto-DC / Delay** | **Вбудовано** | Немає |
| **Локалізації** | **16 мов** | Обмежено |

---

## Команди та клавіші

### Клавіші за замовчуванням
| Дія | Клавіша |
| :--- | :--- |
| **Вибрати кафедру й бібліотекаря** *(авто-пошук)* | `I` |
| **Запустити / зупинити пошук** | `O` |
| **Відкрити меню налаштувань** | `C` |

### Команди (`/tf` або `/tradefinder`)
| Команда | Опис |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | Відкрити меню налаштувань |
| `/tf help` | Показати список команд і клавіш |
| `/tf status` | Показати стан, координати цілі та активні чари |
| `/tf select [manual\|auto]` | Вибрати кафедру й бібліотекаря |
| `/tf auto` | Автоматично знайти найближчого бібліотекаря |
| `/tf start` / `/tf search` | Почати пошук |
| `/tf search <enchant> best\|min` | Шукати макс. рівень за мінімальною ціною |
| `/tf search <enchant> [lvl] [maxPrice]` | Шукати одне конкретне зачарування |
| `/tf minmax` | Задати макс. рівень і мін. ціну всім вибраним чарам |
| `/tf delay <0-100>` | Задати затримку між діями в тіках |
| `/tf preset quick <id>` | Застосувати швидкий пресет (`mending`, `tools`, `armor`, `sword`, `bow`, `trident_mace`) |
| `/tf preset save\|load\|delete\|list [name]` | Керування власними пресетами (з автодоповненням) |
| `/tf stop` | Зупинити пошук |

---

## Підтримувані версії

| Лоадер | Версії Minecraft | Залежності |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api) (обов'язково), [Mod Menu](https://modrinth.com/mod/modmenu) (опційно) |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | Без додаткових залежностей |

Повна таблиця сумісності — у [versions/README.md](versions/README.md).

---

## FAQ

**Чи потрібно ставити Trade Finder на сервер?**
Ні, мод працює **100% на стороні клієнта**.

**Чому Auto-Buy купує лише 1 книгу?**
Auto-Buy робить один клік `PICKUP`, щоб зафіксувати професію бібліотекаря 1 книгою і не витрачати зайві смарагди.

**Де повідомити про баг?**
[Відкрийте issue на GitHub](https://github.com/AnarchByte0/TradeFinder/issues/new/choose), вказавши версію Minecraft, лоадер (`Fabric` / `NeoForge`) та `logs/latest.log`.

---

## Підтримка

Якщо **Trade Finder** став у пригоді:
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## Подяки та ліцензія

- **Оригінальний проєкт:** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) від **Greenman999**
- **Учасники та ідеї спільноти:** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **Код та issues:** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [Повідомити про баг](https://github.com/AnarchByte0/TradeFinder/issues)
- **Ліцензія:** [GPL-3.0](LICENSE)
