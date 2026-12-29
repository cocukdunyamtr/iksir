package com.iksirrafi.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iksirrafi.core.Progress
import com.iksirrafi.core.Reward
import com.iksirrafi.game.GameViewModel
import com.iksirrafi.game.Screen
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun CompleteOverlay(model: GameViewModel, progress: Progress, reward: Reward) {
    val strings = LocalStrings.current
    val stars = remember(reward) { List(3) { Animatable(0f) } }
    val coins = remember(reward) { Animatable(0f) }
    LaunchedEffect(reward) {
        repeat(reward.stars) { i ->
            delay(250)
            stars[i].animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
        }
    }
    LaunchedEffect(reward) {
        delay(500)
        coins.animateTo(1f, tween(900, easing = LinearEasing))
    }

    Box(Modifier.fillMaxSize()) {
        Overlay {
            Text(strings.won, color = Gold, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Box(contentAlignment = Alignment.Center) {
            LightRays(Modifier.size(260.dp, 110.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                repeat(3) { i ->
                    val size = if (i == 1) 92.dp else 70.dp
                    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Star, null, tint = Color.White.copy(alpha = 0.16f), modifier = Modifier.fillMaxSize())
                        Icon(
                            Icons.Rounded.Star, null, tint = Gold,
                            modifier = Modifier.fillMaxSize().graphicsLayer {
                                scaleX = stars[i].value
                                scaleY = stars[i].value
                                rotationZ = (1 - stars[i].value) * 180f
                            },
                        )
                    }
                }
            }
            }
            Text("${strings.moves}: ${reward.moves}", color = Color.White, fontSize = 18.sp)
            Box(Modifier.fillMaxWidth().height(56.dp), contentAlignment = Alignment.Center) {
                // Altınlar sayaca doğru uçar.
                Canvas(Modifier.fillMaxSize()) {
                    val t = coins.value
                    if (reward.coins > 0) repeat(10) { i ->
                        val local = (t * 1.6f - i * 0.06f).coerceIn(0f, 1f)
                        if (local > 0f && local < 1f) {
                            val start = Offset(size.width * (i / 9f), size.height * 2.2f)
                            val end = Offset(size.width * 0.42f, size.height / 2)
                            drawCircle(Gold, 7.dp.toPx(), start + (end - start) * local)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MonetizationOn, strings.coins, tint = Gold, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("+${(reward.coins * coins.value).toInt()}", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                }
            }
            CoinPill(progress.coins)
            val width = Modifier.fillMaxWidth()
            val daily = model.session?.isDaily == true
            if (daily) {
                Text("${strings.streak}: ${progress.dailyStreak}", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Black)
            } else {
                // Sandığa ne kadar kaldığı.
                val steps = if (progress.chestsReady > 0 && progress.chestSteps == 0) Progress.CHEST_EVERY else progress.chestSteps
                Text("${strings.chest} $steps/${Progress.CHEST_EVERY}", color = Soft, fontSize = 13.sp)
                LinearProgressIndicator(
                    progress = { steps / Progress.CHEST_EVERY.toFloat() },
                    modifier = width.height(10.dp),
                    color = Gold,
                    trackColor = Color.White.copy(alpha = 0.16f),
                )
            }
            if (progress.chestsReady > 0) {
                GameButton(strings.openChest, { model.openChestScreen() }, width, GoldButton, Icons.Rounded.CardGiftcard, 60.dp, 19)
            }
            if (!daily) {
                GameButton(strings.next, { model.nextLevel() }, width, icon = Icons.Rounded.PlayArrow, height = 60.dp, fontSize = 19)
            }
            GameButton(strings.replay, { model.replay() }, width, BlueButton, Icons.Rounded.Refresh)
            GameButton(strings.mainMenu, { model.show(Screen.MENU) }, width, GlassButton, Icons.Rounded.Home)
        }
        Confetti(reward)
    }
}

@Composable
fun Confetti(key: Any) {
    val time = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { time.animateTo(1f, tween(3200, easing = LinearEasing)) }
    Canvas(Modifier.fillMaxSize()) {
        val t = time.value
        if (t >= 1f) return@Canvas
        val random = Random(42)
        repeat(130) { i ->
            val x = random.nextFloat() * size.width
            val delayed = random.nextFloat() * 0.35f
            val speed = 1.1f + random.nextFloat()
            val y = -20.dp.toPx() + (t - delayed) * speed * size.height * 1.3f
            if (t > delayed) {
                val center = Offset(x + sin(t * 14 + i) * 16.dp.toPx(), y)
                rotate(t * 900 + i * 37, center) {
                    drawRect(LiquidColors[i % 8], center - Offset(4.dp.toPx(), 6.dp.toPx()), Size(8.dp.toPx(), 12.dp.toPx()))
                }
            }
        }
    }
}
