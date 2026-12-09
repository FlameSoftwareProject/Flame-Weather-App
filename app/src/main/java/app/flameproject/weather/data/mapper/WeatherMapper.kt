package app.flameproject.weather.data.mapper

import app.flameproject.weather.data.remote.dto.MetTimeseriesItemDto
import app.flameproject.weather.data.remote.dto.MetWeatherResponseDto
import app.flameproject.weather.domain.model.CurrentWeather
import app.flameproject.weather.domain.model.DailyForecast
import app.flameproject.weather.domain.model.HourlyForecast
import app.flameproject.weather.domain.model.WeatherCondition
import app.flameproject.weather.domain.model.WeatherData
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.exp

/**
 * Returns null until temperature and humidity are known; wind defaults to calm.
 */
fun apparentTemperature(temperature: Double?, humidity: Double?, windSpeed: Double?): Double? {
    if (temperature == null || humidity == null) return null
    val vapourPressure = (humidity / 100.0) * 6.105 * exp(17.27 * temperature / (237.7 + temperature))
    return temperature + 0.33 * vapourPressure - 0.70 * (windSpeed ?: 0.0) - 4.0
}

/**
 * Transforms raw MET Norway timeseries payloads into domain-level weather structures.
 */
object WeatherMapper {

    private data class ParsedEntry(
        val time: Instant,
        val temp: Double?,
        val humidity: Double?,
        val wind: Double?,
        val pressure: Double?,
        val precip: Double?,
        val symbol: String?,
        val apparent: Double? = null,
        val dewPoint: Double? = null,
        val windDirection: Double? = null,
        val cloudFraction: Double? = null,
        val cloudLow: Double? = null,
        val cloudMedium: Double? = null,
        val cloudHigh: Double? = null,
        val fogFraction: Double? = null,
        val uvInstant: Double? = null,
        val precipProbability: Double? = null,
        val thunderProbability: Double? = null,
        val gustSpeed: Double? = null,
        val uvPeriod: Double? = null,
        val precipMax: Double? = null,
        val precipMin: Double? = null,
        val tempMax6: Double? = null,
        val tempMin6: Double? = null
    )

    fun mapToWeatherData(dto: MetWeatherResponseDto, targetZoneId: ZoneId): WeatherData {
        val rawSeries = dto.properties?.timeseries ?: emptyList()
        if (rawSeries.isEmpty()) {
            throw IllegalArgumentException("Empty weather timeseries received from provider")
        }

        val parsedEntries = rawSeries.mapNotNull { parseTimeseriesItem(it) }
        val currentEntry = parsedEntries.first()

        val current = CurrentWeather(
            time = currentEntry.time,
            temperature = currentEntry.temp,
            humidity = currentEntry.humidity,
            windSpeed = currentEntry.wind,
            pressure = currentEntry.pressure,
            precipitation = currentEntry.precip,
            symbolCode = currentEntry.symbol,
            condition = WeatherCondition.fromSymbolCode(currentEntry.symbol),
            apparentTemperature = currentEntry.apparent
                ?: apparentTemperature(currentEntry.temp, currentEntry.humidity, currentEntry.wind),
            dewPointTemperature = currentEntry.dewPoint,
            windFromDirection = currentEntry.windDirection,
            cloudAreaFraction = currentEntry.cloudFraction,
            cloudAreaFractionLow = currentEntry.cloudLow,
            cloudAreaFractionMedium = currentEntry.cloudMedium,
            cloudAreaFractionHigh = currentEntry.cloudHigh,
            fogAreaFraction = currentEntry.fogFraction,
            ultravioletIndexClearSky = currentEntry.uvInstant,
            precipitationProbability = currentEntry.precipProbability
        )

        val hourlyCutoff = Instant.now().minusSeconds(1800)
        val hourly = parsedEntries
            .filter { it.time.isAfter(hourlyCutoff) }
            .take(24)
            .map {
                HourlyForecast(
                    time = it.time,
                    temperature = it.temp,
                    precipitation = it.precip,
                    symbolCode = it.symbol,
                    condition = WeatherCondition.fromSymbolCode(it.symbol),
                    dewPointTemperature = it.dewPoint,
                    cloudAreaFraction = it.cloudFraction,
                    fogAreaFraction = it.fogFraction,
                    ultravioletIndexClearSky = it.uvPeriod ?: it.uvInstant,
                    precipitationProbability = it.precipProbability,
                    thunderProbability = it.thunderProbability,
                    windGustSpeed = it.gustSpeed,
                    precipitationAmountMax = it.precipMax,
                    precipitationAmountMin = it.precipMin
                )
            }

        val dailyGroups = parsedEntries.groupBy {
            ZonedDateTime.ofInstant(it.time, targetZoneId).toLocalDate()
        }

        val daily = dailyGroups.entries.take(7).map { (date, entries) ->
            val validTemps = entries.mapNotNull { it.temp }
            val windowMaxima = entries.mapNotNull { it.tempMax6 }
            val windowMinima = entries.mapNotNull { it.tempMin6 }
            val totalPrecip = entries.mapNotNull { it.precip }.takeIf { it.isNotEmpty() }?.sum()

            val middayEntry = entries.find {
                val hour = ZonedDateTime.ofInstant(it.time, targetZoneId).hour
                hour in 11..14
            } ?: entries[entries.size / 2]

            DailyForecast(
                date = date,
                tempMax = (validTemps + windowMaxima).maxOrNull(),
                tempMin = (validTemps + windowMinima).minOrNull(),
                precipitationTotal = totalPrecip,
                symbolCode = middayEntry.symbol,
                condition = WeatherCondition.fromSymbolCode(middayEntry.symbol)
            )
        }

        return WeatherData(
            current = current,
            hourly = hourly,
            daily = daily
        )
    }

    private fun parseTimeseriesItem(item: MetTimeseriesItemDto): ParsedEntry? {
        val time = runCatching { Instant.parse(item.time) }.getOrNull() ?: return null
        val instant = item.data?.instant?.details
        val next1 = item.data?.next1Hours
        val next6 = item.data?.next6Hours
        val next12 = item.data?.next12Hours

        val precip = next1?.details?.precipitationAmount
            ?: next6?.details?.precipitationAmount

        val symbol = next1?.summary?.symbolCode
            ?: next6?.summary?.symbolCode
            ?: next12?.summary?.symbolCode

        return ParsedEntry(
            time = time,
            temp = instant?.airTemperature,
            humidity = instant?.relativeHumidity,
            wind = instant?.windSpeed,
            pressure = instant?.airPressureAtSeaLevel,
            precip = precip,
            symbol = symbol,
            apparent = instant?.apparentAirTemperature,
            dewPoint = instant?.dewPointTemperature,
            windDirection = instant?.windFromDirection,
            cloudFraction = instant?.cloudAreaFraction,
            cloudLow = instant?.cloudAreaFractionLow,
            cloudMedium = instant?.cloudAreaFractionMedium,
            cloudHigh = instant?.cloudAreaFractionHigh,
            fogFraction = instant?.fogAreaFraction,
            uvInstant = instant?.ultravioletIndexClearSky,
            precipProbability = next1?.details?.probabilityOfPrecipitation,
            thunderProbability = next1?.details?.probabilityOfThunder,
            gustSpeed = next1?.details?.windSpeedOfGust,
            uvPeriod = next1?.details?.ultravioletIndexClearSky,
            precipMax = next1?.details?.precipitationAmountMax,
            precipMin = next1?.details?.precipitationAmountMin,
            tempMax6 = next6?.details?.airTemperatureMax,
            tempMin6 = next6?.details?.airTemperatureMin
        )
    }
}