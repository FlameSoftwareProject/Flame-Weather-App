<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*Material 3 Expressive로 만든 오픈소스 Android 날씨 앱 — 다이내믹 컬러, 형상 모핑 애니메이션, 홈 화면 위젯과 날씨 경보, 데이터 소스는 완전히 맞춤 설정할 수 있습니다.*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

[English](./README.md) | [简体中文](./README_zh-Hans.md) | [繁體中文](./README_zh-Hant.md) | [日本語](./README_ja.md) | **한국어** | [Español](./README_es.md) | [Русский](./README_ru.md)

> 번역본은 앱 자체가 지원하는 7개 언어와 동일합니다.

---

## 스크린샷

<div align="center">
<table>
<tr>
<td><picture><source media="(prefers-color-scheme: dark)" srcset="./docs/images/home-dark.jpg"><img src="./docs/images/home-light.jpg" width="210" alt="Home"></picture></td>
<td><img src="./docs/images/settings-light.jpg" width="210" alt="Settings"></td>
<td><img src="./docs/images/widgets.jpg" width="210" alt="Widgets"></td>
</tr>
</table>
</div>

## 기능

| 기능 | 설명 |
| --- | --- |
| **실시간 예보**<br>현재 날씨, 24시간 및 7일 예보. 기본 데이터 소스는 MET Norway(완전 형식 기본값, 간결 형식 전환 가능)이며 반환되는 모든 필드를 표시합니다. | **홈 화면 위젯**<br>현재 날씨, 시간별 예보, 일출·일몰 3종의 Glance 위젯. 날씨 시맨틱 색상 또는 앱 테마 중 선택, 크기 조절 가능. |
| **날씨 경보**<br>예보 데이터를 기기에서 임계값으로 판단해 강한 비, 폭우, 천둥번개, 폭설, 짙은 안개 전에 알려줍니다. 헤드업 배너와 상태표시줄 카운트다운 칩 제공. | **강수 레이더 지도**<br>위성 타일 위에 예보 강수 레이어를 겹치고 시간 슬라이더와 범례를 표시. |
| **Material 3 Expressive 테마**<br>프리셋 시드 또는 자체 16진수 기반 HCT 다이내믹 컬러, 팔레트 스타일 4종(부드럽게/충실하게/표현력 있게/선명하게), 전체에 걸친 형상 모핑과 스프링 애니메이션, 라이트/다크/AMOLED 블랙 모드. | **배터리 인식 새로고침**<br>배터리 최적화를 감지해 무제한으로 변경하도록 안내하고, 백그라운드에서 주기적으로 갱신(기본 15분, 변경 가능). |
| **AI 어드바이저**<br>본인 제공자 키로 쓰는 채팅형 날씨 상담(Gemini, OpenAI, Anthropic, DeepSeek, GLM, Qwen, OpenRouter 등). 키는 기기에만 저장. | **맞춤 데이터 소스**<br>날씨, 지오코딩, 지도 타일 엔드포인트(User-Agent와 키 포함)를 자유롭게 교체하거나 프리셋 선택 가능. |
| **스크린샷 내보내기**<br>지도 모자이크, 지표, QR 코드를 담은 세로형 Material 3 Expressive 공유 카드를 한 번의 탭으로 생성. | **앱 내 업데이트 확인**<br>정보 → 업데이트 확인에서 GitHub Releases를 직접 조회합니다. 외부 서비스를 거치지 않습니다. |
| **7개 언어**<br>English, 简体中文, 繁體中文, 日本語, 한국어, Español, Русский. | |

## 다운로드

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

기기에 맞는 APK를 선택하세요(대부분 arm64-v8a). 각 릴리스에는 arm64-v8a, armeabi-v7a, x86, x86_64가 모두 제공됩니다.

브라우저에서 먼저 체험해 보고 싶다면 공식 **[웹 버전](https://flameproject.app/weather)**(전체 기능, 설치 불필요)을 이용해 보세요.

## 소스에서 빌드

필요 환경: Android Studio(최신 버전), JDK 17, Android SDK 37.

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

서명 릴리스 빌드: keystore.properties.example을 keystore.properties로 복사하고 본인의 키스토어를 지정하세요(둘 다 gitignore됨, 커밋 금지). 미설정 시 release APK는 서명되지 않습니다.

**최소 지원 버전:** Android 8.0(API 26)

**기술 스택:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## 기본 데이터 소스

| 용도 | 제공자 |
| --- | --- |
| 날씨 | MET Norway — `api.met.no` |
| 지오코딩 | Open-Meteo → Nominatim → Photon (폴백 체인) |
| 역 지오코딩 | BigDataCloud |
| 지도 타일 | Google 위성 · OSM · Gaode · CartoDB |

위 항목은 모두 앱 설정에서 본인 엔드포인트로 교체할 수 있습니다.

## 개인정보 보호

Flame Weather는현재 위치의 날씨를 가져올 때만 기기 위치를 사용하며 보관하지 않습니다. 날씨 조회는 선택한 데이터 소스로만, AI 요청은 설정한 제공자에게만 전송됩니다. 경보는 예보 데이터로 기기에서 계산됩니다. 분석, 추적, 광고가 없습니다.

## 라이선스

[Apache License 2.0](./LICENSE) 라이선스로 공개되었습니다.
