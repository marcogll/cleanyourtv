package io.github.sumyabazar1.weather;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The last reading, kept for the launcher's weather line. The Weather activity writes it after every successful
 * fetch and the periodic job writes it in the background, so Home can show the weather without going online
 * itself. Only the small current-conditions fields are stored; the forecast page is rebuilt from Open-Meteo.
 */
final class WeatherStore {
    static final String CACHE = "weather_cache";

    private WeatherStore() { }

    static void save(Context ctx, Forecast.Report report) {
        SharedPreferences place = ctx.getSharedPreferences("place", Context.MODE_PRIVATE);
        String name = place.getString("name", "");
        if (name.isEmpty()) return;
        boolean fahrenheit = ctx.getSharedPreferences("options", Context.MODE_PRIVATE)
                .getBoolean("fahrenheit", "f".equalsIgnoreCase(ctx.getString(R.string.temperature_unit).trim()));
        ctx.getSharedPreferences(CACHE, Context.MODE_PRIVATE).edit()
                .putString("place", name)
                .putLong("temp", Double.doubleToRawLongBits(report.tempC))
                .putLong("feels", Double.doubleToRawLongBits(report.feelsC))
                .putInt("code", report.code)
                .putBoolean("day", report.day)
                .putInt("aqi", report.aqi)
                .putInt("humidity", report.humidity)
                .putInt("wind", report.windKmh)
                .putBoolean("fahrenheit", fahrenheit)
                .putLong("updated_ms", System.currentTimeMillis())
                .apply();
    }

    /** A new city must not leave the previous city's temperature on Home while the first fetch runs. */
    static void clear(Context ctx) {
        ctx.getSharedPreferences(CACHE, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
