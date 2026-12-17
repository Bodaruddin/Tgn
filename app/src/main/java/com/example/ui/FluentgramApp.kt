package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AvatarKind
import com.example.data.AvatarStyle
import com.example.data.BottomNavTab
import com.example.data.ContactItem
import com.example.data.InMemoryTdLibRepository
import com.example.ui.components.ComposeMessageButton
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassBottomNavigation
import com.example.ui.screens.ActiveCallDialog
import com.example.ui.screens.AddAccountDialog
import com.example.ui.screens.AddStoryDialog
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatsDashboardScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.MainMenuBottomSheet
import com.example.ui.screens.NewMessageScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SortFilterBottomSheet
import com.example.ui.screens.StoryViewerOverlay
import com.example.ui.screens.TelegramAuthScreen
import com.example.ui.theme.PrimaryPink
import com.example.ui.theme.SecondaryPink

private const val ROUTE_HOME = "home"
private const val ROUTE_NEW_MESSAGE = "new_message"
private const val ROUTE_CONVERSATION = "conversation/{chatId}"

private fun conversationRoute(chatId: Long) = "conversation/$chatId"

@Composable
fun FluentgramApp(
  viewModel: FluentgramViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val navController = rememberNavController()

  LiquidGlassBackground {
    if (uiState.showAuthGate) {
      if (uiState.canCancelAuth) {
        BackHandler { viewModel.cancelAddAccount() }
      }
      TelegramAuthScreen(
        authState = uiState.authUiState,
        canCancel = uiState.canCancelAuth,
        onCancel = viewModel::cancelAddAccount,
        onSubmitPhone = viewModel::submitPhoneNumber,
        onSubmitCode = viewModel::submitAuthCode,
        onSubmitRegistration = viewModel::submitRegistration,
        onSubmitPassword = viewModel::submitPassword,
        onContinueDemo = viewModel::continueInDemoMode,
      )
      return@LiquidGlassBackground
    }

    NavHost(
      navController = navController,
      startDestination = ROUTE_HOME,
      modifier = Modifier.fillMaxSize(),
    ) {
      composable(
        route = ROUTE_HOME,
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(180)) },
      ) {
        if (uiState.selectedTab != BottomNavTab.CHATS) {
          BackHandler {
            viewModel.onSelectTab(BottomNavTab.CHATS)
          }
        }

        Box(modifier = Modifier.fillMaxSize()) {
          Crossfade(
            targetState = uiState.selectedTab,
            animationSpec = tween(220),
            label = "BottomTabCrossfade",
          ) { tab ->
            when (tab) {
              BottomNavTab.CHATS -> ChatsDashboardScreen(
                uiState = uiState,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onSelectFilter = viewModel::onSelectFilter,
                onChatClick = { chat ->
                  viewModel.markChatRead(chat.id)
                  navController.navigate(conversationRoute(chat.id))
                },
                onStoryClick = viewModel::openStory,
                onCameraClick = { viewModel.setShowAddStoryDialog(true) },
                onMenuClick = { viewModel.setShowMenuSheet(true) },
                onSearchFilterClick = { viewModel.setShowFilterSheet(true) },
              )

              BottomNavTab.CONTACTS -> ContactsScreen(
                contacts = uiState.contacts,
                onMessageContact = { contact ->
                  val chatId = viewModel.openOrCreateChatWithContact(contact)
                  navController.navigate(conversationRoute(chatId))
                },
                onCallContact = { contact, isVideo ->
                  viewModel.startCall(contact, isVideo)
                },
              )

              BottomNavTab.CALLS -> CallsScreen(
                calls = uiState.calls,
                contacts = uiState.contacts,
                onStartCall = { contact, isVideo ->
                  viewModel.startCall(contact, isVideo)
                },
              )

              BottomNavTab.SETTINGS -> SettingsScreen(
                settings = uiState.userSettings,
                accounts = uiState.accounts,
                activeAccountId = uiState.activeAccountId,
                isDemoMode = uiState.isDemoMode,
                hasApiCredentials = uiState.authUiState.hasApiCredentials,
                onSelectAccount = viewModel::switchAccount,
                onAddAccount = viewModel::startAddAccount,
                onRemoveAccount = viewModel::removeAccount,
                onConnectTelegram = viewModel::openTelegramLogin,
                onLogOutTelegram = viewModel::logOutTelegram,
                onUpdateSettings = viewModel::updateSettings,
                onOpenSavedMessages = {
                  navController.navigate(conversationRoute(InMemoryTdLibRepository.SAVED_MESSAGES_CHAT_ID))
                },
              )
            }
          }

          if (uiState.selectedTab == BottomNavTab.CHATS) {
            ComposeMessageButton(
              onClick = { navController.navigate(ROUTE_NEW_MESSAGE) },
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 92.dp),
            )
          }

          LiquidGlassBottomNavigation(
            selectedTab = uiState.selectedTab,
            onSelectTab = viewModel::onSelectTab,
            modifier = Modifier.align(Alignment.BottomCenter),
          )
        }
      }

      composable(
        route = ROUTE_NEW_MESSAGE,
        enterTransition = { slideInVertically(tween(260)) { it / 4 } + fadeIn(tween(220)) },
        exitTransition = { slideOutVertically(tween(220)) { it / 4 } + fadeOut(tween(180)) },
      ) {
        NewMessageScreen(
          contacts = uiState.contacts,
          onBack = { navController.popBackStack() },
          onSelectContact = { contact ->
            val chatId = viewModel.openOrCreateChatWithContact(contact)
            navController.navigate(conversationRoute(chatId)) {
              popUpTo(ROUTE_HOME)
            }
          },
          onCreateGroup = { title, members ->
            val chatId = viewModel.createGroupChat(title, members)
            navController.navigate(conversationRoute(chatId)) {
              popUpTo(ROUTE_HOME)
            }
          },
        )
      }

      composable(
        route = ROUTE_CONVERSATION,
        arguments = listOf(navArgument("chatId") { type = NavType.LongType }),
        enterTransition = { slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)) },
        exitTransition = { slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(180)) },
      ) { backStackEntry ->
        val chatId = backStackEntry.arguments?.getLong("chatId") ?: return@composable
        val chat = viewModel.getChatById(chatId)
          ?: uiState.visibleChats.firstOrNull { it.id == chatId }
          ?: uiState.savedMessagesChat?.takeIf { it.id == chatId }

        LaunchedEffect(chatId) {
          viewModel.markChatRead(chatId)
        }

        val messages by viewModel.observeMessages(chatId).collectAsStateWithLifecycle(initialValue = emptyList())

        if (chat != null) {
          ConversationScreen(
            chat = chat,
            messages = messages,
            onBack = { navController.popBackStack() },
            onSendMessage = { text, replyPreview ->
              viewModel.sendMessage(chatId, text, replyPreview)
            },
            onSendVoiceNote = {
              viewModel.sendVoiceNote(chatId, "0:12")
            },
            onTogglePin = { viewModel.togglePinChat(chatId) },
            onToggleMute = { viewModel.toggleMuteChat(chatId) },
            onStartCall = {
              val contact = uiState.contacts.firstOrNull { it.name.equals(chat.title, ignoreCase = true) }
                ?: ContactItem(
                  id = chat.id,
                  name = chat.title,
                  username = "@${chat.title.lowercase().replace(" ", "")}",
                  phone = "",
                  bio = "",
                  avatarStyle = AvatarStyle(AvatarKind.MONOGRAM, SecondaryPink, PrimaryPink, chat.title.take(2)),
                  isOnline = chat.isOnline,
                  lastSeen = "online",
                )
              viewModel.startCall(contact, isVideo = false)
            },
          )
        }
      }
    }

    // Overlays & Sheets
    uiState.activeStory?.let { story ->
      StoryViewerOverlay(
        story = story,
        onDismiss = viewModel::closeStory,
      )
    }

    if (uiState.showAddStoryDialog) {
      AddStoryDialog(
        onDismiss = { viewModel.setShowAddStoryDialog(false) },
        onPublish = viewModel::publishStory,
      )
    }

    if (uiState.showFilterSheet) {
      SortFilterBottomSheet(
        currentSort = uiState.sortMode,
        onSelectSort = viewModel::onSelectSortMode,
        onDismiss = { viewModel.setShowFilterSheet(false) },
      )
    }

    if (uiState.showMenuSheet) {
      MainMenuBottomSheet(
        displayName = uiState.userSettings.displayName,
        username = uiState.userSettings.username,
        accounts = uiState.accounts,
        activeAccountId = uiState.activeAccountId,
        onSelectAccount = viewModel::switchAccount,
        onAddAccount = viewModel::startAddAccount,
        onDismiss = { viewModel.setShowMenuSheet(false) },
        onNewMessage = { navController.navigate(ROUTE_NEW_MESSAGE) },
        onOpenSavedMessages = {
          navController.navigate(conversationRoute(InMemoryTdLibRepository.SAVED_MESSAGES_CHAT_ID))
        },
        onNavigateTab = viewModel::onSelectTab,
      )
    }

    if (uiState.showAddAccountDialog) {
      AddAccountDialog(
        onDismiss = { viewModel.setShowAddAccountDialog(false) },
        onCreateDemoAccount = viewModel::createDemoAccount,
      )
    }

    uiState.activeCallContact?.let { callContact ->
      ActiveCallDialog(
        contact = callContact,
        isVideo = uiState.activeCallIsVideo,
        onHangUp = viewModel::endActiveCall,
      )
    }
  }
}
