package com.iksirrafi.game.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iksirrafi.core.Language
import com.iksirrafi.core.Progress
import com.iksirrafi.game.GameViewModel
import com.iksirrafi.game.Screen
import kotlin.math.sin

@Composable
fun MenuScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    val pulse by rememberInfiniteTransition(label = "menu").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "pulse",
    )
    val savedLevel = remember(progress.session) { model.savedLevel }
    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
        Box(Modifier.align(Alignment.TopEnd).padding(16.dp)) { CoinPill(progress.coins) }
        Column(
            Modifier
                .align(Alignment.Center)
                .padding(top = 56.dp)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Logo(pulse)
            Text(
                strings.title,
                style = TextStyle(
                    brush = Brush.horizontalGradient(listOf(Color(0xFFFFD21F), Color(0xFFFF77CC), Color(0xFF35D6F2))),
                    fontSize = 46.sp, fontWeight = FontWeight.Black,
                ),
            )
            Text(strings.subtitle, color = Soft, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            val wide = Modifier.fillMaxWidth()
            GameButton(
                "${strings.play} • ${strings.level} ${progress.unlocked}",
                { model.play(progress.unlocked) },
                wide.graphicsLayer { scaleX = 1f + 0.03f * pulse; scaleY = scaleX },
                icon = Icons.Rounded.PlayArrow, height = 68.dp, fontSize = 22,
            )
            savedLevel?.let {
                GameButton("${strings.resume} • ${strings.level} $it", { model.continueGame() }, wide, BlueButton)
            }
            GameButton(strings.levels, { model.show(Screen.LEVELS) }, wide, GlassButton, Icons.Rounded.GridView)
            GameButton(strings.stats, { model.show(Screen.STATS) }, wide, GlassButton, Icons.Rounded.BarChart)
            GameButton(strings.settings, { model.show(Screen.SETTINGS) }, wide, GlassButton, Icons.Rounded.Settings)
        }
    }
}

/** Sallanan üç iksir şişesi. */
@Composable
private fun Logo(pulse: Float) {
    Canvas(Modifier.size(180.dp, 120.dp)) {
        val w = 36.dp.toPx()
        listOf(0, 4, 7).forEachIndexed { i, color ->
            val x = size.width / 2 + (i - 1) * w * 1.45f - w / 2
            val y = (if (i == 1) 0f else 12.dp.toPx()) + sin(pulse * 3f + i * 2) * 3.dp.toPx()
            val body = size.height - 32.dp.toPx()
            drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(x, y + 16.dp.toPx()), Size(w, body), CornerRadius(w / 2))
            drawRoundRect(
                LiquidColors[color], Offset(x + 3.dp.toPx(), y + 16.dp.toPx() + body * 0.35f),
                Size(w - 6.dp.toPx(), body * 0.62f), CornerRadius(w / 2),
            )
            drawRect(Color.White.copy(alpha = 0.35f), Offset(x + w * 0.25f, y), Size(w * 0.5f, 18.dp.toPx()))
            drawRoundRect(Gold, Offset(x + w * 0.2f, y - 4.dp.toPx()), Size(w * 0.6f, 9.dp.toPx()), CornerRadius(4.dp.toPx()))
            drawRoundRect(Color.White.copy(alpha = 0.6f), Offset(x + 6.dp.toPx(), y + 30.dp.toPx()), Size(4.dp.toPx(), body * 0.5f), CornerRadius(4.dp.toPx()))
        }
    }
}

@Composable
fun LevelsScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    val state = rememberLazyGridState(initialFirstVisibleItemIndex = maxOf(0, progress.unlocked - 9))
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(strings.levels, { model.back() }) { CoinPill(progress.coins) }
        LazyVerticalGrid(
            GridCells.Fixed(4),
            state = state,
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(progress.unlocked + 24) { index ->
                val level = index + 1
                val open = level <= progress.unlocked
                val stars = progress.stars[level]
                val current = level == progress.unlocked
                val shape = RoundedCornerShape(20.dp)
                val colors = when {
                    current -> PinkButton
                    stars != null -> BlueButton
                    else -> GlassButton
                }
                val description = "${strings.level} $level" + if (open) "" else ", ${strings.locked}"
                Column(
                    Modifier
                        .aspectRatio(1f)
                        .graphicsLayer { alpha = if (open) 1f else 0.5f }
                        .clip(shape)
                        .background(Brush.verticalGradient(colors))
                        .border(if (current) 3.dp else 1.dp, if (current) Gold else Color.White.copy(alpha = 0.25f), shape)
                        .semantics { contentDescription = description }
                        .clickable(enabled = open) { model.play(level) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("$level", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    if (!open) Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    else Row {
                        repeat(3) { i ->
                            Icon(
                                Icons.Rounded.Star, null,
                                tint = if (i < (stars ?: 0)) Gold else Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardColor).padding(horizontal = 20.dp, vertical = 12.dp),
    ) { content() }
}

@Composable
private fun ScrollingList(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Panel {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color.White, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Switch(checked, onChange, Modifier.semantics { contentDescription = label })
        }
    }
}

@Composable
fun SettingsScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    var confirm by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(strings.settings, { model.back() })
        ScrollingList {
            Toggle(strings.sound, progress.sound) { on -> model.settings { it.copy(sound = on) } }
            Toggle(strings.music, progress.music) { on -> model.settings { it.copy(music = on) } }
            Toggle(strings.vibration, progress.vibration) { on -> model.settings { it.copy(vibration = on) } }
            Toggle(strings.symbols, progress.symbols) { on -> model.settings { it.copy(symbols = on) } }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.language, color = Color.White, fontSize = 17.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(Language.TR to "Türkçe", Language.EN to "English").forEach { (language, name) ->
                            GameButton(
                                name, { model.settings { it.copy(language = language) } }, Modifier.weight(1f),
                                if (progress.language == language) PinkButton else GlassButton, height = 46.dp,
                            )
                        }
                    }
                }
            }
            GameButton(strings.reset, { confirm = true }, Modifier.fillMaxWidth(), GlassButton)
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(strings.reset) },
            text = { Text(strings.resetQuestion) },
            confirmButton = { TextButton({ confirm = false; model.resetProgress() }) { Text(strings.yes) } },
            dismissButton = { TextButton({ confirm = false }) { Text(strings.cancel) } },
        )
    }
}

@Composable
fun StatsScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    val rows = listOf(
        strings.completedLevels to progress.stars.size,
        strings.totalStars to progress.totalStars,
        strings.perfect to progress.stars.values.count { it == 3 },
        strings.totalPuzzles to progress.totalCompleted,
        strings.totalMoves to progress.totalMoves,
        strings.boostersUsed to progress.boostersUsed,
        strings.coins to progress.coins,
    )
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(strings.stats, { model.back() })
        ScrollingList {
            rows.forEach { (label, value) ->
                Panel {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = Soft, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Text("$value", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
