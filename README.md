<div align="center">

<img src="intro-banner.svg" alt="Artk Tool" width="100%">

<sub>ColorOS 17 系统增强模块 · 正式版发布通道 · Release & updates</sub>

<p>
  <img src="https://img.shields.io/github/v/release/Artk017/Artk-tool-ColorOS17?style=flat-square&label=latest&color=4CC9F0" alt="latest">
  <img src="https://img.shields.io/badge/platform-ColorOS%2017-7B8CFF?style=flat-square" alt="platform">
  <img src="https://img.shields.io/badge/LSPosed-API%20102-8FE0FF?style=flat-square" alt="libxposed">
  <img src="https://img.shields.io/badge/features-45-129B6F?style=flat-square" alt="features">
  <img src="https://img.shields.io/badge/UI-COUI%2017-4CC9F0?style=flat-square" alt="coui">
</p>

</div>

---

## ◆ 这是什么

**Artk Tool** 是面向 ColorOS / OPlus（OPPO、OnePlus、Realme）设备的 LSPosed 模块。
把系统界面与应用里那些「本该能关掉」的东西，收进一个 COUI 风格的开关面板：
**45 个功能、17 个分类、13 个作用域**，没有占位开关。

> 改什么、就只动什么。关闭开关立即停止对应 Hook；需要重启的作用域由配置差异推导，
> 应用内可逐项或一键重启，不会重启手机。

---

## ◆ 界面

![界面预览](https://raw.githubusercontent.com/Artk017/Artk-tool-ColorOS17/main/screens.png)

浅色 / 深色、六套强调色、简体中文 / 繁體中文 / English 三种界面语言，
页面切换动效可调，左右滑动切页且不会越界。

---

## ◆ 能做什么

| 领域 | 代表能力 |
| :--- | :--- |
| 状态栏 / 通知栏 | 标红时钟的「1」、临近响铃显示闹钟图标、隐藏未连接的蓝牙图标、充电时常驻通知 |
| 控制中心 / 音量 | 进度条显示百分比、禁用高音量警告、移除旋转按钮 |
| 充电显示 | 强制显示充电功率、快充协议对应的图标配色 |
| 安装器 | 跳过安装确认与扫描、允许降级安装、显示完整安装包信息、移除应用推荐 |
| 桌面 | 最近任务显示可用内存 |
| 应用 | 移除软件商店 / 浏览器 / 天气的广告与推荐；Telegram 会话工具；番茄小说会员权益 |
| 相册 / QQ / 微信 | 移除彻底删除倒计时；保存收藏表情到相册（含 GIF）；消息防撤回、显示完整消息 |

---

## ◆ 获取正式版

| 平台 | 发布页 |
| :--- | :--- |
| GitHub | https://github.com/Artk017/Artk-tool-ColorOS17/releases |
| Gitee（国内） | https://gitee.com/artk01337/artk-tool-color-os17/releases |

两端发布同一份正式版 APK。应用内「设置 → 检查更新」会按设备所在地区自动选择线路，
中国大陆走 Gitee、其它地区走 GitHub，首选不可用时自动切换。

---

## ◆ 安装与激活

1. 设备需要 **root** 且安装 **LSPosed**，在应用内显式点击确认后才会申请授权。
2. **正式版使用独立发布签名**：从旧版（0.7.x 及更早）升级时，需先卸载旧版再安装，无法直接覆盖。
3. 在 LSPosed 管理器中启用模块并**勾选对应作用域**，否则功能不会生效。
4. 改动开关后，若提示需重启作用域，用右上角「重启作用域」弹窗逐项或一键重启即可。

> 系统或应用升级后，个别 Hook 可能需要重新适配，请以最新正式版为准。

---

## ◆ 版本

| 版本 | 说明 |
| :--- | :--- |
| 1.1.3 | 修复 QQ 9.5.5「分享至」面板保存项消失；大陆时区检查更新改走发布仓静态版本文件，避免接口限流误走 GitHub |
| 1.1.2 | 新增日历「显示星期几」、界面缩放与顶栏/底栏模糊开关、LSPosed 日志输出开关、微信「阻止自己消息撤回」；软件相关列表改为分组折叠；修复闹钟图标常驻与微信撤回提示 |
| 1.0.4 | 新增「安装 Google Play」一站式安装（发布仓下载、分卷合并、进度/速度/剩余时间）；LSPosed 模块列表加入软件介绍 |
| 1.0.3 | 界面全面重做为 COUI 17 原生组件；新增搜索历史、分类批量全选/全不选、底栏留白调节与更新进度展示 |
| 1.0.2 | 新增亮屏充电功率与解限开关、充电功率实时口径；修复 root 授权误判与软重启执行方式 |
| 1.0.1 | 发布版安全加固；修复软重启无效、重启作用域误触发整机重启，补齐一键重启与同款弹窗 |
| 1.0.0 | 首个正式版：发布签名、正式版代码保护与体积精简，并合并此前多轮功能适配与界面调整 |

-

## ◆ 免责

仅供个人设备系统增强使用。修改系统进程行为存在风险，请自行评估并在可回滚的前提下使用。
