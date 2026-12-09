<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*一款使用 Material 3 Expressive 构建的开源安卓天气应用 — 动态配色、形状形变动画、桌面微件与天气预警，数据源完全可自定义。*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

[English](./README.md) | **简体中文** | [繁體中文](./README_zh-Hant.md) | [日本語](./README_ja.md) | [한국어](./README_ko.md) | [Español](./README_es.md) | [Русский](./README_ru.md)

> 翻译版本与应用支持的 7 种语言保持一致。

---

## 功能预览

<div align="center">
<table>
<tr>
<td><img src="./docs/images/home-zh_hans.jpg" width="210" alt="Home"></td>
<td><img src="./docs/images/settings-zh_hans.jpg" width="210" alt="Settings"></td>
</tr>
<tr>
<td><img src="./docs/images/widgets-zh_hans-1.jpg" width="210" alt="Widgets 1"></td>
<td><img src="./docs/images/widgets-zh_hans-2.jpg" width="210" alt="Widgets 2"></td>
</tr>
</table>
</div>

## 功能特性

| 功能 | 说明 |
| --- | --- |
| **实时预报**<br>当前天气、24 小时与 7 天预报;默认数据源 MET Norway(完整格式,可切换紧凑),返回的字段全部呈现。 | **桌面微件**<br>当前天气、逐小时预报与日出/日落三款 Glance 微件,支持天气语义色或应用主题色,任意尺寸可调。 |
| **天气预警**<br>对预报数据做本地阈值判断,在强降雨、暴雨、雷暴、大雪或大雾来临前发通知提醒,带横幅和状态栏倒计时胶囊。 | **降水雷达地图**<br>卫星瓦片叠加预报降水图层,带时间滑杆与图例。 |
| **Material 3 Expressive 主题**<br>基于 HCT 动态取色,支持精选种子色或自定义十六进制、四种调色风格(柔和/保真/表达/鲜艳)、全站形状形变与弹簧动画,浅色/深色/纯黑模式。 | **电池感知刷新**<br>检测系统电池优化并提醒改为无限制,后台定时刷新微件(默认 15 分钟,可调)。 |
| **AI 顾问**<br>对话式天气顾问,自备提供商密钥(Google Gemini、OpenAI、Anthropic、DeepSeek、通义千问、OpenRouter 等),仅存本机。 | **自定义数据源**<br>可更换天气、地理编码与地图瓦片接口（含 User-Agent 与密钥），也可选用预置源。 |
| **截图导出**<br>一键生成带地图底纹、指标与二维码的竖版 Material 3 Expressive 分享卡片。 | **应用内检查更新**<br>在“关于 → 检查更新”中直接查询 GitHub Releases,不经过任何外部服务。 |
| **七种语言**<br>英语、简体中文、繁體中文、日本語、한국어、Español、Русский。 | |

## 下载

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

安装与设备架构匹配的 APK（大多数手机选 arm64-v8a）；每个版本都提供 arm64-v8a、armeabi-v7a、x86、x86_64 四个架构。

想先在浏览器里体验？官方 **[网页版](https://flameproject.app/weather)** 功能完整、免安装。

## 从源码构建

环境要求：Android Studio（较新版本均可）、JDK 17、Android SDK 37。

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

正式签名构建：把 `keystore.properties.example` 复制为 `keystore.properties` 并填入你自己的签名文件路径（两者均已 gitignore，切勿提交）。不填写时 release 包不签名。

**最低支持版本：** Android 8.0（API 26）

**技术栈:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## 默认数据源

| 用途 | 数据源 |
| --- | --- |
| 天气 | MET Norway — `api.met.no` |
| 地理编码 | Open-Meteo → Nominatim → Photon (降级链) |
| 逆地理编码 | BigDataCloud |
| 地图瓦片 | Google 卫星图 · OSM · Gaode · CartoDB |

以上均可在应用设置中替换为自己的接口。

## 隐私

焰火天气只在需要时读取设备位置来获取天气，本身不保留位置数据。天气请求只发往你所选数据源；AI 请求只发往你配置的提供商。预警基于预报数据在本地计算。不集成统计、不追踪、无广告。

## 许可证

本项目使用 [Apache License 2.0](./LICENSE) 开源。
