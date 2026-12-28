package com.najmatyawmi.app

data class ChildProfile(
    val id: String,
    var name: String,
    var avatarEmoji: String = "⭐",
    var points: Int = 0,
    var weeklyPoints: Int = 0,
    var completedCount: Int = 0,
    var dailyGoal: Int = 5
) {
    val stars: Int
        get() = points / 50

    val progressPercent: Int
        get() = if (dailyGoal <= 0) 0 else ((completedCount * 100) / dailyGoal).coerceAtMost(100)
}

data class ReminderItem(
    val id: String,
    var title: String,
    var category: String,
    var timeHHMM: String,
    var points: Int = 10,
    var iconEmoji: String = "⭐",
    var enabled: Boolean = true,
    var activeDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    var completedToday: Boolean = false,
    var customVoicePath: String? = null,
    var mediaUri: String? = null,
    var mediaType: String? = null // "image" or "video"
)

data class ExerciseItem(
    val id: String,
    var name: String,
    var category: String,
    var instructions: String,
    var durationMinutes: Int = 5,
    var points: Int = 15,
    var iconEmoji: String = "🤸",
    var reminderTime: String = "18:30",
    var activeDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    var isPrivate: Boolean = false,
    var completedToday: Boolean = false,
    var customVoicePath: String? = null,
    var mediaUri: String? = null,
    var mediaType: String? = null // "image" or "video"
)

data class ScheduleException(
    val id: String,
    val dateYYYYMMDD: String,
    val pauseAll: Boolean = true,
    val note: String = ""
)

data class AchievementRecord(
    val id: String,
    val title: String,
    val pointsAwarded: Int,
    val dateLabel: String
)
