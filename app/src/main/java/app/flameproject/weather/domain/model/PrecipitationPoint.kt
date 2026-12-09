package app.flameproject.weather.domain.model

const val PRECIP_GRID_RADIUS_KM = 8.0
const val PRECIP_GRID_HOURS = 6

/**
 * Hourly precipitation forecast sampled at one map coordinate.
 */
data class PrecipitationPoint(
    val latitude: Double,
    val longitude: Double,
    val hourlyMm: List<Double?>
)
