<div align="center">

# Cubiq Launcher Plus (Unofficial)

**Unofficial fork of Cubiq Launcher for Android with a cleaner Download Hub, fresh icons, and release builds.**

> ⚠️ **Unofficial build.** Not made, endorsed, or supported by the original Cubiq Launcher team. Do not report bugs of this build to them.

[![Release](https://img.shields.io/github/v/release/SukiQris/Cubiq-Launcher-Plus?style=flat-square&color=f5b301)](https://github.com/SukiQris/Cubiq-Launcher-Plus/releases/latest)
[![Platform](https://img.shields.io/badge/Android-8.0+-green?style=flat-square&logo=android&logoColor=white)](https://github.com/SukiQris/Cubiq-Launcher-Plus)
[![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square)](LICENSE)

[📥 Download](https://github.com/SukiQris/Cubiq-Launcher-Plus/releases/latest) • [🆚 Plus vs Original](#plus-vs-original) • [✨ Features](#features) • [🛠 Build](#build) • [📜 Credits](#credits)

</div>

---

## Plus vs Original

| | Cubiq Launcher | **Cubiq Launcher Plus** |
|---|---|---|
| App name / icon | Cubiq | **Cubiq Plus**, gold **+** badge on the icon |
| Icon set | Material icons | **Tabler Icons**, thin rounded lines |
| Download Hub default source | CurseForge | **Modrinth** |
| Search Name | Side panel, above filters | **Left of the page counter**, same look and height |
| Game Version filter | Text box with suggestions | **Dropdown** like Sort by / Platform, includes **26.3** and **26.4** |
| Import modpack | Filter panel | Button **below Game Version**, Modpack page only |
| Download Hub header and tabs | Tall | **Shorter**, Minecraft Launcher style tabs |
| Tab headers (Settings, Versions, Multiplayer, Home) | Mixed styles | **Same flat tab row** everywhere |
| Screen orientation | Portrait or landscape | **Landscape only** |
| Search loading | Spinner | **Skeleton cards**, cached results and next page prefetch |
| Context menus | Plain dropdown | **Grouped menus with icons**, same style for text cut/copy/paste |
| Installations header | Mixed row | **Search, Sort by, Versions** columns like the Minecraft Launcher |
| Button corners | Mixed radii | **One 4dp radius** |
| In-game chat (T) | Keyboard covers the chat box | **Game view lifts above the keyboard**, chat only |
| Typing and deleting in chat | Text could turn random when deleting | **Fixed** |
| Result cards | Padded on the right | **Wider**, reach the right edge |
| Project page (Mod, Modpack, etc.) | Left and right panels at different heights | **Same height and style** |
| CI build | Debug APK | **Release APK** |

## Features

- Compose launcher for **Minecraft: Java Edition** with a PC-launcher look
- Fabric, Forge, NeoForge, Quilt, with Modrinth and CurseForge downloads
- Renderers: Krypton Wrapper, Kopper Zink, GL4ES, LTW, MobileGlues
- Touch controls editor, gamepad and keyboard/mouse remapping
- Microsoft, Ely.by, Offline and Cubiq ID accounts, plus Terracotta P2P LAN
- Skins, capes and 3D wardrobe, screen recorder, in-app updater

## Requirements

Android 8.0+, 3 GB RAM minimum (6 GB+ for mods and shaders), 2 GB free storage.

## Build

Needs JDK 17 or 21 and Android SDK (API 34+).

```bash
git clone --recursive https://github.com/SukiQris/Cubiq-Launcher-Plus.git
cd Cubiq-Launcher-Plus
./gradlew :CubiqLauncher:assembleRelease
```

APKs land in `CubiqLauncher/build/outputs/apk/release/`. Without signing secrets the release build uses the debug key. GitHub Actions **Build CI** produces the same APKs under Artifacts (use `arm64` for most phones).

## Fork Terms (GPLv3 Section 7)

Unofficial modified fork of [Cubiq Launcher](https://github.com/VivxKumar07/Cubiq-Launcher), which is itself a fork of [ZalithLauncher 2](https://github.com/MovTery/ZalithLauncher2) and [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher). Keep the original copyright notices, say that it is an unofficial modified version, use a distinct name, and stay under GNU GPLv3.

## Credits

- Cubiq Launcher Plus: SukiQris
- Cubiq Launcher: VivxKumar07
- ZalithLauncher 2: MovTery and contributors
- PojavLauncher: PojavLauncherTeam
- Icons: [Tabler Icons](https://tabler.io/icons) (MIT)
- LWJGL 3, GL4ES, Mesa/Zink, Terracotta, authlib-injector, Horizon Engine

Minecraft is a trademark of Mojang Synergies AB and Microsoft Corporation. This is an independent community project, not affiliated with Mojang or Microsoft.
