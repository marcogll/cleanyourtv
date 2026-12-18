package io.github.sumyabazar1.weather;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

/**
 * Publishes the last current-conditions reading to the launcher, which draws the line under the clock. The
 * provider never touches the network: it only reads the cache the activity and the periodic job keep. It also
 * schedules that job when the launcher first asks for a reading, so installing the add-on is enough.
 */
public final class WeatherProvider extends ContentProvider {
    public static final String AUTHORITY = "io.github.sumyabazar1.weather.provider";
    public static final Uri CURRENT = Uri.parse("content://" + AUTHORITY + "/current");

    private static final String[] COLUMNS = {"place", "temp_c", "feels_c", "code", "day", "aqi",
            "humidity", "wind_kmh", "updated_ms", "fahrenheit"};
    private static final int JOB_ID = 1001;
    private static final long PERIOD_MS = 30 * 60_000L;

    @Override
    public boolean onCreate() {
        schedule(getContext());
        return true;
    }

    /** One periodic job, no service left in memory, and it is restored after a reboot. */
    static void schedule(Context ctx) {
        if (ctx == null) return;
        JobScheduler jobs = (JobScheduler) ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        if (jobs == null || jobs.getPendingJob(JOB_ID) != null) return;
        JobInfo info = new JobInfo.Builder(JOB_ID, new ComponentName(ctx, WeatherJobService.class))
                .setPeriodic(PERIOD_MS)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .build();
        jobs.schedule(info);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sortOrder) {
        if (!CURRENT.equals(uri)) return null;
        MatrixCursor rows = new MatrixCursor(COLUMNS);
        Context ctx = getContext();
        if (ctx == null) return rows;
        SharedPreferences p = ctx.getSharedPreferences(WeatherStore.CACHE, Context.MODE_PRIVATE);
        String place = p.getString("place", "");
        if (place.isEmpty()) return rows;   // no city chosen yet: the launcher shows a hint
        rows.addRow(new Object[] {
                place,
                Double.longBitsToDouble(p.getLong("temp", 0)),
                Double.longBitsToDouble(p.getLong("feels", 0)),
                p.getInt("code", -1),
                p.getBoolean("day", true) ? 1 : 0,
                p.getInt("aqi", -1),
                p.getInt("humidity", 0),
                p.getInt("wind", 0),
                p.getLong("updated_ms", 0),
                p.getBoolean("fahrenheit", false) ? 1 : 0
        });
        return rows;
    }

    @Override
    public String getType(Uri uri) {
        return "vnd.android.cursor.item/io.github.sumyabazar1.weather.current";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        return 0;
    }
}
