package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ContactItem
import com.example.ui.components.ChatSearchBar
import com.example.ui.components.FluentgramAvatar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.SecondaryText

@Composable
fun ContactsScreen(
  contacts: List<ContactItem>,
  onMessageContact: (ContactItem) -> Unit,
  onCallContact: (ContactItem, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var query by remember { mutableStateOf("") }
  var onlineOnly by remember { mutableStateOf(false) }

  val visibleContacts = remember(contacts, query, onlineOnly) {
    contacts.filter { contact ->
      val matchesQuery = query.isBlank() ||
        contact.name.contains(query, ignoreCase = true) ||
        contact.username.contains(query, ignoreCase = true)
      val matchesOnline = !onlineOnly || contact.isOnline
      matchesQuery && matchesOnline
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
    ) {
      Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
        Text(
          text = "Contacts",
          style = MaterialTheme.typography.headlineMedium,
          color = PrimaryText,
        )
        Text(
          text = if (onlineOnly) "Showing online contacts" else "${contacts.size} synced Telegram contacts",
          style = MaterialTheme.typography.bodySmall,
          color = SecondaryText,
        )
      }

      ChatSearchBar(
        query = query,
        onQueryChange = { query = it },
        onFilterClick = { onlineOnly = !onlineOnly },
      )

      Spacer(modifier = Modifier.height(12.dp))

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentPadding = PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 4.dp,
          bottom = 112.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(visibleContacts, key = { it.id }) { contact ->
          LiquidGlassCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("contact_card_${contact.id}"),
            shape = RoundedCornerShape(24.dp),
            onClick = { onMessageContact(contact) },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FluentgramAvatar(
                avatarStyle = contact.avatarStyle,
                size = 50.dp,
                isOnline = contact.isOnline,
              )

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (contact.isVerified) {
                    Spacer(modifier = Modifier.width(5.dp))
                    VerifiedBadge(size = 15.dp)
                  }
                }
                Text(
                  text = contact.lastSeen,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = if (contact.isOnline) OnlineGreen else SecondaryText,
                )
                Text(
                  text = contact.bio,
                  style = MaterialTheme.typography.bodySmall,
                  color = SecondaryText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              IconButton(
                onClick = { onMessageContact(contact) },
                modifier = Modifier.testTag("contact_chat_btn_${contact.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ChatBubbleOutline,
                  contentDescription = "Message ${contact.name}",
                  tint = PrimaryPink,
                  modifier = Modifier.size(20.dp),
                )
              }

              IconButton(
                onClick = { onCallContact(contact, false) },
                modifier = Modifier.testTag("contact_call_btn_${contact.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Call,
                  contentDescription = "Voice call ${contact.name}",
                  tint = PurpleAccent,
                  modifier = Modifier.size(20.dp),
                )
              }

              IconButton(
                onClick = { onCallContact(contact, true) },
                modifier = Modifier.testTag("contact_video_btn_${contact.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Videocam,
                  contentDescription = "Video call ${contact.name}",
                  tint = PrimaryPink,
                  modifier = Modifier.size(21.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
