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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iksirrafi.core.Progress
import com.iksirrafi.core.Progression
import com.iksirrafi.game.GameViewModel
import kotlin.math.sin

/** Düğümün yatay konumu (0..1). */
private fun nodeX(level: Int): Float = 0.5f + 0.3f * sin(level * 0.9f)

/** Aşağıdan yukarıya kıvrılan seviye yolu. */
@Composable
fun LevelsScreen(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    val state = rememberLazyListState(initialFirstVisibleItemIndex = maxOf(0, progress.unlocked - 3))
    val pulse by rememberInfiniteTransition(label = "map").animateFloat(
        0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "pulse",
    )
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        ScreenHeader(strings.levels, { model.back() }) { CoinPill(progress.coins) }
        LazyColumn(state = state, reverseLayout = true, contentPadding = PaddingValues(vertical = 24.dp)) {
            items(progress.unlocked + 20) { index ->
                val level = index + 1
                val open = level <= progress.unlocked
                val current = level == progress.unlocked
                val stars = progress.stars[level]
                BoxWithConstraints(Modifier.fillMaxWidth().height(104.dp)) {
                    val x = nodeX(level)
                    Canvas(Modifier.fillMaxSize()) {
                        val here = Offset(size.width * x, size.height / 2)
                        val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 14.dp.toPx()))
                        val color = Color.White.copy(alpha = if (open) 0.8f else 0.3f)
                        val above = Offset(size.width * (x + nodeX(level + 1)) / 2, 0f)
                        drawLine(color, here, above, 6.dp.toPx(), StrokeCap.Round, dash)
                        if (level > 1) {
                            val below = Offset(size.width * (x + nodeX(level - 1)) / 2, size.height)
                            drawLine(color, here, below, 6.dp.toPx(), StrokeCap.Round, dash)
                        }
                    }
                    val description = "${strings.level} $level" + if (open) "" else ", ${strings.locked}"
                    val colors = when {
                        current -> PinkButton
                        stars != null -> BlueButton
                        else -> GlassButton
                    }
                    Column(
                        Modifier.offset(x = maxWidth * x - 40.dp, y = 12.dp).size(80.dp, 92.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Column(
                            Modifier
                                .size(68.dp)
                                .graphicsLayer { scaleX = if (current) 1f + 0.1f * pulse else 1f; scaleY = scaleX }
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(colors))
                                .border(3.dp, if (current) Gold else Color.White.copy(alpha = 0.4f), CircleShape)
                                .semantics { contentDescription = description }
                                .clickable(enabled = open) { model.play(level) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text("$level", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            if (!open) Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        if (stars != null) Row {
                            repeat(3) { i ->
                                Icon(
                                    Icons.Rounded.Star, null,
                                    tint = if (i < stars) Gold else Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    // Özel seviye işaretleri: gizemli (?), dar (!), sandık.
                    val badge = if (Progression.isMystery(level)) "?" else if (Progression.isTight(level)) "!" else null
                    val side = if (x > 0.5f) -74.dp else 44.dp
                    if (badge != null) {
                        Text(
                            badge, color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier.offset(x = maxWidth * x + side, y = 22.dp),
                        )
                    } else if (level % Progress.CHEST_EVERY == 0) {
                        Icon(
                            Icons.Rounded.CardGiftcard, strings.chest, tint = Gold,
                            modifier = Modifier.offset(x = maxWidth * x + side, y = 28.dp).size(34.dp),
                        )
                    }
                }
            }
        }
    }
}
