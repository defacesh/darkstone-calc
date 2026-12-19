package com.darkstone.calculator

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val theme: AppTheme = AppTheme.Aurora,
    val accentColor: AccentColor = AccentColor.Purple,
    val keyStyle: KeyStyle = KeyStyle.Rounded,
    val density: LayoutDensity = LayoutDensity.Comfortable,
    val hapticsEnabled: Boolean = true,
    val defaultAngleMode: AngleMode = AngleMode.DEGREE,
    val scientificExpandedByDefault: Boolean = false,
)

/** SharedPreferences üzerinde küçük ve kalıcı bir ayar deposu. */
class SettingsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setTheme(theme: AppTheme) = update { it.copy(theme = theme) }

    fun setAccentColor(accent: AccentColor) = update { it.copy(accentColor = accent) }

    fun setKeyStyle(style: KeyStyle) = update { it.copy(keyStyle = style) }

    fun setDensity(density: LayoutDensity) = update { it.copy(density = density) }

    fun resetToDefaults() = update { AppSettings() }

    fun setHapticsEnabled(enabled: Boolean) = update { it.copy(hapticsEnabled = enabled) }

    fun setDefaultAngleMode(mode: AngleMode) = update { it.copy(defaultAngleMode = mode) }

    fun setScientificExpandedByDefault(enabled: Boolean) =
        update { it.copy(scientificExpandedByDefault = enabled) }

    private fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        prefs.edit()
            .putString(KEY_THEME, updated.theme.name)
            .putString(KEY_ACCENT, updated.accentColor.name)
            .putString(KEY_STYLE, updated.keyStyle.name)
            .putString(KEY_DENSITY, updated.density.name)
            .putBoolean(KEY_HAPTICS, updated.hapticsEnabled)
            .putString(KEY_ANGLE_MODE, updated.defaultAngleMode.name)
            .putBoolean(KEY_SCIENTIFIC, updated.scientificExpandedByDefault)
            .apply()
        _settings.value = updated
    }

    private fun load(): AppSettings {
        val savedTheme = prefs.getString(KEY_THEME, null)
            ?.let { name -> AppTheme.entries.firstOrNull { it.name == name } }
        // Eski sürümdeki "dinamik renk" anahtarından geçiş
        val legacyDynamic = prefs.getBoolean(KEY_LEGACY_DYNAMIC_COLOR, false)
        val theme = savedTheme ?: if (legacyDynamic) AppTheme.Dynamic else AppTheme.Aurora

        val keyStyle = prefs.getString(KEY_STYLE, null)
            ?.let { name -> KeyStyle.entries.firstOrNull { it.name == name } }
            ?: KeyStyle.Rounded

        val accent = prefs.getString(KEY_ACCENT, null)
            ?.let { name -> AccentColor.entries.firstOrNull { it.name == name } }
            ?: AccentColor.Purple

        val density = prefs.getString(KEY_DENSITY, null)
            ?.let { name -> LayoutDensity.entries.firstOrNull { it.name == name } }
            ?: LayoutDensity.Comfortable

        return AppSettings(
            theme = theme,
            accentColor = accent,
            keyStyle = keyStyle,
            density = density,
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            defaultAngleMode = if (prefs.getString(KEY_ANGLE_MODE, null) == AngleMode.RADIAN.name) {
                AngleMode.RADIAN
            } else {
                AngleMode.DEGREE
            },
            scientificExpandedByDefault = prefs.getBoolean(KEY_SCIENTIFIC, false),
        )
    }

    private companion object {
        const val PREFS_NAME = "darkstone_settings"
        const val KEY_THEME = "theme"
        const val KEY_STYLE = "key_style"
        const val KEY_ACCENT = "accent_color"
        const val KEY_DENSITY = "layout_density"
        const val KEY_LEGACY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_HAPTICS = "haptics"
        const val KEY_ANGLE_MODE = "angle_mode"
        const val KEY_SCIENTIFIC = "scientific_expanded"
    }
}
