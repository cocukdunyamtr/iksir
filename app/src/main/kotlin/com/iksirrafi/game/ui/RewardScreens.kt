package com.iksirrafi.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iksirrafi.core.Gift
import com.iksirrafi.core.Progress
import com.iksirrafi.game.GameViewModel
import kotlin.math.PI
import kotlin.math.sin

/** Dönen ışık huzmeleri. */
@Composable
fun LightRays(modifier: Modifier) {
    val angle by rememberInfiniteTransition(label = "rays").animateFloat(
        0f, 360f, infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart), label = "angle",
    )
    Canvas(modifier) {
        val radius = size.width * 0.6f
        rotate(angle) {
            repeat(12) { i ->
                rotate(i * 30f) {
                    val ray = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x - radius * 0.09f, center.y - radius)
                        lineTo(center.x + radius * 0.09f, center.y - radius)
                        close()
                    }
                    drawPath(ray, Gold.copy(alpha = 0.14f))
                }
            }
        }
    }
}

private fun giftText(gift: Gift, strings: Strings): String = buildList {
    if (gift.coins > 0) add("+${gift.coins} ${strings.coins}")
    if (gift.undos > 0) add("+${gift.undos} ${strings.undo}")
    if (gift.hints > 0) add("+${gift.hints} ${strings.hint}")
    if (gift.extraBottles > 0) add("+${gift.extraBottles} ${strings.extra}")
}.joinToString("\n")

@Composable
fun GiftOverlay(model: GameViewModel, progress: Progress) {
    val strings = LocalStrings.current
    val today = model.today
    val open = progress.canClaimGift(today)
    val next = progress.nextGiftIndex(today)
    Overlay {
        Text(strings.gift, color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Black)
        Progress.DAILY_GIFTS.withIndex().chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (i, gift) ->
                    val number = i + 1
                    val taken = if (open) number < next else number <= progress.giftStreak
                    val current = open && number == next
                    val shape = RoundedCornerShape(14.dp)
                    Column(
                        Modifier
                            .weight(1f)
                            .graphicsLayer { alpha = if (taken) 0.45f else 1f }
                            .clip(shape)
                            .background(if (current) Color(0xFFE23D82) else Color(0xFF443A8C))
                            .border(2.dp, if (current) Gold else Color.Transparent, shape)
                            .padding(vertical = 8.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("${strings.day} $number", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (taken) "✓" else giftText(gift, strings),
                            color = Color.White, fontSize = 10.sp, lineHeight = 13.sp, textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        if (open) {
            GameButton(strings.claim, { model.claimGift() }, Modifier.fillMaxWidth(), GoldButton, height = 58.dp, fontSize = 20)
        } else {
            Text(strings.claimed, color = Soft, fontSize = 16.sp)
        }
        GameButton(strings.close, { model.closeGifts() }, Modifier.fillMaxWidth(), GlassButton)
    }
}

/** Sallanan sandık; dokununca kapağı açılır ve ödüller çıkar. */
@Composable
fun ChestOverlay(model: GameViewModel) {
    val strings = LocalStrings.current
    val gift = model.chestGift
    val lid = remember { Animatable(0f) }
    LaunchedEffect(gift) {
        if (gift != null) lid.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }
    val shake by rememberInfiniteTransition(label = "chest").animateFloat(
        0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "shake",
    )
    Box(Modifier.fillMaxSize()) {
        Overlay {
            Text(strings.chest, color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Box(contentAlignment = Alignment.Center) {
                if (gift != null) LightRays(Modifier.size(280.dp, 200.dp))
                Canvas(
                    Modifier
                        .size(180.dp, 160.dp)
                        .graphicsLayer {
                            rotationZ = if (gift == null && shake < 0.4f) sin(shake * 25f * PI.toFloat() / 2) * 6f else 0f
                        }
                        .clickable(remember { MutableInteractionSource() }, indication = null) { model.openChest() },
                ) {
                    val w = size.width
                    val h = size.height
                    val wood = Color(0xFF9B5A2A)
                    drawRoundRect(wood, Offset(w * 0.08f, h * 0.5f), Size(w * 0.84f, h * 0.45f), CornerRadius(14.dp.toPx()))
                    drawRect(Gold, Offset(w * 0.08f, h * 0.62f), Size(w * 0.84f, h * 0.07f))
                    if (lid.value > 0.05f) {
                        drawOval(Color(0xFFFFF4B0), Offset(w * 0.14f, h * 0.44f), Size(w * 0.72f, h * 0.13f))
                    }
                    rotate(-34f * lid.value, Offset(w * 0.08f, h * 0.5f)) {
                        val top = h * 0.24f - lid.value * h * 0.08f
                        drawRoundRect(Color(0xFFB76E35), Offset(w * 0.06f, top), Size(w * 0.88f, h * 0.27f), CornerRadius(28.dp.toPx()))
                        drawRect(Gold, Offset(w * 0.06f, top + h * 0.2f), Size(w * 0.88f, h * 0.07f))
                        drawRoundRect(Gold, Offset(w * 0.43f, top + h * 0.17f), Size(w * 0.14f, h * 0.19f), CornerRadius(6.dp.toPx()))
                    }
                }
            }
            if (gift == null) {
                Text(strings.tapChest, color = Soft, fontSize = 15.sp)
                GameButton(strings.openChest, { model.openChest() }, Modifier.fillMaxWidth(), GoldButton)
            } else {
                Text(
                    giftText(gift, strings), color = Color.White, fontSize = 22.sp, lineHeight = 30.sp,
                    fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { scaleX = lid.value; scaleY = lid.value },
                )
                GameButton(strings.claim, { model.closeChest() }, Modifier.fillMaxWidth())
            }
        }
        if (gift != null) Confetti(gift)
    }
}
