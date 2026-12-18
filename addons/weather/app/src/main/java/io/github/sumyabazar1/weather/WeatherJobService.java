package io.github.sumyabazar1.weather;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

/**
 * The add-on's only background work: one short Open-Meteo read every 30 minutes while a city is saved, so the
 * launcher's line is current even when the Weather page was never opened. The job itself finishes as soon as the
 * cache is written; nothing stays resident.
 */
public final class WeatherJobService extends JobService {

    @Override
    public boolean onStartJob(JobParameters params) {
        SharedPreferences place = getSharedPreferences("place", MODE_PRIVATE);
        if (!place.contains("name")) {
            jobFinished(params, false);
            return false;
        }
        final double lat = Double.longBitsToDouble(place.getLong("lat", 0));
        final double lon = Double.longBitsToDouble(place.getLong("lon", 0));
        final int days = Forecast.forecastDays(getSharedPreferences("options", MODE_PRIVATE)
                .getInt("forecast_days", getResources().getInteger(R.integer.forecast_days)));
        new Thread(() -> {
            boolean ok = false;
            try {
                Forecast.Report report = Forecast.fetch(lat, lon, days);
                WeatherStore.save(WeatherJobService.this, report);
                ok = true;
            } catch (Exception ignored) {
                // Offline: keep the last reading and let JobScheduler try again with backoff.
            }
            final boolean result = ok;
            new Handler(Looper.getMainLooper()).post(() -> {
                getContentResolver().notifyChange(WeatherProvider.CURRENT, null);
                jobFinished(params, !result);
            });
        }, "weather-refresh").start();
        return true;   // the work is on our own thread
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
