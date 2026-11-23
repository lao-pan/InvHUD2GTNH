# InvHUD2GTNH

[简体中文](README.zh-CN.md) · [MIT License](LICENSE)

<img src="docs/images/mcmod-cover-sizes/mcmod-cover-480x300.png" alt="InvHUD2GTNH pixel-art logo: a backpack and an inventory grid" width="320">

A client-side inventory HUD for **Minecraft 1.7.10 (Forge)**, made for **GT New Horizons**. See what's in your main inventory without opening the inventory screen.

![Inventory HUD above the hotbar](docs/images/inv%20image2.png)

## Features

- Shows the 27 main inventory slots in a **9 × 3** or **3 × 9** grid.
- Drag the grid to move it; use sliders for HUD scale (10–300%, limited to fit the screen), slot opacity (0–100%), and item icon size (25–100% of the standard icon). The HUD can hide when the inventory is empty.
- Optional vanilla-style pickup animation, visibility on the F3 debug screen, and a separate HUD toggle key.
- Uses GregTech's steel slot texture when available in the active resource packs; otherwise it draws gray slots.

## Installation and usage

1. Download `InvHUD2GTNH-<version>.jar` from [GitHub Releases](https://github.com/lao-pan/InvHUD2GTNH/releases), or [build it from source](#building-from-source).
2. Place the JAR in the client's `mods` folder. No server installation is needed.
3. Press **F8** (default) in-game to open settings. The preview shows your current inventory; below 50% HUD scale it uses a schematic instead. If the settings panel covers the grid, switch to **Drag mode**. Drag near the center guides or screen edges to snap, or hold **Shift** for free positioning. The HUD toggle is unbound by default and can be assigned in Minecraft's **Controls** menu.

## Compatibility

Made for **GTNH 2.9.0**. GregTech is not a required dependency.

## Building from source

From the repository root with **JDK 17 or newer**:

```sh
java tools/Build.java check
```

This runs the tests and writes the mod JAR to `build/libs/`. The first run downloads fixed versions of the dependencies and verifies their checksums. You don't need a local Minecraft or GTNH installation. The JAR targets Java 8 bytecode. See the [development notes](docs/development.md) for details.

## Reporting issues

Open an issue with your InvHUD2GTNH, GTNH or Forge, and Java versions, reproduction steps, and any relevant screenshot or log excerpt. Remove personal information before posting.

## Credits and license

Inspired by [Inventory HUD+](https://www.curseforge.com/minecraft/mc-mods/inventory-hud-forge) by **dmitrylovin**.

InvHUD2GTNH is licensed under the [MIT License](LICENSE).
