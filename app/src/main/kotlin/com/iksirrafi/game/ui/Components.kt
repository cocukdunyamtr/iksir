package com.iksirrafi.game.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

val Gold = Color(0xFFFFCB3D)
val CardColor = Color(0xFF2D2468)
val Soft = Color(0xFFC9C3F5)

val PinkButton = listOf(Color(0xFFFF6FA8), Color(0xFFE23D82))
val BlueButton = listOf(Color(0xFF45C6F5), Color(0xFF2876E0))
val GlassButton = listOf(Color(0xFF51459E), Color(0xFF3B317E))

/** Yumuşak geçişli arka plan ve yavaşça yükselen kabarcıklar. */
@Composable
fun AnimatedBackground() {
    val transition = rememberInfiniteTransition(label = "background")
    val time by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart), label = "time",
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1446), Color(0xFF3A2A7C), Color(0xFF12506A))))
        val colors = listOf(Color(0xFFFF6FC8), Color(0xFF35D6F2), Color(0xFFFFD21F), Color(0xFF8B7CFF))
        repeat(18) { i ->
            val speed = 1 + i % 3
            val phase = (time * speed + i * 0.137f) % 1f
            val x = size.width * ((i * 0.618f) % 1f) + sin((phase * 2 * PI + i).toFloat()) * 18.dp.toPx()
            val radius = (8 + (i * 7) % 26).dp.toPx()
            val y = size.height + radius - phase * (size.height + 2 * radius)
            drawCircle(colors[i % 4].copy(alpha = 0.10f), radius, Offset(x, y))
            drawCircle(Color.White.copy(alpha = 0.16f), radius * 0.18f, Offset(x - radius * 0.4f, y - radius * 0.4f))
        }
    }
}

/** Basılınca hafifçe küçülen, parlak yuvarlak düğme. */
@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: List<Color> = PinkButton,
    icon: ImageVector? = null,
    height: Dp = 54.dp,
    fontSize: Int = 17,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "press")
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Brush.verticalGradient(colors))
            .border(1.5.dp, Color.White.copy(alpha = 0.28f), shape)
            .clickable(interaction, indication = null, role = Role.Button, onClick = onClick)
            .heightIn(min = height)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = Color.White, fontSize = fontSize.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun CoinPill(coins: Int) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.3f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.MonetizationOn, LocalStrings.current.coins, tint = Gold, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text("$coins", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Box(Modifier.padding(horizontal = 8.dp, vertical = 8.dp).heightIn(min = 48.dp)) {
        IconButton(onBack, Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, LocalStrings.current.back, tint = Color.White)
        }
        Text(
            title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.Center),
        )
        Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) { trailing() }
    }
}
