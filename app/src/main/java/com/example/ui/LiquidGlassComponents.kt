package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BlockerTab
import com.example.ui.theme.LiquidGlassColors

@Composable
fun LiquidMeshBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
  val infiniteTransition = rememberInfiniteTransition(label = "mesh_drift")
  val drift by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "mesh_phase",
    )

  Box(modifier = modifier.fillMaxSize().background(LiquidGlassColors.DeepIndigoBase)) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      drawRect(
        brush =
          Brush.verticalGradient(
            colors =
              listOf(
                LiquidGlassColors.DeepIndigoBase,
                LiquidGlassColors.DeepRoyalNavy,
                LiquidGlassColors.DeepIndigoBase,
              )
          )
      )

      // Top-left cyan glow blob
      val cyanCenter = Offset(x = w * (0.15f + 0.08f * drift), y = h * (0.14f + 0.04f * drift))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidGlassColors.MeshCyan.copy(alpha = 0.42f), Color.Transparent),
            center = cyanCenter,
            radius = w * 0.68f,
          ),
        center = cyanCenter,
        radius = w * 0.68f,
      )

      // Top-right violet blob
      val violetCenter = Offset(x = w * (0.88f - 0.07f * drift), y = h * (0.28f - 0.05f * drift))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidGlassColors.MeshViolet.copy(alpha = 0.44f), Color.Transparent),
            center = violetCenter,
            radius = w * 0.72f,
          ),
        center = violetCenter,
        radius = w * 0.72f,
      )

      // Bottom-left teal blob
      val tealCenter = Offset(x = w * (0.22f + 0.06f * drift), y = h * (0.78f - 0.05f * drift))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidGlassColors.MeshTeal.copy(alpha = 0.34f), Color.Transparent),
            center = tealCenter,
            radius = w * 0.65f,
          ),
        center = tealCenter,
        radius = w * 0.65f,
      )

      // Bottom-right magenta accent blob
      val magentaCenter = Offset(x = w * (0.82f - 0.06f * drift), y = h * (0.86f + 0.04f * drift))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(LiquidGlassColors.MeshMagenta.copy(alpha = 0.24f), Color.Transparent),
            center = magentaCenter,
            radius = w * 0.58f,
          ),
        center = magentaCenter,
        radius = w * 0.58f,
      )
    }

    content()
  }
}

@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 24.dp,
  tintColor: Color = LiquidGlassColors.GlassFill,
  accentGlow: Color? = null,
  contentPadding: PaddingValues = PaddingValues(18.dp),
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val borderBrush =
    Brush.verticalGradient(
      colors = listOf(LiquidGlassColors.GlassBorderTop, LiquidGlassColors.GlassBorderBottom)
    )
  val fillBrush =
    Brush.verticalGradient(
      colors =
        listOf(
          (accentGlow?.copy(alpha = 0.16f) ?: LiquidGlassColors.GlassInnerHighlight),
          tintColor,
        )
    )

  Box(
    modifier =
      modifier
        .shadow(
          elevation = 14.dp,
          shape = shape,
          ambientColor = (accentGlow ?: LiquidGlassColors.MeshCyan).copy(alpha = 0.20f),
          spotColor = (accentGlow ?: LiquidGlassColors.MeshViolet).copy(alpha = 0.20f),
        )
        .clip(shape)
        .background(fillBrush)
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .padding(contentPadding),
    content = content,
  )
}

@Composable
fun LiquidGlassInputField(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
  isError: Boolean = false,
) {
  val shape = RoundedCornerShape(24.dp)
  val borderBrush =
    Brush.verticalGradient(
      colors =
        if (isError) {
          listOf(
            LiquidGlassColors.StatusDanger.copy(alpha = 0.85f),
            LiquidGlassColors.StatusDanger.copy(alpha = 0.30f),
          )
        } else {
          listOf(LiquidGlassColors.GlassBorderTop, LiquidGlassColors.GlassBorderBottom)
        }
    )

  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    placeholder = {
      Text(
        text = placeholder,
        style = MaterialTheme.typography.bodyLarge,
        color = LiquidGlassColors.TextMuted,
      )
    },
    trailingIcon = {
      if (value.isNotEmpty()) {
        IconButton(
          onClick = { onValueChange("") },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_prefix_input_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Clear,
            contentDescription = "Xóa nội dung đang nhập",
            tint = LiquidGlassColors.TextSecondary,
          )
        }
      }
    },
    textStyle =
      MaterialTheme.typography.titleMedium.copy(color = LiquidGlassColors.TextPrimary),
    keyboardOptions =
      KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
    shape = shape,
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = LiquidGlassColors.GlassFillElevated,
        unfocusedContainerColor = LiquidGlassColors.GlassFill,
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        cursorColor = LiquidGlassColors.AccentCyan,
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(shape)
        .border(width = 1.dp, brush = borderBrush, shape = shape),
  )
}

@Composable
fun LiquidPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  containerColor: Color = LiquidGlassColors.AccentCyan,
  contentColor: Color = LiquidGlassColors.DeepIndigoBase,
  enabled: Boolean = true,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(18.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
        disabledContainerColor = LiquidGlassColors.GlassFill,
        disabledContentColor = LiquidGlassColors.TextMuted,
      ),
    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
fun LiquidGlassOutlineButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  accentColor: Color = LiquidGlassColors.TextPrimary,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    border =
      BorderStroke(
        width = 1.dp,
        brush =
          Brush.verticalGradient(
            listOf(LiquidGlassColors.GlassBorderTop, LiquidGlassColors.GlassBorderBottom)
          ),
      ),
    colors =
      ButtonDefaults.outlinedButtonColors(
        containerColor = LiquidGlassColors.GlassFill,
        contentColor = accentColor,
      ),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
    }
    Text(text = text, style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
fun LiquidGlassBottomBar(
  selectedTab: BlockerTab,
  onTabSelected: (BlockerTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(24.dp)
  val borderBrush =
    Brush.verticalGradient(
      colors = listOf(LiquidGlassColors.GlassBorderTop, LiquidGlassColors.GlassBorderBottom)
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = Color.Transparent,
      shape = shape,
      modifier =
        Modifier.widthIn(max = 560.dp)
          .fillMaxWidth()
          .shadow(
            elevation = 18.dp,
            shape = shape,
            ambientColor = LiquidGlassColors.MeshCyan.copy(alpha = 0.25f),
            spotColor = LiquidGlassColors.MeshViolet.copy(alpha = 0.25f),
          )
          .clip(shape)
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  LiquidGlassColors.GlassFillElevated,
                  LiquidGlassColors.GlassFill,
                )
            )
          )
          .border(width = 1.dp, brush = borderBrush, shape = shape),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BlockerTab.entries.forEach { tab ->
          val isSelected = tab == selectedTab
          val activeIcon =
            when (tab) {
              BlockerTab.PREFIXES -> Icons.Rounded.Shield
              BlockerTab.HISTORY -> Icons.Rounded.History
              BlockerTab.SYSTEM -> Icons.Rounded.BatteryChargingFull
            }
          val inactiveIcon =
            when (tab) {
              BlockerTab.PREFIXES -> Icons.Outlined.Shield
              BlockerTab.HISTORY -> Icons.Outlined.History
              BlockerTab.SYSTEM -> Icons.Outlined.BatteryChargingFull
            }
          val itemShape = RoundedCornerShape(18.dp)
          val interactionSource = remember { MutableInteractionSource() }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(itemShape)
                .then(
                  if (isSelected) {
                    Modifier.background(
                        Brush.horizontalGradient(
                          listOf(
                            LiquidGlassColors.AccentCyan.copy(alpha = 0.26f),
                            LiquidGlassColors.AccentViolet.copy(alpha = 0.22f),
                          )
                        )
                      )
                      .border(
                        width = 1.dp,
                        brush =
                          Brush.verticalGradient(
                            listOf(
                              LiquidGlassColors.GlassBorderTop,
                              LiquidGlassColors.GlassBorderBottom,
                            )
                          ),
                        shape = itemShape,
                      )
                  } else {
                    Modifier
                  }
                )
                .clickable(
                  interactionSource = interactionSource,
                  indication = ripple(color = LiquidGlassColors.AccentCyan),
                  onClick = { onTabSelected(tab) },
                )
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .testTag("bottom_tab_${tab.name.lowercase()}"),
          ) {
            Icon(
              imageVector = if (isSelected) activeIcon else inactiveIcon,
              contentDescription = tab.label,
              tint =
                if (isSelected) LiquidGlassColors.AccentCyan else LiquidGlassColors.TextSecondary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (isSelected) LiquidGlassColors.TextPrimary else LiquidGlassColors.TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun GlassStatusBadge(
  text: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      modifier
        .clip(CircleShape)
        .background(color.copy(alpha = 0.16f))
        .border(1.dp, color.copy(alpha = 0.45f), CircleShape)
        .padding(horizontal = 10.dp, vertical = 5.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = color,
    )
  }
}
