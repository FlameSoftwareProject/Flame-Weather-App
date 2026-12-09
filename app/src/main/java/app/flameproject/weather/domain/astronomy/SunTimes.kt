package app.flameproject.weather.domain.astronomy

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Sunrise and sunset instants for one date; either value is null during polar day or night.
 */
data class SunTimes(
    val sunrise: Instant?,
    val sunset: Instant?
)

/**
 * Computes sunrise and sunset with the NOAA solar position approximation.
 */
fun sunTimes(date: LocalDate, latitude: Double, longitude: Double): SunTimes {
    val dayOfYear = date.dayOfYear
    val gamma = 2.0 * Math.PI / 365.0 * (dayOfYear - 1)

    val equationOfTime = 229.18 * (
        0.000075 +
            0.001868 * cos(gamma) -
            0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) -
            0.040849 * sin(2 * gamma)
        )

    val declination = 0.006918 -
        0.399912 * cos(gamma) +
        0.070257 * sin(gamma) -
        0.006758 * cos(2 * gamma) +
        0.000907 * sin(2 * gamma) -
        0.002697 * cos(3 * gamma) +
        0.00148 * sin(3 * gamma)

    val latRad = Math.toRadians(latitude)
    val zenithRad = Math.toRadians(90.833)
    val cosHourAngle = cos(zenithRad) / (cos(latRad) * cos(declination)) -
        tan(latRad) * tan(declination)

    if (cosHourAngle < -1.0 || cosHourAngle > 1.0) return SunTimes(sunrise = null, sunset = null)

    val hourAngle = Math.toDegrees(acos(cosHourAngle))
    val sunriseMinutes = 720.0 - 4.0 * (longitude + hourAngle) - equationOfTime
    val sunsetMinutes = 720.0 - 4.0 * (longitude - hourAngle) - equationOfTime

    val midnightUtc = date.atStartOfDay(ZoneOffset.UTC)
    return SunTimes(
        sunrise = midnightUtc.plusSeconds((sunriseMinutes * 60).toLong()).toInstant(),
        sunset = midnightUtc.plusSeconds((sunsetMinutes * 60).toLong()).toInstant()
    )
}
