package com.example.data

import androidx.compose.ui.graphics.Color

enum class ChatFilter(val label: String) {
  ALL_CHATS("All Chats"),
  UNREAD("Unread"),
  GROUPS("Groups"),
  CHANNELS("Channels"),
}

enum class ChatSortMode(val label: String) {
  DEFAULT("Default (Pinned first)"),
  UNREAD_FIRST("Unread first"),
  ALPHABETICAL("Alphabetical"),
}

enum class ChatType {
  PRIVATE,
  GROUP,
  CHANNEL,
  SAVED_MESSAGES,
}

enum class CallDirection {
  INCOMING,
  OUTGOING,
  MISSED,
}

enum class BottomNavTab(val label: String) {
  CHATS("Chats"),
  CONTACTS("Contacts"),
  CALLS("Calls"),
  SETTINGS("Settings"),
}

enum class AvatarKind {
  TECH_LAPTOP,
  WOMAN_SARA,
  CODE_BADGE,
  FAMILY_SUNSET,
  CLAPPERBOARD,
  MAN_DAVID,
  SAVED_BOOKMARK,
  SELF_PORTRAIT,
  ALEX_PORTRAIT,
  CUTE_CAT,
  MONOGRAM,
}

data class AvatarStyle(
  val kind: AvatarKind,
  val primaryColor: Color,
  val secondaryColor: Color,
  val initials: String = "",
)

data class ChatSummary(
  val id: Long,
  val title: String,
  val chatType: ChatType,
  val avatarStyle: AvatarStyle,
  val isVerified: Boolean = false,
  val isVerifiedAvatarBadge: Boolean = false,
  val isOnline: Boolean = false,
  val isPinned: Boolean = false,
  val isMuted: Boolean = false,
  val isTyping: Boolean = false,
  val lastMessagePreview: String,
  val lastMessageTime: String,
  val sortOrder: Int,
  val unreadCount: Int = 0,
  val memberCount: Int? = null,
)

data class ChatMessage(
  val id: Long,
  val chatId: Long,
  val senderName: String,
  val isOutgoing: Boolean,
  val text: String,
  val timestamp: String,
  val isVoiceNote: Boolean = false,
  val voiceDurationLabel: String? = null,
  val isRead: Boolean = true,
  val replyToPreview: String? = null,
)

data class StorySlide(
  val id: Long,
  val caption: String,
  val timestamp: String,
  val accentStart: Color,
  val accentEnd: Color,
  val emoji: String,
)

data class StoryItem(
  val id: Long,
  val authorId: Long,
  val authorName: String,
  val avatarStyle: AvatarStyle,
  val isAddStory: Boolean = false,
  val isOwnStory: Boolean = false,
  val isOnline: Boolean = false,
  val hasUnseen: Boolean = true,
  val slides: List<StorySlide> = emptyList(),
)

data class ContactItem(
  val id: Long,
  val name: String,
  val username: String,
  val phone: String,
  val bio: String,
  val avatarStyle: AvatarStyle,
  val isOnline: Boolean,
  val lastSeen: String,
  val isVerified: Boolean = false,
)

data class CallLogItem(
  val id: Long,
  val contactId: Long,
  val contactName: String,
  val avatarStyle: AvatarStyle,
  val direction: CallDirection,
  val isVideo: Boolean,
  val timestamp: String,
  val duration: String,
)

data class UserSettings(
  val displayName: String = "Aria Sterling",
  val username: String = "@ariasterling",
  val phone: String = "+1 (415) 890-3412",
  val bio: String = "Connecting people globally 💕",
  val notificationsEnabled: Boolean = true,
  val inAppSoundsEnabled: Boolean = true,
  val liquidGlassGlowEnabled: Boolean = true,
  val showOnlineStatus: Boolean = true,
  val passcodeLockEnabled: Boolean = false,
  val tdLibStatus: String = "TDLib Engine • Synced",
)

data class AccountProfile(
  val id: String,
  val displayName: String,
  val username: String,
  val phone: String,
  val isDemo: Boolean = false,
)

