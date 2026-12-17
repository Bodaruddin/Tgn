package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.ChatSummary
import com.example.data.ChatType
import com.example.ui.components.FluentgramAvatar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.DeepPinkBottom
import com.example.ui.theme.GlassBorderWhite
import com.example.ui.theme.GlassWhiteCard
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PinkGlowShadow
import com.example.ui.theme.PinkSecondaryBackground
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryPink
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftPinkShadow
import com.example.ui.theme.VividPinkTop

@Composable
fun ConversationScreen(
  chat: ChatSummary,
  messages: List<ChatMessage>,
  onBack: () -> Unit,
  onSendMessage: (String, String?) -> Unit,
  onSendVoiceNote: () -> Unit,
  onTogglePin: () -> Unit,
  onToggleMute: () -> Unit,
  onStartCall: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var draftText by remember { mutableStateOf("") }
  var replyingTo by remember { mutableStateOf<ChatMessage?>(null) }
  var playingMessageId by remember { mutableStateOf<Long?>(null) }
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .navigationBarsPadding()
      .imePadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Glass Top Conversation Bar
    LiquidGlassCard(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 680.dp)
        .padding(horizontal = 12.dp, vertical = 6.dp),
      shape = RoundedCornerShape(24.dp),
      containerAlpha = 0.84f,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("conversation_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back to chats",
            tint = PrimaryText,
          )
        }

        FluentgramAvatar(
          avatarStyle = chat.avatarStyle,
          size = 42.dp,
          isOnline = chat.isOnline,
          showVerifiedBadgeOnAvatar = chat.isVerifiedAvatarBadge,
        )

        Spacer(modifier = Modifier.width(10.dp))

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
              Spacer(modifier = Modifier.width(4.dp))
              VerifiedBadge(size = 14.dp)
            }
          }
          val statusText = when {
            chat.isTyping -> "typing..."
            chat.chatType == ChatType.SAVED_MESSAGES -> "Cloud storage & notes"
            chat.memberCount != null -> "${chat.memberCount} members"
            chat.isOnline -> "online"
            else -> "last seen recently"
          }
          Text(
            text = statusText,
            style = MaterialTheme.typography.bodySmall,
            color = when {
              chat.isTyping -> PrimaryPink
              chat.isOnline -> OnlineGreen
              else -> SecondaryText
            },
            maxLines = 1,
          )
        }

        IconButton(
          onClick = onTogglePin,
          modifier = Modifier.testTag("conversation_pin_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PushPin,
            contentDescription = if (chat.isPinned) "Unpin chat" else "Pin chat",
            tint = if (chat.isPinned) PrimaryPink else SecondaryText,
            modifier = Modifier.size(20.dp),
          )
        }

        IconButton(
          onClick = onToggleMute,
          modifier = Modifier.testTag("conversation_mute_button"),
        ) {
          Icon(
            imageVector = if (chat.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = if (chat.isMuted) "Unmute notifications" else "Mute notifications",
            tint = if (chat.isMuted) PrimaryPink else SecondaryText,
            modifier = Modifier.size(20.dp),
          )
        }

        if (chat.chatType == ChatType.PRIVATE) {
          IconButton(
            onClick = onStartCall,
            modifier = Modifier.testTag("conversation_call_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Call,
              contentDescription = "Voice call",
              tint = PrimaryPink,
              modifier = Modifier.size(21.dp),
            )
          }
        }
      }
    }

    // Messages List
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 680.dp)
        .weight(1f),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(messages, key = { it.id }) { msg ->
        MessageBubble(
          message = msg,
          showSenderName = chat.chatType == ChatType.GROUP && !msg.isOutgoing,
          isPlaying = playingMessageId == msg.id,
          onTogglePlay = {
            playingMessageId = if (playingMessageId == msg.id) null else msg.id
          },
          onClickReply = { replyingTo = msg },
        )
      }
    }

    // Reply Banner
    AnimatedVisibility(visible = replyingTo != null) {
      replyingTo?.let { target ->
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp),
          shape = RoundedCornerShape(16.dp),
          color = GlassWhiteCard,
          border = BorderStroke(1.dp, GlassBorderWhite),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(width = 3.dp, height = 28.dp)
                .clip(CircleShape)
                .background(PrimaryPink)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Reply to ${target.senderName}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryPink,
              )
              Text(
                text = target.text,
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(onClick = { replyingTo = null }) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Cancel reply",
                tint = SecondaryText,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    // Message Composer Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 680.dp)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        modifier = Modifier
          .weight(1f)
          .shadow(
            elevation = 10.dp,
            shape = RoundedCornerShape(28.dp),
            ambientColor = SoftPinkShadow,
            spotColor = SoftPinkShadow,
          ),
        shape = RoundedCornerShape(28.dp),
        color = GlassWhiteCard.copy(alpha = 0.88f),
        border = BorderStroke(1.2.dp, GlassBorderWhite),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .padding(vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (draftText.isEmpty()) {
              Text(
                text = if (chat.chatType == ChatType.CHANNEL) "Write a broadcast..." else "Message...",
                style = MaterialTheme.typography.bodyLarge,
                color = SecondaryText,
              )
            }
            BasicTextField(
              value = draftText,
              onValueChange = { draftText = it },
              textStyle = MaterialTheme.typography.bodyLarge.copy(color = PrimaryText),
              cursorBrush = SolidColor(PrimaryPink),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("message_input_field"),
            )
          }

          IconButton(
            onClick = onSendVoiceNote,
            modifier = Modifier.testTag("send_voice_note_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = "Send voice message",
              tint = PrimaryPink,
            )
          }
        }
      }

      val canSend = draftText.isNotBlank()
      Box(
        modifier = Modifier
          .size(50.dp)
          .shadow(
            elevation = if (canSend) 12.dp else 6.dp,
            shape = CircleShape,
            ambientColor = PinkGlowShadow,
            spotColor = PinkGlowShadow,
          )
          .clip(CircleShape)
          .background(
            if (canSend) {
              Brush.linearGradient(listOf(VividPinkTop, PrimaryPink, DeepPinkBottom))
            } else {
              Brush.linearGradient(listOf(PinkSecondaryBackground, PinkSecondaryBackground))
            }
          )
          .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
          .clickable(enabled = canSend) {
            onSendMessage(draftText, replyingTo?.text)
            draftText = ""
            replyingTo = null
          }
          .testTag("send_message_button"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Send,
          contentDescription = "Send message",
          tint = if (canSend) Color.White else SecondaryText,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun MessageBubble(
  message: ChatMessage,
  showSenderName: Boolean,
  isPlaying: Boolean,
  onTogglePlay: () -> Unit,
  onClickReply: () -> Unit,
) {
  val isOutgoing = message.isOutgoing
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start,
  ) {
    val bubbleShape = RoundedCornerShape(
      topStart = 20.dp,
      topEnd = 20.dp,
      bottomStart = if (isOutgoing) 20.dp else 6.dp,
      bottomEnd = if (isOutgoing) 6.dp else 20.dp,
    )

    val bgBrush = if (isOutgoing) {
      Brush.linearGradient(listOf(VividPinkTop, PrimaryPink))
    } else {
      Brush.linearGradient(listOf(GlassWhiteCard.copy(alpha = 0.88f), GlassWhiteCard.copy(alpha = 0.78f)))
    }

    Box(
      modifier = Modifier
        .widthIn(max = 300.dp)
        .shadow(
          elevation = 8.dp,
          shape = bubbleShape,
          ambientColor = SoftPinkShadow,
          spotColor = SoftPinkShadow,
        )
        .clip(bubbleShape)
        .background(bgBrush)
        .border(
          width = 1.dp,
          color = if (isOutgoing) Color.White.copy(alpha = 0.45f) else GlassBorderWhite,
          shape = bubbleShape,
        )
        .clickable(onClick = onClickReply)
        .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      Column {
        if (showSenderName) {
          Text(
            text = message.senderName,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = PrimaryPink,
          )
          Spacer(modifier = Modifier.height(2.dp))
        }

        message.replyToPreview?.let { replyText ->
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (isOutgoing) Color.White.copy(alpha = 0.22f)
                else PrimaryPink.copy(alpha = 0.10f)
              )
              .padding(horizontal = 8.dp, vertical = 5.dp),
          ) {
            Text(
              text = replyText,
              style = MaterialTheme.typography.bodySmall,
              color = if (isOutgoing) Color.White.copy(alpha = 0.92f) else PrimaryText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
        }

        if (message.isVoiceNote) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            IconButton(
              onClick = onTogglePlay,
              modifier = Modifier.testTag("voice_play_button_${message.id}"),
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(if (isOutgoing) Color.White.copy(alpha = 0.26f) else PrimaryPink),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = if (isPlaying) "Pause voice message" else "Play voice message",
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.GraphicEq,
                  contentDescription = null,
                  tint = if (isOutgoing) Color.White else PrimaryPink,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = message.voiceDurationLabel ?: "0:14",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (isOutgoing) Color.White else PrimaryText,
                )
              }
              Text(
                text = if (isPlaying) "Playing voice note..." else message.text,
                style = MaterialTheme.typography.bodySmall,
                color = if (isOutgoing) Color.White.copy(alpha = 0.85f) else SecondaryText,
              )
            }
          }
        } else {
          Text(
            text = message.text,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
            color = if (isOutgoing) Color.White else PrimaryText,
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
          modifier = Modifier.align(Alignment.End),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = message.timestamp,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Normal,
              fontSize = 10.5.sp,
            ),
            color = if (isOutgoing) Color.White.copy(alpha = 0.84f) else SecondaryText,
          )
          if (isOutgoing) {
            Icon(
              imageVector = Icons.Rounded.DoneAll,
              contentDescription = "Read",
              tint = Color.White.copy(alpha = 0.9f),
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}
