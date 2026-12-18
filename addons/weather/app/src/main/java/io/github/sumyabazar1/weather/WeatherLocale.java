package io.github.sumyabazar1.weather;

import android.content.Context;
import android.content.res.Configuration;

import java.util.Locale;

/**
 * The TV's system language is English, but this fork is set up for Latin American Spanish like the launcher.
 * Wrapping the activity's context picks values-b+es+419 without changing the system language or the TV.
 */
final class WeatherLocale {
    private static final Locale WANTED = new Locale("es", "419");

    private WeatherLocale() { }

    static Context wrap(Context base) {
        Locale.setDefault(WANTED);
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(WANTED);
        return base.createConfigurationContext(config);
    }
}
