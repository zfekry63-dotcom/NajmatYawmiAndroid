package com.najmatyawmi.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("najmat_yawmi_prefs_v2", Context.MODE_PRIVATE)

    var parentPin: String
        get() = prefs.getString("parent_pin", "1234") ?: "1234"
        set(value) = prefs.edit().putString("parent_pin", value).apply()

    var voiceEnabled: Boolean
        get() = prefs.getBoolean("voice_enabled", true)
        set(value) = prefs.edit().putBoolean("voice_enabled", value).apply()

    var speechRate: Float
        get() = prefs.getFloat("speech_rate", 1.0f)
        set(value) = prefs.edit().putFloat("speech_rate", value).apply()

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun resetDailyIfNeeded() {
        val today = todayKey()
        val lastDay = prefs.getString("last_active_day", null)
        if (lastDay != null && lastDay != today) {
            val reminders = getReminders().map { it.copy(completedToday = false) }
            saveReminders(reminders)
            val exercises = getExercises().map { it.copy(completedToday = false) }
            saveExercises(exercises)
        }
        prefs.edit().putString("last_active_day", today).apply()
    }

    fun getProfiles(): MutableList<ChildProfile> {
        val raw = prefs.getString("profiles", null) ?: return mutableListOf(
            ChildProfile("c1", "بطلنا الأول", 75, 75, 3, 100),
            ChildProfile("c2", "النجم الثاني", 50, 50, 2, 100)
        )
        val arr = JSONArray(raw)
        val list = mutableListOf<ChildProfile>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(ChildProfile(
                o.getString("id"), o.getString("name"),
                o.optInt("points", 0), o.optInt("weeklyPoints", 0),
                o.optInt("completedCount", 0), o.optInt("dailyGoalPoints", 100)
            ))
        }
        return list
    }

    fun saveProfiles(list: List<ChildProfile>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("name", it.name)
                put("points", it.points); put("weeklyPoints", it.weeklyPoints)
                put("completedCount", it.completedCount); put("dailyGoalPoints", it.dailyGoalPoints)
            })
        }
        prefs.edit().putString("profiles", arr.toString()).apply()
    }

    fun getReminders(): MutableList<ReminderItem> {
        val raw = prefs.getString("reminders", null) ?: return defaultReminders().also { saveReminders(it) }
        val arr = JSONArray(raw)
        val list = mutableListOf<ReminderItem>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val daysArr = o.optJSONArray("activeDays")
            val days = mutableListOf<Int>()
            if (daysArr != null) {
                for (d in 0 until daysArr.length()) days.add(daysArr.getInt(d))
            } else {
                days.addAll(listOf(1, 2, 3, 4, 5, 6, 7))
            }
            list.add(ReminderItem(
                o.getString("id"), o.getString("title"), o.getString("category"),
                o.getString("timeHHMM"), o.optBoolean("enabled", true),
                days, o.optString("voiceMessage", ""), o.optInt("points", 15),
                o.optBoolean("completedToday", false)
            ))
        }
        return list
    }

    fun saveReminders(list: List<ReminderItem>) {
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id); put("title", r.title); put("category", r.category)
                put("timeHHMM", r.timeHHMM); put("enabled", r.enabled)
                put("activeDays", JSONArray(r.activeDays))
                put("voiceMessage", r.voiceMessage); put("points", r.points)
                put("completedToday", r.completedToday)
            })
        }
        prefs.edit().putString("reminders", arr.toString()).apply()
    }

    fun getExceptions(): MutableList<ScheduleException> {
        val raw = prefs.getString("exceptions", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<ScheduleException>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val catsArr = o.optJSONArray("pausedCategories")
            val cats = mutableListOf<String>()
            if (catsArr != null) {
                for (c in 0 until catsArr.length()) cats.add(catsArr.getString(c))
            }
            list.add(ScheduleException(
                o.getString("id"), o.getString("dateYYYYMMDD"),
                o.optBoolean("pauseAll", true), cats, o.optString("note", "")
            ))
        }
        return list
    }

    fun saveExceptions(list: List<ScheduleException>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id); put("dateYYYYMMDD", e.dateYYYYMMDD)
                put("pauseAll", e.pauseAll); put("pausedCategories", JSONArray(e.pausedCategories))
                put("note", e.note)
            })
        }
        prefs.edit().putString("exceptions", arr.toString()).apply()
    }

    fun isReminderPausedToday(category: String): Boolean {
        val today = todayKey()
        return getExceptions().any { ex ->
            ex.dateYYYYMMDD == today && (ex.pauseAll || ex.pausedCategories.contains(category))
        }
    }

    fun getExercises(): MutableList<ExerciseItem> {
        val raw = prefs.getString("exercises", null) ?: return defaultExercises().also { saveExercises(it) }
        val arr = JSONArray(raw)
        val list = mutableListOf<ExerciseItem>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val daysArr = o.optJSONArray("activeDays")
            val days = mutableListOf<Int>()
            if (daysArr != null) {
                for (d in 0 until daysArr.length()) days.add(daysArr.getInt(d))
            } else {
                days.addAll(listOf(1, 2, 3, 4, 5, 6, 7))
            }
            list.add(ExerciseItem(
                o.getString("id"), o.getString("name"), o.getString("category"),
                o.getString("instructions"), o.optInt("durationMinutes", 10),
                o.optString("reminderTime", "18:30"), days, o.optBoolean("isPrivate", true),
                o.optInt("points", 25), o.optBoolean("completedToday", false)
            ))
        }
        return list
    }

    fun saveExercises(list: List<ExerciseItem>) {
        val arr = JSONArray()
        list.forEach { ex ->
            arr.put(JSONObject().apply {
                put("id", ex.id); put("name", ex.name); put("category", ex.category)
                put("instructions", ex.instructions); put("durationMinutes", ex.durationMinutes)
                put("reminderTime", ex.reminderTime); put("activeDays", JSONArray(ex.activeDays))
                put("isPrivate", ex.isPrivate); put("points", ex.points)
                put("completedToday", ex.completedToday)
            })
        }
        prefs.edit().putString("exercises", arr.toString()).apply()
    }

    fun getAchievements(): MutableList<AchievementRecord> {
        val raw = prefs.getString("achievements", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val list = mutableListOf<AchievementRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(AchievementRecord(
                o.getString("id"), o.getString("title"),
                o.optInt("pointsAwarded", 0), o.optString("dateLabel", "")
            ))
        }
        return list
    }

    fun addAchievement(title: String, pointsAwarded: Int) {
        val list = getAchievements()
        list.add(0, AchievementRecord(
            id = "ach_${System.currentTimeMillis()}",
            title = title,
            pointsAwarded = pointsAwarded,
            dateLabel = todayKey()
        ))
        val trimmed = list.take(50)
        val arr = JSONArray()
        trimmed.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id); put("title", a.title)
                put("pointsAwarded", a.pointsAwarded); put("dateLabel", a.dateLabel)
            })
        }
        prefs.edit().putString("achievements", arr.toString()).apply()
    }

    fun exportBackupJson(): String {
        return JSONObject().apply {
            put("parentPin", parentPin)
            put("voiceEnabled", voiceEnabled)
            put("speechRate", speechRate)
            put("profiles", prefs.getString("profiles", "[]"))
            put("reminders", prefs.getString("reminders", "[]"))
            put("exercises", prefs.getString("exercises", "[]"))
            put("exceptions", prefs.getString("exceptions", "[]"))
            put("achievements", prefs.getString("achievements", "[]"))
        }.toString(2)
    }

    fun importBackupJson(jsonText: String): Boolean {
        return try {
            val obj = JSONObject(jsonText)
            parentPin = obj.optString("parentPin", parentPin)
            voiceEnabled = obj.optBoolean("voiceEnabled", voiceEnabled)
            speechRate = obj.optDouble("speechRate", speechRate.toDouble()).toFloat()
            prefs.edit()
                .putString("profiles", obj.optString("profiles", prefs.getString("profiles", "[]")))
                .putString("reminders", obj.optString("reminders", prefs.getString("reminders", "[]")))
                .putString("exercises", obj.optString("exercises", prefs.getString("exercises", "[]")))
                .putString("exceptions", obj.optString("exceptions", "[]"))
                .putString("achievements", obj.optString("achievements", "[]"))
                .apply()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun defaultReminders() = mutableListOf(
        ReminderItem("p_fajr", "صلاة الفجر", "prayer", "05:00", true, listOf(1,2,3,4,5,6,7), "متنساش تصلي الفجر يا بطل!", 20),
        ReminderItem("p_dhuhr", "صلاة الظهر", "prayer", "12:15", true, listOf(1,2,3,4,5,6,7), "حان وقت صلاة الظهر!", 20),
        ReminderItem("p_asr", "صلاة العصر", "prayer", "15:15", true, listOf(1,2,3,4,5,6,7), "يلا نصلي العصر يا نجم!", 20),
        ReminderItem("p_maghrib", "صلاة المغرب", "prayer", "17:30", true, listOf(1,2,3,4,5,6,7), "متنساش تصلي المغرب!", 20),
        ReminderItem("p_isha", "صلاة العشاء", "prayer", "18:50", true, listOf(1,2,3,4,5,6,7), "وقت صلاة العشاء يا بطل!", 20),
        ReminderItem("s_morning", "المذاكرة الصباحية", "study", "09:00", true, listOf(1,2,3,4,5,6,7), "يلا يا بطل، وقت المذاكرة!", 30),
        ReminderItem("s_evening", "المذاكرة المسائية", "study", "19:30", true, listOf(1,2,3,4,5,6,7), "يلا نراجع دروسنا شوية!", 30),
        ReminderItem("e_maghrib", "تمارين بعد المغرب", "exercise", "18:00", true, listOf(1,2,3,4,5,6,7), "يلا نعمل شوية تمارين!", 25),
        ReminderItem("e_night", "تمارين 9:30 مساءً", "exercise", "21:30", false, listOf(1,2,3,4,5,6,7), "تذكير بتمارين بالليل الخفيفة!", 25)
    )

    private fun defaultExercises() = mutableListOf(
        ExerciseItem("ex1", "تمدد خفيف للظهر والكتفين", "تمارين إطالة", "قف باستقامة وارفع يديك للأعلى 10 ثوانٍ ثم استرخِ، كرر 5 مرات.", 10, "18:00", listOf(1,2,3,4,5,6,7), true, 25),
        ExerciseItem("ex2", "الوقوف على قدم واحدة", "تمارين توازن", "قف بجانب الكرسي وارفع قدمًا واحدة 10 ثوانٍ لكل جانب.", 8, "18:15", listOf(1,2,3,4,5,6,7), false, 25)
    )
}
