package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ExecutionLogEntry
import com.example.data.model.MacroCategory
import com.example.data.model.MacroProfile
import com.example.data.model.MacroSessionState
import com.example.data.model.ShizukuStatus
import com.example.data.model.TriggerType
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertScarlet
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.DimSteel
import com.example.ui.theme.GraphitePanel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MacroFilter {
  ALL,
  ENABLED,
  TEMPLATES,
}

@Composable
fun MacroControlScreen(
  profiles: List<MacroProfile>,
  recentLogs: List<ExecutionLogEntry>,
  shizukuStatus: ShizukuStatus,
  sessionState: MacroSessionState,
  defaultDelayMs: Int,
  defaultTimeoutSec: Int,
  hapticsEnabled: Boolean,
  onSaveProfile: (MacroProfile) -> Unit,
  onToggleEnabled: (MacroProfile, Boolean) -> Unit,
  onDuplicateProfile: (MacroProfile) -> Unit,
  onDeleteProfile: (MacroProfile) -> Unit,
  onRestoreTemplates: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rgb = LocalRgbStyle.current
  val haptics = LocalHapticFeedback.current
  var filter by remember { mutableStateOf(MacroFilter.ALL) }
  var editingProfile by remember { mutableStateOf<MacroProfile?>(null) }
  var showEditor by remember { mutableStateOf(false) }

  val filtered =
    remember(profiles, filter) {
      when (filter) {
        MacroFilter.ALL -> profiles
        MacroFilter.ENABLED -> profiles.filter { it.isEnabled }
        MacroFilter.TEMPLATES -> profiles.filter { it.isStarterTemplate }
      }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.macros_title),
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.macros_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CoolSlate,
          )
        }
        Spacer(Modifier.width(8.dp))
        Button(
          onClick = {
            editingProfile = null
            showEditor = true
          },
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = rgb.primaryAccent,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("macros_add_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.macros_btn_add),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    // Permission & Authorization Transparency Banner
    item {
      TacticalCard(containerColor = GraphitePanel, contentPadding = 14.dp) {
        Row(
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Security,
            contentDescription = null,
            tint = rgb.primaryAccent,
            modifier = Modifier.size(20.dp).padding(top = 2.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.macros_perm_info_title),
              style = MaterialTheme.typography.titleMedium,
              color = PureWhite,
            )
            Text(
              text = stringResource(R.string.macros_perm_info_body),
              style = MaterialTheme.typography.bodyMedium,
              color = CoolSlate,
            )
          }
        }
      }
    }

    // Filter Chips
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = filter == MacroFilter.ALL,
          onClick = { filter = MacroFilter.ALL },
          label = { Text("${stringResource(R.string.macros_filter_all)} (${profiles.size})") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.22f),
              selectedLabelColor = PureWhite,
              containerColor = GraphitePanel,
              labelColor = CoolSlate,
            ),
          modifier = Modifier.testTag("macros_filter_all"),
        )
        FilterChip(
          selected = filter == MacroFilter.ENABLED,
          onClick = { filter = MacroFilter.ENABLED },
          label = {
            Text(
              "${stringResource(R.string.macros_filter_enabled)} (${profiles.count { it.isEnabled }})"
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.22f),
              selectedLabelColor = PureWhite,
              containerColor = GraphitePanel,
              labelColor = CoolSlate,
            ),
          modifier = Modifier.testTag("macros_filter_enabled"),
        )
        FilterChip(
          selected = filter == MacroFilter.TEMPLATES,
          onClick = { filter = MacroFilter.TEMPLATES },
          label = {
            Text(
              "${stringResource(R.string.macros_filter_templates)} (${profiles.count { it.isStarterTemplate }})"
            )
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = rgb.primaryAccent.copy(alpha = 0.22f),
              selectedLabelColor = PureWhite,
              containerColor = GraphitePanel,
              labelColor = CoolSlate,
            ),
          modifier = Modifier.testTag("macros_filter_templates"),
        )
      }
    }

    // Empty State or Profile Cards
    if (filtered.isEmpty()) {
      item {
        TacticalCard {
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Tune,
              contentDescription = null,
              tint = DimSteel,
              modifier = Modifier.size(38.dp),
            )
            Text(
              text = stringResource(R.string.macros_empty_title),
              style = MaterialTheme.typography.titleLarge,
              color = PureWhite,
            )
            Text(
              text = stringResource(R.string.macros_empty_body),
              style = MaterialTheme.typography.bodyMedium,
              color = CoolSlate,
            )
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
              onClick = onRestoreTemplates,
              border = BorderStroke(1.dp, rgb.primaryAccent),
              modifier = Modifier.heightIn(min = 48.dp).testTag("macros_restore_templates_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Restore,
                contentDescription = null,
                tint = rgb.primaryAccent,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.macros_btn_restore),
                color = PureWhite,
              )
            }
          }
        }
      }
    } else {
      items(filtered, key = { it.id }) { profile ->
        val isArmed =
          sessionState is MacroSessionState.Active && sessionState.profile.id == profile.id
        MacroProfileCard(
          profile = profile,
          isArmed = isArmed,
          shizukuAuthorized = shizukuStatus.isConnectedAndAuthorized,
          onToggle = { enabled ->
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onToggleEnabled(profile, enabled)
          },
          onEdit = {
            editingProfile = profile
            showEditor = true
          },
          onDuplicate = { onDuplicateProfile(profile) },
          onDelete = { onDeleteProfile(profile) },
        )
      }
    }

    // Recent Activity Log
    if (recentLogs.isNotEmpty()) {
      item {
        TacticalCard {
          SectionHeader(
            title = stringResource(R.string.macros_recent_activity),
            icon = Icons.Filled.History,
          )
          Spacer(Modifier.height(8.dp))
          recentLogs.take(6).forEachIndexed { idx, entry ->
            if (idx > 0) {
              Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
            }
            LogEntryRow(entry)
          }
        }
      }
    }
  }

  if (showEditor) {
    ProfileEditorSheet(
      existing = editingProfile,
      defaultDelayMs = defaultDelayMs,
      defaultTimeoutSec = defaultTimeoutSec,
      onDismiss = { showEditor = false },
      onSave = { saved ->
        onSaveProfile(saved)
        showEditor = false
      },
    )
  }
}

@Composable
private fun MacroProfileCard(
  profile: MacroProfile,
  isArmed: Boolean,
  shizukuAuthorized: Boolean,
  onToggle: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDuplicate: () -> Unit,
  onDelete: () -> Unit,
) {
  val rgb = LocalRgbStyle.current
  val blockedByShizuku = profile.isEnabled && profile.requiresShizuku && !shizukuAuthorized

  val statusLabel =
    when {
      isArmed -> stringResource(R.string.macros_state_armed)
      blockedByShizuku -> stringResource(R.string.macros_state_blocked)
      profile.isEnabled -> stringResource(R.string.macros_state_ready)
      else -> stringResource(R.string.macros_state_disabled)
    }
  val statusDot =
    when {
      isArmed -> StatusEmerald
      blockedByShizuku -> StatusAmber
      profile.isEnabled -> rgb.primaryAccent
      else -> DimSteel
    }
  val statusBg =
    when {
      isArmed -> StatusEmeraldBg
      blockedByShizuku -> StatusAmberBg
      else -> GraphitePanel
    }

  TacticalCard(accentBorder = profile.isEnabled || isArmed, borderStrength = if (isArmed) 1f else 0.65f) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          BadgeChip(
            text =
              if (profile.isStarterTemplate) stringResource(R.string.macros_badge_template)
              else stringResource(R.string.macros_badge_custom)
          )
          BadgeChip(
            text =
              if (profile.requiresShizuku) stringResource(R.string.macros_badge_shizuku)
              else stringResource(R.string.macros_badge_local)
          )
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = profile.name,
          style = MaterialTheme.typography.titleLarge,
          color = PureWhite,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = profile.description,
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSlate,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Switch(
        checked = profile.isEnabled,
        onCheckedChange = onToggle,
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = PureWhite,
            checkedTrackColor = rgb.primaryAccent,
            uncheckedTrackColor = GraphitePanel,
            uncheckedBorderColor = HairlineBorder,
          ),
        modifier = Modifier.testTag("macro_toggle_${profile.id}"),
      )
    }

    Spacer(Modifier.height(10.dp))

    // Timing Metrics Strip
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(GraphitePanel)
          .padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      MetricColumn(stringResource(R.string.macros_metric_delay), "${profile.actionDelayMs}ms")
      MetricColumn(stringResource(R.string.macros_metric_interval), "${profile.repeatIntervalMs}ms")
      MetricColumn(stringResource(R.string.macros_metric_repeat), "${profile.repeatCount}×")
      MetricColumn(stringResource(R.string.macros_metric_timeout), "${profile.safetyTimeoutSec}s")
    }

    Spacer(Modifier.height(8.dp))

    // Status + Action Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        StatusPill(text = statusLabel, dotColor = statusDot, containerColor = statusBg)
        Text(
          text =
            "${categoryLabel(MacroCategory.fromKey(profile.category))} · ${triggerLabel(TriggerType.fromKey(profile.triggerType))}",
          style = MaterialTheme.typography.labelSmall,
          color = DimSteel,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onEdit, modifier = Modifier.testTag("macro_edit_${profile.id}")) {
          Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = stringResource(R.string.cd_edit_profile),
            tint = PureWhite,
            modifier = Modifier.size(19.dp),
          )
        }
        IconButton(
          onClick = onDuplicate,
          modifier = Modifier.testTag("macro_duplicate_${profile.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.ContentCopy,
            contentDescription = stringResource(R.string.cd_duplicate_profile),
            tint = CoolSlate,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("macro_delete_${profile.id}")) {
          Icon(
            imageVector = Icons.Filled.DeleteOutline,
            contentDescription = stringResource(R.string.cd_delete_profile),
            tint = AlertScarlet,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun BadgeChip(text: String) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = GraphitePanel,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = CoolSlate,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
    )
  }
}

@Composable
private fun MetricColumn(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = DimSteel)
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall,
      color = PureWhite,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun LogEntryRow(entry: ExecutionLogEntry) {
  val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
      Text(
        text = "${entry.eventType} · ${entry.profileName}",
        style = MaterialTheme.typography.labelSmall,
        color = PureWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = entry.detail,
        style = MaterialTheme.typography.bodyMedium,
        color = CoolSlate,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = timeFormat.format(Date(entry.timestamp)),
      style = MaterialTheme.typography.labelSmall,
      color = DimSteel,
    )
  }
}
