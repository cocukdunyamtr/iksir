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
            3 -> "Her şişede tek renk kalınca seviye tamamlanır."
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
            3 -> "The level ends when every bottle holds a single color."
            4 -> "Made a mistake? Use Undo."
            5 -> "Stuck? Hint shows you a move."
            else -> null
        }
    },
)

fun stringsFor(language: Language): Strings = if (language == Language.EN) English else Turkish

val LocalStrings = staticCompositionLocalOf { Turkish }
