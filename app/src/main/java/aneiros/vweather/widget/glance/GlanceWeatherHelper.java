package aneiros.vweather.widget.glance;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;

import androidx.core.content.ContextCompat;

import aneiros.vweather.model.CurrentWeatherDbHelper;
import aneiros.vweather.model.Location;
import aneiros.vweather.model.Weather;
import aneiros.vweather.service.UpdateWeatherService;
import aneiros.vweather.service.WeatherRequestDataHolder;
import aneiros.vweather.utils.AppPreference;
import aneiros.vweather.utils.LocationServiceDispatcher;
import aneiros.vweather.utils.TemperatureUtil;
import aneiros.vweather.utils.Utils;
import aneiros.vweather.utils.WindWithUnit;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GlanceWeatherHelper {

    public static final String NO_HOUR_TEXT = "--:--";

    public static String getLastUpdateHourText(long lastUpdateMillis, Locale locale) {
        if (lastUpdateMillis <= 0) {
            return NO_HOUR_TEXT;
        }
        return new SimpleDateFormat("HH:mm", (locale != null) ? locale : Locale.getDefault())
                .format(new Date(lastUpdateMillis));
    }

    public static void requestWeatherUpdate(Context context, Location location) {
        if (location == null) {
            return;
        }
        if (location.getOrderId() == 0) {
            if (!location.isEnabled()) {
                return;
            }
            Intent intentToStartUpdate = new Intent("aneiros.vweather.action.START_LOCATION_AND_WEATHER_UPDATE");
            intentToStartUpdate.setPackage(context.getPackageName());
            intentToStartUpdate.putExtra("locationId", location.getId());
            intentToStartUpdate.putExtra("forceUpdate", true);
            if (LocationServiceDispatcher.startLocationAndWeatherUpdate(context, intentToStartUpdate)) {
                return;
            }
        }
        Intent intentToStartUpdate = new Intent("aneiros.vweather.action.START_WEATHER_UPDATE");
        intentToStartUpdate.setPackage(context.getPackageName());
        intentToStartUpdate.putExtra("weatherRequest", new WeatherRequestDataHolder(location.getId(),
                null,
                true,
                true,
                UpdateWeatherService.START_CURRENT_WEATHER_UPDATE));
        ContextCompat.startForegroundService(context, intentToStartUpdate);
    }

    public static String getTemperatureText(Context context, Location location, CurrentWeatherDbHelper.WeatherRecord weatherRecord, String temperatureUnit) {
        if (location == null || weatherRecord == null || weatherRecord.getWeather() == null) {
            return "--°";
        }
        Weather weather = weatherRecord.getWeather();
        String tempType = AppPreference.getTemeratureTypeFromPreferences(context);
        String temp = TemperatureUtil.getTemperatureWithUnit(
                context, weather, location.getLatitude(),
                weatherRecord.getLastUpdatedTime(), tempType,
                temperatureUnit, location.getLocale()
        );
        return (temp != null) ? temp : "--°";
    }

    public static String getSecondTemperatureText(Context context, Location location, CurrentWeatherDbHelper.WeatherRecord weatherRecord, String temperatureUnit) {
        if (location == null || weatherRecord == null || weatherRecord.getWeather() == null) {
            return null;
        }
        Weather weather = weatherRecord.getWeather();
        return TemperatureUtil.getSecondTemperatureWithUnit(
                context, weather, location.getLatitude(),
                weatherRecord.getLastUpdatedTime(), temperatureUnit, location.getLocale()
        );
    }

    public static String getWindText(Context context, Weather weather, String windUnit, Locale locale) {
        if (weather == null) {
            return null;
        }
        WindWithUnit windWithUnit = AppPreference.getWindWithUnit(context, weather.getWindSpeed(), weather.getWindDirection(), windUnit, locale);
        return "=: " + windWithUnit.getWindSpeed(0) + " " + windWithUnit.getWindUnit() + " " + windWithUnit.getWindDirection();
    }

    public static String getHumidityText(Context context, Weather weather) {
        if (weather == null) {
            return null;
        }
        return "%: " + weather.getHumidity() + "%";
    }

    public static String getUvIndexText(Context context, Weather weather) {
        if (weather == null) {
            return null;
        }
        return "UV: " + String.format(Locale.ROOT, "%.1f", weather.getUvIndex());
    }

    public static String getWeatherDescription(Context context, Weather weather) {
        if (weather == null) {
            return "";
        }
        return Utils.getWeatherDescription(context, weather);
    }

    public static Bitmap getWeatherIconBitmap(Context context, CurrentWeatherDbHelper.WeatherRecord weatherRecord) {
        if (weatherRecord == null) {
            return null;
        }
        String strIcon = Utils.getStrIconFromWEatherRecord(context, weatherRecord);
        return Utils.createWeatherIcon(context, strIcon);
    }

    public static int getWeatherResourceIcon(CurrentWeatherDbHelper.WeatherRecord weatherRecord) {
        return Utils.getWeatherResourceIcon(weatherRecord);
    }

    public static Bitmap getForecastDayIconBitmap(Context context, Integer weatherId) {
        if (weatherId == null) {
            return null;
        }
        String strIcon = aneiros.vweather.shared.Utils.getStrIcon(context, weatherId, 0L, 0L);
        return Utils.createWeatherIcon(context, strIcon);
    }

    public static int getForecastDayIconResId(Integer weatherId, double maxTemp, double maxWind) {
        return Utils.getWeatherResourceIcon(weatherId, maxTemp, maxWind);
    }
}
