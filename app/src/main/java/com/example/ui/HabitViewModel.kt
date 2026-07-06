package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Habit
import com.example.data.HabitRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {

    val habitsState: StateFlow<List<Habit>> = repository.allHabits
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addHabit(name: String, type: String, frequency: String = "EVERYDAY") {
        if (name.isBlank()) return
        viewModelScope.launch {
            val habit = Habit(
                name = name.trim(),
                type = type,
                frequency = frequency,
                streak = if (type == "BUILD") 0 else 0,
                lastCompletedDate = "",
                startDate = System.currentTimeMillis()
            )
            repository.insert(habit)
        }
    }

    fun toggleHabitCompletion(habit: Habit) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            val updatedHabit = if (habit.lastCompletedDate == todayStr) {
                // Already completed today, unchecking it
                habit.copy(
                    lastCompletedDate = "",
                    streak = (habit.streak - 1).coerceAtLeast(0)
                )
            } else {
                // Checking it for today
                habit.copy(
                    lastCompletedDate = todayStr,
                    streak = habit.streak + 1
                )
            }
            repository.update(updatedHabit)
        }
    }

    fun resetBreakHabit(habit: Habit) {
        viewModelScope.launch {
            // Resetting start date to now (relapsed or restarting)
            val updatedHabit = habit.copy(
                startDate = System.currentTimeMillis(),
                streak = 0
            )
            repository.update(updatedHabit)
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.delete(habit)
        }
    }
}

class HabitViewModelFactory(private val repository: HabitRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HabitViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
