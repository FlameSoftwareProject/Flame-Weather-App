package app.flameproject.weather

import android.app.Application
import android.os.Build
import androidx.glance.appwidget.GlanceAppWidgetManager
import app.flameproject.weather.widget.CurrentWeatherWidgetReceiver
import app.flameproject.weather.widget.HourlyWeatherWidgetReceiver
import app.flameproject.weather.widget.SunWeatherWidgetReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FlameWeatherApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
                val manager = GlanceAppWidgetManager(applicationContext)
                runCatching {
                    manager.setWidgetPreviews(CurrentWeatherWidgetReceiver::class)
                    manager.setWidgetPreviews(HourlyWeatherWidgetReceiver::class)
                    manager.setWidgetPreviews(SunWeatherWidgetReceiver::class)
                }
            }
        }
    }
}
