package app.flameproject.weather.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import app.flameproject.weather.R
import app.flameproject.weather.data.local.DarkModePreference
import app.flameproject.weather.data.local.PaletteSeed
import app.flameproject.weather.data.local.TemperatureUnit
import app.flameproject.weather.data.local.UserPreferences
import app.flameproject.weather.data.local.UserPreferencesRepository
import app.flameproject.weather.data.local.WidgetColorMode
import app.flameproject.weather.data.local.WidgetHourEntry
import app.flameproject.weather.data.local.WidgetSnapshot
import app.flameproject.weather.data.local.WidgetSnapshotStore
import app.flameproject.weather.domain.model.WeatherCondition
import app.flameproject.weather.ui.theme.generateColorScheme
import app.flameproject.weather.ui.theme.resolveColorSeed
import java.time.Instant
import java.time.ZoneId
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

data class WidgetTileColors(
    val main: Color,
    val onMain: Color,
    val precip: Color,
    val onPrecip: Color,
    val range: Color,
    val onRange: Color,
    val neutral: Color,
    val onNeutral: Color,
    val onNeutralVariant: Color
)

fun widgetTileColors(mode: WidgetColorMode, scheme: ColorScheme, isDark: Boolean): WidgetTileColors {
    val neutral = WidgetTileColors(
        main = Color.Unspecified,
        onMain = Color.Unspecified,
        precip = Color.Unspecified,
        onPrecip = Color.Unspecified,
        range = Color.Unspecified,
        onRange = Color.Unspecified,
        neutral = scheme.surfaceContainer,
        onNeutral = scheme.onSurface,
        onNeutralVariant = scheme.onSurfaceVariant
    )
    return if (mode == WidgetColorMode.WEATHER) {
        neutral.copy(
            main = Color(0xFF21377F),
            onMain = Color(0xFFFFFFFF),
            precip = Color(0xFFF2CF7E),
            onPrecip = Color(0xFF4A3600),
            range = Color(0xFF5B7235),
            onRange = Color(0xFFF2F7E4)
        )
    } else if (isDark) {
        neutral.copy(
            main = scheme.primaryContainer,
            onMain = scheme.onPrimaryContainer,
            precip = scheme.tertiaryContainer,
            onPrecip = scheme.onTertiaryContainer,
            range = scheme.secondaryContainer,
            onRange = scheme.onSecondaryContainer
        )
    } else {
        neutral.copy(
            main = scheme.primary,
            onMain = scheme.onPrimary,
            precip = scheme.tertiaryContainer,
            onPrecip = scheme.onTertiaryContainer,
            range = scheme.secondaryContainer,
            onRange = scheme.onSecondaryContainer
        )
    }
}

fun widgetIsDark(context: Context, preferences: UserPreferences): Boolean = when (preferences.darkMode) {
    DarkModePreference.LIGHT -> false
    DarkModePreference.DARK -> true
    DarkModePreference.SYSTEM ->
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
}

fun widgetColorScheme(context: Context, preferences: UserPreferences): ColorScheme {
    val isDark = widgetIsDark(context, preferences)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && preferences.paletteSeed == PaletteSeed.DYNAMIC) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        generateColorScheme(
            resolveColorSeed(preferences.paletteSeed, preferences.customColorHex),
            isDark,
            preferences.paletteStyle
        )
    }
}

fun formatTemp(celsius: Double?, unit: TemperatureUnit): String {
    if (celsius == null) return "--"
    val value = if (unit == TemperatureUnit.FAHRENHEIT) celsius * 9 / 5 + 32 else celsius
    return value.roundToInt().toString()
}

fun formatPrecipitation(mm: Double?): String {
    val value = mm ?: 0.0
    return if (value < 10) String.format(Locale.US, "%.1f mm", value) else "${value.roundToInt()} mm"
}

// Bounded reads keep preview generation from hanging on a slow store.
suspend fun loadWidgetPreferences(context: Context): UserPreferences =
    withTimeoutOrNull(2000) {
        UserPreferencesRepository(context).userPreferencesFlow.first()
    } ?: UserPreferences()

suspend fun loadWidgetSnapshot(context: Context, preview: Boolean): WidgetSnapshot? {
    val stored = withTimeoutOrNull(2000) {
        WidgetSnapshotStore(context).latest()
    }
    return if (preview) previewSnapshot(context, stored) else stored
}

// A live session only recomposes when it observes these flows itself;
// data loaded before provideContent goes stale until the session restarts.
@Composable
fun liveWidgetData(
    preferencesFlow: Flow<UserPreferences>,
    initialPreferences: UserPreferences,
    snapshotFlow: Flow<WidgetSnapshot?>,
    initialSnapshot: WidgetSnapshot?,
    preview: Boolean
): Pair<UserPreferences, WidgetSnapshot?> {
    if (preview) return initialPreferences to initialSnapshot
    val preferences by preferencesFlow.collectAsState(initialPreferences)
    val snapshot by snapshotFlow.collectAsState(initialSnapshot)
    return preferences to snapshot
}

fun widgetZone(snapshot: WidgetSnapshot): ZoneId =
    snapshot.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()

// Preview renders must stay complete before any real snapshot exists.
fun previewSnapshot(context: Context, snapshot: WidgetSnapshot?): WidgetSnapshot {
    if (snapshot != null) return snapshot
    val zone = ZoneId.systemDefault()
    val start = Instant.now().truncatedTo(ChronoUnit.HOURS).plus(1, ChronoUnit.HOURS)
    val conditions = listOf(
        WeatherCondition.PARTLY_CLOUDY_DAY,
        WeatherCondition.RAIN,
        WeatherCondition.CLOUDY,
        WeatherCondition.CLEAR_DAY
    )
    return WidgetSnapshot(
        placeName = context.getString(R.string.widget_preview_place),
        timezone = zone.id,
        latitude = 39.9042,
        longitude = 116.4074,
        updatedAtMillis = System.currentTimeMillis(),
        temperature = 24.0,
        feelsLikeTemperature = 25.0,
        currentPrecipitation = 0.4,
        condition = WeatherCondition.PARTLY_CLOUDY_DAY.name,
        tempMax = 28.0,
        tempMin = 19.0,
        hourly = (0 until 8).map { index ->
            WidgetHourEntry(
                epochMillis = start.plus(index.toLong(), ChronoUnit.HOURS).toEpochMilli(),
                temperature = 24.0 + ((index * 7) % 5 - 2),
                precipitation = if (index == 2) 0.8 else 0.0,
                condition = conditions[index % conditions.size].name
            )
        }
    )
}
