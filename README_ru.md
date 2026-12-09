<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*Открытое Android-приложение погоды на Material 3 Expressive — динамический цвет, анимации с изменением формы, виджеты на главный экран и погодные оповещения, с полностью настраиваемыми источниками данных.*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

[English](./README.md) | [简体中文](./README_zh-Hans.md) | [繁體中文](./README_zh-Hant.md) | [日本語](./README_ja.md) | [한국어](./README_ko.md) | [Español](./README_es.md) | **Русский**

> Переводы покрывают те же 7 языков, что и само приложение.

---

## Скриншоты

<div align="center">
<table>
<tr>
<td><picture><source media="(prefers-color-scheme: dark)" srcset="./docs/images/home-dark.jpg"><img src="./docs/images/home-light.jpg" width="210" alt="Home"></picture></td>
<td><img src="./docs/images/settings-light.jpg" width="210" alt="Settings"></td>
<td><img src="./docs/images/widgets.jpg" width="210" alt="Widgets"></td>
</tr>
</table>
</div>

## Возможности

| Возможность | Подробности |
| --- | --- |
| **Актуальные прогнозы**<br>текущие условия, прогнозы на 24 часа и 7 дней от MET Norway (по умолчанию полный формат, доступен компактный), со всеми полями, которые возвращает эндпоинт. | **Виджеты на главном экране**<br>три виджета Glance: текущая погода, почасовой прогноз и восход/закат, в семантических цветах погоды или теме приложения, любого размера. |
| **Погодные оповещения**<br>анализ прогноза прямо на устройстве предупреждает перед сильным дождём, ливнем, грозой, снегопадом или туманом: всплывающий баннер и чип в статус-баре с обратным отсчётом. | **Карта осадков**<br>спутниковые тайлы со слоем прогнозируемых осадков, ползунок времени и легенда. |
| **Темы Material 3 Expressive**<br>динамический цвет HCT от готовых семян или вашего HEX, четыре стиля палитры (Мягкий, Точный, Экспрессивный, Яркий), метаморфозы форм и пружинная анимация по всему интерфейсу, светлая/тёмная/чисто-чёрная темы. | **Обновление с учётом батареи**<br>определяет ограничение фоновой работы и напоминает разрешить неограниченный режим; виджеты обновляются в фоне (каждые 15 минут по умолчанию, настраивается). |
| **ИИ-консультант**<br>погодный помощник в формате чата с вашим ключом провайдера (Gemini, OpenAI, Anthropic, DeepSeek, GLM, Qwen, OpenRouter и др.), ключ хранится только на устройстве. | **Свои источники данных**<br>заменяйте эндпоинты погоды, геокодинга и тайлов карты (включая User-Agent и ключ) или выбирайте пресеты. |
| **Экспорт карточки**<br>вертикальная карточка Material 3 Expressive с мозаикой карты, метриками и QR-кодом в одно касание. | **Обновления в приложении**<br>проверка GitHub Releases в разделе «О приложении», без внешних сервисов. |
| **7 языков**<br>English, 简体中文, 繁體中文, 日本語, 한국어, Español, Русский. | |

## Загрузка

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

Установите APK под архитектуру вашего устройства (для большинства — arm64-v8a). В каждой версии публикуются сборки arm64-v8a, armeabi-v7a, x86 и x86_64.

Хотите сначала попробовать в браузере? Официальная **[веб-версия](https://flameproject.app/weather)** — полная и без установки.

## Сборка из Исходников

Требования: Android Studio (свежая версия), JDK 17, Android SDK 37.

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Подписанная сборка: скопируйте keystore.properties.example в keystore.properties и укажите свой ключ (оба в .gitignore, не коммитьте). Без этого release APK не подписан.

**Минимальная поддерживаемая версия:** Android 8.0 (API 26)

**Стек:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## Источники Данных по Умолчанию

| Назначение | Провайдер |
| --- | --- |
| Погода | MET Norway — `api.met.no` |
| Геокодинг | Open-Meteo → Nominatim → Photon (цепочка резервов) |
| Обратный геокодинг | BigDataCloud |
| Тайлы карты | Google спутник · OSM · Gaode · CartoDB |

Всё вышеперечисленное можно заменить своими эндпоинтами в настройках приложения.

## Конфиденциальность

Flame Weather использует ваше местоположение только для получения погоды по нему и не сохраняет его. Запросы погоды идут только к выбранному вами источнику данных; запросы к ИИ — только к настроенному провайдеру. Оповещения вычисляются на устройстве по данным прогноза. Никакой аналитики, трекинга и рекламы.

## Лицензия

Лицензия [Apache License 2.0](./LICENSE).
