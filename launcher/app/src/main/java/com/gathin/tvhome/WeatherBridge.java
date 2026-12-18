package com.gathin.tvhome;

import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The current-weather line under the clock. The launcher never goes online: the Weather add-on fetches from
 * Open-Meteo and publishes a small row through its content provider. This class only reads that row, watches
 * it while Home is in front, and keeps the TV's D-pad path untouched (the line is not focusable).
 */
final class WeatherBridge {
    private static final Uri URI = Uri.parse("content://io.github.sumyabazar1.weather.provider/current");
    /** Twelve hours: an old reading is worse than a hint to open the Weather app. */
    private static final long MAX_AGE_MS = 12 * 60 * 60_000L;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private final Context ctx;
    private final TextView view;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ContentObserver observer = new ContentObserver(main) {
        @Override
        public void onChange(boolean selfChange) {
            refresh();
        }
    };
    private boolean registered;

    WeatherBridge(Context ctx, TextView view) {
        this.ctx = ctx;
        this.view = view;
    }

    /** Home is in front: watch the provider and take its first reading. */
    void start() {
        if (!registered) {
            ctx.getContentResolver().registerContentObserver(URI, false, observer);
            registered = true;
        }
        refresh();
    }

    /** Home is not in front: the cursor and the observer are let go. */
    void stop() {
        if (registered) {
            ctx.getContentResolver().unregisterContentObserver(observer);
            registered = false;
        }
    }

    void refresh() {
        IO.execute(() -> {
            final String text = read();
            main.post(() -> {
                if (text == null) {
                    view.setVisibility(View.GONE);
                } else {
                    view.setText(text);
                    view.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private String read() {
        Cursor c = null;
        try {
            c = ctx.getContentResolver().query(URI, null, null, null, null);
            if (c == null || !c.moveToFirst()) return ctx.getString(R.string.weather_no_city);
            int placeCol = c.getColumnIndex("place");
            int tempCol = c.getColumnIndex("temp_c");
            int codeCol = c.getColumnIndex("code");
            int timeCol = c.getColumnIndex("updated_ms");
            int unitCol = c.getColumnIndex("fahrenheit");
            if (placeCol < 0 || tempCol < 0 || timeCol < 0) return ctx.getString(R.string.weather_no_data);
            String place = c.getString(placeCol);
            if (place == null || place.isEmpty()) return ctx.getString(R.string.weather_no_city);
            long age = System.currentTimeMillis() - c.getLong(timeCol);
            if (age < 0 || age > MAX_AGE_MS) return ctx.getString(R.string.weather_no_data);
            boolean fahrenheit = unitCol >= 0 && c.getInt(unitCol) != 0;
            double tempC = c.getDouble(tempCol);
            int degrees = fahrenheit ? Math.round((float) (tempC * 9.0 / 5.0 + 32)) : (int) Math.round(tempC);
            String sky = condition(codeCol >= 0 ? c.getInt(codeCol) : -1);
            return ctx.getString(fahrenheit ? R.string.weather_line_f : R.string.weather_line, degrees, sky, place);
        } catch (Exception e) {
            return ctx.getString(R.string.weather_no_data);
        } finally {
            if (c != null) c.close();
        }
    }

    /** WMO weather codes, as published by Open-Meteo. */
    private String condition(int code) {
        switch (code) {
            case 0: return ctx.getString(R.string.weather_clear);
            case 1: return ctx.getString(R.string.weather_fair);
            case 2: return ctx.getString(R.string.weather_partly);
            case 3: return ctx.getString(R.string.weather_cloudy);
            case 45:
            case 48: return ctx.getString(R.string.weather_fog);
            case 51:
            case 53:
            case 55:
            case 56:
            case 57: return ctx.getString(R.string.weather_drizzle);
            case 61:
            case 63:
            case 65:
            case 66:
            case 67: return ctx.getString(R.string.weather_rain);
            case 71:
            case 73:
            case 75:
            case 77: return ctx.getString(R.string.weather_snow);
            case 80:
            case 81:
            case 82: return ctx.getString(R.string.weather_showers);
            case 85:
            case 86: return ctx.getString(R.string.weather_snow_showers);
            case 95:
            case 96:
            case 99: return ctx.getString(R.string.weather_thunder);
            default: return ctx.getString(R.string.weather_unknown);
        }
    }
}
