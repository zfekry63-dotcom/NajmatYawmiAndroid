package com.najmatyawmi.app

import android.Manifest
import android.content.Context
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AppThemePalette(
    val id: String,
    val name: String,
    val primary: Int,
    val primaryDark: Int,
    val softBg: Int,
    val bannerStart: Int,
    val bannerEnd: Int,
    val chipBg: Int,
    val borderColor: Int,
    val goldBg: Int,
    val goldText: Int,
    val navActiveBg: Int
)

class MainActivity : AppCompatActivity() {

    private lateinit var store: LocalStore
    private var tts: EgyptianTtsManager? = null
    private lateinit var contentContainer: LinearLayout
    private var currentTab = "prayer" // prayer, study, exercises, rewards, parent

    private val themes = listOf(
        AppThemePalette(
            id = "purple",
            name = "موف",
            primary = Color.parseColor("#6D4AFF"),
            primaryDark = Color.parseColor("#3B218A"),
            softBg = Color.parseColor("#F6F4FF"),
            bannerStart = Color.parseColor("#EFE9FF"),
            bannerEnd = Color.parseColor("#E6F4FF"),
            chipBg = Color.parseColor("#FFFFFF"),
            borderColor = Color.parseColor("#DDD4FF"),
            goldBg = Color.parseColor("#FFF4C2"),
            goldText = Color.parseColor("#9A6B00"),
            navActiveBg = Color.parseColor("#ECE5FF")
        ),
        AppThemePalette(
            id = "pink",
            name = "بينك",
            primary = Color.parseColor("#EC4899"),
            primaryDark = Color.parseColor("#831843"),
            softBg = Color.parseColor("#FFF5F9"),
            bannerStart = Color.parseColor("#FFE4F1"),
            bannerEnd = Color.parseColor("#FFF0E8"),
            chipBg = Color.parseColor("#FFFFFF"),
            borderColor = Color.parseColor("#FBCFE8"),
            goldBg = Color.parseColor("#FEF3C7"),
            goldText = Color.parseColor("#92400E"),
            navActiveBg = Color.parseColor("#FCE7F3")
        ),
        AppThemePalette(
            id = "sky",
            name = "لبني",
            primary = Color.parseColor("#0EA5E9"),
            primaryDark = Color.parseColor("#0C4A6E"),
            softBg = Color.parseColor("#F2F9FF"),
            bannerStart = Color.parseColor("#DCF2FF"),
            bannerEnd = Color.parseColor("#E6FAF8"),
            chipBg = Color.parseColor("#FFFFFF"),
            borderColor = Color.parseColor("#BAE6FD"),
            goldBg = Color.parseColor("#FEF3C7"),
            goldText = Color.parseColor("#92400E"),
            navActiveBg = Color.parseColor("#E0F2FE")
        ),
        AppThemePalette(
            id = "green",
            name = "أخضر",
            primary = Color.parseColor("#10B981"),
            primaryDark = Color.parseColor("#064E3B"),
            softBg = Color.parseColor("#F2FBF7"),
            bannerStart = Color.parseColor("#D9F9EC"),
            bannerEnd = Color.parseColor("#EAFBE1"),
            chipBg = Color.parseColor("#FFFFFF"),
            borderColor = Color.parseColor("#A7F3D0"),
            goldBg = Color.parseColor("#FEF3C7"),
            goldText = Color.parseColor("#92400E"),
            navActiveBg = Color.parseColor("#D1FAE5")
        ),
        AppThemePalette(
            id = "yellow",
            name = "أصفر",
            primary = Color.parseColor("#F59E0B"),
            primaryDark = Color.parseColor("#78350F"),
            softBg = Color.parseColor("#FFFCF0"),
            bannerStart = Color.parseColor("#FFF3C4"),
            bannerEnd = Color.parseColor("#FFE8D6"),
            chipBg = Color.parseColor("#FFFFFF"),
            borderColor = Color.parseColor("#FDE68A"),
            goldBg = Color.parseColor("#FEF08A"),
            goldText = Color.parseColor("#854D0E"),
            navActiveBg = Color.parseColor("#FEF3C7")
        ),
        AppThemePalette(
            id = "orange",
            name = "برتقالي",
            primary = Color.parseColor("#F97316"),
            primaryDark = Color.parseColor("#7C2D12"),
            softBg = Color.parseColor("#FFF7F2"),
            bannerStart = Color.parseColor("#FFEDD5"),
            bannerEnd = Color.parseColor("#FFF7D6"),
            chipBg = Color.WHITE,
            borderColor = Color.parseColor("#FED7AA"),
            goldBg = Color.parseColor("#FEF3C7"),
            goldText = Color.parseColor("#92400E"),
            navActiveBg = Color.parseColor("#FFEDD5")
        ),
        AppThemePalette(
            id = "red",
            name = "أحمر",
            primary = Color.parseColor("#EF4444"),
            primaryDark = Color.parseColor("#7F1D1D"),
            softBg = Color.parseColor("#FFF5F5"),
            bannerStart = Color.parseColor("#FEE2E2"),
            bannerEnd = Color.parseColor("#FFEBF0"),
            chipBg = Color.WHITE,
            borderColor = Color.parseColor("#FECACA"),
            goldBg = Color.parseColor("#FEF3C7"),
            goldText = Color.parseColor("#92400E"),
            navActiveBg = Color.parseColor("#FEE2E2")
        ),
        AppThemePalette(
            id = "navy",
            name = "كحلي",
            primary = Color.parseColor("#3B82F6"),
            primaryDark = Color.parseColor("#1E3A8A"),
            softBg = Color.parseColor("#F3F6FF"),
            bannerStart = Color.parseColor("#DBEAFE"),
            bannerEnd = Color.parseColor("#E0E7FF"),
            chipBg = Color.WHITE,
            borderColor = Color.parseColor("#BFDBFE"),
            goldBg = Color.parseColor("#FEF3C7"),
            goldText = Color.parseColor("#92400E"),
            navActiveBg = Color.parseColor("#DBEAFE")
        )
    )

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

    private fun getSavedThemeId(): String {
        val prefs = getSharedPreferences("najmat_ui_prefs", Context.MODE_PRIVATE)
        return prefs.getString("selected_theme", "purple") ?: "purple"
    }

    private fun saveThemeId(id: String) {
        val prefs = getSharedPreferences("najmat_ui_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("selected_theme", id).apply()
    }

    private fun theme(): AppThemePalette {
        val id = getSavedThemeId()
        return themes.find { it.id == id } ?: themes.first()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun roundedBg(
        fillColor: Int,
        radiusDp: Int = 22,
        strokeColor: Int? = null,
        strokeWidthDp: Int = 1
    ): GradientDrawable {
        return GradientDrawable().apply {
            cornerRadius = dp(radiusDp).toFloat()
            setColor(fillColor)
            if (strokeColor != null) {
                setStroke(dp(strokeWidthDp), strokeColor)
            }
        }
    }

    private fun gradientBg(startColor: Int, endColor: Int, radiusDp: Int = 26): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(startColor, endColor)
        ).apply {
            cornerRadius = dp(radiusDp).toFloat()
        }
    }

    private fun arabicDateLabel(): String {
        return try {
            val sdf = SimpleDateFormat("EEEE، d MMMM", Locale("ar"))
            sdf.format(Date())
        } catch (_: Exception) {
            store.todayKey()
        }
    }

    private fun buildRootUi() {
        val t = theme()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(t.softBg)
        }

        // Top Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(16), dp(14), dp(16), dp(12))
            gravity = Gravity.CENTER_VERTICAL
        }

        topBar.addView(TextView(this).apply {
            text = "نجمة يومي ✨"
            textSize = 22f
            setTextColor(t.primaryDark)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })

        val me = try {
            store.getProfiles().first()
        } catch (_: Exception) {
            null
        }
        val pts = me?.points ?: 0

        val pointsPill = TextView(this).apply {
            text = "⭐ $pts"
            textSize = 14f
            setTextColor(t.goldText)
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(t.goldBg, 18)
            setPadding(dp(12), dp(6), dp(12), dp(6))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(6), 0, dp(6), 0) }
        }
        topBar.addView(pointsPill)

        val themeBtn = TextView(this).apply {
            text = "🎨"
            textSize = 18f
            background = roundedBg(t.navActiveBg, 18, t.borderColor, 1)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            setOnClickListener { showThemePickerDialog() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(4), 0, dp(4), 0) }
        }
        topBar.addView(themeBtn)

        val parentBtn = TextView(this).apply {
            text = "🔒"
            textSize = 16f
            background = roundedBg(t.navActiveBg, 18, t.borderColor, 1)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            setOnClickListener { promptParentPin() }
        }
        topBar.addView(parentBtn)

        root.addView(topBar)

        // Scrollable Body
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(24))
        }
        scroll.addView(contentContainer)
        root.addView(scroll)

        // Bottom Navigation Bar (4 tabs matching reference design)
        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.WHITE)
            setPadding(dp(8), dp(8), dp(8), dp(10))
            elevation = dp(8).toFloat()
        }

        val tabs = listOf(
            Triple("prayer", "🌙", "الصلاة"),
            Triple("study", "📖", "المذاكرة"),
            Triple("exercises", "⚡", "التمارين"),
            Triple("rewards", "🎁", "المكافآت")
        )

        tabs.forEach { (key, icon, label) ->
            val isActive = currentTab == key
            val tabItem = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = if (isActive) roundedBg(t.navActiveBg, 18) else null
                setPadding(dp(6), dp(8), dp(6), dp(8))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(dp(3), 0, dp(3), 0)
                }
                setOnClickListener {
                    currentTab = key
                    buildRootUi()
                    renderTab()
                }
            }
            tabItem.addView(TextView(this).apply {
                text = icon
                textSize = 18f
                gravity = Gravity.CENTER
            })
            tabItem.addView(TextView(this).apply {
                text = label
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(if (isActive) t.primary else Color.parseColor("#64748B"))
                setTypeface(null, if (isActive) Typeface.BOLD else Typeface.NORMAL)
            })
            bottomNav.addView(tabItem)
        }

        root.addView(bottomNav)
        setContentView(root)
    }

    private fun renderTab() {
        contentContainer.removeAllViews()
        when (currentTab) {
            "prayer" -> renderPrayerTab()
            "study" -> renderStudyTab()
            "exercises" -> renderExercisesTab()
            "rewards" -> renderRewardsTab()
            "parent" -> renderParentDashboard()
        }
    }

    private fun addWelcomeBanner(subtitle: String, cheersPhrase: String) {
        val t = theme()
        val meName = try {
            store.getProfiles().first().name
        } catch (_: Exception) {
            "نجمة"
        }

        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradientBg(t.bannerStart, t.bannerEnd, 26)
            setPadding(dp(18), dp(18), dp(18), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(18)) }
        }

        val datePill = TextView(this).apply {
            text = "📅 ${arabicDateLabel()}"
            textSize = 12f
            setTextColor(t.primary)
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(Color.WHITE, 14)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        banner.addView(datePill)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(12))
        }

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        textCol.addView(TextView(this).apply {
            text = "أهلاً يا $meName!"
            textSize = 24f
            setTextColor(t.primaryDark)
            setTypeface(null, Typeface.BOLD)
        })
        textCol.addView(TextView(this).apply {
            text = subtitle
            textSize = 14f
            setTextColor(Color.parseColor("#475569"))
            setPadding(0, dp(4), 0, 0)
        })
        row.addView(textCol)

        val starCircle = TextView(this).apply {
            text = "⭐"
            textSize = 36f
            gravity = Gravity.CENTER
            background = roundedBg(Color.WHITE, 36)
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72)).apply {
                setMargins(dp(10), 0, 0, 0)
            }
        }
        row.addView(starCircle)
        banner.addView(row)

        val cheerBtn = Button(this).apply {
            text = "🔊 اسمعي كلمة تشجيع"
            textSize = 14f
            isAllCaps = false
            setTextColor(t.primary)
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(Color.WHITE, 20, t.primary, 1)
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setOnClickListener {
                tts?.speak(cheersPhrase)
                Toast.makeText(this@MainActivity, cheersPhrase, Toast.LENGTH_SHORT).show()
            }
        }
        banner.addView(cheerBtn)

        contentContainer.addView(banner)
    }

    private fun renderSectionHeader(icon: String, title: String, subtitle: String) {
        val t = theme()
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
        }

        val iconBox = TextView(this).apply {
            text = icon
            textSize = 22f
            gravity = Gravity.CENTER
            background = roundedBg(t.navActiveBg, 16)
            layoutParams = LinearLayout.LayoutParams(dp(46), dp(46)).apply {
                setMargins(0, 0, dp(10), 0)
            }
        }
        header.addView(iconBox)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        col.addView(TextView(this).apply {
            text = title
            textSize = 22f
            setTextColor(t.primaryDark)
            setTypeface(null, Typeface.BOLD)
        })
        col.addView(TextView(this).apply {
            text = subtitle
            textSize = 13f
            setTextColor(Color.parseColor("#64748B"))
        })
        header.addView(col)
        contentContainer.addView(header)
    }

    private fun renderPrayerTab() {
        val t = theme()
        addWelcomeBanner(
            subtitle = "الصلاة والمذاكرة والحركة... اختاري خطوتك الأولى، وافرحي بكل خطوة تكملينها!",
            cheersPhrase = "أنتي شاطرة وممتازة، كل صلاة بتزود نورك ونجومك!"
        )

        renderSectionHeader("🌙", "ركن الصلاة", "كل صلاة تضيء نجمة في يومك.")

        // Two outlined pill buttons matching reference
        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(14))
        }
        actionsRow.addView(Button(this).apply {
            text = "🔔 تجربة التذكير"
            textSize = 13f
            isAllCaps = false
            setTextColor(t.primary)
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(Color.WHITE, 22, t.primary, 1)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                setMargins(0, 0, dp(6), 0)
            }
            setOnClickListener {
                tts?.speak("يا بطلة، حان وقت الصلاة الآن!")
                Toast.makeText(this@MainActivity, "تم تشغيل تذكير تجريبي", Toast.LENGTH_SHORT).show()
            }
        })
        actionsRow.addView(Button(this).apply {
            text = "⏰ ضبط المواقيت"
            textSize = 13f
            isAllCaps = false
            setTextColor(t.primary)
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(Color.WHITE, 22, t.primary, 1)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                setMargins(dp(6), 0, 0, 0)
            }
            setOnClickListener { promptParentPin() }
        })
        contentContainer.addView(actionsRow)

        val profiles = store.getProfiles()
        val me = profiles.first()
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val allReminders = store.getReminders()
        val prayers = allReminders.filter {
            it.enabled && it.activeDays.contains(dayOfWeek) &&
                (it.category.contains("صلا") || it.title.contains("فجر") ||
                    it.title.contains("ظهر") || it.title.contains("عصر") ||
                    it.title.contains("مغرب") || it.title.contains("عشاء"))
        }
        val listToShow = if (prayers.isNotEmpty()) prayers else allReminders.filter { it.enabled && it.activeDays.contains(dayOfWeek) }

        listToShow.forEach { r ->
            val icon = when {
                r.title.contains("فجر") -> "🌅"
                r.title.contains("ظهر") -> "☀️"
                r.title.contains("عصر") -> "🌤️"
                r.title.contains("مغرب") -> "🌇"
                r.title.contains("عشاء") -> "🌙"
                else -> "⭐"
            }
            addTaskCard(
                icon = icon,
                title = r.title,
                meta = "${r.timeHHMM}  •  +${r.points} نقطة",
                done = r.completedToday,
                doneText = "تم ✓",
                actionText = "✓ صلّيت!"
            ) {
                r.completedToday = true
                store.saveReminders(allReminders.map { if (it.id == r.id) r else it })
                me.points += r.points
                me.weeklyPoints += r.points
                me.completedCount += 1
                store.saveProfiles(profiles)
                store.addAchievement(r.title, r.points)
                tts?.speak("برافو عليكي، تقبل الله!")
                buildRootUi()
                renderTab()
            }
        }
    }

    private fun renderStudyTab() {
        val t = theme()
        renderSectionHeader("📖", "ركن المذاكرة", "ركّزي خطوة بخطوة وجمّعي نجوم التفوق!")

        val profiles = store.getProfiles()
        val me = profiles.first()
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val allReminders = store.getReminders()
        val studyList = allReminders.filter {
            it.enabled && it.activeDays.contains(dayOfWeek) &&
                !(it.category.contains("صلا") || it.title.contains("فجر") ||
                    it.title.contains("ظهر") || it.title.contains("عصر") ||
                    it.title.contains("مغرب") || it.title.contains("عشاء"))
        }

        if (studyList.isEmpty()) {
            val emptyCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(Color.WHITE, 22, t.borderColor, 1)
                setPadding(dp(20), dp(24), dp(20), dp(24))
                gravity = Gravity.CENTER
            }
            emptyCard.addView(TextView(this).apply {
                text = "لا توجد مهام مذاكرة مضافة لليوم.\nيمكنك إضافتها أو تعديلها من وضع الأهل 🔒."
                textSize = 14f
                setTextColor(Color.parseColor("#64748B"))
                gravity = Gravity.CENTER
            })
            contentContainer.addView(emptyCard)
            return
        }

        studyList.forEach { r ->
            val paused = store.isReminderPausedToday(r.category)
            addTaskCard(
                icon = "📚",
                title = if (paused) "${r.title} (موقوف اليوم)" else r.title,
                meta = "${r.timeHHMM}  •  +${r.points} نقطة",
                done = r.completedToday || paused,
                doneText = if (paused) "موقوف" else "تم ✓",
                actionText = "✓ أنجزتها!"
            ) {
                r.completedToday = true
                store.saveReminders(allReminders.map { if (it.id == r.id) r else it })
                me.points += r.points
                me.weeklyPoints += r.points
                me.completedCount += 1
                store.saveProfiles(profiles)
                store.addAchievement(r.title, r.points)
                tts?.speak("ممتازة! خلصتي المذاكرة بنجاح!")
                buildRootUi()
                renderTab()
            }
        }
    }

    private fun renderExercisesTab() {
        val t = theme()
        renderSectionHeader("⚡", "ركن التمارين", "حركة خفيفة ونشاط يومي ممتع!")

        val profiles = store.getProfiles()
        val me = profiles.first()
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val allExercises = store.getExercises()
        val list = allExercises.filter { it.activeDays.contains(dayOfWeek) }

        list.forEach { ex ->
            val badge = if (ex.isPrivate) "🔒 خاص" else "🌍 عام"
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(Color.WHITE, 22, t.borderColor, 1)
                setPadding(dp(16), dp(16), dp(16), dp(16))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(12)) }
            }

            val top = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            top.addView(TextView(this).apply {
                text = "🤸"
                textSize = 22f
                gravity = Gravity.CENTER
                background = roundedBg(t.navActiveBg, 14)
                layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply {
                    setMargins(0, 0, dp(10), 0)
                }
            })
            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            col.addView(TextView(this).apply {
                text = "${ex.name} ($badge)"
                textSize = 16f
                setTextColor(t.primaryDark)
                setTypeface(null, Typeface.BOLD)
            })
            col.addView(TextView(this).apply {
                text = "${ex.category}  •  ${ex.durationMinutes} دقائق  •  ${ex.reminderTime}"
                textSize = 12f
                setTextColor(t.primary)
            })
            top.addView(col)
            card.addView(top)

            card.addView(TextView(this).apply {
                text = ex.instructions
                textSize = 13f
                setTextColor(Color.parseColor("#475569"))
                setPadding(0, dp(8), 0, dp(10))
            })

            card.addView(Button(this).apply {
                text = if (ex.completedToday) "تم إنجاز التمرين ✓" else "✓ أتممت التمرين (+${ex.points} نقطة)"
                textSize = 13f
                isAllCaps = false
                isEnabled = !ex.completedToday
                setTextColor(if (ex.completedToday) Color.WHITE else t.primary)
                setTypeface(null, Typeface.BOLD)
                background = roundedBg(if (ex.completedToday) t.primary else t.navActiveBg, 18)
                setOnClickListener {
                    allExercises.find { it.id == ex.id }?.completedToday = true
                    store.saveExercises(allExercises)
                    me.points += ex.points
                    me.weeklyPoints += ex.points
                    me.completedCount += 1
                    store.saveProfiles(profiles)
                    store.addAchievement("تمرين: ${ex.name}", ex.points)
                    tts?.speak("برافو عليكي، كملتي التمرين!")
                    buildRootUi()
                    renderTab()
                }
            })

            contentContainer.addView(card)
        }
    }

    private fun renderRewardsTab() {
        val t = theme()
        renderSectionHeader("🎁", "المكافآت والنجوم", "اجمعي النقاط وافرحي بإنجازاتك!")

        val profiles = store.getProfiles()
        val me = profiles.first()

        // Summary Stats Card
        val statsCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = gradientBg(t.bannerStart, t.bannerEnd, 22)
            setPadding(dp(16), dp(18), dp(16), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(16)) }
        }
        listOf(
            Triple("⭐", "${me.points}", "النقاط"),
            Triple("🌟", "${me.stars}", "النجوم"),
            Triple("🏆", "${me.completedCount}", "المهام")
        ).forEach { (icon, num, label) ->
            val box = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            box.addView(TextView(this).apply { text = icon; textSize = 22f; gravity = Gravity.CENTER })
            box.addView(TextView(this).apply {
                text = num
                textSize = 20f
                setTextColor(t.primaryDark)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
            })
            box.addView(TextView(this).apply {
                text = label
                textSize = 12f
                setTextColor(Color.parseColor("#475569"))
                gravity = Gravity.CENTER
            })
            statsCard.addView(box)
        }
        contentContainer.addView(statsCard)

        // Theme Picker Card right inside Rewards tab too
        val themeCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(Color.WHITE, 22, t.borderColor, 1)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(16)) }
        }
        themeCard.addView(TextView(this).apply {
            text = "🎨 اختاري لون الثيم المفضل:"
            textSize = 15f
            setTextColor(t.primaryDark)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(10))
        })
        themeCard.addView(buildThemeColorSwatches())
        contentContainer.addView(themeCard)

        // Recent achievements
        val achCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(Color.WHITE, 22, t.borderColor, 1)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        achCard.addView(TextView(this).apply {
            text = "سجل الإنجازات الأخيرة"
            textSize = 16f
            setTextColor(t.primaryDark)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(8))
        })
        val records = store.getAchievements().take(10)
        if (records.isEmpty()) {
            achCard.addView(TextView(this).apply {
                text = "لا توجد إنجازات مسجلة بعد."
                textSize = 13f
                setTextColor(Color.parseColor("#64748B"))
            })
        } else {
            records.forEach { a ->
                achCard.addView(TextView(this).apply {
                    text = "⭐ ${a.title} (+${a.pointsAwarded} نقطة) - ${a.dateLabel}"
                    textSize = 13f
                    setTextColor(Color.parseColor("#334155"))
                    setPadding(0, dp(4), 0, dp(4))
                })
            }
        }
        contentContainer.addView(achCard)
    }

    private fun buildThemeColorSwatches(): LinearLayout {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val activeId = getSavedThemeId()
        themes.chunked(4).forEach { rowItems ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(4), 0, dp(4))
            }
            rowItems.forEach { palette ->
                val isSelected = palette.id == activeId
                val chip = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    background = roundedBg(
                        fillColor = if (isSelected) palette.navActiveBg else Color.parseColor("#F8FAFC"),
                        radiusDp = 16,
                        strokeColor = if (isSelected) palette.primary else Color.parseColor("#E2E8F0"),
                        strokeWidthDp = if (isSelected) 2 else 1
                    )
                    setPadding(dp(6), dp(8), dp(6), dp(8))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(dp(3), 0, dp(3), 0)
                    }
                    setOnClickListener {
                        saveThemeId(palette.id)
                        buildRootUi()
                        renderTab()
                    }
                }
                val dot = View(this).apply {
                    background = roundedBg(palette.primary, 10)
                    layoutParams = LinearLayout.LayoutParams(dp(14), dp(14)).apply {
                        setMargins(0, 0, dp(4), 0)
                    }
                }
                chip.addView(dot)
                chip.addView(TextView(this).apply {
                    text = palette.name
                    textSize = 11f
                    setTextColor(palette.primaryDark)
                    setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                })
                row.addView(chip)
            }
            wrapper.addView(row)
        }
        return wrapper
    }

    private fun showThemePickerDialog() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }
        val activeId = getSavedThemeId()
        lateinit var dialog: AlertDialog

        themes.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(4), 0, dp(4))
            }
            pair.forEach { palette ->
                val isSelected = palette.id == activeId
                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = roundedBg(
                        palette.navActiveBg,
                        16,
                        if (isSelected) palette.primary else palette.borderColor,
                        if (isSelected) 2 else 1
                    )
                    setPadding(dp(12), dp(12), dp(12), dp(12))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(dp(4), 0, dp(4), 0)
                    }
                    setOnClickListener {
                        saveThemeId(palette.id)
                        dialog.dismiss()
                        buildRootUi()
                        renderTab()
                    }
                }
                val dot = View(this).apply {
                    background = roundedBg(palette.primary, 12)
                    layoutParams = LinearLayout.LayoutParams(dp(20), dp(20)).apply {
                        setMargins(0, 0, dp(8), 0)
                    }
                }
                item.addView(dot)
                item.addView(TextView(this).apply {
                    text = if (isSelected) "${palette.name} ✓" else palette.name
                    textSize = 14f
                    setTextColor(palette.primaryDark)
                    setTypeface(null, Typeface.BOLD)
                })
                row.addView(item)
            }
            box.addView(row)
        }

        dialog = AlertDialog.Builder(this)
            .setTitle("اختار لون الثيم 🎨")
            .setView(box)
            .setNegativeButton("إغلاق", null)
            .create()
        dialog.show()
    }

    private fun addTaskCard(
        icon: String,
        title: String,
        meta: String,
        done: Boolean,
        doneText: String,
        actionText: String,
        onAction: () -> Unit
    ) {
        val t = theme()
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(Color.WHITE, 22, t.borderColor, 1)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }

        val iconBox = TextView(this).apply {
            text = icon
            textSize = 22f
            gravity = Gravity.CENTER
            background = roundedBg(t.softBg, 14)
            layoutParams = LinearLayout.LayoutParams(dp(46), dp(46)).apply {
                setMargins(0, 0, dp(12), 0)
            }
        }
        card.addView(iconBox)

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        info.addView(TextView(this).apply {
            text = title
            textSize = 17f
            setTextColor(t.primaryDark)
            setTypeface(null, Typeface.BOLD)
        })
        info.addView(TextView(this).apply {
            text = meta
            textSize = 12f
            setTextColor(Color.parseColor("#64748B"))
        })
        card.addView(info)

        val btn = Button(this).apply {
            text = if (done) doneText else actionText
            textSize = 13f
            isAllCaps = false
            isEnabled = !done
            setTextColor(if (done) Color.WHITE else t.primary)
            setTypeface(null, Typeface.BOLD)
            background = roundedBg(if (done) t.primary else t.navActiveBg, 18)
            setPadding(dp(14), dp(6), dp(14), dp(6))
            setOnClickListener { onAction() }
        }
        card.addView(btn)

        contentContainer.addView(card)
    }

    private fun promptParentPin() {
        val input = EditText(this).apply {
            hint = "الرمز السري (الافتراضي: 1234)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        AlertDialog.Builder(this)
            .setTitle("دخول وضع الأهل 🔒")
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
        val t = theme()
        renderSectionHeader("⚙️", "لوحة تحكم الأهل", "إدارة التذكيرات والتمارين والنسخ الاحتياطي")

        val vCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(Color.WHITE, 20, t.borderColor, 1)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(10)) }
        }
        vCard.addView(TextView(this).apply {
            text = "التذكير الصوتي (ar-EG)"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 15f
            setTextColor(t.primaryDark)
        })
        vCard.addView(Switch(this).apply {
            isChecked = store.voiceEnabled
            setOnCheckedChangeListener { _, checked -> store.voiceEnabled = checked }
        })
        contentContainer.addView(vCard)

        contentContainer.addView(Button(this).apply {
            text = "+ إضافة تمرين جديد (خاص / عام)"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedBg(t.primary, 18)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
            setOnClickListener { showAddExerciseDialog() }
        })

        contentContainer.addView(Button(this).apply {
            text = "+ إضافة استثناء لتاريخ محدد"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = roundedBg(t.primaryDark, 18)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(8)) }
            setOnClickListener { showAddExceptionDialog() }
        })

        contentContainer.addView(Button(this).apply {
            text = "نسخ احتياطي / استعادة JSON"
            isAllCaps = false
            setTextColor(t.goldText)
            background = roundedBg(t.goldBg, 18)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, dp(14)) }
            setOnClickListener { showBackupDialog() }
        })

        val reminders = store.getReminders()
        reminders.forEach { r ->
            val c = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(Color.WHITE, 18, t.borderColor, 1)
                setPadding(dp(14), dp(12), dp(14), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, 0, dp(8)) }
            }
            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            topRow.addView(TextView(this).apply {
                text = "${r.title} (${r.timeHHMM})"
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                textSize = 15f
                setTextColor(t.primaryDark)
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
                isAllCaps = false
                setOnClickListener { showEditTimeDialog(r, reminders) }
            })
            contentContainer.addView(c)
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
            setPadding(dp(18), dp(10), dp(18), dp(6))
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
            setPadding(dp(18), dp(10), dp(18), dp(6))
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
