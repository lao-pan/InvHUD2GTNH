# 开发说明

- `InvHud2Gtnh`：Forge 入口、键位、渲染事件。没有自定义网络消息或服务端逻辑。
- `HudSettings` / `HudGui`：本地配置与拖动预览。
- `InventoryLayout`：不依赖 Minecraft 的槽位映射、缩放、边界和拖动锚点。
- `HudRenderer`：读取背包、按当前资源包绘制背景，用 Forge 的物品渲染路径绘制图标和数目。

物品图标或角标渲染抛出 `RuntimeException` 时，HUD 记录物品 ID 和堆栈、结束当前帧的 HUD 绘制，并恢复 HUD 打开前的 modelview / attribute 栈深度。后续帧跳过该物品类型的图标和角标，仍绘制其他物品；菜单预览与游戏中的跳过名单独立，重载资源时清空。此机制不改变原版背包渲染，也不保证恢复第三方渲染器破坏的所有 OpenGL 状态。

## 编译方式

`tools/Build.java` 是 Java 17 源文件入口。它下载并校验固定版本的 Minecraft 客户端、Forge、MCP SRG 映射、SpecialSource 和 LWJGL 编译依赖。只做编译依赖的 SRG 重映射；源码直接使用目标的 SRG 符号（`func_…`、`field_…`），不会在运行时反射查找这些成员，也不需要再处理发布 JAR。不要将 `build/` 或游戏安装文件纳入版本控制。

配置测试使用真实的 Forge `Configuration` 和仅供测试的 Guava，不启动游戏。打包校验要求入口类、配置界面、渲染器等运行类、版本元数据、中英语言文件和 `LICENSE` 存在且非空；同时检查类文件头和 Java 8 字节码版本，以及 JAR 内的 `LICENSE` 与仓库根目录一致。

公开仓库和上传二进制前，参见[发布检查清单](open-source-checklist.md)。

如果代码扩大，优先考虑迁到 GTNH 的标准 Gradle 工具链，使用可读的 MCP 名称和自动重映射；迁移后重跑客户端测试。暂不引入 CoreMod、Mixin、GregTech 硬依赖或额外运行时库。

## 手动回归

在 GTNH 的隔离实例启用且只启用一个版本：主菜单 Mods → Config 可打开，进世界后 F8 可打开；拖动后重进设置确认保留；切换 9×3 / 3×9，对照原背包槽位；检验 0% 背景透明、空包、F1 / F3 和容器界面的隐藏逻辑。另测切换资源包后钢槽更新；多人服不需要安装，但联机须单独验证。

渲染异常回归：在隔离实例中使用一个故意抛出 `RuntimeException` 的 Forge 物品渲染器。将该物品放入主存储区，确认游戏不中断、日志只记录一次、正常物品从下一帧继续显示，且资源重载后允许重试。也要检查后续的原版和其他模组 HUD 是否正常。
