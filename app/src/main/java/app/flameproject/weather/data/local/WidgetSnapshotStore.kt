package app.flameproject.weather.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.flameproject.weather.data.mapper.apparentTemperature
import app.flameproject.weather.domain.model.CurrentWeather
import app.flameproject.weather.domain.model.DailyForecast
import app.flameproject.weather.domain.model.HourlyForecast
import app.flameproject.weather.domain.model.Place
import app.flameproject.weather.domain.model.WeatherCondition
import app.flameproject.weather.domain.model.WeatherData
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.widgetDataStore: DataStore<Preferences> by preferencesDataStore(name = "widget_snapshot")

@Serializable
data class WidgetHourEntry(
    val epochMillis: Long,
    val temperature: Double? = null,
    val precipitation: Double? = null,
    val precipitationProbability: Double? = null,
    val condition: String
)

@Serializable
data class WidgetSnapshot(
    val placeName: String,
    val country: String? = null,
    val timezone: String? = null,
    val latitude: Double,
    val longitude: Double,
    val isCurrentLocation: Boolean = false,
    val updatedAtMillis: Long,
    val temperature: Double? = null,
    val feelsLikeTemperature: Double? = null,
    val currentPrecipitation: Double? = null,
    val currentPrecipitationProbability: Double? = null,
    val dewPointTemperature: Double? = null,
    val cloudAreaFraction: Double? = null,
    val ultravioletIndexClearSky: Double? = null,
    val humidity: Double? = null,
    val windSpeed: Double? = null,
    val pressure: Double? = null,
    val condition: String,
    val tempMax: Double? = null,
    val tempMin: Double? = null,
    val hourly: List<WidgetHourEntry> = emptyList()
) {
    fun toPlace(): Place = Place(
        name = placeName,
        country = country,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        isCurrentLocation = isCurrentLocation
    )
}

class WidgetSnapshotStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    val snapshotFlow = context.widgetDataStore.data.map { preferences ->
        preferences[KEY]?.let { raw ->
            runCatching { json.decodeFromString<WidgetSnapshot>(raw) }.getOrNull()
        }
    }

    suspend fun latest(): WidgetSnapshot? {
        val raw = context.widgetDataStore.data.first()[KEY] ?: return null
        return runCatching { json.decodeFromString<WidgetSnapshot>(raw) }.getOrNull()
    }

    suspend fun save(snapshot: WidgetSnapshot) {
        context.widgetDataStore.edit {
            it[KEY] = json.encodeToString(WidgetSnapshot.serializer(), snapshot)
        }
    }

    companion object {
        private val KEY = stringPreferencesKey("widget_snapshot")
    }
}

// Offline seed: rebuild a displayable domain model from the last widget snapshot.
fun WidgetSnapshot.toWeatherData(): WeatherData {
    val zone = timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
    val parsedCondition = runCatching { WeatherCondition.valueOf(condition) }.getOrDefault(WeatherCondition.CLOUDY)
    return WeatherData(
        current = CurrentWeather(
            time = Instant.ofEpochMilli(updatedAtMillis),
            temperature = temperature,
            humidity = humidity,
            windSpeed = windSpeed,
            pressure = pressure,
            precipitation = currentPrecipitation,
            symbolCode = null,
            condition = parsedCondition,
            apparentTemperature = feelsLikeTemperature,
            dewPointTemperature = dewPointTemperature,
            cloudAreaFraction = cloudAreaFraction,
            ultravioletIndexClearSky = ultravioletIndexClearSky,
            precipitationProbability = currentPrecipitationProbability
        ),
        hourly = hourly.map { entry ->
            HourlyForecast(
                time = Instant.ofEpochMilli(entry.epochMillis),
                temperature = entry.temperature,
                precipitation = entry.precipitation,
                symbolCode = null,
                condition = runCatching { WeatherCondition.valueOf(entry.condition) }
                    .getOrDefault(WeatherCondition.CLOUDY),
                precipitationProbability = entry.precipitationProbability
            )
        },
        daily = if (tempMax != null || tempMin != null) {
            listOf(
                DailyForecast(
                    date = LocalDate.now(zone),
                    tempMax = tempMax,
                    tempMin = tempMin,
                    precipitationTotal = null,
                    symbolCode = null,
                    condition = parsedCondition
                )
            )
        } else {
            emptyList()
        },
        updatedAt = Instant.ofEpochMilli(updatedAtMillis)
    )
}

fun widgetSnapshot(place: Place, weather: WeatherData): WidgetSnapshot = WidgetSnapshot(
    placeName = place.displayName,
    country = place.country,
    timezone = place.timezone,
    latitude = place.latitude,
    longitude = place.longitude,
    isCurrentLocation = place.isCurrentLocation,
    updatedAtMillis = System.currentTimeMillis(),
    temperature = weather.current.temperature,
    feelsLikeTemperature = apparentTemperature(
        weather.current.temperature,
        weather.current.humidity,
        weather.current.windSpeed
    ),
    currentPrecipitation = weather.current.precipitation ?: weather.hourly.firstOrNull()?.precipitation,
    currentPrecipitationProbability = weather.current.precipitationProbability
        ?: weather.hourly.firstOrNull()?.precipitationProbability,
    dewPointTemperature = weather.current.dewPointTemperature,
    cloudAreaFraction = weather.current.cloudAreaFraction,
    ultravioletIndexClearSky = weather.current.ultravioletIndexClearSky
        ?: weather.hourly.firstOrNull()?.ultravioletIndexClearSky,
    humidity = weather.current.humidity,
    windSpeed = weather.current.windSpeed,
    pressure = weather.current.pressure,
    condition = weather.current.condition.name,
    tempMax = weather.daily.firstOrNull()?.tempMax,
    tempMin = weather.daily.firstOrNull()?.tempMin,
    hourly = weather.hourly.take(12).map { hour ->
        WidgetHourEntry(
            epochMillis = hour.time.toEpochMilli(),
            temperature = hour.temperature,
            precipitation = hour.precipitation,
            precipitationProbability = hour.precipitationProbability,
            condition = hour.condition.name
        )
    }
)
