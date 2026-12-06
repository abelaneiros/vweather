package aneiros.vweather.service;

import android.annotation.TargetApi;
import android.app.job.JobParameters;
import android.content.Intent;
import android.os.Build;

import static aneiros.vweather.utils.LogToFile.appendLog;

import aneiros.vweather.VWeather;

@TargetApi(Build.VERSION_CODES.M)
public class UpdateWeatherResendJob extends AbstractAppJob {
    private static final String TAG = "UpdateWeatherResendJob";
    public static final int JOB_ID = 1537091709;

    private JobParameters params;
    @Override
    public boolean onStartJob(JobParameters params) {
        this.params = params;
        VWeather.executor.submit(() -> {
            appendLog(getBaseContext(), TAG, "onStartJob");
            sendRetryMessageToCurrentWeatherService();
        });
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        VWeather.executor.submit(() -> {
            appendLog(getBaseContext(), TAG, "onStopJob");
        });
        return true;
    }

    protected void sendRetryMessageToCurrentWeatherService() {
        appendLog(getBaseContext(), TAG, "sendRetryMessageToCurrentWeatherService:1");
        Intent intent = new Intent("aneiros.vweather.action.RESEND_WEATHER_UPDATE");
        intent.setPackage(getBaseContext().getPackageName());
        startService(intent);
        jobFinished(params, false);
    }
}
