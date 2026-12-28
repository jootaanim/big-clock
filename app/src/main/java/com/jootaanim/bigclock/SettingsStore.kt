package com.jootaanim.bigclock

import android.content.Context

/** 앱 설정 값 — 전부 기기 안 SharedPreferences 에만 저장한다. */
data class ClockSettings(
    val themeId: String = AppThemes.WHITE,
    val use24Hour: Boolean = false,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val keepScreenOn: Boolean = true,
    val brightnessPercent: Int = 100,
    val language: String = "",
    val fontSizeStep: Int = 0,
    val analog: Boolean = false,
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): ClockSettings = ClockSettings(
        themeId = prefs.getString(KEY_THEME, AppThemes.WHITE) ?: AppThemes.WHITE,
        use24Hour = prefs.getBoolean(KEY_USE_24H, false),
        showSeconds = prefs.getBoolean(KEY_SHOW_SECONDS, true),
        showDate = prefs.getBoolean(KEY_SHOW_DATE, true),
        keepScreenOn = prefs.getBoolean(KEY_KEEP_ON, true),
        brightnessPercent = prefs.getInt(KEY_BRIGHTNESS, 100).coerceIn(MIN_BRIGHTNESS, 100),
        language = prefs.getString(KEY_LANGUAGE, "") ?: "",
        fontSizeStep = prefs.getInt(KEY_FONT_STEP, 0).coerceIn(0, 2),
        analog = prefs.getBoolean(KEY_ANALOG, false),
    )

    fun save(settings: ClockSettings) {
        prefs.edit()
            .putString(KEY_THEME, settings.themeId)
            .putBoolean(KEY_USE_24H, settings.use24Hour)
            .putBoolean(KEY_SHOW_SECONDS, settings.showSeconds)
            .putBoolean(KEY_SHOW_DATE, settings.showDate)
            .putBoolean(KEY_KEEP_ON, settings.keepScreenOn)
            .putInt(KEY_BRIGHTNESS, settings.brightnessPercent.coerceIn(MIN_BRIGHTNESS, 100))
            .putString(KEY_LANGUAGE, settings.language)
            .putInt(KEY_FONT_STEP, settings.fontSizeStep.coerceIn(0, 2))
            .putBoolean(KEY_ANALOG, settings.analog)
            .commit()
    }

    fun clear() {
        prefs.edit().clear().commit()
    }

    companion object {
        const val PREFS_NAME = "big_clock_prefs"
        const val KEY_THEME = "theme_id"
        const val KEY_USE_24H = "use_24h"
        const val KEY_SHOW_SECONDS = "show_seconds"
        const val KEY_SHOW_DATE = "show_date"
        const val KEY_KEEP_ON = "keep_screen_on"
        const val KEY_BRIGHTNESS = "brightness_percent"
        const val KEY_LANGUAGE = "language"
        const val KEY_FONT_STEP = "font_size_step"
        const val KEY_ANALOG = "analog_clock"

        const val MIN_BRIGHTNESS = 10
        const val DEFAULT_TIMER_MS = 3 * 60 * 1000L

        fun readLanguage(context: Context): String =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LANGUAGE, "") ?: ""

        fun readFontStep(context: Context): Int =
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_FONT_STEP, 0).coerceIn(0, 2)
    }
}
