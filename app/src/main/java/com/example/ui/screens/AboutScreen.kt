package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.ui.components.BrandEmblem
import com.example.ui.components.RgbAccentBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TelemetryKeyValueRow
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StatusEmerald

@Composable
fun AboutScreen(
  telemetry: DeviceTelemetry,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)
  val rgb = LocalRgbStyle.current
  val previewBanner =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_brand_banner_1798302515750)
    else null

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Top Back Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = PureWhite,
          )
        }
        Column {
          Text(
            text = stringResource(R.string.about_title),
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.about_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = CoolSlate,
          )
        }
      }
    }

    // Brand Banner Card
    item {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CarbonSurface)
            .border(1.2.dp, rgb.borderBrush(0.9f), RoundedCornerShape(20.dp))
      ) {
        AsyncImage(
          model = R.drawable.img_brand_banner_1798302515750,
          contentDescription = stringResource(R.string.cd_brand_banner),
          placeholder = previewBanner,
          error = previewBanner,
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
          alpha = 0.45f,
        )
        Box(
          modifier =
            Modifier.matchParentSize()
              .background(
                Brush.verticalGradient(
                  listOf(ObsidianBg.copy(alpha = 0.35f), ObsidianBg.copy(alpha = 0.90f))
                )
              )
        )
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BrandEmblem(size = 64.dp)
          Text(
            text = stringResource(R.string.brand_wordmark),
            style = MaterialTheme.typography.displayMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.brand_developer),
            style = MaterialTheme.typography.titleLarge,
            color = rgb.primaryAccent,
          )
          Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.labelSmall,
            color = CoolSlate,
          )
          Spacer(Modifier.height(4.dp))
          RgbAccentBar(height = 2.5.dp)
        }
      }
    }

    // Developer Metadata
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.about_dev_label),
          icon = Icons.Filled.Badge,
        )
        Spacer(Modifier.height(8.dp))
        TelemetryKeyValueRow(
          label = stringResource(R.string.about_dev_label),
          value = stringResource(R.string.brand_developer),
          valueColor = rgb.primaryAccent,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.about_app_label),
          value = stringResource(R.string.app_name),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.about_category_label),
          value = stringResource(R.string.brand_category),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.about_brand_label),
          value = stringResource(R.string.brand_developer),
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.about_version_label),
          value = "v${telemetry.appVersionName} (${telemetry.appVersionCode})",
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(HairlineBorder))
        TelemetryKeyValueRow(
          label = stringResource(R.string.about_compat_label),
          value = stringResource(R.string.about_compat_value),
          valueColor = StatusEmerald,
        )
      }
    }

    // Privacy Notice
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.about_privacy_title),
          icon = Icons.Filled.Lock,
        )
        Spacer(Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.about_privacy_body),
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSlate,
        )
      }
    }

    // Responsible-Use Disclaimer
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.about_disclaimer_title),
          icon = Icons.Filled.VerifiedUser,
        )
        Spacer(Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.about_disclaimer_body),
          style = MaterialTheme.typography.bodyMedium,
          color = CoolSlate,
        )
      }
    }

    // Security & Permissions Audit
    item {
      TacticalCard {
        SectionHeader(
          title = stringResource(R.string.about_security_title),
          icon = Icons.Filled.GppGood,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.about_security_item_1),
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.about_security_item_2),
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.about_security_item_3),
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
          )
          Text(
            text = stringResource(R.string.about_security_item_4),
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite,
          )
        }
      }
    }
  }
}
