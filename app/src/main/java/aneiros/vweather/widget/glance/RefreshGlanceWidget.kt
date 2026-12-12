package aneiros.vweather.widget.glance

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalState
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LocalAppWidgetOptions
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionSendBroadcast
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import aneiros.vweather.MainActivity
import aneiros.vweather.R
import aneiros.vweather.model.CurrentWeatherDbHelper
import aneiros.vweather.model.Location
import aneiros.vweather.utils.AppPreference
import aneiros.vweather.utils.Constants
import aneiros.vweather.utils.Utils

class RefreshGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RefreshGlanceWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return

        if (action == Constants.ACTION_APPWIDGET_CHANGE_SETTINGS ||
            action == Constants.ACTION_FORCED_APPWIDGET_UPDATE ||
            action == Constants.ACTION_APPWIDGET_THEME_CHANGED ||
            action == Intent.ACTION_LOCALE_CHANGED
        ) {
            MainScope().launch {
                try {
                    val glanceIds = GlanceAppWidgetManager(context).getGlanceIds(RefreshGlanceWidget::class.java)
                    glanceIds.forEach { glanceId ->
                        glanceAppWidget.update(context, glanceId)
                    }
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
    }
}

class RefreshGlanceWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact
    override val stateDefinition: GlanceStateDefinition<*> = RefreshableGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContext = context.applicationContext
        val appWidgetId = GlanceAppWidgetManager(appContext).getAppWidgetId(id)

        provideContent {
            @Suppress("UNUSED_VARIABLE")
            val glanceState = LocalState.current
            @Suppress("UNUSED_VARIABLE")
            val appWidgetOptions = LocalAppWidgetOptions.current

            val currentWeatherDbHelper = CurrentWeatherDbHelper.getInstance(appContext)
            val currentLocation = resolveGlanceWidgetLocation(appContext, appWidgetId)
            val weatherRecord = currentLocation?.let { currentWeatherDbHelper.getWeather(it.id) }

            val temperatureUnit = AppPreference.getTemperatureUnitFromPreferences(appContext)
            val textColor = Color(AppPreference.getWidgetTextColor(appContext))
            val backgroundColor = Color(AppPreference.getWidgetBackgroundColor(appContext))
            val fontBasedIcons = "weather_icon_set_fontbased" == AppPreference.getIconSet(appContext)

            GlanceTheme {
                WidgetContent(
                    context = appContext,
                    appWidgetId = appWidgetId,
                    currentLocation = currentLocation,
                    weatherRecord = weatherRecord,
                    temperatureUnit = temperatureUnit,
                    textColor = textColor,
                    backgroundColor = backgroundColor,
                    fontBasedIcons = fontBasedIcons
                )
            }
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        appWidgetId: Int,
        currentLocation: Location?,
        weatherRecord: CurrentWeatherDbHelper.WeatherRecord?,
        temperatureUnit: String,
        textColor: Color,
        backgroundColor: Color,
        fontBasedIcons: Boolean
    ) {
        val hourText = if (currentLocation != null) {
            GlanceWeatherHelper.getLastUpdateHourText(
                Utils.getLastUpdateTimeInMilis(weatherRecord, null, currentLocation),
                currentLocation.locale
            )
        } else {
            GlanceWeatherHelper.NO_HOUR_TEXT
        }
        val tempText = GlanceWeatherHelper.getTemperatureText(context, currentLocation, weatherRecord, temperatureUnit)

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val accentColor = Color(ContextCompat.getColor(context, R.color.widget_accent))
        val refreshIntent = Intent(context, GlanceRefreshReceiver::class.java).apply {
            action = Constants.ACTION_FORCED_APPWIDGET_UPDATE
            putExtra("widgetId", appWidgetId)
        }

        val weatherIconProvider: ImageProvider = if (weatherRecord != null) {
            if (fontBasedIcons) {
                val bitmap = GlanceWeatherHelper.getWeatherIconBitmap(context, weatherRecord)
                if (bitmap != null) ImageProvider(bitmap) else ImageProvider(R.drawable.ic_weather_set_1_25)
            } else {
                ImageProvider(GlanceWeatherHelper.getWeatherResourceIcon(weatherRecord))
            }
        } else {
            ImageProvider(R.drawable.ic_weather_set_1_25)
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(backgroundColor)
                .cornerRadius(12.dp)
        ) {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.bg_refresh_widget_border))
            ) {}
            Column(
                modifier = GlanceModifier.fillMaxSize()
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hourText,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(day = Color.White, night = Color.White),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .clickable(actionStartActivity(mainIntent)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = weatherIconProvider,
                        contentDescription = "Weather Icon",
                        modifier = GlanceModifier
                            .width(56.dp)
                            .height(56.dp)
                    )
                }
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .clickable(actionSendBroadcast(refreshIntent)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tempText,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(day = textColor, night = textColor),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}
