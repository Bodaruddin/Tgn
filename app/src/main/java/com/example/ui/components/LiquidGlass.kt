package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassBorderPink
import com.example.ui.theme.GlassBorderWhite
import com.example.ui.theme.GlassWhiteCard
import com.example.ui.theme.LavenderSoftAura
import com.example.ui.theme.PinkLightBackground
import com.example.ui.theme.PinkMainBackground
import com.example.ui.theme.PinkSecondaryBackground
import com.example.ui.theme.PinkSoftAura
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SoftPinkShadow
import com.example.ui.theme.VerifiedBlue

/**
 * Full-bleed dreamy light-pink liquid backdrop with soft luminous pastel pink & lavender auras.
 */
@Composable
fun LiquidGlassBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            PinkLightBackground,
            PinkMainBackground,
            PinkSecondaryBackground.copy(alpha = 0.72f),
            PinkMainBackground,
          )
        )
      )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Top-left warm rose glow
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(PinkSoftAura.copy(alpha = 0.55f), Color.Transparent),
          center = Offset(size.width * 0.12f, size.height * 0.08f),
          radius = size.width * 0.65f,
        ),
        center = Offset(size.width * 0.12f, size.height * 0.08f),
        radius = size.width * 0.65f,
      )
      // Mid-right soft orchid/lavender glow
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(LavenderSoftAura.copy(alpha = 0.42f), Color.Transparent),
          center = Offset(size.width * 0.88f, size.height * 0.36f),
          radius = size.width * 0.58f,
        ),
        center = Offset(size.width * 0.88f, size.height * 0.36f),
        radius = size.width * 0.58f,
      )
      // Bottom-left blossom glow
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(PinkSoftAura.copy(alpha = 0.48f), Color.Transparent),
          center = Offset(size.width * 0.18f, size.height * 0.82f),
          radius = size.width * 0.68f,
        ),
        center = Offset(size.width * 0.18f, size.height * 0.82f),
        radius = size.width * 0.68f,
      )
    }
    content()
  }
}

/**
 * Reusable translucent liquid-glass card with subtle top-left specular highlight,
 * thin white/pink glass border, soft pink ambient shadow, and optional spring press feedback.
 */
@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  containerAlpha: Float = 0.76f,
  tintColor: Color = Color.White,
  borderColor: Color = GlassBorderWhite,
  shadowElevation: Dp = 10.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (onClick != null && isPressed) 0.975f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "LiquidGlassCardScale",
  )

  val glassBrush = remember(containerAlpha, tintColor) {
    Brush.linearGradient(
      colors = listOf(
        tintColor.copy(alpha = (containerAlpha + 0.10f).coerceAtMost(0.92f)),
        tintColor.copy(alpha = containerAlpha),
        PinkLightBackground.copy(alpha = (containerAlpha - 0.08f).coerceAtLeast(0.55f)),
      )
    )
  }

  val clickModifier = if (onClick != null) {
    Modifier.clickable(
      interactionSource = interactionSource,
      indication = ripple(color = PrimaryPink.copy(alpha = 0.18f)),
      onClick = onClick,
    )
  } else {
    Modifier
  }

  Box(
    modifier = modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .shadow(
        elevation = shadowElevation,
        shape = shape,
        ambientColor = SoftPinkShadow,
        spotColor = SoftPinkShadow,
      )
      .clip(shape)
      .background(brush = glassBrush, shape = shape)
      .border(
        width = 1.1.dp,
        brush = Brush.linearGradient(
          colors = listOf(
            borderColor,
            GlassBorderPink,
            borderColor.copy(alpha = 0.75f),
          )
        ),
        shape = shape,
      )
      .then(clickModifier),
    content = content,
  )
}

/**
 * Circular translucent glass icon button preserving >= 48.dp touch targets.
 */
@Composable
fun LiquidGlassIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconTint: Color = PrimaryText,
) {
  IconButton(
    onClick = onClick,
    modifier = modifier,
  ) {
    Surface(
      modifier = Modifier
        .size(42.dp)
        .shadow(
          elevation = 8.dp,
          shape = CircleShape,
          ambientColor = SoftPinkShadow,
          spotColor = SoftPinkShadow,
        ),
      shape = CircleShape,
      color = GlassWhiteCard,
      border = BorderStroke(1.dp, GlassBorderWhite),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = iconTint,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

/**
 * Blue Telegram-style verification badge.
 */
@Composable
fun VerifiedBadge(
  modifier: Modifier = Modifier,
  size: Dp = 16.dp,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(VerifiedBlue)
      .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.Check,
      contentDescription = "Verified",
      tint = Color.White,
      modifier = Modifier.padding(2.dp).size(size * 0.65f),
    )
  }
}
