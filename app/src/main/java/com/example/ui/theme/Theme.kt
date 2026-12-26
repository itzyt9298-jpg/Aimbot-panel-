package com.example.ui.theme

import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AnimationSpeed
import com.example.data.preferences.GlowIntensity
import com.example.data.preferences.LanguageMode
import com.example.data.preferences.RgbMode
import java.util.Locale

@Immutable
data class RgbVisualState(
  val mode: RgbMode = RgbMode.CRIMSON_STATIC,
  val intensity: GlowIntensity = GlowIntensity.BALANCED,
  val speed: AnimationSpeed = AnimationSpeed.NORMAL,
  val phase: Float = 0f,
  val primaryAccent: Color = TacticalCrimson,
  val secondaryAccent: Color = AlertScarlet,
  val glowAlpha: Float = 0.68f,
) {
  fun borderBrush(strength: Float = 1f): Brush {
    val alpha = (glowAlpha * strength).coerceIn(0.15f, 1f)
    return when (mode) {
      RgbMode.CRIMSON_STATIC ->
        Brush.linearGradient(
          colors =
            listOf(
              TacticalCrimson.copy(alpha = alpha),
              HairlineBorder,
              AlertScarlet.copy(alpha = alpha * 0.6f),
            )
        )
      RgbMode.CRIMSON_PULSE -> {
        val pulse = 0.45f + 0.55f * (0.5f + 0.5f * kotlin.math.sin(phase * 2f * Math.PI).toFloat())
        Brush.linearGradient(
          colors =
            listOf(
              AlertScarlet.copy(alpha = (alpha * pulse).coerceIn(0.2f, 1f)),
              DeepCrimson.copy(alpha = (alpha * pulse * 0.7f).coerceIn(0.15f, 0.9f)),
              TacticalCrimson.copy(alpha = (alpha * pulse).coerceIn(0.2f, 1f)),
            )
        )
      }
      RgbMode.SPECTRUM_WAVE -> {
        val c1 = sampleSpectrum(phase)
        val c2 = sampleSpectrum((phase + 0.33f) % 1f)
        val c3 = sampleSpectrum((phase + 0.66f) % 1f)
        Brush.linearGradient(
          colors = listOf(c1.copy(alpha = alpha), c2.copy(alpha = alpha), c3.copy(alpha = alpha)),
          start = Offset(0f, 0f),
          end = Offset(600f, 400f),
        )
      }
      RgbMode.STEALTH_WHITE ->
        Brush.linearGradient(
          colors =
            listOf(
              StealthSilver.copy(alpha = alpha * 0.8f),
              HairlineBorder,
              StealthGraphite.copy(alpha = alpha * 0.6f),
            )
        )
    }
  }

  fun ringColors(): List<Color> {
    return when (mode) {
      RgbMode.CRIMSON_STATIC -> listOf(TacticalCrimson, AlertScarlet, DeepCrimson, TacticalCrimson)
      RgbMode.CRIMSON_PULSE -> {
        val wave = 0.5f + 0.5f * kotlin.math.sin(phase * 2f * Math.PI).toFloat()
        val hi = lerp(TacticalCrimson, AlertScarlet, wave)
        val lo = lerp(DeepCrimson, TacticalCrimson, wave)
        listOf(hi, lo, hi, lo, hi)
      }
      RgbMode.SPECTRUM_WAVE ->
        listOf(
          sampleSpectrum(phase),
          sampleSpectrum((phase + 0.25f) % 1f),
          sampleSpectrum((phase + 0.5f) % 1f),
          sampleSpectrum((phase + 0.75f) % 1f),
          sampleSpectrum(phase),
        )
      RgbMode.STEALTH_WHITE -> listOf(StealthSilver, StealthGraphite, PureWhite, StealthSilver)
    }
  }
}

fun sampleSpectrum(t: Float): Color {
  val stops = listOf(RgbCrimson, RgbAmber, RgbCyan, RgbViolet, RgbMagenta, RgbCrimson)
  val wrapped = ((t % 1f) + 1f) % 1f
  val scaled = wrapped * (stops.size - 1)
  val index = scaled.toInt().coerceIn(0, stops.size - 2)
  val local = scaled - index
  return lerp(stops[index], stops[index + 1], local)
}

val LocalRgbStyle = staticCompositionLocalOf { RgbVisualState() }

private val CapaShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun CapaAutomaticoTheme(
  rgbMode: RgbMode = RgbMode.CRIMSON_STATIC,
  glowIntensity: GlowIntensity = GlowIntensity.BALANCED,
  animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
  languageMode: LanguageMode = LanguageMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val animatedPhase =
    if (rgbMode == RgbMode.CRIMSON_PULSE || rgbMode == RgbMode.SPECTRUM_WAVE) {
      val transition = rememberInfiniteTransition(label = "rgb_engine")
      val phase by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = animationSpeed.durationMs, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "rgb_phase",
        )
      phase
    } else {
      0f
    }

  val primaryAccent =
    when (rgbMode) {
      RgbMode.CRIMSON_STATIC -> TacticalCrimson
      RgbMode.CRIMSON_PULSE -> {
        val wave = 0.5f + 0.5f * kotlin.math.sin(animatedPhase * 2f * Math.PI).toFloat()
        lerp(TacticalCrimson, AlertScarlet, wave * 0.85f)
      }
      RgbMode.SPECTRUM_WAVE -> sampleSpectrum(animatedPhase)
      RgbMode.STEALTH_WHITE -> StealthSilver
    }

  val secondaryAccent =
    when (rgbMode) {
      RgbMode.CRIMSON_STATIC -> AlertScarlet
      RgbMode.CRIMSON_PULSE -> TacticalCrimson
      RgbMode.SPECTRUM_WAVE -> sampleSpectrum((animatedPhase + 0.35f) % 1f)
      RgbMode.STEALTH_WHITE -> StealthGraphite
    }

  val onPrimaryColor =
    if (rgbMode == RgbMode.STEALTH_WHITE || rgbMode == RgbMode.SPECTRUM_WAVE) ObsidianBg else PureWhite

  val colorScheme =
    darkColorScheme(
      primary = primaryAccent,
      onPrimary = onPrimaryColor,
      primaryContainer = DeepCrimson,
      onPrimaryContainer = PureWhite,
      secondary = secondaryAccent,
      onSecondary = ObsidianBg,
      secondaryContainer = SlateContainer,
      onSecondaryContainer = PureWhite,
      tertiary = PureWhite,
      onTertiary = ObsidianBg,
      background = ObsidianBg,
      onBackground = PureWhite,
      surface = CarbonSurface,
      onSurface = PureWhite,
      surfaceVariant = GraphitePanel,
      onSurfaceVariant = CoolSlate,
      outline = HairlineBorder,
      outlineVariant = SlateContainer,
      error = AlertScarlet,
      onError = ObsidianBg,
      errorContainer = StatusRedBg,
      onErrorContainer = AlertScarlet,
    )

  val rgbState =
    RgbVisualState(
      mode = rgbMode,
      intensity = glowIntensity,
      speed = animationSpeed,
      phase = animatedPhase,
      primaryAccent = primaryAccent,
      secondaryAccent = secondaryAccent,
      glowAlpha = glowIntensity.alphaFactor,
    )

  val baseContext = LocalContext.current
  val localizedPair =
    remember(baseContext, languageMode) {
      if (languageMode == LanguageMode.SYSTEM || languageMode.tag == null) {
        baseContext to baseContext.resources.configuration
      } else {
        val locale = java.util.Locale.forLanguageTag(languageMode.tag)
        java.util.Locale.setDefault(locale)
        val config = Configuration(baseContext.resources.configuration)
        config.setLocale(locale)
        baseContext.createConfigurationContext(config) to config
      }
    }

  CompositionLocalProvider(
    LocalRgbStyle provides rgbState,
    LocalContext provides localizedPair.first,
    androidx.compose.ui.platform.LocalConfiguration provides localizedPair.second,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CapaTypography,
      shapes = CapaShapes,
      content = content,
    )
  }
}
