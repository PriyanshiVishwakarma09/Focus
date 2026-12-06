package com.example.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(vm: MainViewModel) {
    val goals by vm.goals.collectAsState()
    val selected by vm.selectedGoal.collectAsState()
    val levels by vm.levels.collectAsState()
    val updates by vm.updates.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(floatingActionButton = {
        ExtendedFloatingActionButton(onClick = { showDialog = true }, icon = { Icon(Icons.Default.Add, null) }, text = { Text("New goal") })
    }) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Text("My Goals", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }

            if (selected != null) item {
                val done = levels.count { it.completed }
                val progress = if (levels.isEmpty()) 0f else done / levels.size.toFloat()
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Current goal", style = MaterialTheme.typography.labelMedium)
                        Text(selected!!.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (selected!!.description.isNotBlank()) Text(selected!!.description)
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().height(10.dp))
                        Spacer(Modifier.height(6.dp))
                        Text("$done / ${levels.size} levels completed  •  ${updates.size} daily updates")
                    }
                }
            }

            if (goals.isEmpty()) item { Text("No goals yet. Tap “New goal” to create your first one.") }
            else item { Text("All goals", style = MaterialTheme.typography.titleMedium) }

            items(goals, key = { it.id }) { g ->
                Card(Modifier.fillMaxWidth().clickable { vm.select(g.id) }) {
                    Row(Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(g.title, fontWeight = FontWeight.SemiBold)
                            if (g.description.isNotBlank()) Text(g.description, style = MaterialTheme.typography.bodySmall)
                        }
                        if (g.id == selected?.id) AssistChip(onClick = {}, label = { Text("Selected") })
                        IconButton({ vm.deleteGoal(g) }) { Icon(Icons.Default.Delete, "Delete") }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showDialog) NewGoalDialog({ showDialog = false }) { t, d, n -> vm.addGoal(t, d, n); showDialog = false }
}

@Composable
private fun NewGoalDialog(onDismiss: () -> Unit, onCreate: (String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("5") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Goal (e.g. Learn Spring Boot)") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") })
                OutlinedTextField(
                    count, { count = it.filter(Char::isDigit).take(2) }, label = { Text("Number of levels") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank() && (count.toIntOrNull() ?: 0) > 0,
                onClick = { onCreate(title.trim(), desc.trim(), count.toInt()) }) { Text("Create") }
        },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}