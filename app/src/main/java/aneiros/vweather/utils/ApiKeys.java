package aneiros.vweather.utils;

import static aneiros.vweather.utils.LogToFile.appendLog;

import android.content.Context;
import android.preference.PreferenceManager;

import aneiros.vweather.R;
import aneiros.vweather.model.LicenseKey;
import aneiros.vweather.model.LicenseKeysDbHelper;

public class ApiKeys {

    private static final String TAG = "ApiKeys";

    public static final int DEFAULT_AVAILABLE_LOCATIONS = 2;
    public static final int MAX_AVAILABLE_LOCATIONS = 20;

    public static int getAvailableLocations(Context context) {
        return DEFAULT_AVAILABLE_LOCATIONS;
    }
}
