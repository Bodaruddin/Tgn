package com.example.data

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Abstraction mirroring Telegram TDLib reactive streams (chats, messages, stories, contacts, calls).
 */
interface TdLibRepository {
  val chats: StateFlow<List<ChatSummary>>
  val stories: StateFlow<List<StoryItem>>
  val contacts: StateFlow<List<ContactItem>>
  val calls: StateFlow<List<CallLogItem>>
  val userSettings: StateFlow<UserSettings>

  fun observeMessages(chatId: Long): Flow<List<ChatMessage>>
  fun sendMessage(chatId: Long, text: String, replyToPreview: String? = null)
  fun sendVoiceNote(chatId: Long, durationLabel: String)
  fun markChatRead(chatId: Long)
  fun togglePinChat(chatId: Long)
  fun toggleMuteChat(chatId: Long)
  fun toggleTypingSimulation(chatId: Long, isTyping: Boolean)
  fun markStoryViewed(storyId: Long)
  fun addUserStory(caption: String, emoji: String)
  fun openOrCreatePrivateChat(contact: ContactItem): Long
  fun createGroupChat(title: String, memberNames: List<String>): Long
  fun startCall(contact: ContactItem, isVideo: Boolean)
  fun updateSettings(transform: (UserSettings) -> UserSettings)
}

class InMemoryTdLibRepository : TdLibRepository {

  private var nextMessageId = 1000L
  private var nextChatId = 100L
  private var nextCallId = 500L

  private val _chats = MutableStateFlow(seedChats())
  override val chats: StateFlow<List<ChatSummary>> = _chats.asStateFlow()

  private val _messagesByChat = MutableStateFlow(seedMessages())

  private val _stories = MutableStateFlow(seedStories())
  override val stories: StateFlow<List<StoryItem>> = _stories.asStateFlow()

  private val _contacts = MutableStateFlow(seedContacts())
  override val contacts: StateFlow<List<ContactItem>> = _contacts.asStateFlow()

  private val _calls = MutableStateFlow(seedCalls())
  override val calls: StateFlow<List<CallLogItem>> = _calls.asStateFlow()

  private val _userSettings = MutableStateFlow(UserSettings())
  override val userSettings: StateFlow<UserSettings> = _userSettings.asStateFlow()

  override fun observeMessages(chatId: Long): Flow<List<ChatMessage>> =
    _messagesByChat.map { map -> map[chatId].orEmpty() }

  override fun sendMessage(chatId: Long, text: String, replyToPreview: String?) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val timeLabel = currentTimeLabel()
    val newMsg = ChatMessage(
      id = nextMessageId++,
      chatId = chatId,
      senderName = _userSettings.value.displayName,
      isOutgoing = true,
      text = trimmed,
      timestamp = timeLabel,
      isRead = true,
      replyToPreview = replyToPreview,
    )
    _messagesByChat.update { current ->
      val existing = current[chatId].orEmpty()
      current + (chatId to (existing + newMsg))
    }
    _chats.update { list ->
      list.map { chat ->
        if (chat.id == chatId) {
          chat.copy(
            lastMessagePreview = trimmed,
            lastMessageTime = timeLabel,
            unreadCount = 0,
            isTyping = false,
          )
        } else {
          chat
        }
      }
    }
  }

  override fun sendVoiceNote(chatId: Long, durationLabel: String) {
    val timeLabel = currentTimeLabel()
    val newMsg = ChatMessage(
      id = nextMessageId++,
      chatId = chatId,
      senderName = _userSettings.value.displayName,
      isOutgoing = true,
      text = "Voice message ($durationLabel)",
      timestamp = timeLabel,
      isVoiceNote = true,
      voiceDurationLabel = durationLabel,
      isRead = true,
    )
    _messagesByChat.update { current ->
      val existing = current[chatId].orEmpty()
      current + (chatId to (existing + newMsg))
    }
    _chats.update { list ->
      list.map { chat ->
        if (chat.id == chatId) {
          chat.copy(
            lastMessagePreview = "▶ Voice message",
            lastMessageTime = timeLabel,
            unreadCount = 0,
          )
        } else {
          chat
        }
      }
    }
  }

  override fun markChatRead(chatId: Long) {
    _chats.update { list ->
      list.map { chat ->
        if (chat.id == chatId && chat.unreadCount > 0) {
          chat.copy(unreadCount = 0)
        } else {
          chat
        }
      }
    }
  }

  override fun togglePinChat(chatId: Long) {
    _chats.update { list ->
      list.map { chat ->
        if (chat.id == chatId) chat.copy(isPinned = !chat.isPinned) else chat
      }
    }
  }

  override fun toggleMuteChat(chatId: Long) {
    _chats.update { list ->
      list.map { chat ->
        if (chat.id == chatId) chat.copy(isMuted = !chat.isMuted) else chat
      }
    }
  }

  override fun toggleTypingSimulation(chatId: Long, isTyping: Boolean) {
    _chats.update { list ->
      list.map { chat ->
        if (chat.id == chatId) chat.copy(isTyping = isTyping) else chat
      }
    }
  }

  override fun markStoryViewed(storyId: Long) {
    _stories.update { list ->
      list.map { story ->
        if (story.id == storyId) story.copy(hasUnseen = false) else story
      }
    }
  }

  override fun addUserStory(caption: String, emoji: String) {
    val cleanCaption = caption.trim().ifEmpty { "Fresh liquid glass moment ✨" }
    val slide = StorySlide(
      id = System.currentTimeMillis(),
      caption = cleanCaption,
      timestamp = "Just now",
      accentStart = Color(0xFFFF70B5),
      accentEnd = Color(0xFFA855F7),
      emoji = emoji.ifEmpty { "💕" },
    )
    _stories.update { list ->
      list.map { story ->
        if (story.isOwnStory) {
          story.copy(hasUnseen = true, slides = listOf(slide) + story.slides)
        } else {
          story
        }
      }
    }
  }

  override fun openOrCreatePrivateChat(contact: ContactItem): Long {
    val existing = _chats.value.firstOrNull {
      it.chatType == ChatType.PRIVATE && it.title.equals(contact.name, ignoreCase = true)
    }
    if (existing != null) {
      markChatRead(existing.id)
      return existing.id
    }
    val newId = nextChatId++
    val newChat = ChatSummary(
      id = newId,
      title = contact.name,
      chatType = ChatType.PRIVATE,
      avatarStyle = contact.avatarStyle,
      isVerified = contact.isVerified,
      isOnline = contact.isOnline,
      lastMessagePreview = "Start a conversation with ${contact.name} ✨",
      lastMessageTime = currentTimeLabel(),
      sortOrder = 0,
      unreadCount = 0,
    )
    _chats.update { listOf(newChat) + it }
    _messagesByChat.update { current ->
      current + (
        newId to listOf(
          ChatMessage(
            id = nextMessageId++,
            chatId = newId,
            senderName = contact.name,
            isOutgoing = false,
            text = "Hey! Glad to connect on Fluentgram 💕",
            timestamp = currentTimeLabel(),
          )
        )
      )
    }
    return newId
  }

  override fun createGroupChat(title: String, memberNames: List<String>): Long {
    val cleanTitle = title.trim().ifEmpty { "New Pink Circle" }
    val newId = nextChatId++
    val initials = cleanTitle.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    val newChat = ChatSummary(
      id = newId,
      title = cleanTitle,
      chatType = ChatType.GROUP,
      avatarStyle = AvatarStyle(
        kind = AvatarKind.MONOGRAM,
        primaryColor = Color(0xFFFF70B5),
        secondaryColor = Color(0xFFA855F7),
        initials = initials.ifEmpty { "FG" },
      ),
      isOnline = true,
      lastMessagePreview = "Group created with ${memberNames.joinToString(", ")}",
      lastMessageTime = currentTimeLabel(),
      sortOrder = 0,
      unreadCount = 0,
      memberCount = memberNames.size + 1,
    )
    _chats.update { listOf(newChat) + it }
    _messagesByChat.update { current ->
      current + (
        newId to listOf(
          ChatMessage(
            id = nextMessageId++,
            chatId = newId,
            senderName = "Fluentgram",
            isOutgoing = false,
            text = "Welcome to $cleanTitle! Members: ${(memberNames + "You").joinToString(", ")}",
            timestamp = currentTimeLabel(),
          )
        )
      )
    }
    return newId
  }

  override fun startCall(contact: ContactItem, isVideo: Boolean) {
    val entry = CallLogItem(
      id = nextCallId++,
      contactId = contact.id,
      contactName = contact.name,
      avatarStyle = contact.avatarStyle,
      direction = CallDirection.OUTGOING,
      isVideo = isVideo,
      timestamp = "Just now",
      duration = if (isVideo) "Video • 00:42" else "Voice • 01:15",
    )
    _calls.update { listOf(entry) + it }
  }

  override fun updateSettings(transform: (UserSettings) -> UserSettings) {
    _userSettings.update(transform)
  }

  private fun currentTimeLabel(): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

  companion object {
    const val SAVED_MESSAGES_CHAT_ID = 99L

    private fun seedChats(): List<ChatSummary> = listOf(
      ChatSummary(
        id = 1L,
        title = "Tech Innovators",
        chatType = ChatType.GROUP,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.TECH_LAPTOP,
          primaryColor = Color(0xFFDCE4FF),
          secondaryColor = Color(0xFFB7C6FA),
        ),
        isVerified = true,
        isVerifiedAvatarBadge = true,
        isPinned = true,
        lastMessagePreview = "This is amazing! 🚀",
        lastMessageTime = "9:32 PM",
        sortOrder = 1,
        unreadCount = 23,
        memberCount = 1480,
      ),
      ChatSummary(
        id = 2L,
        title = "Sara Khan",
        chatType = ChatType.PRIVATE,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.WOMAN_SARA,
          primaryColor = Color(0xFFFFB7D9),
          secondaryColor = Color(0xFFF52B91),
          initials = "SK",
        ),
        isOnline = true,
        lastMessagePreview = "See you soon! 💕",
        lastMessageTime = "8:45 PM",
        sortOrder = 2,
        unreadCount = 1,
      ),
      ChatSummary(
        id = 3L,
        title = "Global Developers",
        chatType = ChatType.GROUP,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.CODE_BADGE,
          primaryColor = Color(0xFF6366F1),
          secondaryColor = Color(0xFF3730A3),
          initials = "</>",
        ),
        lastMessagePreview = "New update is live 🔥",
        lastMessageTime = "7:20 PM",
        sortOrder = 3,
        unreadCount = 45,
        memberCount = 8420,
      ),
      ChatSummary(
        id = 4L,
        title = "Family Group ❤️",
        chatType = ChatType.GROUP,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.FAMILY_SUNSET,
          primaryColor = Color(0xFFFFA87E),
          secondaryColor = Color(0xFFEC4899),
          initials = "FG",
        ),
        isOnline = true,
        lastMessagePreview = "Mom: Dinner at 8?",
        lastMessageTime = "6:50 PM",
        sortOrder = 4,
        unreadCount = 3,
        memberCount = 7,
      ),
      ChatSummary(
        id = 5L,
        title = "Movie Channel",
        chatType = ChatType.CHANNEL,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.CLAPPERBOARD,
          primaryColor = Color(0xFFF5ECFF),
          secondaryColor = Color(0xFFE0C8FF),
        ),
        isVerified = true,
        isMuted = true,
        lastMessagePreview = "New trailer out now 🎬",
        lastMessageTime = "6:12 PM",
        sortOrder = 5,
        unreadCount = 0,
        memberCount = 92400,
      ),
      ChatSummary(
        id = 6L,
        title = "David Wilson",
        chatType = ChatType.PRIVATE,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.MAN_DAVID,
          primaryColor = Color(0xFFFDE68A),
          secondaryColor = Color(0xFFF59E0B),
          initials = "DW",
        ),
        isOnline = true,
        isPinned = true,
        lastMessagePreview = "Perfect! 👍",
        lastMessageTime = "5:30 PM",
        sortOrder = 6,
        unreadCount = 0,
      ),
      ChatSummary(
        id = 7L,
        title = "Design Trends Daily",
        chatType = ChatType.CHANNEL,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.MONOGRAM,
          primaryColor = Color(0xFFFF70B5),
          secondaryColor = Color(0xFFA855F7),
          initials = "DT",
        ),
        isVerified = true,
        lastMessagePreview = "Liquid glass UI palettes for 2026 ✨",
        lastMessageTime = "4:15 PM",
        sortOrder = 7,
        unreadCount = 4,
        memberCount = 31200,
      ),
      ChatSummary(
        id = 8L,
        title = "Alex Rivera",
        chatType = ChatType.PRIVATE,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.ALEX_PORTRAIT,
          primaryColor = Color(0xFF93C5FD),
          secondaryColor = Color(0xFF6366F1),
          initials = "AR",
        ),
        isOnline = true,
        lastMessagePreview = "Just shared the Tokyo shots!",
        lastMessageTime = "2:05 PM",
        sortOrder = 8,
        unreadCount = 2,
      ),
      ChatSummary(
        id = SAVED_MESSAGES_CHAT_ID,
        title = "Saved Messages",
        chatType = ChatType.SAVED_MESSAGES,
        avatarStyle = AvatarStyle(
          kind = AvatarKind.SAVED_BOOKMARK,
          primaryColor = Color(0xFFA855F7),
          secondaryColor = Color(0xFF6D28D9),
        ),
        lastMessagePreview = "▶ Voice message",
        lastMessageTime = "Yesterday",
        sortOrder = 999,
        unreadCount = 0,
      ),
    )

    private fun seedMessages(): Map<Long, List<ChatMessage>> = mapOf(
      1L to listOf(
        ChatMessage(1, 1L, "Elena Vance", false, "We just shipped the new TDLib liquid renderer!", "9:24 PM"),
        ChatMessage(2, 1L, "Marcus Chen", false, "Frame pacing at 120Hz feels butter smooth.", "9:28 PM"),
        ChatMessage(3, 1L, "You", true, "Testing the light pink glass cards right now!", "9:30 PM"),
        ChatMessage(4, 1L, "Liam Brooks", false, "This is amazing! 🚀", "9:32 PM"),
      ),
      2L to listOf(
        ChatMessage(10, 2L, "Sara Khan", false, "Hey! Are we still on for coffee near the bay?", "8:40 PM"),
        ChatMessage(11, 2L, "You", true, "Yes! Leaving in 15 mins 💕", "8:43 PM"),
        ChatMessage(12, 2L, "Sara Khan", false, "See you soon! 💕", "8:45 PM"),
      ),
      3L to listOf(
        ChatMessage(20, 3L, "DevOps Bot", false, "v4.12 release pipeline completed with zero warnings.", "7:15 PM"),
        ChatMessage(21, 3L, "Nadia", false, "New update is live 🔥", "7:20 PM"),
      ),
      4L to listOf(
        ChatMessage(30, 4L, "Dad", false, "Picked up fresh strawberries on the way home.", "6:45 PM"),
        ChatMessage(31, 4L, "Mom", false, "Mom: Dinner at 8?", "6:50 PM"),
      ),
      5L to listOf(
        ChatMessage(40, 5L, "Movie Channel", false, "Premiere Weekend Lineup: 4K HDR Trailers", "6:00 PM"),
        ChatMessage(41, 5L, "Movie Channel", false, "New trailer out now 🎬", "6:12 PM"),
      ),
      6L to listOf(
        ChatMessage(50, 6L, "You", true, "Sent over the final design tokens.", "5:25 PM"),
        ChatMessage(51, 6L, "David Wilson", false, "Perfect! 👍", "5:30 PM"),
      ),
      7L to listOf(
        ChatMessage(60, 7L, "Design Trends Daily", false, "Liquid glass UI palettes for 2026 ✨", "4:15 PM"),
      ),
      8L to listOf(
        ChatMessage(70, 8L, "Alex Rivera", false, "Just shared the Tokyo shots!", "2:05 PM"),
      ),
      SAVED_MESSAGES_CHAT_ID to listOf(
        ChatMessage(90, SAVED_MESSAGES_CHAT_ID, "Saved Messages", true, "Fluentgram pink palette: #FFF0F6 • #F52B91 • #A855F7", "Yesterday"),
        ChatMessage(91, SAVED_MESSAGES_CHAT_ID, "Saved Messages", true, "Flight confirmation: JL 005 • Gate B12", "Yesterday"),
        ChatMessage(
          id = 92,
          chatId = SAVED_MESSAGES_CHAT_ID,
          senderName = "Saved Messages",
          isOutgoing = true,
          text = "Voice memo: Weekend design sprint notes",
          timestamp = "Yesterday",
          isVoiceNote = true,
          voiceDurationLabel = "0:24",
        ),
      ),
    )

    private fun seedStories(): List<StoryItem> = listOf(
      StoryItem(
        id = 0L,
        authorId = 0L,
        authorName = "Add Story",
        avatarStyle = AvatarStyle(AvatarKind.SELF_PORTRAIT, Color(0xFFFF5EB3), Color(0xFFE61B80)),
        isAddStory = true,
        hasUnseen = false,
      ),
      StoryItem(
        id = 1L,
        authorId = 101L,
        authorName = "You",
        avatarStyle = AvatarStyle(AvatarKind.SELF_PORTRAIT, Color(0xFFFFB7D9), Color(0xFFF52B91), "AS"),
        isOwnStory = true,
        isOnline = true,
        hasUnseen = true,
        slides = listOf(
          StorySlide(
            id = 1001L,
            caption = "Soft rose latte & morning sketches 💕",
            timestamp = "25m ago",
            accentStart = Color(0xFFFF70B5),
            accentEnd = Color(0xFFA855F7),
            emoji = "🌸",
          )
        ),
      ),
      StoryItem(
        id = 2L,
        authorId = 102L,
        authorName = "Alex",
        avatarStyle = AvatarStyle(AvatarKind.ALEX_PORTRAIT, Color(0xFF93C5FD), Color(0xFF4F46E5), "AR"),
        isOnline = true,
        hasUnseen = true,
        slides = listOf(
          StorySlide(
            id = 1002L,
            caption = "Golden hour skyline walk 🌆",
            timestamp = "1h ago",
            accentStart = Color(0xFF6366F1),
            accentEnd = Color(0xFFF52B91),
            emoji = "🕶️",
          )
        ),
      ),
      StoryItem(
        id = 3L,
        authorId = 103L,
        authorName = "Family ❤️",
        avatarStyle = AvatarStyle(AvatarKind.FAMILY_SUNSET, Color(0xFFFB7185), Color(0xFFA855F7), "FM"),
        isOnline = false,
        hasUnseen = true,
        slides = listOf(
          StorySlide(
            id = 1003L,
            caption = "Sunset over the ocean pier ❤️",
            timestamp = "2h ago",
            accentStart = Color(0xFFFF9E7D),
            accentEnd = Color(0xFFF52B91),
            emoji = "🌅",
          )
        ),
      ),
      StoryItem(
        id = 4L,
        authorId = 104L,
        authorName = "Work",
        avatarStyle = AvatarStyle(AvatarKind.CUTE_CAT, Color(0xFFFFD6E8), Color(0xFFFF70B5), "WK"),
        isOnline = false,
        hasUnseen = true,
        slides = listOf(
          StorySlide(
            id = 1004L,
            caption = "Studio mascot checking our build ✨",
            timestamp = "3h ago",
            accentStart = Color(0xFFFFB7D9),
            accentEnd = Color(0xFFA855F7),
            emoji = "🐱",
          )
        ),
      ),
      StoryItem(
        id = 5L,
        authorId = 105L,
        authorName = "Sara",
        avatarStyle = AvatarStyle(AvatarKind.WOMAN_SARA, Color(0xFFFFB7D9), Color(0xFFF52B91), "SK"),
        isOnline = true,
        hasUnseen = true,
        slides = listOf(
          StorySlide(
            id = 1005L,
            caption = "Matcha & strawberry mochi time 🍓",
            timestamp = "4h ago",
            accentStart = Color(0xFFF52B91),
            accentEnd = Color(0xFFFF70B5),
            emoji = "🍓",
          )
        ),
      ),
    )

    private fun seedContacts(): List<ContactItem> = listOf(
      ContactItem(
        id = 2L,
        name = "Sara Khan",
        username = "@sarakhan",
        phone = "+1 (415) 391-0021",
        bio = "Product designer • San Francisco 💕",
        avatarStyle = AvatarStyle(AvatarKind.WOMAN_SARA, Color(0xFFFFB7D9), Color(0xFFF52B91), "SK"),
        isOnline = true,
        lastSeen = "online",
      ),
      ContactItem(
        id = 8L,
        name = "Alex Rivera",
        username = "@alexrivera",
        phone = "+1 (212) 442-8840",
        bio = "Travel photographer & cinephile",
        avatarStyle = AvatarStyle(AvatarKind.ALEX_PORTRAIT, Color(0xFF93C5FD), Color(0xFF4F46E5), "AR"),
        isOnline = true,
        lastSeen = "online",
      ),
      ContactItem(
        id = 6L,
        name = "David Wilson",
        username = "@dwilson",
        phone = "+44 7700 900412",
        bio = "Staff Mobile Engineer • Compose enthusiast",
        avatarStyle = AvatarStyle(AvatarKind.MAN_DAVID, Color(0xFFFDE68A), Color(0xFFF59E0B), "DW"),
        isOnline = true,
        lastSeen = "online",
        isVerified = true,
      ),
      ContactItem(
        id = 10L,
        name = "Maya Lin",
        username = "@mayalin",
        phone = "+1 (650) 219-7731",
        bio = "Sound designer & vinyl collector 🎧",
        avatarStyle = AvatarStyle(AvatarKind.MONOGRAM, Color(0xFFF9A8D4), Color(0xFFDB2777), "ML"),
        isOnline = false,
        lastSeen = "last seen 18m ago",
      ),
      ContactItem(
        id = 11L,
        name = "Noah Bennett",
        username = "@noahb",
        phone = "+1 (310) 782-1193",
        bio = "Building fast messaging protocols",
        avatarStyle = AvatarStyle(AvatarKind.MONOGRAM, Color(0xFFC4B5FD), Color(0xFF7C3AED), "NB"),
        isOnline = false,
        lastSeen = "last seen 2h ago",
        isVerified = true,
      ),
    )

    private fun seedCalls(): List<CallLogItem> = listOf(
      CallLogItem(
        id = 1L,
        contactId = 2L,
        contactName = "Sara Khan",
        avatarStyle = AvatarStyle(AvatarKind.WOMAN_SARA, Color(0xFFFFB7D9), Color(0xFFF52B91), "SK"),
        direction = CallDirection.INCOMING,
        isVideo = true,
        timestamp = "Today, 8:10 PM",
        duration = "Video • 14:22",
      ),
      CallLogItem(
        id = 2L,
        contactId = 6L,
        contactName = "David Wilson",
        avatarStyle = AvatarStyle(AvatarKind.MAN_DAVID, Color(0xFFFDE68A), Color(0xFFF59E0B), "DW"),
        direction = CallDirection.OUTGOING,
        isVideo = false,
        timestamp = "Today, 4:40 PM",
        duration = "Voice • 06:09",
      ),
      CallLogItem(
        id = 3L,
        contactId = 8L,
        contactName = "Alex Rivera",
        avatarStyle = AvatarStyle(AvatarKind.ALEX_PORTRAIT, Color(0xFF93C5FD), Color(0xFF4F46E5), "AR"),
        direction = CallDirection.MISSED,
        isVideo = false,
        timestamp = "Yesterday, 9:15 PM",
        duration = "Missed call",
      ),
      CallLogItem(
        id = 4L,
        contactId = 10L,
        contactName = "Maya Lin",
        avatarStyle = AvatarStyle(AvatarKind.MONOGRAM, Color(0xFFF9A8D4), Color(0xFFDB2777), "ML"),
        direction = CallDirection.INCOMING,
        isVideo = false,
        timestamp = "Mon, 1:30 PM",
        duration = "Voice • 22:45",
      ),
    )
  }
}
