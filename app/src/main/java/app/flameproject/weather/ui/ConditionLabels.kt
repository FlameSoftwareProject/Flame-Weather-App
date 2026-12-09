package app.flameproject.weather.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import app.flameproject.weather.R
import app.flameproject.weather.domain.model.WeatherCondition

@StringRes
fun WeatherCondition.conditionLabelRes(): Int = when (this) {
    WeatherCondition.CLEAR_DAY -> R.string.wx_clear_day
    WeatherCondition.CLEAR_NIGHT -> R.string.wx_clear_night
    WeatherCondition.PARTLY_CLOUDY_DAY -> R.string.wx_partly_day
    WeatherCondition.PARTLY_CLOUDY_NIGHT -> R.string.wx_partly_night
    WeatherCondition.CLOUDY -> R.string.wx_cloudy
    WeatherCondition.RAIN -> R.string.wx_rain
    WeatherCondition.THUNDERSTORM -> R.string.wx_thunder
    WeatherCondition.SNOW -> R.string.wx_snow
    WeatherCondition.SLEET -> R.string.wx_sleet
    WeatherCondition.HAIL -> R.string.wx_hail
    WeatherCondition.FOG -> R.string.wx_fog
}

@DrawableRes
fun WeatherCondition.iconRes(): Int = when (this) {
    WeatherCondition.CLEAR_DAY -> R.drawable.weather_clear_day
    WeatherCondition.CLEAR_NIGHT -> R.drawable.weather_clear_night
    WeatherCondition.PARTLY_CLOUDY_DAY -> R.drawable.weather_partly_day
    WeatherCondition.PARTLY_CLOUDY_NIGHT -> R.drawable.weather_partly_night
    WeatherCondition.CLOUDY -> R.drawable.weather_cloudy
    WeatherCondition.RAIN -> R.drawable.weather_rain
    WeatherCondition.THUNDERSTORM -> R.drawable.weather_thunder
    WeatherCondition.SNOW -> R.drawable.weather_snow
    WeatherCondition.SLEET -> R.drawable.weather_sleet
    WeatherCondition.HAIL -> R.drawable.weather_hail
    WeatherCondition.FOG -> R.drawable.weather_fog
}
