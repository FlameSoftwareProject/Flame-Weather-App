package app.flameproject.weather.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.flameproject.weather.core.DefaultEndpoints
import app.flameproject.weather.data.local.TemperatureUnit
import app.flameproject.weather.data.local.UserPreferences
import app.flameproject.weather.data.local.UserPreferencesRepository
import app.flameproject.weather.data.local.WidgetSnapshotStore
import app.flameproject.weather.data.local.toWeatherData
import app.flameproject.weather.data.local.widgetSnapshot
import app.flameproject.weather.data.remote.MapTileClient
import app.flameproject.weather.data.repository.WeatherRepository
import app.flameproject.weather.domain.location.LocationTracker
import app.flameproject.weather.domain.model.Place
import app.flameproject.weather.domain.model.PRECIP_GRID_HOURS
import app.flameproject.weather.domain.model.PRECIP_GRID_RADIUS_KM
import app.flameproject.weather.domain.model.PrecipitationPoint
import app.flameproject.weather.domain.model.WeatherData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import app.flameproject.weather.ui.locale.apiLanguageCode
import app.flameproject.weather.ui.locale.toLocale
import app.flameproject.weather.core.WeatherAlertNotifier
import app.flameproject.weather.domain.alert.AlertAnalyzer
import app.flameproject.weather.widget.WidgetRefresh
import app.flameproject.weather.widget.updateWeatherWidgets
import java.time.Instant
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

data class WeatherUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val place: Place? = null,
    val weatherData: WeatherData? = null,
    val activeTileUrl: String = DefaultEndpoints.TILE_GAODE,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val searchResults: List<Place> = emptyList(),
    val isSearching: Boolean = false,
    val deviceTimeText: String = "",
    val localTimeText: String = "",
    val precipPoints: List<PrecipitationPoint> = emptyList(),
    val alerts: List<app.flameproject.weather.domain.model.WeatherAlert> = emptyList(),
    val errorMessage: String? = null,
    val errorType: WeatherErrorType? = null
)

enum class WeatherErrorType {
    LOCATION,
    FETCH
}

/**
 * Manages weather state, geocoding search, and multi-tier prioritized map tile reachability.
 */
class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val locationTracker: LocationTracker,
    private val appContext: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    private val probeHttpClient = OkHttpClient.Builder()
        .connectTimeout(1500, TimeUnit.MILLISECONDS)
        .readTimeout(1500, TimeUnit.MILLISECONDS)
        .build()

    private val clockLocale = MutableStateFlow(Locale.getDefault())

    init {
        startClockTicker()
        observeClockLocale()
        observePreferences()
        loadInitialLocation()
    }

    private fun observeClockLocale() {
        viewModelScope.launch {
            preferencesRepository.userPreferencesFlow.collect { prefs ->
                clockLocale.value = prefs.language.toLocale()
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            var cachedLocale: Locale? = null
            var deviceTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
            var localTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

            while (true) {
                val locale = clockLocale.value
                if (locale != cachedLocale) {
                    cachedLocale = locale
                    deviceTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", locale)
                    localTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale)
                }

                val now = ZonedDateTime.now()
                val activePlace = _uiState.value.place
                val localTime = if (activePlace?.timezone != null) {
                    runCatching {
                        now.withZoneSameInstant(java.time.ZoneId.of(activePlace.timezone))
                    }.getOrDefault(now)
                } else now

                _uiState.value = _uiState.value.copy(
                    deviceTimeText = now.format(deviceTimeFormatter),
                    localTimeText = localTime.format(localTimeFormatter)
                )
                delay(1000)
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            var previous: UserPreferences? = null
            preferencesRepository.userPreferencesFlow.collect { prefs ->
                _uiState.value = _uiState.value.copy(
                    temperatureUnit = prefs.temperatureUnit
                )
                val last = previous
                if (last != null && (
                        last.language != prefs.language ||
                            last.temperatureUnit != prefs.temperatureUnit ||
                            last.darkMode != prefs.darkMode ||
                            last.paletteSeed != prefs.paletteSeed ||
                            last.paletteStyle != prefs.paletteStyle ||
                            last.customColorHex != prefs.customColorHex ||
                            last.widgetColorMode != prefs.widgetColorMode
                        )
                ) {
                    updateWeatherWidgets(appContext)
                }
                if (last != null && last.widgetRefreshIntervalMinutes != prefs.widgetRefreshIntervalMinutes) {
                    WidgetRefresh.schedule(appContext, prefs.widgetRefreshIntervalMinutes)
                }
                previous = prefs
            }
        }
    }

    private suspend fun probeNetworkTile(customUrl: String): String = withContext(Dispatchers.IO) {
        if (customUrl.isNotBlank() && customUrl.length > 5) {
            return@withContext customUrl
        }

        val googleJob = async {
            withTimeoutOrNull(2000) {
                runCatching {
                    val req = Request.Builder().url("https://mt1.google.com/vt/lyrs=y&x=1&y=0&z=1").head().build()
                    probeHttpClient.newCall(req).execute().use { it.isSuccessful }
                }.getOrDefault(false)
            } ?: false
        }

        val osmJob = async {
            withTimeoutOrNull(2000) {
                runCatching {
                    val req = Request.Builder().url("https://tile.openstreetmap.org/0/0/0.png").head().build()
                    probeHttpClient.newCall(req).execute().use { it.isSuccessful }
                }.getOrDefault(false)
            } ?: false
        }

        val googleOk = googleJob.await()
        val osmOk = osmJob.await()

        val cachedTemplate = MapTileClient.lastTemplate(appContext)
            ?.takeIf { MapTileClient.hasCachedTiles(appContext, it) }

        when {
            googleOk -> {
                MapTileClient.rememberTemplate(appContext, DefaultEndpoints.TILE_GOOGLE)
                DefaultEndpoints.TILE_GOOGLE
            }
            osmOk -> {
                MapTileClient.rememberTemplate(appContext, DefaultEndpoints.TILE_OSM)
                DefaultEndpoints.TILE_OSM
            }
            cachedTemplate != null -> cachedTemplate
            else -> {
                MapTileClient.rememberTemplate(appContext, DefaultEndpoints.TILE_GAODE)
                DefaultEndpoints.TILE_GAODE
            }
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(isRefreshing = true)
        viewModelScope.launch {
            val job = _uiState.value.place?.let { selectPlace(it) } ?: loadInitialLocation()
            job.join()
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }

    fun loadInitialLocation(): Job {
        return viewModelScope.launch {
            // Seed from the last widget snapshot so an offline cold start still shows weather.
            val snapshot = runCatching { WidgetSnapshotStore(appContext).latest() }.getOrNull()
            if (snapshot != null && _uiState.value.weatherData == null) {
                val seeded = snapshot.toWeatherData()
                val alertsOn = runCatching {
                    preferencesRepository.userPreferencesFlow.first().alertsEnabled
                }.getOrDefault(true)
                _uiState.value = _uiState.value.copy(
                    place = snapshot.toPlace(),
                    weatherData = seeded,
                    alerts = if (alertsOn) AlertAnalyzer.analyze(seeded.hourly, Instant.now()) else emptyList(),
                    isLoading = false
                )
            }
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, errorType = null)
            val location = locationTracker.getCurrentLocation()
            if (location != null) {
                val geocodingLanguage = preferencesRepository.userPreferencesFlow.first().language.apiLanguageCode()
                val resolvedPlace = weatherRepository.resolvePlaceName(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    language = geocodingLanguage
                ).copy(isCurrentLocation = true)
                selectPlace(resolvedPlace)
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "LOCATION_FAILED",
                    errorType = WeatherErrorType.LOCATION
                )
            }
        }
    }

    fun selectPlace(place: Place): Job {
        return viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                place = place,
                isLoading = true,
                errorMessage = null,
                errorType = null,
                searchResults = emptyList(),
                isSearching = false,
                precipPoints = emptyList()
            )

            launch {
                val custom = preferencesRepository.userPreferencesFlow.first().customMapTileUrl
                val bestTile = probeNetworkTile(custom)
                _uiState.value = _uiState.value.copy(activeTileUrl = bestTile)
            }

            loadPrecipitationGrid(place)

            runCatching {
                val weather = weatherRepository.fetchWeather(place)
                _uiState.value = _uiState.value.copy(
                    weatherData = weather,
                    isLoading = false,
                    errorMessage = null,
                    errorType = null
                )
                val alertsOn = preferencesRepository.userPreferencesFlow.first().alertsEnabled
                val analyzed = if (alertsOn) {
                    AlertAnalyzer.analyze(weather.hourly, Instant.now())
                } else {
                    emptyList()
                }
                _uiState.value = _uiState.value.copy(alerts = analyzed)
                if (alertsOn) {
                    WeatherAlertNotifier.notifyNew(appContext, analyzed)
                }
                // Seed the legend from the main response until grid samples arrive.
                if (_uiState.value.precipPoints.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        precipPoints = listOf(
                            PrecipitationPoint(
                                latitude = place.latitude,
                                longitude = place.longitude,
                                hourlyMm = weather.hourly.take(PRECIP_GRID_HOURS).map { it.precipitation }
                            )
                        )
                    )
                }
                WidgetSnapshotStore(appContext).save(widgetSnapshot(place, weather))
                updateWeatherWidgets(appContext)
            }.onFailure { error ->
                val keepData = _uiState.value.weatherData != null &&
                    _uiState.value.place?.latitude == place.latitude &&
                    _uiState.value.place?.longitude == place.longitude
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    weatherData = if (keepData) _uiState.value.weatherData else null,
                    errorMessage = error.localizedMessage ?: "Network connection failed",
                    errorType = WeatherErrorType.FETCH
                )
            }
        }
    }

    fun searchCity(query: String, language: String) {
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _uiState.value = _uiState.value.copy(searchResults = emptyList(), isSearching = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            _uiState.value = _uiState.value.copy(isSearching = true)
            val results = weatherRepository.searchCity(query, language)
            _uiState.value = _uiState.value.copy(
                searchResults = results,
                isSearching = false
            )
        }
    }

    private fun loadPrecipitationGrid(place: Place) {
        viewModelScope.launch {
            try {
                weatherRepository.fetchPrecipitationGridFlow(
                    center = place,
                    radiusKm = PRECIP_GRID_RADIUS_KM,
                    hours = PRECIP_GRID_HOURS
                ).collect { points ->
                    val current = _uiState.value.place
                    if (current?.latitude == place.latitude && current?.longitude == place.longitude) {
                        _uiState.value = _uiState.value.copy(precipPoints = points)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    fun toggleTemperatureUnit() {
        viewModelScope.launch {
            val current = preferencesRepository.userPreferencesFlow.first().temperatureUnit
            val next = if (current == TemperatureUnit.CELSIUS) TemperatureUnit.FAHRENHEIT else TemperatureUnit.CELSIUS
            preferencesRepository.setTemperatureUnit(next)
        }
    }
}