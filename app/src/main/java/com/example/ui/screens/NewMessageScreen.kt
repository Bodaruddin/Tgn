package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ContactItem
import com.example.ui.components.ChatSearchBar
import com.example.ui.components.FluentgramAvatar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.GlassBorderPink
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryPink
import com.example.ui.theme.SecondaryText

@Composable
fun NewMessageScreen(
  contacts: List<ContactItem>,
  onBack: () -> Unit,
  onSelectContact: (ContactItem) -> Unit,
  onCreateGroup: (String, List<ContactItem>) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var isGroupMode by remember { mutableStateOf(false) }
  var groupTitle by remember { mutableStateOf("") }
  val selectedMembers = remember { mutableStateListOf<ContactItem>() }

  val filteredContacts = remember(contacts, searchQuery) {
    if (searchQuery.isBlank()) contacts
    else contacts.filter {
      it.name.contains(searchQuery, ignoreCase = true) ||
        it.username.contains(searchQuery, ignoreCase = true)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .navigationBarsPadding(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("new_message_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = PrimaryText,
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isGroupMode) "New Group" else "New Message",
            style = MaterialTheme.typography.titleLarge,
            color = PrimaryText,
          )
          Text(
            text = if (isGroupMode) "${selectedMembers.size} selected" else "Select a Telegram contact",
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText,
          )
        }
      }

      ChatSearchBar(
        query = searchQuery,
        onQueryChange = { searchQuery = it },
        onFilterClick = { isGroupMode = !isGroupMode },
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Toggle New Group card
      LiquidGlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .testTag("toggle_new_group_card"),
        shape = RoundedCornerShape(22.dp),
        onClick = {
          isGroupMode = !isGroupMode
          if (!isGroupMode) selectedMembers.clear()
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
              .size(44.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(listOf(SecondaryPink, PrimaryPink))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.GroupAdd,
              contentDescription = null,
              tint = Color.White,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isGroupMode) "Switch to Direct Message" else "Create New Group",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = PrimaryText,
            )
            Text(
              text = if (isGroupMode) "Tap a contact to start a 1-on-1 chat" else "Select multiple contacts for a group",
              style = MaterialTheme.typography.bodySmall,
              color = SecondaryText,
            )
          }
        }
      }

      AnimatedVisibility(visible = isGroupMode) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
          OutlinedTextField(
            value = groupTitle,
            onValueChange = { groupTitle = it },
            label = { Text("Group Name") },
            placeholder = { Text("e.g. Weekend Design Club 💕") },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = PrimaryPink,
              unfocusedBorderColor = GlassBorderPink,
              focusedContainerColor = Color.White.copy(alpha = 0.72f),
              unfocusedContainerColor = Color.White.copy(alpha = 0.56f),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("new_group_title_input"),
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(filteredContacts, key = { it.id }) { contact ->
          val isSelected = selectedMembers.any { it.id == contact.id }
          LiquidGlassCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("new_message_contact_${contact.id}"),
            shape = RoundedCornerShape(22.dp),
            onClick = {
              if (isGroupMode) {
                if (isSelected) selectedMembers.removeAll { it.id == contact.id }
                else selectedMembers.add(contact)
              } else {
                onSelectContact(contact)
              }
            },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FluentgramAvatar(
                avatarStyle = contact.avatarStyle,
                size = 48.dp,
                isOnline = contact.isOnline,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText,
                  )
                  if (contact.isVerified) {
                    Spacer(modifier = Modifier.width(5.dp))
                    VerifiedBadge(size = 14.dp)
                  }
                }
                Text(
                  text = "${contact.username} • ${contact.lastSeen}",
                  style = MaterialTheme.typography.bodySmall,
                  color = if (contact.isOnline) OnlineGreen else SecondaryText,
                )
              }
              if (isGroupMode) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) PrimaryPink else Color.White.copy(alpha = 0.6f))
                    .border(1.5.dp, if (isSelected) PrimaryPink else SecondaryText, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Selected",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      AnimatedVisibility(visible = isGroupMode && selectedMembers.isNotEmpty()) {
        Button(
          onClick = { onCreateGroup(groupTitle, selectedMembers.toList()) },
          colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
          shape = RoundedCornerShape(24.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(52.dp)
            .testTag("create_group_confirm_button"),
        ) {
          Text(
            text = "Create Group (${selectedMembers.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }
    }
  }
}
