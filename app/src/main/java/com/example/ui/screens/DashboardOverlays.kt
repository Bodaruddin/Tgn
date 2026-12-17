package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AccountProfile
import com.example.data.AvatarKind
import com.example.data.AvatarStyle
import com.example.data.BottomNavTab
import com.example.data.ChatSortMode
import com.example.data.ContactItem
import com.example.data.StoryItem
import com.example.ui.components.FluentgramAvatar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PinkLightBackground
import com.example.ui.theme.PinkMainBackground
import com.example.ui.theme.PinkSecondaryBackground
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SecondaryPink
import com.example.ui.theme.SecondaryText

@Composable
fun StoryViewerOverlay(
  story: StoryItem,
  onDismiss: () -> Unit,
) {
  val slide = story.slides.firstOrNull() ?: return
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(slide.accentStart, slide.accentEnd, PrimaryText.copy(alpha = 0.92f))
          )
        )
        .windowInsetsPadding(WindowInsets.statusBars)
        .navigationBarsPadding()
        .padding(20.dp),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Story progress bar
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.35f))
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(0.75f)
              .height(4.dp)
              .clip(CircleShape)
              .background(Color.White)
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FluentgramAvatar(
            avatarStyle = story.avatarStyle,
            size = 42.dp,
            isOnline = story.isOnline,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = story.authorName,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
            )
            Text(
              text = slide.timestamp,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.85f),
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_story_viewer"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close story",
              tint = Color.White,
            )
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            containerAlpha = 0.25f,
            tintColor = Color.White,
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(text = slide.emoji, fontSize = 64.sp)
              Spacer(modifier = Modifier.height(18.dp))
              Text(
                text = slide.caption,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AddStoryDialog(
  onDismiss: () -> Unit,
  onPublish: (String, String) -> Unit,
) {
  var caption by remember { mutableStateOf("") }
  val emojis = listOf("💕", "✨", "🌸", "🚀", "☕", "🎀")
  var selectedEmoji by remember { mutableStateOf("💕") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = PinkLightBackground,
    title = {
      Text(
        text = "Share a Story",
        style = MaterialTheme.typography.titleLarge,
        color = PrimaryText,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "Pick a mood and share a quick update with your Fluentgram contacts.",
          style = MaterialTheme.typography.bodySmall,
          color = SecondaryText,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          emojis.forEach { emoji ->
            FilterChip(
              selected = selectedEmoji == emoji,
              onClick = { selectedEmoji = emoji },
              label = { Text(emoji, fontSize = 16.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = PinkSecondaryBackground,
              ),
            )
          }
        }
        OutlinedTextField(
          value = caption,
          onValueChange = { caption = it },
          label = { Text("Story caption") },
          placeholder = { Text("Enjoying the pink liquid glass vibe ✨") },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_story_caption_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onPublish(caption, selectedEmoji) },
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
        modifier = Modifier.testTag("publish_story_button"),
      ) {
        Text("Post Story", color = Color.White)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = SecondaryText)
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortFilterBottomSheet(
  currentSort: ChatSortMode,
  onSelectSort: (ChatSortMode) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = PinkMainBackground,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Sort & Filter Chats",
        style = MaterialTheme.typography.titleLarge,
        color = PrimaryText,
      )
      ChatSortMode.entries.forEach { mode ->
        val selected = mode == currentSort
        LiquidGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sort_mode_${mode.name}"),
          shape = RoundedCornerShape(20.dp),
          onClick = { onSelectSort(mode) },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = mode.label,
              style = MaterialTheme.typography.titleMedium,
              color = if (selected) PrimaryPink else PrimaryText,
              modifier = Modifier.weight(1f),
            )
            if (selected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = PrimaryPink,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuBottomSheet(
  displayName: String,
  username: String,
  accounts: List<AccountProfile>,
  activeAccountId: String,
  onSelectAccount: (String) -> Unit,
  onAddAccount: () -> Unit,
  onDismiss: () -> Unit,
  onNewMessage: () -> Unit,
  onOpenSavedMessages: () -> Unit,
  onNavigateTab: (BottomNavTab) -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = PinkMainBackground,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = displayName,
        style = MaterialTheme.typography.titleLarge,
        color = PrimaryText,
      )
      Text(
        text = "$username • Fluentgram Multi-Account",
        style = MaterialTheme.typography.bodySmall,
        color = SecondaryText,
      )

      // Account Switcher List
      accounts.forEach { account ->
        val isActive = account.id == activeAccountId
        val initials = account.displayName.split(" ").filter { it.isNotBlank() }.take(2)
          .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifEmpty { "TG" }
        LiquidGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("menu_account_${account.id}"),
          shape = RoundedCornerShape(20.dp),
          onClick = { onSelectAccount(account.id) },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FluentgramAvatar(
              avatarStyle = AvatarStyle(AvatarKind.MONOGRAM, SecondaryPink, PrimaryPink, initials),
              size = 38.dp,
              isOnline = isActive,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = account.displayName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText,
              )
              Text(
                text = listOf(account.username, account.phone).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
              )
            }
            if (isActive) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Active account",
                tint = PrimaryPink,
              )
            }
          }
        }
      }

      MenuActionTile(Icons.Rounded.PersonAdd, "Add Another Account", onClick = onAddAccount)
      MenuActionTile(Icons.Rounded.Edit, "New Message or Group", onClick = {
        onDismiss()
        onNewMessage()
      })
      MenuActionTile(Icons.Rounded.Bookmark, "Saved Messages", onClick = {
        onDismiss()
        onOpenSavedMessages()
      })
      MenuActionTile(Icons.Rounded.Group, "Contacts", onClick = {
        onDismiss()
        onNavigateTab(BottomNavTab.CONTACTS)
      })
      MenuActionTile(Icons.Rounded.Call, "Recent Calls", onClick = {
        onDismiss()
        onNavigateTab(BottomNavTab.CALLS)
      })
      MenuActionTile(Icons.Rounded.Settings, "Settings", onClick = {
        onDismiss()
        onNavigateTab(BottomNavTab.SETTINGS)
      })
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
fun AddAccountDialog(
  onDismiss: () -> Unit,
  onCreateDemoAccount: (String, String, String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var username by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = PinkLightBackground,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Add, contentDescription = null, tint = PrimaryPink)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Add Account", color = PrimaryText, fontWeight = FontWeight.Bold)
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Create an additional local account profile. To connect live Telegram accounts, add TELEGRAM_API_ID and TELEGRAM_API_HASH in AI Studio Secrets.",
          style = MaterialTheme.typography.bodySmall,
          color = SecondaryText,
        )
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Display Name") },
          placeholder = { Text("e.g. Work Account") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("add_account_name_input"),
        )
        OutlinedTextField(
          value = username,
          onValueChange = { username = it },
          label = { Text("Username") },
          placeholder = { Text("@workaccount") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("add_account_username_input"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone Number") },
          placeholder = { Text("+1 555 014 8820") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("add_account_phone_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onCreateDemoAccount(name, username, phone) },
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
        modifier = Modifier.testTag("confirm_add_account_button"),
      ) {
        Text("Add Account", color = Color.White)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = SecondaryText)
      }
    },
  )
}

@Composable
private fun MenuActionTile(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
) {
  LiquidGlassCard(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    onClick = onClick,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(PinkSecondaryBackground),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = PrimaryPink,
          modifier = Modifier.size(19.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        color = PrimaryText,
      )
    }
  }
}

@Composable
fun ActiveCallDialog(
  contact: ContactItem,
  isVideo: Boolean,
  onHangUp: () -> Unit,
) {
  var isMuted by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onHangUp,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(SecondaryPink, PrimaryPink, PurpleAccent)
          )
        )
        .windowInsetsPadding(WindowInsets.statusBars)
        .navigationBarsPadding()
        .padding(24.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Spacer(modifier = Modifier.height(24.dp))
          Text(
            text = if (isVideo) "Fluentgram Video Call" else "Fluentgram Voice Call",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.88f),
          )
          Spacer(modifier = Modifier.height(28.dp))
          FluentgramAvatar(
            avatarStyle = contact.avatarStyle,
            size = 110.dp,
            isOnline = true,
          )
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = contact.name,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Ringing... End-to-End Encrypted",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.88f),
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(24.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(bottom = 28.dp),
        ) {
          Box(
            modifier = Modifier
              .size(58.dp)
              .clip(CircleShape)
              .background(if (isMuted) Color.White else Color.White.copy(alpha = 0.24f))
              .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
              .clickable { isMuted = !isMuted },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.MicOff,
              contentDescription = "Mute microphone",
              tint = if (isMuted) PrimaryPink else Color.White,
            )
          }

          Box(
            modifier = Modifier
              .size(66.dp)
              .clip(CircleShape)
              .background(DangerRed)
              .border(1.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
              .clickable(onClick = onHangUp)
              .testTag("hang_up_call_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CallEnd,
              contentDescription = "End call",
              tint = Color.White,
              modifier = Modifier.size(30.dp),
            )
          }

          if (isVideo) {
            Box(
              modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.24f))
                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Videocam,
                contentDescription = "Video active",
                tint = Color.White,
              )
            }
          }
        }
      }
    }
  }
}
