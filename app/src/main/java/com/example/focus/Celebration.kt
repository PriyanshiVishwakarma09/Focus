package com.example.focus

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focus.ui.theme.*
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

sealed interface Celebration {
    data class LevelUnlocked(val number: Int, val name: String) : Celebration
    data class CrownEarned(val goal: String) : Celebration
}

private class Piece(
    val x0: Float, val y0: Float, val vx: Float, val vy: Float,
    val color: Color, val size: Float, val rot: Float, val spin: Float, val round: Boolean
)

/** Party-popper confetti shooting from both bottom corners. Re-fires whenever [trigger] changes. */
@Composable
fun Confetti(trigger: Int, count: Int, modifier: Modifier = Modifier) {
    var time by remember { mutableFloatStateOf(-1f) }
    var pieces by remember { mutableStateOf(emptyList<Piece>()) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    val dens = LocalDensity.current.density

    LaunchedEffect(trigger) {
        if (trigger == 0 || box.width == 0) return@LaunchedEffect
        val w = box.width.toFloat(); val h = box.height.toFloat()
        val colors = listOf(Blush, Butter, Matcha, Caramel, Color(0xFFFF8FA3), Color(0xFF8ED1FC), Color.White)
        pieces = List(count) { i ->
            val left = i % 2 == 0
            val deg = if (left) -(45 + Random.nextFloat() * 35) else -(100 + Random.nextFloat() * 35)
            val a = Math.toRadians(deg.toDouble())
            val speed = h * (0.9f + Random.nextFloat() * 0.9f)
            Piece(
                x0 = if (left) w * 0.04f else w * 0.96f, y0 = h * 0.88f,
                vx = (cos(a) * speed).toFloat(), vy = (sin(a) * speed).toFloat(),
                color = colors.random(), size = (5 + Random.nextFloat() * 7) * dens,
                rot = Random.nextFloat() * 360f, spin = (Random.nextFloat() - .5f) * 900f,
                round = Random.nextInt(4) == 0
            )
        }
        val start = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val t = (now - start) / 1_000_000_000f
            time = t
            if (t > 3.2f) break
        }
        time = -1f
        pieces = emptyList()
    }

    Canvas(modifier.onSizeChanged { box = it }) {
        val t = time
        if (t >= 0f) {
            val g = size.height * 1.5f
            val d = (1f - exp(-1.6f * t)) / 1.6f
            val fade = (1f - (t - 2.4f) / 0.8f).coerceIn(0f, 1f)
            for (p in pieces) {
                val x = p.x0 + p.vx * d
                val y = p.y0 + p.vy * d + 0.5f * g * t * t
                val c = p.color.copy(alpha = fade)
                if (p.round) drawCircle(c, p.size / 2, Offset(x, y))
                else rotate(p.rot + p.spin * t, Offset(x, y)) {
                    drawRect(c, Offset(x - p.size / 2, y - p.size / 4), Size(p.size, p.size / 2))
                }
            }
        }
    }
}

/** Pop-up card: "Level 3 unlocked!" / "You earned a crown!" */
@Composable
fun CelebrationBanner(event: Celebration?, visible: Boolean, modifier: Modifier = Modifier) {
    val scale by animateFloatAsState(if (visible) 1f else 0f, spring(dampingRatio = 0.45f, stiffness = 300f), label = "banner")
    if (event == null || scale < 0.01f) return
    val (emoji, title, sub) = when (event) {
        is Celebration.LevelUnlocked -> Triple("🎉", "Level ${event.number} unlocked!", event.name)
        is Celebration.CrownEarned -> Triple("👑", "You earned a crown!", event.goal)
    }
    Box(modifier.scale(scale).padding(horizontal = 36.dp)) {
        Chunky(RoundedCornerShape(28.dp), Milk, Color(0xFFE2B94F), Modifier.fillMaxWidth(), lift = 6.dp) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emoji, fontSize = 56.sp)
                Spacer(Modifier.height(4.dp))
                H(title, 24.sp)
                B(sub, 13.sp, Mocha, maxLines = 1)
            }
        }
    }
}

/** The bobbing crown on top of the final level. */
@Composable
fun CrownMark(earned: Boolean, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "crown")
    val bob by t.animateFloat(
        0f, if (earned) -8f else -3f,
        infiniteRepeatable(tween(if (earned) 700 else 1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    Text("👑", fontSize = 30.sp, modifier = modifier.offset(y = bob.dp).alpha(if (earned) 1f else .5f))
}