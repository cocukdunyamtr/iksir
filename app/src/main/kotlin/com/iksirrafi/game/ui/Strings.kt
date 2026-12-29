package com.iksirrafi.game.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.iksirrafi.core.Difficulty
import com.iksirrafi.core.Language
import com.iksirrafi.game.Notice

class Strings(
    val title: String, val subtitle: String,
    val play: String, val resume: String, val levels: String, val settings: String, val stats: String,
    val level: String, val moves: String, val sorted: String,
    val undo: String, val hint: String, val extra: String, val restart: String, val pause: String,
    val back: String, val mainMenu: String, val paused: String, val keepPlaying: String,
    val won: String, val next: String, val replay: String, val coins: String,
    val sound: String, val music: String, val vibration: String, val symbols: String,
    val language: String, val reset: String, val resetQuestion: String, val yes: String, val cancel: String,
    val completedLevels: String, val totalStars: String, val totalPuzzles: String, val totalMoves: String,
    val boostersUsed: String, val perfect: String, val bottle: String, val empty: String, val locked: String,
    val colorNames: List<String>,
    val daily: String, val gift: String, val claim: String, val claimed: String, val close: String,
    val shop: String, val achievements: String, val bottles: String, val themes: String, val boosters: String,
    val selected: String, val use: String, val chest: String, val openChest: String, val tapChest: String,
    val mystery: String, val tight: String, val day: String, val streak: String, val hidden: String,
    val praise: List<String>,
    val styleNames: List<String>, val themeNames: List<String>,
    val achievementNames: List<String>,
    val difficulty: (Difficulty) -> String,
    val notice: (Notice) -> String,
    val tutorial: (Int) -> String?,
)

private val Turkish = Strings(
    title = "İksir Rafı", subtitle = "Renkleri ayır, rafı düzenle",
    play = "OYNA", resume = "DEVAM ET", levels = "Seviyeler", settings = "Ayarlar", stats = "İstatistikler",
    level = "Seviye", moves = "Hamle", sorted = "Tamamlanan renk",
    undo = "Geri Al", hint = "İpucu", extra = "Ek Şişe", restart = "Yeniden", pause = "Duraklat",
    back = "Geri", mainMenu = "Ana Menü", paused = "Oyun Duraklatıldı", keepPlaying = "OYUNA DÖN",
    won = "Harika İş!", next = "SONRAKİ SEVİYE", replay = "Tekrar Oyna", coins = "Altın",
    sound = "Ses efektleri", music = "Müzik", vibration = "Titreşim", symbols = "Renk sembolleri",
    language = "Dil", reset = "İlerlemeyi Sıfırla",
    resetQuestion = "Tüm seviyeler, yıldızlar ve altınlar silinecek. Emin misin?",
    yes = "Evet, sıfırla", cancel = "Vazgeç",
    completedLevels = "Tamamlanan seviye", totalStars = "Toplam yıldız", totalPuzzles = "Çözülen bulmaca",
    totalMoves = "Bitirilen oyunlardaki hamle", boostersUsed = "Kullanılan güçlendirici",
    perfect = "Üç yıldızlı seviye", bottle = "Şişe", empty = "boş", locked = "kilitli",
    colorNames = listOf("kırmızı", "mavi", "sarı", "yeşil", "mor", "turuncu", "pembe", "camgöbeği", "kahverengi", "gri"),
    daily = "Günlük Bulmaca", gift = "Günlük Hediye", claim = "Al", claimed = "Alındı", close = "Kapat",
    shop = "Mağaza", achievements = "Başarımlar", bottles = "Şişeler", themes = "Temalar", boosters = "Güçlendiriciler",
    selected = "Seçili", use = "Kullan", chest = "Sandık", openChest = "SANDIĞI AÇ", tapChest = "Açmak için sandığa dokun",
    mystery = "Gizemli", tight = "Dar Raf", day = "Gün", streak = "Seri", hidden = "gizli",
    praise = listOf("Güzel!", "Harika!", "Süper!", "Muhteşem!", "Efsane!"),
    styleNames = listOf("Klasik", "Tüp", "İksir Balonu", "Kristal"),
    themeNames = listOf("Gece", "Okyanus", "Gün Batımı", "Orman", "Uzay"),
    achievementNames = listOf(
        "İlk karışım", "25 seviye bitir", "100 seviye bitir", "10 seviyede üç yıldız", "50 seviyede üç yıldız",
        "150 yıldız topla", "İlk günlük bulmaca", "7 günlük seri", "5 sandık aç", "5 gizemli seviye çöz",
    ),
    difficulty = {
        when (it) {
            Difficulty.TUTORIAL -> "Öğretici"
            Difficulty.EASY -> "Kolay"
            Difficulty.MEDIUM -> "Orta"
            Difficulty.HARD -> "Zor"
            Difficulty.ADVANCED -> "İleri"
            Difficulty.EXPERT -> "Uzman"
        }
    },
    notice = {
        when (it) {
            Notice.DEAD_END -> "Buradan çözüm yok. Geri al, ek şişe kullan ya da yeniden başla."
            Notice.NO_HINT -> "Şu an bir ipucu bulunamadı. Birkaç hamle geri almayı dene."
            Notice.NOT_ENOUGH_COINS -> "Yeterli altının yok. Seviye bitirerek altın kazan."
            Notice.BOTTLE_ALREADY_ADDED -> "Bu seviyede ek şişe zaten kullanıldı."
            Notice.NOTHING_TO_UNDO -> "Geri alınacak hamle yok."
        }
    },
    tutorial = {
        when (it) {
            1 -> "Bir şişeye dokun, sonra sıvıyı dökeceğin şişeye dokun."
            2 -> "Sıvı yalnızca boş şişeye ya da aynı renkteki sıvının üstüne dökülür."
            3 -> "Her rengi tek şişede toplayınca seviye tamamlanır."
            4 -> "Hata mı yaptın? Geri Al düğmesini kullan."
            5 -> "Takılırsan İpucu sana bir hamle gösterir."
            else -> null
        }
    },
)

private val English = Strings(
    title = "Potion Shelf", subtitle = "Sort the colors, tidy the shelf",
    play = "PLAY", resume = "CONTINUE", levels = "Levels", settings = "Settings", stats = "Statistics",
    level = "Level", moves = "Moves", sorted = "Colors done",
    undo = "Undo", hint = "Hint", extra = "Bottle", restart = "Restart", pause = "Pause",
    back = "Back", mainMenu = "Main Menu", paused = "Game Paused", keepPlaying = "RESUME",
    won = "Well Done!", next = "NEXT LEVEL", replay = "Replay", coins = "Coins",
    sound = "Sound effects", music = "Music", vibration = "Vibration", symbols = "Color symbols",
    language = "Language", reset = "Reset Progress",
    resetQuestion = "All levels, stars and coins will be erased. Are you sure?",
    yes = "Yes, reset", cancel = "Cancel",
    completedLevels = "Levels completed", totalStars = "Total stars", totalPuzzles = "Puzzles solved",
    totalMoves = "Moves in finished games", boostersUsed = "Boosters used",
    perfect = "Three-star levels", bottle = "Bottle", empty = "empty", locked = "locked",
    colorNames = listOf("red", "blue", "yellow", "green", "purple", "orange", "pink", "cyan", "brown", "gray"),
    daily = "Daily Puzzle", gift = "Daily Gift", claim = "Claim", claimed = "Claimed", close = "Close",
    shop = "Shop", achievements = "Achievements", bottles = "Bottles", themes = "Themes", boosters = "Boosters",
    selected = "Selected", use = "Use", chest = "Chest", openChest = "OPEN CHEST", tapChest = "Tap the chest to open",
    mystery = "Mystery", tight = "Tight Shelf", day = "Day", streak = "Streak", hidden = "hidden",
    praise = listOf("Nice!", "Great!", "Super!", "Amazing!", "Legendary!"),
    styleNames = listOf("Classic", "Tube", "Potion Flask", "Crystal"),
    themeNames = listOf("Night", "Ocean", "Sunset", "Forest", "Space"),
    achievementNames = listOf(
        "First mix", "Clear 25 levels", "Clear 100 levels", "Three stars on 10 levels", "Three stars on 50 levels",
        "Collect 150 stars", "First daily puzzle", "7 day streak", "Open 5 chests", "Solve 5 mystery levels",
    ),
    difficulty = { it.name.lowercase().replaceFirstChar { c -> c.uppercaseChar() } },
    notice = {
        when (it) {
            Notice.DEAD_END -> "No solution from here. Undo, add a bottle or restart."
            Notice.NO_HINT -> "No hint found right now. Try undoing a few moves."
            Notice.NOT_ENOUGH_COINS -> "Not enough coins. Finish levels to earn more."
            Notice.BOTTLE_ALREADY_ADDED -> "The extra bottle is already in use."
            Notice.NOTHING_TO_UNDO -> "Nothing to undo."
        }
    },
    tutorial = {
        when (it) {
            1 -> "Tap a bottle, then tap the bottle to pour into."
            2 -> "Pour only into an empty bottle or onto the same color."
            3 -> "Gather each color into one bottle to finish."
            4 -> "Made a mistake? Use Undo."
            5 -> "Stuck? Hint shows you a move."
            else -> null
        }
    },
)

fun stringsFor(language: Language): Strings = if (language == Language.EN) English else Turkish

val LocalStrings = staticCompositionLocalOf { Turkish }
