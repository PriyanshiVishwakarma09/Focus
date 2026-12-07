package com.example.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focus.ui.theme.*

private val RowH = 104.dp
private val xFractions = listOf(.37f, .65f, .75f, .52f, .27f, .39f, .66f, .74f, .50f, .30f)
private fun xf(i: Int) = xFractions[i % xFractions.size]
private val MapBg = Color(0xFFF3E1C6)

@Composable
fun LevelsScreen(vm: MainViewModel) {
    val goal by vm.selectedGoal.collectAsState()
    val levels by vm.levels.collectAsState()
    var editing by remember { mutableStateOf<Level?>(null) }

    if (goal == null) { EmptyGoal(); return }
    val current = levels.indexOfFirst { !it.completed }.let { if (it == -1) levels.size else it }

    Column(Modifier.fillMaxSize().background(MapBg)) {
        Row(Modifier.fillMaxWidth().background(Oat).padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { B("Climb one level at a time", 11.sp, Mocha); H("Levels", 32.sp) }
            Row(Modifier.background(Milk, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                B("☆", 12.sp, Mocha, FontWeight.ExtraBold); Spacer(Modifier.width(4.dp))
                B("${goal!!.title.take(10)} · ${levels.count { it.completed }} / ${levels.size}", 12.sp, weight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(Latte))

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val mapW = maxWidth
            // soft decorations
            Canvas(Modifier.fillMaxSize()) {
                drawOval(Color.White.copy(alpha = .35f), Offset(size.width * .05f, size.height * .22f), Size(size.width * .22f, size.height * .05f))
                drawOval(Color.White.copy(alpha = .35f), Offset(size.width * .72f, size.height * .66f), Size(size.width * .22f, size.height * .05f))
            }
            B("✦", 14.sp, Butter, FontWeight.ExtraBold, Modifier.align(Alignment.TopStart).padding(start = 40.dp, top = 120.dp))
            B("✦", 16.sp, Blush, FontWeight.ExtraBold, Modifier.align(Alignment.CenterEnd).padding(end = 28.dp, bottom = 80.dp))
            B("✦", 12.sp, Butter, FontWeight.ExtraBold, Modifier.align(Alignment.BottomStart).padding(start = 36.dp, bottom = 110.dp))

            LazyColumn(Modifier.fillMaxSize(), reverseLayout = true) {
                item { Spacer(Modifier.height(24.dp)) }
                itemsIndexed(levels, key = { _, l -> l.id }) { i, lv ->
                    LevelRow(lv, i, i < levels.size - 1, i == current, i > current, mapW, i == levels.size - 1, goal!!.crowned) { editing = lv }
                }
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), Alignment.Center) {
                        Chip("+ Add level", Modifier.clickable { vm.addLevel() }, bg = Milk, size = 12.sp)
                    }
                }
            }

            // mascot + speech bubble
            Column(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 10.dp), horizontalAlignment = Alignment.End) {
                Box(Modifier.background(Milk, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 5.dp)) { B("You got this!", 10.sp, weight = FontWeight.ExtraBold) }
                Bear(62.dp)
            }
        }
    }

    editing?.let { lv ->
        LevelDialog(lv, levels.indexOf(lv) > current, { editing = null }, { vm.saveLevel(it); editing = null }, { vm.deleteLevel(lv); editing = null })
    }
}

@Composable
private fun LevelRow(level: Level, i: Int, hasNext: Boolean, isCurrent: Boolean, locked: Boolean, mapW: Dp, isLast: Boolean, crowned: Boolean, onClick: () -> Unit) {
    val x = mapW * (xf(i) - .5f)
    val nx = mapW * (xf(i + 1) - .5f)
    val d = if (isCurrent) 78.dp else 54.dp
    Box(Modifier.fillMaxWidth().height(RowH), Alignment.Center) {
        if (hasNext) Canvas(Modifier.matchParentSize()) {
            val cx = size.width / 2
            drawLine(
                Color(0xFFFFF3E0), Offset(cx + x.toPx(), size.height / 2), Offset(cx + nx.toPx(), -size.height / 2),
                strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 14.dp.toPx()))
            )
        }
        Box(Modifier.offset(x = x), Alignment.Center) {
            val gold = Color(0xFFE8B04A)
            val face = when { isLast && level.completed -> gold; level.completed -> Caramel; isCurrent -> Caramel; else -> Latte }
            Box(
                Modifier.size(d + if (isCurrent) 12.dp else 0.dp)
                    .then(if (isCurrent) Modifier.background(Blush, CircleShape) else Modifier),
                Alignment.Center
            ) {
                Chunky(CircleShape, face, if (locked) Color(0xFFD2B896) else if (isLast && level.completed) Color(0xFFB7791F) else CaramelDark, Modifier.size(width = d, height = d + 4.dp), lift = 4.dp, onClick = onClick) {
                    Box(Modifier.fillMaxSize().padding(bottom = 0.dp).border(3.dp, Color.White, CircleShape), Alignment.Center) {
                        H("${level.number}", if (isCurrent) 30.sp else 20.sp, if (locked) Mocha else Milk)
                    }
                }
                if (locked) Box(
                    Modifier.align(Alignment.BottomEnd).size(18.dp).background(Color.White, CircleShape),
                    Alignment.Center
                ) { Icon(Icons.Default.Lock, null, Modifier.size(10.dp), tint = Mocha) }
            }
            if (isLast) CrownMark(crowned, Modifier.align(Alignment.Center).offset(y = -(d / 2 + 26.dp)))
            B(
                level.name, 10.sp, Cocoa, FontWeight.ExtraBold, maxLines = 1,
                modifier = Modifier.align(Alignment.Center).offset(y = d / 2 + 24.dp).widthIn(max = 120.dp)
                    .background(Milk, CircleShape).padding(horizontal = 9.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun LevelDialog(level: Level, locked: Boolean, onDismiss: () -> Unit, onSave: (Level) -> Unit, onDelete: () -> Unit) {
    var name by remember { mutableStateOf(level.name) }
    var desc by remember { mutableStateOf(level.description) }
    fun saved(done: Boolean = level.completed) = level.copy(name = name.ifBlank { "Level ${level.number}" }, description = desc, completed = done)
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Milk, shape = RoundedCornerShape(28.dp),
        title = { H("Level ${level.number}", 22.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DialogField(name, { name = it }, "Level name")
                DialogField(desc, { desc = it }, "Description", minLines = 3)
                if (locked) B("Complete the previous levels to unlock this one.", 12.sp, Mocha)
                else PillButton(if (level.completed) "Reopen level" else "Mark as completed ★", { onSave(saved(!level.completed)) }, Modifier.fillMaxWidth())
                TextButton(onDelete) { B("Delete level", 13.sp, MaterialTheme.colorScheme.error, FontWeight.ExtraBold) }
            }
        },
        confirmButton = { TextButton({ onSave(saved()) }) { H("Save", 16.sp, Caramel) } },
        dismissButton = { TextButton(onDismiss) { H("Close", 16.sp, Mocha) } }
    )
}

@Composable
fun EmptyGoal() {
    Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
        Bear(80.dp); Spacer(Modifier.height(8.dp))
        B("Create a goal on the Dashboard first.", 14.sp, Mocha)
    }
}