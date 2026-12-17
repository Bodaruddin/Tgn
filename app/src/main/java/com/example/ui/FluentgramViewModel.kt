package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BottomNavTab
import com.example.data.CallLogItem
import com.example.data.ChatFilter
import com.example.data.ChatMessage
import com.example.data.ChatSortMode
import com.example.data.ChatSummary
import com.example.data.ChatType
import com.example.data.ContactItem
import com.example.data.InMemoryTdLibRepository
import com.example.data.StoryItem
import com.example.data.TdLibRepository
import com.example.data.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class DashboardUiState(
  val searchQuery: String = "",
  val selectedFilter: ChatFilter = ChatFilter.ALL_CHATS,
  val sortMode: ChatSortMode = ChatSortMode.DEFAULT,
  val selectedTab: BottomNavTab = BottomNavTab.CHATS,
  val visibleChats: List<ChatSummary> = emptyList(),
  val savedMessagesChat: ChatSummary? = null,
  val allChatsUnreadBadge: Int = 12,
  val unreadFilterCount: Int = 8,
  val stories: List<StoryItem> = emptyList(),
  val contacts: List<ContactItem> = emptyList(),
  val calls: List<CallLogItem> = emptyList(),
  val userSettings: UserSettings = UserSettings(),
  val activeStory: StoryItem? = null,
  val showAddStoryDialog: Boolean = false,
  val showFilterSheet: Boolean = false,
  val showMenuSheet: Boolean = false,
  val activeCallContact: ContactItem? = null,
  val activeCallIsVideo: Boolean = false,
)

class FluentgramViewModel(
  private val repository: TdLibRepository = InMemoryTdLibRepository(),
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedFilter = MutableStateFlow(ChatFilter.ALL_CHATS)
  private val sortMode = MutableStateFlow(ChatSortMode.DEFAULT)
  private val selectedTab = MutableStateFlow(BottomNavTab.CHATS)
  private val activeStory = MutableStateFlow<StoryItem?>(null)
  private val showAddStoryDialog = MutableStateFlow(false)
  private val showFilterSheet = MutableStateFlow(false)
  private val showMenuSheet = MutableStateFlow(false)
  private val activeCall = MutableStateFlow<Pair<ContactItem, Boolean>?>(null)

  val uiState: StateFlow<DashboardUiState> = combine(
    repository.chats,
    repository.stories,
    repository.contacts,
    repository.calls,
    repository.userSettings,
    searchQuery,
    selectedFilter,
    sortMode,
    selectedTab,
    activeStory,
    showAddStoryDialog,
    showFilterSheet,
    showMenuSheet,
    activeCall,
  ) { values ->
    @Suppress("UNCHECKED_CAST")
    val allChats = values[0] as List<ChatSummary>
    @Suppress("UNCHECKED_CAST")
    val stories = values[1] as List<StoryItem>
    @Suppress("UNCHECKED_CAST")
    val contacts = values[2] as List<ContactItem>
    @Suppress("UNCHECKED_CAST")
    val calls = values[3] as List<CallLogItem>
    val settings = values[4] as UserSettings
    val query = values[5] as String
    val filter = values[6] as ChatFilter
    val sort = values[7] as ChatSortMode
    val tab = values[8] as BottomNavTab
    val currentStory = values[9] as StoryItem?
    val addStoryVisible = values[10] as Boolean
    val filterVisible = values[11] as Boolean
    val menuVisible = values[12] as Boolean
    @Suppress("UNCHECKED_CAST")
    val callPair = values[13] as Pair<ContactItem, Boolean>?

    val savedMessages = allChats.firstOrNull { it.chatType == ChatType.SAVED_MESSAGES }
    val regularChats = allChats.filter { it.chatType != ChatType.SAVED_MESSAGES }

    val filteredByCategory = when (filter) {
      ChatFilter.ALL_CHATS -> regularChats
      ChatFilter.UNREAD -> regularChats.filter { it.unreadCount > 0 }
      ChatFilter.GROUPS -> regularChats.filter { it.chatType == ChatType.GROUP }
      ChatFilter.CHANNELS -> regularChats.filter { it.chatType == ChatType.CHANNEL }
    }

    val searched = if (query.isBlank()) {
      filteredByCategory
    } else {
      val q = query.trim().lowercase()
      filteredByCategory.filter {
        it.title.lowercase().contains(q) || it.lastMessagePreview.lowercase().contains(q)
      }
    }

    val sorted = when (sort) {
      ChatSortMode.DEFAULT -> searched.sortedWith(
        compareByDescending<ChatSummary> { it.isPinned }.thenBy { it.sortOrder }
      )
      ChatSortMode.UNREAD_FIRST -> searched.sortedWith(
        compareByDescending<ChatSummary> { it.unreadCount > 0 }.thenByDescending { it.unreadCount }
      )
      ChatSortMode.ALPHABETICAL -> searched.sortedBy { it.title.lowercase() }
    }

    val unreadChatsCount = regularChats.count { it.unreadCount > 0 }
    val totalChatsCount = regularChats.size

    DashboardUiState(
      searchQuery = query,
      selectedFilter = filter,
      sortMode = sort,
      selectedTab = tab,
      visibleChats = sorted,
      savedMessagesChat = if (query.isBlank() ||
        "saved messages".contains(query.trim().lowercase()) ||
        (savedMessages?.lastMessagePreview?.lowercase()?.contains(query.trim().lowercase()) == true)
      ) {
        if (filter == ChatFilter.ALL_CHATS) savedMessages else null
      } else null,
      allChatsUnreadBadge = totalChatsCount,
      unreadFilterCount = unreadChatsCount,
      stories = stories,
      contacts = contacts,
      calls = calls,
      userSettings = settings,
      activeStory = currentStory,
      showAddStoryDialog = addStoryVisible,
      showFilterSheet = filterVisible,
      showMenuSheet = menuVisible,
      activeCallContact = callPair?.first,
      activeCallIsVideo = callPair?.second ?: false,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = DashboardUiState(),
  )

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun onSelectFilter(filter: ChatFilter) {
    selectedFilter.value = filter
  }

  fun onSelectSortMode(mode: ChatSortMode) {
    sortMode.value = mode
    showFilterSheet.value = false
  }

  fun onSelectTab(tab: BottomNavTab) {
    selectedTab.value = tab
  }

  fun setShowFilterSheet(show: Boolean) {
    showFilterSheet.value = show
  }

  fun setShowMenuSheet(show: Boolean) {
    showMenuSheet.value = show
  }

  fun openStory(story: StoryItem) {
    if (story.isAddStory) {
      showAddStoryDialog.value = true
    } else if (story.slides.isNotEmpty()) {
      repository.markStoryViewed(story.id)
      activeStory.value = story
    } else {
      showAddStoryDialog.value = true
    }
  }

  fun closeStory() {
    activeStory.value = null
  }

  fun setShowAddStoryDialog(show: Boolean) {
    showAddStoryDialog.value = show
  }

  fun publishStory(caption: String, emoji: String) {
    repository.addUserStory(caption, emoji)
    showAddStoryDialog.value = false
  }

  fun getChatById(chatId: Long): ChatSummary? =
    repository.chats.value.firstOrNull { it.id == chatId }

  fun observeMessages(chatId: Long): Flow<List<ChatMessage>> =
    repository.observeMessages(chatId)

  fun markChatRead(chatId: Long) {
    repository.markChatRead(chatId)
  }

  fun sendMessage(chatId: Long, text: String, replyToPreview: String? = null) {
    repository.sendMessage(chatId, text, replyToPreview)
  }

  fun sendVoiceNote(chatId: Long, durationLabel: String) {
    repository.sendVoiceNote(chatId, durationLabel)
  }

  fun togglePinChat(chatId: Long) {
    repository.togglePinChat(chatId)
  }

  fun toggleMuteChat(chatId: Long) {
    repository.toggleMuteChat(chatId)
  }

  fun openOrCreateChatWithContact(contact: ContactItem): Long =
    repository.openOrCreatePrivateChat(contact)

  fun createGroupChat(title: String, members: List<ContactItem>): Long =
    repository.createGroupChat(title, members.map { it.name })

  fun startCall(contact: ContactItem, isVideo: Boolean) {
    repository.startCall(contact, isVideo)
    activeCall.value = contact to isVideo
  }

  fun endActiveCall() {
    activeCall.value = null
  }

  fun updateSettings(transform: (UserSettings) -> UserSettings) {
    repository.updateSettings(transform)
  }
}
