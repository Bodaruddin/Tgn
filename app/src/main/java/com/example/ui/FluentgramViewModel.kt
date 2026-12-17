package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountProfile
import com.example.data.AccountStore
import com.example.data.BottomNavTab
import com.example.data.CallLogItem
import com.example.data.ChatFilter
import com.example.data.ChatMessage
import com.example.data.ChatSortMode
import com.example.data.ChatSummary
import com.example.data.ChatType
import com.example.data.ContactItem
import com.example.data.InMemoryTdLibRepository
import com.example.data.LiveTdLibRepository
import com.example.data.StoryItem
import com.example.data.TdLibRepository
import com.example.data.TelegramAuthStep
import com.example.data.TelegramAuthUiState
import com.example.data.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.io.File
import java.util.concurrent.ConcurrentHashMap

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
  val showAddAccountDialog: Boolean = false,
  val showFilterSheet: Boolean = false,
  val showMenuSheet: Boolean = false,
  val activeCallContact: ContactItem? = null,
  val activeCallIsVideo: Boolean = false,
  val authUiState: TelegramAuthUiState = TelegramAuthUiState(),
  val showAuthGate: Boolean = false,
  val isDemoMode: Boolean = true,
  val accounts: List<AccountProfile> = emptyList(),
  val activeAccountId: String = "account_1",
  val canCancelAuth: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class FluentgramViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val accountStore = AccountStore(appContext)

  private val liveRepos = ConcurrentHashMap<String, LiveTdLibRepository>()
  private val demoRepos = ConcurrentHashMap<String, InMemoryTdLibRepository>()

  private val probeRepo = getOrCreateLiveRepo("account_1")
  val hasValidApiCredentials: Boolean = probeRepo.hasValidApiCredentials

  private val accountsFlow = MutableStateFlow<List<AccountProfile>>(emptyList())
  private val activeAccountIdFlow = MutableStateFlow("account_1")
  private val isDemoModeFlow = MutableStateFlow(!hasValidApiCredentials)
  private val pendingReturnAccountId = MutableStateFlow<String?>(null)

  init {
    val saved = accountStore.loadAccounts()
    val initialAccounts = if (saved.isNotEmpty()) {
      saved
    } else {
      val defaultAccount = AccountProfile(
        id = "account_1",
        displayName = if (hasValidApiCredentials) "Primary Account" else "Aria Sterling",
        username = if (hasValidApiCredentials) "@telegram" else "@ariasterling",
        phone = if (hasValidApiCredentials) "" else "+1 (415) 890-3412",
        isDemo = !hasValidApiCredentials,
      )
      accountStore.saveAccounts(listOf(defaultAccount))
      listOf(defaultAccount)
    }
    accountsFlow.value = initialAccounts

    val savedActive = accountStore.loadActiveAccountId()
      ?.takeIf { id -> initialAccounts.any { it.id == id } }
      ?: initialAccounts.first().id
    activeAccountIdFlow.value = savedActive
    accountStore.saveActiveAccountId(savedActive)

    val activeProfile = initialAccounts.first { it.id == savedActive }
    val demo = !hasValidApiCredentials || activeProfile.isDemo
    isDemoModeFlow.value = demo
    if (!demo) {
      getOrCreateLiveRepo(savedActive).startIfConfigured()
    }
  }

  private fun getOrCreateLiveRepo(accountId: String): LiveTdLibRepository =
    liveRepos.getOrPut(accountId) {
      LiveTdLibRepository(
        context = appContext,
        accountId = accountId,
        onProfileUpdated = { displayName, username, phone ->
          accountsFlow.update { list ->
            val updated = list.map { acc ->
              if (acc.id == accountId) {
                acc.copy(
                  displayName = displayName,
                  username = username,
                  phone = phone.ifBlank { acc.phone },
                  isDemo = false,
                )
              } else acc
            }
            accountStore.saveAccounts(updated)
            updated
          }
        },
      )
    }

  private fun getOrCreateDemoRepo(accountId: String): InMemoryTdLibRepository =
    demoRepos.getOrPut(accountId) {
      val profile = accountsFlow.value.firstOrNull { it.id == accountId }
      InMemoryTdLibRepository().apply {
        if (profile != null) {
          updateSettings {
            it.copy(
              displayName = profile.displayName,
              username = profile.username,
              phone = profile.phone.ifBlank { it.phone },
            )
          }
        }
      }
    }

  private val activeRepositoryFlow: Flow<TdLibRepository> =
    combine(activeAccountIdFlow, isDemoModeFlow) { accountId, demo ->
      if (demo) getOrCreateDemoRepo(accountId) else getOrCreateLiveRepo(accountId)
    }

  private val currentRepository: TdLibRepository
    get() = if (isDemoModeFlow.value) {
      getOrCreateDemoRepo(activeAccountIdFlow.value)
    } else {
      getOrCreateLiveRepo(activeAccountIdFlow.value)
    }

  private val activeAuthStateFlow: Flow<TelegramAuthUiState> =
    activeAccountIdFlow.flatMapLatest { accountId ->
      if (hasValidApiCredentials) {
        getOrCreateLiveRepo(accountId).authState
      } else {
        flowOf(
          TelegramAuthUiState(
            step = TelegramAuthStep.NeedsApiCredentials,
            hasApiCredentials = false,
          )
        )
      }
    }

  private val searchQuery = MutableStateFlow("")
  private val selectedFilter = MutableStateFlow(ChatFilter.ALL_CHATS)
  private val sortMode = MutableStateFlow(ChatSortMode.DEFAULT)
  private val selectedTab = MutableStateFlow(BottomNavTab.CHATS)
  private val activeStory = MutableStateFlow<StoryItem?>(null)
  private val showAddStoryDialog = MutableStateFlow(false)
  private val showAddAccountDialog = MutableStateFlow(false)
  private val showFilterSheet = MutableStateFlow(false)
  private val showMenuSheet = MutableStateFlow(false)
  private val activeCall = MutableStateFlow<Pair<ContactItem, Boolean>?>(null)

  val uiState: StateFlow<DashboardUiState> = combine(
    activeRepositoryFlow.flatMapLatest { it.chats },
    activeRepositoryFlow.flatMapLatest { it.stories },
    activeRepositoryFlow.flatMapLatest { it.contacts },
    activeRepositoryFlow.flatMapLatest { it.calls },
    activeRepositoryFlow.flatMapLatest { it.userSettings },
    activeAuthStateFlow,
    isDemoModeFlow,
    accountsFlow,
    activeAccountIdFlow,
    pendingReturnAccountId,
    searchQuery,
    selectedFilter,
    sortMode,
    selectedTab,
    activeStory,
    showAddStoryDialog,
    showAddAccountDialog,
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
    val auth = values[5] as TelegramAuthUiState
    val demo = values[6] as Boolean
    @Suppress("UNCHECKED_CAST")
    val accounts = values[7] as List<AccountProfile>
    val activeAccId = values[8] as String
    val returnAccId = values[9] as String?
    val query = values[10] as String
    val filter = values[11] as ChatFilter
    val sort = values[12] as ChatSortMode
    val tab = values[13] as BottomNavTab
    val currentStory = values[14] as StoryItem?
    val addStoryVisible = values[15] as Boolean
    val addAccountVisible = values[16] as Boolean
    val filterVisible = values[17] as Boolean
    val menuVisible = values[18] as Boolean
    @Suppress("UNCHECKED_CAST")
    val callPair = values[19] as Pair<ContactItem, Boolean>?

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

    val shouldShowAuthGate = !demo && auth.step !is TelegramAuthStep.Ready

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
      allChatsUnreadBadge = regularChats.size,
      unreadFilterCount = regularChats.count { it.unreadCount > 0 },
      stories = stories,
      contacts = contacts,
      calls = calls,
      userSettings = settings,
      activeStory = currentStory,
      showAddStoryDialog = addStoryVisible,
      showAddAccountDialog = addAccountVisible,
      showFilterSheet = filterVisible,
      showMenuSheet = menuVisible,
      activeCallContact = callPair?.first,
      activeCallIsVideo = callPair?.second ?: false,
      authUiState = auth.copy(isDemoMode = demo),
      showAuthGate = shouldShowAuthGate,
      isDemoMode = demo,
      accounts = accounts,
      activeAccountId = activeAccId,
      canCancelAuth = returnAccId != null && returnAccId != activeAccId,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = DashboardUiState(
      isDemoMode = !hasValidApiCredentials,
      showAuthGate = hasValidApiCredentials,
    ),
  )

  fun submitPhoneNumber(phone: String) {
    getOrCreateLiveRepo(activeAccountIdFlow.value).submitPhoneNumber(phone)
  }

  fun submitAuthCode(code: String) {
    getOrCreateLiveRepo(activeAccountIdFlow.value).submitAuthCode(code)
  }

  fun submitRegistration(firstName: String, lastName: String) {
    getOrCreateLiveRepo(activeAccountIdFlow.value).submitRegistration(firstName, lastName)
  }

  fun submitPassword(password: String) {
    getOrCreateLiveRepo(activeAccountIdFlow.value).submitPassword(password)
  }

  fun continueInDemoMode() {
    val activeId = activeAccountIdFlow.value
    accountsFlow.update { list ->
      val updated = list.map { if (it.id == activeId) it.copy(isDemo = true) else it }
      accountStore.saveAccounts(updated)
      updated
    }
    pendingReturnAccountId.value = null
    isDemoModeFlow.value = true
  }

  fun openTelegramLogin() {
    val activeId = activeAccountIdFlow.value
    pendingReturnAccountId.value = activeId
    isDemoModeFlow.value = false
    if (hasValidApiCredentials) {
      getOrCreateLiveRepo(activeId).startIfConfigured()
    }
  }

  fun startAddAccount() {
    showMenuSheet.value = false
    if (!hasValidApiCredentials) {
      showAddAccountDialog.value = true
      return
    }
    val newId = "account_${System.currentTimeMillis()}"
    val newAccount = AccountProfile(
      id = newId,
      displayName = "Account ${accountsFlow.value.size + 1}",
      username = "@newaccount",
      phone = "",
      isDemo = false,
    )
    pendingReturnAccountId.value = activeAccountIdFlow.value
    accountsFlow.update { list ->
      val updated = list + newAccount
      accountStore.saveAccounts(updated)
      updated
    }
    activeAccountIdFlow.value = newId
    accountStore.saveActiveAccountId(newId)
    isDemoModeFlow.value = false
    getOrCreateLiveRepo(newId).startIfConfigured()
  }

  fun createDemoAccount(displayName: String, username: String, phone: String) {
    val cleanName = displayName.trim().ifEmpty { "Account ${accountsFlow.value.size + 1}" }
    val cleanUser = username.trim().let {
      when {
        it.isEmpty() -> "@${cleanName.lowercase().replace(" ", "")}"
        it.startsWith("@") -> it
        else -> "@$it"
      }
    }
    val newId = "account_${System.currentTimeMillis()}"
    val newAccount = AccountProfile(
      id = newId,
      displayName = cleanName,
      username = cleanUser,
      phone = phone.trim().ifEmpty { "+1 (415) 555-0199" },
      isDemo = true,
    )
    accountsFlow.update { list ->
      val updated = list + newAccount
      accountStore.saveAccounts(updated)
      updated
    }
    activeAccountIdFlow.value = newId
    accountStore.saveActiveAccountId(newId)
    isDemoModeFlow.value = true
    showAddAccountDialog.value = false
    selectedTab.value = BottomNavTab.CHATS
  }

  fun setShowAddAccountDialog(show: Boolean) {
    showAddAccountDialog.value = show
  }

  fun cancelAddAccount() {
    val currentId = activeAccountIdFlow.value
    val returnId = pendingReturnAccountId.value
    if (returnId != null && returnId != currentId && accountsFlow.value.any { it.id == returnId }) {
      val currentProfile = accountsFlow.value.firstOrNull { it.id == currentId }
      if (currentProfile != null && currentProfile.phone.isBlank() && !currentProfile.isDemo) {
        liveRepos.remove(currentId)?.close()
        File(appContext.filesDir, "tdlib/$currentId").deleteRecursively()
        accountsFlow.update { list ->
          val updated = list.filterNot { it.id == currentId }
          accountStore.saveAccounts(updated)
          updated
        }
      }
      switchAccount(returnId)
    }
    pendingReturnAccountId.value = null
  }

  fun switchAccount(accountId: String) {
    val target = accountsFlow.value.firstOrNull { it.id == accountId } ?: return
    showMenuSheet.value = false
    pendingReturnAccountId.value = null
    activeAccountIdFlow.value = accountId
    accountStore.saveActiveAccountId(accountId)
    val demo = !hasValidApiCredentials || target.isDemo
    isDemoModeFlow.value = demo
    if (!demo) {
      getOrCreateLiveRepo(accountId).startIfConfigured()
    }
  }

  fun removeAccount(accountId: String) {
    if (accountsFlow.value.size <= 1) {
      logOutTelegram()
      return
    }
    liveRepos.remove(accountId)?.let {
      it.logOut()
      it.close()
    }
    demoRepos.remove(accountId)
    if (accountId != "account_1") {
      File(appContext.filesDir, "tdlib/$accountId").deleteRecursively()
    }
    val remaining = accountsFlow.value.filterNot { it.id == accountId }
    accountsFlow.value = remaining
    accountStore.saveAccounts(remaining)
    if (activeAccountIdFlow.value == accountId) {
      switchAccount(remaining.first().id)
    }
  }

  fun logOutTelegram() {
    val activeId = activeAccountIdFlow.value
    liveRepos[activeId]?.logOut()
  }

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
      currentRepository.markStoryViewed(story.id)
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
    currentRepository.addUserStory(caption, emoji)
    showAddStoryDialog.value = false
  }

  fun getChatById(chatId: Long): ChatSummary? =
    currentRepository.chats.value.firstOrNull { it.id == chatId }

  fun observeMessages(chatId: Long): Flow<List<ChatMessage>> =
    activeRepositoryFlow.flatMapLatest { it.observeMessages(chatId) }

  fun markChatRead(chatId: Long) {
    currentRepository.markChatRead(chatId)
  }

  fun sendMessage(chatId: Long, text: String, replyToPreview: String? = null) {
    currentRepository.sendMessage(chatId, text, replyToPreview)
  }

  fun sendVoiceNote(chatId: Long, durationLabel: String) {
    currentRepository.sendVoiceNote(chatId, durationLabel)
  }

  fun togglePinChat(chatId: Long) {
    currentRepository.togglePinChat(chatId)
  }

  fun toggleMuteChat(chatId: Long) {
    currentRepository.toggleMuteChat(chatId)
  }

  fun openOrCreateChatWithContact(contact: ContactItem): Long =
    currentRepository.openOrCreatePrivateChat(contact)

  fun createGroupChat(title: String, members: List<ContactItem>): Long =
    currentRepository.createGroupChat(title, members.map { it.name })

  fun startCall(contact: ContactItem, isVideo: Boolean) {
    currentRepository.startCall(contact, isVideo)
    activeCall.value = contact to isVideo
  }

  fun endActiveCall() {
    activeCall.value = null
  }

  fun updateSettings(transform: (UserSettings) -> UserSettings) {
    currentRepository.updateSettings(transform)
    val activeId = activeAccountIdFlow.value
    val updatedSettings = currentRepository.userSettings.value
    accountsFlow.update { list ->
      val updated = list.map { acc ->
        if (acc.id == activeId) acc.copy(displayName = updatedSettings.displayName) else acc
      }
      accountStore.saveAccounts(updated)
      updated
    }
  }

  override fun onCleared() {
    super.onCleared()
    liveRepos.values.forEach { it.close() }
    liveRepos.clear()
  }
}
