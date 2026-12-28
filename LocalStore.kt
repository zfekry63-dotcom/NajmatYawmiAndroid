package com.najmatyawmi.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalStore(context: Context) {

    private val prefs = context.getSharedPreferences("najmat_yawmi_store", Context.MODE_PRIVATE)

    var parentPin: String
        get() = prefs.getString("parent_pin", "1234") ?: "1234"
        set(value) = prefs.edit().putString("parent_pin", value).apply()

    var voiceEnabled: Boolean
        get() = prefs.getBoolean("voice_enabled", true)
        set(value) = prefs.edit().putBoolean("voice_enabled", value).apply()

    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun resetDailyIfNeeded() {
        val today = todayKey()
        val last = prefs.getString("last_reset_date", "")
        if (last != today) {
            val reminders = getReminders()
            reminders.forEach { it.completedToday = false }
            saveReminders(reminders)

            val exercises = getExercises()
            exercises.forEach { it.completedToday = false }
            saveExercises(exercises)

            val profiles = getProfiles()
            profiles.forEach { it.completedCount = 0 }
            saveProfiles(profiles)

            prefs.edit().putString("last_reset_date", today).apply()
        }
    }

    fun getProfiles(): MutableList<ChildProfile> {
        val raw = prefs.getString("profiles", null)
        val list = mutableListOf<ChildProfile>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        ChildProfile(
                            id = o.optString("id", "child_${i + 1}"),
                            name = o.optString("name", "نجمة"),
                            avatarEmoji = o.optString("avatarEmoji", "⭐"),
                            points = o.optInt("points", 0),
                            weeklyPoints = o.optInt("weeklyPoints", 0),
                            completedCount = o.optInt("completedCount", 0),
                            dailyGoal = o.optInt("dailyGoal", 5)
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
        if (list.isEmpty()) {
            list.add(
                ChildProfile(
                    id = "child_1",
                    name = "نجمة",
                    avatarEmoji = "⭐",
                    points = 20,
                    weeklyPoints = 20,
                    completedCount = 0,
                    dailyGoal = 5
                )
            )
            saveProfiles(list)
        }
        return list
    }

    fun saveProfiles(list: List<ChildProfile>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("avatarEmoji", p.avatarEmoji)
                    put("points", p.points)
                    put("weeklyPoints", p.weeklyPoints)
                    put("completedCount", p.completedCount)
                    put("dailyGoal", p.dailyGoal)
                }
            )
        }
        prefs.edit().putString("profiles", arr.toString()).apply()
    }

    fun getReminders(): MutableList<ReminderItem> {
        val raw = prefs.getString("reminders", null)
        val list = mutableListOf<ReminderItem>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val daysArr = o.optJSONArray("activeDays")
                    val days = mutableListOf<Int>()
                    if (daysArr != null) {
                        for (j in 0 until daysArr.length()) {
                            days.add(daysArr.optInt(j, j + 1))
                        }
                    } else {
                        days.addAll(listOf(1, 2, 3, 4, 5, 6, 7))
                    }
                    list.add(
                        ReminderItem(
                            id = o.optString("id", "rem_${i + 1}"),
                            title = o.optString("title", "مهمة يومية"),
                            category = o.optString("category", "عام"),
                            timeHHMM = o.optString("timeHHMM", "12:00"),
                            points = o.optInt("points", 10),
                            iconEmoji = o.optString("iconEmoji", "⭐"),
                            enabled = o.optBoolean("enabled", true),
                            activeDays = days,
                            completedToday = o.optBoolean("completedToday", false),
                            customVoicePath = o.optString("customVoicePath", "").ifBlank { null },
                            mediaUri = o.optString("mediaUri", "").ifBlank { null },
                            mediaType = o.optString("mediaType", "").ifBlank { null }
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
        if (list.isEmpty()) {
            list.addAll(
                listOf(
                    ReminderItem("p_fajr", "الفجر", "صلاة", "05:00", 15, "🌅"),
                    ReminderItem("p_dhuhr", "الظهر", "صلاة", "12:00", 15, "☀️"),
                    ReminderItem("p_asr", "العصر", "صلاة", "15:15", 15, "🌤️"),
                    ReminderItem("p_maghrib", "المغرب", "صلاة", "17:10", 15, "🌇"),
                    ReminderItem("p_isha", "العشاء", "صلاة", "18:30", 15, "🌙"),
                    ReminderItem("s_study", "مذاكرة اليوم", "مذاكرة", "16:30", 20, "📚")
                )
            )
            saveReminders(list)
        }
        return list
    }

    fun saveReminders(list: List<ReminderItem>) {
        val arr = JSONArray()
        list.forEach { r ->
            val daysArr = JSONArray()
            r.activeDays.forEach { daysArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("category", r.category)
                    put("timeHHMM", r.timeHHMM)
                    put("points", r.points)
                    put("iconEmoji", r.iconEmoji)
                    put("enabled", r.enabled)
                    put("activeDays", daysArr)
                    put("completedToday", r.completedToday)
                    put("customVoicePath", r.customVoicePath ?: "")
                    put("mediaUri", r.mediaUri ?: "")
                    put("mediaType", r.mediaType ?: "")
                }
            )
        }
        prefs.edit().putString("reminders", arr.toString()).apply()
    }

    fun getExercises(): MutableList<ExerciseItem> {
        val raw = prefs.getString("exercises", null)
        val list = mutableListOf<ExerciseItem>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val daysArr = o.optJSONArray("activeDays")
                    val days = mutableListOf<Int>()
                    if (daysArr != null) {
                        for (j in 0 until daysArr.length()) {
                            days.add(daysArr.optInt(j, j + 1))
                        }
                    } else {
                        days.addAll(listOf(1, 2, 3, 4, 5, 6, 7))
                    }
                    list.add(
                        ExerciseItem(
                            id = o.optString("id", "ex_${i + 1}"),
                            name = o.optString("name", "تمرين منزلي"),
                            category = o.optString("category", "حركة"),
                            instructions = o.optString("instructions", "نفّذ التمرين بلطف وأمان."),
                            durationMinutes = o.optInt("durationMinutes", 5),
                            points = o.optInt("points", 15),
                            iconEmoji = o.optString("iconEmoji", "🤸"),
                            reminderTime = o.optString("reminderTime", "18:30"),
                            activeDays = days,
                            isPrivate = o.optBoolean("isPrivate", false),
                            completedToday = o.optBoolean("completedToday", false),
                            customVoicePath = o.optString("customVoicePath", "").ifBlank { null },
                            mediaUri = o.optString("mediaUri", "").ifBlank { null },
                            mediaType = o.optString("mediaType", "").ifBlank { null }
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
        if (list.isEmpty()) {
            list.add(
                ExerciseItem(
                    id = "ex_stretch_1",
                    name = "إطالة خفيفة للظهر والكتفين",
                    category = "مرونة",
                    instructions = "قف باستقامة وخذ نفساً عميقاً مع رفع الذراعين للأعلى لمدة 10 ثوانٍ.",
                    durationMinutes = 5,
                    points = 15,
                    iconEmoji = "🤸",
                    reminderTime = "18:30",
                    isPrivate = false
                )
            )
            saveExercises(list)
        }
        return list
    }

    fun saveExercises(list: List<ExerciseItem>) {
        val arr = JSONArray()
        list.forEach { ex ->
            val daysArr = JSONArray()
            ex.activeDays.forEach { daysArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", ex.id)
                    put("name", ex.name)
                    put("category", ex.category)
                    put("instructions", ex.instructions)
                    put("durationMinutes", ex.durationMinutes)
                    put("points", ex.points)
                    put("iconEmoji", ex.iconEmoji)
                    put("reminderTime", ex.reminderTime)
                    put("activeDays", daysArr)
                    put("isPrivate", ex.isPrivate)
                    put("completedToday", ex.completedToday)
                    put("customVoicePath", ex.customVoicePath ?: "")
                    put("mediaUri", ex.mediaUri ?: "")
                    put("mediaType", ex.mediaType ?: "")
                }
            )
        }
        prefs.edit().putString("exercises", arr.toString()).apply()
    }

    fun getExceptions(): MutableList<ScheduleException> {
        val raw = prefs.getString("exceptions", null)
        val list = mutableListOf<ScheduleException>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        ScheduleException(
                            id = o.optString("id", "exc_${i + 1}"),
                            dateYYYYMMDD = o.optString("dateYYYYMMDD", todayKey()),
                            pauseAll = o.optBoolean("pauseAll", true),
                            note = o.optString("note", "")
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
        return list
    }

    fun saveExceptions(list: List<ScheduleException>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("dateYYYYMMDD", e.dateYYYYMMDD)
                    put("pauseAll", e.pauseAll)
                    put("note", e.note)
                }
            )
        }
        prefs.edit().putString("exceptions", arr.toString()).apply()
    }

    fun isReminderPausedToday(category: String): Boolean {
        val today = todayKey()
        return getExceptions().any { it.dateYYYYMMDD == today && it.pauseAll }
    }

    fun getAchievements(): MutableList<AchievementRecord> {
        val raw = prefs.getString("achievements", null)
        val list = mutableListOf<AchievementRecord>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        AchievementRecord(
                            id = o.optString("id", "ach_${i + 1}"),
                            title = o.optString("title", "إنجاز"),
                            pointsAwarded = o.optInt("pointsAwarded", 0),
                            dateLabel = o.optString("dateLabel", todayKey())
                        )
                    )
                }
            } catch (_: Exception) {
            }
        }
        return list
    }

    fun addAchievement(title: String, pointsAwarded: Int) {
        val list = getAchievements()
        list.add(
            0,
            AchievementRecord(
                id = "ach_${System.currentTimeMillis()}",
                title = title,
                pointsAwarded = pointsAwarded,
                dateLabel = todayKey()
            )
        )
        val arr = JSONArray()
        list.take(50).forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("title", a.title)
                    put("pointsAwarded", a.pointsAwarded)
                    put("dateLabel", a.dateLabel)
                }
            )
        }
        prefs.edit().putString("achievements", arr.toString()).apply()
    }

    fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("parentPin", parentPin)
        root.put("voiceEnabled", voiceEnabled)
        root.put("profiles", prefs.getString("profiles", "[]"))
        root.put("reminders", prefs.getString("reminders", "[]"))
        root.put("exercises", prefs.getString("exercises", "[]"))
        root.put("exceptions", prefs.getString("exceptions", "[]"))
        root.put("achievements", prefs.getString("achievements", "[]"))
        return root.toString(2)
    }

    fun importBackupJson(json: String): Boolean {
        return try {
            val root = JSONObject(json)
            val ed = prefs.edit()
            if (root.has("parentPin")) ed.putString("parent_pin", root.optString("parentPin", "1234"))
            if (root.has("voiceEnabled")) ed.putBoolean("voice_enabled", root.optBoolean("voiceEnabled", true))
            if (root.has("profiles")) ed.putString("profiles", root.optString("profiles", "[]"))
            if (root.has("reminders")) ed.putString("reminders", root.optString("reminders", "[]"))
            if (root.has("exercises")) ed.putString("exercises", root.optString("exercises", "[]"))
            if (root.has("exceptions")) ed.putString("exceptions", root.optString("exceptions", "[]"))
            if (root.has("achievements")) ed.putString("achievements", root.optString("achievements", "[]"))
            ed.apply()
            true
        } catch (_: Exception) {
            false
        }
    }
}
