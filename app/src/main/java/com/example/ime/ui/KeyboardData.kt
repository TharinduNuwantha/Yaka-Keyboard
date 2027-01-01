package com.example.ime.ui

data class EmojiCategory(val label: String, val icon: String, val emojis: List<String>)

object KeyboardData {
  val letterRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
  val letterRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
  val letterRow3 = listOf("z", "x", "c", "v", "b", "n", "m")

  val symbols1Row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
  val symbols1Row2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
  val symbols1Row3 = listOf("*", "\"", "'", ":", ";", "!", "?")

  val symbols2Row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "△")
  val symbols2Row2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
  val symbols2Row3 = listOf("%", "©", "®", "™", "✓", "[", "]")

  val emailShortcuts = listOf("@", ".com", ".lk", "_", "-")
  val urlShortcuts = listOf("https://", "/", ".com", ".lk", "www.")

  val emojiCategories: List<EmojiCategory> =
    listOf(
      EmojiCategory(
        label = "Smileys",
        icon = "😀",
        emojis =
          listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
            "🙂", "😉", "😊", "😇", "🥰", "😍", "🤩", "😘",
            "😋", "😜", "🤗", "🤔", "🤫", "😏", "😌", "😴",
            "🥳", "😎", "🥺", "😢", "😭", "😮", "😅", "🙌",
          ),
      ),
      EmojiCategory(
        label = "Hearts",
        icon = "❤️",
        emojis =
          listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🤍", "🖤",
            "💕", "💖", "💗", "💓", "💞", "🙏", "👍", "👎",
            "👏", "🤝", "✌️", "🤞", "🫶", "💪", "👌", "✨",
          ),
      ),
      EmojiCategory(
        label = "Island",
        icon = "🇱🇰",
        emojis =
          listOf(
            "🇱🇰", "🌴", "🌺", "🪷", "🐘", "🦚", "🍵", "☕",
            "🍛", "🥥", "🍌", "🥭", "🌊", "🌅", "☀️", "🌧️",
            "🎉", "🎊", "🪔", "🎵", "🏏", "✈️", "🚌", "🏡",
          ),
      ),
      EmojiCategory(
        label = "Everyday",
        icon = "⭐",
        emojis =
          listOf(
            "⭐", "🔥", "💯", "✅", "❌", "⚡", "💡", "📌",
            "📱", "💻", "📷", "🎧", "⏰", "📅", "📍", "💬",
            "📞", "✉️", "🔔", "🎁", "🚗", "🛵", "🕒", "💤",
          ),
      ),
    )
}
