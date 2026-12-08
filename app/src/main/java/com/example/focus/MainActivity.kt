package com.example.focus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focus.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Reminders.createChannel(this)
        Reminders.rescheduleAll(this)
        setContent { FocusTheme { App() } }
    }
}

@Composable
fun App(vm: MainViewModel = viewModel()) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    // celebration state (confetti + banner + sound)
    var burst by remember { mutableIntStateOf(0) }
    var bigBurst by remember { mutableStateOf(false) }
    var current by remember { mutableStateOf<Celebration?>(null) }
    var bannerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            current = ev
            bigBurst = ev is Celebration.CrownEarned
            burst++
            bannerVisible = true
            if (ev is Celebration.CrownEarned) Sfx.crown() else Sfx.levelUp()
            launch {
                delay(if (ev is Celebration.CrownEarned) 3200 else 2400)
                if (current == ev) bannerVisible = false
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding()) {
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> DashboardScreen(vm)
                    1 -> LevelsScreen(vm)
                    2 -> UpdatesScreen(vm)
                    else -> SettingsScreen()
                }
            }
            Row(
                Modifier.fillMaxWidth().background(Milk).navigationBarsPadding().padding(vertical = 8.dp),
                Arrangement.SpaceAround
            ) {
                NavItem("Dashboard", Icons.Filled.Home, Icons.Outlined.Home, tab == 0) { tab = 0 }
                NavItem("Levels", Icons.Filled.Star, Icons.Outlined.Star, tab == 1) { tab = 1 }
                NavItem("Daily", Icons.Filled.Edit, Icons.Outlined.Edit, tab == 2) { tab = 2 }
                NavItem("Settings" , Icons.Filled.Settings , Icons.Outlined.Settings , tab == 3){tab = 3}
            }
        }
        Confetti(burst, if (bigBurst) 240 else 120, Modifier.fillMaxSize())
        CelebrationBanner(current, bannerVisible, Modifier.align(Alignment.Center))
    }
}

@Composable
private fun NavItem(label: String, on: ImageVector, off: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.width(96.dp).clickable(remember { MutableInteractionSource() }, null) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(width = 56.dp, height = 30.dp)
                .background(if (selected) Latte else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(15.dp)),
            Alignment.Center
        ) { Icon(if (selected) on else off, null, tint = if (selected) Cocoa else Mocha, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.height(2.dp))
        B(label, 11.sp, if (selected) Cocoa else Mocha, androidx.compose.ui.text.font.FontWeight.ExtraBold)
    }
}