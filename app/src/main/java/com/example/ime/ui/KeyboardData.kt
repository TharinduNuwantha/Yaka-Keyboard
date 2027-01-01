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
            "🥳", "😎", "🥺", "😢", "😭", "😮", "😬", "🙌",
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

  /** Lightweight keyword map powering real local emoji search across bundled Unicode emojis. */
  private val emojiKeywords: Map<String, String> =
    mapOf(
      "😀" to "happy smile grin", "😃" to "happy smile joy", "😄" to "smile laugh happy",
      "😁" to "grin happy teeth", "😆" to "laugh happy xd", "😅" to "sweat smile relief",
      "🤣" to "rofl laugh funny", "😂" to "lol laugh tears funny", "🙂" to "smile calm nice",
      "😉" to "wink flirt", "😊" to "blush smile cute", "😇" to "angel innocent good",
      "🥰" to "love hearts cute", "😍" to "love heart eyes", "🤩" to "star excited wow",
      "😘" to "kiss love", "😋" to "yum food tasty", "😜" to "wink tongue funny",
      "🤗" to "hug warm", "🤔" to "think wonder hmm", "🤫" to "shh quiet secret",
      "😏" to "smirk", "😌" to "relief peaceful", "😴" to "sleep tired zzz",
      "🥳" to "party celebrate birthday", "😎" to "cool sunglasses", "🥺" to "please puppy sad",
      "😢" to "sad cry tear", "😭" to "cry sob sad", "😮" to "wow surprise shock",
      "😬" to "awkward grimace", "🙌" to "praise yay hands",
      "❤️" to "heart love red", "🧡" to "heart orange love", "💛" to "heart yellow love",
      "💚" to "heart green love", "💙" to "heart blue love", "💜" to "heart purple love",
      "🤍" to "heart white love", "🖤" to "heart black love", "💕" to "hearts love",
      "💖" to "sparkle heart love", "💗" to "growing heart love", "💓" to "heartbeat love",
      "💞" to "hearts love", "🙏" to "ayubowan pray thanks please", "👍" to "ok good yes like thumbs",
      "👎" to "no bad dislike", "👏" to "clap bravo", "🤝" to "handshake deal agree",
      "✌️" to "peace victory", "🤞" to "luck hope", "🫶" to "heart hands love",
      "💪" to "strong power gym", "👌" to "ok nice fine", "✨" to "sparkle magic shine",
      "🇱🇰" to "sri lanka flag lk island", "🌴" to "palm tree beach tropical", "🌺" to "flower",
      "🪷" to "lotus flower nelum", "🐘" to "elephant aliya", "🦚" to "peacock",
      "🍵" to "tea ceylon", "☕" to "coffee tea drink", "🍛" to "rice curry food bath",
      "🥥" to "coconut pol", "🍌" to "banana kesel fruit", "🥭" to "mango amba fruit",
      "🌊" to "wave sea ocean beach", "🌅" to "sunrise sunset", "☀️" to "sun sunny hot",
      "🌧️" to "rain weather", "🎉" to "party celebrate congrats", "🎊" to "party confetti",
      "🪔" to "lamp oil light vesak avurudu", "🎵" to "music song", "🏏" to "cricket sport bat",
      "✈️" to "plane travel flight", "🚌" to "bus travel", "🏡" to "home house gedara",
      "⭐" to "star fav favorite", "🔥" to "fire hot lit yaka", "💯" to "100 perfect",
      "✅" to "done check yes", "❌" to "no wrong cancel", "⚡" to "fast flash power",
      "💡" to "idea light", "📌" to "pin note", "📱" to "phone mobile", "💻" to "laptop computer",
      "📷" to "camera photo", "🎧" to "music headphones", "⏰" to "alarm time clock",
      "📅" to "calendar date", "📍" to "location map pin", "💬" to "chat message sms",
      "📞" to "call phone", "✉️" to "email mail letter", "🔔" to "bell alert",
      "🎁" to "gift present birthday", "🚗" to "car drive", "🛵" to "scooter bike",
      "🕒" to "clock time", "💤" to "sleep zzz",
    )

  val allEmojis: List<String> = emojiCategories.flatMap { it.emojis }.distinct()

  fun searchEmojis(query: String): List<String> {
    val clean = query.trim().lowercase()
    if (clean.isEmpty()) return allEmojis
    return allEmojis.filter { emoji ->
      emoji.contains(clean) || (emojiKeywords[emoji]?.contains(clean) == true)
    }
  }
}
