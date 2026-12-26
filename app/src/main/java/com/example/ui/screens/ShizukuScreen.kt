package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ShizukuStatus
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TelemetryKeyValueRow
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.DimSteel
import com.example.ui.theme.GraphitePanel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ShizukuScreen(
  status: ShizukuStatus,
  lastCheckedMillis: Long,
  onRefresh: () -> Unit,
  onRequestPermission: () -> Unit,
  onOpenShizuku: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rgb = LocalRgbStyle.current
  var connectExpanded by remember { mutableStateOf(true) }
  var reconnectExpanded by remember { mutableStateOf(false) }
  val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

  val permissionText =
    when (status) {
      is ShizukuStatus.ConnectedAuthorized -> stringResource(R.string.shizuku_perm_granted)
      is ShizukuStatus.PermissionRequired -> stringResource(R.string.shizuku_perm_denied)
      else -> stringResource(R.string.shizuku_perm_unavailable)
    }
  val permissionColor =
    when (status) {
      is ShizukuStatus.ConnectedAuthorized -> StatusEmerald
      is ShizukuStatus.PermissionRequired -> StatusAmber
      else -> CoolSlate
    }
  val bridgeModeText =
    when (status) {
      is ShizukuStatus.ConnectedAuthorized -> "${status.apiMode} (v${status.version})"
      is ShizukuStatus.PermissionRequired -> "Binder v${status.version}"
      else -> "—"
    }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header
    item {
      Column {
        Text(
          text = stringResource(R.string.shizuku_title),
          style = MaterialTheme.typography.headlineMedium,
          color = PureWhite,
        )
        Text(
          text = stringResource(R.string.shizuku_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSlate,
        )
      }
    }

    // Live Verification Card
    item {
      TacticalCard(accentBorder = true, borderStrength = 0.8f) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          StatusPill(
            text = shizukuShortLabel(status),
            dotColor = shizukuDotColor(status),
            containerColor = shizukuBgColor(status),
          )
          Text(
            text = timeFormat.format(Date(lastCheckedMillis)),
            style = MaterialTheme.typography.labelSmall,
            color = DimSteel,
          )
        }

        Spacer(Modifier.height(12.dp))
        TelemetryKeyValueRow(
          label = stringResource(R.string.shizuku_connection_label),
          value = shizukuShortLabel(status),
          valueColor = shizukuDotColor(status),
          icon = Icons.Filled.Bolt,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.shizuku_permission_label),
          value = permissionText,
          valueColor = permissionColor,
          icon = Icons.Filled.Shield,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.shizuku_api_mode_label),
          value = bridgeModeText,
          icon = Icons.Filled.VerifiedUser,
        )

        Spacer(Modifier.height(14.dp))

        // Action Buttons
        Button(
          onClick = onRefresh,
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = rgb.primaryAccent,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("shizuku_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Refresh,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.shizuku_btn_refresh),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Spacer(Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onRequestPermission,
            enabled = status is ShizukuStatus.PermissionRequired,
            shape = RoundedCornerShape(12.dp),
            border =
              BorderStroke(
                1.dp,
                if (status is ShizukuStatus.PermissionRequired) StatusAmber else HairlineBorder,
              ),
            modifier =
              Modifier.weight(1f).heightIn(min = 48.dp).testTag("shizuku_request_permission_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = if (status is ShizukuStatus.PermissionRequired) StatusAmber else DimSteel,
              modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.shizuku_btn_request),
              style = MaterialTheme.typography.labelMedium,
              color = if (status is ShizukuStatus.PermissionRequired) PureWhite else DimSteel,
            )
          }

          OutlinedButton(
            onClick = onOpenShizuku,
            enabled = status !is ShizukuStatus.NotInstalled,
            shape = RoundedCornerShape(12.dp),
            border =
              BorderStroke(
                1.dp,
                if (status !is ShizukuStatus.NotInstalled) HairlineBorder else GraphitePanel,
              ),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("shizuku_open_app_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = null,
              tint = if (status !is ShizukuStatus.NotInstalled) PureWhite else DimSteel,
              modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.shizuku_btn_open),
              style = MaterialTheme.typography.labelMedium,
              color = if (status !is ShizukuStatus.NotInstalled) PureWhite else DimSteel,
            )
          }
        }
      }
    }

    // Truth Verification Note
    item {
      TacticalCard(containerColor = GraphitePanel, contentPadding = 14.dp) {
        Text(
          text = stringResource(R.string.shizuku_truth_note),
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSlate,
        )
      }
    }

    // Connection Instructions (Collapsible)
    item {
      ExpandableGuideCard(
        title = stringResource(R.string.shizuku_connect_guide_title),
        icon = Icons.Filled.Bolt,
        expanded = connectExpanded,
        onToggle = { connectExpanded = !connectExpanded },
        steps =
          listOf(
            stringResource(R.string.shizuku_connect_step_1),
            stringResource(R.string.shizuku_connect_step_2),
            stringResource(R.string.shizuku_connect_step_3),
            stringResource(R.string.shizuku_connect_step_4),
            stringResource(R.string.shizuku_connect_step_5),
          ),
        testTag = "shizuku_connect_guide_toggle",
      )
    }

    // Reconnection Instructions (Collapsible)
    item {
      ExpandableGuideCard(
        title = stringResource(R.string.shizuku_reconnect_guide_title),
        icon = Icons.Filled.Sync,
        expanded = reconnectExpanded,
        onToggle = { reconnectExpanded = !reconnectExpanded },
        steps =
          listOf(
            stringResource(R.string.shizuku_reconnect_step_1),
            stringResource(R.string.shizuku_reconnect_step_2),
            stringResource(R.string.shizuku_reconnect_step_3),
            stringResource(R.string.shizuku_reconnect_step_4),
          ),
        testTag = "shizuku_reconnect_guide_toggle",
      )
    }
  }
}

@Composable
private fun ExpandableGuideCard(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  expanded: Boolean,
  onToggle: () -> Unit,
  steps: List<String>,
  testTag: String,
) {
  TacticalCard(contentPadding = 0.dp) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 56.dp)
          .testTag(testTag)
          .clickable(onClick = onToggle)
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      SectionHeader(title = title, icon = icon, modifier = Modifier.weight(1f))
      Spacer(Modifier.width(8.dp))
      Icon(
        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
        contentDescription = null,
        tint = CoolSlate,
      )
    }
    AnimatedVisibility(
      visible = expanded,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        Spacer(Modifier.height(2.dp))
        steps.forEach { step ->
          Text(
            text = step,
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
            fontWeight = FontWeight.Normal,
          )
        }
      }
    }
  }
}
