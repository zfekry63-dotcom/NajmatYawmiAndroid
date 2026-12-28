package com.najmatyawmi.app

data class ChildProfile(
    val id: String,
    var name: String,
    var points: Int = 0,
    var weeklyPoints: Int = 0,
    var completedCount: Int = 0,
    var dailyGoalPoints: Int = 100
) {
    val stars: Int get() = points / 25
    val progressPercent: Int get() = if (dailyGoalPoints > 0) ((points % dailyGoalPoints) * 100 / dailyGoalPoints).coerceIn(0, 100) else 0
}

data class ReminderItem(
    val id: String,
    var title: String,
    var category: String, // prayer, study, routine, exercise
    var timeHHMM: String,
    var enabled: Boolean = true,
    var activeDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7), // Calendar days: 1=Sun..7=Sat
    var voiceMessage: String = "",
    var points: Int = 15,
    var completedToday: Boolean = false
)

data class ScheduleException(
    val id: String,
    val dateYYYYMMDD: String, // e.g., "2026-12-29"
    val pauseAll: Boolean = true,
    val pausedCategories: List<String> = emptyList(), // e.g., listOf("study")
    val note: String = ""
)

data class ExerciseItem(
    val id: String,
    var name: String,
    var category: String,
    var instructions: String,
    var durationMinutes: Int = 10,
    var reminderTime: String = "18:30",
    var activeDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    var isPrivate: Boolean = true, // Default Private 🔒
    var points: Int = 25,
    var completedToday: Boolean = false
)

data class AchievementRecord(
    val id: String,
    val title: String,
    val pointsAwarded: Int,
    val dateLabel: String
)
