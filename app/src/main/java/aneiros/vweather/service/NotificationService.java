package aneiros.vweather.service;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

import aneiros.vweather.model.Location;
import aneiros.vweather.utils.AppPreference;
import aneiros.vweather.utils.NotificationUtils;
import aneiros.vweather.utils.Utils;

import static aneiros.vweather.utils.LogToFile.appendLog;

public class NotificationService extends AbstractCommonService {

    private static final String TAG = "NotificationsService";

    @Override
    public int onStartCommand(Intent intent, int flags, final int startId) {
        super.onStartCommand(intent, flags, startId);
        appendLog(getBaseContext(), TAG, "onStartCommand:", intent);

        if (intent == null) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        switch (intent.getAction()) {
            case "aneiros.vweather.action.START_WEATHER_NOTIFICATION_UPDATE":
                startWeatherCheck();
                scheduleNextNotificationAlarm();
                stopSelf(startId);
                return START_NOT_STICKY;

            default:
                stopSelf(startId);
                return START_NOT_STICKY;
        }
    }

    public void startWeatherCheck() {
        boolean isNotificationEnabled = AppPreference.getInstance().isNotificationEnabled(getBaseContext());
        String updateAutoPeriodStr = AppPreference.getInstance().getLocationAutoUpdatePeriod(getBaseContext());
        boolean updateBySensor = "0".equals(updateAutoPeriodStr);
        if (!isNotificationEnabled || updateBySensor) {
            return;
        }
        Location currentLocation = NotificationUtils.getLocationForNotification(this);
        if (currentLocation == null) {
            return;
        }
        sendMessageToCurrentWeatherService(currentLocation, "NOTIFICATION", AppWakeUpManager.SOURCE_NOTIFICATION, true, true);
    }

    private void scheduleNextNotificationAlarm() {
        boolean isNotificationEnabled = AppPreference.getInstance().isNotificationEnabled(getBaseContext());
        if (!isNotificationEnabled) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        String intervalPref = AppPreference.getInterval(getBaseContext());
        if ("regular_only".equals(intervalPref)) {
            return;
        }
        long intervalMillis = Utils.intervalMillisForAlarm(intervalPref);
        appendLog(this, TAG, "Build.VERSION.SDK_INT:", Build.VERSION.SDK_INT);
        PendingIntent pendingIntent = getPendingIntentForNotifiation();
        try {
            alarmManager.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + intervalMillis,
                pendingIntent);
        } catch (SecurityException se) {
            appendLog(getBaseContext(), TAG, "SecurityException in update():", se);
        }
    }

    private PendingIntent getPendingIntentForNotifiation() {
        Intent sendIntent = new Intent("aneiros.vweather.action.START_WEATHER_NOTIFICATION_UPDATE");
        sendIntent.setPackage(getBaseContext().getPackageName());
        PendingIntent pendingIntent = PendingIntent.getService(getBaseContext(), 0, sendIntent,
                PendingIntent.FLAG_IMMUTABLE);
        return pendingIntent;
    }
}
