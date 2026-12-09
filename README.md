<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*An open-source Android weather app built with Material 3 Expressive — dynamic color, shape-morphing motion, home-screen widgets and weather alerts, with fully customizable data sources.*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

<div align="center">

**English** | [简体中文](./README_zh-Hans.md) | [繁體中文](./README_zh-Hant.md) | [日本語](./README_ja.md) | [한국어](./README_ko.md) | [Español](./README_es.md) | [Русский](./README_ru.md)

</div>


> Translations cover the same 7 languages as the app itself.

---

## Screenshots

<div align="center">
<table>
<tr>
<td><picture><source media="(prefers-color-scheme: dark)" srcset="./docs/images/home-dark.jpg"><img src="./docs/images/home-en.jpg" width="210" alt="Home"></picture></td>
<td><img src="./docs/images/settings-en.jpg" width="210" alt="Settings"></td>
</tr>
<tr>
<td><img src="./docs/images/widgets-en-1.jpg" width="210" alt="Widgets 1"></td>
<td><img src="./docs/images/widgets-en-2.jpg" width="210" alt="Widgets 2"></td>
</tr>
</table>
</div>

## Features

| Feature | Details |
| --- | --- |
| **Live forecasts**<br>current conditions, 24-hour and 7-day forecasts from MET Norway (complete format by default, compact available), with every field the endpoint returns. | **Home-screen widgets**<br>three Glance widgets for current weather, hourly forecast and sunrise/sunset, in semantic weather colors or your app theme, resizable to any size. |
| **Weather alerts**<br>on-device analysis of the forecast warns you before heavy rain, deluge, thunderstorms, heavy snow or dense fog, with a heads-up banner and a status-bar chip counting down to the event. | **Precipitation radar map**<br>satellite tiles overlaid with forecast precipitation, an hour slider and a color legend. |
| **Material 3 Expressive theming**<br>HCT dynamic color from curated seeds or your own hex, four palette styles (Tonal Spot, Fidelity, Expressive, Vibrant), expressive shape morphing and spring motion throughout, light/dark/AMOLED black modes. | **Battery-aware background refresh**<br>detects whether the system restricts background work and reminds you to allow unrestricted use; widget refresh defaults to 15 minutes and is configurable. |
| **AI advisor**<br>a chat-style weather consultant with your own provider key (Gemini, OpenAI, Anthropic, DeepSeek, GLM, Qwen, OpenRouter and more), stored only on device. | **Custom data sources**<br>replace the weather, geocoding and map-tile endpoints (plus user agent and API key), or pick a preset. |
| **Share card export**<br>a portrait Material 3 Expressive card with map mosaic, metrics and QR code, generated in one tap. | **In-app updates**<br>check GitHub Releases from About; no external service involved. |
| **7 languages**<br>English, 简体中文, 繁體中文, 日本語, 한국어, Español, Русский. | |

## Download

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

Install the APK that matches your device architecture (arm64-v8a for most phones). Every release publishes arm64-v8a, armeabi-v7a, x86 and x86_64 builds.

Prefer to try weather in the browser first? The official **[web version](https://flameproject.app/weather)** is a full-featured, zero-install companion.

## Build from Source

Requirements: Android Studio (recent version), JDK 17, Android SDK 37.

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

For a signed release build, copy `keystore.properties.example` to `keystore.properties` and point it at your own keystore (both are gitignored — never commit them). Without it, release builds are simply unsigned.

**Minimum supported version:** Android 8.0 (API 26)

**Tech stack:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## Default Data Sources

| Purpose | Provider |
| --- | --- |
| Weather | MET Norway — `api.met.no` |
| Geocoding | Open-Meteo → Nominatim → Photon (fallback chain) |
| Reverse geocoding | BigDataCloud |
| Map tiles | Google satellite · OSM · Gaode · CartoDB |

All of the above can be replaced with your own endpoints in the app settings.

## Privacy

Flame Weather only uses your device location to fetch weather for where you are, and retains nothing about it. Weather queries go only to the data source you selected; AI requests go only to the provider you configure. Alerts are computed on-device from forecast data. No analytics, no tracking, no ads.

## License

Licensed under the [Apache License 2.0](./LICENSE).
