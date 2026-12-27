<div align="center">

<img src="docs/intro-banner.svg" alt="Artk Tool" width="100%">

<sub>ColorOS 17 system enhancement module · source repository · build from source</sub>

<p>
  <img src="https://img.shields.io/badge/version-1.0.1-4CC9F0?style=flat-square" alt="version">
  <img src="https://img.shields.io/badge/platform-ColorOS%2017-7B8CFF?style=flat-square" alt="platform">
  <img src="https://img.shields.io/badge/LSPosed-API%20102-8FE0FF?style=flat-square" alt="libxposed">
  <img src="https://img.shields.io/badge/Kotlin-2.4-A97BFF?style=flat-square" alt="kotlin">
  <img src="https://img.shields.io/badge/UI-COUI%2017-4CC9F0?style=flat-square" alt="coui">
  <img src="https://img.shields.io/badge/features-43-129B6F?style=flat-square" alt="features">
</p>

</div>

---

## ◆ What this is

**Artk Tool** is an LSPosed module for ColorOS / OPlus devices (OPPO, OnePlus, Realme).
It collects the things that should have been switchable in the system UI and apps
into a single COUI-style panel: **43 implemented features, 17 UI sections, 13 scopes**, no placeholders.

> One rule: change only what you set out to change. Hook mounting is decoupled from switch state,
> so turning a switch off stops its hook immediately; scopes that need a restart are derived from
> "current value ≠ applied value", so no extra process gets restarted.

| | |
| :--- | :--- |
| Features | 43, all implemented, grouped into 17 sections by UI / component domain |
| Scopes | 13, including `system`, `android`, SystemUI, installer, launcher and 8 apps |
| Interface | light / dark, six accent styles, Simplified Chinese / Traditional Chinese / English, transition presets |
| Compatibility data | 19 versions / 11 packages in `hooklab/version_db`, exported to `data/compat` |

---

## ◆ Capability matrix

| Domain | Highlights |
| :--- | :--- |
| Status bar / notifications | red "1" in the clock, alarm icon near ring time, hide disconnected BT icon, persistent charging notification, remove developer options notification |
| Control center / volume | percentage over vertical sliders, adaptive collapsed volume bar, disable high-volume warning, remove rotation button |
| Charging display | force wattage display, charge icon color by fast-charge protocol |
| System interaction | scroll-to-top mode, remove USB connection dialog |
| Installer | skip confirmation, allow downgrade, skip APK scan, detailed APK info, disable post-install app detail, remove recommendations |
| Launcher | show available RAM in recent tasks |
| App Market / Browser / Weather | remove splash and recommendation ads, home shortcuts, search suggestions and assistance, lifestyle ads |
| Telegram / Fanqie Novel | chat list tools, membership benefits, download boost and progress |
| Gallery / QQ / WeChat | remove permanent-delete countdown; save favorite emoticons including GIF; block message recall, show full message |

Feature IDs, scopes and display names are defined in [`FeatureCatalog.kt`](app/src/main/java/com/artk/tool/core/FeatureCatalog.kt).

---

## ◆ Interface

![Interface preview](docs/preview-en.png)

The UI is built with COUI / Compose components in `ui/coui/`; page transitions share one linear
timeline with strictly mirrored enter/exit. Expensive screens are pre-composed at cold start
to avoid jank on the first navigation.

---

## ◆ Architecture at a glance

```
        ┌────────────────── App process ───────────────────┐       ┌──── host process ────┐
 UI ── ModulePrefs ── RemotePreferences (libxposed) ── HookPrefs ── ArtkEntry ── Hooks
COUI        │                     Binder                 │           │           │
Compose  local fallback                          reads live prefs   dispatch   43 implementations
            └───────────────────────────────────────────────┘
                                  │
                    hooklab/  ←  reversing · locating · version db · release tools
```

| Layer | Entry | Responsibility |
| :--- | :--- | :--- |
| UI | `ui/MainActivity.kt`, `ui/coui/` | COUI settings, motion, i18n, config import/export |
| Preferences | `core/ModulePrefs.kt` / `core/HookPrefs.kt` | shared switches via libxposed `RemotePreferences` |
| Entry | `entry/ArtkEntry.kt` | libxposed API 102, reflectively loaded from `java_init.list` |
| Dispatch | `core/FeatureCatalog.kt` | single source for feature IDs, scopes, display names and pref keys |
| Hooks | `hook/**` | located by real classes, signatures and method bodies, not guessed obfuscated names |
| Toolbox | `hooklab/` | APKs, decompilation, DEX search, version database, release scripts |

Module-side logging goes through `core/HookLog.kt`; routine INFO is silent by default,
enable `VERBOSE` temporarily when debugging.

---

## ◆ Source and release split

| Purpose | Repositories |
| :--- | :--- |
| **Source only, for safekeeping** (source and tags only, no new Releases) | [`Artk017/Android-Artk-tool`](https://github.com/Artk017/Android-Artk-tool) · [`artk01337/android-artk-tool`](https://gitee.com/artk01337/android-artk-tool) |
| **Official releases + in-app update check** | [`Artk017/Artk-tool-ColorOS17`](https://github.com/Artk017/Artk-tool-ColorOS17) · [`artk01337/artk-tool-color-os17`](https://gitee.com/artk01337/artk-tool-color-os17) |

Only **official builds** are published: release signing + R8 obfuscation + sealed strings, no debug APKs.
In-app update checks pick a route by device timezone — Gitee in mainland China, GitHub elsewhere,
falling back to the other only if the preferred route fails.

---

## ◆ Build from source

```bash
# debug build (unobfuscated, unsealed)
./gradlew.bat :app:assembleDebug

# official build: seal source -> assembleRelease -> always restore source -> emit APK
python hooklab/tools/seal_strings.py build

# plaintext audit of the release APK
python hooklab/tools/seal_strings.py audit hooklab/cache/Android-Artk-tool-<version>-release.apk
```

| | |
| :--- | :--- |
| minSdk / targetSdk / compileSdk | 31 / 37 / 37.1 |
| AGP / Gradle / Compose plugin | 9.5.3 / 9.6.0 / 2.4.20 |
| libxposed API | 102 (`compileOnly`, provided by the framework at runtime) |
| Signing credentials | kept in the ignored `hooklab/cache/`; falls back to debug signing when missing |

Official builds use a local release keystore, different from the legacy debug certificate —
uninstall the old build before installing for the first time.

---

## ◆ Compatibility data and contributing

```
hooklab/version_db/<package>/<version>.json   →   hooklab/adapt.py export   →   data/compat/
```

Use `dex_grep.py` for strings, `fast_dex.py` for classes and signatures, `decompile_one.py` for
method bodies, and `hook_diff.py` when both old and new APKs are available. Full decompilation is
a last resort. See [`hooklab/CONTRIBUTING.md`](hooklab/CONTRIBUTING.md) for the version record format
and [`docs/PROJECT_GUIDE.md`](docs/PROJECT_GUIDE.md) for the project layout.

---

## ◆ Disclaimer

For personal device customization only. Changing system process behavior carries risk;
evaluate it yourself and keep a way to roll back.
