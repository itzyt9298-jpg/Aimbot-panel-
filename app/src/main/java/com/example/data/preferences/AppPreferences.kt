package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.capaPrefsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "capa_automatico_prefs")

enum class RgbMode(val key: String) {
  CRIMSON_STATIC("CRIMSON_STATIC"),
  CRIMSON_PULSE("CRIMSON_PULSE"),
  SPECTRUM_WAVE("SPECTRUM_WAVE"),
  STEALTH_WHITE("STEALTH_WHITE");

  companion object {
    fun fromKey(key: String?): RgbMode = entries.find { it.key == key } ?: CRIMSON_STATIC
  }
}

enum class GlowIntensity(val key: String, val alphaFactor: Float) {
  SUBTLE("SUBTLE", 0.38f),
  BALANCED("BALANCED", 0.68f),
  VIVID("VIVID", 1.0f);

  companion object {
    fun fromKey(key: String?): GlowIntensity = entries.find { it.key == key } ?: BALANCED
  }
}

enum class AnimationSpeed(val key: String, val durationMs: Int) {
  SLOW("SLOW", 5200),
  NORMAL("NORMAL", 3200),
  FAST("FAST", 1600);

  companion object {
    fun fromKey(key: String?): AnimationSpeed = entries.find { it.key == key } ?: NORMAL
  }
}

enum class LanguageMode(val key: String, val tag: String?) {
  SYSTEM("SYSTEM", null),
  EN("EN", "en"),
  PT("PT", "pt-BR"),
  ES("ES", "es");

  companion object {
    fun fromKey(key: String?): LanguageMode = entries.find { it.key == key } ?: SYSTEM
  }
}

data class AppPreferences(
  val rgbMode: RgbMode = RgbMode.CRIMSON_STATIC,
  val glowIntensity: GlowIntensity = GlowIntensity.BALANCED,
  val animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
  val languageMode: LanguageMode = LanguageMode.SYSTEM,
  val hapticFeedbackEnabled: Boolean = true,
  val confirmBeforeStart: Boolean = true,
  val keepScreenOn: Boolean = false,
  val defaultDelayMs: Int = 80,
  val defaultTimeoutSec: Int = 60,
  val starterSeeded: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val RGB_MODE = stringPreferencesKey("rgb_mode")
    val GLOW_INTENSITY = stringPreferencesKey("glow_intensity")
    val ANIMATION_SPEED = stringPreferencesKey("animation_speed")
    val LANGUAGE_MODE = stringPreferencesKey("language_mode")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    val CONFIRM_BEFORE_START = booleanPreferencesKey("confirm_before_start")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val DEFAULT_DELAY_MS = intPreferencesKey("default_delay_ms")
    val DEFAULT_TIMEOUT_SEC = intPreferencesKey("default_timeout_sec")
    val STARTER_SEEDED = booleanPreferencesKey("starter_seeded")
  }

  val preferences: Flow<AppPreferences> =
    context.capaPrefsDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(androidx.datastore.preferences.core.emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        AppPreferences(
          rgbMode = RgbMode.fromKey(prefs[Keys.RGB_MODE]),
          glowIntensity = GlowIntensity.fromKey(prefs[Keys.GLOW_INTENSITY]),
          animationSpeed = AnimationSpeed.fromKey(prefs[Keys.ANIMATION_SPEED]),
          languageMode = LanguageMode.fromKey(prefs[Keys.LANGUAGE_MODE]),
          hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
          confirmBeforeStart = prefs[Keys.CONFIRM_BEFORE_START] ?: true,
          keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
          defaultDelayMs = prefs[Keys.DEFAULT_DELAY_MS] ?: 80,
          defaultTimeoutSec = prefs[Keys.DEFAULT_TIMEOUT_SEC] ?: 60,
          starterSeeded = prefs[Keys.STARTER_SEEDED] ?: false,
        )
      }

  suspend fun setRgbMode(mode: RgbMode) {
    context.capaPrefsDataStore.edit { it[Keys.RGB_MODE] = mode.key }
  }

  suspend fun setGlowIntensity(intensity: GlowIntensity) {
    context.capaPrefsDataStore.edit { it[Keys.GLOW_INTENSITY] = intensity.key }
  }

  suspend fun setAnimationSpeed(speed: AnimationSpeed) {
    context.capaPrefsDataStore.edit { it[Keys.ANIMATION_SPEED] = speed.key }
  }

  suspend fun setLanguageMode(language: LanguageMode) {
    context.capaPrefsDataStore.edit { it[Keys.LANGUAGE_MODE] = language.key }
  }

  suspend fun setHapticFeedback(enabled: Boolean) {
    context.capaPrefsDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
  }

  suspend fun setConfirmBeforeStart(enabled: Boolean) {
    context.capaPrefsDataStore.edit { it[Keys.CONFIRM_BEFORE_START] = enabled }
  }

  suspend fun setKeepScreenOn(enabled: Boolean) {
    context.capaPrefsDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
  }

  suspend fun setDefaultDelayMs(delayMs: Int) {
    context.capaPrefsDataStore.edit { it[Keys.DEFAULT_DELAY_MS] = delayMs.coerceIn(20, 1000) }
  }

  suspend fun setDefaultTimeoutSec(timeoutSec: Int) {
    context.capaPrefsDataStore.edit { it[Keys.DEFAULT_TIMEOUT_SEC] = timeoutSec.coerceIn(10, 600) }
  }

  suspend fun markStarterSeeded() {
    context.capaPrefsDataStore.edit { it[Keys.STARTER_SEEDED] = true }
  }

  suspend fun resetPreferences() {
    context.capaPrefsDataStore.edit {
      it.clear()
      it[Keys.STARTER_SEEDED] = true
    }
  }
}
