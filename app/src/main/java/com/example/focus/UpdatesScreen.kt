package com.example.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focus.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

val moods = listOf("😔", "😐", "🙂", "😄")

@Composable
fun UpdatesScreen(vm: MainViewModel) {
    val goal by vm.selectedGoal.collectAsState()
    val updates by vm.updates.collectAsState()
    var text by remember { mutableStateOf("") }
    var mood by remember { mutableIntStateOf(2) }
    var selectedDay by remember { mutableStateOf(LocalDate.now()) }
    var showAll by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    if (goal == null) { EmptyGoal(); return }

    val zone = ZoneId.systemDefault()
    val today = LocalDate.now()
    val days = updates.map { Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() }.toSet()
    val fmt = remember { DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.getDefault()) }
    val dayFmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()) }
    val shown = if (showAll) updates else updates.filter {
        Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() == selectedDay
    }
    val isTodaySel = selectedDay == today

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            H("Daily updates", 32.sp)
            Spacer(Modifier.height(8.dp))
            Chip("Goal: ${goal!!.title}", bg = Oat, lead = "◎", size = 12.sp)
        }

        // last 7 days strip
        item {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                for (back in 6 downTo 0) {
                    val d = today.minusDays(back.toLong())
                    val isToday = back == 0
                    val sel = d == selectedDay && !showAll
                    Column(
                        Modifier.clip(RoundedCornerShape(14.dp)).clickable { selectedDay = d; showAll = false }.padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        B(if (isToday) "Today" else d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()), 11.sp, Mocha, FontWeight.ExtraBold)
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier.size(36.dp)
                                .background(when { sel -> Caramel; d in days -> Matcha; else -> Oat }, CircleShape)
                                .then(if (isToday && !sel) Modifier.border(2.dp, Caramel, CircleShape) else Modifier),
                            Alignment.Center
                        ) { H("${d.dayOfMonth}", 14.sp, if (sel) Milk else Cocoa) }
                    }
                }
            }
        }

        // notebook card
        item {
            Box(Modifier.padding(top = 10.dp)) {
                Column(
                    Modifier.fillMaxWidth().background(Milk, RoundedCornerShape(24.dp)).border(1.5.dp, Butter, RoundedCornerShape(24.dp)).padding(18.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    H(if (isTodaySel) "What did you do today?" else "What did you do on ${selectedDay.format(dayFmt)}?", 17.sp)
                    TextField(
                        text, { text = it }, Modifier.fillMaxWidth().offset(x = (-16).dp), minLines = 3, colors = cocoaFieldColors(),
                        placeholder = { B("Solved two array problems and finally understood two pointers...", 13.sp, Mocha.copy(alpha = .65f), FontWeight.Bold) },
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        B("Mood", 12.sp, Mocha, FontWeight.ExtraBold); Spacer(Modifier.width(12.dp))
                        moods.forEachIndexed { i, e ->
                            val sel = i == mood
                            Box(
                                Modifier.padding(end = 8.dp).size(38.dp).clip(CircleShape)
                                    .background(if (sel) Butter else Cream, CircleShape)
                                    .border(1.5.dp, if (sel) Caramel else Latte, CircleShape).clickable { mood = i },
                                Alignment.Center
                            ) { B(e, 18.sp) }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    PillButton("Add update", {
                        if (text.isBlank()) Toast.makeText(ctx, "Write something first", Toast.LENGTH_SHORT).show()
                        else {
                            val at = selectedDay.atTime(LocalTime.now()).atZone(zone).toInstant().toEpochMilli()
                            vm.addUpdate(text.trim(), mood, at)
                            text = ""
                            showAll = false
                        }
                    }, Modifier.fillMaxWidth(), true, lead = "✎")
                }
                // notebook rings
                listOf(Alignment.TopStart to 34.dp, Alignment.TopEnd to 34.dp).forEachIndexed { i, (al, pad) ->
                    Box(
                        Modifier.align(al).padding(start = if (i == 0) pad else 0.dp, end = if (i == 1) pad else 0.dp).offset(y = (-10).dp)
                            .size(width = 9.dp, height = 20.dp).background(Cream, RoundedCornerShape(5.dp))
                            .border(2.dp, Mocha, RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                H(if (showAll) "All updates" else if (isTodaySel) "Today" else selectedDay.format(dayFmt), 18.sp, modifier = Modifier.weight(1f))
                Box(Modifier.size(24.dp).background(Latte, CircleShape), Alignment.Center) { B("${shown.size}", 12.sp, weight = FontWeight.ExtraBold) }
                Spacer(Modifier.width(8.dp))
                Chip(if (showAll) "By day" else "Show all", Modifier.clickable { showAll = !showAll }, bg = Oat, size = 11.sp)
            }
        }

        if (shown.isEmpty()) item {
            Column(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Bear(70.dp)
                B("No updates yet", 14.sp, Cocoa, FontWeight.ExtraBold)
                B(if (isTodaySel || showAll) "Your first note will show up here." else "Nothing logged on this day.", 12.sp, Mocha)
            }
        }

        items(shown, key = { it.id }) { u ->
            Row(
                Modifier.fillMaxWidth().background(Milk, RoundedCornerShape(20.dp)).border(1.5.dp, Latte, RoundedCornerShape(20.dp)).padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                B(moods.getOrElse(u.mood) { "🙂" }, 22.sp); Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    B(Instant.ofEpochMilli(u.date).atZone(zone).format(fmt), 11.sp, Mocha, FontWeight.ExtraBold)
                    B(u.text, 13.sp)
                }
                Box(Modifier.size(32.dp).clip(CircleShape).background(Oat).clickable { vm.deleteUpdate(u) }, Alignment.Center) {
                    Icon(Icons.Default.Delete, "Delete", Modifier.size(16.dp), tint = Cocoa)
                }
            }
        }
    }
}