package com.noorcalendar.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class WallpaperId(val psName: String, val enName: String) {
    ISLAMIC_EMERALD("شنه اسلامی هندسه", "Emerald Geometry"),
    MOONLIT_NIGHT("سپوږمۍ او ستوری", "Moonlit Night"),
    MOUNTAIN_DAWN("غرنی سهار", "Mountain Dawn"),
    GOLDEN_DUNES("طلایی صحرا", "Golden Dunes"),
    OCEAN_WAVES("آبی سمندر او څپې", "Ocean Waves"),
    RAINY_BOKEH("بارانی آرامښت", "Rainy Glow")
}

enum class ThemeAccentId(val psName: String, val enName: String, val hex: Long) {
    EMERALD("زرغون (شنه)", "Islamic Emerald", 0xFF0B6B46),
    SAPPHIRE("آبی یاقوت", "Royal Sapphire", 0xFF1D4ED8),
    GOLD("طلایی کهربا", "Warm Gold", 0xFFB45309),
    CRIMSON("عنابی شاهی", "Royal Crimson", 0xFF9F1239),
    INDIGO("نیلی آرام", "Deep Indigo", 0xFF4338CA)
}

enum class AppLanguage { PS, EN }

data class NoorCalendarSettings(
    val language: AppLanguage = AppLanguage.PS,
    val nightMode: Boolean = false,
    val accent: ThemeAccentId = ThemeAccentId.EMERALD,
    val wallpaper: WallpaperId = WallpaperId.ISLAMIC_EMERALD,
    val hijriOffset: Int = 0,
    val use24Hour: Boolean = false,
    val showSeconds: Boolean = true,
    val showNotificationDate: Boolean = true,
    val showOnLockScreen: Boolean = true
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "noor_calendar_settings"
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val ACCENT = stringPreferencesKey("accent")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_NOTIFICATION_DATE = booleanPreferencesKey("show_notification_date")
        val SHOW_ON_LOCK_SCREEN = booleanPreferencesKey("show_on_lock_screen")
    }

    val settingsFlow: Flow<NoorCalendarSettings> = context.settingsDataStore.data.map { prefs ->
        NoorCalendarSettings(
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.PS,
            nightMode = prefs[Keys.NIGHT_MODE] ?: false,
            accent = prefs[Keys.ACCENT]?.let { runCatching { ThemeAccentId.valueOf(it) }.getOrNull() } ?: ThemeAccentId.EMERALD,
            wallpaper = prefs[Keys.WALLPAPER]?.let { runCatching { WallpaperId.valueOf(it) }.getOrNull() } ?: WallpaperId.ISLAMIC_EMERALD,
            hijriOffset = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            showNotificationDate = prefs[Keys.SHOW_NOTIFICATION_DATE] ?: true,
            showOnLockScreen = prefs[Keys.SHOW_ON_LOCK_SCREEN] ?: true
        )
    }

    suspend fun update(transform: (NoorCalendarSettings) -> NoorCalendarSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = NoorCalendarSettings(
                language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() } ?: AppLanguage.PS,
                nightMode = prefs[Keys.NIGHT_MODE] ?: false,
                accent = prefs[Keys.ACCENT]?.let { runCatching { ThemeAccentId.valueOf(it) }.getOrNull() } ?: ThemeAccentId.EMERALD,
                wallpaper = prefs[Keys.WALLPAPER]?.let { runCatching { WallpaperId.valueOf(it) }.getOrNull() } ?: WallpaperId.ISLAMIC_EMERALD,
                hijriOffset = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
                use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
                showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
                showNotificationDate = prefs[Keys.SHOW_NOTIFICATION_DATE] ?: true,
                showOnLockScreen = prefs[Keys.SHOW_ON_LOCK_SCREEN] ?: true
            )
            val next = transform(current)
            prefs[Keys.LANGUAGE] = next.language.name
            prefs[Keys.NIGHT_MODE] = next.nightMode
            prefs[Keys.ACCENT] = next.accent.name
            prefs[Keys.WALLPAPER] = next.wallpaper.name
            prefs[Keys.HIJRI_OFFSET] = next.hijriOffset.coerceIn(-2, 2)
            prefs[Keys.USE_24_HOUR] = next.use24Hour
            prefs[Keys.SHOW_SECONDS] = next.showSeconds
            prefs[Keys.SHOW_NOTIFICATION_DATE] = next.showNotificationDate
            prefs[Keys.SHOW_ON_LOCK_SCREEN] = next.showOnLockScreen
        }
    }
}
