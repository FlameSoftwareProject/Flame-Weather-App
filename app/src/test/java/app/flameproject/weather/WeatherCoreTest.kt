package app.flameproject.weather

import androidx.compose.ui.graphics.Color
import app.flameproject.weather.data.local.PaletteStyle
import app.flameproject.weather.data.local.WeatherFormat
import app.flameproject.weather.data.local.WidgetHourEntry
import app.flameproject.weather.data.local.WidgetSnapshot
import app.flameproject.weather.data.local.toWeatherData
import app.flameproject.weather.data.repository.applyWeatherFormat
import app.flameproject.weather.ui.theme.generateColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherCoreTest {

    @Test
    fun applyWeatherFormat_rewrites_segment_both_ways() {
        val complete = "https://api.met.no/weatherapi/locationforecast/2.0/complete"
        val compact = "https://api.met.no/weatherapi/locationforecast/2.0/compact"
        assertEquals(compact, applyWeatherFormat(complete, WeatherFormat.COMPACT))
        assertEquals(complete, applyWeatherFormat(compact, WeatherFormat.COMPLETE))
        assertEquals(complete, applyWeatherFormat(complete, WeatherFormat.COMPLETE))
        assertEquals(compact, applyWeatherFormat(compact, WeatherFormat.COMPACT))
    }

    @Test
    fun applyWeatherFormat_leaves_custom_url_without_segment_unchanged() {
        val custom = "https://example.test/weather?lat={lat}"
        assertEquals(custom, applyWeatherFormat(custom, WeatherFormat.COMPACT))
        assertEquals(custom, applyWeatherFormat(custom, WeatherFormat.COMPLETE))
    }

    private fun luminance(color: Color): Float =
        0.299f * color.red + 0.587f * color.green + 0.114f * color.blue

    @Test
    fun generateColorScheme_fixed_roles_follow_seed() {
        val scheme = generateColorScheme(Color(0xFF386A20), isDark = false, style = PaletteStyle.EXPRESSIVE)
        assertNotEquals(scheme.primary, scheme.primaryFixed)
        assertTrue(luminance(scheme.onPrimaryFixed) < luminance(scheme.primaryFixed))
        assertTrue(luminance(scheme.onSecondaryFixed) < luminance(scheme.secondaryFixed))
        assertTrue(luminance(scheme.onTertiaryFixed) < luminance(scheme.tertiaryFixed))
    }

    @Test
    fun generateColorScheme_styles_produce_distinct_schemes() {
        val seed = Color(0xFF386A20)
        val tonal = generateColorScheme(seed, isDark = false, style = PaletteStyle.TONAL_SPOT)
        val vibrant = generateColorScheme(seed, isDark = false, style = PaletteStyle.VIBRANT)
        assertNotEquals(tonal.tertiary, vibrant.tertiary)
    }

    @Test
    fun snapshotToWeatherData_maps_display_fields() {
        val snapshot = WidgetSnapshot(
            placeName = "Test City",
            latitude = 39.9,
            longitude = 116.4,
            updatedAtMillis = 1_700_000_000_000L,
            temperature = 21.5,
            feelsLikeTemperature = 20.0,
            currentPrecipitation = 0.4,
            currentPrecipitationProbability = 35.0,
            humidity = 55.0,
            windSpeed = 3.2,
            pressure = 1013.0,
            condition = "RAIN",
            tempMax = 25.0,
            tempMin = 15.0,
            hourly = listOf(
                WidgetHourEntry(
                    epochMillis = 1_700_000_000_000L,
                    temperature = 21.0,
                    precipitation = 0.2,
                    precipitationProbability = 30.0,
                    condition = "RAIN"
                )
            )
        )
        val data = snapshot.toWeatherData()
        assertEquals(21.5, data.current.temperature!!, 0.001)
        assertEquals(20.0, data.current.apparentTemperature!!, 0.001)
        assertEquals(0.4, data.current.precipitation!!, 0.001)
        assertEquals(1, data.hourly.size)
        assertEquals(0.2, data.hourly[0].precipitation!!, 0.001)
        assertEquals(1, data.daily.size)
        assertEquals(25.0, data.daily[0].tempMax!!, 0.001)
        assertEquals(15.0, data.daily[0].tempMin!!, 0.001)
    }
}
