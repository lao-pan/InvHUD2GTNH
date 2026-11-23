# InvHUD2GTNH

[English](README.md) · [MIT 许可证](LICENSE)

<img src="docs/images/mcmod-cover-sizes/mcmod-cover-480x300.png" alt="InvHUD2GTNH 像素风图标：背包与物品栏" width="320">

为 **GT New Horizons** 制作的 **Minecraft 1.7.10（Forge）** 客户端背包 HUD。不用打开背包，也能看到主存储区里有什么。

![游戏中显示在快捷栏上方的背包 HUD](docs/images/inv%20image2.png)

## 功能

- 以 **9 × 3** 或 **3 × 9** 网格显示背包主存储区的 27 格。
- 支持拖动位置，也可用滑块调整 HUD 缩放（10–300%，上限受屏幕空间限制）、槽位不透明度（0–100%）和物品图标大小（标准图标的 25–100%）。背包为空时可隐藏。
- 可选原版风格的拾取动画、F3 调试界面显示和独立的 HUD 开关键。
- 活动资源包有 GregTech 钢制槽位时使用该外观，没有时绘制灰色替代槽位。

## 安装与使用

1. 从 [GitHub Releases](https://github.com/lao-pan/InvHUD2GTNH/releases) 下载 `InvHUD2GTNH-<版本>.jar`，也可以[从源码构建](#从源码构建)。
2. 将 JAR 放进客户端的 `mods` 目录，不需要装到服务器上。
3. 进游戏按 **F8**（默认）打开设置。设置界面预览当前背包，HUD 缩放低于 50% 时改用示意图。面板挡住网格时可切换到「拖动模式」。拖近屏幕中心参考线或边缘会吸附，按住 **Shift** 可自由放置。HUD 开关键默认未绑定，可在游戏「控制」菜单里设置。

## 兼容性

面向 **GTNH 2.9.0**，GregTech 不是硬依赖。

## 从源码构建

使用 **JDK 17 或更高版本**，在仓库根目录运行：

```sh
java tools/Build.java check
```

命令会运行测试并将模组 JAR 写入 `build/libs/`。首次运行需要联网下载带校验和的固定版本依赖，不需要预装 Minecraft 或 GTNH。JAR 目标为 Java 8 字节码。详细说明见[开发文档](docs/development.md)。

## 问题反馈

请在 Issues 提供 InvHUD2GTNH、GTNH 或 Forge 以及 Java 的版本、复现步骤，附上相关截图或日志片段。公开前请删去个人信息。

## 致谢与许可

本项目受到 **dmitrylovin** 的 [Inventory HUD+](https://www.curseforge.com/minecraft/mc-mods/inventory-hud-forge) 启发。

InvHUD2GTNH 采用 [MIT 许可证](LICENSE)。
