package com.iksirrafi.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.iksirrafi.core.Language
import com.iksirrafi.core.Theme
import com.iksirrafi.game.GameViewModel
import com.iksirrafi.game.Screen

@Composable
fun GameApp(model: GameViewModel) {
    val progress = model.progress
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFF6FA8), surface = CardColor)) {
        CompositionLocalProvider(LocalStrings provides stringsFor(progress?.language ?: Language.TR)) {
            Box(Modifier.fillMaxSize()) {
                AnimatedBackground(progress?.theme ?: Theme.NIGHT)
                if (progress == null) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = Gold)
                } else {
                    BackHandler(enabled = model.screen != Screen.MENU || model.showGifts || model.showChest) { model.back() }
                    AnimatedContent(
                        targetState = model.screen,
                        transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith fadeOut() },
                        label = "screen",
                    ) { screen ->
                        when (screen) {
                            Screen.MENU -> MenuScreen(model, progress)
                            Screen.GAME -> GameScreen(model, progress)
                            Screen.LEVELS -> LevelsScreen(model, progress)
                            Screen.SETTINGS -> SettingsScreen(model, progress)
                            Screen.STATS -> StatsScreen(model, progress)
                            Screen.SHOP -> ShopScreen(model, progress)
                            Screen.ACHIEVEMENTS -> AchievementsScreen(model, progress)
                        }
                    }
                    if (model.showGifts) GiftOverlay(model, progress)
                    if (model.showChest) ChestOverlay(model)
                }
            }
        }
    }
}
