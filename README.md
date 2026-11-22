# InvHUD2GTNH

[简体中文](README.zh-CN.md) · [MIT License](LICENSE)

A client-side inventory HUD for **Minecraft 1.7.10 (Forge)**, made for **GT New Horizons**. See what's in your main inventory without opening the inventory screen.

![Inventory HUD above the hotbar](docs/images/inventory-hud.png)

## Features

- Shows the 27 main inventory slots in a **9 × 3** or **3 × 9** grid.
- Drag the grid to move it, adjust its scale and slot background opacity, or hide it when the inventory is empty.
- Optional pickup animation, visibility on the F3 debug screen, and a separate HUD toggle key.
- Uses GregTech's steel slot texture when available in the active resource packs; otherwise it draws gray slots.

## Installation and usage

1. Download `InvHUD2GTNH-<version>.jar` from [GitHub Releases](https://github.com/lao-pan/InvHUD2GTNH/releases), or [build it from source](#building-from-source).
2. Place the JAR in the client's `mods` folder. No server installation is needed.
3. Press **F8** (default) in-game to open settings. If the settings panel covers the grid, switch to **Drag mode**. The HUD toggle is unbound by default and can be assigned in Minecraft's **Controls** menu.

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
