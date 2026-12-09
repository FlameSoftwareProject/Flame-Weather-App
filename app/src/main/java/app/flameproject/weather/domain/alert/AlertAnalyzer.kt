package app.flameproject.weather.domain.alert

import app.flameproject.weather.domain.model.AlertType
import app.flameproject.weather.domain.model.HourlyForecast
import app.flameproject.weather.domain.model.WeatherAlert
import app.flameproject.weather.domain.model.WeatherCondition
import java.time.Duration
import java.time.Instant

/**
 * Pure threshold analysis over hourly forecasts.
 * Windows are 1h intensity plus 3h accumulation, matched to the alert tiers.
 */
object AlertAnalyzer {

    private val rainConditions = setOf(
        WeatherCondition.RAIN,
        WeatherCondition.THUNDERSTORM,
        WeatherCondition.HAIL,
        WeatherCondition.SNOW,
        WeatherCondition.SLEET
    )

    private val snowConditions = setOf(
        WeatherCondition.SNOW,
        WeatherCondition.SLEET
    )

    fun analyze(hourly: List<HourlyForecast>, now: Instant): List<WeatherAlert> {
        if (hourly.isEmpty()) return emptyList()
        val hours = hourly.sortedBy { it.time }
        val alerts = mutableListOf<WeatherAlert>()

        fun withinWindow(start: Instant, limitHours: Long): Boolean =
            !start.isBefore(now.minusSeconds(3600)) && start.isBefore(now.plusSeconds(limitHours * 3600))

        fun minutesUntil(start: Instant): Int =
            Duration.between(now, start).toMinutes().toInt().coerceAtLeast(0)

        // Rain approaching: first hour in the next 3h carrying measurable rain.
        val approach = hours.firstOrNull { hour ->
            withinWindow(hour.time, 3) &&
                (hour.precipitation ?: 0.0) >= 0.5 &&
                ((hour.precipitation ?: 0.0) >= 1.0 ||
                    hour.precipitationProbability == null ||
                    hour.precipitationProbability >= 30.0) &&
                (hour.condition in rainConditions || (hour.precipitation ?: 0.0) >= 1.0)
        }
        if (approach != null) {
            alerts += WeatherAlert(
                type = AlertType.RAIN_APPROACH,
                severity = 1,
                start = approach.time,
                peakMmPerHour = approach.precipitation,
                minutesUntil = minutesUntil(approach.time)
            )
        }

        // Heavy rain / deluge from 1h intensity or 3h accumulation.
        for (index in hours.indices) {
            val start = hours[index].time
            if (!withinWindow(start, 6)) continue
            val window = hours.subList(index, minOf(index + 3, hours.size))
            val peak = window.maxOfOrNull { it.precipitation ?: 0.0 } ?: 0.0
            val total3h = window.sumOf { it.precipitation ?: 0.0 }
            val isSnowWindow = window.any { it.condition in snowConditions }
            when {
                peak >= 15.0 || total3h >= 40.0 -> alerts += WeatherAlert(
                    type = if (isSnowWindow) AlertType.HEAVY_SNOW else AlertType.DELUGE,
                    severity = 3,
                    start = start,
                    peakMmPerHour = peak,
                    minutesUntil = minutesUntil(start)
                )
                peak >= 7.5 || total3h >= 20.0 -> alerts += WeatherAlert(
                    type = if (isSnowWindow) AlertType.HEAVY_SNOW else AlertType.HEAVY_RAIN,
                    severity = 2,
                    start = start,
                    peakMmPerHour = peak,
                    minutesUntil = minutesUntil(start)
                )
            }
        }

        // Thunderstorms: phenomenon or probability signal, gusts escalate.
        var lastThunderStart: Instant? = null
        for (hour in hours) {
            if (!withinWindow(hour.time, 6)) continue
            val thunderSignal = hour.condition == WeatherCondition.THUNDERSTORM ||
                hour.condition == WeatherCondition.HAIL ||
                (hour.thunderProbability ?: 0.0) >= 40.0
            if (!thunderSignal) continue
            val previous = lastThunderStart
            if (previous != null && Duration.between(previous, hour.time).toHours() <= 1) continue
            lastThunderStart = hour.time
            val gust = hour.windGustSpeed
            alerts += WeatherAlert(
                type = AlertType.THUNDERSTORM,
                severity = if ((gust ?: 0.0) >= 17.2) 3 else 2,
                start = hour.time,
                peakMmPerHour = hour.precipitation,
                gustSpeed = gust,
                minutesUntil = minutesUntil(hour.time)
            )
        }

        // Fog from complete-format area fraction over the next 3h.
        var lastFogStart: Instant? = null
        for (index in hours.indices) {
            val start = hours[index].time
            if (!withinWindow(start, 3)) continue
            val window = hours.subList(index, minOf(index + 3, hours.size))
            val fogPeak = window.maxOfOrNull { it.fogAreaFraction ?: 0.0 } ?: 0.0
            if (fogPeak < 50.0) continue
            val previous = lastFogStart
            if (previous != null && Duration.between(previous, start).toHours() <= 1) continue
            lastFogStart = start
            alerts += WeatherAlert(
                type = AlertType.FOG,
                severity = if (fogPeak >= 80.0) 2 else 1,
                start = start,
                fogPercent = fogPeak,
                minutesUntil = minutesUntil(start)
            )
        }

        return alerts
            .sortedWith(compareByDescending<WeatherAlert> { it.severity }.thenBy { it.start })
            .distinctBy { it.dedupeKey }
    }
}
