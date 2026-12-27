package app.flameproject.weather.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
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
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import app.flameproject.weather.MainActivity
import app.flameproject.weather.R
import app.flameproject.weather.data.local.UserPreferencesRepository
import app.flameproject.weather.data.local.WidgetColorMode
import app.flameproject.weather.data.local.WidgetSnapshot
import app.flameproject.weather.data.local.WidgetSnapshotStore
import app.flameproject.weather.domain.astronomy.sunTimes
import app.flameproject.weather.ui.locale.localized
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class SunWeatherWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(
        setOf(
            androidx.compose.ui.unit.DpSize(250.dp, 200.dp),
            androidx.compose.ui.unit.DpSize(500.dp, 230.dp)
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
                SunWeatherContent(liveSnapshot, palette, livePreferences.widgetColorMode)
            }
        }
    }
}

class SunWeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SunWeatherWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetRefresh.schedule(context)
    }
}

private data class SunEvent(val instant: Instant, val isSunrise: Boolean)

private data class SunPhase(
    val next: SunEvent,
    val progress: Float,
    val isDay: Boolean
)

// The window spans yesterday through tomorrow so the nearest event is always bounded.
private fun sunPhase(snapshot: WidgetSnapshot, now: Instant): SunPhase? {
    val zone = widgetZone(snapshot)
    val today = LocalDate.now(zone)
    val events = (-1..1).flatMap { offset ->
        val times = sunTimes(today.plusDays(offset.toLong()), snapshot.latitude, snapshot.longitude)
        listOfNotNull(
            times.sunrise?.let { SunEvent(it, isSunrise = true) },
            times.sunset?.let { SunEvent(it, isSunrise = false) }
        )
    }.sortedBy { it.instant }
    if (events.isEmpty()) return null
    val next = events.firstOrNull { it.instant.isAfter(now) } ?: return null
    val previous = events.lastOrNull { !it.instant.isAfter(now) } ?: return null
    val total = Duration.between(previous.instant, next.instant).toMillis()
    val elapsed = Duration.between(previous.instant, now).toMillis()
    val progress = if (total <= 0L) 0f else (elapsed.toFloat() / total).coerceIn(0f, 1f)
    return SunPhase(next = next, progress = progress, isDay = previous.isSunrise)
}

// Stops are anchored to sunrise and sunset so the tile follows the sky at the place.
private fun skyPalette(snapshot: WidgetSnapshot, now: Instant): Pair<Color, Color>? {
    val zone = widgetZone(snapshot)
    val times = sunTimes(LocalDate.now(zone), snapshot.latitude, snapshot.longitude)
    val sunrise = times.sunrise ?: return null
    val sunset = times.sunset ?: return null
    val night = Color(0xFF232946)
    val indigo = Color(0xFF4A4468)
    val mauve = Color(0xFF9A5A72)
    val sunriseOrange = Color(0xFFE8814A)
    val gold = Color(0xFFF2B95C)
    val paleDay = Color(0xFF9FC7E8)
    val dayBlue = Color(0xFF79AEE0)
    val duskOrange = Color(0xFFE2703A)
    val sunsetRed = Color(0xFFC8503C)
    val twilight = Color(0xFF5C4A7A)
    val nightfall = Color(0xFF2E3358)
    val stops = listOf(
        sunrise.minusSeconds(5400) to night,
        sunrise.minusSeconds(2100) to indigo,
        sunrise.minusSeconds(600) to mauve,
        sunrise.plusSeconds(900) to sunriseOrange,
        sunrise.plusSeconds(2700) to gold,
        sunrise.plusSeconds(7200) to paleDay,
        sunrise.plusSeconds(14400) to dayBlue,
        sunset.minusSeconds(14400) to dayBlue,
        sunset.minusSeconds(7200) to gold,
        sunset.minusSeconds(2700) to duskOrange,
        sunset.minusSeconds(300) to sunsetRed,
        sunset.plusSeconds(1500) to twilight,
        sunset.plusSeconds(3600) to nightfall,
        sunset.plusSeconds(7200) to night
    )
    if (stops.zipWithNext().any { (a, b) -> !b.first.isAfter(a.first) }) {
        return Pair(night, Color(0xFFF6F1FF))
    }
    val background = when {
        now.isBefore(stops.first().first) || !now.isBefore(stops.last().first) -> night
        else -> {
            val segmentIndex = stops.indexOfLast { !now.isBefore(it.first) }
            val (startTime, startColor) = stops[segmentIndex]
            val (endTime, endColor) = stops[segmentIndex + 1]
            val span = (endTime.toEpochMilli() - startTime.toEpochMilli()).coerceAtLeast(1)
            val rawFraction = ((now.toEpochMilli() - startTime.toEpochMilli()).toFloat() / span).coerceIn(0f, 1f)
            val fraction = rawFraction * rawFraction * (3f - 2f * rawFraction)
            Color(
                red = startColor.red + (endColor.red - startColor.red) * fraction,
                green = startColor.green + (endColor.green - startColor.green) * fraction,
                blue = startColor.blue + (endColor.blue - startColor.blue) * fraction
            )
        }
    }
    val luminance = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    val foreground = if (luminance > 0.5f) Color(0xFF13222E) else Color(0xFFF6F1FF)
    return Pair(background, foreground)
}

@Composable
private fun SunWeatherContent(
    snapshot: WidgetSnapshot?,
    colors: WidgetTileColors,
    mode: WidgetColorMode
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val phase = snapshot?.let { sunPhase(it, Instant.now()) }
    val description = when {
        snapshot == null -> context.getString(R.string.app_name)
        phase == null -> context.getString(R.string.widget_sun_none)
        else -> {
            val label = context.getString(if (phase.next.isSunrise) R.string.sunrise else R.string.sunset)
            val time = formatSunTime(context, widgetZone(snapshot), phase.next.instant)
            "$label $time"
        }
    }
    val sky = if (mode == WidgetColorMode.WEATHER && snapshot != null) {
        skyPalette(snapshot, Instant.now())
    } else {
        null
    }
    val tileBg = sky?.first ?: colors.range
    val tileFg = sky?.second ?: colors.onRange
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .semantics { contentDescription = description }
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(tileBg))
                .cornerRadius(minOf(size.height / 2, 64.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            if (snapshot == null) {
                Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = context.getString(R.string.app_name),
                        style = TextStyle(
                            color = ColorProvider(tileFg),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            } else {
                Row(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        if (phase == null) {
                            Text(
                                text = snapshot.placeName.substringBefore(",").trim().ifBlank { snapshot.placeName },
                                style = TextStyle(
                                    color = ColorProvider(tileFg.copy(alpha = 0.85f)),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = context.getString(R.string.widget_sun_none),
                                style = TextStyle(
                                    color = ColorProvider(tileFg),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 2
                            )
                        } else {
                            val labelRes = if (phase.next.isSunrise) R.string.sunrise else R.string.sunset
                            Text(
                                text = context.getString(labelRes),
                                style = TextStyle(
                                    color = ColorProvider(tileFg.copy(alpha = 0.9f)),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = formatSunTime(context, widgetZone(snapshot), phase.next.instant),
                                style = TextStyle(
                                    color = ColorProvider(tileFg),
                                    fontSize = when {
                                        size.height >= 210.dp -> 40.sp
                                        size.height >= 180.dp -> 36.sp
                                        else -> 32.sp
                                    },
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            val minutesLeft = Duration.between(
                                Instant.now(),
                                phase.next.instant
                            ).toMinutes().coerceAtLeast(0)
                            val hoursLeft = ((minutesLeft + 30) / 60).toInt()
                            if (size.height >= 175.dp) {
                                Text(
                                    text = context.getString(R.string.widget_sun_in_hours, hoursLeft),
                                    style = TextStyle(
                                        color = ColorProvider(tileFg.copy(alpha = 0.8f)),
                                        fontSize = 13.sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = GlanceModifier.width(12.dp))
                    if (phase != null) {
                        val bitmap = sunArcBitmap(
                            context = context,
                            progress = phase.progress,
                            isDay = phase.isDay,
                            track = tileFg.copy(alpha = 0.28f),
                            line = tileFg
                        )
                        Image(
                            provider = ImageProvider(bitmap),
                            contentDescription = null,
                            modifier = GlanceModifier.size(width = 118.dp, height = 84.dp)
                        )
                    } else {
                        Image(
                            provider = ImageProvider(R.drawable.widget_sunrise),
                            contentDescription = null,
                            modifier = GlanceModifier.size(44.dp),
                            colorFilter = ColorFilter.tint(ColorProvider(tileFg))
                        )
                    }
                }
            }
        }
    }
}

private fun formatSunTime(context: Context, zone: ZoneId, instant: Instant): String {
    val locale = context.resources.configuration.locales[0] ?: Locale.getDefault()
    return instant.atZone(zone)
        .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))
}

// Bitmap because Glance cannot draw strokes; only the arc geometry is custom.
private fun sunArcBitmap(
    context: Context,
    progress: Float,
    isDay: Boolean,
    track: Color,
    line: Color
): Bitmap {
    val density = context.resources.displayMetrics.density
    val widthPx = (118 * density * 1.5f).toInt().coerceIn(120, 480)
    val heightPx = (68 * density * 1.5f).toInt().coerceIn(80, 320)
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val stroke = 13f * density
    val dotRadius = stroke * 0.85f
    val haloRadius = dotRadius * 1.9f
    val pad = haloRadius + 3f * density
    val radius = min(widthPx / 2f - pad, heightPx - pad * 2)
        .coerceAtLeast(stroke * 2)
    val centerX = widthPx / 2f
    val centerY = if (isDay) heightPx - pad else pad

    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = track.toArgb()
        style = Paint.Style.STROKE
        strokeWidth = stroke
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val linePaint = Paint(trackPaint).apply { color = line.toArgb() }

    fun arcPoint(atProgress: Float): Pair<Float, Float> {
        val angleDegrees = if (isDay) 180f + 180f * atProgress else 180f - 180f * atProgress
        val angle = Math.toRadians(angleDegrees.toDouble())
        return Pair(
            centerX + (radius * cos(angle)).toFloat(),
            centerY + (radius * sin(angle)).toFloat()
        )
    }

    fun strokeArc(from: Float, to: Float, paint: Paint) {
        if (to <= from) return
        val path = Path()
        val steps = 48
        for (step in 0..steps) {
            val atProgress = from + (to - from) * step / steps
            val (x, y) = arcPoint(atProgress)
            if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, paint)
    }

    strokeArc(0f, 1f, trackPaint)
    strokeArc(0f, progress, linePaint)

    val angleDegrees = if (isDay) 180f + 180f * progress else 180f - 180f * progress
    val angle = Math.toRadians(angleDegrees.toDouble())
    val dotX = centerX + (radius * cos(angle)).toFloat()
    val dotY = centerY + (radius * sin(angle)).toFloat()
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = line.toArgb()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(
        dotX,
        dotY,
        dotRadius * 1.9f,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = line.copy(alpha = 0.25f).toArgb()
            style = Paint.Style.FILL
        }
    )
    canvas.drawCircle(dotX, dotY, dotRadius, dotPaint)
    return bitmap
}
