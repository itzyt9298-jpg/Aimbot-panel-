package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.AnimationSpeed
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.GlowIntensity
import com.example.data.preferences.LanguageMode
import com.example.data.preferences.RgbMode
import com.example.ui.components.RgbAccentBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertScarlet
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.GraphitePanel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.PureWhite
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
  prefs: AppPreferences,
  onRgbModeChange: (RgbMode) -> Unit,
  onGlowIntensityChange: (GlowIntensity) -> Unit,
  onAnimationSpeedChange: (AnimationSpeed) -> Unit,
  onLanguageChange: (LanguageMode) -> Unit,
  onDefaultDelayChange: (Int) -> Unit,
  onDefaultTimeoutChange: (Int) -> Unit,
  onHapticsChange: (Boolean) -> Unit,
  onConfirmStartChange: (Boolean) -> Unit,
  onKeepScreenOnChange: (Boolean) -> Unit,
  onResetConfiguration: (Boolean) -> Unit,
  onOpenAbout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rgb = LocalRgbStyle.current
  var showResetDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header
    item {
      Column {
        Text(
          text = stringResource(R.string.settings_title),
          style = MaterialTheme.typography.headlineMedium,
          color = PureWhite,
        )
        Text(
          text = stringResource(R.string.settings_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSlate,
        )
      }
    }

    // Theme & RGB Lighting Section
    item {
      TacticalCard(accentBorder = true, borderStrength = 0.85f) {
        SectionHeader(
          title = stringResource(R.string.settings_section_theme),
          icon = Icons.Filled.ColorLens,
        )
        Spacer(Modifier.height(10.dp))

        // Live Lighting Preview
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(GraphitePanel)
              .border(1.4.dp, rgb.borderBrush(1f), RoundedCornerShape(12.dp))
              .padding(12.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.settings_rgb_preview),
              style = MaterialTheme.typography.labelSmall,
              color = CoolSlate,
            )
            RgbAccentBar(height = 5.dp)
          }
        }

        Spacer(Modifier.height(12.dp))
        Text(
          text = stringResource(R.string.settings_rgb_mode),
          style = MaterialTheme.typography.labelMedium,
          color = CoolSlate,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          RgbMode.entries.forEach { mode ->
            FilterChip(
              selected = prefs.rgbMode == mode,
              onClick = { onRgbModeChange(mode) },
              label = { Text(rgbModeLabel(mode)) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.25f),
                  selectedLabelColor = PureWhite,
                  containerColor = GraphitePanel,
                  labelColor = CoolSlate,
                ),
              modifier = Modifier.testTag("rgb_mode_${mode.key.lowercase()}"),
            )
          }
        }

        Spacer(Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.settings_rgb_intensity),
          style = MaterialTheme.typography.labelMedium,
          color = CoolSlate,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GlowIntensity.entries.forEach { level ->
            FilterChip(
              selected = prefs.glowIntensity == level,
              onClick = { onGlowIntensityChange(level) },
              label = { Text(intensityLabel(level)) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.25f),
                  selectedLabelColor = PureWhite,
                  containerColor = GraphitePanel,
                  labelColor = CoolSlate,
                ),
              modifier = Modifier.weight(1f).testTag("rgb_intensity_${level.key.lowercase()}"),
            )
          }
        }

        Spacer(Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.settings_rgb_speed),
          style = MaterialTheme.typography.labelMedium,
          color = CoolSlate,
        )
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AnimationSpeed.entries.forEach { spd ->
            FilterChip(
              selected = prefs.animationSpeed == spd,
              onClick = { onAnimationSpeedChange(spd) },
              label = { Text(speedLabel(spd)) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.25f),
                  selectedLabelColor = PureWhite,
                  containerColor = GraphitePanel,
                  labelColor = CoolSlate,
                ),
              modifier = Modifier.weight(1f).testTag("rgb_speed_${spd.key.lowercase()}"),
            )
          }
        }
      }
    }

    // Language Selection
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.settings_section_language),
          icon = Icons.Filled.Language,
        )
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LanguageMode.entries.forEach { lang ->
            FilterChip(
              selected = prefs.languageMode == lang,
              onClick = { onLanguageChange(lang) },
              label = { Text(languageLabel(lang)) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.25f),
                  selectedLabelColor = PureWhite,
                  containerColor = GraphitePanel,
                  labelColor = CoolSlate,
                ),
              modifier = Modifier.testTag("lang_${lang.key.lowercase()}"),
            )
          }
        }
      }
    }

    // Macro Defaults
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.settings_section_macro_defaults),
          icon = Icons.Filled.Tune,
        )
        Spacer(Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.settings_default_delay, prefs.defaultDelayMs),
          style = MaterialTheme.typography.labelSmall,
          color = PureWhite,
        )
        Slider(
          value = prefs.defaultDelayMs.toFloat(),
          onValueChange = { onDefaultDelayChange(it.roundToInt()) },
          valueRange = 20f..500f,
          colors =
            SliderDefaults.colors(
              thumbColor = PureWhite,
              activeTrackColor = rgb.primaryAccent,
              inactiveTrackColor = GraphitePanel,
            ),
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = stringResource(R.string.settings_default_timeout, prefs.defaultTimeoutSec),
          style = MaterialTheme.typography.labelSmall,
          color = PureWhite,
        )
        Slider(
          value = prefs.defaultTimeoutSec.toFloat(),
          onValueChange = { onDefaultTimeoutChange(it.roundToInt()) },
          valueRange = 15f..300f,
          colors =
            SliderDefaults.colors(
              thumbColor = PureWhite,
              activeTrackColor = rgb.primaryAccent,
              inactiveTrackColor = GraphitePanel,
            ),
        )
      }
    }

    // User Preferences
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.settings_section_prefs),
          icon = Icons.Filled.Settings,
        )
        Spacer(Modifier.height(8.dp))
        SettingsToggleRow(
          title = stringResource(R.string.settings_haptics),
          subtitle = stringResource(R.string.settings_haptics_sub),
          checked = prefs.hapticFeedbackEnabled,
          onCheckedChange = onHapticsChange,
          testTag = "pref_haptics_switch",
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        SettingsToggleRow(
          title = stringResource(R.string.settings_confirm_start),
          subtitle = stringResource(R.string.settings_confirm_start_sub),
          checked = prefs.confirmBeforeStart,
          onCheckedChange = onConfirmStartChange,
          testTag = "pref_confirm_switch",
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        SettingsToggleRow(
          title = stringResource(R.string.settings_keep_screen_on),
          subtitle = stringResource(R.string.settings_keep_screen_on_sub),
          checked = prefs.keepScreenOn,
          onCheckedChange = onKeepScreenOnChange,
          testTag = "pref_keep_screen_on_switch",
        )
      }
    }

    // Reset & About
    item {
      TacticalCard(contentPadding = 0.dp) {
        Column(modifier = Modifier.padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 6.dp)) {
          SectionHeader(title = stringResource(R.string.settings_section_maintenance))
        }
        SettingsActionRow(
          title = stringResource(R.string.settings_reset_title),
          subtitle = stringResource(R.string.settings_reset_sub),
          icon = Icons.Filled.RestartAlt,
          iconTint = AlertScarlet,
          onClick = { showResetDialog = true },
          testTag = "settings_reset_row",
        )
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(HairlineBorder))
        SettingsActionRow(
          title = stringResource(R.string.settings_about_row),
          subtitle = stringResource(R.string.settings_about_row_sub),
          icon = Icons.Filled.Info,
          iconTint = rgb.primaryAccent,
          onClick = onOpenAbout,
          testTag = "settings_about_row",
        )
      }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      containerColor = CarbonSurface,
      titleContentColor = PureWhite,
      textContentColor = CoolSlate,
      title = { Text(stringResource(R.string.settings_reset_confirm_title)) },
      text = { Text(stringResource(R.string.settings_reset_confirm_body)) },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) {
          Text(stringResource(R.string.btn_cancel), color = CoolSlate)
        }
      },
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          TextButton(
            onClick = {
              showResetDialog = false
              onResetConfiguration(false)
            },
            modifier = Modifier.testTag("reset_prefs_only_button"),
          ) {
            Text(stringResource(R.string.settings_reset_prefs_only), color = PureWhite)
          }
          TextButton(
            onClick = {
              showResetDialog = false
              onResetConfiguration(true)
            },
            colors = ButtonDefaults.textButtonColors(contentColor = AlertScarlet),
            modifier = Modifier.testTag("reset_everything_button"),
          ) {
            Text(stringResource(R.string.settings_reset_everything))
          }
        }
      },
    )
  }
}

@Composable
private fun SettingsToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val rgb = LocalRgbStyle.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
      Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = PureWhite,
          checkedTrackColor = rgb.primaryAccent,
          uncheckedTrackColor = GraphitePanel,
          uncheckedBorderColor = HairlineBorder,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun SettingsActionRow(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 60.dp)
        .testTag(testTag)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(GraphitePanel)
          .border(BorderStroke(1.dp, HairlineBorder), RoundedCornerShape(10.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
      Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = CoolSlate)
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = null,
      tint = CoolSlate,
    )
  }
}

@Composable
private fun rgbModeLabel(mode: RgbMode): String =
  when (mode) {
    RgbMode.CRIMSON_STATIC -> stringResource(R.string.rgb_crimson_static)
    RgbMode.CRIMSON_PULSE -> stringResource(R.string.rgb_crimson_pulse)
    RgbMode.SPECTRUM_WAVE -> stringResource(R.string.rgb_spectrum_wave)
    RgbMode.STEALTH_WHITE -> stringResource(R.string.rgb_stealth_white)
  }

@Composable
private fun intensityLabel(intensity: GlowIntensity): String =
  when (intensity) {
    GlowIntensity.SUBTLE -> stringResource(R.string.intensity_subtle)
    GlowIntensity.BALANCED -> stringResource(R.string.intensity_balanced)
    GlowIntensity.VIVID -> stringResource(R.string.intensity_vivid)
  }

@Composable
private fun speedLabel(speed: AnimationSpeed): String =
  when (speed) {
    AnimationSpeed.SLOW -> stringResource(R.string.speed_slow)
    AnimationSpeed.NORMAL -> stringResource(R.string.speed_normal)
    AnimationSpeed.FAST -> stringResource(R.string.speed_fast)
  }

@Composable
private fun languageLabel(mode: LanguageMode): String =
  when (mode) {
    LanguageMode.SYSTEM -> stringResource(R.string.lang_system)
    LanguageMode.EN -> stringResource(R.string.lang_en)
    LanguageMode.PT -> stringResource(R.string.lang_pt)
    LanguageMode.ES -> stringResource(R.string.lang_es)
  }
