package app.flameproject.weather.widget

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.flameproject.weather.data.local.UserPreferencesRepository
import app.flameproject.weather.data.local.WidgetSnapshotStore
import app.flameproject.weather.data.local.widgetSnapshot
import app.flameproject.weather.data.repository.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Refreshes the widget snapshot from the last known place and repaints the widgets.
 */
class WeatherWidgetWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val store = WidgetSnapshotStore(applicationContext)
        val snapshot = store.latest() ?: return Result.success()
        val repository = WeatherRepository(UserPreferencesRepository(applicationContext))
        val place = snapshot.toPlace()
        return runCatching {
            val weather = repository.fetchWeather(place)
            store.save(widgetSnapshot(place, weather))
            updateWeatherWidgets(applicationContext)
            val prefs = UserPreferencesRepository(applicationContext).userPreferencesFlow.first()
            if (prefs.alertsEnabled) {
                val analyzed = app.flameproject.weather.domain.alert.AlertAnalyzer.analyze(
                    weather.hourly,
                    java.time.Instant.now()
                )
                app.flameproject.weather.core.WeatherAlertNotifier.notifyNew(applicationContext, analyzed)
            }
            Result.success()
        }.getOrElse { Result.retry() }
    }
}

object WidgetRefresh {

    private const val WORK_NAME = "weather_widget_refresh"

    fun schedule(context: Context, intervalMinutes: Int? = null) {
        if (intervalMinutes != null) {
            scheduleWithMinutes(context, intervalMinutes)
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            val minutes = runCatching {
                UserPreferencesRepository(context).userPreferencesFlow.first()
                    .widgetRefreshIntervalMinutes
            }.getOrDefault(15)
            scheduleWithMinutes(context, minutes)
        }
    }

    fun scheduleWithMinutes(context: Context, intervalMinutes: Int) {
        val minutes = intervalMinutes.coerceAtLeast(15)
        val request = PeriodicWorkRequestBuilder<WeatherWidgetWorker>(minutes.toLong(), TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            request
        )
    }
}

private val WIDGET_TICK_KEY = stringPreferencesKey("widget_refresh_tick")

// The state write wakes live sessions; updateAll alone can be coalesced away.
private suspend fun <T : GlanceAppWidget> bumpWidgetState(
    context: Context,
    widgetClass: Class<T>,
    tick: String
) {
    val manager = GlanceAppWidgetManager(context)
    manager.getGlanceIds(widgetClass).forEach { glanceId ->
        runCatching {
            updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { preferences ->
                preferences.toMutablePreferences().apply {
                    this[WIDGET_TICK_KEY] = tick
                }
            }
        }
    }
}

suspend fun updateWeatherWidgets(context: Context) {
    // A request issued while a session is rendering can be coalesced into it
    // and lost, so repeat once the running session has had time to finish.
    repeat(2) { attempt ->
        val tick = System.currentTimeMillis().toString()
        bumpWidgetState(context, CurrentWeatherWidget::class.java, tick)
        bumpWidgetState(context, HourlyWeatherWidget::class.java, tick)
        bumpWidgetState(context, SunWeatherWidget::class.java, tick)
        CurrentWeatherWidget().updateAll(context)
        HourlyWeatherWidget().updateAll(context)
        SunWeatherWidget().updateAll(context)
        if (attempt == 0) delay(1500)
    }
}
