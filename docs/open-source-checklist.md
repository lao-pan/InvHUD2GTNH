# GitHub 公开与发布检查清单

## 首次公开源码

- [ ] 确认根目录 `LICENSE` 中的版权署名是希望公开使用的名称；仓库与模组 JAR 携带同一份 MIT 许可。
- [ ] 确认将公开的代码、翻译和文档均有权按 MIT 授权。灵感可以署名致谢，但致谢不构成第三方代码或素材的再分发许可。不提交 Minecraft、Forge、GTNH 或 Inventory HUD+ 的二进制、反编译结果、提取的资源或整合包。
- [ ] 检查 `git ls-files --cached --others --exclude-standard`；暂存后再过一遍 `git diff --cached --stat` 和 `git diff --cached`。不要提交构建缓存、游戏实例、日志、存档、账户文件、密钥或私有服务器信息。截图使用自己的测试实例，检查聊天栏、用户名、坐标与服务器地址。
- [ ] 在首提交前检查 Git 提交署名与邮箱；若不希望公开个人邮箱，使用该 GitHub 账号的 `noreply` 地址。
- [ ] 确认 GitHub 所属账号或组织、仓库名、公开可见性及目标分支。若从本地首提交推送，建议建空仓库，不在 GitHub 端重复初始化 README、许可证或 `.gitignore`。

## 首个可下载版本

- [ ] 查看 GitHub Actions 的 Windows / Linux JDK 17 构建。使用准备打 tag 的源码运行 `java tools/Build.java check`，而不是上传旧的同名本地 JAR。
- [ ] 用最终 JAR 在隔离 GTNH 实例跑一遍[手动回归](development.md#手动回归)。没有验证的环境不要写成已支持；必要时先发预发行版。
- [ ] 核对 `VERSION`、`mcmod.info`、文件名和 Git tag 对应。若同版本的不同构建已对外发放，为新构建使用新版本号，避免两个不同 JAR 同名。
- [ ] 只把本项目的模组 JAR 作为 Release 附件；可同时提供 SHA-256。为 Release 写明兼容性与已知限制，不上传依赖、缓存或改版游戏文件。
- [ ] Release 建好后，给双语 README 增加指向实际下载页的链接，不使用猜测的仓库地址或尚未跑通的 CI 徽章。
