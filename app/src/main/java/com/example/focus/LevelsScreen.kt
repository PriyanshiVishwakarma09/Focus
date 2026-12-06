package com.example.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

private val Pink = Color(0xFFE0407F)
private val PinkDark = Color(0xFF9C1F55)
private val Gold = Color(0xFFFFC107)
private val Grey = Color(0xFFB0A4AA)
private val RowHeight = 110.dp

@Composable
fun LevelsScreen(vm: MainViewModel) {
    val goal by vm.selectedGoal.collectAsState()
    val levels by vm.levels.collectAsState()
    var editing by remember { mutableStateOf<Level?>(null) }

    if (goal == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Create a goal on the Dashboard first.") }
        return
    }
    val currentIdx = levels.indexOfFirst { !it.completed }.let { if (it == -1) levels.size else it }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFFFD27A), Color(0xFFB5D96B), Color(0xFF7FB650))))) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val amp = maxWidth * 0.28f
            // reverseLayout => Level 1 at the bottom, path climbs upward like Candy Crush
            LazyColumn(Modifier.fillMaxSize(), reverseLayout = true) {
                itemsIndexed(levels, key = { _, l -> l.id }) { i, level ->
                    LevelRow(level, i, hasNext = i < levels.size - 1, isCurrent = i == currentIdx, locked = i > currentIdx, amp = amp) { editing = level }
                }
                item {
                    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(onClick = { vm.addLevel() }) { Text("+ Add level") }
                    }
                }
                item {
                    Surface(Modifier.fillMaxWidth().statusBarsPadding(), color = Color.White.copy(alpha = .85f)) {
                        Column(Modifier.padding(12.dp)) {
                            Text(goal!!.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("${levels.count { it.completed }} / ${levels.size} levels done", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }

    editing?.let { lv ->
        LevelDialog(lv, locked = levels.indexOf(lv) > currentIdx,
            onDismiss = { editing = null },
            onSave = { vm.saveLevel(it); editing = null },
            onDelete = { vm.deleteLevel(lv); editing = null })
    }
}

private fun xOffset(i: Int, amp: Dp): Dp = amp * sin(i * 0.9f)

@Composable
private fun LevelRow(level: Level, i: Int, hasNext: Boolean, isCurrent: Boolean, locked: Boolean, amp: Dp, onClick: () -> Unit) {
    val x = xOffset(i, amp)
    val nextX = xOffset(i + 1, amp)
    Box(Modifier.fillMaxWidth().height(RowHeight), Alignment.Center) {
        if (hasNext) Canvas(Modifier.matchParentSize()) {
            val cx = size.width / 2
            drawLine(Color(0xFFF48FB1), Offset(cx + x.toPx(), size.height / 2), Offset(cx + nextX.toPx(), -size.height / 2),
                strokeWidth = 14.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = .7f), Offset(cx + x.toPx(), size.height / 2), Offset(cx + nextX.toPx(), -size.height / 2),
                strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
        Box(Modifier.offset(x = x), Alignment.Center) {
            Box(
                Modifier.size(if (isCurrent) 72.dp else 62.dp)
                    .then(if (isCurrent) Modifier.border(4.dp, Color.White, CircleShape) else Modifier)
                    .background(
                        if (locked) Brush.verticalGradient(listOf(Grey, Color(0xFF8A7F85)))
                        else Brush.verticalGradient(listOf(Pink, PinkDark)), CircleShape)
                    .clickable { onClick() },
                Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${level.number}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic, fontSize = 22.sp)
                    if (level.completed) Text("★★★", color = Gold, fontSize = 11.sp)
                }
            }
            Text(
                level.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1,
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = 20.dp).widthIn(max = 110.dp)
                    .background(Color.White.copy(alpha = .8f), CircleShape).padding(horizontal = 8.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun LevelDialog(level: Level, locked: Boolean, onDismiss: () -> Unit, onSave: (Level) -> Unit, onDelete: () -> Unit) {
    var name by remember { mutableStateOf(level.name) }
    var desc by remember { mutableStateOf(level.description) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Level ${level.number}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Level name") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, minLines = 3)
                if (locked) Text("Complete the previous levels to unlock this one.", fontSize = 12.sp)
                else OutlinedButton(onClick = { onSave(level.copy(name = name.ifBlank { "Level ${level.number}" }, description = desc, completed = !level.completed)) }) {
                    Text(if (level.completed) "Reopen level" else "Mark as completed ★")
                }
                TextButton(onDelete) { Text("Delete level", color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton({ onSave(level.copy(name = name.ifBlank { "Level ${level.number}" }, description = desc)) }) { Text("Save") } },
        dismissButton = { TextButton(onDismiss) { Text("Close") } }
    )
}