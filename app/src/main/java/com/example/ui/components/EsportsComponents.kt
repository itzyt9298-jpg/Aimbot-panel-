package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LocalRgbStyle
import com.example.ui.theme.PureWhite

@Composable
fun TacticalCard(
  modifier: Modifier = Modifier,
  accentBorder: Boolean = false,
  borderStrength: Float = 0.72f,
  containerColor: Color = CarbonSurface,
  contentPadding: Dp = 16.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val rgb = LocalRgbStyle.current
  val shape = RoundedCornerShape(16.dp)
  val borderModifier =
    if (accentBorder) {
      Modifier.border(width = 1.2.dp, brush = rgb.borderBrush(borderStrength), shape = shape)
    } else {
      Modifier.border(width = 1.dp, color = HairlineBorder, shape = shape)
    }

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .background(containerColor)
        .then(borderModifier)
        .padding(contentPadding)
  ) {
    Column(content = content)
  }
}

@Composable
fun BrandEmblem(size: Dp = 44.dp, modifier: Modifier = Modifier) {
  val rgb = LocalRgbStyle.current
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_app_icon_1798302514604) else null

  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(12.dp))
        .border(width = 1.dp, brush = rgb.borderBrush(0.65f), shape = RoundedCornerShape(12.dp))
        .background(Color(0xFF0B090C)),
    contentAlignment = Alignment.Center,
  ) {
    AsyncImage(
      model = R.drawable.img_app_icon_1798302514604,
      contentDescription = stringResource(R.string.cd_brand_logo),
      placeholder = previewPainter,
      error = previewPainter,
      modifier = Modifier.size(size),
      contentScale = ContentScale.Crop,
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  dotColor: Color,
  containerColor: Color,
  textColor: Color = PureWhite,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = containerColor,
    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor))
      Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  icon: ImageVector? = null,
  trailing: @Composable (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val rgb = LocalRgbStyle.current
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = rgb.primaryAccent,
          modifier = Modifier.size(18.dp),
        )
      } else {
        Box(
          modifier =
            Modifier.width(3.dp)
              .height(16.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(rgb.primaryAccent)
        )
      }
      Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = PureWhite,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (trailing != null) {
      Spacer(Modifier.width(8.dp))
      trailing()
    }
  }
}

@Composable
fun RgbAccentBar(modifier: Modifier = Modifier, height: Dp = 3.dp) {
  val rgb = LocalRgbStyle.current
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(height)
        .clip(RoundedCornerShape(50))
        .background(brush = Brush.horizontalGradient(rgb.ringColors()))
  )
}

@Composable
fun TelemetryKeyValueRow(
  label: String,
  value: String,
  valueColor: Color = PureWhite,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = CoolSlate,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = CoolSlate,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Spacer(Modifier.width(12.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall,
      color = valueColor,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
