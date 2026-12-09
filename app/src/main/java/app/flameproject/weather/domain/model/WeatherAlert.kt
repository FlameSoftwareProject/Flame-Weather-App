package app.flameproject.weather.domain.model

import java.time.Instant

enum class AlertType {
    RAIN_APPROACH,
    HEAVY_RAIN,
    DELUGE,
    HEAVY_SNOW,
    THUNDERSTORM,
    FOG
}

data class WeatherAlert(
    val type: AlertType,
    val severity: Int,
    val start: Instant,
    val peakMmPerHour: Double? = null,
    val fogPercent: Double? = null,
    val gustSpeed: Double? = null,
    val minutesUntil: Int = 0
) {
    val dedupeKey: String
        get() = "$type|$severity|${start.epochSecond / 3600}"
}
