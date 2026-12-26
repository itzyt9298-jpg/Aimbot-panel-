package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MacroCategory
import com.example.data.model.MacroProfile
import com.example.data.model.TriggerType
import com.example.ui.theme.AlertScarlet
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.GraphitePanel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.PureWhite
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditorSheet(
  existing: MacroProfile?,
  defaultDelayMs: Int,
  defaultTimeoutSec: Int,
  onDismiss: () -> Unit,
  onSave: (MacroProfile) -> Unit,
) {
  val rgb = LocalRgbStyle.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
  var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
  var category by remember(existing) {
    mutableStateOf(MacroCategory.fromKey(existing?.category ?: MacroCategory.PRECISION.storageKey))
  }
  var triggerType by remember(existing) {
    mutableStateOf(TriggerType.fromKey(existing?.triggerType ?: TriggerType.MANUAL.storageKey))
  }
  var delayMs by remember(existing) {
    mutableFloatStateOf((existing?.actionDelayMs ?: defaultDelayMs).toFloat())
  }
  var intervalMs by remember(existing) {
    mutableFloatStateOf((existing?.repeatIntervalMs ?: 120).toFloat())
  }
  var repeatCount by remember(existing) {
    mutableFloatStateOf((existing?.repeatCount ?: 3).toFloat())
  }
  var timeoutSec by remember(existing) {
    mutableFloatStateOf((existing?.safetyTimeoutSec ?: defaultTimeoutSec).toFloat())
  }
  var requiresShizuku by remember(existing) {
    mutableStateOf(existing?.requiresShizuku ?: true)
  }
  var nameError by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CarbonSurface,
    contentColor = PureWhite,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text =
          if (existing == null) stringResource(R.string.editor_title_new)
          else stringResource(R.string.editor_title_edit),
        style = MaterialTheme.typography.headlineMedium,
        color = PureWhite,
      )

      OutlinedTextField(
        value = name,
        onValueChange = {
          name = it.take(40)
          nameError = false
        },
        label = { Text(stringResource(R.string.editor_name_label)) },
        singleLine = true,
        isError = nameError,
        supportingText =
          if (nameError) {
            { Text(stringResource(R.string.editor_err_name), color = AlertScarlet) }
          } else {
            null
          },
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = rgb.primaryAccent,
            unfocusedBorderColor = HairlineBorder,
            focusedLabelColor = rgb.primaryAccent,
            unfocusedLabelColor = CoolSlate,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
          ),
        modifier = Modifier.fillMaxWidth().testTag("editor_name_input"),
      )

      OutlinedTextField(
        value = description,
        onValueChange = { description = it.take(120) },
        label = { Text(stringResource(R.string.editor_desc_label)) },
        maxLines = 2,
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = rgb.primaryAccent,
            unfocusedBorderColor = HairlineBorder,
            focusedLabelColor = rgb.primaryAccent,
            unfocusedLabelColor = CoolSlate,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
          ),
        modifier = Modifier.fillMaxWidth().testTag("editor_desc_input"),
      )

      Text(
        text = stringResource(R.string.editor_category_label),
        style = MaterialTheme.typography.labelMedium,
        color = CoolSlate,
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MacroCategory.entries.forEach { option ->
          FilterChip(
            selected = category == option,
            onClick = { category = option },
            label = { Text(categoryLabel(option)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.22f),
                selectedLabelColor = PureWhite,
                containerColor = GraphitePanel,
                labelColor = CoolSlate,
              ),
          )
        }
      }

      Text(
        text = stringResource(R.string.editor_trigger_label),
        style = MaterialTheme.typography.labelMedium,
        color = CoolSlate,
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TriggerType.entries.forEach { option ->
          FilterChip(
            selected = triggerType == option,
            onClick = { triggerType = option },
            label = { Text(triggerLabel(option)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.22f),
                selectedLabelColor = PureWhite,
                containerColor = GraphitePanel,
                labelColor = CoolSlate,
              ),
          )
        }
      }

      LabeledSlider(
        label = stringResource(R.string.editor_delay_label, delayMs.roundToInt()),
        value = delayMs,
        range = 20f..500f,
        onValueChange = { delayMs = it },
      )
      LabeledSlider(
        label = stringResource(R.string.editor_interval_label, intervalMs.roundToInt()),
        value = intervalMs,
        range = 40f..1000f,
        onValueChange = { intervalMs = it },
      )
      LabeledSlider(
        label = stringResource(R.string.editor_repeat_label, repeatCount.roundToInt()),
        value = repeatCount,
        range = 1f..10f,
        steps = 8,
        onValueChange = { repeatCount = it },
      )
      LabeledSlider(
        label = stringResource(R.string.editor_timeout_label, timeoutSec.roundToInt()),
        value = timeoutSec,
        range = 15f..300f,
        onValueChange = { timeoutSec = it },
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Text(
            text = stringResource(R.string.editor_require_shizuku),
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.editor_require_shizuku_sub),
            style = MaterialTheme.typography.bodyMedium,
            color = CoolSlate,
          )
        }
        Switch(
          checked = requiresShizuku,
          onCheckedChange = { requiresShizuku = it },
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = PureWhite,
              checkedTrackColor = rgb.primaryAccent,
              uncheckedTrackColor = GraphitePanel,
              uncheckedBorderColor = HairlineBorder,
            ),
          modifier = Modifier.testTag("editor_require_shizuku_switch"),
        )
      }

      Spacer(Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.btn_cancel), color = PureWhite)
        }
        Button(
          onClick = {
            val trimmed = name.trim()
            if (trimmed.length < 2) {
              nameError = true
              return@Button
            }
            val result =
              (existing
                  ?: MacroProfile(
                    name = trimmed,
                    description = description.trim(),
                  ))
                .copy(
                  name = trimmed,
                  description = description.trim().ifBlank { "User-configured macro timing preset." },
                  category = category.storageKey,
                  triggerType = triggerType.storageKey,
                  actionDelayMs = delayMs.roundToInt(),
                  repeatIntervalMs = intervalMs.roundToInt(),
                  repeatCount = repeatCount.roundToInt(),
                  safetyTimeoutSec = timeoutSec.roundToInt(),
                  requiresShizuku = requiresShizuku,
                )
            onSave(result)
          },
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = rgb.primaryAccent,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("editor_save_button"),
        ) {
          Text(stringResource(R.string.editor_btn_save))
        }
      }
    }
  }
}

@Composable
private fun LabeledSlider(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  steps: Int = 0,
  onValueChange: (Float) -> Unit,
) {
  val rgb = LocalRgbStyle.current
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = PureWhite)
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
      steps = steps,
      colors =
        SliderDefaults.colors(
          thumbColor = PureWhite,
          activeTrackColor = rgb.primaryAccent,
          inactiveTrackColor = GraphitePanel,
        ),
    )
  }
}

@Composable
fun categoryLabel(category: MacroCategory): String =
  when (category) {
    MacroCategory.PRECISION -> stringResource(R.string.cat_precision)
    MacroCategory.TIMING -> stringResource(R.string.cat_timing)
    MacroCategory.MOVEMENT -> stringResource(R.string.cat_movement)
    MacroCategory.CUSTOM -> stringResource(R.string.cat_custom)
  }

@Composable
fun triggerLabel(trigger: TriggerType): String =
  when (trigger) {
    TriggerType.MANUAL -> stringResource(R.string.trigger_manual)
    TriggerType.VOLUME_HOLD -> stringResource(R.string.trigger_volume_hold)
    TriggerType.SESSION_TIMER -> stringResource(R.string.trigger_session_timer)
  }
