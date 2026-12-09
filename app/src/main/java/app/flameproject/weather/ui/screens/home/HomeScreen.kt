package app.flameproject.weather.ui.screens.home

import android.graphics.Bitmap
import android.widget.Toast

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Dehaze
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Map
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.North
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.South
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.flameproject.weather.R
import app.flameproject.weather.data.local.TemperatureUnit
import app.flameproject.weather.data.mapper.apparentTemperature
import app.flameproject.weather.data.remote.MapTileClient
import app.flameproject.weather.domain.astronomy.sunTimes
import app.flameproject.weather.domain.model.DailyForecast
import app.flameproject.weather.domain.model.HourlyForecast
import app.flameproject.weather.domain.model.Place
import app.flameproject.weather.domain.model.PRECIP_GRID_HOURS
import app.flameproject.weather.domain.model.PRECIP_GRID_RADIUS_KM
import app.flameproject.weather.domain.model.PrecipitationPoint
import app.flameproject.weather.domain.model.WeatherCondition
import app.flameproject.weather.domain.model.WeatherData
import app.flameproject.weather.ui.components.AtmosphericWeatherCanvas
import app.flameproject.weather.ui.conditionLabelRes
import app.flameproject.weather.ui.iconRes
import app.flameproject.weather.ui.export.CardExporter
import app.flameproject.weather.ui.export.CardSnapshot
import app.flameproject.weather.ui.export.ShareCard
import app.flameproject.weather.core.BatteryPolicy
import app.flameproject.weather.core.WeatherAlertNotifier
import app.flameproject.weather.core.rememberBatteryIgnoring
import app.flameproject.weather.ui.motion.AppMotion
import app.flameproject.weather.ui.motion.bounceClickable
import app.flameproject.weather.ui.motion.reducedMotionEnabled
import app.flameproject.weather.ui.theme.BlobShape
import app.flameproject.weather.ui.theme.WeatherTheme
import app.flameproject.weather.ui.theme.blobPath
import app.flameproject.weather.ui.viewmodel.WeatherErrorType
import app.flameproject.weather.ui.viewmodel.WeatherUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

@Composable
fun HomeScreen(
    uiState: WeatherUiState,
    customMapTileUrl: String = "",
    onSearchQueryChanged: (String) -> Unit,
    onPlaceSelected: (Place) -> Unit,
    onLocateClicked: () -> Unit,
    onRefreshClicked: () -> Unit,
    onUnitToggleClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    val batteryIgnoring = rememberBatteryIgnoring()
    var batteryBannerDismissed by remember { mutableStateOf(false) }
    var isMapExpanded by remember { mutableStateOf(false) }
    var precipHour by remember { mutableIntStateOf(0) }
    val colors = WeatherTheme.colors

    BackHandler(enabled = isMapExpanded) {
        isMapExpanded = false
    }

    val context = LocalContext.current
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600
    val coroutineScope = rememberCoroutineScope()
    val captureLayer = rememberGraphicsLayer()
    var captureTick by remember { mutableIntStateOf(0) }
    var isExporting by remember { mutableStateOf(false) }
    var cardMosaic by remember { mutableStateOf<ImageBitmap?>(null) }
    val cardSnapshot = shareCardSnapshot(uiState = uiState)
    val clockZone = remember(uiState.place?.timezone) {
        uiState.place?.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
    }
    val precipHourLabel = uiState.weatherData?.hourly?.getOrNull(precipHour)
        ?.time?.atZone(clockZone)?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: ""
    val hasPrecipAtHour = uiState.precipPoints.any { (it.hourlyMm.getOrNull(precipHour) ?: 0.0) > 0.0 }

    fun exportWeatherCard() {
        val selectedPlace = uiState.place
        if (isExporting || selectedPlace == null || uiState.weatherData == null) return
        coroutineScope.launch {
            isExporting = true
            val succeeded = runCatching {
                val mosaic = CardExporter.buildMosaic(
                    context = context,
                    latitude = selectedPlace.latitude,
                    longitude = selectedPlace.longitude,
                    zoom = 11,
                    width = 1080,
                    height = 1350,
                    tileSize = 256.0,
                    tileUrlTemplate = customMapTileUrl.ifBlank { uiState.activeTileUrl }
                )
                cardMosaic = mosaic
                captureTick++
                withFrameNanos { }
                withFrameNanos { }
                val bitmap = captureLayer.toImageBitmap()
                CardExporter.saveAndShare(context, bitmap, "flameweather_card_${System.currentTimeMillis()}.png")
            }.onFailure {
                android.util.Log.e("CardExport", "export failed", it)
            }.getOrDefault(false)
            if (!succeeded) {
                Toast.makeText(context, context.getString(R.string.export_toast_failed), Toast.LENGTH_SHORT).show()
            }
            isExporting = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ShareCard(
            snapshot = cardSnapshot,
            mosaic = cardMosaic,
            modifier = Modifier
                .requiredSize(360.dp, 450.dp)
                .graphicsLayer { alpha = 0f }
                .drawWithContent {
                    captureTick
                    captureLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawContent()
                }
        )
        val pullState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefreshClicked,
            state = pullState,
            indicator = {
                val fraction = pullState.distanceFraction.coerceIn(0f, 1f)
                if (fraction > 0f || uiState.isRefreshing) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(top = (12f + fraction * 10f).dp)
                                .clip(WeatherTheme.shapes.Pill)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (uiState.isRefreshing) {
                                LoadingIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                Icon(
                                    if (fraction >= 1f) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    uiState.isRefreshing -> stringResource(R.string.refreshing)
                                    fraction >= 1f -> stringResource(R.string.pull_release)
                                    else -> stringResource(R.string.pull_to_refresh)
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            onSearchQueryChanged(it)
                        },
                        placeholder = { Text(text = stringResource(R.string.search_hint), color = colors.textSecondary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = colors.textSecondary, modifier = Modifier.size(20.dp)) },
                        trailingIcon = {
                            if (uiState.isSearching) {
                                LoadingIndicator(
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .size(20.dp)
                                )
                            } else if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = ""; onSearchQueryChanged("") }) {
                                    Icon(Icons.Default.Close, null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = colors.pillBg,
                            unfocusedContainerColor = colors.pillBg,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = WeatherTheme.shapes.Pill,
                        modifier = Modifier.weight(1f).clip(WeatherTheme.shapes.Pill).border(1.dp, colors.borderBase, WeatherTheme.shapes.Pill)
                    )

                    val exportLabel = stringResource(R.string.action_export_card)
                    Box(
                        modifier = (if (isWideScreen) {
                            Modifier.clip(WeatherTheme.shapes.Pill).background(MaterialTheme.colorScheme.primaryContainer).bounceClickable(onClick = ::exportWeatherCard).padding(horizontal = 16.dp, vertical = 14.dp)
                        } else {
                            Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primaryContainer).bounceClickable(onClick = ::exportWeatherCard)
                        }).semantics(mergeDescendants = true) {
                            contentDescription = exportLabel
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isExporting) {
                                LoadingIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PhotoCamera,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(if (isWideScreen) 18.dp else 20.dp)
                                )
                            }
                            if (isWideScreen) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_export_card),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.clip(WeatherTheme.shapes.Pill).background(MaterialTheme.colorScheme.primaryContainer).bounceClickable(onClick = onUnitToggleClicked).semantics(mergeDescendants = true) {}.padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = if (uiState.temperatureUnit == TemperatureUnit.CELSIUS) "°C" else "°F", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 13.sp)
                    }
                }
            }

            item(key = "search") {
                AnimatedVisibility(
                    visible = uiState.searchResults.isNotEmpty(),
                    enter = expandVertically(AppMotion.spatialSpec()) + fadeIn(),
                    exit = shrinkVertically(AppMotion.spatialSpec()) + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(WeatherTheme.shapes.Input).background(colors.cardBg).border(1.dp, colors.borderBase, WeatherTheme.shapes.Input).padding(8.dp)
                    ) {
                        uiState.searchResults.forEach { place ->
                            Box(
                                modifier = Modifier.fillMaxWidth().clip(WeatherTheme.shapes.Input).clickable { searchQuery = ""; onPlaceSelected(place) }.padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(text = place.displayName, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
                            }
                        }
                    }
                }
            }

            if (!batteryIgnoring && !batteryBannerDismissed) {
                item(key = "battery") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(WeatherTheme.shapes.Pill)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.BatterySaver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.battery_status_title),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.battery_optimized),
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                maxLines = 2
                            )
                        }
                        TextButton(onClick = { BatteryPolicy.openBatterySettings(context) }) {
                            Text(
                                text = stringResource(R.string.battery_action),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        val closeLabel = stringResource(R.string.btn_close)
                        IconButton(
                            onClick = { batteryBannerDismissed = true },
                            modifier = Modifier.semantics {
                                contentDescription = closeLabel
                            }
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            val topAlert = uiState.alerts.firstOrNull()
            if (topAlert != null) {
                item(key = "weatherAlert") {
                    val alert = topAlert
                    val containerColor = when (alert.severity) {
                        3 -> MaterialTheme.colorScheme.errorContainer
                        2 -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.secondaryContainer
                    }
                    val onContainerColor = when (alert.severity) {
                        3 -> MaterialTheme.colorScheme.onErrorContainer
                        2 -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSecondaryContainer
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(WeatherTheme.shapes.Card)
                            .background(containerColor)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            iconForAlert(alert.type),
                            contentDescription = null,
                            tint = onContainerColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(WeatherAlertNotifier.titleRes(alert.type)),
                                color = onContainerColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = WeatherAlertNotifier.bodyText(context, alert),
                                color = onContainerColor.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                maxLines = 2
                            )
                            if (uiState.alerts.size > 1) {
                                Text(
                                    text = stringResource(R.string.alert_more_count, uiState.alerts.size - 1),
                                    color = onContainerColor.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.isLoading && uiState.weatherData == null) {
                item(key = "loading") { LoadingSkeleton() }
            } else if (uiState.weatherData != null) {
                val weather = uiState.weatherData
                if (uiState.errorType != null) {
                    item(key = "dataError") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(WeatherTheme.shapes.Pill)
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(
                                    if (uiState.errorType == WeatherErrorType.LOCATION) {
                                        R.string.status_location_denied
                                    } else {
                                        R.string.status_fetch_failed
                                    }
                                ),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            val retryLabel = stringResource(R.string.retry)
                            IconButton(
                                onClick = onRefreshClicked,
                                modifier = Modifier.semantics {
                                    contentDescription = retryLabel
                                }
                            ) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                item(key = "hero") {
                    StaggeredEnter(index = 0) {
                        HeroWeatherCard(
                            place = uiState.place,
                            weather = weather,
                            unit = uiState.temperatureUnit,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                item(key = "details") {
                    StaggeredEnter(index = 1) {
                        WeatherDetailsSection(
                            place = uiState.place,
                            weather = weather,
                            unit = uiState.temperatureUnit,
                            localTimeText = uiState.localTimeText,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                item(key = "hourly") {
                    StaggeredEnter(index = 2) {
                        HourlyForecastSection(
                            hourly = weather.hourly,
                            unit = uiState.temperatureUnit,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                item(key = "daily") {
                    StaggeredEnter(index = 3) {
                        DailyForecastSection(
                            daily = weather.daily,
                            unit = uiState.temperatureUnit,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
                item(key = "map") {
                    StaggeredEnter(index = 4) {
                        MapPreviewCard(
                            place = uiState.place,
                            activeTileUrl = uiState.activeTileUrl,
                            customUrl = customMapTileUrl,
                            precipPoints = uiState.precipPoints,
                            precipHour = precipHour,
                            hourLabel = precipHourLabel,
                            hasPrecipitation = hasPrecipAtHour,
                            onPrecipHourChanged = { precipHour = it },
                            onExpand = { isMapExpanded = true }
                        )
                    }
                }
            } else {
                item(key = "empty") { EmptyStateCard(errorType = uiState.errorType, onRetry = onLocateClicked) }
            }
        }
        }

        val locateLabel = stringResource(R.string.my_location)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .bounceClickable(onClick = onLocateClicked)
                .semantics(mergeDescendants = true) {
                    contentDescription = locateLabel
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.MyLocation,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }

        AnimatedVisibility(
            visible = isMapExpanded,
            enter = fadeIn(AppMotion.fastSpec()) + slideInVertically(AppMotion.spatialSpec()) { it },
            exit = fadeOut(AppMotion.fastSpec()) + slideOutVertically(AppMotion.spatialSpec()) { it }
        ) {
            ExpandedMapOverlay(
                place = uiState.place,
                activeTileUrl = uiState.activeTileUrl,
                customUrl = customMapTileUrl,
                precipPoints = uiState.precipPoints,
                precipHour = precipHour,
                hourLabel = precipHourLabel,
                hasPrecipitation = hasPrecipAtHour,
                onPrecipHourChanged = { precipHour = it },
                onClose = { isMapExpanded = false }
            )
        }
    }
}

private fun iconForAlert(type: app.flameproject.weather.domain.model.AlertType): ImageVector = when (type) {
    app.flameproject.weather.domain.model.AlertType.RAIN_APPROACH -> Icons.Default.Umbrella
    app.flameproject.weather.domain.model.AlertType.HEAVY_RAIN -> Icons.Default.WaterDrop
    app.flameproject.weather.domain.model.AlertType.DELUGE -> Icons.Default.Thunderstorm
    app.flameproject.weather.domain.model.AlertType.HEAVY_SNOW -> Icons.Default.AcUnit
    app.flameproject.weather.domain.model.AlertType.THUNDERSTORM -> Icons.Default.Thunderstorm
    app.flameproject.weather.domain.model.AlertType.FOG -> Icons.Default.Grain
}

@Composable
private fun LoadingSkeleton() {
    val colors = WeatherTheme.colors
    val transition = rememberInfiniteTransition(label = "Skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "SkeletonAlpha"
    )
    val morph by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "SkeletonMorph"
    )
    val heroRadius = (44f - morph * 10f).dp
    val cardRadius = (32f - morph * 8f).dp
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(topStart = heroRadius, topEnd = heroRadius, bottomEnd = heroRadius, bottomStart = 12.dp))
                .background(colors.cardBg.copy(alpha = alpha)),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator(modifier = Modifier.size(56.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(cardRadius))
                .background(colors.cardBg.copy(alpha = alpha))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(cardRadius))
                .background(colors.cardBg.copy(alpha = alpha))
        )
    }
}

@Composable
private fun StaggeredEnter(index: Int, content: @Composable () -> Unit) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 60L)
        entered = true
    }
    val reducedMotion = reducedMotionEnabled()
    val progress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else AppMotion.spatialSpec(),
        label = "Stagger"
    )
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 48f
        }
    ) {
        content()
    }
}

@Composable
private fun HeroWeatherCard(
    place: Place?,
    weather: WeatherData,
    unit: TemperatureUnit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = WeatherTheme.shapes.Hero
    val condition = weather.current.condition
    val zone = remember(place?.timezone) {
        place?.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
    }
    val feelsLike = weather.current.apparentTemperature ?: apparentTemperature(
        weather.current.temperature,
        weather.current.humidity,
        weather.current.windSpeed
    )
    val animatedTemp by animateFloatAsState(
        targetValue = (weather.current.temperature ?: 0.0).toFloat(),
        animationSpec = AppMotion.spatialSpec(),
        label = "Temperature"
    )
    val reducedMotion = reducedMotionEnabled()
    val blobPhase by rememberInfiniteTransition(label = "HeroBlob").animateFloat(
        initialValue = 0.4f,
        targetValue = if (reducedMotion) 0.4f else 0.4f + 6.2831855f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 16000, easing = LinearEasing)),
        label = "HeroBlobPhase"
    )
    val clockFormat = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.primary)
    ) {
        MaterialTheme(
            colorScheme = scheme.copy(
                primary = scheme.onPrimary,
                secondary = scheme.onPrimary
            )
        ) {
            AtmosphericWeatherCanvas(condition = condition, modifier = Modifier.matchParentSize())
        }

        Canvas(modifier = Modifier.matchParentSize()) {
            drawPath(
                path = blobPath(
                    centerX = size.width * 0.95f,
                    centerY = size.height * 0.02f,
                    radius = size.width * 0.48f,
                    lobes = 7,
                    amplitude = 0.16f,
                    phase = 1.2f
                ),
                color = scheme.onPrimary.copy(alpha = 0.07f)
            )
        }

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = place?.displayName ?: "--",
                        style = WeatherTheme.typography.headlineLarge,
                        color = scheme.onPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (place?.isCurrentLocation == true) {
                            Box(
                                modifier = Modifier
                                    .clip(WeatherTheme.shapes.Pill)
                                    .background(scheme.onPrimary)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.my_location),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = scheme.primary
                                )
                            }
                        }
                        place?.country?.let {
                            Text(
                                text = it,
                                fontSize = 13.sp,
                                color = scheme.onPrimary.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(BlobShape(lobes = 6, amplitude = 0.12f, phase = blobPhase))
                        .background(scheme.tertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(condition.iconRes()),
                        contentDescription = null,
                        tint = scheme.onTertiary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = formatTemperature(animatedTemp.toDouble(), unit),
                        style = WeatherTheme.typography.displayLarge.copy(fontSize = 100.sp, lineHeight = 100.sp),
                        color = scheme.onPrimary
                    )
                    Text(
                        text = if (unit == TemperatureUnit.CELSIUS) "°C" else "°F",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimary.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 12.dp, start = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(WeatherTheme.shapes.Pill)
                            .background(scheme.onPrimary.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = stringResource(condition.conditionLabelRes()),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onPrimary
                        )
                    }
                    feelsLike?.let {
                        Text(
                            text = stringResource(R.string.feels_like, "${formatTemperature(it, unit)}°"),
                            fontSize = 13.sp,
                            color = scheme.onPrimary.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

        }
    }
}

@Composable
private fun DetailTile(
    icon: ImageVector,
    label: String,
    value: String,
    sub: String? = null,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = scheme.primary, modifier = Modifier.size(18.dp))
            Text(
                label.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Text(
            value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = scheme.onSurface,
            maxLines = 1
        )
        if (sub != null) {
            Text(sub, fontSize = 11.sp, color = scheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun SunriseBlock(
    place: Place?,
    zone: ZoneId,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val clockFormat = remember(locale) { DateTimeFormatter.ofPattern("HH:mm", locale) }
    val today = remember(zone) { LocalDate.now(zone) }
    val todaySun = remember(place?.latitude, place?.longitude, today) {
        place?.let { sunTimes(today, it.latitude, it.longitude) }
    }
    val events = remember(place?.latitude, place?.longitude, today) {
        if (place == null) {
            emptyList()
        } else {
            (-1..1).flatMap { offset ->
                val times = sunTimes(today.plusDays(offset.toLong()), place.latitude, place.longitude)
                listOfNotNull(
                    times.sunrise?.let { it to true },
                    times.sunset?.let { it to false }
                )
            }.sortedBy { it.first }
        }
    }
    val now = remember { Instant.now() }
    val next = events.firstOrNull { !it.first.isBefore(now) }
    val previous = events.lastOrNull { it.first.isBefore(now) }
    val progress = if (previous != null && next != null) {
        val total = (next.first.toEpochMilli() - previous.first.toEpochMilli()).toFloat()
        if (total > 0) {
            ((now.toEpochMilli() - previous.first.toEpochMilli()) / total).coerceIn(0f, 1f)
        } else {
            0f
        }
    } else {
        0f
    }
    val isDay = previous?.second == true
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(scheme.surfaceContainer)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.WbSunny, null, tint = scheme.primary, modifier = Modifier.size(18.dp))
            Text(
                "${stringResource(R.string.sunrise)} / ${stringResource(R.string.sunset)}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        next?.let { (instant, isSunrise) ->
            val duration = Duration.between(now, instant)
            Text(
                text = stringResource(
                    if (isSunrise) R.string.sun_countdown_sunrise else R.string.sun_countdown_sunset,
                    duration.toHours(),
                    duration.toMinutes() % 60
                ),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface,
                maxLines = 1
            )
        }
        if (events.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxWidth().height(84.dp)) {
                val stroke = 10.dp.toPx()
                val radius = min(size.width / 2 - stroke, size.height - stroke * 2)
                    .coerceAtLeast(stroke * 2)
                val centerX = size.width / 2
                val centerY = if (isDay) size.height - stroke else stroke
                val topLeft = Offset(centerX - radius, centerY - radius)
                val arcSize = Size(radius * 2, radius * 2)
                val track = scheme.onSurfaceVariant.copy(alpha = 0.3f)
                drawArc(
                    color = track,
                    startAngle = 180f,
                    sweepAngle = if (isDay) 180f else -180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                if (progress > 0f) {
                    drawArc(
                        color = scheme.primary,
                        startAngle = 180f,
                        sweepAngle = if (isDay) 180f * progress else -180f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                val angle = Math.toRadians(
                    (if (isDay) 180f + 180f * progress else 180f - 180f * progress).toDouble()
                )
                val dot = Offset(
                    centerX + (radius * cos(angle)).toFloat(),
                    centerY + (radius * sin(angle)).toFloat()
                )
                drawCircle(scheme.primary.copy(alpha = 0.25f), radius = 12.dp.toPx(), center = dot)
                drawCircle(scheme.primary, radius = 7.dp.toPx(), center = dot)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.WbSunny,
                    null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    todaySun?.sunrise?.atZone(zone)?.format(clockFormat) ?: "--:--",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.WbTwilight,
                    null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    todaySun?.sunset?.atZone(zone)?.format(clockFormat) ?: "--:--",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun WeatherDetailsSection(
    place: Place?,
    weather: WeatherData,
    unit: TemperatureUnit,
    localTimeText: String,
    modifier: Modifier = Modifier
) {
    val current = weather.current
    val zone = remember(place?.timezone) {
        place?.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.systemDefault()
    }

    data class Block(
        val icon: ImageVector,
        val label: String,
        val value: String,
        val sub: String? = null
    )

    val compass = current.windFromDirection?.let { direction ->
        val normalized = ((direction % 360) + 360) % 360
        val names = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        "${names[((normalized + 22.5) / 45).toInt() % 8]} ${normalized.toInt()}°"
    }
    val blocks = buildList {
        add(
            Block(
                Icons.Default.WaterDrop,
                stringResource(R.string.humidity),
                "${current.humidity?.toInt() ?: "--"}%",
                current.dewPointTemperature?.let { dew ->
                    current.temperature?.let { temp -> "Δ ${formatTemperature(temp - dew, unit)}°" }
                }
            )
        )
        add(
            Block(
                Icons.Default.Air,
                stringResource(R.string.wind),
                current.windSpeed?.let { String.format(Locale.US, "%.1f m/s", it) } ?: "--",
                compass
            )
        )
        add(
            Block(
                Icons.Default.Compress,
                stringResource(R.string.pressure),
                "${current.pressure?.toInt() ?: "--"} hPa"
            )
        )
        current.dewPointTemperature?.let { dew ->
            add(
                Block(
                    Icons.Default.Thermostat,
                    stringResource(R.string.metric_dew_point),
                    "${formatTemperature(dew, unit)}°"
                )
            )
        }
        current.cloudAreaFraction?.let { cloud ->
            add(
                Block(
                    Icons.Default.Cloud,
                    stringResource(R.string.metric_cloud_cover),
                    "${cloud.toInt()}%"
                )
            )
        }
        current.ultravioletIndexClearSky?.let { uv ->
            add(
                Block(
                    Icons.Default.WbSunny,
                    stringResource(R.string.metric_uv),
                    String.format(Locale.US, "%.1f", uv)
                )
            )
        }
        current.fogAreaFraction?.let { fog ->
            add(
                Block(
                    Icons.Default.Grain,
                    stringResource(R.string.metric_fog),
                    "${fog.toInt()}%"
                )
            )
        }
        val low = current.cloudAreaFractionLow
        val medium = current.cloudAreaFractionMedium
        val high = current.cloudAreaFractionHigh
        if (low != null && medium != null && high != null) {
            add(
                Block(
                    Icons.Default.Cloud,
                    stringResource(R.string.metric_cloud_layers),
                    "${low.toInt()}·${medium.toInt()}·${high.toInt()}%"
                )
            )
        }
        add(
            Block(
                Icons.Default.Umbrella,
                stringResource(R.string.precipitation),
                current.precipitation?.let { String.format(Locale.US, "%.1f mm", it) } ?: "--",
                current.precipitationProbability?.let { probability ->
                    "${probability.roundToInt()}%"
                }
            )
        )
        weather.hourly.firstOrNull()?.windGustSpeed?.let { gust ->
            add(
                Block(
                    Icons.Default.Air,
                    stringResource(R.string.metric_gust),
                    String.format(Locale.US, "%.1f m/s", gust)
                )
            )
        }
        add(
            Block(
                Icons.Default.Schedule,
                stringResource(R.string.local_time),
                localTimeText
            )
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SunriseBlock(place = place, zone = zone, modifier = Modifier.fillMaxWidth())
        blocks.chunked(2).forEach { rowBlocks ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowBlocks.forEach { block ->
                    DetailTile(
                        icon = block.icon,
                        label = block.label,
                        value = block.value,
                        sub = block.sub,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowBlocks.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastSection(hourly: List<HourlyForecast>, unit: TemperatureUnit, modifier: Modifier = Modifier) {
    if (hourly.isEmpty()) return

    val colors = WeatherTheme.colors
    val scheme = MaterialTheme.colorScheme
    val appLocale = LocalConfiguration.current.locales[0]
    val textMeasurer = rememberTextMeasurer()
    val scrollState = rememberScrollState()
    val chartScope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val slotWidth = 44.dp
    val chartHeight = 200.dp
    val detailRows = buildList {
        if (hourly.any { it.precipitationProbability != null }) {
            add(Icons.Default.WaterDrop to { hour: HourlyForecast ->
                hour.precipitationProbability?.let { "${it.roundToInt()}%" }
            })
        }
        if (hourly.any { it.thunderProbability != null }) {
            add(Icons.Default.Thunderstorm to { hour: HourlyForecast ->
                hour.thunderProbability?.let { "${it.roundToInt()}%" }
            })
        }
        if (hourly.any { it.windGustSpeed != null }) {
            add(Icons.Default.Air to { hour: HourlyForecast ->
                hour.windGustSpeed?.let { String.format(Locale.US, "%.1f", it) }
            })
        }
        if (hourly.any { it.ultravioletIndexClearSky != null }) {
            add(Icons.Default.WbSunny to { hour: HourlyForecast ->
                hour.ultravioletIndexClearSky?.let { String.format(Locale.US, "%.1f", it) }
            })
        }
        if (hourly.any { it.cloudAreaFraction != null }) {
            add(Icons.Default.Cloud to { hour: HourlyForecast ->
                hour.cloudAreaFraction?.let { "${it.toInt()}%" }
            })
        }
        if (hourly.any { it.dewPointTemperature != null }) {
            add(Icons.Default.Thermostat to { hour: HourlyForecast ->
                hour.dewPointTemperature?.let { "${formatTemperature(it, unit)}°" }
            })
        }
        if (hourly.any { it.fogAreaFraction != null }) {
            add(Icons.Default.Grain to { hour: HourlyForecast ->
                hour.fogAreaFraction?.let { "${it.toInt()}%" }
            })
        }
        if (hourly.any { it.precipitationAmountMin != null || it.precipitationAmountMax != null }) {
            add(null to { hour: HourlyForecast ->
                val min = hour.precipitationAmountMin
                val max = hour.precipitationAmountMax
                if (min != null && max != null) {
                    String.format(Locale.US, "%.1f-%.1f", min, max)
                } else {
                    null
                }
            })
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = stringResource(R.string.forecast_hourly), style = WeatherTheme.typography.headlineLarge, color = colors.textPrimary)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(WeatherTheme.shapes.CardAlt)
                .background(scheme.secondaryContainer)
        ) {
            Column {
            Box(modifier = Modifier.horizontalScroll(scrollState)) {
                Canvas(
                    modifier = Modifier
                        .width(slotWidth * hourly.size.toFloat())
                        .height(chartHeight)
                        .padding(vertical = 14.dp)
                ) {
                    val slot = size.width / hourly.size
                    val temps = hourly.map { it.temperature ?: 0.0 }
                    val minTemp = temps.min()
                    val maxTemp = temps.max()
                    val tempSpan = (maxTemp - minTemp).coerceAtLeast(1.0)
                    val curveTop = 26.dp.toPx()
                    val curveBottom = size.height - 78.dp.toPx()
                    val points = temps.mapIndexed { index, temp ->
                        Offset(
                            x = slot * (index + 0.5f),
                            y = curveBottom - ((temp - minTemp) / tempSpan * (curveBottom - curveTop)).toFloat()
                        )
                    }

                    val curve = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (index in 1 until points.size) {
                            val previous = points[index - 1]
                            val current = points[index]
                            val midX = (previous.x + current.x) / 2f
                            cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
                        }
                    }
                    val area = Path().apply {
                        addPath(curve)
                        lineTo(points.last().x, curveBottom)
                        lineTo(points.first().x, curveBottom)
                        close()
                    }

                    drawPath(
                        path = area,
                        brush = Brush.verticalGradient(
                            colors = listOf(scheme.onSecondaryContainer.copy(alpha = 0.25f), Color.Transparent),
                            startY = curveTop,
                            endY = curveBottom
                        )
                    )
                    drawPath(
                        path = curve,
                        color = scheme.onSecondaryContainer,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val maxPrecip = hourly.maxOf { it.precipitation ?: 0.0 }.coerceAtLeast(0.1)
                    val barBottom = size.height - 28.dp.toPx()
                    val barMaxHeight = 22.dp.toPx()

                    points.forEachIndexed { index, point ->
                        drawCircle(color = scheme.onSecondaryContainer, radius = 2.5.dp.toPx(), center = point)

                        val precip = hourly[index].precipitation ?: 0.0
                        if (precip > 0.0) {
                            val barHeight = (precip / maxPrecip * barMaxHeight).toFloat().coerceAtLeast(2.dp.toPx())
                            drawRoundRect(
                                color = scheme.primary.copy(alpha = 0.7f),
                                topLeft = Offset(point.x - 3.dp.toPx(), barBottom - barHeight),
                                size = Size(6.dp.toPx(), barHeight),
                                cornerRadius = CornerRadius(3.dp.toPx())
                            )
                        }

                        if (index % 3 == 0) {
                            val tempLabel = textMeasurer.measure(
                                "${formatTemperature(temps[index], unit)}°",
                                TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = scheme.onSecondaryContainer)
                            )
                            drawText(
                                textLayoutResult = tempLabel,
                                topLeft = Offset(point.x - tempLabel.size.width / 2f, point.y - 20.dp.toPx())
                            )

                            val hourLabel = textMeasurer.measure(
                                hourly[index].time.atZone(ZoneId.systemDefault())
                                    .format(DateTimeFormatter.ofPattern("HH:mm", appLocale)),
                                TextStyle(fontSize = 10.sp, color = scheme.onSecondaryContainer.copy(alpha = 0.7f))
                            )
                            drawText(
                                textLayoutResult = hourLabel,
                                topLeft = Offset(point.x - hourLabel.size.width / 2f, size.height - 18.dp.toPx())
                            )
                        }
                    }
                }
            }
            if (detailRows.isNotEmpty()) {
                Box(modifier = Modifier.horizontalScroll(scrollState)) {
                    Column(
                        modifier = Modifier
                            .width(slotWidth * hourly.size.toFloat())
                            .padding(bottom = 10.dp)
                    ) {
                        detailRows.forEach { (icon, valueOf) ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                hourly.forEach { hour ->
                                    Box(
                                        modifier = Modifier.width(slotWidth),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        valueOf(hour)?.let { value ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                if (icon != null) {
                                                    Icon(
                                                        icon,
                                                        contentDescription = null,
                                                        tint = scheme.onSecondaryContainer.copy(alpha = 0.7f),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                }
                                                Text(
                                                    value,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = scheme.onSecondaryContainer.copy(alpha = 0.8f),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
            if (scrollState.canScrollBackward) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.surface.copy(alpha = 0.85f))
                        .clickable {
                            chartScope.launch { scrollState.animateScrollBy(-slotWidth.value * density * 3f) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = scheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            if (scrollState.canScrollForward) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(scheme.surface.copy(alpha = 0.85f))
                        .clickable {
                            chartScope.launch { scrollState.animateScrollBy(slotWidth.value * density * 3f) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = scheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyForecastSection(daily: List<DailyForecast>, unit: TemperatureUnit, modifier: Modifier = Modifier) {
    if (daily.isEmpty()) return

    val colors = WeatherTheme.colors
    val scheme = MaterialTheme.colorScheme
    val appLocale = LocalConfiguration.current.locales[0]
    val weekMin = daily.mapNotNull { it.tempMin }.minOrNull() ?: 0.0
    val weekMax = daily.mapNotNull { it.tempMax }.maxOrNull() ?: 1.0
    val span = (weekMax - weekMin).coerceAtLeast(1.0)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = stringResource(R.string.forecast_daily), style = WeatherTheme.typography.headlineLarge, color = colors.textPrimary)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            daily.forEachIndexed { index, day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(WeatherTheme.shapes.Pill)
                        .background(scheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.width(52.dp)) {
                        Text(
                            text = if (index == 0) {
                                stringResource(R.string.today)
                            } else {
                                day.date.format(DateTimeFormatter.ofPattern("EEE", appLocale))
                            },
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                        val precipitation = day.precipitationTotal
                        if (precipitation != null && precipitation > 0.0) {
                            Text(
                                text = "${precipitation.roundToInt()} mm",
                                fontSize = 9.sp,
                                color = scheme.tertiary,
                                maxLines = 1
                            )
                        }
                    }

                    Icon(
                        painter = painterResource(day.condition.iconRes()),
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(22.dp)
                    )

                    Canvas(modifier = Modifier.weight(1f).height(10.dp)) {
                        val trackHeight = 6.dp.toPx()
                        val top = (size.height - trackHeight) / 2f
                        drawRoundRect(
                            color = scheme.outlineVariant.copy(alpha = 0.35f),
                            topLeft = Offset(0f, top),
                            size = Size(size.width, trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2f)
                        )
                        val startFraction = ((day.tempMin ?: weekMin) - weekMin) / span
                        val endFraction = ((day.tempMax ?: weekMax) - weekMin) / span
                        val left = (startFraction * size.width).toFloat()
                        val right = (endFraction * size.width).toFloat()
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(scheme.primary, scheme.tertiary)),
                            topLeft = Offset(left, top),
                            size = Size((right - left).coerceAtLeast(8.dp.toPx()), trackHeight),
                            cornerRadius = CornerRadius(trackHeight / 2f)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatTemperature(day.tempMin, unit)}°",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${formatTemperature(day.tempMax, unit)}°",
                            fontSize = 13.sp,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeTileMap(
    lat: Double,
    lon: Double,
    placeName: String,
    initialZoom: Float,
    baseTileUrl: String,
    customUrl: String,
    precipPoints: List<PrecipitationPoint> = emptyList(),
    precipHour: Int = 0,
    isInteractive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val tileSizePx = 256.0 * density
    val appContext = LocalContext.current.applicationContext

    var viewportPx by remember { mutableStateOf(IntSize.Zero) }
    var isLoadingTiles by remember { mutableStateOf(false) }
    var zoomFloat by remember(lat, lon) { mutableFloatStateOf(initialZoom) }
    var worldX by remember(lat, lon) { mutableDoubleStateOf(mercatorX(lon)) }
    var worldY by remember(lat, lon) { mutableDoubleStateOf(mercatorY(lat)) }

    val tileCache = remember { mutableStateMapOf<String, ImageBitmap>() }
    val inFlight = remember(customUrl, baseTileUrl) { mutableSetOf<String>() }

    val rawUrl = customUrl.ifBlank { baseTileUrl }
    val isCustom = customUrl.isNotBlank()
    val isGaode = !isCustom && rawUrl.contains("autonavi")
    val isOsm = !isCustom && rawUrl.contains("openstreetmap")
    val isGoogle = !isCustom && rawUrl.contains("google")

    val watermark = when {
        isCustom -> stringResource(R.string.custom_api)
        isGoogle -> stringResource(R.string.provider_google_maps)
        isOsm -> stringResource(R.string.provider_osm)
        isGaode -> stringResource(R.string.provider_gaode)
        else -> stringResource(R.string.map_data)
    }

    val textMeasurer = rememberTextMeasurer()
    val animatedHour by animateFloatAsState(
        targetValue = precipHour.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "PrecipHour"
    )

    LaunchedEffect(rawUrl, appContext) {
        val failedAt = mutableMapOf<String, Long>()
        while (true) {
            val urls = visibleTileUrls(
                zoom = zoomFloat,
                worldX = worldX,
                worldY = worldY,
                viewport = viewportPx,
                tilePx = tileSizePx,
                template = rawUrl,
                gaodeRoad = isGaode
            )
            val now = System.currentTimeMillis()
            val pending = urls.filter { url ->
                url !in tileCache && url !in inFlight &&
                    (failedAt[url]?.let { now - it > TILE_RETRY_DELAY_MS } ?: true)
            }
            val cachedPending = pending.filter { MapTileClient.isCached(appContext, rawUrl, it) }
            val networkPending = pending.filterNot { it in cachedPending }
            val freeSlots = TILE_MAX_CONCURRENT - inFlight.size
            (cachedPending.take(TILE_PREFETCH_CONCURRENT) +
                networkPending.take(freeSlots.coerceAtLeast(0))).forEach { url ->
                inFlight.add(url)
                launch {
                    val bitmap = runCatching { MapTileClient.bitmap(appContext, url, rawUrl) }.getOrNull()
                    if (bitmap != null) {
                        tileCache[url] = bitmap
                        failedAt.remove(url)
                    } else {
                        failedAt[url] = System.currentTimeMillis()
                    }
                    inFlight.remove(url)
                    if (tileCache.size > TILE_CACHE_LIMIT) {
                        val visible = visibleTileUrls(
                            zoom = zoomFloat,
                            worldX = worldX,
                            worldY = worldY,
                            viewport = viewportPx,
                            tilePx = tileSizePx,
                            template = rawUrl,
                            gaodeRoad = isGaode
                        ).toSet()
                        tileCache.keys
                            .filter { it !in visible }
                            .take(tileCache.size - TILE_CACHE_TARGET)
                            .forEach { tileCache.remove(it) }
                    }
                }
            }
            isLoadingTiles = pending.isNotEmpty() || inFlight.isNotEmpty()
            delay(TILE_POLL_INTERVAL_MS)
        }
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .background(Color(0xFF161616))
            .let {
                if (isInteractive) {
                    it.pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoomFactor, _ ->
                            val next = (zoomFloat + log2Of(zoomFactor)).coerceIn(3f, 19f)
                            zoomFloat = next
                            val worldSize = tileSizePx * 2.0.pow(next.toDouble())
                            worldX -= pan.x.toDouble() / worldSize
                            worldY -= pan.y.toDouble() / worldSize
                        }
                    }
                } else it
            }
            .onSizeChanged { viewportPx = it }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val vp = viewportPx
            if (vp == IntSize.Zero) return@Canvas

            val zoomInt = floor(zoomFloat).toInt().coerceIn(0, 21)
            val tilesPerEdge = 1 shl zoomInt
            val worldPixel = tileSizePx * 2.0.pow(zoomFloat.toDouble())
            val centerX = vp.width / 2.0
            val centerY = vp.height / 2.0

            val minMercatorX = worldX - centerX / worldPixel
            val minMercatorY = worldY - centerY / worldPixel
            val maxMercatorX = worldX + (vp.width / 2.0) / worldPixel
            val maxMercatorY = worldY + (vp.height / 2.0) / worldPixel

            val startCol = floor(minMercatorX * tilesPerEdge).toInt() - 1
            val endCol = floor(maxMercatorX * tilesPerEdge).toInt() + 1
            val startRow = floor(minMercatorY * tilesPerEdge).toInt() - 1
            val endRow = floor(maxMercatorY * tilesPerEdge).toInt() + 1

            fun paintBitmap(
                bitmap: ImageBitmap,
                srcOffset: IntOffset,
                srcSize: IntSize,
                left: Double,
                top: Double,
                sizePx: Double
            ) {
                val scale = (sizePx / srcSize.width).toFloat().coerceAtLeast(0f)
                withTransform({
                    translate(left.toFloat(), top.toFloat())
                    scale(scale, scale, Offset.Zero)
                }) {
                    drawImage(bitmap, srcOffset = srcOffset, srcSize = srcSize)
                }
            }

            fun paintTile(
                template: String,
                z: Int,
                x: Int,
                y: Int,
                left: Double,
                top: Double,
                sizePx: Double,
                depth: Int
            ) {
                val perEdge = 1 shl z
                if (y < 0 || y >= perEdge) return
                val bitmap = tileCache[buildTileUrl(template, z, x.mod(perEdge), y, isGaode, isOsm)]
                if (bitmap != null) {
                    paintBitmap(bitmap, IntOffset.Zero, IntSize(bitmap.width, bitmap.height), left, top, sizePx)
                    return
                }
                if (depth >= 3) return

                if (z > 0) {
                    val parentX = x.floorDiv(2)
                    val parentY = y.floorDiv(2)
                    val parent = tileCache[buildTileUrl(template, z - 1, parentX, parentY, isGaode, isOsm)]
                    if (parent != null) {
                        val half = parent.width / 2
                        paintBitmap(
                            parent,
                            IntOffset((x % 2) * half, (y % 2) * half),
                            IntSize(half, half),
                            left,
                            top,
                            sizePx
                        )
                        return
                    }
                }

                for (qy in 0..1) {
                    for (qx in 0..1) {
                        paintTile(
                            template,
                            z + 1,
                            x * 2 + qx,
                            y * 2 + qy,
                            left + qx * sizePx / 2.0,
                            top + qy * sizePx / 2.0,
                            sizePx / 2.0,
                            depth + 1
                        )
                    }
                }
            }

            drawRect(Color(0xFF161616))

            for (r in startRow..endRow) {
                if (r < 0 || r >= tilesPerEdge) continue
                for (c in startCol..endCol) {
                    val wrappedC = c.mod(tilesPerEdge)
                    val left = centerX + (c.toDouble() / tilesPerEdge - worldX) * worldPixel
                    val top = centerY + (r.toDouble() / tilesPerEdge - worldY) * worldPixel
                    val sizePx = worldPixel / tilesPerEdge

                    paintTile(rawUrl, zoomInt, wrappedC, r, left, top, sizePx, 0)
                    if (isGaode) {
                        paintTile(buildRoadUrl(zoomInt, wrappedC, r), zoomInt, wrappedC, r, left, top, sizePx, 0)
                    }
                }
            }

            if (precipPoints.isNotEmpty()) {
                val placeX = centerX + (mercatorX(lon) - worldX) * worldPixel
                val placeY = centerY + (mercatorY(lat) - worldY) * worldPixel
                val metersPerWorldPixel = 40_075_016.686 * cos(Math.toRadians(lat)) / worldPixel
                val rangeRadius = (PRECIP_GRID_RADIUS_KM * 1000.0 / metersPerWorldPixel).toFloat()
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = rangeRadius,
                    center = Offset(placeX.toFloat(), placeY.toFloat()),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                    )
                )
            }

            if (precipPoints.isNotEmpty()) {
                val samples = precipPoints.map { point ->
                    Triple(
                        centerX + (mercatorX(point.longitude) - worldX) * worldPixel,
                        centerY + (mercatorY(point.latitude) - worldY) * worldPixel,
                        point.hourlyMm
                    )
                }
                if (samples.size >= 2) {
                    val spacing = hypot(
                        samples[1].first - samples[0].first,
                        samples[1].second - samples[0].second
                    )
                    val sigma = spacing.coerceAtLeast(24.0)
                    val sigma2 = 2.0 * sigma * sigma
                    val lastHour = PRECIP_GRID_HOURS - 1
                    val h0 = floor(animatedHour).toInt().coerceIn(0, lastHour)
                    val h1 = (h0 + 1).coerceAtMost(lastHour)
                    val fraction = (animatedHour - h0).coerceIn(0f, 1f)

                    val values = samples.map { (_, _, hourlyMm) ->
                        val v0 = hourlyMm.getOrNull(h0) ?: 0.0
                        val v1 = hourlyMm.getOrNull(h1) ?: 0.0
                        v0 + (v1 - v0) * fraction
                    }

                    val cols = (size.width / 8f).toInt().coerceIn(160, 384)
                    val rows = (cols * size.height / size.width).toInt().coerceAtLeast(90)
                    val stepX = size.width / cols
                    val stepY = size.height / rows

                    val weightsX = Array(samples.size) { index ->
                        FloatArray(cols) { col ->
                            val dx = ((col + 0.5f) * stepX).toDouble() - samples[index].first
                            exp(-(dx * dx) / sigma2).toFloat()
                        }
                    }
                    val weightsY = Array(samples.size) { index ->
                        FloatArray(rows) { row ->
                            val dy = ((row + 0.5f) * stepY).toDouble() - samples[index].second
                            exp(-(dy * dy) / sigma2).toFloat()
                        }
                    }
                    val sampleValues = FloatArray(samples.size) { values[it].toFloat() }

                    val pixels = IntArray(cols * rows)
                    for (row in 0 until rows) {
                        val wy = worldY + (((row + 0.5f) * stepY).toDouble() - centerY) / worldPixel
                        for (col in 0 until cols) {
                            var weightSum = 0f
                            var valueSum = 0f
                            var maxWeight = 0f
                            for (index in samples.indices) {
                                val weight = weightsX[index][col] * weightsY[index][row]
                                weightSum += weight
                                valueSum += weight * sampleValues[index]
                                if (weight > maxWeight) maxWeight = weight
                            }
                            val average = if (weightSum > 0f) valueSum / weightSum else 0f
                            val wx = worldX + (((col + 0.5f) * stepX).toDouble() - centerX) / worldPixel
                            val noise = (1.0 + 0.35 * sin(wx * 7000.0) * sin(wy * 9000.0 + wx * 3000.0)).toFloat()
                            val value = average * maxWeight * noise
                            if (value >= 0.08f) {
                                pixels[row * cols + col] = radarColor(value.toDouble()).toArgb()
                            }
                        }
                    }
                    drawImage(
                        image = Bitmap.createBitmap(pixels, cols, rows, Bitmap.Config.ARGB_8888).asImageBitmap(),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                        filterQuality = FilterQuality.Low
                    )

                    val from = precipCentroid(samples, h0)
                    val to = precipCentroid(samples, h1)
                    if (from != null && to != null && h1 != h0) {
                        val dx = to.x - from.x
                        val dy = to.y - from.y
                        if (hypot(dx.toDouble(), dy.toDouble()).toFloat() > 12.dp.toPx()) {
                            val tip = Offset(from.x + dx * 1.6f, from.y + dy * 1.6f)
                            drawLine(Color.Black.copy(alpha = 0.35f), from, tip, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                            drawLine(Color.White, from, tip, strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            val angle = atan2(dy.toDouble(), dx.toDouble())
                            val headLength = 10.dp.toPx().toDouble()
                            listOf(angle + PI * 0.8, angle - PI * 0.8).forEach { headAngle ->
                                drawLine(
                                    Color.White,
                                    tip,
                                    Offset(
                                        (tip.x + headLength * cos(headAngle)).toFloat(),
                                        (tip.y + headLength * sin(headAngle)).toFloat()
                                    ),
                                    strokeWidth = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            val pinX = centerX + (mercatorX(lon) - worldX) * worldPixel
            val pinY = centerY + (mercatorY(lat) - worldY) * worldPixel
            val pinRadius = 7.dp.toPx()
            drawCircle(Color(0xFFFF5722), radius = pinRadius, center = Offset(pinX.toFloat(), pinY.toFloat()))
            drawCircle(
                Color.White,
                radius = pinRadius,
                center = Offset(pinX.toFloat(), pinY.toFloat()),
                style = Stroke(width = 2.dp.toPx())
            )

            if (placeName.isNotBlank()) {
                val label = textMeasurer.measure(
                    placeName,
                    TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                )
                val boxLeft = pinX + 12.dp.toPx()
                val boxTop = pinY - 20.dp.toPx()
                val boxWidth = label.size.width + 20.dp.toPx()
                val boxHeight = label.size.height + 8.dp.toPx()
                drawRoundRect(
                    color = Color(0xDA16141A),
                    topLeft = Offset(boxLeft.toFloat(), boxTop.toFloat()),
                    size = Size(boxWidth.toFloat(), boxHeight.toFloat()),
                    cornerRadius = CornerRadius(boxHeight / 2f)
                )
                drawText(
                    label,
                    topLeft = Offset(
                        (boxLeft + 10.dp.toPx()).toFloat(),
                        (boxTop + 4.dp.toPx()).toFloat()
                    )
                )
            }

            val mark = textMeasurer.measure(
                watermark,
                TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.8f))
            )
            val markPadding = 6.dp.toPx()
            val markBoxWidth = mark.size.width + 12.dp.toPx()
            val markBoxHeight = mark.size.height + 4.dp.toPx()
            val markLeft = vp.width - markPadding - markBoxWidth
            val markTop = vp.height - markPadding - markBoxHeight
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.4f),
                topLeft = Offset(markLeft, markTop),
                size = Size(markBoxWidth, markBoxHeight),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            drawText(
                mark,
                topLeft = Offset(markLeft + markPadding, markTop + 2.dp.toPx())
            )
        }

        AnimatedVisibility(
            visible = isLoadingTiles,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(WeatherTheme.shapes.Pill)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(6.dp)
            ) {
                LoadingIndicator(modifier = Modifier.size(18.dp), color = Color.White)
            }
        }
    }
}

private const val TILE_MAX_CONCURRENT = 8
private const val TILE_PREFETCH_CONCURRENT = 24
private const val TILE_CACHE_LIMIT = 256
private const val TILE_CACHE_TARGET = 200
private const val TILE_RETRY_DELAY_MS = 4_000L
private const val TILE_POLL_INTERVAL_MS = 150L

private fun radarColor(mm: Double): Color {
    val base = when {
        mm < 0.5 -> Color(0xFF81D4FA)
        mm < 1.0 -> Color(0xFF4CAF50)
        mm < 2.5 -> Color(0xFFFFEB3B)
        mm < 5.0 -> Color(0xFFFF9800)
        mm < 10.0 -> Color(0xFFF44336)
        else -> Color(0xFF9C27B0)
    }
    return base.copy(alpha = (0.62f + 0.06f * mm.toFloat()).coerceIn(0.62f, 0.92f))
}

private fun precipCentroid(
    samples: List<Triple<Double, Double, List<Double?>>>,
    hour: Int
): Offset? {
    var weight = 0.0
    var x = 0.0
    var y = 0.0
    samples.forEach { (sampleX, sampleY, hourlyMm) ->
        val value = hourlyMm.getOrNull(hour) ?: 0.0
        if (value > 0.0) {
            weight += value
            x += sampleX * value
            y += sampleY * value
        }
    }
    return if (weight > 0.0) Offset((x / weight).toFloat(), (y / weight).toFloat()) else null
}

private fun mercatorX(longitude: Double): Double = (longitude + 180.0) / 360.0

private fun mercatorY(latitude: Double): Double {
    val latRad = latitude * PI / 180.0
    return (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0
}

private fun log2Of(zoomFactor: Float): Float =
    (ln(zoomFactor.toDouble()) / ln(2.0)).toFloat()

private fun buildTileUrl(
    template: String,
    zoom: Int,
    column: Int,
    row: Int,
    gaode: Boolean,
    osm: Boolean
): String {
    val subdomain = when {
        osm -> arrayOf("a", "b", "c")[abs(column + row) % 3]
        gaode -> ((abs(column + row) % 4) + 1).toString()
        else -> (abs(column + row) % 4).toString()
    }
    return template.replace("{x}", column.toString())
        .replace("{y}", row.toString())
        .replace("{z}", zoom.toString())
        .replace("{s}", subdomain)
}

private fun buildRoadUrl(zoom: Int, column: Int, row: Int): String =
    "https://webst0${((abs(column + row) % 4) + 1)}.is.autonavi.com/" +
        "appmaptile?lang=zh_cn&size=1&scale=1&style=8&x=$column&y=$row&z=$zoom"

private fun visibleTileUrls(
    zoom: Float,
    worldX: Double,
    worldY: Double,
    viewport: IntSize,
    tilePx: Double,
    template: String,
    gaodeRoad: Boolean
): List<String> {
    if (viewport == IntSize.Zero) return emptyList()
    val zoomInt = floor(zoom).toInt().coerceIn(0, 21)
    val tilesPerEdge = 1 shl zoomInt
    val worldPixel = tilePx * 2.0.pow(zoom.toDouble())
    val minMercatorX = worldX - viewport.width / 2.0 / worldPixel
    val minMercatorY = worldY - viewport.height / 2.0 / worldPixel
    val maxMercatorX = worldX + viewport.width / 2.0 / worldPixel
    val maxMercatorY = worldY + viewport.height / 2.0 / worldPixel

    val startCol = floor(minMercatorX * tilesPerEdge).toInt() - 1
    val endCol = floor(maxMercatorX * tilesPerEdge).toInt() + 1
    val startRow = floor(minMercatorY * tilesPerEdge).toInt() - 1
    val endRow = floor(maxMercatorY * tilesPerEdge).toInt() + 1

    val gaode = template.contains("autonavi")
    val osm = template.contains("openstreetmap")

    return buildList {
        for (r in startRow..endRow) {
            if (r < 0 || r >= tilesPerEdge) continue
            for (c in startCol..endCol) {
                val wrappedC = c.mod(tilesPerEdge)
                add(buildTileUrl(template, zoomInt, wrappedC, r, gaode, osm))
                if (gaodeRoad) add(buildRoadUrl(zoomInt, wrappedC, r))
            }
        }
    }
}

@Composable
private fun MapPreviewCard(
    place: Place?,
    customUrl: String,
    activeTileUrl: String,
    precipPoints: List<PrecipitationPoint>,
    precipHour: Int,
    hourLabel: String,
    hasPrecipitation: Boolean,
    onPrecipHourChanged: (Int) -> Unit,
    onExpand: () -> Unit
) {
    val colors = WeatherTheme.colors
    val lat = place?.latitude ?: 39.886
    val lon = place?.longitude ?: 116.6556

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(WeatherTheme.shapes.Card)
            .background(colors.cardBg)
            .border(1.dp, colors.borderBase, WeatherTheme.shapes.Card)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = stringResource(R.string.map_title), style = WeatherTheme.typography.headlineMedium, color = colors.textPrimary)
                Text(text = stringResource(R.string.map_tap_hint), fontSize = 12.sp, color = colors.textSecondary)
            }
            Icon(imageVector = Icons.Default.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val mapHeight = (maxWidth * 0.4f).coerceIn(240.dp, 380.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mapHeight)
                    .clip(WeatherTheme.shapes.Input)
                    .border(1.dp, colors.borderBase, WeatherTheme.shapes.Input)
                    .bounceClickable(onClick = onExpand)
            ) {
                NativeTileMap(
                    lat = lat,
                    lon = lon,
                    placeName = place?.displayName ?: "",
                    initialZoom = 10f,
                    baseTileUrl = activeTileUrl,
                    customUrl = customUrl,
                    precipPoints = precipPoints,
                    precipHour = precipHour,
                    isInteractive = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        AnimatedVisibility(
            visible = precipPoints.isNotEmpty(),
            enter = expandVertically(AppMotion.spatialSpec()) + fadeIn(),
            exit = shrinkVertically(AppMotion.spatialSpec()) + fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PrecipitationHourSlider(
                    hour = precipHour,
                    hourLabel = hourLabel,
                    hasPrecipitation = hasPrecipitation,
                    onHourChanged = onPrecipHourChanged
                )
                PrecipitationLegend()
            }
        }
    }
}

@Composable
private fun PrecipitationHourSlider(
    hour: Int,
    hourLabel: String,
    hasPrecipitation: Boolean,
    onHourChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WaterDrop,
                contentDescription = null,
                tint = scheme.tertiary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = stringResource(R.string.precip_view_label),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = WeatherTheme.colors.textSecondary,
                maxLines = 1
            )
            val sliderState = remember { SliderState(hour.toFloat(), 4, 0f..5f) }
            LaunchedEffect(hour) {
                if (kotlin.math.abs(sliderState.value - hour.toFloat()) > 0.01f) {
                    sliderState.value = hour.toFloat()
                }
            }
            Slider(
                state = sliderState,
                onValueChange = { onHourChanged(it.roundToInt()) },
                modifier = Modifier.weight(1f)
            )
            Text(
                text = hourLabel,
                style = WeatherTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = WeatherTheme.colors.textSecondary,
                maxLines = 1,
                modifier = Modifier.widthIn(min = 40.dp)
            )
        }
        if (!hasPrecipitation) {
            Text(
                text = stringResource(R.string.precip_none),
                fontSize = 10.sp,
                color = WeatherTheme.colors.textSecondary,
                modifier = Modifier.padding(start = 20.dp)
            )
        }
    }
}

@Composable
private fun PrecipitationLegend(modifier: Modifier = Modifier) {
    val bands = listOf(
        0.25 to R.string.precip_band_1,
        0.75 to R.string.precip_band_2,
        1.75 to R.string.precip_band_3,
        3.75 to R.string.precip_band_4,
        7.5 to R.string.precip_band_5,
        12.0 to R.string.precip_band_6
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.precip_legend_title),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = WeatherTheme.colors.textSecondary
        )
        bands.chunked(3).forEach { rowBands ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                rowBands.forEach { (mm, labelRes) ->
                    LegendEntry(mm = mm, label = stringResource(labelRes))
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val rangeColor = WeatherTheme.colors.textSecondary
            Canvas(modifier = Modifier.size(14.dp)) {
                drawCircle(
                    color = rangeColor,
                    radius = size.minDimension / 2f - 1.dp.toPx(),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
                    )
                )
            }
            Text(
                text = stringResource(R.string.precip_legend_range),
                fontSize = 10.sp,
                color = WeatherTheme.colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LegendEntry(mm: Double, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(radarColor(mm).copy(alpha = 0.85f))
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = WeatherTheme.colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ExpandedMapOverlay(
    place: Place?,
    customUrl: String,
    activeTileUrl: String,
    precipPoints: List<PrecipitationPoint>,
    precipHour: Int,
    hourLabel: String,
    hasPrecipitation: Boolean,
    onPrecipHourChanged: (Int) -> Unit,
    onClose: () -> Unit
) {
    val colors = WeatherTheme.colors
    val lat = place?.latitude ?: 39.886
    val lon = place?.longitude ?: 116.6556

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF161616))) {
        NativeTileMap(
            lat = lat,
            lon = lon,
            placeName = place?.displayName ?: "",
            initialZoom = 12f,
            baseTileUrl = activeTileUrl,
            customUrl = customUrl,
            precipPoints = precipPoints,
            precipHour = precipHour,
            isInteractive = true,
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp)
                .clip(WeatherTheme.shapes.Pill)
                .background(colors.cardBg.copy(alpha = 0.92f))
                .border(1.dp, colors.borderBase, WeatherTheme.shapes.Pill)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.map_close), tint = colors.textPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = place?.displayName ?: "", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                Text(text = "${place?.latitude ?: 0.0}, ${place?.longitude ?: 0.0}", fontSize = 11.sp, color = colors.textSecondary)
            }
        }

        AnimatedVisibility(
            visible = precipPoints.isNotEmpty(),
            enter = expandVertically(AppMotion.spatialSpec()) + fadeIn(),
            exit = shrinkVertically(AppMotion.spatialSpec()) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .clip(WeatherTheme.shapes.Card)
                    .background(colors.cardBg.copy(alpha = 0.94f))
                    .border(1.dp, colors.borderBase, WeatherTheme.shapes.Card)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                PrecipitationHourSlider(
                    hour = precipHour,
                    hourLabel = hourLabel,
                    hasPrecipitation = hasPrecipitation,
                    onHourChanged = onPrecipHourChanged
                )
                PrecipitationLegend()
            }
        }
    }
}

@Composable
private fun EmptyStateCard(errorType: WeatherErrorType?, onRetry: () -> Unit) {
    val colors = WeatherTheme.colors
    val scheme = MaterialTheme.colorScheme
    val message = when (errorType) {
        WeatherErrorType.LOCATION -> stringResource(R.string.status_location_denied)
        WeatherErrorType.FETCH -> stringResource(R.string.status_fetch_failed)
        null -> stringResource(R.string.status_no_weather_info)
    }
    Column(
        modifier = Modifier.fillMaxWidth().clip(WeatherTheme.shapes.Card).background(colors.cardBg).border(1.dp, colors.borderBase, WeatherTheme.shapes.Card).padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(remember { BlobShape(lobes = 7, amplitude = 0.1f, phase = 0.8f) })
                .background(scheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Default.CloudOff, contentDescription = null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(36.dp))
        }
        Text(text = message, color = colors.textSecondary, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
        Box(modifier = Modifier.clip(WeatherTheme.shapes.Pill).background(scheme.primary).bounceClickable(onClick = onRetry).padding(horizontal = 28.dp, vertical = 14.dp)) {
            Text(text = stringResource(R.string.retry), color = scheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

private fun formatTemperature(celsius: Double?, unit: TemperatureUnit): String {
    if (celsius == null) return "--"
    val displayValue = if (unit == TemperatureUnit.FAHRENHEIT) {
        (celsius * 9 / 5) + 32
    } else {
        celsius
    }
    return displayValue.toInt().toString()
}

@Composable
private fun shareCardSnapshot(uiState: WeatherUiState): CardSnapshot {
    val current = uiState.weatherData?.current
    val place = uiState.place
    val condition = current?.condition ?: WeatherCondition.CLOUDY
    val feels = current?.apparentTemperature ?: current?.let {
        apparentTemperature(it.temperature, it.humidity, it.windSpeed)
    }
    val today = uiState.weatherData?.daily?.firstOrNull()
    val updatedZone = place?.timezone?.let { runCatching { ZoneId.of(it) }.getOrNull() }
        ?: ZoneId.systemDefault()
    val updatedTimeText = uiState.weatherData?.updatedAt
        ?.atZone(updatedZone)
        ?.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        ?: uiState.deviceTimeText.substringBeforeLast(":")
    return CardSnapshot(
        conditionIconRes = condition.iconRes(),
        placeName = place?.displayName ?: "--",
        placeMeta = listOfNotNull(place?.admin1, place?.country).joinToString(" · "),
        coordsText = String.format(Locale.US, "%.2f°, %.2f°", place?.latitude ?: 0.0, place?.longitude ?: 0.0),
        tempText = formatTemperature(current?.temperature, uiState.temperatureUnit),
        unitText = if (uiState.temperatureUnit == TemperatureUnit.CELSIUS) "°C" else "°F",
        conditionText = stringResource(condition.conditionLabelRes()),
        updatedText = stringResource(R.string.card_updated, updatedTimeText),
        feelsText = feels?.let { stringResource(R.string.feels_like, formatTemperature(it, uiState.temperatureUnit) + "°") } ?: "",
        hiLoText = if (today?.tempMax != null || today?.tempMin != null) {
            "↑${formatTemperature(today?.tempMax, uiState.temperatureUnit)}° ↓${formatTemperature(today?.tempMin, uiState.temperatureUnit)}°"
        } else {
            ""
        },
        humidityLabel = stringResource(R.string.humidity),
        humidityText = current?.humidity?.let { "${it.toInt()}%" } ?: "--",
        windLabel = stringResource(R.string.wind),
        windText = current?.windSpeed?.let { "$it m/s" } ?: "--",
        pressureLabel = stringResource(R.string.pressure),
        pressureText = current?.pressure?.let { "${it.toInt()} hPa" } ?: "--",
        scanHint = stringResource(R.string.card_scan_hint),
        copyright = stringResource(R.string.card_copyright)
    )
}
