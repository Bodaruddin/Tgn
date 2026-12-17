package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ChatFilter
import com.example.data.ChatSummary
import com.example.data.StoryItem
import com.example.ui.DashboardUiState
import com.example.ui.components.ChatFilterChips
import com.example.ui.components.ChatListItem
import com.example.ui.components.ChatSearchBar
import com.example.ui.components.FluentgramHeader
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.SavedMessagesItem
import com.example.ui.components.StoriesSection
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText

@Composable
fun ChatsDashboardScreen(
  uiState: DashboardUiState,
  onSearchQueryChange: (String) -> Unit,
  onSelectFilter: (ChatFilter) -> Unit,
  onChatClick: (ChatSummary) -> Unit,
  onStoryClick: (StoryItem) -> Unit,
  onCameraClick: () -> Unit,
  onMenuClick: () -> Unit,
  onSearchFilterClick: () -> Unit,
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
      FluentgramHeader(
        subtitle = uiState.userSettings.bio,
        onCameraClick = onCameraClick,
        onMenuClick = onMenuClick,
      )

      Spacer(modifier = Modifier.height(6.dp))

      ChatSearchBar(
        query = uiState.searchQuery,
        onQueryChange = onSearchQueryChange,
        onFilterClick = onSearchFilterClick,
      )

      Spacer(modifier = Modifier.height(14.dp))

      StoriesSection(
        stories = uiState.stories,
        onStoryClick = onStoryClick,
      )

      Spacer(modifier = Modifier.height(12.dp))

      ChatFilterChips(
        selectedFilter = uiState.selectedFilter,
        allChatsCount = uiState.allChatsUnreadBadge,
        unreadCount = uiState.unreadFilterCount,
        onSelectFilter = onSelectFilter,
      )

      Spacer(modifier = Modifier.height(10.dp))

      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentPadding = PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 2.dp,
          bottom = 112.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (uiState.visibleChats.isEmpty() && uiState.savedMessagesChat == null) {
          item(key = "empty_chats") {
            AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
              LiquidGlassCard(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 18.dp),
                shape = RoundedCornerShape(24.dp),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Forum,
                    contentDescription = null,
                    tint = PrimaryPink,
                    modifier = Modifier.size(40.dp),
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "No matching conversations",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryText,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Try a different search term or switch chat filter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryText,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        } else {
          items(uiState.visibleChats, key = { it.id }) { chat ->
            ChatListItem(
              chat = chat,
              onClick = { onChatClick(chat) },
              modifier = Modifier.animateItem(),
            )
          }

          uiState.savedMessagesChat?.let { savedChat ->
            item(key = savedChat.id) {
              SavedMessagesItem(
                chat = savedChat,
                onClick = { onChatClick(savedChat) },
                modifier = Modifier.animateItem(),
              )
            }
          }
        }
      }
    }
  }
}
