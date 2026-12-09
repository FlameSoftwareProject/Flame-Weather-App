<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*Material 3 Expressiveで構築したオープンソースのAndroid天気アプリ — ダイナミックカラー、形状モーフィングのアニメーション、ホーム画面ウィジェットと天気アラート、データソースは完全カスタマイズ可能。*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

[English](./README.md) | [简体中文](./README_zh-Hans.md) | [繁體中文](./README_zh-Hant.md) | **日本語** | [한국어](./README_ko.md) | [Español](./README_es.md) | [Русский](./README_ru.md)

> 翻訳版はアプリ本体が対応する7言語と一致しています。

---

## スクリーンショット

<div align="center">
<table>
<tr>
<td><picture><source media="(prefers-color-scheme: dark)" srcset="./docs/images/home-dark.jpg"><img src="./docs/images/home-light.jpg" width="210" alt="Home"></picture></td>
<td><img src="./docs/images/settings-light.jpg" width="210" alt="Settings"></td>
<td><img src="./docs/images/widgets.jpg" width="210" alt="Widgets"></td>
</tr>
</table>
</div>

## 機能

| 機能 | 詳細 |
| --- | --- |
| **リアルタイム予報**<br>現在の天気、24時間・7日間予報。既定データソースはMET Norway（完全形式が既定、コンパクト形式にも切替可能）で、返される全フィールドを表示します。 | **ホーム画面ウィジェット**<br>現在の天気、時間別予報、日出・日没の3つのGlanceウィジェット。天気セマンティックカラーまたはアプリテーマで任意サイズに調整可能。 |
| **天気アラート**<br>予報データを端末上で閾値判定し、大雨・豪雨・雷雨・大雪・濃霧の前に通知します。ヘッドアップ表示とステータスバーのカウントダウン丸薬付き。 | **降水レーダーマップ**<br>衛星タイルに予報降水レイヤーを重ね、時間スライダーと凡例を表示。 |
| **Material 3 Expressive テーマ**<br>HCTベースのダイナミックカラー（プリセットシードまたは独自の16進数）、4種類のパレットスタイル（ソフト／忠実／エクスプレッシブ／ビビッド）、全体に形状モーフィングとスプリングアニメーション、ライト／ダーク／AMOLEDブラック。 | **バッテリー対応更新**<br>バッテリー最適化を検出して制限なしへの変更を促し、バックグラウンドで定期更新（既定15分、変更可能）。 |
| **AIアドバイザー**<br>自分のプロバイダーキーで使うチャット式天気相談（Gemini、OpenAI、Anthropic、DeepSeek、GLM、Qwen、OpenRouterなど）。キーは端末内のみ保存。 | **カスタムデータソース**<br>天気・ジオコーディング・地図タイルのエンドポイント（User-Agentとキー含む）を自由に変更可能、プリセットも選択可。 |
| **スクリーンショット書き出し**<br>地図のモザイク、指標、QRコードを含むMaterial 3 Expressiveの縦型共有カードをワンタップで生成。 | **アプリ内アップデート確認**<br>「情報 → アップデートを確認」からGitHub Releasesを直接チェック。外部サービス不使用。 |
| **7言語対応**<br>英語、简体中文、繁體中文、日本語、한국어、Español、Русский。 | |

## ダウンロード

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

端末のアーキテクチャに合うAPKを選んでください（ほとんどの端末はarm64-v8a）。各リリースでは arm64-v8a、armeabi-v7a、x86、x86_64 の4種類を提供します。

ブラウザで先に試したい場合は、公式の**[ウェブ版](https://flameproject.app/weather)**（フル機能・インストール不要）をご利用ください。

## ソースからビルド

必要環境：Android Studio（最近のバージョン）、JDK 17、Android SDK 37。

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

署名付きリリースビルド: keystore.properties.example を keystore.properties にコピーし、自分の鍵ストアを指定してください（どちらもgitignore対象、コミットしないでください）。未設定の場合release APKは未署名です。

**最低サポートバージョン：** Android 8.0（API 26）

**技術スタック:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## 既定のデータソース

| 用途 | プロバイダー |
| --- | --- |
| 天気 | MET Norway — `api.met.no` |
| ジオコーディング | Open-Meteo → Nominatim → Photon (フォールバックチェーン) |
| 逆ジオコーディング | BigDataCloud |
| 地図タイル | Google 衛星画像 · OSM · Gaode · CartoDB |

上記はすべてアプリの設定で自分のエンドポイントに置き換えられます。

## プライバシー

Flame Weatherは天気取得のために必要なときだけ端末の位置を使用し、それを保持することはありません。天気の問い合わせは選択したデータソースにのみ、AIリクエストは設定したプロバイダーにのみ送信されます。アラートは予報データから端末上で計算されます。分析・トラッキング・広告はありません。

## ライセンス

[Apache License 2.0](./LICENSE) のもとで公開されています。
