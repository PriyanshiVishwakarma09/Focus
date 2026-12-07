package com.example.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focus.ui.theme.*

private val iconBg = listOf(Blush, Matcha, Butter)
private val iconGlyph = listOf("</>", "🌿", "✨")

@Composable
fun DashboardScreen(vm: MainViewModel) {
    val goals by vm.goals.collectAsState()
    val selected by vm.selectedGoal.collectAsState()
    val levels by vm.levels.collectAsState()
    val updates by vm.updates.collectAsState()
    val streak by vm.streak.collectAsState()
    val crowns by vm.crowns.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        B("Ready to study?", 12.sp, Mocha)
                        H("My Goals", 32.sp)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Chip("$streak day streak", bg = Blush, lead = "🔥")
                        Chip("${crowns.size} ${if (crowns.size == 1) "crown" else "crowns"}", bg = Butter, lead = "👑")
                    }
                }
            }

            selected?.let { g ->
                item {
                    val done = levels.count { it.completed }
                    Chunky(RoundedCornerShape(28.dp), Latte, Color(0xFFD9BC98), Modifier.fillMaxWidth(), lift = 5.dp) {
                        Box(Modifier.fillMaxWidth().padding(18.dp)) {
                            Bear(72.dp, Modifier.align(Alignment.TopEnd))
                            Column {
                                Row(
                                    Modifier.background(Milk, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) { B("◎", 11.sp, Caramel, FontWeight.ExtraBold); Spacer(Modifier.width(4.dp)); B("Current goal", 11.sp) }
                                Spacer(Modifier.height(8.dp))
                                H(g.title, 28.sp, maxLines = 1, modifier = Modifier.fillMaxWidth(.65f))
                                B(g.description.ifBlank { "One step at a time" }, 12.sp, Mocha, modifier = Modifier.fillMaxWidth(.62f))
                                Spacer(Modifier.height(14.dp))
                                ProgressBar(if (levels.isEmpty()) 0f else done / levels.size.toFloat(), Modifier.fillMaxWidth())
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.background(Milk, CircleShape).padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, null, Modifier.size(12.dp), tint = Mocha)
                                        Spacer(Modifier.width(4.dp)); B("$done / ${levels.size} levels", 11.sp, weight = FontWeight.ExtraBold)
                                    }
                                    Row(Modifier.background(Milk, CircleShape).padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Edit, null, Modifier.size(12.dp), tint = Mocha)
                                        Spacer(Modifier.width(4.dp)); B("${updates.size} daily updates", 11.sp, weight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (crowns.isNotEmpty()) item {
                Column(Modifier.fillMaxWidth().background(Butter.copy(alpha = .55f), RoundedCornerShape(20.dp)).padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        B("👑", 20.sp); Spacer(Modifier.width(8.dp))
                        H("Crown shelf", 17.sp, modifier = Modifier.weight(1f))
                        B("${crowns.size} total", 12.sp, Mocha, FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        crowns.forEach { Chip(it.goalTitle, bg = Milk, lead = "👑") }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    H("All goals", 18.sp, modifier = Modifier.weight(1f))
                    Box(Modifier.size(24.dp).background(Latte, CircleShape), Alignment.Center) { B("${goals.size}", 12.sp, weight = FontWeight.ExtraBold) }
                }
            }

            if (goals.isEmpty()) item { B("No goals yet. Tap “New goal” to create your first one.", 13.sp, Mocha) }

            items(goals.size, key = { goals[it].id }) { i ->
                val g = goals[i]
                val isSel = g.id == selected?.id
                Row(
                    Modifier.fillMaxWidth().background(Milk, RoundedCornerShape(20.dp))
                        .border(1.5.dp, if (isSel) Caramel else Latte, RoundedCornerShape(20.dp))
                        .clickable { vm.select(g.id) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).background(iconBg[i % 3], RoundedCornerShape(13.dp)), Alignment.Center) {
                        B(iconGlyph[i % 3], 14.sp, Cocoa, FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        H(g.title, 15.sp, maxLines = 1)
                        B(g.description.ifBlank { "—" }, 11.sp, Mocha, FontWeight.Bold, maxLines = 1)
                    }
                    if (isSel) {
                        Row(Modifier.background(Caramel, CircleShape).padding(horizontal = 12.dp, vertical = 7.dp)) { B("✓ Selected", 11.sp, Milk, FontWeight.ExtraBold) }
                    } else {
                        Row(
                            Modifier.border(1.5.dp, Caramel, CircleShape).clip(CircleShape).clickable { vm.select(g.id) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) { B("Select", 11.sp, Caramel, FontWeight.ExtraBold) }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(34.dp).background(Oat, CircleShape).clip(CircleShape).clickable { vm.deleteGoal(g) }, Alignment.Center) {
                        Icon(Icons.Default.Delete, "Delete", Modifier.size(16.dp), tint = Cocoa)
                    }
                }
            }

            if (updates.isEmpty()) item {
                Row(Modifier.fillMaxWidth().background(Butter, RoundedCornerShape(16.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    B("✦", 14.sp, Mocha, FontWeight.ExtraBold); Spacer(Modifier.width(10.dp))
                    B("Tiny wins count! Add a daily update to grow your streak.", 12.sp, Cocoa, FontWeight.ExtraBold)
                }
            }
        }

        PillButton("New goal", { showDialog = true }, Modifier.align(Alignment.BottomEnd).padding(20.dp), lead = "+")
    }

    if (showDialog) NewGoalDialog({ showDialog = false }) { t, d, n -> vm.addGoal(t, d, n); showDialog = false }
}


@Composable
private fun NewGoalDialog(onDismiss: () -> Unit, onCreate: (String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("5") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = Milk, shape = RoundedCornerShape(28.dp),
        title = { H("New goal", 22.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DialogField(title, { title = it }, "Goal (e.g. DSA)")
                DialogField(desc, { desc = it }, "Description")
                DialogField(count, { count = it.filter(Char::isDigit).take(2) }, "Number of levels", KeyboardType.Number)
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank() && (count.toIntOrNull() ?: 0) > 0, onClick = { onCreate(title.trim(), desc.trim(), count.toInt()) }) {
                H("Create", 16.sp, Caramel)
            }
        },
        dismissButton = { TextButton(onDismiss) { H("Cancel", 16.sp, Mocha) } }
    )
}

@Composable
fun DialogField(value: String, onChange: (String) -> Unit, label: String, kb: KeyboardType = KeyboardType.Text, minLines: Int = 1) {
    OutlinedTextField(
        value, onChange, Modifier.fillMaxWidth(), label = { B(label, 12.sp, Mocha) }, minLines = minLines,
        singleLine = minLines == 1, shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = kb),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Caramel, unfocusedBorderColor = Latte, cursorColor = Caramel,
            focusedTextColor = Cocoa, unfocusedTextColor = Cocoa
        )
    )
}