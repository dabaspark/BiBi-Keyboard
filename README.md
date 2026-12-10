# BiBi Keyboard with Translate Conversation

This Android fork of [BiBi Keyboard](https://github.com/BryceWG/BiBi-Keyboard) adds a two-way conversation page. Two speakers can take turns holding their microphone. Each message shows the original transcript above its translation.

**[Download the APK](https://github.com/dabaspark/BiBi-Keyboard/releases/latest/download/BiBi-Keyboard-Translate-Conversation.apk)** · [Release notes](https://github.com/dabaspark/BiBi-Keyboard/releases/latest)

## Install and use

1. Download the APK on a 64-bit ARM phone running Android 8.0 or later. Open it to install the debug build alongside the official BiBi app.
2. Configure a speech recognition provider in BiBi’s **Speech Recognition Settings**. If you already use BiBi, you can export your settings there and import them into the debug app.
3. In the app, open **Smart → Translate Conversation**. Choose the two languages at the bottom of the page.
4. Hold the microphone for the language you’re speaking. Its ring pulses while you record. Release the button to finish. If Android asks for microphone access, allow it and hold the button again.

The instructions stay visible above the language buttons and appear in both selected languages. The gear opens **Conversation settings** in the BiBi interface language.

Turn on **Tap to start and stop recording** in **Conversation settings** to tap once to start and again to stop. This works with both microphones and the correction pen.

In **Conversation settings**, turn **Show live text** off to see the microphone level while recording. Or keep it on and enter a delay in seconds to see the microphone level first, then the live transcript. The finished transcript and translation appear after you release the microphone.

The conversation page uses the providers configured in BiBi’s **Speech Recognition Settings**, **Translation Settings**, and **AI Feature Settings**. A streaming speech engine can update the transcript while you speak. Online translation services such as Google Translate can translate partial results. Foxlet uses installed language packs and translates after you finish speaking.

Supported DashScope models receive a language hint, and Soniox applies its strictest language preference for the selected microphone. BiBi checks whether the transcript uses the expected writing system. If neither recognition nor refinement yields a matching transcript, it prompts you to try again.

Retry notices appear in one place outside the transcript. A repeated notice or a consecutive duplicate from the same speaker briefly highlights the existing item.

In **Conversation settings**, turn **Refine transcript with AI** on or off and set a **Minimum text length** if you want to skip short turns. The app counts letters and digits. A value of 0 allows every transcript to be refined. BiBi sends the finished text to your configured LLM before translation. If refinement fails or times out, BiBi can translate the original transcript when it uses the expected writing system.

The **Service** setting applies to both conversation and regular dictation. The **Enable translation** switch controls automatic translation of regular dictation. The conversation page uses the language pair shown at the bottom of its screen.

To fix a speech recognition mistake, turn on **Correct past turns by voice** in **Conversation settings**. Hold the pen next to a completed turn, say what to change in the original language, and release. For example, “I said husband, not wife.” If tap mode is on, tap the pen once to start and again to stop. BiBi sends the original transcript and your spoken correction to the provider in **AI Feature Settings**, then updates that turn and translates it again into its original target language. If the correction fails, you can try again from the same turn.

To build the APK yourself, use JDK 21 and Android SDK platform `android-37.0`. Run `gradlew.bat :app:assembleDebug` on Windows or `./gradlew :app:assembleDebug` on macOS or Linux. Gradle writes the APK to `app/build/outputs/apk/debug/app-debug.apk`.

---

<div align="center">

<a id="top"></a>

<img src="images/new-design/icon_rounded.svg" width="112" height="112" alt="BiBi Keyboard Logo">

# 「说点啥」· BiBi Keyboard

**面向 Android 的 AI 智能语音输入法**
<br/>
<sub>多引擎云端识别 · 本地离线模型 · AI 润色与 AI 编辑 · 跨输入法悬浮球</sub>

<p>
  <a href="https://bibi.brycewg.com"><strong>🌐 官方网站</strong></a> ·
  <a href="https://bibi.brycewg.com/docs/"><strong>📖 使用文档</strong></a> ·
  <a href="https://github.com/BryceWG/BiBi-Keyboard/releases"><strong>📦 下载安装</strong></a> ·
  <a href="https://play.google.com/store/apps/details?id=com.brycewg.asrkb.pro"><strong>▶️ Google Play (Pro)</strong></a> ·
  <a href="https://t.me/+UGFobXqi2bYzMDFl"><strong>💬 Telegram 群组</strong></a>
</p>

<p>
  简体中文 | <a href="README_EN.md">English</a> | <a href="README_JA.md">日本語</a> | <a href="README_KO.md">한국어</a> | <a href="README_AR.md">العربية</a> | <a href="README_RU.md">Русский</a>
</p>

<p>
  <a href="https://github.com/BryceWG/BiBi-Keyboard/releases"><img src="https://img.shields.io/github/v/release/BryceWG/BiBi-Keyboard?sort=semver&style=flat&label=Release&color=2563EB" alt="Release"></a>
  <a href="https://github.com/BryceWG/BiBi-Keyboard/releases"><img src="https://img.shields.io/github/downloads/BryceWG/BiBi-Keyboard/total?style=flat&logo=github&label=Downloads&color=0EA5E9" alt="Downloads"></a>
  <a href="https://github.com/BryceWG/BiBi-Keyboard/stargazers"><img src="https://img.shields.io/github/stars/BryceWG/BiBi-Keyboard?style=flat&logo=github&label=Stars&color=F59E0B" alt="Stars"></a>
  <a href="https://www.android.com/"><img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat&logo=android&logoColor=white" alt="Android 8.0+"></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat&logo=kotlin&logoColor=white" alt="Kotlin 2.4"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache%202.0-10B981?style=flat" alt="Apache 2.0 License"></a>
  <a href="https://t.me/+UGFobXqi2bYzMDFl"><img src="https://img.shields.io/badge/Telegram-Community-26A5E4?style=flat&logo=telegram&logoColor=white" alt="Telegram Community"></a>
</p>

<p>
  <a href="#-界面预览">界面预览</a> ·
  <a href="#-核心能力">核心能力</a> ·
  <a href="#-引擎与生态">引擎与生态</a> ·
  <a href="#-快速开始">快速开始</a> ·
  <a href="#-oss-开源版与-pro-版">版本对比</a> ·
  <a href="#-技术架构">技术架构</a>
</p>

</div>

---

## 📱 界面预览

<div align="center">
<img src="images/readme-showcase.png" width="100%" alt="说点啥的新手引导、语音键盘与智能设置界面">
<br/><br/>
<sub>
  <b>开箱即用</b>（分步引导权限配置） &nbsp;·&nbsp;
  <b>语音即输</b>（长按麦克风自然表达） &nbsp;·&nbsp;
  <b>智能增强</b>（识别、AI 润色与历史管理）
</sub>
</div>

## ✨ 核心能力

<table>
<tr>
<td width="50%" valign="top">

### 🎙️ 多引擎语音识别

- **灵活录音交互**：支持多种录音触发方式，搭配 **VAD** 智能静音判停与流式实时上屏。
- **云端 + 本地双轨**：内置 **14+ 家云端 ASR 服务**与 **7+ 类本地离线模型**，按需兼顾精度、延迟与隐私。
- **主备与本地兜底**：支持主备引擎自动切换与本地备用模型常驻，弱网或离线环境依然可靠。
- **历史回溯重跑**：支持本地音频缓存，可随时对历史记录重新识别或重新润色。

</td>
<td width="50%" valign="top">

### 🤖 AI 后处理与多语翻译

- **LLM 智能润色**：自动修正识别错词、补全标点与优化语气，支持自定义 Prompt。
- **AI 语音编辑面**：悬浮球与专用编辑界面支持直接通过语音指令改写、调整或整理既有文本。
- **识别结果翻译**：识别与润色完成后可直接译为目标语言上屏，支持 **Foxlet 离线翻译**与多家在线翻译。
- **聊天场景适配**：支持识别完成后自动发送（回车）与尾部标点智能清理。

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🫧 悬浮球与生态联动

- **跨输入法悬浮球**：无需切换输入法，在任意界面按住悬浮球即可录音并自动插入结果，兼容各种特殊应用。
- **[IME Bridge 模块](https://bibi.brycewg.com/docs/advanced/ime-bridge)**：基于 LSPosed / LSPatch 实现任意第三方输入法内直接录音、回填与剪贴板同步。
- **外部输入法联动**：支持修改版 **[小企鹅（Fcitx5-Android）](https://github.com/BryceWG/fcitx5-android-bibi-keyboard)**、**[同文（Trime）](https://github.com/BryceWG/trime-bibi-keyboard)**、**[CyIME](https://github.com/BryceWG/CyIME-BiBi-Keyboard)**，以及安卓标准 `SpeechRecognizer` / AIDL 接口（[SpeechRecognizer 开源测试工具](https://github.com/BryceWG/SpeechRecognizer-Tester)）。

</td>
<td width="50%" valign="top">

### 🎨 现代界面与高度定制

- **Material 3 / Miuix 双风格**：基于 Jetpack Compose 构建，支持 Monet 动态取色与 Miuix 原生质感。
- **自由布局与剪贴板**：可视化调整键盘按键池，集成应用内粘贴板历史与 **SyncClipboard** 双向同步。
- **多语言与快捷迁移**：支持简体中文、繁体中文、English、日本語、العربية，配置一键导出/导入。

</td>
</tr>
</table>

## 🧩 引擎与生态

「说点啥」在单个应用内统一调度云端 API、本地推理模型与文本后处理管线：

- **即刻免配置体验**：内置 **SiliconFlow（硅基流动）免费 ASR / LLM 服务**，无需自备 API Key 即可上手。
- **丰富的云端与离线矩阵**：涵盖流式低延迟引擎、多语言大模型转写以及完全离线的端侧推理。

<details>
<summary><strong>查看完整 ASR 引擎、本地模型与扩展服务清单（14 云端 + 7 本地）</strong></summary>

| 类别 | 支持项 | 流式 | 适用场景 |
| --- | --- | :---: | --- |
| **云端 ASR（国内常用）** | SiliconFlow（内置免费）/ 火山引擎 / 阿里千问 / 腾讯云 / 智谱 GLM / StepAudio / 小米 MiMo / DeepSeek | 部分支持 | 中文高频输入、极速响应、实时流式出字 |
| **云端 ASR（国际/兼容）** | OpenAI（及兼容端点）/ OpenRouter / ElevenLabs / Gemini / Soniox / Cohere | 部分支持 | 多语言混合、海外节点、Realtime 流式 |
| **本地离线模型** | SenseVoice / FunASR Nano / Qwen3-ASR / Parakeet / GigaAM / FireRedASR V2 / X-ASR | 部分支持 | 零网络可用、隐私敏感场景、本地伪流式 |
| **语音活动检测 (VAD)** | VAD | — | 静音自动判停、减少无效上传 |
| **翻译服务** | Foxlet（离线）/ 微软 / 腾讯 / 火山引擎 / B站 / Google | — | 跨语言输入、识别后自动翻译上屏 |
| **剪贴板同步** | SyncClipboard（需自建或第三方服务端） | — | 跨设备剪贴板上传/拉取与本地历史 |

> 完整配置步骤请参阅 [ASR 供应商配置教程](https://bibi.brycewg.com/docs/getting-started/asr-providers.html)。

</details>

## 🚀 快速开始

### 1. 下载与安装

- **OSS 开源版**：前往 [GitHub Releases](https://github.com/BryceWG/BiBi-Keyboard/releases) 下载对应架构的 APK（主流设备选 `arm64-v8a`，旧款 32 位设备选 `armeabi-v7a`，不支持离线识别）。
- **Pro 版**：在 [Google Play 商店](https://play.google.com/store/apps/details?id=com.brycewg.asrkb.pro) 搜索 **「说点啥 Pro」** 或 **「BiBi Keyboard Pro」** 购买安装。

### 2. 启用输入法

打开系统 `设置 → 系统 → 语言和输入法 → 虚拟键盘 → 管理键盘`，启用并切换到 **「说点啥」**。

### 3. 选择语音服务方案

首次启动引导页提供三种开箱路径，可按需选择：

| 方案 | 推荐引擎 | 特点 |
| --- | --- | --- |
| ⭐ **新手免配置** | **SiliconFlow（内置免费）** | 无需注册或填写 API Key，安装后立即可用 |
| ⚡ **追求实时流式** | **火山引擎 / 阿里千问 / Soniox** | 边说边出字，低延迟实时反馈 |
| 🔒 **离线与隐私优先** | **SenseVoice / FunASR Nano / X-ASR** | 模型本地运行，全程不上传音频 |

### 4. 完成权限引导

应用首页内置 **「一键设置」进度引导**，按提示按需授予以下权限即可：

<details>
<summary><strong>查看系统要求与权限说明</strong></summary>

- **系统要求**：Android 8.0 (API 26) 及以上；基础安装包约 20 MB，本地模型需额外 100 MB – 1 GB 存储空间。

| 权限 / 组件 | 用途说明 | 是否必需 |
| --- | --- | :---: |
| 麦克风权限 (`RECORD_AUDIO`) | 采集语音进行识别 | 必需 |
| 悬浮窗权限 (`SYSTEM_ALERT_WINDOW`) | 在其他键盘上显示语音悬浮球 | 悬浮球必需 |
| 无障碍服务 (`Accessibility`) | 将悬浮球识别结果自动插入目标输入框 | 悬浮球可选（可用 IME Bridge 替代） |
| 忽略电池优化 | 保持悬浮球与后台服务稳定 | 推荐 |
| LSPosed / LSPatch（可选） | 加载 IME Bridge 模块，实现第三方输入法深度联动 | 可选 |

</details>

## 💎 OSS 开源版与 Pro 版

**「说点啥」OSS 版**基于 Apache 2.0 协议完全开源，已包含语音识别、本地模型、AI 润色、悬浮球与翻译等全部核心能力。
**「说点啥」Pro 版**（Google Play 买断价 **$5.49 / ¥36**，包名 `com.brycewg.asrkb.pro`，可与开源版共存）面向重度语音用户提供额外效率增强，后续功能也会按计划逐步下放给开源版（[查看下放计划说明](https://github.com/BryceWG/BiBi-Keyboard/issues/132#issuecomment-6263138716)）。

| 能力模块 | OSS 开源版 | Pro 版 |
| --- | :---: | :---: |
| 语音识别、20+ 云端与本地模型、AI 润色与翻译 | ✅ | ✅ |
| 悬浮球、IME Bridge、AIDL / 小企鹅 / 同文联动 | ✅ | ✅ |
| 畅说模式（连续说话） | — | ✅ |
| 热词管理、近音词替换与自动学习 | — | ✅ |
| 应用专属 Prompt、AI 助手语音指令、输入上下文感知 | — | ✅ |
| 简繁转换、正则后处理规则与执行排序 | — | ✅ |
| 全向光标滑动、AMOLED / 按键配色、WebDAV 自动备份 | — | ✅ |

📖 更多细节请查看 [Pro 功能介绍](https://bibi.brycewg.com/docs/pro/features.html) 与 [完整版本对比](https://bibi.brycewg.com/docs/pro/comparison.html)。

## 🛠️ 技术架构

| 层级 | 技术选型 |
| --- | --- |
| **语言与并发** | Kotlin 2.4 · Kotlin Coroutines · kotlinx.serialization |
| **Android 平台** | Compile SDK 37 · Target SDK 36 · Min SDK 26 (Android 8.0+) |
| **UI 与主题** | Jetpack Compose · Material Design 3 (Monet) · Miuix |
| **网络与同步** | OkHttp 5.5 · SyncClipboard · WebDAV |
| **端侧推理** | sherpa-onnx · TEN-VAD · Foxlet Translate |

## 📈 Star History

<a href="https://www.star-history.com/?type=date&legend=top-left&repos=BryceWG%2FBiBi-Keyboard">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/chart?repos=BryceWG/BiBi-Keyboard&type=date&theme=dark&legend=top-left&sealed_token=Qzk3vW5gzhrFU38x3S-wQ2YRnP03Q4pKh5p4GSqlL0Y9Lq2CX8eCvAK8C_-K08ofqKJV5xmmXgEIzM48LKBX8Ptp41I_7sKYlE33OcG_bFxIit_u3jIvtw" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/chart?repos=BryceWG/BiBi-Keyboard&type=date&legend=top-left&sealed_token=Qzk3vW5gzhrFU38x3S-wQ2YRnP03Q4pKh5p4GSqlL0Y9Lq2CX8eCvAK8C_-K08ofqKJV5xmmXgEIzM48LKBX8Ptp41I_7sKYlE33OcG_bFxIit_u3jIvtw" />
    <img alt="Star History Chart" src="https://api.star-history.com/chart?repos=BryceWG/BiBi-Keyboard&type=date&legend=top-left&sealed_token=Qzk3vW5gzhrFU38x3S-wQ2YRnP03Q4pKh5p4GSqlL0Y9Lq2CX8eCvAK8C_-K08ofqKJV5xmmXgEIzM48LKBX8Ptp41I_7sKYlE33OcG_bFxIit_u3jIvtw" />
  </picture>
</a>

## ☕ 支持与致谢

如果这个项目对你有帮助，欢迎点亮一颗 **Star ⭐️**、加入 [Telegram 群组](https://t.me/+UGFobXqi2bYzMDFl) 交流反馈，或者请作者喝杯咖啡 / 购买 Pro 版支持持续开发：

<details>
<summary><strong>微信赞赏码</strong></summary>

<div align="center">
<br/>
<img src="images/wechat.jpg" alt="微信赞赏码" width="240"/>
<br/>
<sub>微信扫码赞赏，感谢支持</sub>
</div>

</details>

感谢以下开源项目与创作者为本项目提供技术与设计支持：

- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) — 提供本地 ASR 模型推理支持，使离线语音识别成为可能
- [TEN-VAD](https://github.com/TEN-framework/ten-vad) — 提供高精度语音活动检测（VAD）模型支持
- [SyncClipboard](https://github.com/Jeric-X/SyncClipboard) — 提供剪贴板同步后端协议与服务支持（需配合服务端）
- [Phosphor](https://github.com/phosphor-icons/homepage) — 提供应用内绝大多数图标资源
- [miuix](https://github.com/compose-miuix-ui/miuix) — 提供 Miuix 风格的 Compose UI 与偏好设置组件
- [WaveLineView](https://github.com/Jay-Goo/WaveLineView) — 提供流畅美观的录音波形动画实现方案
- [foxlet-translate](https://github.com/yinvoke/foxlet-translate) — 提供离线翻译引擎支持
- 感谢《补全计划》图标包作者 **南㲺 (NURKE)** 为本项目设计全新的应用图标

## 📄 许可证

本项目基于 **[Apache 2.0 许可证](LICENSE)** 开源——允许自由使用、修改与分发，需保留版权与许可声明。

<div align="center">

<sub>Made with ❤️ by BryceWG · <a href="#top">返回顶部 ↑</a></sub>

</div>
