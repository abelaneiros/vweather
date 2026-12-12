package aneiros.vweather.widget.glance

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import aneiros.vweather.model.Location
import aneiros.vweather.model.LocationsDbHelper
import aneiros.vweather.model.WidgetSettingsDbHelper
import aneiros.vweather.utils.Constants

fun resolveGlanceWidgetLocation(context: Context, appWidgetId: Int): Location? {
    val locationId = WidgetSettingsDbHelper.getInstance(context).getParamLong(appWidgetId, "locationId")
    val locationsDbHelper = LocationsDbHelper.getInstance(context)
    return if (locationId != null) {
        locationsDbHelper.getLocationById(locationId)
    } else {
        locationsDbHelper.getLocationWithFallback(0)
    }
}

class GlanceRefreshReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Constants.ACTION_FORCED_APPWIDGET_UPDATE || !intent.hasExtra("widgetId")) {
            return
        }
        val widgetId = intent.getIntExtra("widgetId", 0)
        try {
            GlanceWeatherHelper.requestWeatherUpdate(context, resolveGlanceWidgetLocation(context, widgetId))
        } catch (e: Exception) {
            // ignore
        }
    }
}
