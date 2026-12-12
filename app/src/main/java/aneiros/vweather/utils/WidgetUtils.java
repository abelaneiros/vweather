package aneiros.vweather.utils;

import static aneiros.vweather.utils.LogToFile.appendLog;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.PowerManager;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import aneiros.vweather.R;
import aneiros.vweather.model.DetailedWeatherForecast;
import aneiros.vweather.model.Location;
import aneiros.vweather.model.WeatherForecastDbHelper;
import aneiros.vweather.widget.glance.ExtLocationGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.ExtLocationWithForecastGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.ExtLocationWithForecastGraphGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.ExtLocationWithGraphGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.GlanceWidgetComponentsKt;
import aneiros.vweather.widget.glance.LessGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.MoreGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.WeatherForecastGlanceWidgetReceiver;
import aneiros.vweather.widget.glance.WeatherGraphGlanceWidgetReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class WidgetUtils {

    private static final String TAG = "WidgetUtils";

    public static void updateWeatherForecast(
            Context context,
            Location location,
            WeatherForecastDbHelper.WeatherForecastRecord weatherForecastRecord,
            Integer widgetId,
            Long daysCountFromWidgetSettings,
            Boolean hoursForecastFromWidgetSettings,
            Boolean forecastDayAbbrev,
            boolean fontBasedIcons,
            Map<Long, String> localizedHourMap,
            Map<Long, String> temperaturesMap,
            String temperatureUnitFromPreferences,
            RemoteViews remoteViews,
            Integer forecast_1_widget_day_layout,
            int forecast_1_widget_icon,
            int forecast_1_widget_day,
            int forecast_1_widget_temperatures,
            Integer forecast_2_widget_day_layout,
            int forecast_2_widget_icon,
            int forecast_2_widget_day,
            int forecast_2_widget_temperatures,
            Integer forecast_3_widget_day_layout,
            int forecast_3_widget_icon,
            int forecast_3_widget_day,
            int forecast_3_widget_temperatures,
            Integer forecast_4_widget_day_layout,
            int forecast_4_widget_icon,
            int forecast_4_widget_day,
            int forecast_4_widget_temperatures,
            Integer forecast_5_widget_day_layout,
            int forecast_5_widget_icon,
            int forecast_5_widget_day,
            int forecast_5_widget_temperatures,
            Integer forecast_6_widget_day_layout,
            int forecast_6_widget_icon,
            int forecast_6_widget_day,
            int forecast_6_widget_temperatures,
            Integer forecast_7_widget_day_layout,
            int forecast_7_widget_icon,
            int forecast_7_widget_day,
            int forecast_7_widget_temperatures,
            Integer forecast_8_widget_day_layout,
            int forecast_8_widget_icon,
            int forecast_8_widget_day,
            int forecast_8_widget_temperatures) {
        updateWeatherForecast(
                context,
                location,
                weatherForecastRecord,
                AppPreference.getWidgetTextColor(context),
                widgetId,
                daysCountFromWidgetSettings,
                hoursForecastFromWidgetSettings,
                forecastDayAbbrev,
                fontBasedIcons,
                localizedHourMap,
                temperaturesMap,
                temperatureUnitFromPreferences,
                remoteViews,
                forecast_1_widget_day_layout,
                forecast_1_widget_icon,
                forecast_1_widget_day,
                forecast_1_widget_temperatures,
                forecast_2_widget_day_layout,
                forecast_2_widget_icon,
                forecast_2_widget_day,
                forecast_2_widget_temperatures,
                forecast_3_widget_day_layout,
                forecast_3_widget_icon,
                forecast_3_widget_day,
                forecast_3_widget_temperatures,
                forecast_4_widget_day_layout,
                forecast_4_widget_icon,
                forecast_4_widget_day,
                forecast_4_widget_temperatures,
                forecast_5_widget_day_layout,
                forecast_5_widget_icon,
                forecast_5_widget_day,
                forecast_5_widget_temperatures,
                forecast_6_widget_day_layout,
                forecast_6_widget_icon,
                forecast_6_widget_day,
                forecast_6_widget_temperatures,
                forecast_7_widget_day_layout,
                forecast_7_widget_icon,
                forecast_7_widget_day,
                forecast_7_widget_temperatures,
                forecast_8_widget_day_layout,
                forecast_8_widget_icon,
                forecast_8_widget_day,
                forecast_8_widget_temperatures);
    }

    public static void updateWeatherForecast(
            Context context,
            Location location,
            WeatherForecastDbHelper.WeatherForecastRecord weatherForecastRecord,
            int fontColorId,
            Integer widgetId,
            Long daysCountFromWidgetSettings,
            Boolean hoursForecastFromWidgetSettings,
            Boolean forecastDayAbbrev,
            boolean fontBasedIcons,
            Map<Long, String> localizedHourMap,
            Map<Long, String> temperaturesMap,
            String temperatureUnitFromPreferences,
            RemoteViews remoteViews,
            Integer forecast_1_widget_day_layout,
            int forecast_1_widget_icon,
            int forecast_1_widget_day,
            int forecast_1_widget_temperatures,
            Integer forecast_2_widget_day_layout,
            int forecast_2_widget_icon,
            int forecast_2_widget_day,
            int forecast_2_widget_temperatures,
            Integer forecast_3_widget_day_layout,
            int forecast_3_widget_icon,
            int forecast_3_widget_day,
            int forecast_3_widget_temperatures,
            Integer forecast_4_widget_day_layout,
            int forecast_4_widget_icon,
            int forecast_4_widget_day,
            int forecast_4_widget_temperatures,
            Integer forecast_5_widget_day_layout,
            int forecast_5_widget_icon,
            int forecast_5_widget_day,
            int forecast_5_widget_temperatures,
            Integer forecast_6_widget_day_layout,
            int forecast_6_widget_icon,
            int forecast_6_widget_day,
            int forecast_6_widget_temperatures,
            Integer forecast_7_widget_day_layout,
            int forecast_7_widget_icon,
            int forecast_7_widget_day,
            int forecast_7_widget_temperatures,
            Integer forecast_8_widget_day_layout,
            int forecast_8_widget_icon,
            int forecast_8_widget_day,
            int forecast_8_widget_temperatures) {
        if (location == null) {
            return;
        }
        SimpleDateFormat sdfDayOfWeek = getDaysFormatter(context, widgetId, forecastDayAbbrev, location.getLocale());

        if (weatherForecastRecord == null) {
            appendLog(context, TAG, "weatherForecastRecord is null");
            return;
        }

        if ((hoursForecastFromWidgetSettings != null) && hoursForecastFromWidgetSettings) {
            createForecastByHours(
                    context,
                    fontColorId,
                    weatherForecastRecord,
                    daysCountFromWidgetSettings,
                    fontBasedIcons,
                    localizedHourMap,
                    temperaturesMap,
                    remoteViews,
                    forecast_1_widget_day_layout,
                    forecast_1_widget_icon,
                    forecast_1_widget_day,
                    forecast_1_widget_temperatures,
                    forecast_2_widget_day_layout,
                    forecast_2_widget_icon,
                    forecast_2_widget_day,
                    forecast_2_widget_temperatures,
                    forecast_3_widget_day_layout,
                    forecast_3_widget_icon,
                    forecast_3_widget_day,
                    forecast_3_widget_temperatures,
                    forecast_4_widget_day_layout,
                    forecast_4_widget_icon,
                    forecast_4_widget_day,
                    forecast_4_widget_temperatures,
                    forecast_5_widget_day_layout,
                    forecast_5_widget_icon,
                    forecast_5_widget_day,
                    forecast_5_widget_temperatures,
                    forecast_6_widget_day_layout,
                    forecast_6_widget_icon,
                    forecast_6_widget_day,
                    forecast_6_widget_temperatures,
                    forecast_7_widget_day_layout,
                    forecast_7_widget_icon,
                    forecast_7_widget_day,
                    forecast_7_widget_temperatures,
                    forecast_8_widget_day_layout,
                    forecast_8_widget_icon,
                    forecast_8_widget_day,
                    forecast_8_widget_temperatures
            );
        } else {
            createForecastByDays(
                    context,
                    fontColorId,
                    weatherForecastRecord,
                    sdfDayOfWeek,
                    daysCountFromWidgetSettings,
                    fontBasedIcons,
                    temperatureUnitFromPreferences,
                    remoteViews,
                    forecast_1_widget_day_layout,
                    forecast_1_widget_icon,
                    forecast_1_widget_day,
                    forecast_1_widget_temperatures,
                    forecast_2_widget_day_layout,
                    forecast_2_widget_icon,
                    forecast_2_widget_day,
                    forecast_2_widget_temperatures,
                    forecast_3_widget_day_layout,
                    forecast_3_widget_icon,
                    forecast_3_widget_day,
                    forecast_3_widget_temperatures,
                    forecast_4_widget_day_layout,
                    forecast_4_widget_icon,
                    forecast_4_widget_day,
                    forecast_4_widget_temperatures,
                    forecast_5_widget_day_layout,
                    forecast_5_widget_icon,
                    forecast_5_widget_day,
                    forecast_5_widget_temperatures,
                    forecast_6_widget_day_layout,
                    forecast_6_widget_icon,
                    forecast_6_widget_day,
                    forecast_6_widget_temperatures,
                    forecast_7_widget_day_layout,
                    forecast_7_widget_icon,
                    forecast_7_widget_day,
                    forecast_7_widget_temperatures,
                    forecast_8_widget_day_layout,
                    forecast_8_widget_icon,
                    forecast_8_widget_day,
                    forecast_8_widget_temperatures);
        }
    }

    private static WeatherForecastDbHelper.WeatherForecastRecord createForecastByDays(
            Context context,
            int fontColorId,
            WeatherForecastDbHelper.WeatherForecastRecord weatherForecastRecord,
            SimpleDateFormat sdfDayOfWeek,
            Long daysCount,
            boolean fontBasedIcons,
            String temperatureUnitFromPreferences,
            RemoteViews remoteViews,
            Integer forecast_1_widget_day_layout,
            int forecast_1_widget_icon,
            int forecast_1_widget_day,
            int forecast_1_widget_temperatures,
            Integer forecast_2_widget_day_layout,
            int forecast_2_widget_icon,
            int forecast_2_widget_day,
            int forecast_2_widget_temperatures,
            Integer forecast_3_widget_day_layout,
            int forecast_3_widget_icon,
            int forecast_3_widget_day,
            int forecast_3_widget_temperatures,
            Integer forecast_4_widget_day_layout,
            int forecast_4_widget_icon,
            int forecast_4_widget_day,
            int forecast_4_widget_temperatures,
            Integer forecast_5_widget_day_layout,
            int forecast_5_widget_icon,
            int forecast_5_widget_day,
            int forecast_5_widget_temperatures,
            Integer forecast_6_widget_day_layout,
            int forecast_6_widget_icon,
            int forecast_6_widget_day,
            int forecast_6_widget_temperatures,
            Integer forecast_7_widget_day_layout,
            int forecast_7_widget_icon,
            int forecast_7_widget_day,
            int forecast_7_widget_temperatures,
            Integer forecast_8_widget_day_layout,
            int forecast_8_widget_icon,
            int forecast_8_widget_day,
            int forecast_8_widget_temperatures
    ) {
        Set<ForecastUtil.WeatherForecastPerDay> countedForecast = ForecastUtil.calculateWeatherForDays(context, weatherForecastRecord);
        for (ForecastUtil.WeatherForecastPerDay countedForecastForDay: countedForecast) {
            switch (countedForecastForDay.dayIndex) {
                case 1:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_1_widget_day_layout,
                            forecast_1_widget_icon,
                            forecast_1_widget_day,
                            forecast_1_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 2:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_2_widget_day_layout,
                            forecast_2_widget_icon,
                            forecast_2_widget_day,
                            forecast_2_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 3:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_3_widget_day_layout,
                            forecast_3_widget_icon,
                            forecast_3_widget_day,
                            forecast_3_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 4:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_4_widget_day_layout,
                            forecast_4_widget_icon,
                            forecast_4_widget_day,
                            forecast_4_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 5:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_5_widget_day_layout,
                            forecast_5_widget_icon,
                            forecast_5_widget_day,
                            forecast_5_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 6:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_6_widget_day_layout,
                            forecast_6_widget_icon,
                            forecast_6_widget_day,
                            forecast_6_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 7:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_7_widget_day_layout,
                            forecast_7_widget_icon,
                            forecast_7_widget_day,
                            forecast_7_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
                case 8:
                    setForecastDayInfo(
                            context,
                            countedForecastForDay,
                            fontColorId,
                            daysCount,
                            remoteViews,
                            forecast_8_widget_day_layout,
                            forecast_8_widget_icon,
                            forecast_8_widget_day,
                            forecast_8_widget_temperatures,
                            sdfDayOfWeek,
                            temperatureUnitFromPreferences,
                            fontBasedIcons);
                    break;
            }
        }
        return weatherForecastRecord;
    }

    private static WeatherForecastDbHelper.WeatherForecastRecord createForecastByHours(
            Context context,
            int fontColorId,
            WeatherForecastDbHelper.WeatherForecastRecord weatherForecastRecord,
            long hoursCount,
            boolean fontBasedIcons,
            Map<Long, String> localizedHourMap,
            Map<Long, String> temperaturesMap,
            RemoteViews remoteViews,
            Integer forecast_1_widget_day_layout,
            int forecast_1_widget_icon,
            int forecast_1_widget_day,
            int forecast_1_widget_temperatures,
            Integer forecast_2_widget_day_layout,
            int forecast_2_widget_icon,
            int forecast_2_widget_day,
            int forecast_2_widget_temperatures,
            Integer forecast_3_widget_day_layout,
            int forecast_3_widget_icon,
            int forecast_3_widget_day,
            int forecast_3_widget_temperatures,
            Integer forecast_4_widget_day_layout,
            int forecast_4_widget_icon,
            int forecast_4_widget_day,
            int forecast_4_widget_temperatures,
            Integer forecast_5_widget_day_layout,
            int forecast_5_widget_icon,
            int forecast_5_widget_day,
            int forecast_5_widget_temperatures,
            Integer forecast_6_widget_day_layout,
            int forecast_6_widget_icon,
            int forecast_6_widget_day,
            int forecast_6_widget_temperatures,
            Integer forecast_7_widget_day_layout,
            int forecast_7_widget_icon,
            int forecast_7_widget_day,
            int forecast_7_widget_temperatures,
            Integer forecast_8_widget_day_layout,
            int forecast_8_widget_icon,
            int forecast_8_widget_day,
            int forecast_8_widget_temperatures) {

        int hourCounter = 0;
        long now = System.currentTimeMillis();
        for (DetailedWeatherForecast detailedWeatherForecast: weatherForecastRecord.getCompleteWeatherForecast().getWeatherForecastList()) {

            if ((detailedWeatherForecast == null) || ((1000*detailedWeatherForecast.getDateTime()) < now)) {
                continue;
            }

            switch (++hourCounter) {
                case 1:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_1_widget_day_layout,
                            forecast_1_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_1_widget_day,
                            forecast_1_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 2:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_2_widget_day_layout,
                            forecast_2_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_2_widget_day,
                            forecast_2_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 3:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_3_widget_day_layout,
                            forecast_3_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_3_widget_day,
                            forecast_3_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 4:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_4_widget_day_layout,
                            forecast_4_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_4_widget_day,
                            forecast_4_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 5:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_5_widget_day_layout,
                            forecast_5_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_5_widget_day,
                            forecast_5_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 6:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_6_widget_day_layout,
                            forecast_6_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_6_widget_day,
                            forecast_6_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 7:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_7_widget_day_layout,
                            forecast_7_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_7_widget_day,
                            forecast_7_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
                case 8:
                    setForecastHourInfo(
                            context,
                            fontColorId,
                            hourCounter,
                            hoursCount,
                            remoteViews,
                            forecast_8_widget_day_layout,
                            forecast_8_widget_icon,
                            detailedWeatherForecast.getWeatherId(),
                            forecast_8_widget_day,
                            forecast_8_widget_temperatures,
                            detailedWeatherForecast.getDateTime(),
                            detailedWeatherForecast.getTemperatureMax(),
                            detailedWeatherForecast.getTemperatureMin(),
                            detailedWeatherForecast.getWindSpeed(),
                            localizedHourMap,
                            temperaturesMap,
                            fontBasedIcons);
                    break;
            }
        }
        return weatherForecastRecord;
    }

    private static void setForecastHourInfo(
            Context context,
            int fontColorId,
            int dayCounter,
            long daysCount,
            RemoteViews remoteViews,
            Integer dayViewId,
            int forecastIconId,
            int weatherIdForTheDay,
            int weatherIdForDayName,
            int weatherIdForTemperatures,
            long forecastTime,
            double maxTemp,
            double minTemp,
            double maxWind,
            Map<Long, String> localizedHourMap,
            Map<Long, String> temperaturesMap,
            boolean fontBasedIcons) {

        if (dayViewId != null) {
            if (dayCounter > daysCount) {
                remoteViews.setViewVisibility(dayViewId, View.GONE);
                return;
            } else {
                remoteViews.setViewVisibility(dayViewId, View.VISIBLE);
            }
        }

        Calendar forecastCalendar = Calendar.getInstance();
        forecastCalendar.setTimeInMillis(forecastTime * 1000);
        Utils.setForecastIcon(
                remoteViews,
                context,
                forecastIconId,
                fontBasedIcons,
                weatherIdForTheDay,
                maxTemp,
                maxWind,
                fontColorId);
        remoteViews.setTextViewText(
                weatherIdForDayName,
                localizedHourMap.get(forecastTime));
        remoteViews.setTextColor(weatherIdForDayName, fontColorId);
        remoteViews.setTextViewText(
                weatherIdForTemperatures,
                temperaturesMap.get(forecastTime));
        remoteViews.setTextColor(weatherIdForTemperatures, fontColorId);
    }

    private static void setForecastDayInfo(
            Context context,
            ForecastUtil.WeatherForecastPerDay countedForecastForDay,
            int fontColorId,
            long daysCount,
            RemoteViews remoteViews,
            Integer dayViewId,
            int forecastIconId,
            int weatherIdForDayName,
            int weatherIdForTemperatures,
            SimpleDateFormat sdfDayOfWeek,
            String temperatureUnitFromPreferences,
            boolean fontBasedIcons) {

        Calendar forecastCalendar = Calendar.getInstance();

        if (dayViewId != null) {
            if (countedForecastForDay.dayIndex > daysCount) {
                remoteViews.setViewVisibility(dayViewId, View.GONE);
                return;
            } else {
                remoteViews.setViewVisibility(dayViewId, View.VISIBLE);
            }
        }

        Utils.setForecastIcon(
                remoteViews,
                context,
                forecastIconId,
                fontBasedIcons,
                countedForecastForDay.weatherIds.mainWeatherId,
                countedForecastForDay.weatherMaxMinForDay.maxTemp,
                countedForecastForDay.weatherMaxMinForDay.maxWind,
                fontColorId);
        forecastCalendar.set(Calendar.DAY_OF_YEAR, countedForecastForDay.dayInYear);
        forecastCalendar.set(Calendar.YEAR, countedForecastForDay.year);
        String forecastDay = sdfDayOfWeek.format(forecastCalendar.getTime());
        appendLog(context, TAG, "set forecast info for day:", countedForecastForDay.dayIndex + ":" + forecastDay);
        remoteViews.setTextViewText(
                weatherIdForDayName,
                forecastDay);
        remoteViews.setTextColor(weatherIdForDayName, fontColorId);
        remoteViews.setTextViewText(
                weatherIdForTemperatures,
                Math.round(TemperatureUtil.getTemperatureInPreferredUnit(temperatureUnitFromPreferences, countedForecastForDay.weatherMaxMinForDay.minTemp)) +
                        "/" +
                        Math.round(TemperatureUtil.getTemperatureInPreferredUnit(temperatureUnitFromPreferences, countedForecastForDay.weatherMaxMinForDay.maxTemp)) +
                        TemperatureUtil.getTemperatureUnit(context, temperatureUnitFromPreferences));
        remoteViews.setTextColor(weatherIdForTemperatures, fontColorId);
    }

    public static Set<Integer> getCurrentWeatherDetailsFromSettings(
            String storedCurrentWeatherDetails) {
        Set<Integer> currentWeatherDetails = new HashSet<>();

        String[] values = storedCurrentWeatherDetails.split(",");
        for (String value: values) {
            int intValue;
            try {
                intValue = Integer.parseInt(value);
                currentWeatherDetails.add(intValue);
            } catch (Exception e) {
                //do nothing, just continue
            }
        }

        return currentWeatherDetails;
    }

    public static SimpleDateFormat getDaysFormatter(Context context, Integer widgetId, Boolean forecastDayAbbrev, Locale locale) {
        if (widgetId == null) {
            return new SimpleDateFormat("EEEE", locale);
        }
        if ((forecastDayAbbrev != null) && forecastDayAbbrev) {
            return new SimpleDateFormat("EEE", locale);
        } else {
            return new SimpleDateFormat("EEEE", locale);
        }
    }

    public static void updateWidgets(Context context) {
        Intent updateIntent = new Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        updateIntent.setPackage(context.getPackageName());
        context.sendBroadcast(updateIntent);

        GlanceWidgetComponentsKt.updateAllGlanceWidgets(context);
    }

    public static void startBackgroundService(Context context, Intent intent) {
        startBackgroundService(context, intent, 10);
    }

    public static void startBackgroundService(Context context,
                                              Intent intent,
                                              long triggerInMillis ) {
        intent.setPackage(context.getPackageName());
        ContextCompat.startForegroundService(context, intent);
    }

    public static boolean isInteractive(Context context) {
        PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
            return powerManager.isInteractive();
        } else {
            return powerManager.isScreenOn();
        }
    }
}
