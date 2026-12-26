package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.data.model.ErrorTarget
import com.example.data.model.MacroProfile
import com.example.data.model.MacroSessionState
import com.example.data.model.SessionErrorKey
import com.example.data.model.ShizukuStatus
import com.example.ui.components.BrandEmblem
import com.example.ui.components.RgbAccentBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.TelemetryKeyValueRow
import com.example.ui.theme.AlertScarlet
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.DimSteel
import com.example.ui.theme.GraphitePanel
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusAmberBg
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBg
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TacticalCrimson

@Composable
fun HomeScreen(
  profiles: List<MacroProfile>,
  shizukuStatus: ShizukuStatus,
  sessionState: MacroSessionState,
  telemetry: DeviceTelemetry,
  hapticsEnabled: Boolean,
  onStartMacro: () -> Unit,
  onStopMacro: () -> Unit,
  onDismissError: () -> Unit,
  onNavigateMacros: () -> Unit,
  onNavigateShizuku: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rgb = LocalRgbStyle.current
  val haptics = LocalHapticFeedback.current
  val enabledProfiles = profiles.filter { it.isEnabled }
  val activeProfile =
    when (sessionState) {
      is MacroSessionState.Active -> sessionState.profile
      else -> enabledProfiles.firstOrNull()
    }
  val isActive = sessionState is MacroSessionState.Active
  val activeSeconds = (sessionState as? MacroSessionState.Active)?.elapsedSeconds ?: 0L
  val timeoutSeconds = (sessionState as? MacroSessionState.Active)?.profile?.safetyTimeoutSec ?: 60

  val previewHero =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_backdrop_1798302514596)
    else null

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero Brand Header Card
    item {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CarbonSurface)
            .border(1.2.dp, rgb.borderBrush(0.85f), RoundedCornerShape(20.dp))
      ) {
        AsyncImage(
          model = R.drawable.img_hero_backdrop_1798302514596,
          contentDescription = stringResource(R.string.cd_hero_backdrop),
          placeholder = previewHero,
          error = previewHero,
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
          alpha = 0.28f,
        )
        Box(
          modifier =
            Modifier.matchParentSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      ObsidianBg.copy(alpha = 0.45f),
                      ObsidianBg.copy(alpha = 0.88f),
                      CarbonSurface,
                    )
                )
              )
        )

        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            BrandEmblem(size = 56.dp)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.brand_wordmark),
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = stringResource(R.string.brand_developer_label),
                style = MaterialTheme.typography.labelMedium,
                color = rgb.primaryAccent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.brand_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = CoolSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          RgbAccentBar(height = 2.5.dp)
        }
      }
    }

    // Inline Session Error Banner
    item {
      AnimatedVisibility(
        visible = sessionState is MacroSessionState.Error,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        val err = sessionState as? MacroSessionState.Error
        if (err != null) {
          SessionErrorBanner(
            errorKey = err.errorKey,
            target = err.navigateTarget,
            onDismiss = onDismissError,
            onNavigateMacros = onNavigateMacros,
            onNavigateShizuku = onNavigateShizuku,
          )
        }
      }
    }

    // Radial Status Core + Start / Stop Cockpit
    item {
      TacticalCard(accentBorder = isActive, borderStrength = if (isActive) 1.0f else 0.55f) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            StatusPill(
              text =
                if (isActive) stringResource(R.string.status_macro_active)
                else stringResource(R.string.status_macro_inactive),
              dotColor = if (isActive) StatusEmerald else TacticalCrimson,
              containerColor = if (isActive) StatusEmeraldBg else StatusRedBg,
            )
            StatusPill(
              text = shizukuShortLabel(shizukuStatus),
              dotColor = shizukuDotColor(shizukuStatus),
              containerColor = shizukuBgColor(shizukuStatus),
              modifier = Modifier.clickable(onClick = onNavigateShizuku),
            )
          }

          // Status Ring Canvas
          val targetSweep =
            if (isActive) {
              ((activeSeconds.toFloat() / timeoutSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)) * 360f
            } else {
              0f
            }
          val sweepAngle by
            animateFloatAsState(
              targetValue = if (isActive) targetSweep.coerceAtLeast(18f) else 0f,
              animationSpec = spring(dampingRatio = 0.75f, stiffness = 200f),
              label = "status_sweep",
            )

          Box(
            modifier = Modifier.size(168.dp),
            contentAlignment = Alignment.Center,
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val stroke = 10.dp.toPx()
              drawCircle(color = GraphitePanel, style = Stroke(width = stroke))
              drawCircle(
                brush = Brush.sweepGradient(rgb.ringColors()),
                radius = (size.minDimension - stroke) / 2f,
                alpha = if (isActive) 0.35f else 0.16f,
                style = Stroke(width = stroke),
              )
              if (isActive) {
                drawArc(
                  brush = Brush.sweepGradient(rgb.ringColors()),
                  startAngle = -90f,
                  sweepAngle = sweepAngle,
                  useCenter = false,
                  style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
              }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                imageVector = if (isActive) Icons.Filled.Bolt else Icons.Filled.Tune,
                contentDescription = null,
                tint = if (isActive) StatusEmerald else rgb.primaryAccent,
                modifier = Modifier.size(28.dp),
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text =
                  if (isActive) stringResource(R.string.status_macro_active)
                  else stringResource(R.string.status_macro_inactive),
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
              )
              Text(
                text =
                  if (isActive) formatElapsed(activeSeconds, timeoutSeconds)
                  else stringResource(R.string.status_macro_standby),
                style = MaterialTheme.typography.labelSmall,
                color = CoolSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // Active Profile Strip
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .testTag("home_active_profile_card")
                .clickable(onClick = onNavigateMacros),
            shape = RoundedCornerShape(12.dp),
            color = GraphitePanel,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.label_active_profile).uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = CoolSlate,
                )
                Text(
                  text =
                    activeProfile?.name ?: stringResource(R.string.label_no_active_profile),
                  style = MaterialTheme.typography.titleMedium,
                  color = PureWhite,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                text =
                  if (enabledProfiles.isNotEmpty()) {
                    stringResource(R.string.label_enabled_count, enabledProfiles.size)
                  } else {
                    stringResource(R.string.label_manage_profiles)
                  },
                style = MaterialTheme.typography.labelSmall,
                color = rgb.primaryAccent,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          // Large START MACRO button
          Button(
            onClick = {
              if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              onStartMacro()
            },
            enabled = !isActive,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = rgb.primaryAccent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = GraphitePanel,
                disabledContentColor = DimSteel,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 58.dp)
                .border(
                  width = if (!isActive) 1.dp else 0.dp,
                  brush = rgb.borderBrush(0.95f),
                  shape = RoundedCornerShape(14.dp),
                )
                .testTag("start_macro_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.btn_start_macro),
              style = MaterialTheme.typography.titleLarge,
            )
          }

          // STOP MACRO button
          OutlinedButton(
            onClick = {
              if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onStopMacro()
            },
            enabled = isActive,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, if (isActive) AlertScarlet else HairlineBorder),
            colors =
              ButtonDefaults.outlinedButtonColors(
                contentColor = PureWhite,
                disabledContentColor = DimSteel,
              ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("stop_macro_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Stop,
              contentDescription = null,
              tint = if (isActive) AlertScarlet else DimSteel,
              modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.btn_stop_macro),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }

    // Device & System Telemetry Card
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.label_device_info),
          icon = Icons.Filled.Memory,
          trailing = {
            TextButton(
              onClick = onNavigateShizuku,
              modifier = Modifier.testTag("home_shizuku_setup_link"),
            ) {
              Text(
                text = stringResource(R.string.label_open_shizuku_setup),
                style = MaterialTheme.typography.labelSmall,
                color = rgb.primaryAccent,
              )
            }
          },
        )
        Spacer(Modifier.height(8.dp))
        TelemetryKeyValueRow(
          label = stringResource(R.string.label_device_model),
          value = "${telemetry.manufacturer} ${telemetry.model}",
          icon = Icons.Filled.Smartphone,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.label_android_version),
          value = "Android ${telemetry.androidRelease} (API ${telemetry.sdkInt})",
          icon = Icons.Filled.Android,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.label_shizuku_status),
          value = shizukuShortLabel(shizukuStatus),
          valueColor = shizukuDotColor(shizukuStatus),
          icon = Icons.Filled.Bolt,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.label_app_version),
          value = "v${telemetry.appVersionName} (${telemetry.appVersionCode})",
          icon = Icons.Filled.Info,
        )
      }
    }
  }
}

@Composable
private fun SessionErrorBanner(
  errorKey: SessionErrorKey,
  target: ErrorTarget,
  onDismiss: () -> Unit,
  onNavigateMacros: () -> Unit,
  onNavigateShizuku: () -> Unit,
) {
  val message =
    when (errorKey) {
      SessionErrorKey.NO_ENABLED_PROFILE -> stringResource(R.string.err_no_enabled_profile)
      SessionErrorKey.SHIZUKU_NOT_INSTALLED -> stringResource(R.string.err_shizuku_not_installed)
      SessionErrorKey.SHIZUKU_STOPPED -> stringResource(R.string.err_shizuku_stopped)
      SessionErrorKey.SHIZUKU_PERMISSION_REQUIRED -> stringResource(R.string.err_shizuku_permission)
      SessionErrorKey.SHIZUKU_UNSUPPORTED -> stringResource(R.string.err_shizuku_unsupported)
      SessionErrorKey.VALIDATION_FAILED -> stringResource(R.string.err_validation_failed)
    }

  Surface(
    modifier = Modifier.fillMaxWidth().testTag("home_error_banner"),
    shape = RoundedCornerShape(14.dp),
    color = StatusRedBg,
    border = BorderStroke(1.dp, AlertScarlet.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 12.dp, end = 6.dp, bottom = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.ErrorOutline,
          contentDescription = null,
          tint = AlertScarlet,
          modifier = Modifier.size(20.dp).padding(top = 2.dp),
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = PureWhite,
          modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Outlined.Close,
            contentDescription = stringResource(R.string.btn_dismiss),
            tint = CoolSlate,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      if (target != ErrorTarget.NONE) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = {
              onDismiss()
              if (target == ErrorTarget.MACROS) onNavigateMacros() else onNavigateShizuku()
            },
            modifier = Modifier.testTag("error_banner_action_button"),
          ) {
            Text(
              text =
                if (target == ErrorTarget.MACROS) stringResource(R.string.action_go_macros)
                else stringResource(R.string.action_go_shizuku),
              style = MaterialTheme.typography.labelLarge,
              color = AlertScarlet,
            )
          }
        }
      }
    }
  }
}

@Composable
fun shizukuShortLabel(status: ShizukuStatus): String =
  when (status) {
    ShizukuStatus.NotInstalled -> stringResource(R.string.shizuku_not_installed)
    ShizukuStatus.ServiceStopped -> stringResource(R.string.shizuku_service_stopped)
    ShizukuStatus.PreV11Unsupported -> stringResource(R.string.shizuku_unsupported)
    is ShizukuStatus.PermissionRequired -> stringResource(R.string.shizuku_permission_required)
    is ShizukuStatus.ConnectedAuthorized -> stringResource(R.string.shizuku_connected)
  }

fun shizukuDotColor(status: ShizukuStatus): Color =
  when (status) {
    is ShizukuStatus.ConnectedAuthorized -> StatusEmerald
    is ShizukuStatus.PermissionRequired -> StatusAmber
    ShizukuStatus.ServiceStopped -> AlertScarlet
    ShizukuStatus.PreV11Unsupported -> AlertScarlet
    ShizukuStatus.NotInstalled -> CoolSlate
  }

fun shizukuBgColor(status: ShizukuStatus): Color =
  when (status) {
    is ShizukuStatus.ConnectedAuthorized -> StatusEmeraldBg
    is ShizukuStatus.PermissionRequired -> StatusAmberBg
    ShizukuStatus.ServiceStopped -> StatusRedBg
    ShizukuStatus.PreV11Unsupported -> StatusRedBg
    ShizukuStatus.NotInstalled -> GraphitePanel
  }

private fun formatElapsed(elapsedSec: Long, timeoutSec: Int): String {
  val mm = elapsedSec / 60
  val ss = elapsedSec % 60
  return String.format(java.util.Locale.US, "%02d:%02d / %ds", mm, ss, timeoutSec)
}
