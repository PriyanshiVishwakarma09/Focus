package com.example.focus

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UpdatesScreen(vm: MainViewModel) {
    val goal by vm.selectedGoal.collectAsState()
    val updates by vm.updates.collectAsState()
    var text by remember { mutableStateOf("") }
    val fmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    if (goal == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Create a goal on the Dashboard first.") }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Daily updates", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Goal: ${goal!!.title}", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth(), label = { Text("What did you do today?") }, minLines = 2)
        Button(onClick = { vm.addUpdate(text.trim()); text = "" }, enabled = text.isNotBlank(), modifier = Modifier.align(Alignment.End)) { Text("Add update") }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(updates, key = { it.id }) { u ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(fmt.format(Date(u.date)), style = MaterialTheme.typography.labelSmall)
                            Text(u.text)
                        }
                        IconButton({ vm.deleteUpdate(u) }) { Icon(Icons.Default.Delete, "Delete") }
                    }
                }
            }
        }
    }
}