package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BottomNavTab
import com.example.data.ChatFilter
import com.example.data.ChatSummary
import com.example.data.StoryItem
import com.example.ui.theme.DeepPinkBottom
import com.example.ui.theme.GlassBorderPink
import com.example.ui.theme.GlassBorderWhite
import com.example.ui.theme.GlassPinkTint
import com.example.ui.theme.GlassWhiteCard
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PinkGlowShadow
import com.example.ui.theme.PinkLightBackground
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SecondaryPink
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftPinkShadow
import com.example.ui.theme.VividPinkTop

@Composable
fun FluentgramHeader(
  subtitle: String,
  onCameraClick: () -> Unit,
  onMenuClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Fluentgram Rounded Pink App Icon
    Box(
      modifier = Modifier
        .size(48.dp)
        .shadow(
          elevation = 12.dp,
          shape = RoundedCornerShape(15.dp),
          ambientColor = PinkGlowShadow,
          spotColor = PinkGlowShadow,
        )
        .clip(RoundedCornerShape(15.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(VividPinkTop, PrimaryPink, DeepPinkBottom)
          )
        )
        .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(15.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.Send,
        contentDescription = "Fluentgram logo",
        tint = Color.White,
        modifier = Modifier
          .size(25.dp)
          .rotate(-22f),
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Fluentgram",
          style = MaterialTheme.typography.titleLarge.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
          ),
          color = PrimaryText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(6.dp))
        VerifiedBadge(size = 17.dp)
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
        color = SecondaryText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    LiquidGlassIconButton(
      icon = Icons.Rounded.PhotoCamera,
      contentDescription = "Quick story camera",
      onClick = onCameraClick,
      modifier = Modifier.testTag("header_camera_button"),
    )
    LiquidGlassIconButton(
      icon = Icons.Rounded.Menu,
      contentDescription = "Open menu",
      onClick = onMenuClick,
      modifier = Modifier.testTag("header_menu_button"),
    )
  }
}

@Composable
fun ChatSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  onFilterClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isFocused by remember { mutableStateOf(false) }
  val borderColor by animateColorAsState(
    targetValue = if (isFocused) SecondaryPink else GlassBorderWhite,
    animationSpec = tween(220),
    label = "SearchBorderColor",
  )
  val elevation by animateDpAsState(
    targetValue = if (isFocused) 14.dp else 8.dp,
    animationSpec = tween(220),
    label = "SearchElevation",
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp)
      .heightIn(min = 50.dp)
      .shadow(
        elevation = elevation,
        shape = RoundedCornerShape(28.dp),
        ambientColor = SoftPinkShadow,
        spotColor = SoftPinkShadow,
      )
      .testTag("chat_search_bar"),
    shape = RoundedCornerShape(28.dp),
    color = GlassPinkTint,
    border = BorderStroke(1.2.dp, borderColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = "Search chats",
        tint = if (isFocused) PrimaryPink else PrimaryText,
        modifier = Modifier.size(21.dp),
      )

      Spacer(modifier = Modifier.width(10.dp))

      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (query.isEmpty()) {
          Text(
            text = "Search chats...",
            style = MaterialTheme.typography.bodyLarge,
            color = SecondaryText,
            maxLines = 1,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = PrimaryText),
          cursorBrush = SolidColor(PrimaryPink),
          modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .testTag("search_input_field"),
        )
      }

      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.testTag("clear_search_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Clear search",
            tint = SecondaryText,
            modifier = Modifier.size(19.dp),
          )
        }
      }

      IconButton(
        onClick = onFilterClick,
        modifier = Modifier.testTag("search_filter_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = "Chat sort and filter settings",
          tint = PrimaryText,
          modifier = Modifier.size(21.dp),
        )
      }
    }
  }
}

@Composable
fun StoriesSection(
  stories: List<StoryItem>,
  onStoryClick: (StoryItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "StoryRingPulse")
  val ringShift by infiniteTransition.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "StoryRingAlpha",
  )

  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    items(stories, key = { it.id }) { story ->
      StoryAvatarTile(
        story = story,
        ringAlpha = ringShift,
        onClick = { onStoryClick(story) },
      )
    }
  }
}

@Composable
private fun StoryAvatarTile(
  story: StoryItem,
  ringAlpha: Float,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.93f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "StoryTileScale",
  )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .widthIn(min = 66.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(RoundedCornerShape(18.dp))
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = PrimaryPink.copy(alpha = 0.16f)),
        onClick = onClick,
      )
      .padding(vertical = 4.dp, horizontal = 2.dp)
      .testTag("story_item_${story.id}"),
  ) {
    Box(
      modifier = Modifier.size(66.dp),
      contentAlignment = Alignment.Center,
    ) {
      val ringBrush = when {
        story.isAddStory -> Brush.linearGradient(
          listOf(SecondaryPink.copy(alpha = 0.7f), PrimaryPink.copy(alpha = 0.85f))
        )
        story.hasUnseen -> Brush.linearGradient(
          listOf(
            PrimaryPink.copy(alpha = ringAlpha),
            SecondaryPink.copy(alpha = ringAlpha),
            PurpleAccent.copy(alpha = ringAlpha),
          )
        )
        else -> Brush.linearGradient(
          listOf(SecondaryText.copy(alpha = 0.25f), SecondaryText.copy(alpha = 0.18f))
        )
      }

      // Outer gradient story ring
      Box(
        modifier = Modifier
          .size(66.dp)
          .clip(CircleShape)
          .border(width = 2.4.dp, brush = ringBrush, shape = CircleShape)
          .padding(4.dp),
        contentAlignment = Alignment.Center,
      ) {
        if (story.isAddStory) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(
                  colors = listOf(VividPinkTop, PrimaryPink, DeepPinkBottom)
                )
              ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = "Add Story",
              tint = Color.White,
              modifier = Modifier.size(30.dp),
            )
          }
        } else {
          FluentgramAvatar(
            avatarStyle = story.avatarStyle,
            size = 56.dp,
            isOnline = false,
          )
        }
      }

      if (!story.isAddStory && story.isOnline) {
        Box(
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(2.dp)
            .size(14.dp)
            .clip(CircleShape)
            .background(OnlineGreen)
            .border(2.dp, Color.White, CircleShape)
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = story.authorName,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
      ),
      color = PrimaryText,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
fun ChatFilterChips(
  selectedFilter: ChatFilter,
  allChatsCount: Int,
  unreadCount: Int,
  onSelectFilter: (ChatFilter) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyRow(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(ChatFilter.entries, key = { it.name }) { filter ->
      val isSelected = filter == selectedFilter
      val interactionSource = remember { MutableInteractionSource() }
      val isPressed by interactionSource.collectIsPressedAsState()
      val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "FilterChipScale",
      )

      val bgBrush = if (isSelected) {
        Brush.horizontalGradient(listOf(VividPinkTop, PrimaryPink))
      } else {
        Brush.horizontalGradient(listOf(GlassWhiteCard, GlassWhiteCard))
      }

      Box(
        modifier = Modifier
          .heightIn(min = 48.dp)
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
          }
          .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { onSelectFilter(filter) },
          )
          .testTag("filter_chip_${filter.name}"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          modifier = Modifier
            .height(38.dp)
            .shadow(
              elevation = if (isSelected) 10.dp else 6.dp,
              shape = RoundedCornerShape(20.dp),
              ambientColor = if (isSelected) PinkGlowShadow else SoftPinkShadow,
              spotColor = if (isSelected) PinkGlowShadow else SoftPinkShadow,
            )
            .clip(RoundedCornerShape(20.dp))
            .background(brush = bgBrush)
            .border(
              width = 1.dp,
              color = if (isSelected) Color.White.copy(alpha = 0.45f) else GlassBorderWhite,
              shape = RoundedCornerShape(20.dp),
            )
            .padding(horizontal = 13.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          val contentColor = if (isSelected) Color.White else PrimaryText

          when (filter) {
            ChatFilter.ALL_CHATS -> Icon(
              imageVector = Icons.Rounded.ChatBubble,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(16.dp),
            )
            ChatFilter.UNREAD -> Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color.White else PrimaryText),
            )
            ChatFilter.GROUPS -> Icon(
              imageVector = Icons.Rounded.Groups,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(17.dp),
            )
            ChatFilter.CHANNELS -> Icon(
              imageVector = Icons.Rounded.Campaign,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(17.dp),
            )
          }

          Text(
            text = filter.label,
            style = MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
          )

          if (filter == ChatFilter.ALL_CHATS) {
            Box(
              modifier = Modifier
                .size(21.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color.White.copy(alpha = 0.25f) else PrimaryPink),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = allChatsCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = Color.White,
              )
            }
          } else if (filter == ChatFilter.UNREAD && unreadCount > 0) {
            Text(
              text = unreadCount.toString(),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = contentColor,
            )
          }
        }
      }
    }
  }
}

@Composable
fun ChatListItem(
  chat: ChatSummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LiquidGlassCard(
    modifier = modifier
      .fillMaxWidth()
      .testTag("chat_item_${chat.id}"),
    shape = RoundedCornerShape(24.dp),
    containerAlpha = 0.78f,
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FluentgramAvatar(
        avatarStyle = chat.avatarStyle,
        size = 52.dp,
        isOnline = chat.isOnline,
        showVerifiedBadgeOnAvatar = chat.isVerifiedAvatarBadge,
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = chat.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (chat.isVerified) {
            Spacer(modifier = Modifier.width(5.dp))
            VerifiedBadge(size = 15.dp)
          }
        }

        Spacer(modifier = Modifier.height(3.dp))

        if (chat.isTyping) {
          Text(
            text = "typing...",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = PrimaryPink,
            maxLines = 1,
          )
        } else {
          Text(
            text = chat.lastMessagePreview,
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (chat.isPinned && chat.unreadCount > 0) {
            Icon(
              imageVector = Icons.Rounded.PushPin,
              contentDescription = "Pinned chat",
              tint = SecondaryText,
              modifier = Modifier
                .size(14.dp)
                .rotate(35f),
            )
          }
          Text(
            text = chat.lastMessageTime,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = SecondaryText,
            maxLines = 1,
          )
        }

        when {
          chat.unreadCount > 0 -> {
            Box(
              modifier = Modifier
                .heightIn(min = 22.dp)
                .widthIn(min = 22.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  Brush.horizontalGradient(listOf(PrimaryPink, SecondaryPink))
                )
                .padding(horizontal = 7.dp, vertical = 2.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = chat.unreadCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                ),
                color = Color.White,
              )
            }
          }
          chat.isMuted -> {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
              contentDescription = "Muted chat",
              tint = SecondaryText,
              modifier = Modifier.size(16.dp),
            )
          }
          chat.isPinned -> {
            Icon(
              imageVector = Icons.Rounded.PushPin,
              contentDescription = "Pinned chat",
              tint = SecondaryText,
              modifier = Modifier
                .size(15.dp)
                .rotate(35f),
            )
          }
          else -> {
            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }
    }
  }
}

@Composable
fun SavedMessagesItem(
  chat: ChatSummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LiquidGlassCard(
    modifier = modifier
      .fillMaxWidth()
      .testTag("saved_messages_item"),
    shape = RoundedCornerShape(24.dp),
    containerAlpha = 0.78f,
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FluentgramAvatar(
        avatarStyle = chat.avatarStyle,
        size = 52.dp,
      )

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = chat.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = PrimaryText,
          maxLines = 1,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (chat.lastMessagePreview.startsWith("▶")) {
            Icon(
              imageVector = Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = SecondaryText,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = chat.lastMessagePreview.removePrefix("▶").trim(),
              style = MaterialTheme.typography.bodyMedium,
              color = SecondaryText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          } else {
            Text(
              text = chat.lastMessagePreview,
              style = MaterialTheme.typography.bodyMedium,
              color = SecondaryText,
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
fun ComposeMessageButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "ComposeFabScale",
  )

  Box(
    modifier = modifier
      .size(58.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .shadow(
        elevation = 16.dp,
        shape = CircleShape,
        ambientColor = PinkGlowShadow,
        spotColor = PrimaryPink.copy(alpha = 0.55f),
      )
      .clip(CircleShape)
      .background(
        Brush.linearGradient(
          colors = listOf(VividPinkTop, PrimaryPink, DeepPinkBottom)
        )
      )
      .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
      .clickable(
        interactionSource = interactionSource,
        indication = ripple(color = Color.White.copy(alpha = 0.3f)),
        onClick = onClick,
      )
      .testTag("compose_message_fab"),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.Edit,
      contentDescription = "New message",
      tint = Color.White,
      modifier = Modifier.size(25.dp),
    )
  }
}

@Composable
fun LiquidGlassBottomNavigation(
  selectedTab: BottomNavTab,
  onSelectTab: (BottomNavTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 560.dp)
        .shadow(
          elevation = 18.dp,
          shape = RoundedCornerShape(34.dp),
          ambientColor = SoftPinkShadow,
          spotColor = PinkGlowShadow,
        )
        .testTag("liquid_glass_bottom_nav"),
      shape = RoundedCornerShape(34.dp),
      color = GlassWhiteCard.copy(alpha = 0.86f),
      border = BorderStroke(1.2.dp, GlassBorderWhite),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.85f),
                PinkLightBackground.copy(alpha = 0.78f),
              )
            )
          )
          .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BottomNavTab.entries.forEach { tab ->
          val isSelected = tab == selectedTab
          val interactionSource = remember { MutableInteractionSource() }
          val scale by animateFloatAsState(
            targetValue = if (isSelected) 1.04f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "BottomNavScale_${tab.name}",
          )
          val itemColor by animateColorAsState(
            targetValue = if (isSelected) PrimaryPink else PrimaryText,
            animationSpec = tween(180),
            label = "BottomNavColor_${tab.name}",
          )

          val icon = when (tab) {
            BottomNavTab.CHATS -> Icons.Rounded.ChatBubble
            BottomNavTab.CONTACTS -> Icons.Rounded.Group
            BottomNavTab.CALLS -> Icons.Rounded.Call
            BottomNavTab.SETTINGS -> Icons.Rounded.Settings
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
              .graphicsLayer {
                scaleX = scale
                scaleY = scale
              }
              .clip(RoundedCornerShape(24.dp))
              .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = PrimaryPink.copy(alpha = 0.14f)),
                onClick = { onSelectTab(tab) },
              )
              .padding(vertical = 4.dp)
              .testTag("bottom_nav_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(
                  if (isSelected) PrimaryPink.copy(alpha = 0.12f) else Color.Transparent
                )
                .padding(horizontal = 14.dp, vertical = 3.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = tab.label,
                tint = itemColor,
                modifier = Modifier.size(23.dp),
              )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.5.sp,
              ),
              color = itemColor,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Box(
              modifier = Modifier
                .size(width = if (isSelected) 16.dp else 0.dp, height = 3.dp)
                .clip(CircleShape)
                .background(if (isSelected) PrimaryPink else Color.Transparent)
            )
          }
        }
      }
    }
  }
}
