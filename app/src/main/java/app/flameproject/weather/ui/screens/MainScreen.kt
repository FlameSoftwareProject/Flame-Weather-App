package app.flameproject.weather.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.flameproject.weather.R
import app.flameproject.weather.ui.locale.aiReplyLanguageName
import app.flameproject.weather.ui.locale.apiLanguageCode
import app.flameproject.weather.ui.motion.AppMotion
import app.flameproject.weather.ui.motion.bounceClickable
import app.flameproject.weather.ui.theme.animatedUniformShape
import app.flameproject.weather.ui.screens.ai.AiScreen
import app.flameproject.weather.ui.screens.home.HomeScreen
import app.flameproject.weather.ui.screens.settings.SettingsScreen
import app.flameproject.weather.ui.viewmodel.AiViewModel
import app.flameproject.weather.ui.viewmodel.SettingsViewModel
import app.flameproject.weather.ui.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch

/**
 * Top-level application shell coordinating navigation, state propagation, and screen transitions.
 */
@Composable
fun MainScreen(
    weatherViewModel: WeatherViewModel,
    aiViewModel: AiViewModel,
    settingsViewModel: SettingsViewModel
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    val weatherUiState by weatherViewModel.uiState.collectAsState()
    val aiUiState by aiViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.preferences.collectAsState()
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600

    Scaffold(
        bottomBar = {
            if (!isWideScreen) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(percent = 50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppNavigationBarItem(
                        icon = Icons.Default.Cloud,
                        outlinedIcon = Icons.Outlined.Cloud,
                        label = stringResource(R.string.nav_weather),
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        modifier = Modifier.weight(1f)
                    )
                    AppNavigationBarItem(
                        icon = Icons.Default.AutoAwesome,
                        outlinedIcon = Icons.Outlined.AutoAwesome,
                        label = stringResource(R.string.nav_ai),
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        modifier = Modifier.weight(1f)
                    )
                    AppNavigationBarItem(
                        icon = Icons.Default.Settings,
                        outlinedIcon = Icons.Outlined.Settings,
                        label = stringResource(R.string.nav_settings),
                        selected = pagerState.currentPage == 2,
                        onClick = { scope.launch { pagerState.animateScrollToPage(2) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (isWideScreen) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    Spacer(modifier = Modifier.height(12.dp))
                    NavigationRailItem(
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        icon = {
                            Icon(
                                if (pagerState.currentPage == 0) Icons.Default.Cloud else Icons.Outlined.Cloud,
                                contentDescription = null
                            )
                        },
                        label = { Text(stringResource(R.string.nav_weather)) }
                    )
                    NavigationRailItem(
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        icon = {
                            Icon(
                                if (pagerState.currentPage == 1) Icons.Default.AutoAwesome else Icons.Outlined.AutoAwesome,
                                contentDescription = null
                            )
                        },
                        label = { Text(stringResource(R.string.nav_ai)) }
                    )
                    NavigationRailItem(
                        selected = pagerState.currentPage == 2,
                        onClick = { scope.launch { pagerState.animateScrollToPage(2) } },
                        icon = {
                            Icon(
                                if (pagerState.currentPage == 2) Icons.Default.Settings else Icons.Outlined.Settings,
                                contentDescription = null
                            )
                        },
                        label = { Text(stringResource(R.string.nav_settings)) }
                    )
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) { tab ->
            when (tab) {
                0 -> HomeScreen(
                    uiState = weatherUiState,
                    customMapTileUrl = settingsState.customMapTileUrl,
                    onSearchQueryChanged = { weatherViewModel.searchCity(it, settingsState.language.apiLanguageCode()) },
                    onPlaceSelected = { weatherViewModel.selectPlace(it) },
                    onLocateClicked = { weatherViewModel.loadInitialLocation() },
                    onRefreshClicked = { weatherViewModel.refresh() },
                    onUnitToggleClicked = { weatherViewModel.toggleTemperatureUnit() }
                )
                1 -> AiScreen(
                    aiState = aiUiState,
                    currentPlace = weatherUiState.place,
                    weatherData = weatherUiState.weatherData,
                    onProviderSelected = { aiViewModel.selectProvider(it) },
                    onConfigUpdated = { provider, k, b, m -> aiViewModel.updateConfig(provider, k, b, m) },
                    onTestConnection = { aiViewModel.testConnection() },
                    onRunAnalysis = {
                        aiViewModel.runAnalysis(
                            weatherUiState.place,
                            weatherUiState.weatherData,
                            settingsState.language.aiReplyLanguageName()
                        )
                    }
                )
                2 -> SettingsScreen(
                    preferences = settingsState,
                    onDarkModeChanged = { settingsViewModel.setDarkMode(it) },
                    onPureBlackChanged = { settingsViewModel.setPureBlack(it) },
                    onPaletteSeedChanged = { settingsViewModel.setPaletteSeed(it) },
                    onPaletteStyleChanged = { settingsViewModel.setPaletteStyle(it) },
                    onCustomColorHexChanged = { settingsViewModel.setCustomColorHex(it) },
                    onLanguageChanged = { settingsViewModel.setLanguage(it) },
                    onWidgetColorModeChanged = { settingsViewModel.setWidgetColorMode(it) },
                    onWidgetRefreshIntervalChanged = { settingsViewModel.setWidgetRefreshInterval(it) },
                    onAlertsEnabledChanged = { settingsViewModel.setAlertsEnabled(it) },
                    onWeatherFormatChanged = { settingsViewModel.setWeatherFormat(it) },
                    onWeatherApiUrlChanged = { settingsViewModel.setWeatherApiUrl(it) },
                    onWeatherUserAgentChanged = { settingsViewModel.setWeatherUserAgent(it) },
                    onWeatherApiKeyChanged = { settingsViewModel.setWeatherApiKey(it) },
                    onGeocodingUrlChanged = { settingsViewModel.setCustomGeocodingUrl(it) },
                    onGeocodingUserAgentChanged = { settingsViewModel.setGeocodingUserAgent(it) },
                    onGeocodingApiKeyChanged = { settingsViewModel.setGeocodingApiKey(it) },
                    onMapTileUrlChanged = { settingsViewModel.setCustomMapTileUrl(it) },
                    onMapTileUserAgentChanged = { settingsViewModel.setMapTileUserAgent(it) },
                    onMapTileApiKeyChanged = { settingsViewModel.setMapTileApiKey(it) },
                    onResetEndpoints = { settingsViewModel.resetApiEndpoints() }
                )
            }
            }
        }
    }
}

@Composable
private fun AppNavigationBarItem(
    icon: ImageVector,
    outlinedIcon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = AppMotion.spatialSpec(),
        label = "NavIndicator"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = AppMotion.spatialSpec(),
        label = "NavIconScale"
    )
    val filledAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = AppMotion.fastSpec(),
        label = "NavIconFilled"
    )
    val indicatorShape = animatedUniformShape(if (selected) 24.dp else 12.dp, label = "NavIndicatorMorph")
    Row(
        modifier = modifier
            .clip(indicatorShape)
            .background(indicatorColor)
            .bounceClickable(minScale = 0.96f, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = label
                this.selected = selected
            }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(22.dp).scale(iconScale),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = outlinedIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp).alpha(1f - filledAlpha)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(22.dp).alpha(filledAlpha)
            )
        }
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
            }
        }
    }
}