package com.example.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).dao()
    private fun <T> Flow<T>.state(init: T) = stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), init)

    val goals = dao.goals().state(emptyList())
    private val selectedId = MutableStateFlow<Long?>(null)

    val selectedGoal = combine(goals, selectedId) { g, id -> g.find { it.id == id } ?: g.firstOrNull() }.state(null)
    val levels = selectedGoal.flatMapLatest { g -> if (g == null) flowOf(emptyList()) else dao.levels(g.id) }.state(emptyList())
    val updates = selectedGoal.flatMapLatest { g -> if (g == null) flowOf(emptyList()) else dao.updates(g.id) }.state(emptyList())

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

    fun saveLevel(l: Level) = viewModelScope.launch { dao.updateLevel(l) }

    fun deleteLevel(l: Level) = viewModelScope.launch {
        dao.deleteLevel(l)
        // keep numbering continuous
        levels.value.filter { it.id != l.id }.forEachIndexed { i, lv ->
            if (lv.number != i + 1) dao.updateLevel(lv.copy(number = i + 1))
        }
    }

    fun addUpdate(text: String) = viewModelScope.launch {
        val g = selectedGoal.value ?: return@launch
        dao.insertUpdate(DailyUpdate(goalId = g.id, text = text))
    }

    fun deleteUpdate(u: DailyUpdate) = viewModelScope.launch { dao.deleteUpdate(u) }
}