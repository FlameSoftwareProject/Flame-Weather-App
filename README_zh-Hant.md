<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*一款使用 Material 3 Expressive 建構的開源 Android 天氣應用程式 — 動態配色、形狀形變動畫、主畫面小工具與天氣預警，資料來源完全可自訂。*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

[English](./README.md) | [简体中文](./README_zh-Hans.md) | **繁體中文** | [日本語](./README_ja.md) | [한국어](./README_ko.md) | [Español](./README_es.md) | [Русский](./README_ru.md)

> 翻譯版本與應用程式支援的 7 種語言保持一致。

---

## 功能預覽

<div align="center">
<table>
<tr>
<td><img src="./docs/images/home-zh_hant.jpg" width="210" alt="Home"></td>
<td><img src="./docs/images/settings-zh_hant.jpg" width="210" alt="Settings"></td>
</tr>
<tr>
<td><img src="./docs/images/widgets-zh_hant-1.jpg" width="210" alt="Widgets 1"></td>
<td><img src="./docs/images/widgets-zh_hant-2.jpg" width="210" alt="Widgets 2"></td>
</tr>
</table>
</div>

## 功能特性

| 功能 | 說明 |
| --- | --- |
| **即時預報**<br>目前天氣、24 小時與 7 天預報；預設資料來源 MET Norway（完整格式，可切換精簡），回傳的欄位全部呈現。 | **主畫面小工具**<br>目前天氣、小時預報與日出/日落三款 Glance 小工具，支援天氣語義色或應用主題色，尺寸可任意調整。 |
| **天氣預警**<br>對預報資料做本地閾值判斷，在強降雨、暴雨、雷暴、大雪或大霧來臨前發通知提醒，帶橫幅與狀態列倒數膠囊。 | **降水雷達地圖**<br>衛星瓦片疊加預報降水圖層，帶時間滑桿與圖例。 |
| **Material 3 Expressive 主題**<br>基於 HCT 動態取色，支援精選種子色或自訂十六進位、四種調色風格（柔和／保真／表達／鮮豔）、全站形狀形變與彈簧動畫，淺色／深色／純黑模式。 | **電池感知更新**<br>偵測電池優化狀態並提醒改為無限制，背景定時更新小工具（預設 15 分鐘，可調）。 |
| **AI 顧問**<br>對話式天氣顧問，自備提供商金鑰（Google Gemini、OpenAI、Anthropic、DeepSeek、通義千問、OpenRouter 等），僅存本機。 | **自訂資料來源**<br>可更換天氣、地理編碼與地圖瓦片介面（含 User-Agent 與金鑰），也可選用預設源。 |
| **截圖匯出**<br>一鍵生成帶地圖底紋、指標與 QR 碼的直式 Material 3 Expressive 分享卡片。 | **應用內檢查更新**<br>在「關於 → 檢查更新」中直接查詢 GitHub Releases，不經任何外部服務。 |
| **七種語言**<br>英語、簡體中文、繁體中文、日本語、한국어、Español、Русский。 | |

## 下載

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

安裝與裝置架構匹配的 APK（大多數手機選 arm64-v8a）；每個版本都提供 arm64-v8a、armeabi-v7a、x86、x86_64 四個架構。

想先在瀏覽器裡體驗？官方 **[網頁版](https://flameproject.app/weather)** 功能完整、免安裝。

## 從原始碼建置

環境需求：Android Studio（較新版本均可）、JDK 17、Android SDK 37。

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

正式簽名建置：將 `keystore.properties.example` 複製為 `keystore.properties` 並填入你自己的簽名檔案（均已 gitignore，切勿提交）。未填寫時 release 包不簽名。

**最低支援版本：** Android 8.0（API 26）

**技術棧:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## 預設資料來源

| 用途 | 資料來源 |
| --- | --- |
| 天氣 | MET Norway — `api.met.no` |
| 地理編碼 | Open-Meteo → Nominatim → Photon (降級鏈) |
| 逆地理編碼 | BigDataCloud |
| 地圖瓦片 | Google 衛星圖 · OSM · Gaode · CartoDB |

以上均可在應用程式設定中替換為你自己的介面。

## 隱私

焰火天氣只在需要時讀取裝置位置來取得天氣，本身不保留位置資料。天氣請求只發往你所選資料來源；AI 請求只發往你設定的提供商。預警基於預報資料在本地計算。不整合統計、不追蹤、無廣告。

## 授權

本專案使用 [Apache License 2.0](./LICENSE) 開源。
