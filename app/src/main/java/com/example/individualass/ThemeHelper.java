package com.example.individualass;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.widget.Button;
import androidx.core.content.ContextCompat;

public class ThemeHelper {
    private static final String PREF_NAME = "WattWatchPrefs";
    private static final String KEY_THEME = "app_theme";

    // Themes constants
    public static final String THEME_BLUE = "blue";
    public static final String THEME_GREEN = "green";
    public static final String THEME_PURPLE = "purple";
    public static final String THEME_DARK = "dark";

    // Saves user selected theme color index
    public static void saveTheme(Context context, String themeName) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_THEME, themeName).apply();
    }

    // Fetches the active saved theme profile string name indicator
    public static String getSavedTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_THEME, THEME_BLUE); // Defaults to Blue
    }

    // Dynamic Engine applying coloring layouts to individual view screen instances
    public static void applyThemeToButton(Context context, Button button, boolean isPrimary) {
        String currentTheme = getSavedTheme(context);
        int colorResId;

        switch (currentTheme) {
            case THEME_GREEN:
                colorResId = isPrimary ? R.color.theme_green_primary : R.color.theme_green_secondary;
                break;
            case THEME_PURPLE:
                colorResId = isPrimary ? R.color.theme_purple_primary : R.color.theme_purple_secondary;
                break;
            case THEME_DARK:
                colorResId = isPrimary ? R.color.theme_dark_primary : R.color.theme_dark_secondary;
                break;
            case THEME_BLUE:
            default:
                colorResId = isPrimary ? R.color.theme_blue_primary : R.color.theme_blue_secondary;
                break;
        }

        // Tint the background color tint of buttons smoothly
        int color = ContextCompat.getColor(context, colorResId);
        button.setBackgroundTintList(ColorStateList.valueOf(color));
    }
}