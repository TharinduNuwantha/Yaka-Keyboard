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

  /** Nine standard Unicode emoji categories with real supported emoji characters. */
  val emojiCategories: List<EmojiCategory> =
    listOf(
      EmojiCategory(
        label = "Smileys",
        icon = "😀",
        emojis =
          listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂",
            "🙂", "🙃", "😉", "😊", "😇", "🥰", "😍", "🤩",
            "😘", "😋", "😜", "🤪", "🤗", "🤔", "🤫", "😏",
            "😌", "😴", "🥳", "😎", "🥺", "😢", "😭", "😬",
          ),
      ),
      EmojiCategory(
        label = "People",
        icon = "🙏",
        emojis =
          listOf(
            "🙏", "👍", "👎", "👏", "🙌", "🤝", "✌️", "🤞",
            "🫶", "💪", "👌", "👋", "🤚", "🖐️", "✋", "🤙",
            "🫶", "☝️", "👆", "👇", "👈", "👉", "👊", "✊",
            "🙋", "🙆", "🤦", "🤷", "👨‍💻", "👩‍💻", "🧑‍🎓", "👪",
          ).distinct(),
      ),
      EmojiCategory(
        label = "Animals",
        icon = "🐘",
        emojis =
          listOf(
            "🐘", "🦚", "🦁", "🐯", "🐶", "🐱", "🐰", "🦊",
            "🐻", "🐼", "🐵", "🐢", "🐬", "🐋", "🦋", "🐝",
            "🦅", "🦜", "🦩", "🐠", "🐙", "🦀", "🌺", "🪷",
          ),
      ),
      EmojiCategory(
        label = "Food",
        icon = "🍛",
        emojis =
          listOf(
            "🍛", "🍚", "🍜", "🍲", "🍞", "🥐", "🍕", "🍔",
            "🍟", "🌮", "🍗", "🥚", "🥥", "🍌", "🥭", "🍍",
            "🍉", "🍎", "🍇", "🍓", "🍵", "☕", "🧃", "🍰",
          ),
      ),
      EmojiCategory(
        label = "Travel",
        icon = "✈️",
        emojis =
          listOf(
            "✈️", "🚗", "🚕", "🚌", "🚆", "🛵", "🚲", "🚤",
            "🚀", "🗺️", "📍", "🏝️", "🏖️", "🏔️", "🌴", "🌅",
            "🌄", "🌊", "🏡", "🏢", "🏥", "🏫", "⛽", "🚦",
          ),
      ),
      EmojiCategory(
        label = "Activities",
        icon = "🏏",
        emojis =
          listOf(
            "🏏", "⚽", "🏀", "🏐", "🎾", "🏸", "🏓", "🎯",
            "🎮", "🎲", "🎨", "🎵", "🎶", "🎸", "🎤", "🎧",
            "🎉", "🎊", "🎈", "🎁", "🏆", "🥇", "🪔", "🎆",
          ),
      ),
      EmojiCategory(
        label = "Objects",
        icon = "📱",
        emojis =
          listOf(
            "📱", "💻", "⌨️", "🖥️", "📷", "🎥", "📺", "🔋",
            "💡", "🔦", "📚", "📖", "📝", "✏️", "📌", "📎",
            "🔒", "🔑", "⏰", "📅", "✉️", "💬", "📞", "🔔",
          ),
      ),
      EmojiCategory(
        label = "Symbols",
        icon = "❤️",
        emojis =
          listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🤍", "🖤",
            "💕", "💖", "💗", "💓", "💞", "✨", "⭐", "🌟",
            "🔥", "💯", "✅", "❌", "⚠️", "❓", "❗", "⚡",
          ),
      ),
      EmojiCategory(
        label = "Flags",
        icon = "🇱🇰",
        emojis =
          listOf(
            "🇱🇰", "🇮🇳", "🇬🇧", "🇺🇸", "🇦🇺", "🇨🇦", "🇸🇬", "🇲🇾",
            "🇦🇪", "🇯🇵", "🇰🇷", "🇩🇪", "🇫🇷", "🇮🇹", "🇳🇿", "🇲🇻",
            "🇵🇰", "🇧🇩", "🇳🇵", "🇹🇭", "🇨🇳", "🇸🇦", "🇶🇦", "🇰🇼",
          ),
      ),
    )

  /** Keyword map powering fast local emoji search without network calls. */
  private val emojiKeywords: Map<String, String> =
    mapOf(
      // Smileys
      "😀" to "happy smile grin", "😃" to "happy smile joy", "😄" to "smile laugh happy",
      "😁" to "grin happy teeth", "😆" to "laugh happy xd", "😅" to "sweat smile relief",
      "🤣" to "rofl laugh funny", "😂" to "lol laugh tears funny", "🙂" to "smile calm nice",
      "🙃" to "upside down silly smile", "😉" to "wink flirt", "😊" to "blush smile cute",
      "😇" to "angel innocent good", "🥰" to "love hearts cute", "😍" to "love heart eyes",
      "🤩" to "star excited wow", "😘" to "kiss love", "😋" to "yum food tasty",
      "😜" to "wink tongue funny", "🤪" to "crazy silly funny", "🤗" to "hug warm",
      "🤔" to "think wonder hmm", "🤫" to "shh quiet secret", "😏" to "smirk",
      "😌" to "relief peaceful", "😴" to "sleep tired zzz", "🥳" to "party celebrate birthday",
      "😎" to "cool sunglasses", "🥺" to "please puppy sad", "😢" to "sad cry tear",
      "😭" to "cry sob sad", "😬" to "awkward grimace",
      // People
      "🙏" to "ayubowan pray thanks please", "👍" to "ok good yes like thumbs", "👎" to "no bad dislike",
      "👏" to "clap bravo", "🙌" to "praise yay hands", "🤝" to "handshake deal agree",
      "✌️" to "peace victory", "🤞" to "luck hope", "🫶" to "heart hands love",
      "💪" to "strong power gym", "👌" to "ok nice fine", "👋" to "wave hi bye hello",
      "🙋" to "question hand me", "🤦" to "facepalm oops", "🤷" to "shrug dunno",
      "👨‍💻" to "developer code laptop man", "👩‍💻" to "developer code laptop woman",
      "🧑‍🎓" to "student graduate study", "👪" to "family",
      // Animals
      "🐘" to "animal elephant aliya sri lanka", "🦚" to "animal peacock bird",
      "🦁" to "animal lion singha", "🐯" to "animal tiger", "🐶" to "animal dog puppy",
      "🐱" to "animal cat kitty", "🐰" to "animal rabbit", "🦊" to "animal fox",
      "🐻" to "animal bear", "🐼" to "animal panda", "🐵" to "animal monkey",
      "🐢" to "animal turtle", "🐬" to "animal dolphin sea", "🐋" to "animal whale ocean",
      "🦋" to "animal butterfly", "🐝" to "animal bee", "🦅" to "animal eagle bird",
      "🦜" to "animal parrot bird", "🌺" to "flower nature", "🪷" to "lotus flower nelum",
      // Food
      "🍛" to "food rice curry bath sri lanka", "🍚" to "food rice", "🍜" to "food noodles kottu",
      "🍲" to "food soup pot", "🍞" to "food bread paan", "🍕" to "food pizza",
      "🍔" to "food burger", "🍟" to "food fries", "🍗" to "food chicken",
      "🥥" to "food coconut pol", "🍌" to "food banana kesel fruit", "🥭" to "food mango amba fruit",
      "🍍" to "food pineapple fruit", "🍉" to "food watermelon fruit", "🍎" to "food apple fruit",
      "🍵" to "food tea ceylon drink", "☕" to "food coffee drink", "🍰" to "food cake birthday",
      // Travel
      "✈️" to "travel plane flight airport", "🚗" to "travel car drive", "🚕" to "travel taxi",
      "🚌" to "travel bus", "🚆" to "travel train", "🛵" to "travel scooter bike",
      "🚲" to "travel bicycle", "🚤" to "travel boat", "🚀" to "travel rocket",
      "🗺️" to "travel map", "📍" to "travel location pin", "🏝️" to "travel island beach",
      "🏖️" to "travel beach", "🏔️" to "travel mountain hill", "🌴" to "travel palm beach",
      "🌅" to "travel sunrise sunset", "🌊" to "travel wave sea ocean", "🏡" to "home house gedara",
      // Activities
      "🏏" to "sport cricket bat ball", "⚽" to "sport football soccer", "🏀" to "sport basketball",
      "🏐" to "sport volleyball", "🎾" to "sport tennis", "🏸" to "sport badminton",
      "🎮" to "game video controller", "🎨" to "art paint", "🎵" to "music song",
      "🎶" to "music notes", "🎸" to "music guitar", "🎧" to "music headphones",
      "🎉" to "party celebrate congrats", "🎊" to "party confetti", "🎈" to "party balloon",
      "🎁" to "party gift birthday", "🏆" to "sport trophy win", "🥇" to "sport gold medal",
      "🪔" to "lamp oil light vesak avurudu party", "🎆" to "fireworks celebrate party",
      // Objects
      "📱" to "object phone mobile", "💻" to "object laptop computer", "⌨️" to "object keyboard",
      "🖥️" to "object desktop computer", "📷" to "object camera photo", "💡" to "object idea light",
      "📚" to "object books study", "📖" to "object book read", "📝" to "object note memo",
      "✏️" to "object pencil write", "📌" to "object pin", "🔒" to "object lock secure",
      "🔑" to "object key", "⏰" to "object alarm clock time", "📅" to "object calendar date",
      "✉️" to "object email mail letter", "💬" to "object chat message sms", "📞" to "object call phone",
      "🔔" to "object bell alert",
      // Symbols
      "❤️" to "symbol heart love red", "🧡" to "symbol heart orange love", "💛" to "symbol heart yellow love",
      "💚" to "symbol heart green love", "💙" to "symbol heart blue love", "💜" to "symbol heart purple love",
      "🤍" to "symbol heart white love", "🖤" to "symbol heart black love", "💕" to "symbol hearts love",
      "💖" to "symbol sparkle heart love", "💗" to "symbol heart love", "💓" to "symbol heartbeat love",
      "💞" to "symbol hearts love", "✨" to "symbol sparkle magic shine", "⭐" to "symbol star fav",
      "🌟" to "symbol star bright", "🔥" to "symbol fire hot lit yaka", "💯" to "symbol 100 perfect",
      "✅" to "symbol ok done check yes", "❌" to "symbol no wrong cancel", "⚠️" to "symbol warning alert",
      "❓" to "symbol question", "❗" to "symbol exclamation", "⚡" to "symbol fast flash power",
      // Flags
      "🇱🇰" to "flag lk sri lanka", "🇮🇳" to "flag in india", "🇬🇧" to "flag uk britain",
      "🇺🇸" to "flag us usa america", "🇦🇺" to "flag au australia", "🇨🇦" to "flag ca canada",
      "🇸🇬" to "flag sg singapore", "🇲🇾" to "flag my malaysia", "🇦🇪" to "flag ae uae dubai",
      "🇯🇵" to "flag jp japan", "🇰🇷" to "flag kr korea", "🇩🇪" to "flag de germany",
      "🇫🇷" to "flag fr france", "🇮🇹" to "flag it italy", "🇳🇿" to "flag nz new zealand",
      "🇲🇻" to "flag mv maldives",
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
