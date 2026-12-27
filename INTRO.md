<div align="center">

<img src="docs/intro-banner.svg" alt="Artk Tool" width="100%">

<sub>ColorOS 17 系统增强模块 · 源码仓库 · 从源码构建</sub>

<p>
  <img src="https://img.shields.io/badge/version-1.0.2-4CC9F0?style=flat-square" alt="version">
  <img src="https://img.shields.io/badge/platform-ColorOS%2017-7B8CFF?style=flat-square" alt="platform">
  <img src="https://img.shields.io/badge/LSPosed-API%20102-8FE0FF?style=flat-square" alt="libxposed">
  <img src="https://img.shields.io/badge/Kotlin-2.4-A97BFF?style=flat-square" alt="kotlin">
  <img src="https://img.shields.io/badge/UI-COUI%2017-4CC9F0?style=flat-square" alt="coui">
  <img src="https://img.shields.io/badge/features-44-129B6F?style=flat-square" alt="features">
</p>

</div>

---

## ◆ 这是什么

**Artk Tool** 是面向 ColorOS / OPlus（OPPO、OnePlus、Realme）设备的 LSPosed 模块。
它把系统界面与应用里那些「本该能关掉」的东西，收进一个 COUI 风格的开关面板：
**44 个已实现功能、17 个界面域、13 个作用域**，没有占位开关。

> 原则只有一条：改什么、就只动什么。功能挂载与开关状态分离，关闭开关立即停止对应 Hook；
> 需要重启的作用域由「配置值 ≠ 已生效值」推导，不多重启一个进程。

| 维度 | 现状 |
| :--- | :--- |
| 功能 | 44 项全部已实现，17 个 Section 按界面 / 组件域划分 |
| 作用域 | 13 个，含 `system`、`android`、SystemUI、安装器、桌面及 8 个应用 |
| 界面 | 浅色 / 深色、六套强调色、简体中文 / 繁體中文 / English、页面动效档位 |
| 适配记录 | `hooklab/version_db` 中 19 个版本 / 11 个包，导出到 `data/compat` |

---

## ◆ 能力矩阵

| 界面域 | 代表能力 |
| :--- | :--- |
| 状态栏 / 通知栏 | 标红时钟的「1」、临近响铃时显示闹钟图标、隐藏未连接的蓝牙图标、充电时常驻通知、移除开发者选项通知 |
| 控制中心 / 音量 | 垂直进度条叠加百分比、音量条收缩态自适应、禁用高音量警告、移除旋转按钮 |
| 充电显示 | 强制显示充电功率、充电图标随快充协议变色 |
| 系统交互 | 滚动回顶部模式、移除 USB 连接对话框 |
| 安装器 | 跳过安装确认、允许降级安装、跳过 APK 扫描、显示完整安装包信息、禁用安装后应用详情跳转、移除应用推荐 |
| 桌面 | 最近任务显示可用内存 |
| 软件商店 / 浏览器 / 天气 | 移除启动页与推荐广告、主页快捷入口、搜索热词与协助、生活建议广告 |
| Telegram / 番茄小说 | 会话列表工具、会员权益、下载加速与进度 |
| 相册 / QQ / 微信 | 移除彻底删除倒计时；保存收藏表情到相册（含 GIF）；消息防撤回、显示完整消息 |

完整的 ID、作用域与展示名以 [`FeatureCatalog.kt`](app/src/main/java/com/artk/tool/core/FeatureCatalog.kt) 为准。

---

## ◆ 界面

![界面预览](docs/preview.png)

界面由 `ui/coui/` 下的 COUI / Compose 组件提供，页面切换走统一线性时间轴，
进入与退出严格镜像；冷启动预组合高成本页面，避免首次切页掉帧。

---

## ◆ 架构速览

```
        ┌───────────────── App 进程 ─────────────────┐        ┌──── 宿主进程 ────┐
 UI ── ModulePrefs ── RemotePreferences (libxposed) ── HookPrefs ── ArtkEntry ── Hooks
COUI        │                    Binder                  │           │           │
Compose  本地缓存兜底                              现读开关       按包/ID 分派   44 项实现
            └──────────────────────────────────────────────┘
                                  │
                    hooklab/  ← 逆向 · 定位 · 版本记录 · 发布工具
```

| 层 | 入口 | 职责 |
| :--- | :--- | :--- |
| 界面 | `ui/MainActivity.kt`、`ui/coui/` | COUI 设置页、动效、i18n、配置导入导出 |
| 设置 | `core/ModulePrefs.kt` / `core/HookPrefs.kt` | 经 libxposed `RemotePreferences` 共享开关 |
| 入口 | `entry/ArtkEntry.kt` | libxposed API 102，由 `java_init.list` 反射加载 |
| 分派 | `core/FeatureCatalog.kt` | 功能 ID、作用域、展示名与偏好键的唯一来源 |
| Hook | `hook/**` | 按真实类、签名与方法体定位，不按混淆名猜测 |
| 工具箱 | `hooklab/` | APK / 反编译 / DEX 检索 / 版本数据库 / 发布脚本 |

模块侧日志统一走 `core/HookLog.kt`，例行 INFO 默认静音；排查时临时开启 `VERBOSE`。

---

## ◆ 源码与发布分流

| 用途 | 仓库 |
| :--- | :--- |
| **存源码、防丢失**（源码与 tag 只推这里，不再新增 Release） | [`Artk017/Android-Artk-tool`](https://github.com/Artk017/Android-Artk-tool) · [`artk01337/android-artk-tool`](https://gitee.com/artk01337/android-artk-tool) |
| **发布正式版 + 应用内检查更新** | [`Artk017/Artk-tool-ColorOS17`](https://github.com/Artk017/Artk-tool-ColorOS17) · [`artk01337/artk-tool-color-os17`](https://gitee.com/artk01337/artk-tool-color-os17) |

发布只出**正式版本**：release 签名 + R8 混淆 + 发布版字符串封装，不再发布 debug APK。
应用内「检查更新」按设备时区选路线，中国大陆走 Gitee，其它地区走 GitHub，首选失败才切另一条。

---

## ◆ 从源码构建

```bash
# 调试构建（未混淆、未加密，用于开发）
./gradlew.bat :app:assembleDebug

# 正式版构建：加密源码 → assembleRelease → 无条件还原源码 → 产出 APK
python hooklab/tools/seal_strings.py build

# 发布版明文审计
python hooklab/tools/seal_strings.py audit hooklab/cache/Android-Artk-tool-<版本>-release.apk
```

| 项 | 值 |
| :--- | :--- |
| minSdk / targetSdk / compileSdk | 31 / 37 / 37.1 |
| AGP / Gradle / Compose 插件 | 9.5.3 / 9.6.0 / 2.4.20 |
| libxposed API | 102（`compileOnly`，由框架运行时提供） |
| 签名凭据 | 放在被忽略的 `hooklab/cache/`，缺失时正式构建回退 debug 签名 |

正式版构建使用本地 release keystore，与历史 debug 签名不同，首次安装需卸载旧版。

---

## ◆ 适配数据与贡献

```
hooklab/version_db/<包名>/<版本>.json   →   hooklab/adapt.py export   →   data/compat/
```

查字符串用 `dex_grep.py`，查类与签名用 `fast_dex.py`，确认方法体用 `decompile_one.py`；
有新旧 APK 时用 `hook_diff.py`。仅在需要整体方法体时才做全量反编译。
版本记录规范见 [`hooklab/CONTRIBUTING.md`](hooklab/CONTRIBUTING.md)，目录说明见 [`docs/PROJECT_GUIDE.md`](docs/PROJECT_GUIDE.md)。

---

## ◆ 免责

仅供个人设备系统增强使用。修改系统进程行为存在风险，请自行评估并在可回滚的前提下使用。
