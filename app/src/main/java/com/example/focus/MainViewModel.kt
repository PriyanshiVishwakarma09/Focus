package com.example.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// NOTE: Goal, Level, DailyUpdate, AppDatabase live in your existing Models.kt / Database.kt.
// If they are in another package (e.g. com.example.focus.data) add: import com.example.focus.data.*

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private fun <T> Flow<T>.state(init: T) = stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), init)

    val goals = dao.goals().state(emptyList())
    private val selectedId = MutableStateFlow<Long?>(null)

    val selectedGoal = combine(goals, selectedId) { g, id -> g.find { it.id == id } ?: g.firstOrNull() }.state(null)
    val levels = selectedGoal.flatMapLatest { g -> if (g == null) flowOf(emptyList()) else dao.levels(g.id) }.state(emptyList())
    val updates = selectedGoal.flatMapLatest { g -> if (g == null) flowOf(emptyList()) else dao.updates(g.id) }.state(emptyList())

    /** Consecutive days (ending today, or yesterday) with at least one update for the selected goal. */
    val streak = updates.map { list ->
        val zone = ZoneId.systemDefault()
        val days = list.map { Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() }.toSet()
        var d = LocalDate.now()
        if (d !in days) d = d.minusDays(1)
        var n = 0
        while (d in days) { n++; d = d.minusDays(1) }
        n
    }.state(0)

    val crowns = dao.crowns().state(emptyList())

    private val _events = MutableSharedFlow<Celebration>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    fun select(id: Long) { selectedId.value = id }

    fun addGoal(title: String, desc: String, levelCount: Int) = viewModelScope.launch {
        val id = dao.insertGoal(Goal(title = title, description = desc))
        dao.insertLevels((1..levelCount).map { Level(goalId = id, number = it, name = "Level $it", description = "") })
        selectedId.value = id
    }

    fun deleteGoal(g: Goal) = viewModelScope.launch { dao.deleteGoal(g) }

    fun addLevel() = viewModelScope.launch {
        val g = selectedGoal.value ?: return@launch
        val n = levels.value.size + 1
        dao.insertLevel(Level(goalId = g.id, number = n, name = "Level $n", description = ""))
    }

    fun saveLevel(l: Level) = viewModelScope.launch {
        val before = levels.value
        val old = before.find { it.id == l.id }
        dao.updateLevel(l)
        // only celebrate when a level goes from "not done" to "done"
        if (old != null && !old.completed && l.completed) {
            val goal = selectedGoal.value ?: return@launch
            val allDone = before.all { it.id == l.id || it.completed }
            if (allDone) {
                if (!goal.crowned) {
                    dao.updateGoal(goal.copy(crowned = true))
                    dao.insertCrown(Crown(goalTitle = goal.title))
                    _events.emit(Celebration.CrownEarned(goal.title))
                }
            } else {
                val next = before.filter { !it.completed && it.id != l.id }.minByOrNull { it.number }
                if (next != null) _events.emit(Celebration.LevelUnlocked(next.number, next.name))
            }
        }
    }

    fun deleteLevel(l: Level) = viewModelScope.launch {
        dao.deleteLevel(l)
        levels.value.filter { it.id != l.id }.forEachIndexed { i, lv ->
            if (lv.number != i + 1) dao.updateLevel(lv.copy(number = i + 1))
        }
    }

    fun addUpdate(text: String, mood: Int, date: Long = System.currentTimeMillis()) = viewModelScope.launch {
        val g = selectedGoal.value ?: return@launch
        dao.insertUpdate(DailyUpdate(goalId = g.id, text = text, mood = mood, date = date))
    }

    fun deleteUpdate(u: DailyUpdate) = viewModelScope.launch { dao.deleteUpdate(u) }
}