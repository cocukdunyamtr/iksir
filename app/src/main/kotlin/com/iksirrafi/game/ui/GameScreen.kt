package com.iksirrafi.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iksirrafi.core.Booster
import com.iksirrafi.core.Progress
import com.iksirrafi.core.Progression
import com.iksirrafi.core.Rules
import com.iksirrafi.game.GameViewModel
import com.iksirrafi.game.Screen
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GameScreen(model: GameViewModel, progress: Progress) {
    val session = model.session ?: return
    val strings = LocalStrings.current
    val level = session.level.number
    val colors = session.level.tubes.sumOf { it.size } / Rules.CAPACITY
    val done = session.tubes.count { Rules.isComplete(it) }
    val bar by animateFloatAsState((done / colors.coerceAtLeast(1).toFloat()).coerceAtMost(1f), label = "progress")

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ model.setPause(true) }) {
                    Icon(Icons.Rounded.Pause, strings.pause, tint = Color.White)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (session.isDaily) strings.daily else "${strings.level} $level", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    val kind = when {
                        session.isMystery -> "?  ${strings.mystery}"
                        !session.isDaily && Progression.isTight(level) -> "!  ${strings.tight}"
                        session.isDaily -> "${strings.streak}: ${progress.currentStreak(model.today)}"
                        else -> strings.difficulty(Progression.difficulty(level))
                    }
                    Text(kind, color = if (session.isMystery) Gold else Soft, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                CoinPill(progress.coins)
            }
            LinearProgressIndicator(
                progress = { bar },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp).height(8.dp),
                color = Gold,
                trackColor = Color.White.copy(alpha = 0.16f),
            )
            Text("${strings.sorted} $done/$colors  •  ${strings.moves} ${session.moves}", color = Soft, fontSize = 13.sp)
            strings.tutorial(level)?.let { Banner(it) }

            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            BottleBoard(
                tubes = session.tubes,
                selected = model.selected,
                pour = model.pour,
                shake = model.shake,
                hint = model.hint,
                hidden = session.hidden,
                symbols = progress.symbols,
                style = progress.style,
                burst = model.burst,
                celebrating = model.celebrating,
                level = level,
                onTap = model::tap,
                onPourFinished = model::pourFinished,
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            )
            model.burst?.takeIf { it.count > 0 }?.let { Praise(it.id, strings.praise[minOf(it.count, strings.praise.size) - 1]) }
            }

            model.notice?.let { Banner(strings.notice(it)) }
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                BoosterButton(Icons.AutoMirrored.Rounded.Undo, strings.undo, progress, Booster.UNDO, session.canUndo, model::undo)
                BoosterButton(Icons.Rounded.Lightbulb, strings.hint, progress, Booster.HINT, true, model::requestHint, model.thinking)
                BoosterButton(Icons.Rounded.AddCircle, strings.extra, progress, Booster.EXTRA_BOTTLE, !session.extraBottle, model::addBottle)
                BoosterButton(Icons.Rounded.Refresh, strings.restart, progress, null, true, model::restart)
            }
        }

        AnimatedVisibility(model.paused, enter = fadeIn(), exit = fadeOut()) {
            Overlay {
                Text(strings.paused, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                val width = Modifier.fillMaxWidth()
                GameButton(strings.keepPlaying, { model.setPause(false) }, width, icon = Icons.Rounded.PlayArrow)
                GameButton(strings.restart, { model.restart() }, width, BlueButton, Icons.Rounded.Refresh)
                GameButton(strings.settings, { model.show(Screen.SETTINGS) }, width, GlassButton, Icons.Rounded.Settings)
                GameButton(strings.mainMenu, { model.show(Screen.MENU) }, width, GlassButton, Icons.Rounded.Home)
            }
        }

        model.reward?.let { CompleteOverlay(model, progress, it) }
    }
}

/** Ekranda büyüyüp süzülerek kaybolan övgü yazısı. */
@Composable
private fun Praise(id: Int, text: String) {
    val time = remember(id) { Animatable(0f) }
    LaunchedEffect(id) { time.animateTo(1f, tween(1200, easing = LinearEasing)) }
    val t = time.value
    if (t < 1f) {
        Text(
            text,
            style = TextStyle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF1A8), Color(0xFFFF9F2E))),
                fontSize = 44.sp, fontWeight = FontWeight.Black,
                shadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset(0f, 6f), 12f),
            ),
            modifier = Modifier.padding(top = 8.dp).graphicsLayer {
                val grow = (t * 5f).coerceAtMost(1f)
                scaleX = 0.4f + 0.6f * grow + 0.15f * sin(grow * PI.toFloat())
                scaleY = scaleX
                alpha = ((1f - t) * 3f).coerceAtMost(1f)
                translationY = -t * 60f
            },
        )
    }
}

@Composable
private fun Banner(text: String) {
    Text(
        text,
        color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

/** Stok varsa adedini, yoksa altın fiyatını gösterir. */
@Composable
private fun BoosterButton(
    icon: ImageVector,
    label: String,
    progress: Progress,
    booster: Booster?,
    enabled: Boolean,
    onClick: () -> Unit,
    busy: Boolean = false,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled && !busy, role = Role.Button, onClick = onClick)
            .padding(4.dp),
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(Brush.verticalGradient(BlueButton)),
            contentAlignment = Alignment.Center,
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(26.dp), color = Color.White)
            else Icon(icon, null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.heightIn(min = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            if (booster != null) {
                val stock = progress.stock(booster)
                if (stock > 0) {
                    Text("×$stock", color = Soft, fontSize = 12.sp)
                } else {
                    Icon(Icons.Rounded.MonetizationOn, LocalStrings.current.coins, tint = Gold, modifier = Modifier.size(13.dp))
                    Text(" ${booster.price}", color = Gold, fontSize = 12.sp)
                }
            }
        }
    }
}

/** Arkadaki dokunuşları engelleyen karartmalı kart. */
@Composable
fun Overlay(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.66f))
            .clickable(remember { MutableInteractionSource() }, indication = null) {}
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(CardColor)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            content()
            Spacer(Modifier.height(0.dp))
        }
    }
}
