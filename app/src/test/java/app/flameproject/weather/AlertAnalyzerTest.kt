package app.flameproject.weather

import app.flameproject.weather.domain.alert.AlertAnalyzer
import app.flameproject.weather.domain.model.AlertType
import app.flameproject.weather.domain.model.HourlyForecast
import app.flameproject.weather.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class AlertAnalyzerTest {

    private val now: Instant = Instant.parse("2026-12-09T08:00:00Z")

    private fun hour(
        hoursFromNow: Long,
        precip: Double? = 0.0,
        condition: WeatherCondition = WeatherCondition.CLOUDY,
        probability: Double? = null,
        thunderProbability: Double? = null,
        gust: Double? = null,
        fog: Double? = null
    ) = HourlyForecast(
        time = now.plusSeconds(hoursFromNow * 3600),
        temperature = 10.0,
        precipitation = precip,
        symbolCode = null,
        condition = condition,
        precipitationProbability = probability,
        thunderProbability = thunderProbability,
        windGustSpeed = gust,
        fogAreaFraction = fog
    )

    private fun dryHours(count: Int = 12) = (0 until count).map { hour(it.toLong()) }

    @Test
    fun dryForecast_producesNoAlerts() {
        assertTrue(AlertAnalyzer.analyze(dryHours(), now).isEmpty())
    }

    @Test
    fun rainApproach_triggersWithinThreeHours() {
        val hours = dryHours().toMutableList()
        hours[1] = hour(1, precip = 0.8, condition = WeatherCondition.RAIN, probability = 70.0)
        val alerts = AlertAnalyzer.analyze(hours, now)
        val approach = alerts.single { it.type == AlertType.RAIN_APPROACH }
        assertEquals(1, approach.severity)
        assertEquals(60, approach.minutesUntil)
    }

    @Test
    fun rainApproach_skipsLowProbabilityLightRain() {
        val hours = dryHours().toMutableList()
        hours[0] = hour(0, precip = 0.6, condition = WeatherCondition.RAIN, probability = 10.0)
        assertTrue(AlertAnalyzer.analyze(hours, now).none { it.type == AlertType.RAIN_APPROACH })
    }

    @Test
    fun heavyRain_andDeluge_thresholds() {
        val heavy = dryHours().toMutableList()
        heavy[2] = hour(2, precip = 8.0, condition = WeatherCondition.RAIN)
        val heavyAlerts = AlertAnalyzer.analyze(heavy, now)
        assertTrue(heavyAlerts.any { it.type == AlertType.HEAVY_RAIN && it.severity == 2 })

        val deluge = dryHours().toMutableList()
        deluge[3] = hour(3, precip = 16.0, condition = WeatherCondition.RAIN)
        val delugeAlerts = AlertAnalyzer.analyze(deluge, now)
        assertTrue(delugeAlerts.any { it.type == AlertType.DELUGE && it.severity == 3 })
    }

    @Test
    fun snowWindow_relabelsHeavyRainAsHeavySnow() {
        val hours = dryHours().toMutableList()
        hours[1] = hour(1, precip = 9.0, condition = WeatherCondition.SNOW)
        val alerts = AlertAnalyzer.analyze(hours, now)
        assertTrue(alerts.any { it.type == AlertType.HEAVY_SNOW })
        assertTrue(alerts.none { it.type == AlertType.HEAVY_RAIN })
    }

    @Test
    fun thunderstorm_gustEscalatesSeverity() {
        val calm = dryHours().toMutableList()
        calm[2] = hour(2, precip = 3.0, condition = WeatherCondition.THUNDERSTORM, gust = 10.0)
        val stormy = dryHours().toMutableList()
        stormy[2] = hour(2, precip = 3.0, condition = WeatherCondition.THUNDERSTORM, gust = 19.0)
        assertEquals(2, AlertAnalyzer.analyze(calm, now).single { it.type == AlertType.THUNDERSTORM }.severity)
        assertEquals(3, AlertAnalyzer.analyze(stormy, now).single { it.type == AlertType.THUNDERSTORM }.severity)
    }

    @Test
    fun fog_tiersFromAreaFraction() {
        val light = dryHours().toMutableList()
        light[1] = hour(1, fog = 55.0)
        val dense = dryHours().toMutableList()
        dense[1] = hour(1, fog = 85.0)
        assertEquals(1, AlertAnalyzer.analyze(light, now).single { it.type == AlertType.FOG }.severity)
        assertEquals(2, AlertAnalyzer.analyze(dense, now).single { it.type == AlertType.FOG }.severity)
    }

    @Test
    fun eventsBeyondSixHours_areIgnored() {
        val hours = dryHours(14).toMutableList()
        hours[10] = hour(10, precip = 20.0, condition = WeatherCondition.RAIN)
        assertTrue(AlertAnalyzer.analyze(hours, now).none { it.severity >= 2 })
    }
}
