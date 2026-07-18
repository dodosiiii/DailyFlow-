package com.dailyflow.app.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {
    val allHabits: Flow<List<Habit>> = db.habitDao().getAllHabits()
    val allCompletions: Flow<List<HabitCompletion>> = db.habitDao().getAllCompletions()
    val allTasks: Flow<List<Task>> = db.taskDao().getAllTasks()
    val allJournalEntries: Flow<List<JournalEntry>> = db.journalDao().getAllJournalEntries()

    // Habits
    suspend fun insertHabit(habit: Habit): Long {
        return db.habitDao().insertHabit(habit)
    }

    suspend fun updateHabit(habit: Habit) {
        db.habitDao().updateHabit(habit)
    }

    suspend fun deleteHabit(habit: Habit) {
        db.habitDao().deleteHabit(habit)
    }

    suspend fun getHabitById(id: Int): Habit? {
        return db.habitDao().getHabitById(id)
    }

    fun getCompletionsForHabit(habitId: Int): Flow<List<HabitCompletion>> {
        return db.habitDao().getCompletionsForHabit(habitId)
    }

    suspend fun completeHabit(habitId: Int, dateString: String) {
        db.habitDao().insertCompletion(HabitCompletion(habitId = habitId, dateString = dateString))
    }

    suspend fun uncompleteHabit(habitId: Int, dateString: String) {
        db.habitDao().deleteCompletion(habitId, dateString)
    }

    // Tasks
    suspend fun insertTask(task: Task) {
        db.taskDao().insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        db.taskDao().updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        db.taskDao().deleteTask(task)
    }

    suspend fun clearCompletedTasks() {
        db.taskDao().clearCompletedTasks()
    }

    // Journal
    suspend fun getJournalEntryByDate(dateString: String): JournalEntry? {
        return db.journalDao().getJournalEntryByDate(dateString)
    }

    suspend fun insertJournalEntry(entry: JournalEntry) {
        db.journalDao().insertJournalEntry(entry)
    }

    suspend fun deleteJournalEntry(entry: JournalEntry) {
        db.journalDao().deleteJournalEntry(entry)
    }
}
