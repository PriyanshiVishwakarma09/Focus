package com.example.focus

import android.Manifest
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focus.ui.theme.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun ReminderCard() {
    val ctx = LocalContext.current
    var study by remember { mutableStateOf(Reminders.studyEnabled(ctx)) }
    var hour by remember { mutableIntStateOf(Reminders.studyHour(ctx)) }
    var minute by remember { mutableIntStateOf(Reminders.studyMinute(ctx)) }
    var streak by remember { mutableStateOf(Reminders.streakEnabled(ctx)) }
    var afterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) afterPermission?.invoke()
        else Toast.makeText(ctx, "Allow notifications to get reminders", Toast.LENGTH_LONG).show()
        afterPermission = null
    }
    fun withPermission(action: () -> Unit) {
        if (Reminders.canNotify(ctx)) action()
        else { afterPermission = action; launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }

    val colors = SwitchDefaults.colors(
        checkedThumbColor = Milk, checkedTrackColor = Caramel, checkedBorderColor = Caramel,
        uncheckedThumbColor = Milk, uncheckedTrackColor = Latte, uncheckedBorderColor = Latte
    )
    val timeText = LocalTime.of(hour, minute).format(DateTimeFormatter.ofPattern("h:mm a"))

    Column(
        Modifier.fillMaxWidth().background(Milk, RoundedCornerShape(20.dp)).border(1.5.dp, Latte, RoundedCornerShape(20.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            B("🔔", 22.sp); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                H("Study reminder", 15.sp)
                B(if (study) "Every day at $timeText" else "Get a daily nudge to study", 11.sp, Mocha)
            }
            Switch(study, { on ->
                if (on) withPermission { study = true; Reminders.setStudy(ctx, true) }
                else { study = false; Reminders.setStudy(ctx, false) }
            }, colors = colors)
        }
        if (study) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Change time", Modifier.clickable {
                TimePickerDialog(ctx, { _, h, m ->
                    hour = h; minute = m; Reminders.setStudy(ctx, true, h, m)
                }, hour, minute, false).show()
            }, bg = Oat, lead = "⏰")
        }
        Box(Modifier.fillMaxWidth().height(1.5.dp).background(Latte))
        Row(verticalAlignment = Alignment.CenterVertically) {
            B("🔥", 22.sp); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                H("Streak saver", 15.sp)
                B("9:00 PM · only if you haven't logged today", 11.sp, Mocha)
            }
            Switch(streak, { on ->
                if (on) withPermission { streak = true; Reminders.setStreak(ctx, true) }
                else { streak = false; Reminders.setStreak(ctx, false) }
            }, colors = colors)
        }
    }
}