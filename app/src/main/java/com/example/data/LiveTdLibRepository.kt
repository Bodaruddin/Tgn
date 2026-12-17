package com.example.data

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.compose.ui.graphics.Color
import com.example.BuildConfig
import io.github.tdlibandroid.ktx.TdClient
import io.github.tdlibandroid.ktx.TdException
import io.github.tdlibandroid.ktx.authStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.drinkless.tdlib.TdApi
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

sealed interface TelegramAuthStep {
  data object NeedsApiCredentials : TelegramAuthStep
  data object Connecting : TelegramAuthStep
  data object WaitPhoneNumber : TelegramAuthStep
  data class WaitCode(val codeHint: String) : TelegramAuthStep
  data class WaitRegistration(val terms: String) : TelegramAuthStep
  data class WaitPassword(val hint: String) : TelegramAuthStep
  data object Ready : TelegramAuthStep
}

data class TelegramAuthUiState(
  val step: TelegramAuthStep = TelegramAuthStep.Connecting,
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val isDemoMode: Boolean = false,
  val hasApiCredentials: Boolean = false,
)

class LiveTdLibRepository(
  private val context: Context,
  private val accountId: String = "account_1",
  private val onProfileUpdated: ((displayName: String, username: String, phone: String) -> Unit)? = null,
) : TdLibRepository {

  private val tag = "LiveTdLibRepository"
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val apiId: Int = BuildConfig.TELEGRAM_API_ID.trim().toIntOrNull() ?: 0
  private val apiHash: String = BuildConfig.TELEGRAM_API_HASH.trim()

  val hasValidApiCredentials: Boolean =
    apiId > 0 && apiHash.isNotBlank() && apiHash != "YOUR_TELEGRAM_API_HASH"

  private var client: TdClient? = null
  private var currentUserId: Long = 0L
  private val rawChats = ConcurrentHashMap<Long, TdApi.Chat>()
  private val userOnlineMap = ConcurrentHashMap<Long, Boolean>()
  private val userNameMap = ConcurrentHashMap<Long, String>()
  private val typingChats = ConcurrentHashMap<Long, Boolean>()

  private val _authState = MutableStateFlow(
    TelegramAuthUiState(
      step = if (hasValidApiCredentials) TelegramAuthStep.Connecting else TelegramAuthStep.NeedsApiCredentials,
      hasApiCredentials = hasValidApiCredentials,
    )
  )
  val authState: StateFlow<TelegramAuthUiState> = _authState.asStateFlow()

  private val _chats = MutableStateFlow<List<ChatSummary>>(emptyList())
  override val chats: StateFlow<List<ChatSummary>> = _chats.asStateFlow()

  private val _messagesByChat = MutableStateFlow<Map<Long, List<ChatMessage>>>(emptyMap())

  private val _stories = MutableStateFlow(
    listOf(
      StoryItem(
        id = 0L,
        authorId = 0L,
        authorName = "Add Story",
        avatarStyle = AvatarStyle(AvatarKind.SELF_PORTRAIT, Color(0xFFFF5EB3), Color(0xFFE61B80)),
        isAddStory = true,
        hasUnseen = false,
      )
    )
  )
  override val stories: StateFlow<List<StoryItem>> = _stories.asStateFlow()

  private val _contacts = MutableStateFlow<List<ContactItem>>(emptyList())
  override val contacts: StateFlow<List<ContactItem>> = _contacts.asStateFlow()

  private val _calls = MutableStateFlow<List<CallLogItem>>(emptyList())
  override val calls: StateFlow<List<CallLogItem>> = _calls.asStateFlow()

  private val _userSettings = MutableStateFlow(
    UserSettings(
      tdLibStatus = if (hasValidApiCredentials) "TDLib • Connecting..." else "TDLib • API Keys Missing",
    )
  )
  override val userSettings: StateFlow<UserSettings> = _userSettings.asStateFlow()

  private var started = false

  private fun tdRootDir(): File =
    if (accountId == "account_1") {
      File(context.filesDir, "tdlib")
    } else {
      File(context.filesDir, "tdlib/$accountId")
    }

  fun startIfConfigured() {
    if (started || !hasValidApiCredentials) return
    started = true

    val tdDir = tdRootDir().apply { mkdirs() }
    val tdClient = TdClient(
      filesDir = tdDir.absolutePath,
      verbosityLevel = 1,
      apiId = apiId,
      apiHash = apiHash,
    )
    client = tdClient
    tdClient.init()

    scope.launch {
      tdClient.authStateFlow().collect { state ->
        handleAuthorizationState(tdClient, state)
      }
    }

    scope.launch {
      tdClient.updates.collect { update ->
        handleUpdate(tdClient, update)
      }
    }
  }

  private fun handleAuthorizationState(tdClient: TdClient, state: TdApi.AuthorizationState) {
    when (state) {
      is TdApi.AuthorizationStateWaitTdlibParameters -> {
        scope.launch {
          try {
            val tdDir = tdRootDir()
            val params = TdApi.SetTdlibParameters().apply {
              useTestDc = false
              databaseDirectory = File(tdDir, "db").apply { mkdirs() }.absolutePath
              filesDirectory = File(tdDir, "files").apply { mkdirs() }.absolutePath
              databaseEncryptionKey = ByteArray(0)
              useFileDatabase = true
              useChatInfoDatabase = true
              useMessageDatabase = true
              useSecretChats = false
              apiId = this@LiveTdLibRepository.apiId
              apiHash = this@LiveTdLibRepository.apiHash
              systemLanguageCode = Locale.getDefault().language.ifBlank { "en" }
              deviceModel = Build.MODEL ?: "Android"
              systemVersion = Build.VERSION.RELEASE ?: "14"
              applicationVersion = "1.0"
            }
            tdClient.send(params)
          } catch (e: Exception) {
            Log.e(tag, "SetTdlibParameters failed", e)
            _authState.update {
              it.copy(isSubmitting = false, errorMessage = e.message ?: "TDLib initialization failed")
            }
          }
        }
      }

      is TdApi.AuthorizationStateWaitPhoneNumber -> {
        _authState.update {
          it.copy(step = TelegramAuthStep.WaitPhoneNumber, isSubmitting = false, errorMessage = null)
        }
      }

      is TdApi.AuthorizationStateWaitCode -> {
        val hint = state.codeInfo?.type?.javaClass?.simpleName
          ?.removePrefix("AuthenticationCodeType")
          ?.let { "Verification code sent via $it" }
          ?: "Enter the verification code sent to your Telegram or SMS"
        _authState.update {
          it.copy(step = TelegramAuthStep.WaitCode(hint), isSubmitting = false, errorMessage = null)
        }
      }

      is TdApi.AuthorizationStateWaitRegistration -> {
        val terms = state.termsOfService?.text?.text.orEmpty()
        _authState.update {
          it.copy(step = TelegramAuthStep.WaitRegistration(terms), isSubmitting = false, errorMessage = null)
        }
      }

      is TdApi.AuthorizationStateWaitPassword -> {
        val hint = state.passwordHint.orEmpty()
        _authState.update {
          it.copy(step = TelegramAuthStep.WaitPassword(hint), isSubmitting = false, errorMessage = null)
        }
      }

      is TdApi.AuthorizationStateReady -> {
        _authState.update {
          it.copy(step = TelegramAuthStep.Ready, isSubmitting = false, errorMessage = null)
        }
        loadInitialTelegramData(tdClient)
      }

      is TdApi.AuthorizationStateClosed -> {
        started = false
        _authState.update {
          it.copy(step = TelegramAuthStep.WaitPhoneNumber, isSubmitting = false)
        }
      }
    }
  }

  private fun loadInitialTelegramData(tdClient: TdClient) {
    scope.launch {
      try {
        val me = tdClient.send(TdApi.GetMe())
        currentUserId = me.id
        userNameMap[me.id] = listOfNotNull(me.firstName, me.lastName)
          .filter { it.isNotBlank() }
          .joinToString(" ")
          .ifBlank { "You" }
        val username = me.usernames?.activeUsernames?.firstOrNull()?.let { "@$it" }
          ?: "@telegram"
        val resolvedName = userNameMap[me.id] ?: "Telegram User"
        val resolvedPhone = if (me.phoneNumber.isNotBlank()) "+${me.phoneNumber.trimStart('+')}" else ""
        _userSettings.update {
          it.copy(
            displayName = resolvedName,
            username = username,
            phone = resolvedPhone.ifBlank { it.phone },
            tdLibStatus = "TDLib • Connected Live",
          )
        }
        onProfileUpdated?.invoke(resolvedName, username, resolvedPhone)
      } catch (e: Exception) {
        Log.w(tag, "GetMe failed", e)
      }

      try {
        val chatList = tdClient.send(TdApi.GetChats(TdApi.ChatListMain(), 40))
        chatList.chatIds.forEach { chatId ->
          try {
            val chat = tdClient.send(TdApi.GetChat(chatId))
            rawChats[chat.id] = chat
          } catch (_: Exception) {
          }
        }
        publishChatsSnapshot()
      } catch (e: Exception) {
        Log.w(tag, "GetChats failed", e)
      }

      try {
        val users = tdClient.send(TdApi.GetContacts())
        val loadedContacts = users.userIds.toList().mapNotNull { userId ->
          try {
            val user = tdClient.send(TdApi.GetUser(userId))
            val isOnline = user.status is TdApi.UserStatusOnline
            userOnlineMap[user.id] = isOnline
            val fullName = listOfNotNull(user.firstName, user.lastName)
              .filter { it.isNotBlank() }
              .joinToString(" ")
              .ifBlank { "Telegram User" }
            userNameMap[user.id] = fullName
            ContactItem(
              id = user.id,
              name = fullName,
              username = user.usernames?.activeUsernames?.firstOrNull()?.let { "@$it" } ?: "",
              phone = if (user.phoneNumber.isNotBlank()) "+${user.phoneNumber.trimStart('+')}" else "",
              bio = if (isOnline) "Active on Telegram" else "Telegram contact",
              avatarStyle = avatarForSeed(fullName, user.id),
              isOnline = isOnline,
              lastSeen = if (isOnline) "online" else "last seen recently",
              isVerified = user.verificationStatus?.isVerified == true,
            )
          } catch (_: Exception) {
            null
          }
        }
        _contacts.value = loadedContacts
        publishChatsSnapshot()
      } catch (e: Exception) {
        Log.w(tag, "GetContacts failed", e)
      }
    }
  }

  private fun handleUpdate(tdClient: TdClient, update: TdApi.Update) {
    when (update) {
      is TdApi.UpdateNewChat -> {
        rawChats[update.chat.id] = update.chat
        publishChatsSnapshot()
      }

      is TdApi.UpdateChatLastMessage -> {
        rawChats[update.chatId]?.let { existing ->
          existing.lastMessage = update.lastMessage
          if (update.positions.isNotEmpty()) {
            existing.positions = update.positions
          }
          publishChatsSnapshot()
        }
      }

      is TdApi.UpdateChatPosition -> {
        rawChats[update.chatId]?.let { existing ->
          val others = existing.positions.filterNot {
            it.list.javaClass == update.position.list.javaClass
          }
          existing.positions = (others + update.position).toTypedArray()
          publishChatsSnapshot()
        }
      }

      is TdApi.UpdateChatReadInbox -> {
        rawChats[update.chatId]?.let { existing ->
          existing.unreadCount = update.unreadCount
          existing.lastReadInboxMessageId = update.lastReadInboxMessageId
          publishChatsSnapshot()
        }
      }

      is TdApi.UpdateNewMessage -> {
        typingChats[update.message.chatId] = false
        val mapped = mapMessage(update.message)
        _messagesByChat.update { current ->
          val existing = current[update.message.chatId].orEmpty()
          if (existing.any { it.id == mapped.id }) current
          else current + (update.message.chatId to (existing + mapped))
        }
        publishChatsSnapshot()
      }

      is TdApi.UpdateChatAction -> {
        val isTyping = update.action is TdApi.ChatActionTyping
        typingChats[update.chatId] = isTyping
        publishChatsSnapshot()
      }

      is TdApi.UpdateUserStatus -> {
        val isOnline = update.status is TdApi.UserStatusOnline
        userOnlineMap[update.userId] = isOnline
        _contacts.update { list ->
          list.map { contact ->
            if (contact.id == update.userId) {
              contact.copy(isOnline = isOnline, lastSeen = if (isOnline) "online" else "last seen recently")
            } else contact
          }
        }
        publishChatsSnapshot()
      }
    }
  }

  private fun publishChatsSnapshot() {
    val mapped = rawChats.values
      .map { mapChat(it) }
      .sortedWith(compareByDescending<ChatSummary> { it.isPinned }.thenBy { it.sortOrder })
    _chats.value = mapped
  }

  private fun mapChat(chat: TdApi.Chat): ChatSummary {
    val mainPos = chat.positions.firstOrNull { it.list is TdApi.ChatListMain }
    val isPinned = mainPos?.isPinned == true
    val isSaved = (chat.type as? TdApi.ChatTypePrivate)?.userId == currentUserId && currentUserId != 0L
    val chatType = when {
      isSaved -> ChatType.SAVED_MESSAGES
      chat.type is TdApi.ChatTypePrivate -> ChatType.PRIVATE
      chat.type is TdApi.ChatTypeBasicGroup -> ChatType.GROUP
      chat.type is TdApi.ChatTypeSupergroup -> {
        if ((chat.type as TdApi.ChatTypeSupergroup).isChannel) ChatType.CHANNEL else ChatType.GROUP
      }
      else -> ChatType.PRIVATE
    }

    val privateUserId = (chat.type as? TdApi.ChatTypePrivate)?.userId
    val isOnline = if (privateUserId != null && !isSaved) userOnlineMap[privateUserId] == true else false
    val title = if (isSaved) "Saved Messages" else chat.title.ifBlank { "Telegram Chat" }
    val avatar = if (isSaved) {
      AvatarStyle(AvatarKind.SAVED_BOOKMARK, Color(0xFFA855F7), Color(0xFF6D28D9))
    } else {
      avatarForSeed(title, chat.id)
    }

    val lastMsg = chat.lastMessage
    val preview = lastMsg?.let { previewForContent(it.content) } ?: "No messages yet"
    val timeLabel = lastMsg?.date?.takeIf { it > 0 }?.let { formatUnixTime(it) } ?: ""
    val orderVal = mainPos?.order?.let { (-it / 1_000_000_000L).toInt() } ?: 0

    return ChatSummary(
      id = chat.id,
      title = title,
      chatType = chatType,
      avatarStyle = avatar,
      isOnline = isOnline,
      isPinned = isPinned,
      isMuted = chat.notificationSettings.muteFor > 0,
      isTyping = typingChats[chat.id] == true,
      lastMessagePreview = preview,
      lastMessageTime = timeLabel,
      sortOrder = if (isSaved) Int.MAX_VALUE else orderVal,
      unreadCount = chat.unreadCount,
    )
  }

  private fun mapMessage(msg: TdApi.Message): ChatMessage {
    val senderName = when (val sender = msg.senderId) {
      is TdApi.MessageSenderUser -> userNameMap[sender.userId] ?: "User"
      is TdApi.MessageSenderChat -> rawChats[sender.chatId]?.title ?: "Channel"
      else -> "Telegram"
    }
    val isVoice = msg.content is TdApi.MessageVoiceNote
    val text = previewForContent(msg.content)
    return ChatMessage(
      id = msg.id,
      chatId = msg.chatId,
      senderName = senderName,
      isOutgoing = msg.isOutgoing,
      text = text,
      timestamp = formatUnixTime(msg.date),
      isVoiceNote = isVoice,
      voiceDurationLabel = if (isVoice) {
        val sec = (msg.content as TdApi.MessageVoiceNote).voiceNote.duration
        String.format(Locale.getDefault(), "%d:%02d", sec / 60, sec % 60)
      } else null,
    )
  }

  private fun previewForContent(content: TdApi.MessageContent?): String = when (content) {
    is TdApi.MessageText -> content.text.text
    is TdApi.MessageVoiceNote -> "▶ Voice message"
    is TdApi.MessagePhoto -> content.caption.text.ifBlank { "📷 Photo" }
    is TdApi.MessageVideo -> content.caption.text.ifBlank { "🎬 Video" }
    is TdApi.MessageDocument -> content.caption.text.ifBlank { "📎 ${content.document.fileName}" }
    is TdApi.MessageSticker -> "${content.sticker.emoji} Sticker"
    is TdApi.MessageAudio -> "🎵 ${content.audio.title.ifBlank { "Audio" }}"
    else -> "Message"
  }

  private fun avatarForSeed(title: String, seed: Long): AvatarStyle {
    val palettes = listOf(
      Color(0xFFFF70B5) to Color(0xFFF52B91),
      Color(0xFFA855F7) to Color(0xFF7C3AED),
      Color(0xFF6366F1) to Color(0xFF4338CA),
      Color(0xFFEC4899) to Color(0xFFBE185D),
      Color(0xFF38BDF8) to Color(0xFF2563EB),
    )
    val pair = palettes[((seed.let { if (it < 0) -it else it }) % palettes.size).toInt()]
    val initials = title.split(" ").filter { it.isNotBlank() }.take(2)
      .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifEmpty { "TG" }
    return AvatarStyle(AvatarKind.MONOGRAM, pair.first, pair.second, initials)
  }

  private fun formatUnixTime(epochSeconds: Int): String {
    if (epochSeconds <= 0) return ""
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(epochSeconds.toLong() * 1000L))
  }

  fun submitPhoneNumber(phone: String) {
    val tdClient = client ?: return
    _authState.update { it.copy(isSubmitting = true, errorMessage = null) }
    scope.launch {
      try {
        tdClient.send(TdApi.SetAuthenticationPhoneNumber(phone.trim(), null))
      } catch (e: TdException) {
        _authState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Invalid phone number") }
      } catch (e: Exception) {
        _authState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Network error") }
      }
    }
  }

  fun submitAuthCode(code: String) {
    val tdClient = client ?: return
    _authState.update { it.copy(isSubmitting = true, errorMessage = null) }
    scope.launch {
      try {
        tdClient.send(TdApi.CheckAuthenticationCode(code.trim()))
      } catch (e: TdException) {
        _authState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Invalid code") }
      } catch (e: Exception) {
        _authState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Verification failed") }
      }
    }
  }

  fun submitRegistration(firstName: String, lastName: String) {
    val tdClient = client ?: return
    _authState.update { it.copy(isSubmitting = true, errorMessage = null) }
    scope.launch {
      try {
        tdClient.send(TdApi.RegisterUser(firstName.trim(), lastName.trim(), false))
      } catch (e: TdException) {
        _authState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Registration failed") }
      }
    }
  }

  fun submitPassword(password: String) {
    val tdClient = client ?: return
    _authState.update { it.copy(isSubmitting = true, errorMessage = null) }
    scope.launch {
      try {
        tdClient.send(TdApi.CheckAuthenticationPassword(password))
      } catch (e: TdException) {
        _authState.update { it.copy(isSubmitting = false, errorMessage = e.message ?: "Incorrect password") }
      }
    }
  }

  fun logOut() {
    val tdClient = client ?: return
    scope.launch {
      try {
        tdClient.send(TdApi.LogOut())
      } catch (e: Exception) {
        Log.w(tag, "LogOut failed", e)
      }
    }
  }

  fun close() {
    try {
      client?.close()
    } catch (_: Exception) {
    }
    client = null
    started = false
  }

  override fun observeMessages(chatId: Long): Flow<List<ChatMessage>> {
    val tdClient = client
    if (tdClient != null && _messagesByChat.value[chatId].isNullOrEmpty()) {
      scope.launch {
        try {
          val history = tdClient.send(TdApi.GetChatHistory(chatId, 0L, 0, 40, false))
          val mapped = history.messages.reversed().map { mapMessage(it) }
          _messagesByChat.update { it + (chatId to mapped) }
        } catch (e: Exception) {
          Log.w(tag, "GetChatHistory failed", e)
        }
      }
    }
    return _messagesByChat.map { it[chatId].orEmpty() }
  }

  override fun sendMessage(chatId: Long, text: String, replyToPreview: String?) {
    val tdClient = client ?: return
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    scope.launch {
      try {
        val content = TdApi.InputMessageText(TdApi.FormattedText(trimmed, emptyArray()), null, true)
        tdClient.send(TdApi.SendMessage(chatId, null, null, null, null, content))
      } catch (e: Exception) {
        Log.e(tag, "SendMessage failed", e)
      }
    }
  }

  override fun sendVoiceNote(chatId: Long, durationLabel: String) {
    sendMessage(chatId, "🎤 Voice note ($durationLabel)")
  }

  override fun markChatRead(chatId: Long) {
    val tdClient = client ?: return
    val lastMsgId = rawChats[chatId]?.lastMessage?.id ?: return
    scope.launch {
      try {
        tdClient.send(TdApi.ViewMessages(chatId, longArrayOf(lastMsgId), null, true))
      } catch (_: Exception) {
      }
    }
  }

  override fun togglePinChat(chatId: Long) {
    val tdClient = client ?: return
    val currentlyPinned = rawChats[chatId]?.positions?.firstOrNull { it.list is TdApi.ChatListMain }?.isPinned == true
    scope.launch {
      try {
        tdClient.send(TdApi.ToggleChatIsPinned(TdApi.ChatListMain(), chatId, !currentlyPinned))
      } catch (_: Exception) {
      }
    }
  }

  override fun toggleMuteChat(chatId: Long) {
    val tdClient = client ?: return
    val existing = rawChats[chatId]?.notificationSettings ?: TdApi.ChatNotificationSettings()
    val updated = TdApi.ChatNotificationSettings().apply {
      useDefaultMuteFor = false
      muteFor = if (existing.muteFor > 0) 0 else 86400 * 365
    }
    scope.launch {
      try {
        tdClient.send(TdApi.SetChatNotificationSettings(chatId, updated))
        rawChats[chatId]?.notificationSettings = updated
        publishChatsSnapshot()
      } catch (_: Exception) {
      }
    }
  }

  override fun toggleTypingSimulation(chatId: Long, isTyping: Boolean) {
    typingChats[chatId] = isTyping
    publishChatsSnapshot()
  }

  override fun markStoryViewed(storyId: Long) {
    _stories.update { list -> list.map { if (it.id == storyId) it.copy(hasUnseen = false) else it } }
  }

  override fun addUserStory(caption: String, emoji: String) {
    val slide = StorySlide(
      id = System.currentTimeMillis(),
      caption = caption.trim().ifEmpty { "Fluentgram moment ✨" },
      timestamp = "Just now",
      accentStart = Color(0xFFFF70B5),
      accentEnd = Color(0xFFA855F7),
      emoji = emoji.ifEmpty { "💕" },
    )
    _stories.update { list ->
      val own = list.firstOrNull { it.isOwnStory }
      if (own != null) {
        list.map { if (it.isOwnStory) it.copy(slides = listOf(slide) + it.slides) else it }
      } else {
        list + StoryItem(
          id = 1L,
          authorId = currentUserId,
          authorName = "You",
          avatarStyle = AvatarStyle(AvatarKind.SELF_PORTRAIT, Color(0xFFFFB7D9), Color(0xFFF52B91), "ME"),
          isOwnStory = true,
          isOnline = true,
          hasUnseen = true,
          slides = listOf(slide),
        )
      }
    }
  }

  override fun openOrCreatePrivateChat(contact: ContactItem): Long {
    val existing = rawChats.values.firstOrNull {
      (it.type as? TdApi.ChatTypePrivate)?.userId == contact.id
    }
    if (existing != null) return existing.id
    scope.launch {
      try {
        val chat = client?.send(TdApi.CreatePrivateChat(contact.id, false))
        if (chat != null) {
          rawChats[chat.id] = chat
          publishChatsSnapshot()
        }
      } catch (_: Exception) {
      }
    }
    return contact.id
  }

  override fun createGroupChat(title: String, memberNames: List<String>): Long {
    val cleanTitle = title.trim().ifEmpty { "New Group" }
    val memberIds = _contacts.value.filter { it.name in memberNames }.map { it.id }.toLongArray()
    scope.launch {
      try {
        val created = client?.send(TdApi.CreateNewBasicGroupChat(memberIds, cleanTitle, 0))
        if (created != null) {
          val chat = client?.send(TdApi.GetChat(created.chatId))
          if (chat != null) {
            rawChats[chat.id] = chat
            publishChatsSnapshot()
          }
        }
      } catch (_: Exception) {
      }
    }
    return 0L
  }

  override fun startCall(contact: ContactItem, isVideo: Boolean) {
    val entry = CallLogItem(
      id = System.currentTimeMillis(),
      contactId = contact.id,
      contactName = contact.name,
      avatarStyle = contact.avatarStyle,
      direction = CallDirection.OUTGOING,
      isVideo = isVideo,
      timestamp = "Just now",
      duration = if (isVideo) "Video • Ringing" else "Voice • Ringing",
    )
    _calls.update { listOf(entry) + it }
  }

  override fun updateSettings(transform: (UserSettings) -> UserSettings) {
    _userSettings.update(transform)
  }
}
