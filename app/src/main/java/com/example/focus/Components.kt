package com.example.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focus.ui.theme.*

/** Fredoka SemiBold – titles and buttons */
@Composable
fun H(text: String, size: TextUnit = 22.sp, color: Color = Cocoa, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) =
    Text(text, modifier, color = color, fontSize = size, fontFamily = Fredoka, fontWeight = FontWeight.SemiBold,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis)

/** Nunito – body and labels */
@Composable
fun B(text: String, size: TextUnit = 13.sp, color: Color = Cocoa, weight: FontWeight = FontWeight.Bold,
      modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) =
    Text(text, modifier, color = color, fontSize = size, fontFamily = Nunito, fontWeight = weight,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis)

/** A shape with a chunky darker bottom edge so it looks pressable. */
@Composable
fun Chunky(
    shape: Shape, face: Color, edge: Color, modifier: Modifier = Modifier, lift: Dp = 4.dp,
    onClick: (() -> Unit)? = null, content: @Composable BoxScope.() -> Unit
) {
    Box(modifier, propagateMinConstraints = true) {
        Box(Modifier.matchParentSize().background(edge, shape))
        Box(
            Modifier.padding(bottom = lift).clip(shape).background(face, shape)
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
            content = content
        )
    }
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, lead: String? = null) {
    Chunky(
        CircleShape, if (enabled) Caramel else Mocha.copy(alpha = .5f), if (enabled) CaramelDark else Mocha.copy(alpha = .7f),
        modifier, onClick = if (enabled) onClick else null
    ) {
        Row(Modifier.padding(horizontal = 22.dp, vertical = 14.dp), Arrangement.Center, Alignment.CenterVertically) {
            if (lead != null) { H(lead, 17.sp, Milk); Spacer(Modifier.width(8.dp)) }
            H(text, 16.sp, Milk)
        }
    }
}

@Composable
fun Chip(text: String, modifier: Modifier = Modifier, bg: Color = Milk, fg: Color = Cocoa, lead: String? = null, size: TextUnit = 11.sp) {
    Row(
        modifier.background(bg, CircleShape).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (lead != null) { B(lead, size, fg, FontWeight.ExtraBold); Spacer(Modifier.width(4.dp)) }
        B(text, size, fg, FontWeight.ExtraBold)
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier) {
    Box(modifier.height(10.dp).background(Cream, CircleShape)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0.04f, 1f)).background(Caramel, CircleShape))
    }
}

@Composable
fun cocoaFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
    focusedTextColor = Cocoa, unfocusedTextColor = Cocoa, cursorColor = Caramel,
    focusedPlaceholderColor = Mocha.copy(alpha = .65f), unfocusedPlaceholderColor = Mocha.copy(alpha = .65f)
)

fun cardBorder(color: Color = Latte) = BorderStroke(1.5.dp, color)

/** The little teddy with a graduation cap. */
@Composable
fun Bear(size: Dp, modifier: Modifier = Modifier) {
    val brown = Color(0xFFA9703F); val tan = Color(0xFFEBC9A0)
    Canvas(modifier.size(size)) {
        val w = this.size.width
        fun c(col: Color, x: Float, y: Float, r: Float) = drawCircle(col, r * w, Offset(x * w, y * w))
        c(brown, .22f, .34f, .14f); c(tan, .22f, .34f, .075f)
        c(brown, .78f, .34f, .14f); c(tan, .78f, .34f, .075f)
        c(brown, .5f, .58f, .37f)
        drawOval(tan, Offset(.33f * w, .58f * w), Size(.34f * w, .25f * w))
        c(Cocoa, .38f, .53f, .04f); c(Cocoa, .62f, .53f, .04f)
        drawOval(Cocoa, Offset(.44f * w, .62f * w), Size(.12f * w, .08f * w))
        c(Blush.copy(alpha = .8f), .26f, .66f, .05f); c(Blush.copy(alpha = .8f), .74f, .66f, .05f)
        // graduation cap
        drawRoundRect(Cocoa, Offset(.31f * w, .26f * w), Size(.38f * w, .12f * w), CornerRadius(.04f * w))
        val board = Path().apply {
            moveTo(.5f * w, .09f * w); lineTo(.84f * w, .22f * w); lineTo(.5f * w, .35f * w); lineTo(.16f * w, .22f * w); close()
        }
        drawPath(board, Color(0xFF5C3826))
        drawLine(Butter, Offset(.8f * w, .23f * w), Offset(.84f * w, .40f * w), .025f * w, StrokeCap.Round)
        c(Butter, .84f, .41f, .03f)
    }
}