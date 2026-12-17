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
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CallDirection
import com.example.data.CallLogItem
import com.example.data.ContactItem
import com.example.ui.components.FluentgramAvatar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText

@Composable
fun CallsScreen(
  calls: List<CallLogItem>,
  contacts: List<ContactItem>,
  onStartCall: (ContactItem, Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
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
          text = "Calls",
          style = MaterialTheme.typography.headlineMedium,
          color = PrimaryText,
        )
        Text(
          text = "Encrypted Telegram voice & video history",
          style = MaterialTheme.typography.bodySmall,
          color = SecondaryText,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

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
        items(calls, key = { it.id }) { call ->
          val matchedContact = contacts.firstOrNull { it.id == call.contactId }
            ?: ContactItem(
              id = call.contactId,
              name = call.contactName,
              username = "@${call.contactName.lowercase().replace(" ", "")}",
              phone = "",
              bio = "",
              avatarStyle = call.avatarStyle,
              isOnline = true,
              lastSeen = "online",
            )

          LiquidGlassCard(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("call_log_${call.id}"),
            shape = RoundedCornerShape(24.dp),
            onClick = { onStartCall(matchedContact, call.isVideo) },
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FluentgramAvatar(
                avatarStyle = call.avatarStyle,
                size = 50.dp,
                isOnline = matchedContact.isOnline,
              )

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = call.contactName,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (call.direction == CallDirection.MISSED) DangerRed else PrimaryText,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  val (dirIcon, dirTint) = when (call.direction) {
                    CallDirection.INCOMING -> Icons.AutoMirrored.Rounded.CallReceived to OnlineGreen
                    CallDirection.OUTGOING -> Icons.AutoMirrored.Rounded.CallMade to PrimaryPink
                    CallDirection.MISSED -> Icons.AutoMirrored.Rounded.CallMissed to DangerRed
                  }
                  Icon(
                    imageVector = dirIcon,
                    contentDescription = call.direction.name,
                    tint = dirTint,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text = "${call.duration} • ${call.timestamp}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                  )
                }
              }

              IconButton(
                onClick = { onStartCall(matchedContact, call.isVideo) },
                modifier = Modifier.testTag("redial_call_${call.id}"),
              ) {
                Icon(
                  imageVector = if (call.isVideo) Icons.Rounded.Videocam else Icons.Rounded.Call,
                  contentDescription = "Call ${call.contactName}",
                  tint = PrimaryPink,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
