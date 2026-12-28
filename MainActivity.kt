package com.najmatyawmi.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var store: LocalStore
    private var tts: EgyptianTtsManager? = null
    private lateinit var container: LinearLayout
    private var currentTab = "child"

    private val primaryGreen = Color.parseColor("#005D4B")
    private val darkTeal = Color.parseColor("#073B40")
    private val gold = Color.parseColor("#D4A017")
    private val softBg = Color.parseColor("#F4F8F7")

    private val notifPermLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
        } catch (_: Exception) {
        }

        store = LocalStore(this)
        try {
            store.resetDailyIfNeeded()
        } catch (_: Exception) {
        }

        try {
            tts = EgyptianTtsManager(this, store)
        } catch (_: Exception) {
            tts = null
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } catch (_: Exception) {
            }
        }

        try {
            ReminderScheduler.scheduleAll(this)
        } catch (_: Exception) {
        }

        buildRootUi()
        renderTab()
    }

    private fun buildRootUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(softBg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(darkTeal)
            setPadding(32, 36, 32, 28)
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(this).apply {
            text = "نجمة يومي"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
        })
        titleCol.addView(TextView(this).apply {
            text = "اليوم: ${store.todayKey()}"
            textSize = 12f
            setTextColor(Color.parseColor("#D0EAE5"))
        })
        header.addView(titleCol)

        header.addView(Button(this).apply {
            text = "الأهل"
            setBackgroundColor(primaryGreen)
            setTextColor(Color.WHITE)
            setOnClickListener { promptParentPin() }
        })
        root.addView(header)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
        }

        listOf(
            "child" to "اليوم",
            "exercises" to "التمارين",
            "compare" to "المقارنة"
        ).forEach { (key, label) ->
            nav.addView(Button(this).apply {
                text = label
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(6, 0, 6, 0)
                }
                setBackgroundColor(if (currentTab == key) primaryGreen else Color.parseColor("#E6F0EE"))
                setTextColor(if (currentTab == key) Color.WHITE else darkTeal)
                setOnClickListener {
                    currentTab = key
                    buildRootUi()
                    renderTab()
                }
            })
        }
        root.addView(nav)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 40)
        }
        scroll.addView(container)
        root.addView(scroll)

        setContentView(root)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable().apply {
            cornerRadius = 28f
            setColor(Color.WHITE)
            setStroke(2, Color.parseColor("#DCEAE7"))
        }
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(0, 0, 0, 18) }
    }

    private fun renderTab() {
        container.removeAllViews()
        when (currentTab) {
            "child" -> renderChildDashboard()
            "exercises" -> renderExercisesTab()
            "compare" -> renderCompareTab()
            "parent" -> renderParentDashboard()
        }
    }

    private fun renderChildDashboard() {
        val profiles = store.getProfiles()
        val me = profiles.first()
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)

        val pCard = card().apply { setPadding(28, 24, 28, 24) }
        pCard.addView(TextView(this).apply {
            text = "أهلا يا ${me.name}"
            textSize = 18f
            setTextColor(darkTeal)
            setTypeface(null, Typeface.BOLD)
        })
        pCard.addView(TextView(this).apply {
            text = "النقاط: ${me.points} | النجوم: ${me.stars} \vert{} الهدف اليومي: ${me.progressPercent}%"
            textSize = 14f
            setTextColor(primaryGreen)
            setPadding(0, 8, 0, 0)
        })
        container.addView(pCard)

        val reminders = store.getReminders().filter { it.enabled && it.activeDays.contains(dayOfWeek) }
        reminders.forEach { r ->
            val paused = store.isReminderPausedToday(r.category)
            val c = card()
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(24, 20, 24, 20)
                gravity = Gravity.CENTER_VERTICAL
            }
            val info = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            info.addView(TextView(this).apply {
                text = if (paused) "${r.title} (موقوف اليوم)" else r.title
                textSize = 16f
                setTextColor(darkTeal)
                setTypeface(null, Typeface.BOLD)
            })
            info.addView(TextView(this).apply {
                text = "الساعة: ${r.timeHHMM} \vert{} +${r.points} نقطة"
                textSize = 13f
                setTextColor(Color.DKGRAY)
            })
            row.addView(info)

            row.addView(Button(this).apply {
                text = if (r.completedToday) "تم" else "إنجاز"
                setBackgroundColor(if (r.completedToday || paused) Color.parseColor("#9CC7BC") else primaryGreen)
                setTextColor(Color.WHITE)
                isEnabled = !r.completedToday && !paused
                setOnClickListener {
                    r.completedToday = true
                    store.saveReminders(store.getReminders().map { if (it.id == r.id) r else it })
                    me.points += r.points
                    me.weeklyPoints += r.points
                    me.completedCount += 1
                    store.saveProfiles(profiles)
                    store.addAchievement(r.title, r.points)
                    tts?.speak("برافو عليك، كملت مهمتك")
                    renderTab()
                }
            })
            c.addView(row)
            container.addView(c)
        }
    }

    private fun renderExercisesTab() {
        val profiles = store.getProfiles()
        val me = profiles.first()
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val list = store.getExercises().filter { it.activeDays.contains(dayOfWeek) }

        container.addView(TextView(this).apply {
            text = "ركن التمارين"
            textSize = 20f
            setTextColor(darkTeal)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        })

        list.forEach { ex ->
            val c = card().apply { setPadding(24, 22, 24, 22) }
            val badge = if (ex.isPrivate) "خاص" else "عام"
            c.addView(TextView(this).apply {
                text = "${ex.name} ($badge)"
                textSize = 16f
                setTextColor(darkTeal)
                setTypeface(null, Typeface.BOLD)
            })
            c.addView(TextView(this).apply {
                text = "${ex.category} | ${ex.durationMinutes} دقائق \vert{} ${ex.reminderTime}"
                textSize = 12f
                setTextColor(primaryGreen)
            })
            c.addView(TextView(this).apply {
                text = ex.instructions
                textSize = 14f
                setTextColor(Color.DKGRAY)
                setPadding(0, 8, 0, 12)
            })
            c.addView(Button(this).apply {
                text = if (ex.completedToday) "تم إنجاز التمرين" else "إتمام التمرين (+${ex.points} نقطة)"
                setBackgroundColor(if (ex.completedToday) Color.parseColor("#9CC7BC") else gold)
                setTextColor(darkTeal)
                isEnabled = !ex.completedToday
                setOnClickListener {
                    val all = store.getExercises()
                    all.find { it.id == ex.id }?.completedToday = true
                    store.saveExercises(all)
                    me.points += ex.points
                    me.weeklyPoints += ex.points
                    me.completedCount += 1
                    store.saveProfiles(profiles)
                    store.addAchievement("تمرين: ${ex.name}", ex.points)
                    tts?.speak("برافو عليك، كملت التمرين")
                    renderTab()
                }
            })
            container.addView(c)
        }
    }

    private fun renderCompareTab() {
        val profiles = store.getProfiles()
        val note = card().apply { setPadding(24, 18, 24, 18) }
        note.addView(TextView(this).apply {
            text = "مقارنة الإنجازات المحلية (التمارين الخاصة لا تعرض هنا)"
            textSize = 13f
            setTextColor(darkTeal)
            setTypeface(null, Typeface.BOLD)
        })
        container.addView(note)

        profiles.forEach { p ->
            val c = card().apply { setPadding(24, 20, 24, 20) }
            c.addView(TextView(this).apply {
                text = p.name
                textSize = 17f
                setTextColor(primaryGreen)
                setTypeface(null, Typeface.BOLD)
            })
            c.addView(TextView(this).apply {
                text = "النقاط: ${p.points} | الأسبوع: ${p.weeklyPoints} \vert{} المهام: ${p.completedCount} | النجوم: ${p.stars} \vert{} التقدم: ${p.progressPercent}%"
                textSize = 13f
                setTextColor(darkTeal)
                setPadding(0, 6, 0, 0)
            })
            container.addView(c)
        }

        val achCard = card().apply { setPadding(24, 20, 24, 20) }
        achCard.addView(TextView(this).apply {
            text = "سجل الإنجازات الأخيرة"
            textSize = 16f
            setTextColor(darkTeal)
            setTypeface(null, Typeface.BOLD)
        })
        val records = store.getAchievements().take(8)
        if (records.isEmpty()) {
            achCard.addView(TextView(this).apply { text = "لا توجد إنجازات مسجلة بعد." })
        } else {
            records.forEach { a ->
                achCard.addView(TextView(this).apply {
                    text = "- ${a.title} (+${a.pointsAwarded} نقطة) - ${a.dateLabel}"
                    textSize = 13f
                    setTextColor(Color.DKGRAY)
                    setPadding(0, 6, 0, 0)
                })
            }
        }
        container.addView(achCard)
    }

    private fun promptParentPin() {
        val input = EditText(this).apply {
            hint = "الرمز السري (الافتراضي: 1234)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("دخول وضع الأهل")
            .setView(input)
            .setPositiveButton("دخول") { _, _ ->
                if (input.text.toString() == store.parentPin) {
                    currentTab = "parent"
                    renderTab()
                } else {
                    Toast.makeText(this, "الرمز السري غير صحيح", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun renderParentDashboard() {
        container.addView(TextView(this).apply {
            text = "لوحة تحكم الأهل"
            textSize = 20f
            setTextColor(darkTeal)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 12)
        })

        val vCard = card()
        val vBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 18, 24, 18)
            gravity = Gravity.CENTER_VERTICAL
        }
        vBox.addView(TextView(this).apply {
            text = "التذكير الصوتي (ar-EG)"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 15f
            setTextColor(darkTeal)
        })
        vBox.addView(Switch(this).apply {
            isChecked = store.voiceEnabled
            setOnCheckedChangeListener { _, checked -> store.voiceEnabled = checked }
        })
        vCard.addView(vBox)
        container.addView(vCard)

        container.addView(Button(this).apply {
            text = "+ إضافة تمرين جديد (خاص / عام)"
            setBackgroundColor(primaryGreen)
            setTextColor(Color.WHITE)
            setOnClickListener { showAddExerciseDialog() }
        })

        container.addView(Button(this).apply {
            text = "+ إضافة استثناء لتاريخ محدد"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 12 }
            setBackgroundColor(darkTeal)
            setTextColor(Color.WHITE)
            setOnClickListener { showAddExceptionDialog() }
        })

        container.addView(Button(this).apply {
            text = "نسخ احتياطي / استعادة JSON"
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 12 }
            setBackgroundColor(gold)
            setTextColor(darkTeal)
            setOnClickListener { showBackupDialog() }
        })

        container.addView(TextView(this).apply {
            text = "إدارة التذكيرات والأوقات"
            textSize = 16f
            setTextColor(darkTeal)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 22, 0, 10)
        })

        val reminders = store.getReminders()
        reminders.forEach { r ->
            val c = card().apply { setPadding(22, 18, 22, 18) }
            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            topRow.addView(TextView(this).apply {
                text = "${r.title} (${r.timeHHMM})"
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                textSize = 15f
                setTextColor(darkTeal)
                setTypeface(null, Typeface.BOLD)
            })
            topRow.addView(Switch(this).apply {
                isChecked = r.enabled
                setOnCheckedChangeListener { _, checked ->
                    r.enabled = checked
                    store.saveReminders(reminders)
                    ReminderScheduler.scheduleAll(this@MainActivity)
                }
            })
            c.addView(topRow)

            c.addView(Button(this).apply {
                text = "تعديل الوقت"
                setOnClickListener { showEditTimeDialog(r, reminders) }
            })
            container.addView(c)
        }
    }

    private fun showEditTimeDialog(r: ReminderItem, list: MutableList<ReminderItem>) {
        val et = EditText(this).apply {
            setText(r.timeHHMM)
            hint = "HH:MM"
        }
        AlertDialog.Builder(this)
            .setTitle("تعديل وقت ${r.title}")
            .setView(et)
            .setPositiveButton("حفظ") { _, _ ->
                r.timeHHMM = et.text.toString().trim()
                store.saveReminders(list)
                ReminderScheduler.scheduleAll(this)
                renderTab()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showAddExerciseDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 20, 36, 10)
        }
        val nameEt = EditText(this).apply { hint = "اسم التمرين" }
        val catEt = EditText(this).apply { hint = "الفئة (توازن / إطالة / مرونة)" }
        val instEt = EditText(this).apply { hint = "خطوات التمرين" }
        val timeEt = EditText(this).apply {
            setText("18:30")
            hint = "HH:MM"
        }
        val privCb = CheckBox(this).apply {
            text = "تمرين خاص"
            isChecked = true
        }
        layout.addView(nameEt)
        layout.addView(catEt)
        layout.addView(instEt)
        layout.addView(timeEt)
        layout.addView(privCb)

        AlertDialog.Builder(this)
            .setTitle("إضافة تمرين")
            .setView(layout)
            .setPositiveButton("حفظ") { _, _ ->
                val list = store.getExercises()
                list.add(
                    ExerciseItem(
                        id = "ex_${System.currentTimeMillis()}",
                        name = nameEt.text.toString().ifBlank { "تمرين منزلي" },
                        category = catEt.text.toString().ifBlank { "تمارين منزلية" },
                        instructions = instEt.text.toString().ifBlank { "نفذ التمرين بأمان." },
                        reminderTime = timeEt.text.toString().ifBlank { "18:30" },
                        isPrivate = privCb.isChecked
                    )
                )
                store.saveExercises(list)
                Toast.makeText(this, "تم حفظ التمرين", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showAddExceptionDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 20, 36, 10)
        }
        val dateEt = EditText(this).apply {
            setText(store.todayKey())
            hint = "YYYY-MM-DD"
        }
        val noteEt = EditText(this).apply { hint = "السبب (مثال: يوم درس)" }
        val pauseAllCb = CheckBox(this).apply {
            text = "إيقاف كل التذكيرات في هذا اليوم"
            isChecked = true
        }
        layout.addView(dateEt)
        layout.addView(noteEt)
        layout.addView(pauseAllCb)

        AlertDialog.Builder(this)
            .setTitle("إضافة استثناء")
            .setView(layout)
            .setPositiveButton("حفظ") { _, _ ->
                val list = store.getExceptions()
                list.add(
                    ScheduleException(
                        id = "exc_${System.currentTimeMillis()}",
                        dateYYYYMMDD = dateEt.text.toString().trim(),
                        pauseAll = pauseAllCb.isChecked,
                        note = noteEt.text.toString().trim()
                    )
                )
                store.saveExceptions(list)
                ReminderScheduler.scheduleAll(this)
                Toast.makeText(this, "تم حفظ الاستثناء", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showBackupDialog() {
        val et = EditText(this).apply {
            setText(store.exportBackupJson())
            minLines = 6
        }
        AlertDialog.Builder(this)
            .setTitle("نسخ احتياطي / استعادة")
            .setView(et)
            .setPositiveButton("استعادة النص") { _, _ ->
                val ok = store.importBackupJson(et.text.toString())
                Toast.makeText(this, if (ok) "تمت الاستعادة" else "JSON غير صالح", Toast.LENGTH_SHORT).show()
                ReminderScheduler.scheduleAll(this)
                renderTab()
            }
            .setNegativeButton("إغلاق", null)
            .show()
    }

    override fun onDestroy() {
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        super.onDestroy()
    }
}
