package com.iksirrafi.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iksirrafi.core.Achievement
import com.iksirrafi.core.Booster
import com.iksirrafi.core.BottleStyle
import com.iksirrafi.core.Progress
import com.iksirrafi.core.Theme
import com.iksirrafi.game.GameViewModel

@Composable
private fun Card(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardColor).padding(16.dp)) { content() }
}

@Composable
private fun Section(text: String) =
    Text(text, color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 8.dp))

@Composable
private fun PriceButton(owned: Boolean, selected: Boolean, price: Int, onClick: () -> Unit) {
    val strings = LocalStrings.current
    val label = when {
        selected -> strings.selected
        owned -> strings.use
        else -> "$price"
    }
    GameButton(
        label, onClick, Modifier.width(130.dp),
        if (selected) PinkButton else if (owned) BlueButton else GoldButton,
        if (owned) null else Icons.Rounded.MonetizationOn, 44.dp, 15,
    )
}

@Composable
fun ShopScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(strings.shop, { model.back() }) { CoinPill(progress.coins) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Section(strings.bottles)
            BottleStyle.entries.forEach { style ->
                Card {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        BottlePreview(style)
                        Text(strings.styleNames[style.ordinal], color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
                        PriceButton(style in progress.styles, progress.style == style, style.price) {
                            model.purchase { it.choose(style) }
                        }
                    }
                }
            }
            Section(strings.themes)
            Theme.entries.forEach { theme ->
                Card {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Brush.verticalGradient(themeColors(theme))))
                        Text(strings.themeNames[theme.ordinal], color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f).padding(start = 12.dp))
                        PriceButton(theme in progress.themes, progress.theme == theme, theme.price) {
                            model.purchase { it.choose(theme) }
                        }
                    }
                }
            }
            Section(strings.boosters)
            Booster.entries.forEach { booster ->
                val name = when (booster) {
                    Booster.UNDO -> strings.undo
                    Booster.HINT -> strings.hint
                    Booster.EXTRA_BOTTLE -> strings.extra
                }
                Card {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("$name  ×${progress.stock(booster)}", color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f))
                        PriceButton(false, false, booster.price) { model.purchase { it.buyBooster(booster) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottlePreview(style: BottleStyle) {
    val width = with(LocalDensity.current) { 22.dp.toPx() }
    val cache = remember(style, width) { BottleCache(style, width) }
    Canvas(Modifier.size(34.dp, 84.dp)) {
        drawBottle(Offset(size.width / 2, 6.dp.toPx()), cache, listOf(Layer(1, 1f), Layer(6, 1f), Layer(2, 1f)), Look())
    }
}

@Composable
fun AchievementsScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(strings.achievements, { model.back() }) { CoinPill(progress.coins) }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Achievement.entries.forEach { achievement ->
                val value = minOf(progress.achievementValue(achievement), achievement.target)
                Card {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(strings.achievementNames[achievement.ordinal], color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator(
                                progress = { value / achievement.target.toFloat() },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = Gold,
                                trackColor = Color.White.copy(alpha = 0.16f),
                            )
                            Text("$value/${achievement.target}  •  +${achievement.coins} ${strings.coins}", color = Soft, fontSize = 12.sp)
                        }
                        when {
                            achievement in progress.claimed -> Text("✓", color = Gold, fontSize = 28.sp)
                            progress.canClaim(achievement) -> GameButton(
                                strings.claim, { model.purchase { it.claim(achievement) } }, colors = GoldButton, height = 42.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}
