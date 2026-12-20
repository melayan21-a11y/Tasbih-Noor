package com.example.util

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.components.BeadDesign
import com.example.ui.components.BeadMaterial
import com.example.ui.components.BeadTension
import com.example.ui.theme.AppThemeStyle

class TasbihPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var soundType: SoundEffectType
        get() {
            val name = prefs.getString(KEY_SOUND_TYPE, SoundEffectType.WOOD_CLICK.name)
            return try {
                SoundEffectType.valueOf(name ?: SoundEffectType.WOOD_CLICK.name)
            } catch (e: Exception) {
                SoundEffectType.WOOD_CLICK
            }
        }
        set(value) {
            prefs.edit().putString(KEY_SOUND_TYPE, value.name).apply()
        }

    var hapticIntensity: HapticIntensity
        get() {
            val name = prefs.getString(KEY_HAPTIC_INTENSITY, HapticIntensity.MEDIUM.name)
            return try {
                HapticIntensity.valueOf(name ?: HapticIntensity.MEDIUM.name)
            } catch (e: Exception) {
                HapticIntensity.MEDIUM
            }
        }
        set(value) {
            prefs.edit().putString(KEY_HAPTIC_INTENSITY, value.name).apply()
        }

    var beadTension: BeadTension
        get() {
            val name = prefs.getString(KEY_BEAD_TENSION, BeadTension.STANDARD.name)
            return try {
                BeadTension.valueOf(name ?: BeadTension.STANDARD.name)
            } catch (e: Exception) {
                BeadTension.STANDARD
            }
        }
        set(value) {
            prefs.edit().putString(KEY_BEAD_TENSION, value.name).apply()
        }

    var singleBeadLock: Boolean
        get() = prefs.getBoolean(KEY_SINGLE_BEAD_LOCK, true)
        set(value) = prefs.edit().putBoolean(KEY_SINGLE_BEAD_LOCK, value).apply()

    var beadMaterial: BeadMaterial
        get() {
            val name = prefs.getString(KEY_BEAD_MATERIAL, BeadMaterial.OLIVE_WOOD.name)
            return try {
                BeadMaterial.valueOf(name ?: BeadMaterial.OLIVE_WOOD.name)
            } catch (e: Exception) {
                BeadMaterial.OLIVE_WOOD
            }
        }
        set(value) {
            prefs.edit().putString(KEY_BEAD_MATERIAL, value.name).apply()
        }

    var beadDesign: BeadDesign
        get() {
            val name = prefs.getString(KEY_BEAD_DESIGN, BeadDesign.CLASSIC_SMOOTH.name)
            return try {
                BeadDesign.valueOf(name ?: BeadDesign.CLASSIC_SMOOTH.name)
            } catch (_: Exception) {
                BeadDesign.CLASSIC_SMOOTH
            }
        }
        set(value) = prefs.edit().putString(KEY_BEAD_DESIGN, value.name).apply()

    var isNightMode: Boolean
        get() = prefs.getBoolean(KEY_IS_NIGHT_MODE, true)
        set(value) = prefs.edit().putBoolean(KEY_IS_NIGHT_MODE, value).apply()

    var appThemeStyle: AppThemeStyle
        get() {
            val saved = prefs.getString(KEY_APP_THEME_STYLE, null)
            if (saved != null) {
                try {
                    return AppThemeStyle.valueOf(saved)
                } catch (_: Exception) {}
            }
            return if (isNightMode) AppThemeStyle.MIDNIGHT_EMERALD else AppThemeStyle.RADIANT_IVORY
        }
        set(value) {
            prefs.edit()
                .putString(KEY_APP_THEME_STYLE, value.name)
                .putBoolean(KEY_IS_NIGHT_MODE, value.isDark)
                .apply()
            if (value.isDark) {
                lastDarkTheme = value
            } else {
                lastLightTheme = value
            }
        }

    var lastDarkTheme: AppThemeStyle
        get() {
            val saved = prefs.getString(KEY_LAST_DARK_THEME, AppThemeStyle.MIDNIGHT_EMERALD.name)
            return try {
                AppThemeStyle.valueOf(saved ?: AppThemeStyle.MIDNIGHT_EMERALD.name)
                    .takeIf { it.isDark } ?: AppThemeStyle.MIDNIGHT_EMERALD
            } catch (_: Exception) {
                AppThemeStyle.MIDNIGHT_EMERALD
            }
        }
        set(value) {
            if (value.isDark) prefs.edit().putString(KEY_LAST_DARK_THEME, value.name).apply()
        }

    var lastLightTheme: AppThemeStyle
        get() {
            val saved = prefs.getString(KEY_LAST_LIGHT_THEME, AppThemeStyle.RADIANT_IVORY.name)
            return try {
                AppThemeStyle.valueOf(saved ?: AppThemeStyle.RADIANT_IVORY.name)
                    .takeIf { !it.isDark } ?: AppThemeStyle.RADIANT_IVORY
            } catch (_: Exception) {
                AppThemeStyle.RADIANT_IVORY
            }
        }
        set(value) {
            if (!value.isDark) prefs.edit().putString(KEY_LAST_LIGHT_THEME, value.name).apply()
        }

    var keepScreenAwake: Boolean
        get() = prefs.getBoolean(KEY_KEEP_SCREEN_AWAKE, true)
        set(value) = prefs.edit().putBoolean(KEY_KEEP_SCREEN_AWAKE, value).apply()

    var selectedDhikrId: Long
        get() = prefs.getLong(KEY_SELECTED_DHIKR_ID, 1L)
        set(value) = prefs.edit().putLong(KEY_SELECTED_DHIKR_ID, value).apply()

    var savedTargetCount: Int
        get() = prefs.getInt(KEY_TARGET_COUNT, 33)
        set(value) = prefs.edit().putInt(KEY_TARGET_COUNT, value).apply()

    var isSalahSetMode: Boolean
        get() = prefs.getBoolean(KEY_IS_SALAH_SET_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_SALAH_SET_MODE, value).apply()

    // Prayer Times & Qibla Settings
    var selectedCityName: String
        get() = prefs.getString(KEY_CITY_NAME, "Makkah") ?: "Makkah"
        set(value) = prefs.edit().putString(KEY_CITY_NAME, value).apply()

    var selectedCityCountry: String
        get() = prefs.getString(KEY_CITY_COUNTRY, "Saudi Arabia") ?: "Saudi Arabia"
        set(value) = prefs.edit().putString(KEY_CITY_COUNTRY, value).apply()

    var selectedLatitude: Double
        get() = prefs.getFloat(KEY_LATITUDE, 21.4225f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_LATITUDE, value.toFloat()).apply()

    var selectedLongitude: Double
        get() = prefs.getFloat(KEY_LONGITUDE, 39.8262f).toDouble()
        set(value) = prefs.edit().putFloat(KEY_LONGITUDE, value.toFloat()).apply()

    var selectedCalculationMethod: String
        get() = prefs.getString(KEY_CALC_METHOD, "UMM_AL_QURA") ?: "UMM_AL_QURA"
        set(value) = prefs.edit().putString(KEY_CALC_METHOD, value).apply()

    var selectedAsrJuristic: String
        get() = prefs.getString(KEY_ASR_JURISTIC, "STANDARD") ?: "STANDARD"
        set(value) = prefs.edit().putString(KEY_ASR_JURISTIC, value).apply()

    // Quick Widget Cached Count
    var widgetTodayCount: Int
        get() = prefs.getInt(KEY_WIDGET_TODAY_COUNT, 0)
        set(value) = prefs.edit().putInt(KEY_WIDGET_TODAY_COUNT, value).apply()

    var widgetStreakDays: Int
        get() = prefs.getInt(KEY_WIDGET_STREAK_DAYS, 0)
        set(value) = prefs.edit().putInt(KEY_WIDGET_STREAK_DAYS, value).apply()

    var widgetReminderIndex: Int
        get() = prefs.getInt(KEY_WIDGET_REMINDER_INDEX, 0)
        set(value) = prefs.edit().putInt(KEY_WIDGET_REMINDER_INDEX, value).apply()

    // Daily Target Goal & Sanctuary Focus / Chimes
    var dailyGoalTarget: Int
        get() = prefs.getInt(KEY_DAILY_GOAL_TARGET, 300).coerceAtLeast(10)
        set(value) = prefs.edit().putInt(KEY_DAILY_GOAL_TARGET, value.coerceAtLeast(10)).apply()

    var milestoneChimeEnabled: Boolean
        get() = prefs.getBoolean(KEY_MILESTONE_CHIME_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MILESTONE_CHIME_ENABLED, value).apply()

    var isFocusMode: Boolean
        get() = prefs.getBoolean(KEY_FOCUS_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_FOCUS_MODE, value).apply()

    var noorRippleEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOOR_RIPPLE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_NOOR_RIPPLE_ENABLED, value).apply()

    var learnedAllahNames: Set<Int>
        get() {
            val raw = prefs.getString(KEY_LEARNED_ALLAH_NAMES, "") ?: ""
            if (raw.isBlank()) return emptySet()
            return raw.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        }
        set(value) {
            prefs.edit()
                .putString(KEY_LEARNED_ALLAH_NAMES, value.sorted().joinToString(","))
                .apply()
        }

    fun isReminderEnabled(id: Int, defaultEnabled: Boolean): Boolean =
        prefs.getBoolean("pref_reminder_enabled_$id", defaultEnabled)

    fun setReminderEnabled(id: Int, enabled: Boolean) {
        prefs.edit().putBoolean("pref_reminder_enabled_$id", enabled).apply()
    }

    fun getReminderHour(id: Int, defaultHour: Int): Int =
        prefs.getInt("pref_reminder_hour_$id", defaultHour)

    fun getReminderMinute(id: Int, defaultMinute: Int): Int =
        prefs.getInt("pref_reminder_minute_$id", defaultMinute)

    fun setReminderTime(id: Int, hour: Int, minute: Int) {
        prefs.edit()
            .putInt("pref_reminder_hour_$id", hour)
            .putInt("pref_reminder_minute_$id", minute)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "tasbih_user_preferences"
        private const val KEY_SOUND_TYPE = "pref_sound_type"
        private const val KEY_HAPTIC_INTENSITY = "pref_haptic_intensity"
        private const val KEY_BEAD_TENSION = "pref_bead_tension"
        private const val KEY_SINGLE_BEAD_LOCK = "pref_single_bead_lock"
        private const val KEY_BEAD_MATERIAL = "pref_bead_material"
        private const val KEY_BEAD_DESIGN = "pref_bead_design"
        private const val KEY_IS_NIGHT_MODE = "pref_is_night_mode"
        private const val KEY_APP_THEME_STYLE = "pref_app_theme_style"
        private const val KEY_LAST_DARK_THEME = "pref_last_dark_theme"
        private const val KEY_LAST_LIGHT_THEME = "pref_last_light_theme"
        private const val KEY_KEEP_SCREEN_AWAKE = "pref_keep_screen_awake"
        private const val KEY_SELECTED_DHIKR_ID = "pref_selected_dhikr_id"
        private const val KEY_TARGET_COUNT = "pref_target_count"
        private const val KEY_IS_SALAH_SET_MODE = "pref_is_salah_set_mode"
        private const val KEY_CITY_NAME = "pref_city_name"
        private const val KEY_CITY_COUNTRY = "pref_city_country"
        private const val KEY_LATITUDE = "pref_latitude"
        private const val KEY_LONGITUDE = "pref_longitude"
        private const val KEY_CALC_METHOD = "pref_calc_method"
        private const val KEY_ASR_JURISTIC = "pref_asr_juristic"
        private const val KEY_WIDGET_TODAY_COUNT = "pref_widget_today_count"
        private const val KEY_WIDGET_STREAK_DAYS = "pref_widget_streak_days"
        private const val KEY_WIDGET_REMINDER_INDEX = "pref_widget_reminder_index"
        private const val KEY_DAILY_GOAL_TARGET = "pref_daily_goal_target"
        private const val KEY_MILESTONE_CHIME_ENABLED = "pref_milestone_chime_enabled"
        private const val KEY_FOCUS_MODE = "pref_focus_mode"
        private const val KEY_NOOR_RIPPLE_ENABLED = "pref_noor_ripple_enabled"
        private const val KEY_LEARNED_ALLAH_NAMES = "pref_learned_allah_names"
    }
}

