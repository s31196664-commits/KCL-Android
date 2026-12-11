# KCL Android

KCL 的横屏 Android 版，用来管理和运行 **Minecraft Java 版**。这是独立于 KCL Windows 版的项目，安装包、目录、设置和账号均分开。

首版是 Android 8.0（API 26）及以上、ARM64 手机的预览构建。安装包不含 Minecraft 游戏文件；在「下载」中选版本，完成下载后回到首页选择账号和版本。手机端游戏启动、画质和模组兼容需要按机型验证。

## 界面与功能

- 左边是首页、实例管理、下载、触控布局、联机和设置；右边集中放账号、当前版本和启动按钮。
- 薄荷青色的玻璃面板、方块岛插画、KCL 图标与较短的入场动效。也可使用内置设置管理主题和触控配置。
- 运行层来自 Fold Craft Launcher，保留它的 Java 运行时、下载器、版本与 Mod 加载器、渲染器和触屏控制。
- 数据保存在 KCL 独立的应用空间；共享目录使用手机存储下的 KCL 文件夹。不会修改原 FCL 的数据，也不会读取 Windows 版的账号文件。
- Microsoft 正版登录需要发布者提供自己的、获 Mojang Minecraft Java API 批准的应用 ID。本预览没有内置该 ID，不借用其他启动器的身份，可先查看界面及本地实例管理。
- 本预览不连接上游公告、启动推广或 APK 自动更新。功能保留的上游资源下载服务仍按原出处工作。

## 构建

安装 JDK 17 或 21、Android SDK Platform 35、Build Tools 35.0.0、NDK 27.0.12077973，以及 Android SDK 的 CMake 3.22.1。设置 ANDROID_HOME；使用仓库中的 Gradle Wrapper。

Windows 示例：

    .\gradlew.bat :FCL:assembleRelease -Darch=arm64

若未设置自有签名，构建脚本会使用 Android 调试证书。维护安装包升级时请给自己的 PKCS#12 签名文件配置 KCL_SIGNING_FILE 和 KCL_SIGNING_PASSWORD 环境变量，签名别名使用 kcl-android。不要把签名私钥或口令提交到源码。

版本文件位于 FCL/build/outputs/apk/release。使用 KCL_MICROSOFT_CLIENT_ID 指定获准的 KCL 应用 ID；使用 KCL_CURSEFORGE_API_KEY 可选地配置发布者自己的 CurseForge API Key。前者是公开 Client ID，不是客户端密钥。

## 上游与许可

本项目从 GPL-3.0 的 [Fold Craft Launcher](https://github.com/FCL-Team/FoldCraftLauncher) 派生。上游基于 HMCL 的启动器核心和 Amethyst-Android 的运行后端。保留上游及其第三方贡献的版权与许可证。请参阅 [LICENSE](LICENSE) 和 [上游依赖清单](docs/upstream-README-zh.md)；该清单包含 Android OpenJDK 等预编译依赖的来源。KCL 与 Mojang、Microsoft、HMCL 或 Fold Craft Launcher 没有隶属关系。
