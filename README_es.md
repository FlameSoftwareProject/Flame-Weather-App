<div align="center">

<img src="./docs/images/banner.png" width="100%" alt="Flame Weather">

</div>

<h1 align="center">Flame Weather</h1>

<div align="center">

*Una aplicación meteorológica Android de código abierto construida con Material 3 Expressive: color dinámico, animaciones de metamorfosis de formas, widgets de pantalla de inicio y alertas meteorológicas, con fuentes de datos totalmente personalizables.*

</div>


<div align="center">

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android_8.0%2B-green)
![Language](https://img.shields.io/badge/Language-Kotlin-orange)

</div>

[English](./README.md) | [简体中文](./README_zh-Hans.md) | [繁體中文](./README_zh-Hant.md) | [日本語](./README_ja.md) | [한국어](./README_ko.md) | **Español** | [Русский](./README_ru.md)

> Las traducciones cubren los mismos 7 idiomas que la aplicación.

---

## Capturas

<div align="center">
<table>
<tr>
<td><picture><source media="(prefers-color-scheme: dark)" srcset="./docs/images/home-dark.jpg"><img src="./docs/images/home-light.jpg" width="210" alt="Home"></picture></td>
<td><img src="./docs/images/settings-light.jpg" width="210" alt="Settings"></td>
<td><img src="./docs/images/widgets.jpg" width="210" alt="Widgets"></td>
</tr>
</table>
</div>

## Funciones

| Función | Detalles |
| --- | --- |
| **Pronósticos en vivo**<br>condiciones actuales y previsiones de 24 horas y 7 días desde MET Norway (formato completo por defecto, compacto disponible), con todos los campos que devuelve el endpoint. | **Widgets de pantalla de inicio**<br>tres widgets Glance de clima actual, pronóstico por horas y salida/puesta del sol, con colores semánticos del clima o el tema de la app, redimensionables. |
| **Alertas meteorológicas**<br>análisis en el dispositivo de los umbrales del pronóstico que avisa antes de lluvias intensas o torrenciales, tormentas, nevadas fuertes o niebla densa, con pancarta emergente y chip de cuenta regresiva en la barra de estado. | **Mapa de radar de precipitación**<br>teselas satelitales con capa de precipitación pronosticada, deslizador de hora y leyenda. |
| **Temas Material 3 Expressive**<br>color dinámico HCT desde semillas preseleccionadas o tu propio hexadecimal, cuatro estilos de paleta (Suave, Fiel, Expresivo, Vívido), metamorfosis de formas y movimiento de resorte en toda la app, modos claro/oscuro/AMOLED negro. | **Actualización consciente de la batería**<br>detecta si el sistema restringe el segundo plano y te recuerda permitir el uso ilimitado; los widgets se refrescan en segundo plano (15 minutos por defecto, configurable). |
| **Asesor de IA**<br>consultor meteorológico en forma de chat con tu propia clave de proveedor (Gemini, OpenAI, Anthropic, DeepSeek, GLM, Qwen, OpenRouter…), guardada solo en tu dispositivo. | **Fuentes de datos personalizadas**<br>sustituye los endpoints de clima, geocodificación y teselas del mapa (incluidos User-Agent y clave), o elige un preajuste. |
| **Exportar captura**<br>tarjeta vertical Material 3 Expressive con mosaico del mapa, métricas y código QR, generada con un toque. | **Actualizaciones en la app**<br>consulta GitHub Releases desde Acerca de, sin servicios externos. |
| **7 idiomas**<br>English, 简体中文, 繁體中文, 日本語, 한국어, Español, Русский. | |

## Descargar

[<img src="./assets/badges/get-it-on-github.svg" alt="Get it on GitHub Release" width="200">](https://github.com/FlameSoftwareProject/Flame-Weather-App/releases)

Instala el APK según la arquitectura de tu dispositivo (arm64-v8a en la mayoría). Cada versión publica arm64-v8a, armeabi-v7a, x86 y x86_64.

¿Prefieres probarlo en el navegador? La **[versión web oficial](https://flameproject.app/weather)** es completa y no requiere instalación.

## Compilar desde el Código Fuente

Requisitos: Android Studio (versión reciente), JDK 17 y Android SDK 37.

```bash
git clone https://github.com/FlameSoftwareProject/Flame-Weather-App.git
cd Flame-Weather-App
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Compilación firmada: copia keystore.properties.example a keystore.properties e indica tu propio almacén de claves (ambos están en .gitignore, no los subas). Sin ello, el APK de release va sin firmar.

**Versión mínima compatible:** Android 8.0 (API 26)

**Stack técnico:** Kotlin · Jetpack Compose (Material 3 Expressive) · Glance widgets · WorkManager · OkHttp · Retrofit · DataStore · Coil · ZXing · Material color utilities (Google HCT)

## Fuentes de Datos por Defecto

| Propósito | Proveedor |
| --- | --- |
| Clima | MET Norway — `api.met.no` |
| Geocodificación | Open-Meteo → Nominatim → Photon (cadena de respaldo) |
| Geocodificación inversa | BigDataCloud |
| Teselas del mapa | Google satélite · OSM · Gaode · CartoDB |

Todo lo anterior puede sustituirse por tus propios endpoints en los ajustes de la app.

## Privacidad

Flame Weather solo usa tu ubicación para obtener el clima de donde estás y no la conserva. Las consultas meteorológicas solo van al origen de datos que elijas; las solicitudes de IA solo van al proveedor que configures. Las alertas se calculan en el dispositivo a partir de los datos de pronóstico. Sin analítica, sin rastreo, sin anuncios.

## Licencia

Licenciado bajo la [Apache License 2.0](./LICENSE).
