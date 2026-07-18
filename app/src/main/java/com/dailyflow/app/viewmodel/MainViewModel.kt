package com.dailyflow.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dailyflow.app.data.AppRepository
import com.dailyflow.app.data.Habit
import com.dailyflow.app.data.HabitCompletion
import com.dailyflow.app.data.JournalEntry
import com.dailyflow.app.data.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class HabitWithStatus(
    val habit: Habit,
    val isCompleted: Boolean
)

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    // Current selected date in the dashboard / app (defaults to today's date)
    val selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))

    // List of habits with status (completed or not) for the selected date
    val habitsWithStatus: StateFlow<List<HabitWithStatus>> = combine(
        repository.allHabits,
        repository.allCompletions,
        selectedDate
    ) { habits, completions, date ->
        habits.map { habit ->
            val isCompleted = completions.any { it.habitId == habit.id && it.dateString == date }
            HabitWithStatus(habit, isCompleted)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All tasks
    val allTasks: StateFlow<List<Task>> = repository.allTasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // All journal entries
    val allJournalEntries: StateFlow<List<JournalEntry>> = repository.allJournalEntries.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // Journal entry for the selected date
    val selectedJournalEntry: StateFlow<JournalEntry?> = combine(
        repository.allJournalEntries,
        selectedDate
    ) { entries, date ->
        entries.firstOrNull { it.dateString == date }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Set selected date
    fun selectDate(dateString: String) {
        selectedDate.value = dateString
    }

    // Toggle Habit completion
    fun toggleHabit(habitId: Int, dateString: String) {
        viewModelScope.launch {
            val completionsList = repository.allCompletions.first()
            val isAlreadyCompleted = completionsList.any { it.habitId == habitId && it.dateString == dateString }
            if (isAlreadyCompleted) {
                repository.uncompleteHabit(habitId, dateString)
            } else {
                repository.completeHabit(habitId, dateString)
            }
            recalculateStreak(habitId)
        }
    }

    // Recalculates streak and total completions for a specific habit
    private suspend fun recalculateStreak(habitId: Int) {
        val habit = repository.getHabitById(habitId) ?: return
        val completions = repository.getCompletionsForHabit(habitId).first()
        
        if (completions.isEmpty()) {
            repository.updateHabit(habit.copy(streak = 0, longestStreak = 0, totalCompletions = 0))
            return
        }

        val dates = completions.map { LocalDate.parse(it.dateString) }.distinct().sortedDescending()
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        // Calculate current streak (must be completed today or yesterday to continue)
        var currentStreak = 0
        var checkDate = when {
            dates.contains(today) -> today
            dates.contains(yesterday) -> yesterday
            else -> null
        }

        if (checkDate != null) {
            while (dates.contains(checkDate)) {
                currentStreak++
                checkDate = checkDate!!.minusDays(1)
            }
        }

        // Calculate longest streak
        var longest = habit.longestStreak
        var streakCounter = 0
        var lastDate: LocalDate? = null
        val sortedAsc = dates.sorted()

        for (date in sortedAsc) {
            if (lastDate == null) {
                streakCounter = 1
            } else {
                val daysBetween = ChronoUnit.DAYS.between(lastDate, date)
                if (daysBetween == 1L) {
                    streakCounter++
                } else if (daysBetween > 1L) {
                    if (streakCounter > longest) {
                        longest = streakCounter
                    }
                    streakCounter = 1
                }
            }
            lastDate = date
        }
        if (streakCounter > longest) {
            longest = streakCounter
        }

        repository.updateHabit(
            habit.copy(
                streak = currentStreak,
                longestStreak = longest,
                totalCompletions = completions.size
            )
        )
    }

    // Add Habit
    fun addHabit(name: String, description: String, category: String, priority: String) {
        viewModelScope.launch {
            repository.insertHabit(
                Habit(
                    name = name,
                    description = description,
                    category = category,
                    priority = priority
                )
            )
        }
    }

    // Delete Habit
    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // Add Task
    fun addTask(title: String, dueDateString: String, priority: String) {
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    title = title,
                    dueDateString = dueDateString,
                    priority = priority
                )
            )
        }
    }

    // Toggle Task completion
    fun toggleTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(
                task.copy(
                    isCompleted = !task.isCompleted,
                    completedAt = if (!task.isCompleted) System.currentTimeMillis() else 0L
                )
            )
        }
    }

    // Delete Task
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Clear completed tasks
    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
        }
    }

    // Save Journal Entry
    fun saveJournal(mood: String, note: String) {
        viewModelScope.launch {
            repository.insertJournalEntry(
                JournalEntry(
                    dateString = selectedDate.value,
                    mood = mood,
                    note = note
                )
            )
        }
    }

    // Delete Journal Entry
    fun deleteJournal(entry: JournalEntry) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entry)
        }
    }
}

class MainViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
