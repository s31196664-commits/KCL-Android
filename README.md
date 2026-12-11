# KCL Android

<img src="FCL/src/main/res/drawable-nodpi/kcl_mark.png" alt="KCL 图标" width="96">

KCL Android 是 KK 做的横屏启动器，用来在安卓手机上装、管和玩 **Minecraft Java 版**。第一次打开，左边是下载、实例和触控布局，右边是账号、当前版本和启动按钮。横着拿手机时，换版本和开游戏都在拇指能碰到的地方。

当前源码版本为 **1.0.1**（`versionCode 101`）。手机端有自己的安装包、游戏目录和账号设置。电脑上用的那套请见 [KCL Windows](https://github.com/s31196664-commits/KCL)。

## 下载软件

本仓库的 **Releases → KCL Android 1.0.0** 附带正式签名的 ARM64 安装包 `KCL-Android-1.0.0-arm64.apk` 和 `SHA256.txt`。1.0.1 是当前源码版本，可按下文自行构建，正式签名的安装包待发布。

Windows 用户可在 KCL 电脑端仓库的 Releases 找到 Windows 10 / 11 x64 版本。

## 先装起来

- **手机要求**：Android 8.0（API 26）及以上，系统须支持 `arm64-v8a`。有些手机的处理器是 64 位，系统却是 32 位，这种情况装不了 ARM64 包。
- **安装包**：从 GitHub Release 里下载带 `arm64` 的 APK。若想核对文件是否完整，对照同一页的 `SHA256.txt`。
- **从旧版升级**：官方签名一致的 0.1.0 和 1.0.0 可以覆盖安装。先别卸载旧版，否则 Android 可能会清掉应用自己的账号和设置。升级前也可以备份存档。

首次打开时，按提示确认协议、授权访问游戏目录，再点「安装」准备本地运行库。ARM64 包带了 Java 8、17、21 和 25，这一步用的是包内文件。安装中途失败的话，检查剩余空间再重试，已经装好的组件会保留。

接着到「下载」挑一个原版版本，回首页选好账号和版本，点「启动」。第一次试机可以先开一个原版存档，确认能进游戏后再加加载器、模组或光影。安装包里没有 Minecraft 游戏文件，游戏由启动器按所选版本下载。

## 平时怎么玩

| 想做什么 | 去哪里 |
| --- | --- |
| 玩不同版本，或者把两套模组分开 | 在「下载」选版本和兼容的加载器，在「实例管理」整理已有版本。安装 Forge、NeoForge、Fabric 或 Quilt 前，先看所选游戏版本是否支持。 |
| 接着玩已经存好的整合包 | 从实例管理导入适用的整合包。需要手动搬存档时，可在共享存储的 `KCL/.minecraft` 中找游戏数据。独立实例的存档以该实例实际目录为准。 |
| 把不顺手的按键挪一挪 | 到「触控」编辑布局。刚上手时，可以先把跳跃、潜行和背包放在自己够得着的位置。 |
| 和朋友一起玩 | 从左栏进入「联机」查看组网选项，也可以在游戏里用 Java 版的多人游戏。联机能否建立连接取决于网络和所用方式。 |
| 遇到黑屏、花屏或闪退 | 到「设置」查看渲染器和内存选项。先用同版本原版复测，再一次改一个选项，比较容易找出问题。 |

账号页可以添加本地离线账号。默认构建未配置 KCL 的 Microsoft 应用 ID，正版登录需要项目维护者配置获准的客户端 ID。离线账号适合本地单人，有正版验证要求的服务器仍按其规则认证。

## 1.0.1 改了什么

- 首页壁纸铺到了两边玻璃面板后面，底色淡了一些，薄荷青侧栏还能看见背景。侧栏开合、页面方向切换和按钮按压用了各自较短的动效。
- 「设置 → 启动器」添加了手动检查更新和版本说明。点开时会从 NAS 读取 `update.json`，确认下载后校验清单签名、APK 的 SHA-256、包名、版本和证书，最后交给 Android 系统安装。更新查询只请求文件信息，不附带账号或游戏记录。
- 保留了 1.0.0 的首次安装改进。运行库解包最多并行两项，Java 修补成功后才标为已安装。旧版整合包仍可按原来的方式导入。

如果反馈问题，带上手机型号、Android 版本、游戏版本、加载器、渲染器和能复现的步骤。闪退日志也可以附上，发之前记得删掉账号令牌、密钥和私人路径。

## 从源码构建

需要 **JDK 17 或 21**、**Android SDK Platform 35**、**Build Tools 35.0.0**、**NDK 27.0.12077973** 和 Android SDK 的 **CMake 3.22.1**。将 `ANDROID_HOME` 指向 SDK，再在仓库根目录运行 Gradle Wrapper。

```powershell
.\gradlew.bat :FCL:assembleRelease -Darch=arm64
```

```bash
./gradlew :FCL:assembleRelease -Darch=arm64
```

APK 在 `FCL/build/outputs/apk/release/`。默认使用本机 Android 调试证书，适合自己试装。要覆盖自己的旧构建，需继续使用当时那张证书。发布者可通过 `KCL_SIGNING_FILE` 和 `KCL_SIGNING_PASSWORD` 配置 PKCS#12 文件，签名别名为 `kcl-android`。如已获得对应的 Microsoft 应用授权，可设置 `KCL_MICROSOFT_CLIENT_ID`。使用自己的 CurseForge API Key 时，可设置 `KCL_CURSEFORGE_API_KEY`。签名私钥和口令留在构建机。

仓库里的 `scripts/test-kcl-source.py` 检查包名、资源和运行库安装逻辑。构建后，可把 APK 路径传给 `scripts/test-kcl-apk.py`，检查 APK 内容、ARM64 原生库和内置 Java 版本。维护更新源时，`scripts/make-kcl-feed.py` 使用 Python 3.11+ 和 `cryptography` 生成签名清单。先上传并核对 APK，再替换 NAS 上的 `update.json`。

## 源码从哪看起

| 位置 | 内容 |
| --- | --- |
| [`FCL/`](FCL/) | Android 主模块。界面和实例管理、游戏启动、触控设置、资源和 JNI 都从这里进入。 |
| [`FCL/…/fcl/kcl/`](FCL/src/main/java/com/tungsten/fcl/kcl/) | KCL 的首页背景、界面动效、手动更新和更新校验。 |
| [`LWJGL/`](LWJGL/)、[`Terracotta/`](Terracotta/)、[`ZipFileSystem/`](ZipFileSystem/) | Android 上的 LWJGL 适配、联机组网封装和 ZIP 文件系统。 |
| [`scripts/`](scripts/) | 源码与 APK 检查、更新清单生成等维护工具。 |

## 上游与许可

KCL Android 派生自 [Fold Craft Launcher](https://github.com/FCL-Team/FoldCraftLauncher)，沿用其基于 HMCL 的启动核心和 Amethyst-Android 运行后端。感谢上游维护者打下的基础。项目采用 [GPL-3.0](LICENSE)，上游源码版本、依赖来源和各自的许可见 [上游版本记录](docs/upstream-revision.txt)和[上游依赖清单](docs/upstream-README-zh.md)。KCL 由社区维护，与 Mojang、Microsoft 和上游项目独立。
