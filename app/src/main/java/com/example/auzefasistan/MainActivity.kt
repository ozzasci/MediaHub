package com.example.auzefasistan

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Html
import android.util.Xml
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val CURRENT_APP_VERSION = "3.3"
private const val GITHUB_REPO = "ozzasci/MediaHub"
private const val NOTIF_CHANNEL_ID = "auzef_asistan_channel_v33"
private const val COPYRIGHT_TEXT = "© 2026 Oğuz Bulut • AUZEF Asistan v$CURRENT_APP_VERSION"

enum class AppThemeStyle(
    val id: String,
    val label: String,
    val isDark: Boolean,
    val primary: Color,
    val secondary: Color,
    val bg: Color,
    val bar: Color,
    val card: Color,
    val altCard: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color
) {
    LIGHT_MODERN("light_modern", "Açık Modern", false, Color(0xFF0A84FF), Color(0xFF16A34A), Color(0xFFF1F5F9), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFE0F2FE), Color(0xFFCBD5E1), Color(0xFF0F172A), Color(0xFF475569)),
    DARK_SAPPHIRE("dark_sapphire", "Gece Safir", true, Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFF0B1120), Color(0xFF111827), Color(0xFF1E293B), Color(0xFF172554), Color(0xFF334155), Color(0xFFF8FAFC), Color(0xFF94A3B8)),
    AMOLED_BLACK("amoled_black", "AMOLED Siyah", true, Color(0xFF0A84FF), Color(0xFF30D158), Color(0xFF000000), Color(0xFF09090B), Color(0xFF121215), Color(0xFF18181B), Color(0xFF27272A), Color(0xFFFFFFFF), Color(0xFFA1A1AA)),
    EMERALD_CREAM("emerald_cream", "Zümrüt & Krem", false, Color(0xFF059669), Color(0xFFD97706), Color(0xFFF5F5F0), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFD1FAE5), Color(0xFFD6D3D1), Color(0xFF1C1917), Color(0xFF57534E));

    companion object {
        fun fromId(id: String?): AppThemeStyle = values().firstOrNull { it.id == id } ?: LIGHT_MODERN
    }
}

data class StudySourceItem(
    val id: String,
    val title: String,
    val category: String,
    val url: String,
    val note: String,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val openCount: Int = 0,
    val rssUrl: String = ""
)

data class StudyUnitItem(
    val id: String,
    val courseName: String,
    val unitNumber: Int,
    val title: String,
    val summary: String,
    val url: String = "https://auzef.istanbul.edu.tr/",
    val isCompleted: Boolean = false
)

data class ConceptCardItem(
    val id: String,
    val courseName: String,
    val term: String,
    val dateOrTag: String,
    val definition: String,
    val isFlaggedForReview: Boolean = false
)

data class FeedItem(
    val id: String,
    val sourceId: String,
    val sourceTitle: String,
    val category: String,
    val title: String,
    val link: String,
    val pubDate: String,
    val summary: String = ""
)

data class QuizQuestionItem(
    val id: String,
    val subject: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = ""
)

data class QuizSessionState(
    val title: String,
    val questions: List<QuizQuestionItem>,
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val wrongQuestionsInSession: List<QuizQuestionItem> = emptyList(),
    val isFinished: Boolean = false
)

data class ScheduledNotificationRule(
    val id: String,
    val label: String,
    val times: List<String>,
    val daysOfWeek: List<Int>,
    val mode: String = "QUIZ",
    val quizStrategy: String = "FIVE_PER_COURSE",
    val categoryFilter: String = "Tümü",
    val customMessage: String = "",
    val quizQuestionId: String = "",
    val enabled: Boolean = true
)

data class AppReleaseInfo(
    val latestVersion: String,
    val releaseTitle: String,
    val downloadUrl: String,
    val hasUpdate: Boolean
)

private fun canUseExactAlarms(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.canScheduleExactAlarms()
    } else {
        true
    }
}

private fun openExactAlarmSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:" + context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Ayarlar > Alarmlar ve hatırlatıcılar bölümünden izin verin", Toast.LENGTH_LONG).show()
        }
    }
}

private suspend fun dispatchScheduledRuleNow(
    context: Context,
    prefs: SharedPreferences,
    rule: ScheduledNotificationRule,
    slotTime: String
) {
    val notifUniqueId = (rule.id + "_" + slotTime + "_" + System.nanoTime()).hashCode()
    when (rule.mode) {
        "QUIZ" -> {
            val bank = loadQuizBank(prefs)
            if (bank.isNotEmpty()) {
                val wrongIds = loadWrongQuestionIds(prefs)
                val pool = when (rule.quizStrategy) {
                    "WRONG_ONLY" -> bank.filter { it.id in wrongIds }.ifEmpty { bank }
                    else -> bank
                }
                val q = pool.random()
                val letters = listOf("A", "B", "C", "D", "E")
                val optsText = q.options.mapIndexed { idx, opt ->
                    "${letters.getOrElse(idx) { "${idx + 1}" }}) $opt"
                }.joinToString("  ")
                sendCustomScheduledNotification(
                    context = context,
                    title = "AUZEF Soru ($slotTime) • ${q.subject}",
                    body = q.question + "\n" + optsText,
                    targetUrl = null,
                    quizId = q.id,
                    quizStrategy = rule.quizStrategy,
                    notifId = notifUniqueId
                )
            }
        }
        "CONCEPT" -> {
            val cards = loadConceptCards(prefs)
            if (cards.isNotEmpty()) {
                val flagged = cards.filter { it.isFlaggedForReview }.ifEmpty { cards }
                val c = flagged.random()
                sendCustomScheduledNotification(
                    context = context,
                    title = "Kavram Kartı ($slotTime) • ${c.courseName}",
                    body = "${c.term} (${c.dateOrTag}): ${c.definition}",
                    targetUrl = null,
                    quizId = null,
                    quizStrategy = null,
                    notifId = notifUniqueId
                )
            }
        }
        "NOTE" -> {
            sendCustomScheduledNotification(
                context = context,
                title = "${rule.label} ($slotTime)",
                body = rule.customMessage.ifBlank { "AUZEF ünite ve soru tekrar zamanı." },
                targetUrl = null,
                quizId = null,
                quizStrategy = null,
                notifId = notifUniqueId
            )
        }
        else -> {
            val sources = loadStudySources(prefs)
            val filtered = if (rule.categoryFilter == "Tümü") sources else sources.filter { it.category.equals(rule.categoryFilter, true) }
            val items = fetchAllFeedItems(filtered)
            val top = items.firstOrNull()
            if (top != null) {
                sendCustomScheduledNotification(
                    context = context,
                    title = "${rule.label} ($slotTime) • ${top.sourceTitle}",
                    body = top.title,
                    targetUrl = top.link,
                    quizId = null,
                    quizStrategy = null,
                    notifId = notifUniqueId
                )
            } else {
                sendCustomScheduledNotification(
                    context = context,
                    title = "${rule.label} ($slotTime)",
                    body = "${rule.categoryFilter} ders kaynaklarını gözden geçirin.",
                    targetUrl = null,
                    quizId = null,
                    quizStrategy = null,
                    notifId = notifUniqueId
                )
            }
        }
    }
}

class ScheduledNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("AUZEFAsistanPrefs", Context.MODE_PRIVATE)
        val rules = loadScheduledNotificationRules(prefs)

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            rescheduleAllNotificationRules(context, rules)
            return
        }

        val ruleId = intent.getStringExtra("rule_id") ?: return
        val slotTime = intent.getStringExtra("slot_time") ?: ""
        val rule = rules.firstOrNull { it.id == ruleId } ?: return
        if (!rule.enabled) {
            cancelNotificationRuleSlots(context, rule)
            return
        }

        if (slotTime.isNotBlank()) {
            scheduleSingleTimeSlot(context, rule, slotTime)
        } else {
            scheduleSingleNotificationRule(context, rule)
        }

        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (rule.daysOfWeek.isNotEmpty() && today !in rule.daysOfWeek) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                dispatchScheduledRuleNow(context, prefs, rule, slotTime.ifBlank { "Now" })
            } finally {
                pendingResult.finish()
            }
        }
    }
}

private fun buildSlotPendingIntent(context: Context, ruleId: String, timeStr: String): PendingIntent {
    val requestCode = (ruleId + "_" + timeStr).hashCode()
    val intent = Intent(context, ScheduledNotificationReceiver::class.java).apply {
        putExtra("rule_id", ruleId)
        putExtra("slot_time", timeStr)
    }
    return PendingIntent.getBroadcast(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

private fun cancelNotificationRuleSlots(context: Context, rule: ScheduledNotificationRule) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    rule.times.distinct().forEach { timeStr ->
        try {
            alarmManager.cancel(buildSlotPendingIntent(context, rule.id, timeStr))
        } catch (_: Exception) {
        }
    }
}

private fun scheduleSingleTimeSlot(context: Context, rule: ScheduledNotificationRule, timeStr: String) {
    val parts = timeStr.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: return

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildSlotPendingIntent(context, rule.id, timeStr)

    if (!rule.enabled) {
        alarmManager.cancel(pendingIntent)
        return
    }

    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (!after(now)) {
            add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent)
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent)
        }
    } catch (_: Exception) {
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent)
        } catch (_: Exception) {
        }
    }
}

private fun scheduleSingleNotificationRule(context: Context, rule: ScheduledNotificationRule) {
    rule.times.distinct().forEach { timeStr ->
        scheduleSingleTimeSlot(context, rule, timeStr)
    }
}

private fun rescheduleAllNotificationRules(context: Context, rules: List<ScheduledNotificationRule>) {
    rules.forEach { scheduleSingleNotificationRule(context, it) }
}

private fun sendCustomScheduledNotification(
    context: Context,
    title: String,
    body: String,
    targetUrl: String?,
    quizId: String?,
    quizStrategy: String?,
    notifId: Int
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            NOTIF_CHANNEL_ID,
            "AUZEF Asistan Bildirimleri",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Çoklu saatli AUZEF test soruları, kavram kartları ve çalışma hatırlatmaları"
        }
        nm.createNotificationChannel(channel)
    }

    val clickIntent = if (!quizId.isNullOrBlank()) {
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_quiz_id", quizId)
            putExtra("open_quiz_strategy", quizStrategy ?: "FIVE_PER_COURSE")
        }
    } else if (!targetUrl.isNullOrBlank()) {
        Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
    } else {
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
    }

    val pendingIntent = PendingIntent.getActivity(
        context,
        notifId,
        clickIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, NOTIF_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notif_auzef)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    nm.notify(notifId, notification)
}

class FeedSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("AUZEFAsistanPrefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("feed_notifications_enabled", false)) {
            return Result.success()
        }
        val sources = loadStudySources(prefs)
        val items = fetchAllFeedItems(sources)
        val latest = items.firstOrNull() ?: return Result.success()
        val lastLink = prefs.getString("last_notified_feed_link", "") ?: ""
        if (latest.link != lastLink) {
            prefs.edit().putString("last_notified_feed_link", latest.link).apply()
            sendCustomScheduledNotification(
                context = applicationContext,
                title = "AUZEF Akış • ${latest.sourceTitle}",
                body = latest.title,
                targetUrl = latest.link,
                quizId = null,
                quizStrategy = null,
                notifId = latest.link.hashCode()
            )
        }
        return Result.success()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedUrl = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            extractFirstUrl(intent.getStringExtra(Intent.EXTRA_TEXT) ?: "")
        } else {
            null
        }
        val initialQuizId = intent?.getStringExtra("open_quiz_id")
        val initialQuizStrategy = intent?.getStringExtra("open_quiz_strategy")

        val prefs = getSharedPreferences("AUZEFAsistanPrefs", Context.MODE_PRIVATE)
        rescheduleAllNotificationRules(this, loadScheduledNotificationRules(prefs))
        scheduleFeedWorker(this)

        setContent {
            var themeStyle by remember { mutableStateOf(AppThemeStyle.fromId(prefs.getString("app_theme_style", null))) }
            val scheme = if (themeStyle.isDark) {
                darkColorScheme(
                    primary = themeStyle.primary,
                    secondary = themeStyle.secondary,
                    background = themeStyle.bg,
                    surface = themeStyle.card
                )
            } else {
                lightColorScheme(
                    primary = themeStyle.primary,
                    secondary = themeStyle.secondary,
                    background = themeStyle.bg,
                    surface = themeStyle.card
                )
            }
            MaterialTheme(colorScheme = scheme) {
                AUZEFAsistanApp(
                    themeStyle = themeStyle,
                    initialSharedUrl = sharedUrl,
                    initialQuizId = initialQuizId,
                    initialQuizStrategy = initialQuizStrategy,
                    onSelectTheme = { selected ->
                        themeStyle = selected
                        prefs.edit().putString("app_theme_style", selected.id).apply()
                    }
                )
            }
        }
    }
}

private fun scheduleFeedWorker(context: Context) {
    val request = PeriodicWorkRequestBuilder<FeedSyncWorker>(30, TimeUnit.MINUTES).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "AUZEFAsistanFeedSync",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}

private fun buildQuizSession(
    bank: List<QuizQuestionItem>,
    wrongIds: Set<String>,
    strategy: String,
    subjectFilter: String = "Tümü",
    firstQuestionId: String? = null
): QuizSessionState? {
    val filteredBank = if (subjectFilter == "Tümü") bank else bank.filter { it.subject.contains(subjectFilter, ignoreCase = true) }
    val workingBank = filteredBank.ifEmpty { bank }
    if (workingBank.isEmpty()) return null
    val firstQ = if (!firstQuestionId.isNullOrBlank()) bank.firstOrNull { it.id == firstQuestionId } else null

    val questions = when (strategy) {
        "FIVE_PER_COURSE" -> {
            val grouped = workingBank.groupBy { it.subject.substringBefore(" (Ünite").trim() }
            val picked = grouped.values.flatMap { it.shuffled().take(5) }.shuffled().toMutableList()
            if (firstQ != null) {
                picked.removeAll { it.id == firstQ.id }
                picked.add(0, firstQ)
            }
            picked
        }
        "WRONG_ONLY" -> {
            val wrongList = workingBank.filter { it.id in wrongIds }.shuffled().toMutableList()
            if (wrongList.isEmpty()) return null
            if (firstQ != null) {
                wrongList.removeAll { it.id == firstQ.id }
                wrongList.add(0, firstQ)
            }
            wrongList
        }
        else -> {
            val randomList = workingBank.shuffled().take(20).toMutableList()
            if (firstQ != null) {
                randomList.removeAll { it.id == firstQ.id }
                randomList.add(0, firstQ)
            }
            randomList
        }
    }

    if (questions.isEmpty()) return null
    val prefix = if (subjectFilter == "Tümü") "AUZEF" else subjectFilter
    val title = when (strategy) {
        "FIVE_PER_COURSE" -> "$prefix Karma Deneme (${questions.size} Soru)"
        "WRONG_ONLY" -> "$prefix Yanlış Tekrarı (${questions.size} Soru)"
        else -> "$prefix Testi (${questions.size} Soru)"
    }
    return QuizSessionState(title = title, questions = questions, currentIndex = 0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AUZEFAsistanApp(
    themeStyle: AppThemeStyle,
    initialSharedUrl: String?,
    initialQuizId: String?,
    initialQuizStrategy: String?,
    onSelectTheme: (AppThemeStyle) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("AUZEFAsistanPrefs", Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) Toast.makeText(context, "Bildirim izni verildi", Toast.LENGTH_SHORT).show()
    }

    var selectedTab by remember { mutableIntStateOf(if (initialSharedUrl != null) 3 else 0) }
    var categories by remember { mutableStateOf(loadCategories(prefs)) }
    var pinnedTabCategories by remember { mutableStateOf(loadPinnedTabCategories(prefs)) }
    var categoryFilter by remember { mutableStateOf("Tümü") }
    var unitCourseFilter by remember { mutableStateOf("Tümü") }
    var conceptCourseFilter by remember { mutableStateOf("Tümü") }
    var quizSubjectFilter by remember { mutableStateOf("Tümü") }
    var feedCategoryFilter by remember { mutableStateOf("Tümü") }
    var feedSourceFilter by remember { mutableStateOf("Tümü") }
    var feedSearchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("Sabitlenenler") }
    var searchQuery by remember { mutableStateOf("") }

    var sources by remember { mutableStateOf(loadStudySources(prefs)) }
    var studyUnits by remember { mutableStateOf(loadStudyUnits(prefs)) }
    var conceptCards by remember { mutableStateOf(loadConceptCards(prefs)) }
    var flippedCardIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var feedItems by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var readingList by remember { mutableStateOf(loadReadingList(prefs)) }
    var scheduledRules by remember { mutableStateOf(loadScheduledNotificationRules(prefs)) }
    var quizBank by remember { mutableStateOf(loadQuizBank(prefs)) }
    var wrongQuestionIds by remember { mutableStateOf(loadWrongQuestionIds(prefs)) }
    var solvedCount by remember { mutableIntStateOf(prefs.getInt("total_solved_count", 0)) }
    var correctTotalCount by remember { mutableIntStateOf(prefs.getInt("total_correct_count", 0)) }
    var activeQuizSession by remember {
        mutableStateOf(
            if (!initialQuizId.isNullOrBlank()) {
                buildQuizSession(
                    loadQuizBank(prefs),
                    loadWrongQuestionIds(prefs),
                    initialQuizStrategy ?: "FIVE_PER_COURSE",
                    "Tümü",
                    initialQuizId
                )
            } else {
                null
            }
        )
    }
    var isLoadingFeed by remember { mutableStateOf(false) }

    var autoFeedNotifEnabled by remember { mutableStateOf(prefs.getBoolean("feed_notifications_enabled", false)) }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showAddUnitDialog by remember { mutableStateOf(false) }
    var showAddConceptDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var releaseInfo by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var editingItem by remember { mutableStateOf<StudySourceItem?>(null) }

    var summarizingItem by remember { mutableStateOf<FeedItem?>(null) }
    var summaryResult by remember { mutableStateOf("") }
    var isSummarizing by remember { mutableStateOf(false) }

    var aiPrompt by remember { mutableStateOf("") }
    var aiCategory by remember { mutableStateOf(categories.firstOrNull() ?: "Sömürgecilik Tarihi") }
    var isSearchingAi by remember { mutableStateOf(false) }
    var aiSuggestions by remember { mutableStateOf<List<StudySourceItem>>(emptyList()) }

    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf(categories.firstOrNull() ?: "AUZEF Portal") }
    var newUrl by remember { mutableStateOf(initialSharedUrl ?: "") }
    var newRssUrl by remember { mutableStateOf("") }
    var newNote by remember { mutableStateOf("") }

    fun updateQuizBank(next: List<QuizQuestionItem>) { quizBank = next; saveQuizBank(prefs, next) }
    fun updateStudyUnits(next: List<StudyUnitItem>) { studyUnits = next; saveStudyUnits(prefs, next) }
    fun updateConceptCards(next: List<ConceptCardItem>) { conceptCards = next; saveConceptCards(prefs, next) }
    fun markQuestionResult(questionId: String, isCorrect: Boolean) {
        val nextWrong = if (isCorrect) wrongQuestionIds - questionId else wrongQuestionIds + questionId
        wrongQuestionIds = nextWrong
        saveWrongQuestionIds(prefs, nextWrong)
        solvedCount += 1
        if (isCorrect) correctTotalCount += 1
        prefs.edit().putInt("total_solved_count", solvedCount).putInt("total_correct_count", correctTotalCount).apply()
    }

    val universalJsonPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val raw = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                    } catch (_: Exception) { "" }
                }
                val importedQuestions = parseQuizBankJson(raw)
                val importedUnits = parseStudyUnitsJson(raw)
                val importedConcepts = parseConceptCardsJson(raw)
                when {
                    importedQuestions.isNotEmpty() -> {
                        val existingIds = quizBank.map { it.id }.toSet()
                        val uniqueNew = importedQuestions.filterNot { it.id in existingIds }
                        val merged = if (uniqueNew.isNotEmpty()) uniqueNew + quizBank else importedQuestions
                        updateQuizBank(merged)
                        Toast.makeText(context, "${importedQuestions.size} soru yüklendi (Toplam: ${merged.size})", Toast.LENGTH_LONG).show()
                    }
                    importedUnits.isNotEmpty() -> {
                        val existingIds = studyUnits.map { it.id }.toSet()
                        val uniqueNew = importedUnits.filterNot { it.id in existingIds }
                        val merged = if (uniqueNew.isNotEmpty()) uniqueNew + studyUnits else importedUnits
                        updateStudyUnits(merged)
                        Toast.makeText(context, "${importedUnits.size} ünite yüklendi (Toplam: ${merged.size})", Toast.LENGTH_LONG).show()
                    }
                    importedConcepts.isNotEmpty() -> {
                        val existingIds = conceptCards.map { it.id }.toSet()
                        val uniqueNew = importedConcepts.filterNot { it.id in existingIds }
                        val merged = if (uniqueNew.isNotEmpty()) uniqueNew + conceptCards else importedConcepts
                        updateConceptCards(merged)
                        Toast.makeText(context, "${importedConcepts.size} kavram kartı yüklendi (Toplam: ${merged.size})", Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        Toast.makeText(context, "Dosyada geçerli soru, ünite veya kavram JSON bulunamadı", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    fun refreshFeed(targetSources: List<StudySourceItem> = sources) {
        if (isLoadingFeed) return
        isLoadingFeed = true
        coroutineScope.launch {
            val fetched = fetchAllFeedItems(targetSources)
            if (fetched.isNotEmpty()) feedItems = fetched
            isLoadingFeed = false
        }
    }

    LaunchedEffect(Unit) {
        refreshFeed(sources)
        releaseInfo = checkLatestGithubRelease(GITHUB_REPO, CURRENT_APP_VERSION)
    }

    fun updateSources(next: List<StudySourceItem>) { sources = next; saveStudySources(prefs, next) }
    fun deleteSourceItem(target: StudySourceItem) {
        val deletedIds = (prefs.getStringSet("deleted_source_ids", emptySet()) ?: emptySet()) + target.id
        prefs.edit().putStringSet("deleted_source_ids", deletedIds).apply()
        updateSources(sources.filterNot { it.id == target.id })
        Toast.makeText(context, "${target.title} silindi", Toast.LENGTH_SHORT).show()
    }
    fun restoreDefaultSources() {
        prefs.edit().remove("deleted_source_ids").apply()
        val restored = mergeWithDefaults(sources, emptySet())
        updateSources(restored)
        refreshFeed(restored)
        Toast.makeText(context, "Varsayılan AUZEF kaynakları geri yüklendi", Toast.LENGTH_SHORT).show()
    }
    fun updateReadingList(next: List<FeedItem>) { readingList = next; saveReadingList(prefs, next) }
    fun updateScheduledRules(next: List<ScheduledNotificationRule>) {
        val oldById = scheduledRules.associateBy { it.id }
        val nextIds = next.map { it.id }.toSet()
        scheduledRules.filterNot { it.id in nextIds }.forEach { removed ->
            cancelNotificationRuleSlots(context, removed.copy(enabled = false))
        }
        next.forEach { updated ->
            oldById[updated.id]?.times?.filterNot { it in updated.times }?.forEach { droppedTime ->
                scheduleSingleTimeSlot(context, updated.copy(enabled = false), droppedTime)
            }
        }
        scheduledRules = next
        saveScheduledNotificationRules(prefs, next)
        rescheduleAllNotificationRules(context, next)
    }
    fun updateCategories(next: List<String>) {
        val cleaned = next.map { it.trim() }.filter { it.isNotBlank() && it != "Tümü" }.distinct()
        val finalCats = if (cleaned.isEmpty()) defaultCategories() else cleaned
        categories = finalCats
        saveCategories(prefs, finalCats)
        if (categoryFilter != "Tümü" && categoryFilter !in finalCats) categoryFilter = "Tümü"
        if (feedCategoryFilter != "Tümü" && feedCategoryFilter !in finalCats) feedCategoryFilter = "Tümü"
        if (newCategory !in finalCats) newCategory = finalCats.first()
        if (aiCategory !in finalCats) aiCategory = finalCats.first()
    }
    fun togglePinnedCategoryTab(cat: String) {
        val updated = if (cat in pinnedTabCategories) pinnedTabCategories.filterNot { it == cat } else (pinnedTabCategories + cat).distinct()
        pinnedTabCategories = updated
        savePinnedTabCategories(prefs, updated)
        if (categoryFilter == cat && cat !in updated) categoryFilter = "Tümü"
        if (feedCategoryFilter == cat && cat !in updated) feedCategoryFilter = "Tümü"
    }
    fun incrementOpenCount(id: String) {
        updateSources(sources.map { if (it.id == id) it.copy(openCount = it.openCount + 1) else it })
    }
    fun openUrl(rawUrl: String) {
        try {
            val normalized = normalizeUrl(rawUrl)
            CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, Uri.parse(normalized))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalizeUrl(rawUrl))))
            } catch (_: Exception) {
                Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
            }
        }
    }
    fun copyToClipboard(txt: String, label: String = "Kopyalandı") {
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("AUZEF Asistan", txt))
            Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
        }
    }
    fun shareText(txt: String, title: String = "Paylaş") {
        try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, txt)
            }
            context.startActivity(Intent.createChooser(send, title))
        } catch (_: Exception) {
        }
    }
    fun triggerUpdateCheck() {
        showUpdateDialog = true
        isCheckingUpdate = true
        coroutineScope.launch {
            releaseInfo = checkLatestGithubRelease(GITHUB_REPO, CURRENT_APP_VERSION)
            isCheckingUpdate = false
        }
    }
    fun requestSummary(item: FeedItem) {
        if (apiKey.isBlank()) {
            Toast.makeText(context, "Özet için ayarlardan Gemini API anahtarı girin", Toast.LENGTH_SHORT).show()
            showSettings = true
            return
        }
        summarizingItem = item
        summaryResult = ""
        isSummarizing = true
        coroutineScope.launch {
            summaryResult = summarizeStudyItemWithGemini(apiKey, item)
            isSummarizing = false
        }
    }

    val latestBySource = remember(feedItems) { feedItems.groupBy { it.sourceId }.mapValues { it.value.firstOrNull() } }
    val topUsedCategories = remember(sources, categories) {
        val usageMap = sources.groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.openCount } }
        categories.sortedByDescending { usageMap[it] ?: 0 }
    }
    val quickCategoryTabs = remember(pinnedTabCategories, categories) { pinnedTabCategories.filter { it in categories } }
    val updateAvailable = releaseInfo?.hasUpdate == true
    val totalDailyNotifs = scheduledRules.filter { it.enabled }.sumOf { it.times.size }
    val completedUnitsCount = studyUnits.count { it.isCompleted }
    val unitCourses = remember(studyUnits) { listOf("Tümü") + studyUnits.map { it.courseName }.distinct() }
    val conceptCourses = remember(conceptCards) { listOf("Tümü") + conceptCards.map { it.courseName }.distinct() }
    val quizSubjects = remember(quizBank) { listOf("Tümü") + quizBank.map { it.subject.substringBefore(" (Ünite").trim() }.distinct() }

    Scaffold(
        containerColor = themeStyle.bg,
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "AUZEF Asistan v$CURRENT_APP_VERSION",
                            color = themeStyle.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${completedUnitsCount}/${studyUnits.size} Ünite • ${quizBank.size} Soru • $totalDailyNotifs Alarm",
                            color = themeStyle.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val built = buildQuizSession(quizBank, wrongQuestionIds, "FIVE_PER_COURSE", quizSubjectFilter)
                        if (built != null) activeQuizSession = built
                        else Toast.makeText(context, "Soru havuzu boş", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Quiz, contentDescription = "Test Başlat", tint = themeStyle.primary)
                    }
                    IconButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showScheduleDialog = true
                    }) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = "Çoklu Saatli Bildirim",
                            tint = if (totalDailyNotifs > 0) Color(0xFFF59E0B) else themeStyle.textSecondary
                        )
                    }
                    Box {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Menü",
                                tint = if (updateAvailable) Color(0xFF16A34A) else themeStyle.primary
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            modifier = Modifier.background(themeStyle.card)
                        ) {
                            DropdownMenuItem(
                                text = { Text("JSON Yükle (Soru / Ünite / Kavram)", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.FolderOpen, null, tint = themeStyle.secondary) },
                                onClick = {
                                    showOverflowMenu = false
                                    universalJsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (updateAvailable) "Güncelleme Mevcut!" else "Güncelleme Kontrolü",
                                        color = if (updateAvailable) Color(0xFF16A34A) else themeStyle.textPrimary,
                                        fontSize = 13.sp
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.SystemUpdate, null, tint = if (updateAvailable) Color(0xFF16A34A) else themeStyle.primary) },
                                onClick = {
                                    showOverflowMenu = false
                                    triggerUpdateCheck()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Arayüz Teması", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Palette, null, tint = Color(0xFFEC4899)) },
                                onClick = {
                                    showOverflowMenu = false
                                    showThemeDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ders Kategorileri", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Category, null, tint = Color(0xFF8B5CF6)) },
                                onClick = {
                                    showOverflowMenu = false
                                    showCategoryDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("JSON Yedekle", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Backup, null, tint = Color(0xFF16A34A)) },
                                onClick = {
                                    showOverflowMenu = false
                                    showBackupDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ayarlar", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Settings, null, tint = themeStyle.primary) },
                                onClick = {
                                    showOverflowMenu = false
                                    showSettings = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = themeStyle.bar)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = themeStyle.bar) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Explore, null) },
                    label = { Text("Dersler", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.MenuBook, null) },
                    label = { Text("Üniteler", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Quiz, null) },
                    label = { Text("Sınav/Kart", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = {
                        selectedTab = 3
                        if (feedItems.isEmpty()) refreshFeed(sources)
                    },
                    icon = { Icon(Icons.Default.RssFeed, null) },
                    label = { Text("Akış/Not", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.AutoAwesome, null) },
                    label = { Text("AI Bul", fontSize = 10.sp) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp)
        ) {
            when (selectedTab) {
                0 -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("AUZEF, DergiPark, TTK, Devlet Arşivleri veya kaynak ara...", color = themeStyle.textSecondary, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = themeStyle.textSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    CategoryDropdownBar(
                        selectedCategory = categoryFilter,
                        allCategories = topUsedCategories,
                        pinnedTabCategories = quickCategoryTabs,
                        themeStyle = themeStyle,
                        onSelectCategory = { categoryFilter = it },
                        onTogglePinTab = { togglePinnedCategoryTab(it) }
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sabitlenenler", "En Sık Açılan", "A-Z").forEach { mode ->
                            FilterChip(
                                selected = sortMode == mode,
                                onClick = { sortMode = mode },
                                label = { Text(mode, fontSize = 11.sp) }
                            )
                        }
                    }

                    val filtered = remember(sources, categoryFilter, searchQuery, sortMode) {
                        val base = sources.filter { item ->
                            val catOk = categoryFilter == "Tümü" || item.category == categoryFilter
                            val qOk = searchQuery.isBlank() ||
                                item.title.contains(searchQuery, true) ||
                                item.category.contains(searchQuery, true) ||
                                item.note.contains(searchQuery, true) ||
                                item.url.contains(searchQuery, true)
                            catOk && qOk
                        }
                        when (sortMode) {
                            "Sabitlenenler" -> base.sortedByDescending { it.isPinned }
                            "En Sık Açılan" -> base.sortedByDescending { it.openCount }
                            "A-Z" -> base.sortedBy { it.title.lowercase() }
                            else -> base
                        }
                    }

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered, key = { it.id }) { item ->
                            StudySourceCard(
                                item = item,
                                latestFeed = latestBySource[item.id],
                                themeStyle = themeStyle,
                                onOpen = {
                                    incrementOpenCount(item.id)
                                    openUrl(item.url)
                                },
                                onOpenFeedLink = { url ->
                                    incrementOpenCount(item.id)
                                    openUrl(url)
                                },
                                onShowFeed = {
                                    feedSourceFilter = item.title
                                    feedCategoryFilter = "Tümü"
                                    selectedTab = 3
                                },
                                onTogglePin = {
                                    updateSources(sources.map { if (it.id == item.id) it.copy(isPinned = !it.isPinned) else it })
                                },
                                onToggleFavorite = {
                                    updateSources(sources.map { if (it.id == item.id) it.copy(isFavorite = !it.isFavorite) else it })
                                },
                                onEdit = { editingItem = item },
                                onCopy = { copyToClipboard(item.url) },
                                onDelete = { deleteSourceItem(item) }
                            )
                        }
                    }
                }

                1 -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = themeStyle.card,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Ünite Takip & Çalışma Akışı", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("Tamamlanan: $completedUnitsCount / ${studyUnits.size} Ünite", color = themeStyle.textSecondary, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { showAddUnitDialog = true },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ünite Ekle", fontSize = 11.sp)
                                }
                            }
                            val progress = if (studyUnits.isEmpty()) 0f else completedUnitsCount.toFloat() / studyUnits.size.toFloat()
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                            OutlinedButton(
                                onClick = { universalJsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("JSON Dosyasından Toplu Ünite Yükle", fontSize = 11.sp)
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(unitCourses) { course ->
                            FilterChip(
                                selected = unitCourseFilter == course,
                                onClick = { unitCourseFilter = course },
                                label = { Text(course, fontSize = 11.sp) }
                            )
                        }
                    }

                    val visibleUnits = remember(studyUnits, unitCourseFilter) {
                        studyUnits.filter { unitCourseFilter == "Tümü" || it.courseName == unitCourseFilter }
                            .sortedWith(compareBy({ it.courseName }, { it.unitNumber }))
                    }

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(visibleUnits, key = { it.id }) { unit ->
                            Surface(
                                color = if (unit.isCompleted) themeStyle.altCard else themeStyle.card,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (unit.isCompleted) themeStyle.secondary else themeStyle.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        updateStudyUnits(studyUnits.map { if (it.id == unit.id) it.copy(isCompleted = !it.isCompleted) else it })
                                    }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (unit.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Durum",
                                        tint = if (unit.isCompleted) themeStyle.secondary else themeStyle.textSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${unit.courseName} • Ünite ${unit.unitNumber}", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(unit.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        if (unit.summary.isNotBlank()) {
                                            Text(unit.summary, color = themeStyle.textSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    if (unit.url.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { openUrl(unit.url) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("Aç", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = themeStyle.card,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AUZEF Sınav Simülasyonu & İlerleme", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            val accuracyPct = if (solvedCount == 0) 0 else (correctTotalCount * 100) / solvedCount
                            Text("Soru Havuzu: ${quizBank.size} • Yanlış: ${wrongQuestionIds.size} • Başarı: %$accuracyPct ($correctTotalCount/$solvedCount)", color = themeStyle.textSecondary, fontSize = 11.sp)

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(quizSubjects) { subj ->
                                    FilterChip(
                                        selected = quizSubjectFilter == subj,
                                        onClick = { quizSubjectFilter = subj },
                                        label = { Text(subj, fontSize = 10.sp) }
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val built = buildQuizSession(quizBank, wrongQuestionIds, "FIVE_PER_COURSE", quizSubjectFilter)
                                    if (built != null) activeQuizSession = built
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Quiz, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Deneme Testi Başlat ($quizSubjectFilter)")
                            }

                            OutlinedButton(
                                onClick = {
                                    val built = buildQuizSession(quizBank, wrongQuestionIds, "WRONG_ONLY", quizSubjectFilter)
                                    if (built != null) activeQuizSession = built
                                    else Toast.makeText(context, "Seçili derste yanlış soru yok", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Yanlış Soruları Tekrar Çöz (${wrongQuestionIds.size})")
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { universalJsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("JSON Yükle", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = { showScheduleDialog = true },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.AccessTime, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Alarm ($totalDailyNotifs/gün)", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Surface(
                        color = themeStyle.card,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Style, null, tint = themeStyle.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kavram & Kronoloji Kartları (${conceptCards.size})", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TextButton(onClick = { showAddConceptDialog = true }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                                    Text("+ Kart Ekle", fontSize = 11.sp)
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(conceptCourses) { cCourse ->
                                    FilterChip(
                                        selected = conceptCourseFilter == cCourse,
                                        onClick = { conceptCourseFilter = cCourse },
                                        label = { Text(cCourse, fontSize = 10.sp) }
                                    )
                                }
                            }
                            val visibleConcepts = remember(conceptCards, conceptCourseFilter) {
                                conceptCards.filter { conceptCourseFilter == "Tümü" || it.courseName == conceptCourseFilter }
                            }
                            visibleConcepts.forEach { card ->
                                val isFlipped = card.id in flippedCardIds
                                Surface(
                                    color = if (card.isFlaggedForReview) Color(0xFFF59E0B).copy(alpha = 0.14f) else themeStyle.altCard,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, if (card.isFlaggedForReview) Color(0xFFF59E0B) else themeStyle.border, RoundedCornerShape(12.dp))
                                        .clickable {
                                            flippedCardIds = if (isFlipped) flippedCardIds - card.id else flippedCardIds + card.id
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.HistoryEdu, null, tint = themeStyle.primary, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("${card.courseName} • ${card.dateOrTag}", color = themeStyle.primary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            IconButton(
                                                onClick = {
                                                    updateConceptCards(conceptCards.map { if (it.id == card.id) it.copy(isFlaggedForReview = !it.isFlaggedForReview) else it })
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    if (card.isFlaggedForReview) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    "Tekrar",
                                                    tint = if (card.isFlaggedForReview) Color(0xFFF59E0B) else themeStyle.textSecondary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        Text(card.term, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (isFlipped) card.definition else "Açıklamayı görmek için dokunun...",
                                            color = if (isFlipped) themeStyle.textPrimary else themeStyle.textSecondary,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("AUZEF Akış, RSS & Ders Notları", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${feedItems.size} başlık • ${readingList.size} kayıtlı not", color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { refreshFeed(sources) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Yenile", fontSize = 11.sp)
                        }
                    }

                    if (isLoadingFeed) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                    if (readingList.isNotEmpty()) {
                        Text("Sonra Oku / Kayıtlı Başlıklar (${readingList.size})", color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        readingList.forEach { saved ->
                            Surface(
                                color = themeStyle.altCard,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(12.dp)).clickable { openUrl(saved.link) }
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${saved.sourceTitle} • ${saved.category}", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(saved.title, color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { updateReadingList(readingList.filterNot { it.link == saved.link }) }) {
                                        Icon(Icons.Default.Delete, "Sil", tint = themeStyle.textSecondary)
                                    }
                                }
                            }
                        }
                    }

                    val visibleFeed = remember(feedItems, feedCategoryFilter, feedSourceFilter, feedSearchQuery) {
                        feedItems.filter { h ->
                            val catOk = feedCategoryFilter == "Tümü" || h.category == feedCategoryFilter
                            val srcOk = feedSourceFilter == "Tümü" || h.sourceTitle == feedSourceFilter
                            val qOk = feedSearchQuery.isBlank() || h.title.contains(feedSearchQuery, true)
                            catOk && srcOk && qOk
                        }.take(15)
                    }

                    visibleFeed.forEach { h ->
                        val isSaved = readingList.any { it.link == h.link }
                        Surface(
                            color = themeStyle.card,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(12.dp)).clickable { openUrl(h.link) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${h.sourceTitle} • ${h.category}", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(h.title, color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            if (isSaved) updateReadingList(readingList.filterNot { it.link == h.link })
                                            else updateReadingList(listOf(h) + readingList)
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(if (isSaved) "Listede" else "Kaydet", fontSize = 10.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { requestSummary(h) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Özetle", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = themeStyle.card,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Yeni AUZEF / Ders Kaynağı Ekle", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Kaynak Adı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newUrl, onValueChange = { newUrl = it }, label = { Text("Bağlantı (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newRssUrl, onValueChange = { newRssUrl = it }, label = { Text("RSS Feed Adresi (İsteğe Bağlı)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newNote, onValueChange = { newNote = it }, label = { Text("Not") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    val cleanUrl = normalizeUrl(newUrl.trim())
                                    if (cleanUrl.length >= 8) {
                                        val item = StudySourceItem(
                                            id = "custom_${System.currentTimeMillis()}",
                                            title = newTitle.trim().ifBlank { Uri.parse(cleanUrl).host ?: "Yeni Kaynak" },
                                            category = newCategory,
                                            url = cleanUrl,
                                            note = newNote.trim().ifBlank { "$newCategory notu" },
                                            isFavorite = true,
                                            isPinned = true,
                                            rssUrl = if (newRssUrl.isBlank()) "" else normalizeUrl(newRssUrl.trim())
                                        )
                                        updateSources(listOf(item) + sources)
                                        newTitle = ""
                                        newUrl = ""
                                        newRssUrl = ""
                                        newNote = ""
                                        Toast.makeText(context, "Kaynak eklendi", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Kaydet ve Sabitle")
                            }
                        }
                    }

                    Text(COPYRIGHT_TEXT, color = themeStyle.textSecondary, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }

                else -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = themeStyle.card,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Gemini ile AUZEF & Tarih Kaynağı Bul", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { cat ->
                                    FilterChip(selected = aiCategory == cat, onClick = { aiCategory = cat }, label = { Text(cat, fontSize = 11.sp) })
                                }
                            }
                            OutlinedTextField(
                                value = aiPrompt,
                                onValueChange = { aiPrompt = it },
                                placeholder = { Text("Örn: Sömürgecilik Tarihi veya Osmanlı diplomasi kaynakları", color = themeStyle.textSecondary, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (apiKey.isBlank()) {
                                        Toast.makeText(context, "Önce ayarlardan Gemini API anahtarı girin", Toast.LENGTH_SHORT).show()
                                        showSettings = true
                                        return@Button
                                    }
                                    if (aiPrompt.isBlank()) return@Button
                                    isSearchingAi = true
                                    coroutineScope.launch {
                                        aiSuggestions = fetchAiStudySuggestions(apiKey, aiPrompt.trim(), aiCategory)
                                        isSearchingAi = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Kaynak Öner ($aiCategory)")
                            }
                        }
                    }
                    if (isSearchingAi) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    aiSuggestions.forEach { sug ->
                        Surface(
                            color = themeStyle.altCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.primary, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(sug.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(sug.url, color = themeStyle.primary, fontSize = 11.sp)
                                Text(sug.note, color = themeStyle.textSecondary, fontSize = 11.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val saved = sug.copy(id = "ai_${System.currentTimeMillis()}", isFavorite = true, isPinned = true)
                                            updateSources(listOf(saved) + sources)
                                            Toast.makeText(context, "Derslere eklendi", Toast.LENGTH_SHORT).show()
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Derslere Ekle", fontSize = 11.sp)
                                    }
                                    OutlinedButton(onClick = { openUrl(sug.url) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Aç", fontSize = 11.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddUnitDialog) {
        var uCourse by remember { mutableStateOf("Sömürgecilik Tarihi") }
        var uNum by remember { mutableStateOf("1") }
        var uTitle by remember { mutableStateOf("") }
        var uSummary by remember { mutableStateOf("") }
        var uUrl by remember { mutableStateOf("https://auzef.istanbul.edu.tr/") }
        AlertDialog(
            onDismissRequest = { showAddUnitDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Yeni Ders Ünitesi Ekle", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = uCourse, onValueChange = { uCourse = it }, label = { Text("Ders Adı") }, singleLine = true)
                    OutlinedTextField(value = uNum, onValueChange = { uNum = it }, label = { Text("Ünite No (1-14)") }, singleLine = true)
                    OutlinedTextField(value = uTitle, onValueChange = { uTitle = it }, label = { Text("Ünite Başlığı") }, singleLine = true)
                    OutlinedTextField(value = uSummary, onValueChange = { uSummary = it }, label = { Text("Kısa Konu Özeti") }, maxLines = 3)
                    OutlinedTextField(value = uUrl, onValueChange = { uUrl = it }, label = { Text("ALMS / PDF Bağlantısı") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (uTitle.isNotBlank()) {
                        val added = StudyUnitItem(
                            id = "unit_${System.currentTimeMillis()}",
                            courseName = uCourse.trim().ifBlank { "AUZEF" },
                            unitNumber = uNum.trim().toIntOrNull() ?: 1,
                            title = uTitle.trim(),
                            summary = uSummary.trim(),
                            url = normalizeUrl(uUrl.trim()),
                            isCompleted = false
                        )
                        updateStudyUnits(studyUnits + added)
                        showAddUnitDialog = false
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { showAddUnitDialog = false }) { Text("İptal") } }
        )
    }

    if (showAddConceptDialog) {
        var cCourse by remember { mutableStateOf("Sömürgecilik Tarihi") }
        var cTerm by remember { mutableStateOf("") }
        var cTag by remember { mutableStateOf("1494") }
        var cDef by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddConceptDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Kavram / Kronoloji Kartı Ekle", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cCourse, onValueChange = { cCourse = it }, label = { Text("Ders Adı") }, singleLine = true)
                    OutlinedTextField(value = cTerm, onValueChange = { cTerm = it }, label = { Text("Kavram veya Olay") }, singleLine = true)
                    OutlinedTextField(value = cTag, onValueChange = { cTag = it }, label = { Text("Tarih / Dönem Etiketi") }, singleLine = true)
                    OutlinedTextField(value = cDef, onValueChange = { cDef = it }, label = { Text("Açıklama") }, maxLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (cTerm.isNotBlank() && cDef.isNotBlank()) {
                        val added = ConceptCardItem(
                            id = "concept_${System.currentTimeMillis()}",
                            courseName = cCourse.trim().ifBlank { "AUZEF" },
                            term = cTerm.trim(),
                            dateOrTag = cTag.trim(),
                            definition = cDef.trim(),
                            isFlaggedForReview = true
                        )
                        updateConceptCards(listOf(added) + conceptCards)
                        showAddConceptDialog = false
                    }
                }) { Text("Ekle") }
            },
            dismissButton = { TextButton(onClick = { showAddConceptDialog = false }) { Text("İptal") } }
        )
    }

    activeQuizSession?.let { session ->
        if (session.isFinished) {
            val total = session.questions.size.coerceAtLeast(1)
            val score = (session.correctCount * 100) / total
            AlertDialog(
                onDismissRequest = { activeQuizSession = null },
                containerColor = themeStyle.card,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Test Sonuç Karnesi", color = themeStyle.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Puan: $score / 100", color = themeStyle.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Doğru: ${session.correctCount} • Yanlış: ${session.wrongCount} • Toplam: $total", color = themeStyle.textPrimary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    Button(onClick = { activeQuizSession = null }) { Text("Tamam") }
                }
            )
        } else {
            val q = session.questions[session.currentIndex]
            var selectedOption by remember(session.currentIndex, q.id) { mutableIntStateOf(-1) }
            val letters = listOf("A", "B", "C", "D", "E")
            val isLast = session.currentIndex >= session.questions.lastIndex

            AlertDialog(
                onDismissRequest = { activeQuizSession = null },
                containerColor = themeStyle.card,
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Soru ${session.currentIndex + 1}/${session.questions.size} • D:${session.correctCount} Y:${session.wrongCount}", color = themeStyle.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(q.subject, color = themeStyle.textSecondary, fontSize = 11.sp)
                    }
                },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(q.question, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        q.options.forEachIndexed { idx, optText ->
                            val isPicked = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            val bgTint = when {
                                selectedOption == -1 -> themeStyle.altCard
                                isCorrect -> Color(0xFF16A34A).copy(alpha = 0.2f)
                                isPicked && !isCorrect -> Color(0xFFEF4444).copy(alpha = 0.2f)
                                else -> themeStyle.altCard
                            }
                            Surface(
                                color = bgTint,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(10.dp)).clickable {
                                    if (selectedOption == -1) {
                                        selectedOption = idx
                                        val ok = idx == q.correctIndex
                                        markQuestionResult(q.id, ok)
                                        activeQuizSession = session.copy(
                                            correctCount = session.correctCount + if (ok) 1 else 0,
                                            wrongCount = session.wrongCount + if (!ok) 1 else 0,
                                            wrongQuestionsInSession = if (!ok && session.wrongQuestionsInSession.none { it.id == q.id }) session.wrongQuestionsInSession + q else session.wrongQuestionsInSession
                                        )
                                    }
                                }
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${letters.getOrElse(idx) { "${idx + 1}" }})", color = themeStyle.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(optText, color = themeStyle.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    if (selectedOption != -1 && isCorrect) {
                                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        if (selectedOption != -1 && q.explanation.isNotBlank()) {
                            Text(q.explanation, color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (isLast) activeQuizSession = session.copy(isFinished = true)
                        else activeQuizSession = session.copy(currentIndex = session.currentIndex + 1)
                    }) { Text(if (isLast) "Testi Bitir" else "Sonraki Soru") }
                }
            )
        }
    }

    if (showScheduleDialog) {
        var newRuleLabel by remember { mutableStateOf("AUZEF Günlük Tekrar") }
        var timeSlots by remember { mutableStateOf(listOf("10:00", "14:00", "18:00", "21:30")) }
        var selectedDays by remember { mutableStateOf<List<Int>>(emptyList()) }
        var ruleMode by remember { mutableStateOf("QUIZ") }
        var quizStrategy by remember { mutableStateOf("FIVE_PER_COURSE") }
        var selectedCat by remember { mutableStateOf("Tümü") }
        var customMsg by remember { mutableStateOf("") }
        val exactAlarmAllowed = canUseExactAlarms(context)

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Çoklu Saatli Bildirim Programla", color = themeStyle.textPrimary, fontSize = 15.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!exactAlarmAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Surface(
                            color = Color(0xFFF59E0B).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Tam saatli alarm izni kapalı; Android saatleri birleştirebilir.", color = themeStyle.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedButton(onClick = { openExactAlarmSettings(context) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("Tam Saatli Alarm İzni Ver", fontSize = 10.sp) }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = ruleMode == "QUIZ", onClick = { ruleMode = "QUIZ" }, label = { Text("Test Sorusu", fontSize = 11.sp) })
                        FilterChip(selected = ruleMode == "CONCEPT", onClick = { ruleMode = "CONCEPT" }, label = { Text("Kavram Kartı", fontSize = 11.sp) })
                        FilterChip(selected = ruleMode == "NOTE", onClick = { ruleMode = "NOTE" }, label = { Text("Özel Not", fontSize = 11.sp) })
                    }
                    OutlinedTextField(value = newRuleLabel, onValueChange = { newRuleLabel = it }, label = { Text("Başlık") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Saatler (${timeSlots.size}x/gün): ${timeSlots.joinToString(", ")}", color = themeStyle.textPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(context, { _, h, m ->
                                    val formatted = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                                    if (formatted !in timeSlots) timeSlots = (timeSlots + formatted).sorted()
                                }, 12, 0, true).show()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) { Text("Saat Ekle", fontSize = 10.sp) }
                    }
                    if (ruleMode == "NOTE") {
                        OutlinedTextField(value = customMsg, onValueChange = { customMsg = it }, label = { Text("Hatırlatma Metni") }, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            val rule = ScheduledNotificationRule(
                                id = "rule_${System.currentTimeMillis()}",
                                label = newRuleLabel.trim().ifBlank { "AUZEF Asistan" },
                                times = timeSlots.ifEmpty { listOf("10:00") },
                                daysOfWeek = selectedDays,
                                mode = ruleMode,
                                quizStrategy = quizStrategy,
                                categoryFilter = selectedCat,
                                customMessage = customMsg.trim(),
                                enabled = true
                            )
                            updateScheduledRules(listOf(rule) + scheduledRules)
                            Toast.makeText(context, "Günde ${rule.times.size} saat için kaydedildi", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Çoklu Saatli Alarmı Kaydet (${timeSlots.size} Saat)")
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            val previewRule = ScheduledNotificationRule(
                                id = "preview_rule",
                                label = newRuleLabel.trim().ifBlank { "AUZEF Asistan" },
                                times = timeSlots.ifEmpty { listOf("10:00") },
                                daysOfWeek = selectedDays,
                                mode = ruleMode,
                                quizStrategy = quizStrategy,
                                categoryFilter = selectedCat,
                                customMessage = customMsg.trim(),
                                enabled = true
                            )
                            coroutineScope.launch {
                                withContext(Dispatchers.IO) {
                                    dispatchScheduledRuleNow(context, prefs, previewRule, timeSlots.firstOrNull() ?: "Test")
                                }
                                Toast.makeText(context, "Test bildirimi gönderildi", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Send, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Şimdi Test Bildirimi Gönder", fontSize = 11.sp)
                    }
                    scheduledRules.forEach { r ->
                        Surface(
                            color = themeStyle.altCard,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(10.dp))
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${r.label} (${r.times.size}x/gün)", color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Saatler: ${r.times.joinToString(", ")}", color = themeStyle.primary, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = r.enabled,
                                    onCheckedChange = { checked ->
                                        updateScheduledRules(scheduledRules.map { if (it.id == r.id) it.copy(enabled = checked) else it })
                                    }
                                )
                                IconButton(
                                    onClick = {
                                        cancelNotificationRuleSlots(context, r)
                                        updateScheduledRules(scheduledRules.filterNot { it.id == r.id })
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Delete, "Sil", tint = themeStyle.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showScheduleDialog = false }) { Text("Tamam") } }
        )
    }

    if (showSettings) {
        var tempKey by remember { mutableStateOf(apiKey) }
        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = themeStyle.card,
            title = { Text("Ayarlar", color = themeStyle.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { restoreDefaultSources(); showSettings = false }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Varsayılan Kaynakları Geri Yükle")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Otomatik Akış Bildirimi", color = themeStyle.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = autoFeedNotifEnabled,
                            onCheckedChange = { enabled ->
                                autoFeedNotifEnabled = enabled
                                prefs.edit().putBoolean("feed_notifications_enabled", enabled).apply()
                            }
                        )
                    }
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text("Gemini API Anahtarı") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim()
                    prefs.edit().putString("gemini_api_key", apiKey).apply()
                    showSettings = false
                }) { Text("Kaydet") }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Tema Seçin", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeStyle.values().forEach { style ->
                        val selected = style == themeStyle
                        Surface(
                            color = style.bg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) style.primary else style.border,
                                RoundedCornerShape(12.dp)
                            ).clickable {
                                onSelectTheme(style)
                                showThemeDialog = false
                            }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(style.primary))
                                Spacer(Modifier.width(10.dp))
                                Text(style.label, color = style.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemeDialog = false }) { Text("Kapat") } }
        )
    }

    summarizingItem?.let { target ->
        AlertDialog(
            onDismissRequest = { summarizingItem = null },
            containerColor = themeStyle.card,
            title = { Text("Gemini Özet", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, color = themeStyle.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (isSummarizing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    else Text(summaryResult, color = themeStyle.textPrimary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val u = target.link
                    summarizingItem = null
                    openUrl(u)
                }) { Text("Kaynağı Aç") }
            },
            dismissButton = { TextButton(onClick = { summarizingItem = null }) { Text("Kapat") } }
        )
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Güncelleme Kontrolü", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mevcut Sürüm: v$CURRENT_APP_VERSION", color = themeStyle.textSecondary, fontSize = 12.sp)
                    if (isCheckingUpdate) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    else releaseInfo?.let { info ->
                        Text(
                            if (info.hasUpdate) "Yeni Sürüm: ${info.releaseTitle}" else "Güncel sürüm kurulu (v${info.latestVersion}).",
                            color = themeStyle.textPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            },
            confirmButton = {
                releaseInfo?.let { info ->
                    Button(onClick = {
                        showUpdateDialog = false
                        openUrl(info.downloadUrl)
                    }) { Text("Releases Aç") }
                }
            },
            dismissButton = { TextButton(onClick = { showUpdateDialog = false }) { Text("Kapat") } }
        )
    }

    if (showCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Ders Kategorileri", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = newCatName, onValueChange = { newCatName = it }, label = { Text("Yeni Kategori") }, singleLine = true, modifier = Modifier.weight(1f))
                        Button(onClick = {
                            val trimmed = newCatName.trim()
                            if (trimmed.isNotBlank() && trimmed != "Tümü" && categories.none { it.equals(trimmed, true) }) {
                                updateCategories(categories + trimmed)
                                togglePinnedCategoryTab(trimmed)
                                newCatName = ""
                            }
                        }) { Text("Ekle") }
                    }
                    LazyColumn(modifier = Modifier.height(160.dp)) {
                        items(topUsedCategories) { cat ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(cat, color = themeStyle.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { togglePinnedCategoryTab(cat) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.PushPin, null, tint = if (cat in pinnedTabCategories) themeStyle.primary else themeStyle.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCategoryDialog = false }) { Text("Tamam") } }
        )
    }

    if (showBackupDialog) {
        var importJsonText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = themeStyle.card,
            title = { Text("JSON Yedekle & Geri Yükle", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { copyToClipboard(serializeStudySources(sources), "JSON kopyalandı") }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kopyala", fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { shareText(serializeStudySources(sources)) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Share, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Paylaş", fontSize = 11.sp)
                        }
                    }
                    OutlinedTextField(value = importJsonText, onValueChange = { importJsonText = it }, label = { Text("JSON Yapıştır") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = parseStudySourcesJson(importJsonText)
                    if (parsed.isEmpty()) Toast.makeText(context, "Geçerli JSON bulunamadı", Toast.LENGTH_SHORT).show()
                    else {
                        val deletedIds = prefs.getStringSet("deleted_source_ids", emptySet()) ?: emptySet()
                        updateSources(mergeWithDefaults(parsed, deletedIds))
                        showBackupDialog = false
                    }
                }) { Text("İçe Aktar") }
            },
            dismissButton = { TextButton(onClick = { showBackupDialog = false }) { Text("Kapat") } }
        )
    }

    editingItem?.let { current ->
        var editTitle by remember(current.id) { mutableStateOf(current.title) }
        var editUrl by remember(current.id) { mutableStateOf(current.url) }
        var editRssUrl by remember(current.id) { mutableStateOf(current.rssUrl) }
        var editNote by remember(current.id) { mutableStateOf(current.note) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = themeStyle.card,
            title = { Text("Kaynağı Düzenle", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Başlık") }, singleLine = true)
                    OutlinedTextField(value = editUrl, onValueChange = { editUrl = it }, label = { Text("URL") }, singleLine = true)
                    OutlinedTextField(value = editRssUrl, onValueChange = { editRssUrl = it }, label = { Text("RSS URL") }, singleLine = true)
                    OutlinedTextField(value = editNote, onValueChange = { editNote = it }, label = { Text("Not") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanUrl = normalizeUrl(editUrl)
                    val cleanRss = if (editRssUrl.isBlank()) "" else normalizeUrl(editRssUrl)
                    if (cleanUrl.length >= 8 && editTitle.isNotBlank()) {
                        val nextList = sources.map {
                            if (it.id == current.id) it.copy(title = editTitle.trim(), url = cleanUrl, rssUrl = cleanRss, note = editNote.trim()) else it
                        }
                        updateSources(nextList)
                        if (cleanRss.isNotBlank()) refreshFeed(nextList)
                        editingItem = null
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { editingItem = null }) { Text("İptal") } }
        )
    }
}

@Composable
private fun CategoryDropdownBar(
    selectedCategory: String,
    allCategories: List<String>,
    pinnedTabCategories: List<String>,
    themeStyle: AppThemeStyle,
    onSelectCategory: (String) -> Unit,
    onTogglePinTab: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box {
            Surface(
                color = themeStyle.card,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.border(1.dp, themeStyle.primary, RoundedCornerShape(12.dp)).clickable { expanded = true }
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Category, null, tint = themeStyle.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(selectedCategory, color = themeStyle.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, null, tint = themeStyle.primary, modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(themeStyle.card)) {
                DropdownMenuItem(text = { Text("Tümü", color = themeStyle.textPrimary, fontSize = 13.sp) }, onClick = { onSelectCategory("Tümü"); expanded = false })
                allCategories.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(cat, color = themeStyle.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onTogglePinTab(cat) }, modifier = Modifier.size(26.dp)) {
                                    Icon(Icons.Default.PushPin, null, tint = if (cat in pinnedTabCategories) themeStyle.primary else themeStyle.textSecondary, modifier = Modifier.size(15.dp))
                                }
                            }
                        },
                        onClick = { onSelectCategory(cat); expanded = false }
                    )
                }
            }
        }
        LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { FilterChip(selected = selectedCategory == "Tümü", onClick = { onSelectCategory("Tümü") }, label = { Text("Tümü", fontSize = 11.sp) }) }
            items(pinnedTabCategories, key = { it }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, fontSize = 11.sp) },
                    trailingIcon = {
                        Icon(Icons.Default.Close, contentDescription = "Kaldır", modifier = Modifier.size(14.dp).clickable { onTogglePinTab(cat) })
                    }
                )
            }
        }
    }
}

private fun iconForStudyCategory(category: String): ImageVector {
    return when {
        category.contains("AUZEF", true) || category.contains("Tarih", true) -> Icons.Default.School
        else -> Icons.Default.Language
    }
}

@Composable
private fun StudySourceCard(
    item: StudySourceItem,
    latestFeed: FeedItem?,
    themeStyle: AppThemeStyle,
    onOpen: () -> Unit,
    onOpenFeedLink: (String) -> Unit,
    onShowFeed: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = themeStyle.card,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, if (item.isPinned) themeStyle.primary else themeStyle.border, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(themeStyle.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconForStudyCategory(item.category), null, tint = themeStyle.primary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.title, color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (item.openCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Text("• ${item.openCount}x", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text("${item.category} • ${item.note}", color = themeStyle.textSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onTogglePin, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.PushPin, "Sabitle", tint = if (item.isPinned) themeStyle.primary else themeStyle.textSecondary, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Edit, "Düzenle", tint = themeStyle.textSecondary, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.ContentCopy, "Kopyala", tint = themeStyle.textSecondary, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                    Icon(
                        if (item.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        "Favori",
                        tint = if (item.isFavorite) Color(0xFFF59E0B) else themeStyle.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, "Sil", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                }
            }

            if (latestFeed != null) {
                Surface(
                    color = themeStyle.altCard,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenFeedLink(latestFeed.link) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RssFeed, null, tint = themeStyle.primary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(latestFeed.title, color = themeStyle.textPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpen, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("Aç", fontSize = 11.sp)
                }
                if (item.rssUrl.isNotBlank()) {
                    OutlinedButton(onClick = onShowFeed, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                        Icon(Icons.Default.RssFeed, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Akış", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

private fun defaultStudyUnits(): List<StudyUnitItem> = listOf(
    StudyUnitItem("u_som_1", "Sömürgecilik Tarihi", 1, "Coğrafi Keşifler ve İlk Sömürge İmparatorlukları", "Portekiz ve İspanya yayılmacılığı, 1494 Tordesillas Antlaşması", "https://auzef.istanbul.edu.tr/", false),
    StudyUnitItem("u_som_2", "Sömürgecilik Tarihi", 2, "Merkantilizm ve Atlantik Ticareti", "Sömürge şirketleri, ticaret tekelleri ve sömürge ekonomisi", "https://auzef.istanbul.edu.tr/", false),
    StudyUnitItem("u_abd_1", "Abdülaziz Dönemi Osmanlı Tarihi", 1, "Sultan Abdülaziz'in Tahta Çıkışı ve İç Siyaset", "1861 cülusu, Fuad ve Âli Paşa dönemleri, bürokratik merkezileşme", "https://auzef.istanbul.edu.tr/", false),
    StudyUnitItem("u_abd_2", "Abdülaziz Dönemi Osmanlı Tarihi", 2, "1864 Vilayet Nizamnamesi ve Hukuk Reformları", "Taşra idaresinin yeniden düzenlenmesi, Mecelle hazırlıkları ve Şura-yı Devlet", "https://auzef.istanbul.edu.tr/", false)
)

private fun parseStudyUnitsJson(raw: String): List<StudyUnitItem> {
    return try {
        val arr = JSONArray(raw.trim())
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val title = o.optString("title", "").trim()
            val unitNum = o.optInt("unitNumber", o.optInt("unit", 0))
            if (title.isBlank() || unitNum <= 0) null else StudyUnitItem(
                id = o.optString("id", "unit_${System.currentTimeMillis()}_$i"),
                courseName = o.optString("courseName", o.optString("course", "AUZEF")).trim(),
                unitNumber = unitNum,
                title = title,
                summary = o.optString("summary", "").trim(),
                url = normalizeUrl(o.optString("url", "https://auzef.istanbul.edu.tr/")),
                isCompleted = o.optBoolean("isCompleted", false)
            )
        }.filterNotNull()
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadStudyUnits(prefs: SharedPreferences): List<StudyUnitItem> {
    val raw = prefs.getString("study_units_json", null) ?: return defaultStudyUnits()
    val parsed = parseStudyUnitsJson(raw)
    return if (parsed.isEmpty()) defaultStudyUnits() else parsed
}

private fun saveStudyUnits(prefs: SharedPreferences, units: List<StudyUnitItem>) {
    try {
        val arr = JSONArray()
        units.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id)
                put("courseName", it.courseName)
                put("unitNumber", it.unitNumber)
                put("title", it.title)
                put("summary", it.summary)
                put("url", it.url)
                put("isCompleted", it.isCompleted)
            })
        }
        prefs.edit().putString("study_units_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun defaultConceptCards(): List<ConceptCardItem> = listOf(
    ConceptCardItem("c_1", "Sömürgecilik Tarihi", "Tordesillas Antlaşması", "1494", "İspanya ve Portekiz arasında yeni keşfedilen toprakların paylaşım sınırını belirleyen antlaşma.", false),
    ConceptCardItem("c_2", "Abdülaziz Dönemi Osmanlı Tarihi", "Vilayet Nizamnamesi", "1864", "Eyalet sistemi yerine vilayet, liva, kaza ve nahiye teşkilatlanmasını getiren düzenleme.", false),
    ConceptCardItem("c_3", "Osmanlı Tarihi", "Hendesehane", "1734", "Osmanlı Devleti'nde Batı tarzında açılan ilk modern askeri mühendislik ve teknik okul.", false)
)

private fun parseConceptCardsJson(raw: String): List<ConceptCardItem> {
    return try {
        val arr = JSONArray(raw.trim())
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val term = o.optString("term", "").trim()
            val def = o.optString("definition", "").trim()
            if (term.isBlank() || def.isBlank()) null else ConceptCardItem(
                id = o.optString("id", "concept_${System.currentTimeMillis()}_$i"),
                courseName = o.optString("courseName", o.optString("course", "AUZEF")).trim(),
                term = term,
                dateOrTag = o.optString("dateOrTag", o.optString("date", "Kavram")).trim(),
                definition = def,
                isFlaggedForReview = o.optBoolean("isFlaggedForReview", false)
            )
        }.filterNotNull()
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadConceptCards(prefs: SharedPreferences): List<ConceptCardItem> {
    val raw = prefs.getString("concept_cards_json", null) ?: return defaultConceptCards()
    val parsed = parseConceptCardsJson(raw)
    return if (parsed.isEmpty()) defaultConceptCards() else parsed
}

private fun saveConceptCards(prefs: SharedPreferences, cards: List<ConceptCardItem>) {
    try {
        val arr = JSONArray()
        cards.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id)
                put("courseName", it.courseName)
                put("term", it.term)
                put("dateOrTag", it.dateOrTag)
                put("definition", it.definition)
                put("isFlaggedForReview", it.isFlaggedForReview)
            })
        }
        prefs.edit().putString("concept_cards_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun defaultStudySources(): List<StudySourceItem> = listOf(
    StudySourceItem("src_01", "İÜ Tarih Dergisi (RSS)", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/iutarih", "İÜ Edebiyat Fakültesi Tarih Dergisi", isFavorite = true, isPinned = true, rssUrl = "https://dergipark.org.tr/tr/pub/iutarih/rss"),
    StudySourceItem("src_02", "Tarih ve Tarihçi Dergisi (RSS)", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/history", "Tarih araştırmaları ve makaleler", isPinned = true, rssUrl = "https://dergipark.org.tr/tr/pub/history/rss"),
    StudySourceItem("src_03", "Akademik Tarih ve Araştırmalar (RSS)", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/ataddergi", "Tarih incelemeleri ve makaleler", rssUrl = "https://dergipark.org.tr/tr/pub/ataddergi/rss"),
    StudySourceItem("src_04", "Genel Türk Tarihi Araştırmaları (RSS)", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/gttad", "Genel Türk tarihi yayınları", rssUrl = "https://dergipark.org.tr/tr/pub/gttad/rss"),
    StudySourceItem("src_05", "OTAM Osmanlı Tarihi Merkezi (RSS)", "Osmanlı & Diplomasi", "https://dergipark.org.tr/tr/pub/otam", "Osmanlı tarihi araştırmaları", isPinned = true, rssUrl = "https://dergipark.org.tr/tr/pub/otam/rss"),
    StudySourceItem("src_06", "Osmanlı Bilimi Araştırmaları (RSS)", "Osmanlı & Diplomasi", "https://dergipark.org.tr/tr/pub/iuoba", "Osmanlı bilim tarihi yayınları", rssUrl = "https://dergipark.org.tr/tr/pub/iuoba/rss"),
    StudySourceItem("src_07", "Osmanlı Medeniyeti Araştırmaları (RSS)", "Osmanlı & Diplomasi", "https://dergipark.org.tr/tr/pub/osmed", "Osmanlı medeniyeti ve kültürü", rssUrl = "https://dergipark.org.tr/tr/pub/osmed/rss"),
    StudySourceItem("src_08", "Türk Tarihi Araştırmaları (RSS)", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/turktarars", "Türk tarihi araştırmaları", rssUrl = "https://dergipark.org.tr/tr/pub/turktarars/rss"),
    StudySourceItem("src_09", "Uluslararası İlişkiler & Diplomasi (RSS)", "Osmanlı & Diplomasi", "https://dergipark.org.tr/tr/pub/uid", "Siyasi tarih ve diplomasi yayınları", rssUrl = "https://dergipark.org.tr/tr/pub/uid/rss"),
    StudySourceItem("src_10", "İÜ AUZEF Resmi Sitesi", "AUZEF Portal", "https://auzef.istanbul.edu.tr/", "İstanbul Üniversitesi AUZEF portalı", isFavorite = true, isPinned = true),
    StudySourceItem("src_11", "İÜ Edebiyat Fakültesi Tarih Bölümü", "AUZEF Portal", "https://tarih-edebiyat.istanbul.edu.tr/tr/duyuru/hamburg-universitesi-almanya-yaz-okulu-duyurusu-3800540053004B0066003900720033006100340063003100", "Tarih bölümü akademik duyuruları"),
    StudySourceItem("src_12", "TDV İslâm Ansiklopedisi", "Ansiklopedi & Kaynak", "https://islamansiklopedisi.org.tr/", "Temel akademik başvuru ansiklopedisi", isFavorite = true, isPinned = true),
    StudySourceItem("src_13", "Türk Tarih Kurumu Kütüphanesi", "Arşiv & Kütüphane", "https://ttk.gov.tr/kutuphane/", "TTK kütüphane ve katalog tarama", isPinned = true),
    StudySourceItem("src_14", "Türk Tarih Kurumu Arşivi", "Arşiv & Kütüphane", "https://ttk.gov.tr/arsiv/", "TTK arşiv koleksiyonu"),
    StudySourceItem("src_15", "Devlet Arşivleri Başkanlığı", "Arşiv & Kütüphane", "https://www.devletarsivleri.gov.tr/", "Resmi arşiv portalı", isPinned = true),
    StudySourceItem("src_16", "Devlet Arşivleri Katalog Tarama", "Arşiv & Kütüphane", "https://katalog.devletarsivleri.gov.tr/", "Arşiv belge ve katalog tarama ekranı"),
    StudySourceItem("src_17", "Osmanlı Araştırmaları Dergisi", "Osmanlı & Diplomasi", "https://dergipark.org.tr/tr/pub/oa", "Osmanlı araştırmaları süreli yayını"),
    StudySourceItem("src_18", "Political History Studies", "Osmanlı & Diplomasi", "https://dergipark.org.tr/tr/pub/political", "Siyasi tarih ve diplomasi çalışmaları"),
    StudySourceItem("src_19", "Türk Dünyası İncelemeleri Dergisi", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/egetdid", "Türk dünyası incelemeleri"),
    StudySourceItem("src_20", "Avrasya Uluslararası Araştırmalar", "Tarih Dergileri", "https://dergipark.org.tr/tr/pub/avrasyad?Sayi=8", "Avrasya tarih ve kültür araştırmaları")
)

private fun defaultCategories(): List<String> = listOf("AUZEF Portal", "Tarih Dergileri", "Osmanlı & Diplomasi", "Arşiv & Kütüphane", "Ansiklopedi & Kaynak")

private fun loadCategories(prefs: SharedPreferences): List<String> {
    val raw = prefs.getString("study_categories_json", null) ?: return defaultCategories()
    return try {
        val arr = JSONArray(raw)
        val parsed = List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() && it != "Tümü" }
        if (parsed.isEmpty()) defaultCategories() else (defaultCategories() + parsed).distinct()
    } catch (_: Exception) {
        defaultCategories()
    }
}

private fun saveCategories(prefs: SharedPreferences, cats: List<String>) {
    try { prefs.edit().putString("study_categories_json", JSONArray(cats).toString()).apply() } catch (_: Exception) {}
}

private fun loadPinnedTabCategories(prefs: SharedPreferences): List<String> {
    val raw = prefs.getString("pinned_study_tabs_json", null) ?: return listOf("AUZEF Portal", "Tarih Dergileri", "Osmanlı & Diplomasi", "Arşiv & Kütüphane")
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() && it != "Tümü" }.distinct()
    } catch (_: Exception) {
        listOf("AUZEF Portal", "Tarih Dergileri", "Osmanlı & Diplomasi", "Arşiv & Kütüphane")
    }
}

private fun savePinnedTabCategories(prefs: SharedPreferences, cats: List<String>) {
    try { prefs.edit().putString("pinned_study_tabs_json", JSONArray(cats).toString()).apply() } catch (_: Exception) {}
}

private fun mergeWithDefaults(existing: List<StudySourceItem>, deletedIds: Set<String>): List<StudySourceItem> {
    val filtered = existing.filterNot { it.id in deletedIds }
    val ids = filtered.map { it.id }.toSet()
    val missing = defaultStudySources().filterNot { it.id in ids || it.id in deletedIds }
    return filtered + missing
}

private fun parseStudySourcesJson(raw: String): List<StudySourceItem> {
    return try {
        val arr = JSONArray(raw.trim())
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            StudySourceItem(
                id = o.optString("id", "src_$i"),
                title = o.optString("title", "Kaynak"),
                category = o.optString("category", "AUZEF Portal"),
                url = normalizeUrl(o.optString("url", "https://auzef.istanbul.edu.tr/")),
                note = o.optString("note", ""),
                isFavorite = o.optBoolean("fav", false),
                isPinned = o.optBoolean("pin", false),
                openCount = o.optInt("cnt", 0),
                rssUrl = o.optString("rss", "")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun serializeStudySources(items: List<StudySourceItem>): String {
    val arr = JSONArray()
    items.forEach {
        arr.put(JSONObject().apply {
            put("id", it.id)
            put("title", it.title)
            put("category", it.category)
            put("url", it.url)
            put("note", it.note)
            put("fav", it.isFavorite)
            put("pin", it.isPinned)
            put("cnt", it.openCount)
            put("rss", it.rssUrl)
        })
    }
    return arr.toString(2)
}

private fun loadStudySources(prefs: SharedPreferences): List<StudySourceItem> {
    val deletedIds = prefs.getStringSet("deleted_source_ids", emptySet()) ?: emptySet()
    val raw = prefs.getString("study_sources_json", null) ?: return defaultStudySources().filterNot { it.id in deletedIds }
    val parsed = parseStudySourcesJson(raw)
    return if (parsed.isEmpty()) defaultStudySources().filterNot { it.id in deletedIds } else mergeWithDefaults(parsed, deletedIds)
}

private fun saveStudySources(prefs: SharedPreferences, items: List<StudySourceItem>) {
    try { prefs.edit().putString("study_sources_json", serializeStudySources(items)).apply() } catch (_: Exception) {}
}

private fun loadReadingList(prefs: SharedPreferences): List<FeedItem> {
    val raw = prefs.getString("reading_list_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            FeedItem(
                id = o.optString("id", "rl_$i"),
                sourceId = o.optString("sourceId", ""),
                sourceTitle = o.optString("sourceTitle", "Kaynak"),
                category = o.optString("category", "AUZEF"),
                title = o.optString("title", ""),
                link = o.optString("link", ""),
                pubDate = o.optString("pubDate", ""),
                summary = o.optString("summary", "")
            )
        }.filter { it.title.isNotBlank() && it.link.isNotBlank() }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveReadingList(prefs: SharedPreferences, items: List<FeedItem>) {
    try {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id)
                put("sourceId", it.sourceId)
                put("sourceTitle", it.sourceTitle)
                put("category", it.category)
                put("title", it.title)
                put("link", it.link)
                put("pubDate", it.pubDate)
                put("summary", it.summary)
            })
        }
        prefs.edit().putString("reading_list_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun defaultQuizQuestions(): List<QuizQuestionItem> = listOf(
    QuizQuestionItem(
        "q_1",
        "Sömürgecilik Tarihi",
        "1494 Tordesillas Antlaşması ile yeni keşfedilen topraklar hangi iki devlet arasında paylaştırılmıştır?",
        listOf("İspanya ve Portekiz", "İngiltere ve Fransa", "Hollanda ve Belçika", "İspanya ve Hollanda"),
        0,
        "1494 Tordesillas Antlaşması İspanya ve Portekiz arasındaydı."
    ),
    QuizQuestionItem(
        "q_2",
        "Abdülaziz Dönemi Osmanlı Tarihi",
        "Sultan Abdülaziz döneminde (1864) yayımlanan ve Osmanlı taşra yönetiminde önemli bir adım sayılan düzenleme hangisidir?",
        listOf("Vilayet Nizamnamesi", "Sened-i İttifak", "Teşkilat-ı Esasiye", "Kabotaj Kanunu"),
        0,
        "1864 Vilayet Nizamnamesi Abdülaziz döneminde çıkarılmıştır."
    ),
    QuizQuestionItem(
        "q_3",
        "Osmanlı Tarihi",
        "Osmanlı Devleti'nde Batı tarzında açılan ilk modern askeri teknik okul hangisidir?",
        listOf("Hendesehane", "Mekteb-i Mülkiye", "Darülfünun", "Mekteb-i Harbiye"),
        0,
        "Hendesehane 1734 yılında açılmıştır."
    )
)

private fun parseQuizBankJson(raw: String): List<QuizQuestionItem> {
    return try {
        val arr = JSONArray(raw.trim())
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val optsArr = o.optJSONArray("options")
            val opts = if (optsArr != null) {
                List(optsArr.length()) { k -> optsArr.optString(k).trim() }.filter { it.isNotBlank() }
            } else {
                emptyList()
            }
            val ansText = o.optString("answer", "").trim()
            val correctIdx = if (ansText.isNotBlank()) {
                val found = opts.indexOfFirst { it.equals(ansText, ignoreCase = true) }
                if (found >= 0) found else 0
            } else {
                o.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            }
            QuizQuestionItem(
                id = o.optString("id", "q_${System.currentTimeMillis()}_$i"),
                subject = o.optString("subject", "AUZEF").trim().ifBlank { "AUZEF" },
                question = o.optString("question", "").trim(),
                options = opts,
                correctIndex = correctIdx,
                explanation = o.optString("explanation", "").trim()
            )
        }.filter { it.question.isNotBlank() && it.options.size >= 2 }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun loadQuizBank(prefs: SharedPreferences): List<QuizQuestionItem> {
    val raw = prefs.getString("quiz_bank_json", null) ?: return defaultQuizQuestions()
    val parsed = parseQuizBankJson(raw)
    return if (parsed.isEmpty()) defaultQuizQuestions() else parsed
}

private fun saveQuizBank(prefs: SharedPreferences, items: List<QuizQuestionItem>) {
    try {
        val arr = JSONArray()
        items.forEach { q ->
            arr.put(JSONObject().apply {
                put("id", q.id)
                put("subject", q.subject)
                put("question", q.question)
                put("options", JSONArray(q.options))
                put("correctIndex", q.correctIndex)
                put("explanation", q.explanation)
            })
        }
        prefs.edit().putString("quiz_bank_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun loadWrongQuestionIds(prefs: SharedPreferences): Set<String> =
    prefs.getStringSet("wrong_quiz_question_ids", emptySet()) ?: emptySet()

private fun saveWrongQuestionIds(prefs: SharedPreferences, ids: Set<String>) {
    try { prefs.edit().putStringSet("wrong_quiz_question_ids", ids).apply() } catch (_: Exception) {}
}

private fun loadScheduledNotificationRules(prefs: SharedPreferences): List<ScheduledNotificationRule> {
    val raw = prefs.getString("scheduled_notification_rules_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val daysArr = o.optJSONArray("days")
            val daysList = if (daysArr != null) List(daysArr.length()) { d -> daysArr.optInt(d) } else emptyList()
            val timesArr = o.optJSONArray("times")
            val timesList = if (timesArr != null && timesArr.length() > 0) {
                List(timesArr.length()) { t -> timesArr.optString(t) }.filter { it.contains(":") }
            } else {
                listOf("10:00")
            }
            ScheduledNotificationRule(
                id = o.optString("id", "rule_$i"),
                label = o.optString("label", "AUZEF Soru"),
                times = timesList.ifEmpty { listOf("10:00") },
                daysOfWeek = daysList,
                mode = o.optString("mode", "QUIZ"),
                quizStrategy = o.optString("quizStrategy", "FIVE_PER_COURSE"),
                categoryFilter = o.optString("category", "Tümü"),
                customMessage = o.optString("customMsg", ""),
                quizQuestionId = o.optString("quizId", ""),
                enabled = o.optBoolean("enabled", true)
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveScheduledNotificationRules(prefs: SharedPreferences, rules: List<ScheduledNotificationRule>) {
    try {
        val arr = JSONArray()
        rules.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("label", r.label)
                put("times", JSONArray(r.times))
                put("days", JSONArray(r.daysOfWeek))
                put("mode", r.mode)
                put("quizStrategy", r.quizStrategy)
                put("category", r.categoryFilter)
                put("customMsg", r.customMessage)
                put("quizId", r.quizQuestionId)
                put("enabled", r.enabled)
            })
        }
        prefs.edit().putString("scheduled_notification_rules_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun normalizeUrl(raw: String): String {
    val t = raw.trim()
    if (t.isEmpty()) return ""
    return if (t.startsWith("http://") || t.startsWith("https://")) t else "https://$t"
}

private fun extractFirstUrl(text: String): String? = Regex("""https?://\S+""").find(text)?.value

private suspend fun fetchAllFeedItems(sources: List<StudySourceItem>): List<FeedItem> = withContext(Dispatchers.IO) {
    val rssSources = sources.filter { it.rssUrl.isNotBlank() }
    if (rssSources.isEmpty()) return@withContext emptyList()
    coroutineScope {
        rssSources.map { src -> async { fetchSingleFeed(src, 5) } }.awaitAll().flatten()
    }
}

private fun fetchSingleFeed(source: StudySourceItem, maxItems: Int): List<FeedItem> {
    return try {
        val conn = (URL(source.rssUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android; AUZEFAsistan/3.3)")
            instanceFollowRedirects = true
            connectTimeout = 7000
            readTimeout = 7000
        }
        if (conn.responseCode !in 200..299) return emptyList()
        val xml = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        parseFeedXml(xml, source, maxItems)
    } catch (_: Exception) {
        emptyList()
    }
}

private fun parseFeedXml(xml: String, source: StudySourceItem, maxItems: Int): List<FeedItem> {
    val list = mutableListOf<FeedItem>()
    try {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml.trim()))

        var event = parser.eventType
        var inside = false
        var title = ""
        var link = ""
        var desc = ""
        var pubDate = ""

        while (event != XmlPullParser.END_DOCUMENT && list.size < maxItems) {
            val tag = parser.name?.lowercase() ?: ""
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (tag == "item" || tag == "entry") {
                        inside = true
                        title = ""
                        link = ""
                        desc = ""
                        pubDate = ""
                    } else if (inside) {
                        when (tag) {
                            "title" -> title = Html.fromHtml(parser.nextText(), Html.FROM_HTML_MODE_LEGACY).toString().trim()
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                link = (if (!href.isNullOrBlank()) href else parser.nextText()).trim()
                            }
                            "description", "summary" -> desc = Html.fromHtml(parser.nextText(), Html.FROM_HTML_MODE_LEGACY).toString().trim().take(300)
                            "pubdate", "published", "updated" -> pubDate = parser.nextText().trim().take(16)
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if ((tag == "item" || tag == "entry") && inside) {
                        if (title.isNotBlank() && link.startsWith("http")) {
                            list.add(
                                FeedItem(
                                    id = "${source.id}_${list.size}_${link.hashCode()}",
                                    sourceId = source.id,
                                    sourceTitle = source.title,
                                    category = source.category,
                                    title = title,
                                    link = link,
                                    pubDate = pubDate,
                                    summary = desc
                                )
                            )
                        }
                        inside = false
                    }
                }
            }
            event = parser.next()
        }
    } catch (_: Exception) {
    }
    return list
}

private suspend fun checkLatestGithubRelease(repo: String, currentVersion: String): AppReleaseInfo? = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://api.github.com/repos/$repo/releases/latest")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "AUZEFAsistan-Android")
            connectTimeout = 7000
            readTimeout = 7000
        }
        if (conn.responseCode !in 200..299) {
            return@withContext AppReleaseInfo(currentVersion, "AUZEF Asistan v$currentVersion", "https://github.com/$repo/releases", false)
        }
        val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        val tag = json.optString("tag_name", "v$currentVersion").removePrefix("v").trim()
        val title = json.optString("name", "AUZEF Asistan v$tag")
        val htmlUrl = json.optString("html_url", "https://github.com/$repo/releases")
        AppReleaseInfo(tag, title, htmlUrl, isNewerVersion(tag, currentVersion))
    } catch (_: Exception) {
        null
    }
}

private fun isNewerVersion(latest: String, current: String): Boolean {
    val lParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
    val cParts = current.split(".").map { it.toIntOrNull() ?: 0 }
    val maxLen = maxOf(lParts.size, cParts.size)
    for (i in 0 until maxLen) {
        val l = lParts.getOrElse(i) { 0 }
        val c = cParts.getOrElse(i) { 0 }
        if (l > c) return true
        if (l < c) return false
    }
    return false
}

private suspend fun summarizeStudyItemWithGemini(apiKey: String, item: FeedItem): String = withContext(Dispatchers.IO) {
    try {
        val prompt = "Şu başlığı 3 kısa maddeyle özetle: ${item.title} (${item.sourceTitle}). ${item.summary}"
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key=$apiKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        val body = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        val resText = (if (code in 200..299) conn.inputStream else conn.errorStream).bufferedReader().use { it.readText() }
        if (code !in 200..299) return@withContext "Özet alınamadı (HTTP $code)."
        JSONObject(resText).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim()
    } catch (_: Exception) {
        "Özet oluşturulurken hata oluştu."
    }
}

private suspend fun fetchAiStudySuggestions(apiKey: String, topic: String, category: String): List<StudySourceItem> = withContext(Dispatchers.IO) {
    try {
        val prompt = "AUZEF ve tarih çalışması için '$category' kategorisinde '$topic' konusunda en fazla 4 güvenilir web kaynağı öner. Sadece JSON dizisi döndür: [{\"title\":\"Kaynak\",\"url\":\"https://...\",\"note\":\"Açıklama\"}]"
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash-lite:generateContent?key=$apiKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        val body = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        val resText = (if (code in 200..299) conn.inputStream else conn.errorStream).bufferedReader().use { it.readText() }
        if (code !in 200..299) return@withContext emptyList()
        val rawText = JSONObject(resText).getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
            .replace("```json", "").replace("```", "").trim()
        val arr = JSONArray(rawText)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            StudySourceItem(
                id = "ai_${System.currentTimeMillis()}_$i",
                title = o.optString("title", "Kaynak ${i + 1}"),
                category = category,
                url = normalizeUrl(o.optString("url", "https://auzef.istanbul.edu.tr/")),
                note = o.optString("note", "Gemini önerisi")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}
