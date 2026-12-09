package app.flameproject.weather.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import app.flameproject.weather.MainActivity
import app.flameproject.weather.R
import app.flameproject.weather.data.local.TemperatureUnit
import app.flameproject.weather.data.local.UserPreferencesRepository
import app.flameproject.weather.data.local.WidgetHourEntry
import app.flameproject.weather.data.local.WidgetSnapshot
import app.flameproject.weather.data.local.WidgetSnapshotStore
import app.flameproject.weather.domain.model.WeatherCondition
import app.flameproject.weather.ui.conditionLabelRes
import app.flameproject.weather.ui.iconRes
import app.flameproject.weather.ui.locale.localized
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

class CurrentWeatherWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(
        setOf(
            androidx.compose.ui.unit.DpSize(140.dp, 140.dp),
            androidx.compose.ui.unit.DpSize(280.dp, 200.dp),
            androidx.compose.ui.unit.DpSize(500.dp, 220.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) = render(context, preview = false)

    override suspend fun providePreview(context: Context, widgetCategory: Int) = render(context, preview = true)

    private suspend fun render(context: Context, preview: Boolean) {
        val preferences = loadWidgetPreferences(context)
        val snapshot = loadWidgetSnapshot(context, preview)
        val preferencesFlow = UserPreferencesRepository(context).userPreferencesFlow
        val snapshotFlow = WidgetSnapshotStore(context).snapshotFlow
        provideContent {
            val (livePreferences, liveSnapshot) = liveWidgetData(
                preferencesFlow, preferences, snapshotFlow, snapshot, preview
            )
            val localizedContext = context.localized(livePreferences.language)
            val scheme = widgetColorScheme(localizedContext, livePreferences)
            val palette = widgetTileColors(
                livePreferences.widgetColorMode,
                scheme,
                widgetIsDark(localizedContext, livePreferences)
            )
            CompositionLocalProvider(LocalContext provides localizedContext) {
                CurrentWeatherContent(liveSnapshot, palette, livePreferences.temperatureUnit)
            }
        }
    }
}

class HourlyWeatherWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(
        setOf(
            androidx.compose.ui.unit.DpSize(250.dp, 110.dp),
            androidx.compose.ui.unit.DpSize(500.dp, 200.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) = render(context, preview = false)

    override suspend fun providePreview(context: Context, widgetCategory: Int) = render(context, preview = true)

    private suspend fun render(context: Context, preview: Boolean) {
        val preferences = loadWidgetPreferences(context)
        val snapshot = loadWidgetSnapshot(context, preview)
        val preferencesFlow = UserPreferencesRepository(context).userPreferencesFlow
        val snapshotFlow = WidgetSnapshotStore(context).snapshotFlow
        provideContent {
            val (livePreferences, liveSnapshot) = liveWidgetData(
                preferencesFlow, preferences, snapshotFlow, snapshot, preview
            )
            val localizedContext = context.localized(livePreferences.language)
            val scheme = widgetColorScheme(localizedContext, livePreferences)
            val palette = widgetTileColors(
                livePreferences.widgetColorMode,
                scheme,
                widgetIsDark(localizedContext, livePreferences)
            )
            CompositionLocalProvider(LocalContext provides localizedContext) {
                HourlyWeatherContent(liveSnapshot, scheme, palette, livePreferences.temperatureUnit)
            }
        }
    }
}

class CurrentWeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CurrentWeatherWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetRefresh.schedule(context)
    }
}

class HourlyWeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HourlyWeatherWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetRefresh.schedule(context)
    }
}

private fun conditionOf(name: String): WeatherCondition =
    runCatching { WeatherCondition.valueOf(name) }.getOrDefault(WeatherCondition.CLOUDY)

private fun updatedText(context: Context, snapshot: WidgetSnapshot): String {
    val zone = widgetZone(snapshot)
    val time = Instant.ofEpochMilli(snapshot.updatedAtMillis).atZone(zone)
        .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(contextLocale(context)))
    return context.getString(R.string.widget_updated_at, time)
}

private fun contextLocale(context: Context): Locale =
    context.resources.configuration.locales[0] ?: Locale.getDefault()

@Composable
private fun CurrentWeatherContent(
    snapshot: WidgetSnapshot?,
    palette: WidgetTileColors,
    unit: TemperatureUnit
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val description = if (snapshot == null) {
        context.getString(R.string.app_name)
    } else {
        val conditionLabel = context.getString(conditionOf(snapshot.condition).conditionLabelRes())
        "${snapshot.placeName}, $conditionLabel, ${formatTemp(snapshot.temperature, unit)}"
    }
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .semantics { contentDescription = description }
            .clickable(actionStartActivity<MainActivity>())
    ) {
        if (snapshot == null) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(palette.main))
                    .cornerRadius(mainRadius(size.height)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = ColorProvider(palette.onMain),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        } else if (size.width >= 290.dp) {
            CurrentWideContent(snapshot, palette, unit, size.width, size.height)
        } else {
            CurrentSmallContent(snapshot, palette, unit, size.height)
        }
    }
}

private fun mainRadius(height: androidx.compose.ui.unit.Dp) =
    minOf(height * 0.33f, 40.dp)

private fun pillRadius(tileHeight: androidx.compose.ui.unit.Dp) =
    minOf(tileHeight / 2, 56.dp)

@Composable
private fun CurrentWideContent(
    snapshot: WidgetSnapshot,
    palette: WidgetTileColors,
    unit: TemperatureUnit,
    widgetWidth: androidx.compose.ui.unit.Dp,
    widgetHeight: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val tempSize = when {
        widgetHeight >= 185.dp -> 72.sp
        widgetHeight >= 165.dp -> 60.sp
        else -> 50.sp
    }
    val precipHeight = (widgetHeight - 8.dp) / 2
    val rangeHeight = precipHeight
    val mainWidth = (widgetWidth - 8.dp) * 0.58f
    Box(modifier = GlanceModifier.fillMaxSize()) {
    Row(
        modifier = GlanceModifier.fillMaxSize(),
        horizontalAlignment = Alignment.Horizontal.Start
    ) {
        Box(
            modifier = GlanceModifier
                .width(mainWidth)
                .fillMaxHeight()
                .background(ColorProvider(palette.main))
                .cornerRadius(mainRadius(widgetHeight))
        ) {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(start = 18.dp, top = 14.dp, end = 18.dp, bottom = 22.dp)
            ) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.Top) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = snapshot.placeName.substringBefore(",").trim().ifBlank { snapshot.placeName },
                        style = TextStyle(
                            color = ColorProvider(palette.onMain.copy(alpha = 0.85f)),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = context.getString(conditionOf(snapshot.condition).conditionLabelRes()),
                        style = TextStyle(
                            color = ColorProvider(palette.onMain),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = GlanceModifier.defaultWeight())
            Row(verticalAlignment = Alignment.Vertical.Top) {
                Text(
                    text = formatTemp(snapshot.temperature, unit),
                    style = TextStyle(
                        color = ColorProvider(palette.onMain),
                        fontSize = tempSize,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = if (unit == TemperatureUnit.CELSIUS) "°C" else "°F",
                    style = TextStyle(
                        color = ColorProvider(palette.onMain.copy(alpha = 0.8f)),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier.padding(top = 10.dp, start = 2.dp)
                )
            }
            if (widgetHeight >= 180.dp) snapshot.feelsLikeTemperature?.let { feels ->
                Box(
                    modifier = GlanceModifier
                        .background(ColorProvider(palette.onMain.copy(alpha = 0.16f)))
                        .cornerRadius(12.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = context.getString(R.string.feels_like, formatTemp(feels, unit) + "°"),
                        style = TextStyle(
                            color = ColorProvider(palette.onMain.copy(alpha = 0.9f)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
            }
            if (widgetHeight >= 163.dp && widgetWidth >= 340.dp) {
                val parts = buildList {
                    snapshot.dewPointTemperature?.let { dew ->
                        add("${context.getString(R.string.metric_dew_point)} ${formatTemp(dew, unit)}°")
                    }
                    snapshot.cloudAreaFraction?.let { cloud ->
                        add("${context.getString(R.string.metric_cloud_cover)} ${cloud.toInt()}%")
                    }
                    if (widgetWidth >= 380.dp) {
                        snapshot.ultravioletIndexClearSky?.let { uv ->
                            add("${context.getString(R.string.metric_uv)} ${String.format(Locale.US, "%.1f", uv)}")
                        }
                    }
                }
                if (parts.isNotEmpty()) {
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    Text(
                        text = parts.joinToString(" · "),
                        style = TextStyle(
                            color = ColorProvider(palette.onMain.copy(alpha = 0.75f)),
                            fontSize = 11.sp
                        ),
                        maxLines = 1
                    )
                }
            }
            if (widgetHeight >= 180.dp) {
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = updatedText(context, snapshot),
                    style = TextStyle(
                        color = ColorProvider(palette.onMain.copy(alpha = 0.7f)),
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
            }
            Box(
                modifier = GlanceModifier.fillMaxSize(),
                contentAlignment = Alignment.TopEnd
            ) {
                Box(
                    modifier = GlanceModifier.padding(end = 18.dp, top = 14.dp)
                ) {
                    Box(
                        modifier = GlanceModifier.size(56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.widget_badge_cookie9),
                            contentDescription = null,
                            modifier = GlanceModifier.size(56.dp),
                            colorFilter = ColorFilter.tint(ColorProvider(palette.precip))
                        )
                        Image(
                            provider = ImageProvider(conditionOf(snapshot.condition).iconRes()),
                            contentDescription = null,
                            modifier = GlanceModifier.size(34.dp),
                            colorFilter = ColorFilter.tint(ColorProvider(palette.onPrecip))
                        )
                    }
                }
            }
        }
        Spacer(modifier = GlanceModifier.width(8.dp))
        Column(
            modifier = GlanceModifier
                .defaultWeight()
                .fillMaxHeight()
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(precipHeight)
                    .background(ColorProvider(palette.precip))
                    .cornerRadius(pillRadius(precipHeight))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically,
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Image(
                    provider = ImageProvider(R.drawable.widget_drop),
                    contentDescription = null,
                    modifier = GlanceModifier.size(if (widgetWidth < 340.dp) 20.dp else 24.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(palette.onPrecip))
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = snapshot.currentPrecipitationProbability?.let {
                        "${it.roundToInt()}%"
                    } ?: formatPrecipitation(snapshot.currentPrecipitation),
                    style = TextStyle(
                        color = ColorProvider(palette.onPrecip),
                        fontSize = if (widgetWidth < 340.dp) 17.sp else 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(rangeHeight)
                    .background(ColorProvider(palette.range))
                    .cornerRadius(pillRadius(rangeHeight))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally
            ) {
                Spacer(modifier = GlanceModifier.defaultWeight())
                RangeRow(snapshot.tempMax, unit, isMax = true, palette)
                Spacer(modifier = GlanceModifier.height(4.dp))
                RangeRow(snapshot.tempMin, unit, isMax = false, palette)
                Spacer(modifier = GlanceModifier.defaultWeight())
            }
        }
    }
    }
}

@Composable
private fun RangeRow(
    value: Double?,
    unit: TemperatureUnit,
    isMax: Boolean,
    palette: WidgetTileColors
) {
    Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
        Image(
            provider = ImageProvider(if (isMax) R.drawable.widget_arrow_up else R.drawable.widget_arrow_down),
            contentDescription = null,
            modifier = GlanceModifier.size(18.dp),
            colorFilter = ColorFilter.tint(ColorProvider(palette.onRange))
        )
        Spacer(modifier = GlanceModifier.width(6.dp))
        Text(
            text = formatTemp(value, unit) + "°",
            style = TextStyle(
                color = ColorProvider(palette.onRange),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun CurrentSmallContent(
    snapshot: WidgetSnapshot,
    palette: WidgetTileColors,
    unit: TemperatureUnit,
    widgetHeight: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(palette.main))
            .cornerRadius(mainRadius(widgetHeight))
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 20.dp)
        ) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.Top) {
            Text(
                text = snapshot.placeName.substringBefore(",").trim().ifBlank { snapshot.placeName },
                style = TextStyle(
                    color = ColorProvider(palette.onMain.copy(alpha = 0.85f)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1
            )
            Box(
                modifier = GlanceModifier.size(50.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(R.drawable.widget_badge_cookie9),
                    contentDescription = null,
                    modifier = GlanceModifier.size(50.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(palette.precip))
                )
                Image(
                    provider = ImageProvider(conditionOf(snapshot.condition).iconRes()),
                    contentDescription = null,
                    modifier = GlanceModifier.size(30.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(palette.onPrecip))
                )
            }
        }
        Spacer(modifier = GlanceModifier.defaultWeight())
        Row(verticalAlignment = Alignment.Vertical.Top) {
            Text(
                text = formatTemp(snapshot.temperature, unit),
                style = TextStyle(
                    color = ColorProvider(palette.onMain),
                    fontSize = if (widgetHeight >= 190.dp) 58.sp else 48.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Text(
                text = if (unit == TemperatureUnit.CELSIUS) "°C" else "°F",
                style = TextStyle(
                    color = ColorProvider(palette.onMain.copy(alpha = 0.8f)),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.padding(top = 8.dp, start = 2.dp)
            )
        }
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Vertical.CenterVertically) {
            Text(
                text = context.getString(conditionOf(snapshot.condition).conditionLabelRes()),
                style = TextStyle(
                    color = ColorProvider(palette.onMain.copy(alpha = 0.95f)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier
                    .background(ColorProvider(palette.onMain.copy(alpha = 0.16f)))
                    .cornerRadius(11.dp)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Image(
                provider = ImageProvider(R.drawable.widget_arrow_up),
                contentDescription = null,
                modifier = GlanceModifier.size(14.dp),
                colorFilter = ColorFilter.tint(ColorProvider(palette.onMain.copy(alpha = 0.85f)))
            )
            Text(
                text = formatTemp(snapshot.tempMax, unit) + "°",
                style = TextStyle(
                    color = ColorProvider(palette.onMain.copy(alpha = 0.85f)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Image(
                provider = ImageProvider(R.drawable.widget_arrow_down),
                contentDescription = null,
                modifier = GlanceModifier.size(14.dp),
                colorFilter = ColorFilter.tint(ColorProvider(palette.onMain.copy(alpha = 0.85f)))
            )
            Text(
                text = formatTemp(snapshot.tempMin, unit) + "°",
                style = TextStyle(
                    color = ColorProvider(palette.onMain.copy(alpha = 0.85f)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
        if (widgetHeight >= 190.dp) {
            snapshot.feelsLikeTemperature?.let { feels ->
                Text(
                    text = context.getString(R.string.feels_like, formatTemp(feels, unit) + "°"),
                    style = TextStyle(
                        color = ColorProvider(palette.onMain.copy(alpha = 0.75f)),
                        fontSize = 12.sp
                    ),
                    maxLines = 1
                )
            }
        }
        }
    }
}

@Composable
private fun HourlyWeatherContent(
    snapshot: WidgetSnapshot?,
    scheme: ColorScheme,
    palette: WidgetTileColors,
    unit: TemperatureUnit
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val description = if (snapshot == null) {
        context.getString(R.string.app_name)
    } else {
        "${snapshot.placeName}, ${formatTemp(snapshot.hourly.firstOrNull()?.temperature, unit)}"
    }
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .semantics { contentDescription = description }
            .clickable(actionStartActivity<MainActivity>())
    ) {
        if (snapshot == null) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(palette.neutral))
                    .cornerRadius(mainRadius(size.height)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = ColorProvider(palette.onNeutral),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        } else {
            val hourCount = (size.width.value / 60f).toInt().coerceIn(3, 8)
            val hours = snapshot.hourly.take(hourCount)
            val zone = widgetZone(snapshot)
            val tileWidth = (size.width - 8.dp * (hourCount - 1)) / hourCount
            val tileRadius = minOf(tileWidth * 0.30f, 28.dp)
            val chartHeight = when {
                size.height >= 200.dp -> 84.dp
                size.height >= 170.dp -> 64.dp
                size.height >= 140.dp -> 48.dp
                size.height >= 120.dp -> 36.dp
                else -> 0.dp
            }
            Column(modifier = GlanceModifier.fillMaxSize()) {
                if (size.height >= 150.dp) {
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(ColorProvider(palette.neutral))
                            .cornerRadius(20.dp)
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Row(modifier = GlanceModifier.defaultWeight().padding(start = 12.dp)) {
                            Text(
                                text = snapshot.placeName,
                                style = TextStyle(
                                    color = ColorProvider(palette.onNeutral),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = updatedText(context, snapshot),
                            style = TextStyle(
                                color = ColorProvider(palette.onNeutralVariant),
                                fontSize = 11.sp
                            ),
                            modifier = GlanceModifier.padding(end = 12.dp),
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(8.dp))
                }
                if (chartHeight > 0.dp) {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(chartHeight)
                            .background(ColorProvider(palette.neutral))
                            .cornerRadius(20.dp)
                    ) {
                        Image(
                            provider = ImageProvider(
                                hourlyCurveBitmap(
                                    context = context,
                                    hours = hours,
                                    unit = unit,
                                    widthDp = size.width.value,
                                    heightDp = chartHeight.value,
                                    line = palette.main,
                                    fill = palette.main.copy(alpha = 0.22f),
                                    label = palette.onNeutral,
                                    gapDp = 8f
                                )
                            ),
                            contentDescription = null,
                            modifier = GlanceModifier.fillMaxSize(),
                            colorFilter = null
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(8.dp))
                }
                Row(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight()
                ) {
                    hours.forEachIndexed { index, hour ->
                        val isNow = index == 0
                        val bg: Color = if (isNow) palette.main else palette.neutral
                        val fg: Color = if (isNow) palette.onMain else palette.onNeutral
                        val subFg: Color =
                            if (isNow) palette.onMain.copy(alpha = 0.8f) else palette.onNeutralVariant
                        Column(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .fillMaxHeight()
                                .background(ColorProvider(bg))
                                .cornerRadius(tileRadius)
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                        ) {
                            Text(
                                text = Instant.ofEpochMilli(hour.epochMillis).atZone(zone)
                                    .format(HOUR_FORMAT),
                                style = TextStyle(
                                    color = ColorProvider(subFg),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = GlanceModifier.height(5.dp))
                            if (isNow) {
                                Box(
                                    modifier = GlanceModifier.size(42.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        provider = ImageProvider(R.drawable.widget_badge_cookie9),
                                        contentDescription = null,
                                        modifier = GlanceModifier.size(42.dp),
                                        colorFilter = ColorFilter.tint(
                                            ColorProvider(palette.precip)
                                        )
                                    )
                                    Image(
                                        provider = ImageProvider(conditionOf(hour.condition).iconRes()),
                                        contentDescription = null,
                                        modifier = GlanceModifier.size(26.dp),
                                        colorFilter = ColorFilter.tint(
                                            ColorProvider(palette.onPrecip)
                                        )
                                    )
                                }
                            } else {
                                Image(
                                    provider = ImageProvider(conditionOf(hour.condition).iconRes()),
                                    contentDescription = null,
                                    modifier = GlanceModifier.size(26.dp),
                                    colorFilter = ColorFilter.tint(ColorProvider(fg))
                                )
                            }
                            Spacer(modifier = GlanceModifier.defaultWeight())
                            Text(
                                text = formatTemp(hour.temperature, unit) + "°",
                                style = TextStyle(
                                    color = ColorProvider(fg),
                                    fontSize = if (isNow) 20.sp else 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                ),
                                maxLines = 1
                            )
                            if ((hour.precipitation ?: 0.0) > 0.0 || hour.precipitationProbability != null) {
                                Spacer(modifier = GlanceModifier.height(3.dp))
                                Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                                    Image(
                                        provider = ImageProvider(R.drawable.widget_drop),
                                        contentDescription = null,
                                        modifier = GlanceModifier.size(12.dp),
                                        colorFilter = ColorFilter.tint(ColorProvider(subFg))
                                    )
                                    Text(
                                        text = hour.precipitationProbability?.let {
                                            "${it.roundToInt()}%"
                                        } ?: formatPrecipitation(hour.precipitation),
                                        style = TextStyle(
                                            color = ColorProvider(subFg),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Spacer(modifier = GlanceModifier.height(15.dp))
                            }
                        }
                        if (index < hours.lastIndex) {
                            Spacer(modifier = GlanceModifier.width(8.dp))
                        }
                    }
                }
            }
        }
    }
}
// Glance has no path drawing, so the curve is rasterized at the target size.
private fun hourlyCurveBitmap(
    context: Context,
    hours: List<WidgetHourEntry>,
    unit: TemperatureUnit,
    widthDp: Float,
    heightDp: Float,
    line: Color,
    fill: Color,
    label: Color,
    gapDp: Float = 0f
): Bitmap {
    val density = context.resources.displayMetrics.density
    val widthPx = (widthDp * density).toInt().coerceIn(200, 1400)
    val heightPx = (heightDp * density).toInt().coerceIn(80, 500)
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val temps = hours.map { it.temperature }
    if (temps.size < 2 || temps.any { it == null }) return bitmap
    val values = temps.filterNotNull()
    val min = values.min()
    val max = values.max()
    val span = (max - min).coerceAtLeast(1.0)
    val padTop = heightPx * 0.24f
    val padBottom = heightPx * 0.30f
    val gapPx = gapDp * density
    val tileWidthPx = (widthPx - gapPx * (values.size - 1)) / values.size
    val points = values.mapIndexed { index, value ->
        val x = index * (tileWidthPx + gapPx) + tileWidthPx / 2
        val y = padTop + ((max - value) / span * (heightPx - padTop - padBottom)).toFloat()
        Pair(x, y)
    }
    val canvas = Canvas(bitmap)
    val linePath = Path().apply {
        moveTo(points.first().first, points.first().second)
        for (index in 0 until points.lastIndex) {
            val p0 = points[(index - 1).coerceAtLeast(0)]
            val p1 = points[index]
            val p2 = points[index + 1]
            val p3 = points[(index + 2).coerceAtMost(points.lastIndex)]
            val c1x = p1.first + (p2.first - p0.first) / 6f
            val c1y = p1.second + (p2.second - p0.second) / 6f
            val c2x = p2.first - (p3.first - p1.first) / 6f
            val c2y = p2.second - (p3.second - p1.second) / 6f
            cubicTo(c1x, c1y, c2x, c2y, p2.first, p2.second)
        }
    }
    val fillPath = Path(linePath).apply {
        lineTo(points.last().first, heightPx.toFloat())
        lineTo(points.first().first, heightPx.toFloat())
        close()
    }
    canvas.drawPath(
        fillPath,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fill.toArgb()
            style = Paint.Style.FILL
        }
    )
    canvas.drawPath(
        linePath,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = line.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 4f * density
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    )
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = line.toArgb() }
    val first = points.first()
    canvas.drawCircle(
        first.first,
        first.second,
        9f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = line.copy(alpha = 0.25f).toArgb() }
    )
    points.forEachIndexed { index, point ->
        val radius = if (index == 0) 6f * density else 3.5f * density
        canvas.drawCircle(point.first, point.second, radius, dotPaint)
    }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = label.toArgb()
        textSize = 11f * density
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    val maxIndex = values.indexOf(max)
    val minIndex = values.indexOf(min)
    val maxPoint = points[maxIndex]
    val minPoint = points[minIndex]
    canvas.drawText(
        formatTemp(max, unit) + "°",
        maxPoint.first.coerceIn(16f * density, widthPx - 16f * density),
        (maxPoint.second - 8f * density).coerceAtLeast(12f * density),
        labelPaint
    )
    canvas.drawText(
        formatTemp(min, unit) + "°",
        minPoint.first.coerceIn(16f * density, widthPx - 16f * density),
        (minPoint.second - 8f * density).coerceAtLeast(12f * density),
        labelPaint
    )
    return bitmap
}

private val HOUR_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
