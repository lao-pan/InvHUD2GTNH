# InvHUD2GTNH

[简体中文](README.zh-CN.md) · [MIT License](LICENSE)

A small, client-side inventory HUD for **Minecraft 1.7.10 (Forge)**, made for **GT New Horizons**. See what's in your main inventory without opening the inventory screen.

This is an unofficial mod. It is not approved by or affiliated with Mojang, Microsoft, or the GT New Horizons team.

![Inventory HUD showing the main inventory above the hotbar](docs/images/inventory-hud.png)

## Features

- Shows the 27 main inventory slots in a **9 × 3** or **3 × 9** grid. The hotbar, equipment, and potion effects are not shown.
- Drag the grid to move it, adjust its scale and slot background opacity, or hide it when the inventory is empty.
- Optional pickup animation, display while the F3 debug screen is open, and a rebindable HUD toggle.
- Uses GregTech's steel slot texture when available in the active resource packs, with a built-in drawn fallback.

## Installation

1. Use the `InvHUD2GTNH-<version>.jar` from GitHub Releases when available, or [build it from source](#building).
2. Put the JAR in the **client's** `mods` folder. In Prism Launcher, use **Edit Instance → Mods → Add file**. Do not install it on the server.
3. Press **F8** in-game to open settings. If the settings panel covers the grid, use **Drag mode**. The HUD toggle is unbound by default and can be assigned in Minecraft's controls menu.

**Updating from Field HUD?** Disable it first so the two overlays and F8 bindings don't conflict. To carry over your settings, close the game and copy `config/fieldhud.cfg` to `config/invhud2gtnh.cfg` if the latter doesn't exist yet.

## Compatibility

Designed for **GTNH 2.9.0**. An earlier build was smoke-tested in single-player on the GTNH Java 17–26 distribution using Java 25. Multiplayer and other 1.7.10 packs have not been verified. GregTech is not a required dependency.

## Building

From the repository root with **JDK 17 or newer**:

```sh
java tools/Build.java check
```

This runs the tests and writes the mod JAR to `build/libs/`. The first run downloads checksum-pinned dependencies; a local Minecraft or GTNH installation isn't required. The mod is compiled to Java 8 bytecode. See [development notes](docs/development.md) for details.

## Reporting issues

Open an issue with your InvHUD2GTNH, GTNH or Forge, and Java versions, reproduction steps, and any relevant screenshot or log excerpt. Remove private server addresses and other personal information before posting.

## Credits and license

Inspired by [Inventory HUD+](https://www.curseforge.com/minecraft/mc-mods/inventory-hud-forge) by **dmitrylovin**. InvHUD2GTNH is a separate project, not a fork or an official port.

InvHUD2GTNH is licensed under the [MIT License](LICENSE). That license does not cover Minecraft, Forge, GregTech, Inventory HUD+, or their assets. The mod JAR does not bundle their code or textures.
