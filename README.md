# KCL Android 1.0.0

KCL 的横屏 Android 版，用来管理和运行 **Minecraft Java 版**。这是独立于 KCL Windows 版的项目，安装包、目录、设置和账号均分开。

支持 **Android 8.0（API 26）及以上的 ARM64 手机**。安装包内置 Java 8、17、21、25，不包含 Minecraft 游戏文件。游戏、渲染器和模组兼容性会因机型而异。

## 安装与使用

1. 在 NAS 的「杂项 / kcl手机启动器」下载 `KCL-Android-1.0.0-arm64.apk`。如需核对文件是否完整，可对照同目录的 `KCL-Android-1.0.0-SHA256.txt`。
2. 打开 APK 安装。此前安装过 KCL Android 0.1.0 的用户可以直接覆盖安装，包名和签名不变。不要先卸载，以免清除应用内的账号或设置。
3. 首次打开时确认协议并授权访问游戏目录，然后点击「安装」准备本地运行库。已完成的组件会保留，失败时可以重试；这一步不需要下载 Java。
4. 到「下载」选游戏版本，下载后回到首页选择账号和版本，再点击「启动」。按需要在「设置」调整渲染器和内存，在「触控」修改布局。

## 界面与功能

- 左边是首页、实例管理、下载、触控布局、联机和设置；右边集中放账号、当前版本和启动按钮。
- 首页是薄荷青玻璃面板和方块岛插画，常用操作集中在右侧。保留版本、模组、触控布局和联机管理。
- 1.0.0 统一各语言可见的启动器名称、登录页、默认控制布局、协议和关于页，并移除上游公告、推广及旧更新入口。旧整合包照常导入。
- 运行库安装限制为两个后台任务。解包复用缓冲区，Java 修补成功后才记为已安装；启动不再定期清空整份缓存。
- 共享目录位于手机存储下的 `KCL/.minecraft`。应用内设置与其他启动器分开，不会读取 Windows 版的账号文件。
- 安装包未内置 KCL 专用的 Microsoft 应用 ID，Microsoft 正版登录暂未启用。正版游戏账号与供启动器申请的应用 ID 是两回事。
- 游戏、模组、渲染插件或整合包功能仍可能访问各自的第三方资源服务。发布文件同时附上对应源码。

## 排查

- 如果提示架构不符，请确认系统也运行在 64 位环境。一个 64 位处理器搭配 32 位 Android 系统，仍不适用此安装包。
- 如果运行库安装中断，确认手机有足够的存储空间，然后回到安装页重试。
- 如果游戏闪退，先用未装模组的同版本测试，再调整渲染器；反馈时请附上机型、Android 版本、游戏版本和相关日志。

## 构建

安装 JDK 17 或 21、Android SDK Platform 35、Build Tools 35.0.0、NDK 27.0.12077973，以及 Android SDK 的 CMake 3.22.1。设置 ANDROID_HOME；使用仓库中的 Gradle Wrapper。

Windows 示例：

    .\gradlew.bat :FCL:assembleRelease -Darch=arm64

若未设置自有签名，构建脚本会使用 Android 调试证书。维护安装包升级时请给自己的 PKCS#12 签名文件配置 KCL_SIGNING_FILE 和 KCL_SIGNING_PASSWORD 环境变量，签名别名使用 kcl-android。不要把签名私钥或口令提交到源码。

版本文件位于 FCL/build/outputs/apk/release。使用 KCL_MICROSOFT_CLIENT_ID 指定获准的 KCL 应用 ID；使用 KCL_CURSEFORGE_API_KEY 可选地配置发布者自己的 CurseForge API Key。前者是公开 Client ID，不是客户端密钥。

## 上游与许可

本项目从 GPL-3.0 的 [Fold Craft Launcher](https://github.com/FCL-Team/FoldCraftLauncher) 派生。上游基于 HMCL 的启动器核心和 Amethyst-Android 的运行后端。保留上游及其第三方贡献的版权与许可证。请参阅 [LICENSE](LICENSE) 和 [上游依赖清单](docs/upstream-README-zh.md)；该清单包含 Android OpenJDK 等预编译依赖的来源。KCL 与 Mojang、Microsoft、HMCL 或 Fold Craft Launcher 没有隶属关系。
