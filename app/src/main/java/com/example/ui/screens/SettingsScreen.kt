package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.AccountProfile
import com.example.data.AvatarKind
import com.example.data.AvatarStyle
import com.example.data.UserSettings
import com.example.ui.components.FluentgramAvatar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PinkLightBackground
import com.example.ui.theme.PinkSecondaryBackground
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SecondaryPink
import com.example.ui.theme.SecondaryText

@Composable
fun SettingsScreen(
  settings: UserSettings,
  accounts: List<AccountProfile>,
  activeAccountId: String,
  isDemoMode: Boolean,
  hasApiCredentials: Boolean,
  onSelectAccount: (String) -> Unit,
  onAddAccount: () -> Unit,
  onRemoveAccount: (String) -> Unit,
  onConnectTelegram: () -> Unit,
  onLogOutTelegram: () -> Unit,
  onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
  onOpenSavedMessages: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditProfile by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 10.dp,
        bottom = 112.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = "Settings",
          style = MaterialTheme.typography.headlineMedium,
          color = PrimaryText,
          modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
        )
      }

      // Profile Glass Card
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(26.dp),
          onClick = { showEditProfile = true },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FluentgramAvatar(
              avatarStyle = AvatarStyle(AvatarKind.SELF_PORTRAIT, SecondaryPink, PrimaryPink, "AS"),
              size = 64.dp,
              isOnline = settings.showOnlineStatus,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = settings.displayName,
                  style = MaterialTheme.typography.titleLarge,
                  color = PrimaryText,
                )
                Spacer(modifier = Modifier.width(6.dp))
                VerifiedBadge(size = 16.dp)
              }
              Text(
                text = "${settings.username} • ${settings.phone}",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = settings.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryPink,
              )
            }
            IconButton(
              onClick = { showEditProfile = true },
              modifier = Modifier.testTag("edit_profile_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Edit profile",
                tint = PrimaryPink,
              )
            }
          }
        }
      }

      // TDLib Connection Status Pill
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(OnlineGreen)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = settings.tdLibStatus,
              style = MaterialTheme.typography.titleSmall,
              color = PrimaryText,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = if (isDemoMode) "Demo Mode" else "Live TDLib",
              style = MaterialTheme.typography.bodySmall,
              color = SecondaryText,
            )
          }
        }
      }

      // Multi-Account Switcher Card
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Accounts (${accounts.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText,
                modifier = Modifier.weight(1f),
              )
              TextButton(
                onClick = onAddAccount,
                modifier = Modifier.testTag("settings_add_account_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PersonAdd,
                  contentDescription = null,
                  tint = PrimaryPink,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Account", color = PrimaryPink, fontWeight = FontWeight.SemiBold)
              }
            }

            accounts.forEach { account ->
              val isActive = account.id == activeAccountId
              val initials = account.displayName.split(" ").filter { it.isNotBlank() }.take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifEmpty { "TG" }
              LiquidGlassCard(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_account_${account.id}"),
                shape = RoundedCornerShape(18.dp),
                containerAlpha = if (isActive) 0.90f else 0.65f,
                onClick = { onSelectAccount(account.id) },
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  FluentgramAvatar(
                    avatarStyle = AvatarStyle(AvatarKind.MONOGRAM, SecondaryPink, PrimaryPink, initials),
                    size = 38.dp,
                    isOnline = isActive,
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = account.displayName,
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = PrimaryText,
                    )
                    Text(
                      text = listOf(account.username, if (account.isDemo) "Demo" else "Live")
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                      style = MaterialTheme.typography.bodySmall,
                      color = SecondaryText,
                    )
                  }
                  if (isActive) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Active",
                      tint = PrimaryPink,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  if (accounts.size > 1) {
                    IconButton(
                      onClick = { onRemoveAccount(account.id) },
                      modifier = Modifier.testTag("remove_account_${account.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove ${account.displayName}",
                        tint = SecondaryText,
                        modifier = Modifier.size(19.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Connect / Logout Telegram Account Card
      item {
        LiquidGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_telegram_account_card"),
          shape = RoundedCornerShape(22.dp),
          onClick = {
            if (isDemoMode) onConnectTelegram() else onLogOutTelegram()
          },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(SecondaryPink, PrimaryPink))),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.PhoneAndroid,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isDemoMode) "Sign In / Create Telegram Account" else "Sign Out Current Account",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText,
              )
              Text(
                text = when {
                  !hasApiCredentials -> "Set TELEGRAM_API_ID & TELEGRAM_API_HASH in AI Studio Secrets"
                  isDemoMode -> "Connect with your phone number & verification code"
                  else -> "End active TDLib session for ${settings.displayName}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
              )
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = null,
              tint = SecondaryText,
            )
          }
        }
      }

      // Saved Messages Quick Link
      item {
        LiquidGlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_saved_messages_card"),
          shape = RoundedCornerShape(22.dp),
          onClick = onOpenSavedMessages,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PurpleAccent, PrimaryPink))),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Saved Messages",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = PrimaryText,
              )
              Text(
                text = "Bookmarks, voice notes, and drafts",
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
              )
            }
            Icon(
              imageVector = Icons.Rounded.ChevronRight,
              contentDescription = null,
              tint = SecondaryText,
            )
          }
        }
      }

      // Preferences toggles
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(modifier = Modifier.padding(vertical = 6.dp)) {
            SettingToggleRow(
              icon = Icons.Rounded.NotificationsActive,
              title = "Push Notifications",
              subtitle = "Real-time message and story alerts",
              checked = settings.notificationsEnabled,
              onCheckedChange = { enabled ->
                onUpdateSettings { it.copy(notificationsEnabled = enabled) }
              },
              tag = "toggle_notifications",
            )
            SettingToggleRow(
              icon = Icons.Rounded.VolumeUp,
              title = "In-App Sounds",
              subtitle = "Soft chime when sending or receiving",
              checked = settings.inAppSoundsEnabled,
              onCheckedChange = { enabled ->
                onUpdateSettings { it.copy(inAppSoundsEnabled = enabled) }
              },
              tag = "toggle_sounds",
            )
            SettingToggleRow(
              icon = Icons.Rounded.AutoAwesome,
              title = "Liquid Glass Glow",
              subtitle = "Luminous pink specular card highlights",
              checked = settings.liquidGlassGlowEnabled,
              onCheckedChange = { enabled ->
                onUpdateSettings { it.copy(liquidGlassGlowEnabled = enabled) }
              },
              tag = "toggle_glass_glow",
            )
            SettingToggleRow(
              icon = Icons.Rounded.Visibility,
              title = "Show Online Indicator",
              subtitle = "Share active green status dot",
              checked = settings.showOnlineStatus,
              onCheckedChange = { enabled ->
                onUpdateSettings { it.copy(showOnlineStatus = enabled) }
              },
              tag = "toggle_online_status",
            )
            SettingToggleRow(
              icon = Icons.Rounded.Lock,
              title = "Passcode & Biometric Lock",
              subtitle = "Protect local Telegram session",
              checked = settings.passcodeLockEnabled,
              onCheckedChange = { enabled ->
                onUpdateSettings { it.copy(passcodeLockEnabled = enabled) }
              },
              tag = "toggle_passcode",
            )
          }
        }
      }
    }
  }

  if (showEditProfile) {
    var nameInput by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var bioInput by remember(settings.bio) { mutableStateOf(settings.bio) }
    AlertDialog(
      onDismissRequest = { showEditProfile = false },
      containerColor = PinkLightBackground,
      title = {
        Text("Edit Profile", color = PrimaryText, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Display Name") },
            singleLine = true,
          )
          OutlinedTextField(
            value = bioInput,
            onValueChange = { bioInput = it },
            label = { Text("Header Tagline / Bio") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateSettings {
              it.copy(
                displayName = nameInput.trim().ifEmpty { it.displayName },
                bio = bioInput.trim().ifEmpty { it.bio },
              )
            }
            showEditProfile = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
        ) {
          Text("Save", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditProfile = false }) {
          Text("Cancel", color = SecondaryText)
        }
      },
    )
  }
}

@Composable
private fun SettingToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(PinkSecondaryBackground),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = PrimaryPink,
        modifier = Modifier.size(20.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = PrimaryText,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = SecondaryText,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(tag),
      colors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = PrimaryPink,
        uncheckedThumbColor = SecondaryText,
        uncheckedTrackColor = PinkSecondaryBackground,
      ),
    )
  }
}
