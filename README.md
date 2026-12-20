# 田园蜥蜴 32 内核容器

免 root 的 32 位应用宿主，包名 `top.niunaijun.blackboxa32`，桌面名「蜥蜴32位容器」。它和 64 位主容器是两个独立宿主：32 位应用必须跑在 32 位宿主里，无 root 做不到一个 APK 同时跑两种位数。

## 版本 v2.20

- 版本号 73 / 2.20，基底 `base32.apk`（只含 armeabi-v7a so）
- 内嵌 辅助模块 12.55、触控特效 1.4、翻译模块 2.4
- 本轮修掉注入式悬浮球在宿主切走后残留、变成点不动的「僵尸球」：球默认挂宿主窗口，`onStop` / `onDestroy` 立即撤球，`onResume` 重建，系统窗模式下每 3 秒核对前台

## 下载

[Releases](https://github.com/PoorMaid/TyxyKernel32/releases) 取 `TyxyKernel32-v2.20.apk`，附 `SHA256SUMS.txt`。整包安装请看 [TyxyLizard](https://github.com/PoorMaid/TyxyLizard)。

## 源码

`源码/` 下是容器界面与对外接口的全部 Java 源码，配合 `build.py` 与包内工具链（apktool / ecj / aapt / dx / zipalign / apksigner）离线构建：

| 文件 | 作用 |
| --- | --- |
| `K32.java` | 容器主界面（应用列表、作用域、设置） |
| `K32Pro.java` | 对外 `ContentProvider.call` 服务端：ping / list / install / launch / backup / restore / mods 等 |
| `Set32.java` | 设置页 |
| `L32.java` | 列表与启动逻辑 |
| `Bb.java` | BlackBox 反射桥 |
| `Scope.java` / `Vfs.java` / `Share.java` | 作用域、虚拟文件系统、共享数据 |

主容器通过 `com.tyxy.box32.prov`（权限 `com.tyxy.box32.CMD`，signature 级）跨进程管理这个宿主，客户端代码在主容器仓库的 `Bb32.java`。

## 构建前提

`build.py` 需要与整合包同级的目录结构：`共享/base32.apk`、`build/`（android.jar 与 tools）、`hz/ks.jks`（签名，别名 `k`）。这三样不进仓库，请从整合包 `02-源码/` 里取，签名文件必须沿用，换了签名覆盖安装会失败。
