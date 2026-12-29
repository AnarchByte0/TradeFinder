<div align="center">

<img src="common/src/main/resources/assets/librarian-trade-finder/icon.png" alt="Trade Finder 图标" width="96" height="96" />

# Trade Finder

### 适用于 Minecraft 的现代化图书管理员交易查找器

**在 Fabric 与 NeoForge（Minecraft 1.16.5–26.4.x）上自动刷出你想要的附魔书交易——纯客户端运行。**

基于 [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder) 的免费开源延续版本，带来全新图标界面、分类排序、一键最低价预设、**自动购买（Auto-Buy）**、**自动断线（Auto-Disconnect）**、可配置 tick 延迟、治愈村民折扣修复以及 **16 种语言**。

[![最新版本](https://img.shields.io/github/v/release/AnarchByte0/TradeFinder?style=for-the-badge&color=blue&cacheSeconds=300)](https://github.com/AnarchByte0/TradeFinder/releases/latest)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.16.5%E2%80%9326.4.x-62B47A?style=for-the-badge)](#下载与安装)
[![加载器](https://img.shields.io/badge/加载器-Fabric%20%7C%20NeoForge-lightgrey?style=for-the-badge)](#下载与安装)
[![运行端](https://img.shields.io/badge/环境-纯客户端-orange?style=for-the-badge)](#下载与安装)
[![许可证: GPL-3.0](https://img.shields.io/badge/许可证-GPL--3.0-green?style=for-the-badge)](#致谢与许可)
<br>
[![Ko-fi](https://img.shields.io/badge/Ko--fi-F16061?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/anarchbyte)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/anarchbyte)

[下载与安装](#下载与安装) • [快速开始](#快速开始) • [核心亮点](#核心亮点) • [命令与快捷键](#命令与快捷键) • [支持版本](#支持版本) • [常见问题](#常见问题) • [致谢与许可](#致谢与许可)

[English](README.md) • [Українська](README.uk.md) • [Deutsch](README.de.md) • [Español](README.es.md) • [Français](README.fr.md) • [Polski](README.pl.md) • **中文**

</div>

---

![Trade Finder 界面](https://cdn.modrinth.com/data/VkTdhN8q/images/7369940a3a6c3f6225fa422e3ff2b4d726f2fdcd.png)

---

## 下载与安装

从 **[Modrinth](https://modrinth.com/project/tradefinder/versions)** 或 **[GitHub Releases](https://github.com/AnarchByte0/TradeFinder/releases/latest)** 下载对应 Minecraft 版本与加载器的 JAR 文件。

### Fabric（`1.16.5`–`26.4.1`）
1. 安装 [Fabric Loader](https://fabricmc.net/) 与 [Fabric API](https://modrinth.com/mod/fabric-api) *（可选：[Mod Menu](https://modrinth.com/mod/modmenu)）*。
2. 将 `tradefinder-<version>+mc<mc>-fabric.jar` 放入 `mods/` 文件夹。
3. 启动 Minecraft，按 **`C`**（或输入 `/tf`）打开配置界面。

### NeoForge（`1.20.4`–`26.4.1`）
1. 安装 [NeoForge](https://neoforged.net/) *（无需额外前置——内置配置按钮）*。
2. 将 `tradefinder-<version>+mc<mc>-neoforge.jar` 放入 `mods/` 文件夹。
3. 启动 Minecraft，按 **`C`**（或输入 `/tf`）打开配置界面。

---

## 快速开始

1. 在未锁定交易的图书管理员前放置讲台（背包/副手备好讲台，主手拿斧头）。
2. 按 **`C`**（或 `/tf`）打开界面，选择附魔或点击 **Quick Preset**。
3. 对准讲台按 **`I`**（或 `/tf auto`）——未手动选择时，开始搜索会自动检测最近的一对讲台与村民。
4. 按 **`O`** 或点击 **Start Search** 开始；随时按 **`O`**、**Stop Search** 或 `/tf stop` 停止。

> **提示：** 在多人服务器使用自动刷交易功能前，请先确认服务器规则。

---

## 核心亮点

* **现代化附魔浏览器：** 按类别清晰分组（**通用**、**工具**、**武器**、**护甲**、**弓/弩**、**三叉戟**、**钓鱼**、**诅咒**、**其他**），配备物品图标与配色强调。
* **快捷左右键切换与价格提示：**
  * **左键点击**列表行（输入框外）开关附魔。
  * **右键点击**开关——启用时自动设置为 **最高等级 + 原版最低绿宝石价格**。
  * 在价格/等级框上**滚动滚轮**快速调整数值。
  * **动态提示框**显示准确的绿宝石价格区间（含宝藏附魔 2× 价格）。
* **一键快捷预设与自定义预设：** 一键套用组合（`Mending`、`Best Tools`、`Best Armor`、`Best Sword`、`Best Bow`、`Trident/Mace`），或保存/切换（`▾`）/加载/删除自定义预设。
* **稳定可靠与防卡死看门狗：** 防止斧头意外耐久耗尽、缺讲台或距离过远自动提醒、内置数据包/职业看门狗避免无限卡住、消除发包刷屏，并正确读取**治愈村民折扣价**（`getCostA()`）。
* **挂机（AFK）功能：** 可选 **Auto-Buy**（严格仅买 1 本书锁定交易）、**Auto-Disconnect**、可配置 **延迟（0–100 ticks）**、**最大尝试次数**、**Match ANY / ALL**、动作栏实时显示**上次刷出的交易**及音效提示。
* **16 种原生语言：** 英语（美/英）、乌克兰语、波兰语、西班牙语（ES/MX）、葡萄牙语（BR）、法语、德语、意大利语、捷克语、土耳其语、日语、韩语和中文（简/繁），并直接调用游戏原生语言键。

### Trade Finder 与原版 Librarian Trade Finder 对比

| 功能 | Trade Finder | 原版 Librarian Trade Finder |
| :--- | :--- | :--- |
| **Minecraft 版本** | **`1.16.5`–`26.4.1`** | 止步于 `26.1.2` |
| **加载器** | **Fabric + NeoForge** | 仅 Fabric |
| **界面与预设** | **图标、分类、搜索、快捷与自定义预设** | 基础平铺列表 |
| **治愈村民折扣** | **已修复（`getCostA()`）** | 仅检查原价 |
| **发包与职业看门狗** | **内置（不卡死）** | 无 |
| **Auto-Buy / 自动断线 / 延迟** | **内置** | 无 |
| **多语言** | **16 种语言** | 有限 |

---

## 命令与快捷键

### 默认快捷键
| 操作 | 默认按键 |
| :--- | :--- |
| **选择讲台与图书管理员** *（自动回退）* | `I` |
| **开始 / 停止搜索** | `O` |
| **打开配置界面** | `C` |

### 命令（`/tf` 或 `/tradefinder`）
| 命令 | 说明 |
| :--- | :--- |
| `/tf` / `/tf ui` / `/tf config` | 打开设置界面 |
| `/tf help` | 查看命令与按键汇总 |
| `/tf status` | 查看当前状态、坐标/距离和已启用附魔 |
| `/tf select [manual\|auto]` | 选择讲台与图书管理员 |
| `/tf auto` | 自动检测最近的图书管理员与讲台 |
| `/tf start` / `/tf search` | 开始搜索已启用的附魔 |
| `/tf search <enchant> best\|min` | 搜索最高等级且最低价格 |
| `/tf search <enchant> [lvl] [maxPrice]` | 搜索单个附魔 |
| `/tf minmax` | 将所有已选附魔设为最高等级与最低价格 |
| `/tf delay <0-100>` | 设置操作间隔延迟（tick） |
| `/tf preset quick <id>` | 应用内置预设（`mending`、`tools`、`armor`、`sword`、`bow`、`trident_mace`） |
| `/tf preset save\|load\|delete\|list [name]` | 管理自定义预设（支持 Tab 补全） |
| `/tf stop` | 停止搜索 |

---

## 支持版本

| 加载器 | Minecraft 版本 | 前置依赖 |
| :--- | :--- | :--- |
| **Fabric** | `1.16.5`, `1.17.1`, `1.18.2`, `1.19.2`, `1.19.4`, `1.20.1`, `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | [Fabric API](https://modrinth.com/mod/fabric-api)（必选），[Mod Menu](https://modrinth.com/mod/modmenu)（可选） |
| **NeoForge** | `1.20.4`, `1.20.6`, `1.21.1`, `1.21.4`, `1.21.8`, `1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | 无（内置配置按钮） |

完整兼容表请参阅 [versions/README.md](versions/README.md)。

---

## 常见问题

**Trade Finder 需要安装在服务端吗？**
不需要。它是 **100% 纯客户端模组**。

**为什么 Auto-Buy 只买 1 本书？**
Auto-Buy 仅在交易结果栏执行一次 `PICKUP` 点击，专门用于只花 1 本书锁定村民职业而不浪费绿宝石。

**如何反馈 Bug 或请求适配新版本？**
[在 GitHub 提交 Issue](https://github.com/AnarchByte0/TradeFinder/issues/new/choose)，并附上 Minecraft 版本、加载器（`Fabric` / `NeoForge`）以及 `logs/latest.log`。

---

## 支持开发

如果 **Trade Finder** 对你有帮助，欢迎支持开发：
- [Ko-fi](https://ko-fi.com/anarchbyte)
- [Buy Me a Coffee](https://buymeacoffee.com/anarchbyte)

---

## 致谢与许可

- **原项目：** [Librarian Trade Finder](https://github.com/Greeenman999/LibrarianTradeFinder)（作者：**Greenman999**）
- **贡献者与社区建议（上游 PR/Issue）：** LuminousMonkey, Schauweg, MotWnb, someoldman, pizzav-xyz, wlfio, Thanos1716, dmnex88, xuezbot, 8am5ir, CodeCorruption0, HexVortex-IO
- **源码与问题反馈：** [GitHub](https://github.com/AnarchByte0/TradeFinder) · [反馈 Bug](https://github.com/AnarchByte0/TradeFinder/issues)
- **许可证：** [GPL-3.0](LICENSE)
