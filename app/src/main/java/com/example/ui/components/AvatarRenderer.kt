package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarKind
import com.example.data.AvatarStyle
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PrimaryText

@Composable
fun FluentgramAvatar(
  avatarStyle: AvatarStyle,
  size: Dp = 52.dp,
  isOnline: Boolean = false,
  showVerifiedBadgeOnAvatar: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.size(size)) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors = listOf(avatarStyle.primaryColor, avatarStyle.secondaryColor)
          )
        ),
      contentAlignment = Alignment.Center,
    ) {
      when (avatarStyle.kind) {
        AvatarKind.TECH_LAPTOP -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.radialGradient(
                  colors = listOf(Color(0xFFEEF3FF), Color(0xFFC7D5FF))
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.LaptopMac,
              contentDescription = null,
              tint = Color(0xFF334155),
              modifier = Modifier.size(size * 0.56f),
            )
          }
        }

        AvatarKind.CODE_BADGE -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.linearGradient(
                  colors = listOf(Color(0xFF6366F1), Color(0xFF312E81))
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "</>",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = (size.value * 0.34f).sp,
            )
          }
        }

        AvatarKind.CLAPPERBOARD -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.radialGradient(
                  colors = listOf(Color(0xFFFFFFFF), Color(0xFFEBD8FF))
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Movie,
              contentDescription = null,
              tint = PrimaryText,
              modifier = Modifier.size(size * 0.56f),
            )
          }
        }

        AvatarKind.SAVED_BOOKMARK -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.linearGradient(
                  colors = listOf(Color(0xFF9370FF), Color(0xFF7C3AED))
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Bookmark,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(size * 0.50f),
            )
          }
        }

        AvatarKind.FAMILY_SUNSET -> {
          SunsetAvatarArt(modifier = Modifier.fillMaxSize())
        }

        AvatarKind.CUTE_CAT -> {
          CuteCatAvatarArt(modifier = Modifier.fillMaxSize())
        }

        AvatarKind.WOMAN_SARA,
        AvatarKind.SELF_PORTRAIT -> {
          StylizedPortraitArt(
            hairColor = if (avatarStyle.kind == AvatarKind.WOMAN_SARA) Color(0xFF2D1E2F) else Color(0xFF3A243B),
            skinColor = Color(0xFFFFDEC8),
            outfitColor = if (avatarStyle.kind == AvatarKind.WOMAN_SARA) Color(0xFFF472B6) else Color(0xFF292037),
            bgStart = Color(0xFFFFE4F2),
            bgEnd = Color(0xFFFFB8DA),
            hasSunglasses = false,
            modifier = Modifier.fillMaxSize(),
          )
        }

        AvatarKind.ALEX_PORTRAIT,
        AvatarKind.MAN_DAVID -> {
          StylizedPortraitArt(
            hairColor = if (avatarStyle.kind == AvatarKind.ALEX_PORTRAIT) Color(0xFF24243A) else Color(0xFF4A3123),
            skinColor = Color(0xFFF6CBB0),
            outfitColor = if (avatarStyle.kind == AvatarKind.ALEX_PORTRAIT) Color(0xFF3B4D7A) else Color(0xFF334155),
            bgStart = if (avatarStyle.kind == AvatarKind.ALEX_PORTRAIT) Color(0xFFE0ECFF) else Color(0xFFFFF3D6),
            bgEnd = if (avatarStyle.kind == AvatarKind.ALEX_PORTRAIT) Color(0xFFBBD3FF) else Color(0xFFFCD34D),
            hasSunglasses = true,
            modifier = Modifier.fillMaxSize(),
          )
        }

        AvatarKind.MONOGRAM -> {
          Text(
            text = avatarStyle.initials.ifEmpty { "FG" },
            color = Color.White,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = (size.value * 0.34f).sp,
            ),
          )
        }
      }
    }

    if (showVerifiedBadgeOnAvatar) {
      VerifiedBadge(
        size = (size * 0.30f).coerceAtLeast(14.dp),
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .offset(x = 1.dp, y = 1.dp),
      )
    } else if (isOnline) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .size((size * 0.27f).coerceAtLeast(12.dp))
          .clip(CircleShape)
          .background(OnlineGreen)
          .border(2.dp, Color.White, CircleShape)
      )
    }
  }
}

@Composable
private fun StylizedPortraitArt(
  hairColor: Color,
  skinColor: Color,
  outfitColor: Color,
  bgStart: Color,
  bgEnd: Color,
  hasSunglasses: Boolean,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    drawRect(
      brush = Brush.verticalGradient(listOf(bgStart, bgEnd))
    )
    val w = size.width
    val h = size.height
    // Shoulders
    drawCircle(
      color = outfitColor,
      radius = w * 0.38f,
      center = Offset(w * 0.5f, h * 0.96f),
    )
    // Back hair
    drawCircle(
      color = hairColor,
      radius = w * 0.26f,
      center = Offset(w * 0.5f, h * 0.42f),
    )
    // Face
    drawCircle(
      color = skinColor,
      radius = w * 0.19f,
      center = Offset(w * 0.5f, h * 0.46f),
    )
    // Top hair wave
    drawArc(
      color = hairColor,
      startAngle = 185f,
      sweepAngle = 170f,
      useCenter = true,
      topLeft = Offset(w * 0.29f, h * 0.22f),
      size = Size(w * 0.42f, h * 0.30f),
    )
    if (hasSunglasses) {
      drawRoundRect(
        color = Color(0xFF1E1B2E),
        topLeft = Offset(w * 0.34f, h * 0.41f),
        size = Size(w * 0.14f, h * 0.08f),
        cornerRadius = CornerRadius(4f, 4f),
      )
      drawRoundRect(
        color = Color(0xFF1E1B2E),
        topLeft = Offset(w * 0.52f, h * 0.41f),
        size = Size(w * 0.14f, h * 0.08f),
        cornerRadius = CornerRadius(4f, 4f),
      )
    } else {
      drawCircle(Color(0xFF292037), radius = w * 0.022f, center = Offset(w * 0.43f, h * 0.45f))
      drawCircle(Color(0xFF292037), radius = w * 0.022f, center = Offset(w * 0.57f, h * 0.45f))
    }
    // Soft smile
    drawArc(
      color = Color(0xFFD96B88),
      startAngle = 15f,
      sweepAngle = 150f,
      useCenter = false,
      topLeft = Offset(w * 0.43f, h * 0.49f),
      size = Size(w * 0.14f, h * 0.08f),
    )
  }
}

@Composable
private fun SunsetAvatarArt(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFA855F7), Color(0xFFFF70B5), Color(0xFFFDE047))
      )
    )
    val w = size.width
    val h = size.height
    drawCircle(
      color = Color(0xFFFFF7AE),
      radius = w * 0.16f,
      center = Offset(w * 0.5f, h * 0.54f),
    )
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF9333EA).copy(alpha = 0.72f), Color(0xFF4C1D95).copy(alpha = 0.88f))
      ),
      topLeft = Offset(0f, h * 0.62f),
      size = Size(w, h * 0.38f),
    )
    drawRoundRect(
      color = Color(0xFFFFE49E).copy(alpha = 0.65f),
      topLeft = Offset(w * 0.34f, h * 0.66f),
      size = Size(w * 0.32f, h * 0.04f),
      cornerRadius = CornerRadius(8f, 8f),
    )
  }
}

@Composable
private fun CuteCatAvatarArt(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFEDF6), Color(0xFFFFD1E8))
      )
    )
    val w = size.width
    val h = size.height
    val leftEar = Path().apply {
      moveTo(w * 0.28f, h * 0.45f)
      lineTo(w * 0.32f, h * 0.22f)
      lineTo(w * 0.46f, h * 0.34f)
      close()
    }
    val rightEar = Path().apply {
      moveTo(w * 0.72f, h * 0.45f)
      lineTo(w * 0.68f, h * 0.22f)
      lineTo(w * 0.54f, h * 0.34f)
      close()
    }
    drawPath(leftEar, color = Color.White, style = Fill)
    drawPath(rightEar, color = Color.White, style = Fill)
    drawCircle(color = Color.White, radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.56f))
    drawCircle(color = Color(0xFFFFB3D6), radius = w * 0.05f, center = Offset(w * 0.36f, h * 0.59f))
    drawCircle(color = Color(0xFFFFB3D6), radius = w * 0.05f, center = Offset(w * 0.64f, h * 0.59f))
    drawCircle(color = PrimaryText, radius = w * 0.032f, center = Offset(w * 0.41f, h * 0.53f))
    drawCircle(color = PrimaryText, radius = w * 0.032f, center = Offset(w * 0.59f, h * 0.53f))
    drawCircle(color = Color(0xFFF52B91), radius = w * 0.025f, center = Offset(w * 0.5f, h * 0.58f))
  }
}
