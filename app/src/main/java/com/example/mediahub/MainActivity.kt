package com.example.mediahub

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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

private const val CURRENT_APP_VERSION = "3.0"
private const val GITHUB_REPO = "ozzasci/MediaHub"
private const val BREAKING_CHANNEL_ID = "mediahub_breaking_news"
private const val SUPPORT_WHATSAPP_WA_ME = "905309082276"
private const val SUPPORT_WHATSAPP_DISPLAY = "0530 908 22 76"
private const val SUPPORT_EMAIL = "ozzasci@gmail.com"
private const val DEFAULT_GOOGLE_REVIEW_URL = "https://www.google.com/search?q=Medya+Hub+O%C4%9Fuz+Bulut+yorumlar"
private const val COPYRIGHT_TEXT = "© 2026 Oğuz Bulut • Medya Hub v$CURRENT_APP_VERSION • Tüm Hakları Saklıdır."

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
    LIGHT_MODERN(
        id = "light_modern",
        label = "Açık Modern",
        isDark = false,
        primary = Color(0xFF0A84FF),
        secondary = Color(0xFF16A34A),
        bg = Color(0xFFF1F5F9),
        bar = Color(0xFFFFFFFF),
        card = Color(0xFFFFFFFF),
        altCard = Color(0xFFE0F2FE),
        border = Color(0xFFCBD5E1),
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569)
    ),
    DARK_SAPPHIRE(
        id = "dark_sapphire",
        label = "Gece Safir",
        isDark = true,
        primary = Color(0xFF38BDF8),
        secondary = Color(0xFF34D399),
        bg = Color(0xFF0B1120),
        bar = Color(0xFF111827),
        card = Color(0xFF1E293B),
        altCard = Color(0xFF172554),
        border = Color(0xFF334155),
        textPrimary = Color(0xFFF8FAFC),
        textSecondary = Color(0xFF94A3B8)
    ),
    AMOLED_BLACK(
        id = "amoled_black",
        label = "AMOLED Siyah",
        isDark = true,
        primary = Color(0xFF0A84FF),
        secondary = Color(0xFF30D158),
        bg = Color(0xFF000000),
        bar = Color(0xFF09090B),
        card = Color(0xFF121215),
        altCard = Color(0xFF18181B),
        border = Color(0xFF27272A),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFA1A1AA)
    ),
    EMERALD_CREAM(
        id = "emerald_cream",
        label = "Zümrüt & Krem",
        isDark = false,
        primary = Color(0xFF059669),
        secondary = Color(0xFFD97706),
        bg = Color(0xFFF5F5F0),
        bar = Color(0xFFFFFFFF),
        card = Color(0xFFFFFFFF),
        altCard = Color(0xFFD1FAE5),
        border = Color(0xFFD6D3D1),
        textPrimary = Color(0xFF1C1917),
        textSecondary = Color(0xFF57534E)
    );

    companion object {
        fun fromId(id: String?): AppThemeStyle = values().firstOrNull { it.id == id } ?: LIGHT_MODERN
    }
}

data class MediaSourceItem(
    val id: String,
    val title: String,
    val category: String,
    val url: String,
    val note: String,
    val androidPackage: String? = null,
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val openCount: Int = 0,
    val rssUrl: String = ""
)

data class RssHeadlineItem(
    val id: String,
    val sourceId: String,
    val sourceTitle: String,
    val category: String,
    val title: String,
    val link: String,
    val pubDate: String,
    val summary: String = ""
)

data class LiveBroadcastItem(
    val id: String,
    val title: String,
    val type: String,
    val category: String,
    val streamUrl: String,
    val note: String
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
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Ayarlar > Alarmlar ve hatırlatıcılar menüsünden izin verin", Toast.LENGTH_LONG).show()
        }
    }
}

private suspend fun dispatchScheduledRuleNow(
    context: Context,
    prefs: SharedPreferences,
    rule: ScheduledNotificationRule,
    slotTime: String
) {
    val notifUniqueId = "${rule.id}_${slotTime}_${System.nanoTime()}".hashCode()
    when (rule.mode) {
        "QUIZ" -> {
            val bank = loadQuizBank(prefs)
            if (bank.isNotEmpty()) {
                val wrongIds = loadWrongQuestionIds(prefs)
                val candidatePool = when (rule.quizStrategy) {
                    "WRONG_ONLY" -> bank.filter { it.id in wrongIds }.ifEmpty { bank }
                    else -> bank
                }
                val selectedQ = candidatePool.random()
                val letters = listOf("A", "B", "C", "D", "E")
                val optionsText = selectedQ.options.mapIndexed { idx, opt ->
                    "${letters.getOrElse(idx) { "${idx + 1}" }}) $opt"
                }.joinToString("  ")

                val strategyLabel = when (rule.quizStrategy) {
                    "FIVE_PER_COURSE" -> "Karma Deneme"
                    "WRONG_ONLY" -> "Yanlış Tekrarı"
                    else -> "Rastgele Soru"
                }

                sendCustomScheduledNotification(
                    context = context,
                    title = "$strategyLabel ($slotTime) • ${selectedQ.subject}",
                    body = "${selectedQ.question}\n$optionsText",
                    targetUrl = null,
                    quizId = selectedQ.id,
                    quizStrategy = rule.quizStrategy,
                    notifId = notifUniqueId
                )
            }
        }
        "NOTE" -> {
            sendCustomScheduledNotification(
                context = context,
                title = "${rule.label} ($slotTime)",
                body = rule.customMessage.ifBlank { "Hatırlatma zamanı geldi." },
                targetUrl = null,
                quizId = null,
                quizStrategy = null,
                notifId = notifUniqueId
            )
        }
        else -> {
            val sources = loadMediaSources(prefs)
            val filteredSources = if (rule.categoryFilter == "Tümü") {
                sources
            } else {
                sources.filter { it.category.equals(rule.categoryFilter, true) }
            }
            val headlines = fetchAllRssHeadlines(filteredSources)
            val topHeadline = headlines.firstOrNull()
            if (topHeadline != null) {
                sendCustomScheduledNotification(
                    context = context,
                    title = "${rule.label} ($slotTime) • ${topHeadline.sourceTitle}",
                    body = topHeadline.title,
                    targetUrl = topHeadline.link,
                    quizId = null,
                    quizStrategy = null,
                    notifId = notifUniqueId
                )
            } else {
                sendCustomScheduledNotification(
                    context = context,
                    title = "${rule.label} ($slotTime)",
                    body = "${rule.categoryFilter} kategorisindeki güncel akışı inceleyin.",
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
        val prefs = context.getSharedPreferences("MediaHubPrefs", Context.MODE_PRIVATE)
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
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val requestCode = "${ruleId}_$timeStr".hashCode()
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
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    target.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    target.timeInMillis,
                    pendingIntent
                )
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pendingIntent
            )
        }
    } catch (_: Exception) {
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pendingIntent
            )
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
            BREAKING_CHANNEL_ID,
            "Medya Hub Bildirimleri",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Programlı test soruları, hatırlatmalar ve son dakika bildirimleri"
        }
        nm.createNotificationChannel(channel)
    }

    val clickIntent = if (!quizId.isNullOrBlank()) {
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_quiz_id", quizId)
            putExtra("open_quiz_strategy", quizStrategy ?: "RANDOM")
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

    val notification = NotificationCompat.Builder(context, BREAKING_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    nm.notify(notifId, notification)
}

class BreakingNewsWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("MediaHubPrefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("breaking_notifications_enabled", false)) {
            return Result.success()
        }
        val sources = loadMediaSources(prefs)
        val headlines = fetchAllRssHeadlines(sources)
        val latest = headlines.firstOrNull() ?: return Result.success()
        val lastNotifiedLink = prefs.getString("last_notified_headline_link", "") ?: ""
        if (latest.link != lastNotifiedLink) {
            prefs.edit().putString("last_notified_headline_link", latest.link).apply()
            sendCustomScheduledNotification(
                context = applicationContext,
                title = "Son Dakika • ${latest.sourceTitle}",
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

        val prefs = getSharedPreferences("MediaHubPrefs", Context.MODE_PRIVATE)
        rescheduleAllNotificationRules(this, loadScheduledNotificationRules(prefs))
        scheduleBreakingNewsWorker(this)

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
                MediaHubApp(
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

private fun scheduleBreakingNewsWorker(context: Context) {
    val request = PeriodicWorkRequestBuilder<BreakingNewsWorker>(30, TimeUnit.MINUTES).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "MediaHubBreakingNewsWork",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}

private fun buildQuizSession(
    bank: List<QuizQuestionItem>,
    wrongIds: Set<String>,
    strategy: String,
    firstQuestionId: String? = null
): QuizSessionState? {
    if (bank.isEmpty()) return null
    val firstQ = if (!firstQuestionId.isNullOrBlank()) bank.firstOrNull { it.id == firstQuestionId } else null

    val sessionQuestions = when (strategy) {
        "FIVE_PER_COURSE" -> {
            val grouped = bank.groupBy { it.subject.substringBefore(" (Ünite").trim() }
            val picked = grouped.values.flatMap { courseList ->
                courseList.shuffled().take(5)
            }.shuffled().toMutableList()
            if (firstQ != null) {
                picked.removeAll { it.id == firstQ.id }
                picked.add(0, firstQ)
            }
            picked
        }
        "WRONG_ONLY" -> {
            val wrongList = bank.filter { it.id in wrongIds }.shuffled().toMutableList()
            if (wrongList.isEmpty()) return null
            if (firstQ != null) {
                wrongList.removeAll { it.id == firstQ.id }
                wrongList.add(0, firstQ)
            }
            wrongList
        }
        else -> {
            val randomList = bank.shuffled().take(20).toMutableList()
            if (firstQ != null) {
                randomList.removeAll { it.id == firstQ.id }
                randomList.add(0, firstQ)
            }
            randomList
        }
    }

    if (sessionQuestions.isEmpty()) return null
    val sessionTitle = when (strategy) {
        "FIVE_PER_COURSE" -> "Karma Deneme (${sessionQuestions.size} Soru)"
        "WRONG_ONLY" -> "Yanlış Tekrarı (${sessionQuestions.size} Soru)"
        else -> "Rastgele Test (${sessionQuestions.size} Soru)"
    }
    return QuizSessionState(
        title = sessionTitle,
        questions = sessionQuestions,
        currentIndex = 0
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaHubApp(
    themeStyle: AppThemeStyle,
    initialSharedUrl: String?,
    initialQuizId: String?,
    initialQuizStrategy: String?,
    onSelectTheme: (AppThemeStyle) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("MediaHubPrefs", Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            Toast.makeText(context, "Bildirim izni onaylandı", Toast.LENGTH_SHORT).show()
        }
    }

    var selectedTab by remember { mutableIntStateOf(if (initialSharedUrl != null) 3 else 0) }
    var categories by remember { mutableStateOf(loadCategories(prefs)) }
    var pinnedTabCategories by remember { mutableStateOf(loadPinnedTabCategories(prefs)) }
    var categoryFilter by remember { mutableStateOf("Tümü") }
    var rssCategoryFilter by remember { mutableStateOf("Tümü") }
    var rssSourceFilter by remember { mutableStateOf("Tümü") }
    var rssSearchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("Sabitlenenler") }
    var searchQuery by remember { mutableStateOf("") }

    var sources by remember { mutableStateOf(loadMediaSources(prefs)) }
    var broadcasts by remember { mutableStateOf(loadLiveBroadcasts(prefs)) }
    var liveTypeFilter by remember { mutableStateOf("Tümü") }
    var headlines by remember { mutableStateOf<List<RssHeadlineItem>>(emptyList()) }
    var readingList by remember { mutableStateOf(loadReadingList(prefs)) }
    var scheduledRules by remember { mutableStateOf(loadScheduledNotificationRules(prefs)) }
    var quizBank by remember { mutableStateOf(loadQuizBank(prefs)) }
    var wrongQuestionIds by remember { mutableStateOf(loadWrongQuestionIds(prefs)) }
    var activeQuizSession by remember {
        mutableStateOf(
            if (!initialQuizId.isNullOrBlank()) {
                buildQuizSession(
                    bank = loadQuizBank(prefs),
                    wrongIds = loadWrongQuestionIds(prefs),
                    strategy = initialQuizStrategy ?: "RANDOM",
                    firstQuestionId = initialQuizId
                )
            } else {
                null
            }
        )
    }
    var isLoadingRss by remember { mutableStateOf(false) }

    var autoBreakingEnabled by remember { mutableStateOf(prefs.getBoolean("breaking_notifications_enabled", false)) }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var googleReviewUrl by remember {
        mutableStateOf(prefs.getString("google_review_url", DEFAULT_GOOGLE_REVIEW_URL) ?: DEFAULT_GOOGLE_REVIEW_URL)
    }
    var showSupportDialog by remember {
        mutableStateOf(
            initialQuizId.isNullOrBlank() &&
                initialSharedUrl == null &&
                !prefs.getBoolean("support_welcome_seen_v30", false)
        )
    }
    var showTopOverflowMenu by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showAddLiveDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var releaseInfo by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var editingItem by remember { mutableStateOf<MediaSourceItem?>(null) }

    var summarizingHeadline by remember { mutableStateOf<RssHeadlineItem?>(null) }
    var summaryResult by remember { mutableStateOf("") }
    var isSummarizing by remember { mutableStateOf(false) }

    var aiPrompt by remember { mutableStateOf("") }
    var aiCategory by remember { mutableStateOf(categories.firstOrNull() ?: "Spor") }
    var isSearchingAi by remember { mutableStateOf(false) }
    var aiSuggestions by remember { mutableStateOf<List<MediaSourceItem>>(emptyList()) }

    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf(categories.getOrElse(1) { categories.firstOrNull() ?: "Haberler" }) }
    var newUrl by remember { mutableStateOf(initialSharedUrl ?: "") }
    var newRssUrl by remember { mutableStateOf("") }
    var newNote by remember { mutableStateOf("") }

    fun updateQuizBank(next: List<QuizQuestionItem>) {
        quizBank = next
        saveQuizBank(prefs, next)
    }

    fun markQuestionResult(questionId: String, isCorrect: Boolean) {
        val nextWrong = if (isCorrect) {
            wrongQuestionIds - questionId
        } else {
            wrongQuestionIds + questionId
        }
        wrongQuestionIds = nextWrong
        saveWrongQuestionIds(prefs, nextWrong)
    }

    val quizFilePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val imported = withContext(Dispatchers.IO) {
                    try {
                        val content = context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                            ?: ""
                        parseQuizBankJson(content)
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
                if (imported.isNotEmpty()) {
                    val existingIds = quizBank.map { it.id }.toSet()
                    val uniqueNew = imported.filterNot { it.id in existingIds }
                    val merged = if (uniqueNew.isNotEmpty()) uniqueNew + quizBank else imported
                    updateQuizBank(merged)
                    Toast.makeText(
                        context,
                        "${imported.size} test sorusu yüklendi (Toplam: ${merged.size})",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(context, "Dosyada geçerli JSON soru bulunamadı", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun refreshHeadlines(targetSources: List<MediaSourceItem> = sources) {
        if (isLoadingRss) return
        isLoadingRss = true
        coroutineScope.launch {
            val fetched = fetchAllRssHeadlines(targetSources)
            if (fetched.isNotEmpty()) {
                headlines = fetched
            }
            isLoadingRss = false
        }
    }

    LaunchedEffect(Unit) {
        refreshHeadlines(sources)
        releaseInfo = checkLatestGithubRelease(GITHUB_REPO, CURRENT_APP_VERSION)
    }

    fun updateSources(next: List<MediaSourceItem>) {
        sources = next
        saveMediaSources(prefs, next)
    }

    fun deleteSourceItem(target: MediaSourceItem) {
        val deletedIds = (prefs.getStringSet("deleted_source_ids", emptySet()) ?: emptySet()) + target.id
        prefs.edit().putStringSet("deleted_source_ids", deletedIds).apply()
        updateSources(sources.filterNot { it.id == target.id })
        Toast.makeText(context, "${target.title} silindi", Toast.LENGTH_SHORT).show()
    }

    fun restoreDefaultSources() {
        prefs.edit().remove("deleted_source_ids").apply()
        val restored = mergeWithDefaults(sources, emptySet())
        updateSources(restored)
        refreshHeadlines(restored)
        Toast.makeText(context, "Varsayılan tüm akışlar geri yüklendi", Toast.LENGTH_SHORT).show()
    }

    fun updateBroadcasts(next: List<LiveBroadcastItem>) {
        broadcasts = next
        saveLiveBroadcasts(prefs, next)
    }

    fun updateReadingList(next: List<RssHeadlineItem>) {
        readingList = next
        saveReadingList(prefs, next)
    }

    fun updateScheduledRules(next: List<ScheduledNotificationRule>) {
        val oldById = scheduledRules.associateBy { it.id }
        val nextIds = next.map { it.id }.toSet()

        // Kaldırılan kuralların ve değişen eski saat slotlarının alarmlarını iptal et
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
        if (rssCategoryFilter != "Tümü" && rssCategoryFilter !in finalCats) rssCategoryFilter = "Tümü"
        if (newCategory !in finalCats) newCategory = finalCats.first()
        if (aiCategory !in finalCats) aiCategory = finalCats.first()
    }

    fun togglePinnedCategoryTab(cat: String) {
        val updated = if (cat in pinnedTabCategories) {
            pinnedTabCategories.filterNot { it == cat }
        } else {
            (pinnedTabCategories + cat).distinct()
        }
        pinnedTabCategories = updated
        savePinnedTabCategories(prefs, updated)
        if (categoryFilter == cat && cat !in updated) categoryFilter = "Tümü"
        if (rssCategoryFilter == cat && cat !in updated) rssCategoryFilter = "Tümü"
    }

    fun incrementOpenCount(id: String) {
        updateSources(sources.map { if (it.id == id) it.copy(openCount = it.openCount + 1) else it })
    }

    fun openExternalUrl(rawUrl: String) {
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizeUrl(rawUrl)))
            context.startActivity(browserIntent)
        } catch (_: Exception) {
            Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
        }
    }

    fun openInCustomTabs(rawUrl: String) {
        try {
            val normalized = normalizeUrl(rawUrl)
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabsIntent.launchUrl(context, Uri.parse(normalized))
        } catch (_: Exception) {
            openExternalUrl(rawUrl)
        }
    }

    fun openSmartMedia(item: MediaSourceItem, preferApp: Boolean = true) {
        incrementOpenCount(item.id)
        val pkg = item.androidPackage
        if (preferApp && !pkg.isNullOrBlank()) {
            try {
                val launch = context.packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    context.startActivity(launch)
                    return
                }
            } catch (_: Exception) {
            }
        }
        openInCustomTabs(item.url)
    }

    fun isPackageInstalled(pkg: String?): Boolean {
        if (pkg.isNullOrBlank()) return false
        return try {
            context.packageManager.getLaunchIntentForPackage(pkg) != null
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(txt: String, label: String = "Bağlantı kopyalandı") {
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Medya Hub", txt))
            Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
        }
    }

    fun shareText(txt: String) {
        try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, txt)
            }
            context.startActivity(Intent.createChooser(send, "Medya Hub Paylaş"))
        } catch (_: Exception) {
        }
    }

    fun sendSupportWhatsApp(message: String) {
        val waUrl = "https://wa.me/$SUPPORT_WHATSAPP_WA_ME?text=${Uri.encode(message)}"
        openExternalUrl(waUrl)
    }

    fun sendSupportEmail(subject: String, body: String) {
        try {
            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$SUPPORT_EMAIL")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            context.startActivity(Intent.createChooser(mailIntent, "E-posta ile Gönder"))
        } catch (_: Exception) {
            copyToClipboard(SUPPORT_EMAIL, "E-posta kopyalandı: $SUPPORT_EMAIL")
        }
    }

    fun openGoogleReviewsWithComment(comment: String, rating: Int) {
        val fullComment = "($rating/5 ★) $comment"
        copyToClipboard(fullComment, "Yorumunuz kopyalandı! Açılan Google sayfasında yapıştırıp yayınlayabilirsiniz.")
        val target = googleReviewUrl.trim().ifBlank { DEFAULT_GOOGLE_REVIEW_URL }
        openExternalUrl(target)
    }

    fun triggerUpdateCheck() {
        showUpdateDialog = true
        isCheckingUpdate = true
        coroutineScope.launch {
            releaseInfo = checkLatestGithubRelease(GITHUB_REPO, CURRENT_APP_VERSION)
            isCheckingUpdate = false
        }
    }

    fun requestHeadlineSummary(headline: RssHeadlineItem) {
        if (apiKey.isBlank()) {
            Toast.makeText(context, "Özet için önce ayarlardan Gemini API anahtarı girin", Toast.LENGTH_SHORT).show()
            showSettings = true
            return
        }
        summarizingHeadline = headline
        summaryResult = ""
        isSummarizing = true
        coroutineScope.launch {
            summaryResult = summarizeHeadlineWithGemini(apiKey, headline)
            isSummarizing = false
        }
    }

    val latestBySource = remember(headlines) {
        headlines.groupBy { it.sourceId }.mapValues { it.value.firstOrNull() }
    }

    val topUsedCategories = remember(sources, categories) {
        val usageMap = sources.groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.openCount } }
        categories.sortedByDescending { usageMap[it] ?: 0 }
    }

    val quickCategoryTabs = remember(pinnedTabCategories, categories) {
        pinnedTabCategories.filter { it in categories }
    }

    val updateAvailable = releaseInfo?.hasUpdate == true
    val totalDailyNotifs = scheduledRules.filter { it.enabled }.sumOf { it.times.size }

    Scaffold(
        containerColor = themeStyle.bg,
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Medya Hub v$CURRENT_APP_VERSION",
                            color = themeStyle.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${sources.size} Akış • ${broadcasts.size} Yayın",
                            color = themeStyle.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSupportDialog = true }) {
                        Icon(Icons.Default.Favorite, contentDescription = "Destek & Google Yorum", tint = Color(0xFFEF4444))
                    }
                    IconButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showScheduleDialog = true
                    }) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = "Bildirim & Test Programla",
                            tint = if (totalDailyNotifs > 0) Color(0xFFF59E0B) else themeStyle.textSecondary
                        )
                    }
                    Box {
                        IconButton(onClick = { showTopOverflowMenu = true }) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = "Diğer Seçenekler",
                                tint = if (updateAvailable) Color(0xFF16A34A) else themeStyle.primary
                            )
                        }
                        DropdownMenu(
                            expanded = showTopOverflowMenu,
                            onDismissRequest = { showTopOverflowMenu = false },
                            modifier = Modifier.background(themeStyle.card)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (updateAvailable) "Güncelleme Mevcut!" else "Güncelleme Kontrolü",
                                        color = if (updateAvailable) Color(0xFF16A34A) else themeStyle.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (updateAvailable) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.SystemUpdate,
                                        null,
                                        tint = if (updateAvailable) Color(0xFF16A34A) else themeStyle.primary
                                    )
                                },
                                onClick = {
                                    showTopOverflowMenu = false
                                    triggerUpdateCheck()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Arayüz Teması", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Palette, null, tint = Color(0xFFEC4899)) },
                                onClick = {
                                    showTopOverflowMenu = false
                                    showThemeDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Kategoriler", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Category, null, tint = Color(0xFF8B5CF6)) },
                                onClick = {
                                    showTopOverflowMenu = false
                                    showCategoryDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("JSON Yedekle", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Backup, null, tint = Color(0xFF16A34A)) },
                                onClick = {
                                    showTopOverflowMenu = false
                                    showBackupDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Ayarlar & Hakkında", color = themeStyle.textPrimary, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.Settings, null, tint = themeStyle.primary) },
                                onClick = {
                                    showTopOverflowMenu = false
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
                    label = { Text("Akış", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        if (headlines.isEmpty()) refreshHeadlines(sources)
                    },
                    icon = { Icon(Icons.Default.RssFeed, null) },
                    label = { Text("Manşetler", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.LiveTv, null) },
                    label = { Text("Canlı TV", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Bookmark, null) },
                    label = { Text("Kaydedilen", fontSize = 10.sp) }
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
                        placeholder = { Text("Spor, haber, AUZEF, teknoloji veya site ara...", color = themeStyle.textSecondary, fontSize = 13.sp) },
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
                            MediaSourceCard(
                                item = item,
                                latestHeadline = latestBySource[item.id],
                                themeStyle = themeStyle,
                                appInstalled = isPackageInstalled(item.androidPackage),
                                onOpenPrimary = { openSmartMedia(item, preferApp = true) },
                                onOpenWeb = {
                                    incrementOpenCount(item.id)
                                    openInCustomTabs(item.url)
                                },
                                onOpenHeadline = { url ->
                                    incrementOpenCount(item.id)
                                    openInCustomTabs(url)
                                },
                                onShowSourceFeed = {
                                    rssSourceFilter = item.title
                                    rssCategoryFilter = "Tümü"
                                    selectedTab = 1
                                },
                                onTogglePin = {
                                    updateSources(
                                        sources.map { if (it.id == item.id) it.copy(isPinned = !it.isPinned) else it }
                                    )
                                },
                                onToggleFavorite = {
                                    updateSources(
                                        sources.map { if (it.id == item.id) it.copy(isFavorite = !it.isFavorite) else it }
                                    )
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
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Canlı RSS Haber & Spor Manşetleri", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${headlines.size} canlı başlık • Günlük $totalDailyNotifs bildirim", color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                        IconButton(onClick = { showScheduleDialog = true }) {
                            Icon(Icons.Default.AccessTime, "Saat Programla", tint = Color(0xFFF59E0B))
                        }
                        Button(
                            onClick = { refreshHeadlines(sources) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Yenile", fontSize = 11.sp)
                        }
                    }

                    OutlinedTextField(
                        value = rssSearchQuery,
                        onValueChange = { rssSearchQuery = it },
                        placeholder = { Text("Manşet başlıklarında ara...", color = themeStyle.textSecondary, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = themeStyle.textSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (isLoadingRss) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    val rssSources = remember(sources) { sources.filter { it.rssUrl.isNotBlank() } }

                    CategoryDropdownBar(
                        selectedCategory = rssCategoryFilter,
                        allCategories = topUsedCategories,
                        pinnedTabCategories = quickCategoryTabs,
                        themeStyle = themeStyle,
                        onSelectCategory = {
                            rssCategoryFilter = it
                            rssSourceFilter = "Tümü"
                        },
                        onTogglePinTab = { togglePinnedCategoryTab(it) }
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = rssSourceFilter == "Tümü" && rssCategoryFilter == "Tümü" && rssSearchQuery.isBlank(),
                                onClick = {
                                    rssSourceFilter = "Tümü"
                                    rssCategoryFilter = "Tümü"
                                    rssSearchQuery = ""
                                },
                                label = { Text("Tüm Kaynaklar", fontSize = 10.sp) }
                            )
                        }
                        items(rssSources) { src ->
                            FilterChip(
                                selected = rssSourceFilter == src.title,
                                onClick = {
                                    rssSourceFilter = if (rssSourceFilter == src.title) "Tümü" else src.title
                                },
                                label = { Text(src.title, fontSize = 10.sp) }
                            )
                        }
                    }

                    val visibleHeadlines = remember(headlines, rssCategoryFilter, rssSourceFilter, rssSearchQuery) {
                        headlines.filter { h ->
                            val catOk = rssCategoryFilter == "Tümü" || h.category == rssCategoryFilter
                            val srcOk = rssSourceFilter == "Tümü" || h.sourceTitle == rssSourceFilter
                            val qOk = rssSearchQuery.isBlank() ||
                                h.title.contains(rssSearchQuery, true) ||
                                h.sourceTitle.contains(rssSearchQuery, true)
                            catOk && srcOk && qOk
                        }
                    }

                    if (!isLoadingRss && visibleHeadlines.isEmpty()) {
                        Surface(
                            color = themeStyle.card,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Eşleşen manşet bulunamadı", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Tüm Kaynaklar seçeneğine basabilir veya Yenile ile güncel başlıkları çekebilirsiniz.", color = themeStyle.textSecondary, fontSize = 12.sp)
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(visibleHeadlines, key = { it.id }) { h ->
                                val isSaved = readingList.any { it.link == h.link }
                                Surface(
                                    color = themeStyle.card,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))
                                        .clickable {
                                            incrementOpenCount(h.sourceId)
                                            openInCustomTabs(h.link)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            val accent = colorForCategory(h.category, h.link)
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(accent.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconForCategory(h.category, h.link),
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "${h.sourceTitle} • ${h.category}",
                                                        color = accent,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (h.pubDate.isNotBlank()) {
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(h.pubDate, color = themeStyle.textSecondary, fontSize = 10.sp)
                                                    }
                                                }
                                                Text(
                                                    text = h.title,
                                                    color = themeStyle.textPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (isSaved) {
                                                        updateReadingList(readingList.filterNot { it.link == h.link })
                                                        Toast.makeText(context, "Okuma listesinden çıkarıldı", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        updateReadingList(listOf(h) + readingList)
                                                        Toast.makeText(context, "Okuma listesine kaydedildi", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    if (isSaved) Icons.Default.BookmarkAdded else Icons.Default.BookmarkAdd,
                                                    null,
                                                    tint = if (isSaved) Color(0xFF16A34A) else themeStyle.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (isSaved) "Listede" else "Sonra Oku", fontSize = 10.sp)
                                            }
                                            OutlinedButton(
                                                onClick = { requestHeadlineSummary(h) },
                                                modifier = Modifier.weight(1f),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.Summarize, null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("AI Özet", fontSize = 10.sp)
                                            }
                                            IconButton(
                                                onClick = { shareText("${h.title}\n${h.link}") },
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Icon(Icons.Default.Share, "Paylaş", tint = themeStyle.textSecondary, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Canlı TV & Radyo Yayınları", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Tek dokunuşla resmi canlı TV veya radyo akışını başlatın.", color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { showAddLiveDialog = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kanal Ekle", fontSize = 11.sp)
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tümü", "TV", "Radyo").forEach { t ->
                            FilterChip(
                                selected = liveTypeFilter == t,
                                onClick = { liveTypeFilter = t },
                                label = { Text(t, fontSize = 11.sp) }
                            )
                        }
                    }

                    val filteredBroadcasts = remember(broadcasts, liveTypeFilter) {
                        broadcasts.filter { liveTypeFilter == "Tümü" || it.type.equals(liveTypeFilter, true) }
                    }

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredBroadcasts, key = { it.id }) { ch ->
                            val isRadio = ch.type.equals("Radyo", true)
                            val accent = if (isRadio) Color(0xFFEC4899) else Color(0xFF0EA5E9)
                            Surface(
                                color = themeStyle.card,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))
                                    .clickable { openInCustomTabs(ch.streamUrl) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isRadio) Icons.Default.Radio else Icons.Default.LiveTv,
                                            contentDescription = ch.type,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(ch.title, color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("${ch.type} • ${ch.category} • ${ch.note}", color = themeStyle.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Button(
                                        onClick = { openInCustomTabs(ch.streamUrl) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(if (isRadio) "Dinle" else "İzle", fontSize = 11.sp)
                                    }
                                    if (ch.id.startsWith("custom_live_")) {
                                        IconButton(onClick = { updateBroadcasts(broadcasts.filterNot { it.id == ch.id }) }) {
                                            Icon(Icons.Default.Delete, "Sil", tint = themeStyle.textSecondary)
                                        }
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
                    if (readingList.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Sonra Oku Listesi (${readingList.size})", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { updateReadingList(emptyList()) }) {
                                Text("Tümünü Temizle", fontSize = 11.sp, color = Color(0xFFEF4444))
                            }
                        }
                        readingList.forEach { savedItem ->
                            Surface(
                                color = themeStyle.altCard,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, themeStyle.primary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .clickable { openInCustomTabs(savedItem.link) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${savedItem.sourceTitle} • ${savedItem.category}", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(savedItem.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { requestHeadlineSummary(savedItem) }) {
                                        Icon(Icons.Default.Summarize, "Özetle", tint = Color(0xFF8B5CF6))
                                    }
                                    IconButton(onClick = {
                                        updateReadingList(readingList.filterNot { it.link == savedItem.link })
                                    }) {
                                        Icon(Icons.Default.Delete, "Sil", tint = themeStyle.textSecondary)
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
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Yeni Site / RSS Akışı Ekle", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TextButton(onClick = { showCategoryDialog = true }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)) {
                                    Text("+ Yeni Kategori", fontSize = 11.sp)
                                }
                            }
                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                label = { Text("Kaynak Adı") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Kategori Seçin:", color = themeStyle.textSecondary, fontSize = 11.sp)
                            LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = newCategory == cat,
                                        onClick = { newCategory = cat },
                                        label = { Text(cat, fontSize = 11.sp) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = newUrl,
                                onValueChange = { newUrl = it },
                                label = { Text("Web Adresi (https://...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newRssUrl,
                                onValueChange = { newRssUrl = it },
                                label = { Text("RSS Feed Adresi (İsteğe Bağlı)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newNote,
                                onValueChange = { newNote = it },
                                label = { Text("Kısa Not (İsteğe Bağlı)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val cleanUrl = normalizeUrl(newUrl.trim())
                                    if (cleanUrl.length < 8) {
                                        Toast.makeText(context, "Geçerli bir adres girin", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    val cleanRss = if (newRssUrl.isBlank()) "" else normalizeUrl(newRssUrl.trim())
                                    val title = newTitle.trim().ifBlank { Uri.parse(cleanUrl).host ?: "Yeni Site" }
                                    val item = MediaSourceItem(
                                        id = "custom_${System.currentTimeMillis()}",
                                        title = title,
                                        category = newCategory,
                                        url = cleanUrl,
                                        note = newNote.trim().ifBlank { "$newCategory kaynağı" },
                                        isFavorite = true,
                                        isPinned = true,
                                        rssUrl = cleanRss
                                    )
                                    val nextList = listOf(item) + sources
                                    updateSources(nextList)
                                    if (cleanRss.isNotBlank()) refreshHeadlines(nextList)
                                    newTitle = ""
                                    newUrl = ""
                                    newRssUrl = ""
                                    newNote = ""
                                    Toast.makeText(context, "$newCategory kategorisine eklendi", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Seçili Kategoriye ve Favorilere Ekle")
                            }
                        }
                    }

                    val favs = sources.filter { it.isFavorite }
                    Text("Favori Siteler (${favs.size})", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    favs.forEach { item ->
                        Surface(
                            color = themeStyle.card,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SourceVisualBadge(item = item, sizeDp = 36)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${item.category} • ${item.url}", color = themeStyle.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = { openSmartMedia(item, preferApp = true) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Aç", fontSize = 11.sp)
                                }
                                IconButton(
                                    onClick = { deleteSourceItem(item) }
                                ) {
                                    Icon(Icons.Default.Delete, "Sil", tint = themeStyle.textSecondary)
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showSupportDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Favorite, null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Destek, Google Yorum & İletişim")
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = COPYRIGHT_TEXT,
                        color = themeStyle.textSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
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
                            Text("Gemini ile Faydalı Site Bul", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Hedef kategoriyi seçin ve aradığınız konuyu yazın:", color = themeStyle.textSecondary, fontSize = 12.sp)
                            LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = aiCategory == cat,
                                        onClick = { aiCategory = cat },
                                        label = { Text(cat, fontSize = 11.sp) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = aiPrompt,
                                onValueChange = { aiPrompt = it },
                                placeholder = { Text("Örn: tarih arşivi veya canlı basketbol istatistik", color = themeStyle.textSecondary, fontSize = 12.sp) },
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
                                        aiSuggestions = fetchAiMediaSuggestions(apiKey, aiPrompt.trim(), aiCategory)
                                        isSearchingAi = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Öneri Getir ($aiCategory)")
                            }
                        }
                    }

                    if (isSearchingAi) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    aiSuggestions.forEach { sug ->
                        Surface(
                            color = themeStyle.altCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.primary, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SourceVisualBadge(item = sug, sizeDp = 34)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(sug.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("${sug.category} • ${sug.url}", color = themeStyle.primary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Text(sug.note, color = themeStyle.textSecondary, fontSize = 11.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val saved = sug.copy(id = "ai_${System.currentTimeMillis()}", isFavorite = true, isPinned = true)
                                            updateSources(listOf(saved) + sources)
                                            Toast.makeText(context, "${sug.category} akışına eklendi", Toast.LENGTH_SHORT).show()
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Akışa Ekle", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { openInCustomTabs(sug.url) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Aç", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Destek, Özellik Özeti, Google Yorum & İletişim Penceresi
    if (showSupportDialog) {
        var userFeedbackText by remember { mutableStateOf("") }
        var selectedRating by remember { mutableIntStateOf(5) }
        var dontAutoShowAgain by remember {
            mutableStateOf(prefs.getBoolean("support_welcome_seen_v30", false))
        }

        fun closeSupportDialog() {
            prefs.edit().putBoolean("support_welcome_seen_v30", dontAutoShowAgain).apply()
            showSupportDialog = false
        }

        AlertDialog(
            onDismissRequest = { closeSupportDialog() },
            containerColor = themeStyle.card,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, null, tint = Color(0xFFEF4444), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Medya Hub & Destek", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = themeStyle.altCard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Uygulama Özellikleri Özeti", color = themeStyle.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("• Canlı RSS Manşetler: Haber, spor, ekonomi ve teknoloji akışları + Gemini AI özet", color = themeStyle.textPrimary, fontSize = 11.sp)
                            Text("• Canlı TV & Radyo: Ulusal ve spor TV kanalları ile popüler radyolar tek dokunuşta", color = themeStyle.textPrimary, fontSize = 11.sp)
                            Text("• Akıllı Bildirim & Sınav Modu: Çoklu saatlerde test sorusu, özel not ve manşet bildirimleri", color = themeStyle.textPrimary, fontSize = 11.sp)
                            Text("• Ücretsiz & Reklamsız: JSON yedekleme ve özelleştirilebilir temalar", color = themeStyle.textPrimary, fontSize = 11.sp)
                        }
                    }

                    Surface(
                        color = Color(0xFF16A34A).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF16A34A).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Destek & Katkı", color = Color(0xFF16A34A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Medya Hub ücretsiz ve reklamsız sunulmaktadır. Uygulamayı paylaşarak, Google yorum bırakarak veya geliştiriciyle iletişime geçerek destek olabilirsiniz.",
                                color = themeStyle.textPrimary,
                                fontSize = 11.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        shareText("Medya Hub v$CURRENT_APP_VERSION - Canlı TV, Radyo, RSS Haberler ve Akıllı Test Bildirimleri! https://ozzasci.github.io/MediaHub/")
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Share, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Paylaş", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        sendSupportWhatsApp("Merhaba, Medya Hub v$CURRENT_APP_VERSION uygulaması için destek olmak istiyorum.")
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Favorite, null, tint = Color(0xFFEF4444), modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Destek Ol", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Text("Yorum Yap & Google'da Yayınla:", color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            FilterChip(
                                selected = selectedRating == star,
                                onClick = { selectedRating = star },
                                label = { Text("$star ★", fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = userFeedbackText,
                        onValueChange = { userFeedbackText = it },
                        label = { Text("Yorumunuz veya öneriniz") },
                        placeholder = { Text("Görüş veya kanal önerinizi yazın...", fontSize = 11.sp) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val comment = userFeedbackText.trim().ifBlank { "Medya Hub uygulamasını çok beğendim, harika bir uygulama!" }
                            openGoogleReviewsWithComment(comment, selectedRating)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4335)),
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.RateReview, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Google Yorumlarda Yayınla (Kopyala & Aç)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val comment = userFeedbackText.trim().ifBlank { "Uygulamayı beğendim, teşekkürler!" }
                                sendSupportWhatsApp("Medya Hub v$CURRENT_APP_VERSION Yorum ($selectedRating/5 Yıldız):\n$comment")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Send, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("WhatsApp", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val comment = userFeedbackText.trim().ifBlank { "Uygulamayı beğendim, teşekkürler!" }
                                sendSupportEmail(
                                    "Medya Hub v$CURRENT_APP_VERSION Yorum & Destek",
                                    "Puan: $selectedRating/5 Yıldız\n\n$comment"
                                )
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Email, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("E-posta", fontSize = 11.sp)
                        }
                    }

                    Surface(
                        color = themeStyle.bg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("İletişim Bilgileri:", color = themeStyle.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { sendSupportWhatsApp("Merhaba, Medya Hub hakkında yazıyorum.") },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("WhatsApp: $SUPPORT_WHATSAPP_DISPLAY", color = Color(0xFF16A34A), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "WhatsApp Kopyala",
                                    tint = themeStyle.textSecondary,
                                    modifier = Modifier.size(15.dp).clickable { copyToClipboard(SUPPORT_WHATSAPP_DISPLAY, "WhatsApp numarası kopyalandı") }
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { sendSupportEmail("Medya Hub Destek", "Merhaba,\n\n") },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("E-posta: $SUPPORT_EMAIL", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "E-posta Kopyala",
                                    tint = themeStyle.textSecondary,
                                    modifier = Modifier.size(15.dp).clickable { copyToClipboard(SUPPORT_EMAIL, "E-posta adresi kopyalandı") }
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Açılışta bir daha gösterme", color = themeStyle.textSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = dontAutoShowAgain,
                            onCheckedChange = { dontAutoShowAgain = it }
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { closeSupportDialog() }) {
                    Text("Uygulamaya Geç")
                }
            }
        )
    }

    activeQuizSession?.let { session ->
        if (session.isFinished) {
            val total = session.questions.size.coerceAtLeast(1)
            val score = (session.correctCount * 100) / total
            val gradeText = when {
                score >= 85 -> "Mükemmel! Sınava hazırsın."
                score >= 70 -> "İyi sonuç, yanlışlara göz atman yeterli."
                score >= 50 -> "Orta düzey, yanlış tekrarını mutlaka çöz."
                else -> "Konu tekrarı ve yanlış çözümü önerilir."
            }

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
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = themeStyle.altCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.primary, RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Başarı Puanı", color = themeStyle.textSecondary, fontSize = 12.sp)
                                Text("$score / 100", color = themeStyle.primary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                Text(gradeText, color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = Color(0xFF16A34A).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${session.correctCount}", color = Color(0xFF16A34A), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("Doğru", color = themeStyle.textSecondary, fontSize = 11.sp)
                                }
                            }
                            Surface(
                                color = Color(0xFFEF4444).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${session.wrongCount}", color = Color(0xFFEF4444), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("Yanlış", color = themeStyle.textSecondary, fontSize = 11.sp)
                                }
                            }
                            Surface(
                                color = themeStyle.altCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$total", color = themeStyle.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("Toplam", color = themeStyle.textSecondary, fontSize = 11.sp)
                                }
                            }
                        }

                        if (session.wrongQuestionsInSession.isNotEmpty()) {
                            Text(
                                "${session.wrongQuestionsInSession.size} yanlış soru tekrar havuzuna kaydedildi.",
                                color = Color(0xFFF59E0B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                confirmButton = {
                    if (session.wrongQuestionsInSession.isNotEmpty()) {
                        Button(onClick = {
                            activeQuizSession = QuizSessionState(
                                title = "Yanlışları Tekrar Çöz (${session.wrongQuestionsInSession.size} Soru)",
                                questions = session.wrongQuestionsInSession.shuffled(),
                                currentIndex = 0
                            )
                        }) {
                            Text("Yanlışları Tekrar Çöz")
                        }
                    } else {
                        Button(onClick = { activeQuizSession = null }) {
                            Text("Tamam")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeQuizSession = null }) { Text("Kapat", color = themeStyle.textSecondary) }
                }
            )
        } else {
            val q = session.questions[session.currentIndex]
            var selectedOption by remember(session.currentIndex, q.id) { mutableIntStateOf(-1) }
            val letters = listOf("A", "B", "C", "D", "E")
            val isLastQuestion = session.currentIndex >= session.questions.lastIndex

            AlertDialog(
                onDismissRequest = { activeQuizSession = null },
                containerColor = themeStyle.card,
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Quiz, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Soru ${session.currentIndex + 1}/${session.questions.size} • D:${session.correctCount} Y:${session.wrongCount}",
                                color = themeStyle.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(q.subject, color = themeStyle.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { (session.currentIndex + 1).toFloat() / session.questions.size.toFloat() },
                            modifier = Modifier.fillMaxWidth()
                        )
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
                            val borderTint = when {
                                selectedOption == -1 -> themeStyle.border
                                isCorrect -> Color(0xFF16A34A)
                                isPicked && !isCorrect -> Color(0xFFEF4444)
                                else -> themeStyle.border
                            }

                            Surface(
                                color = bgTint,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, borderTint, RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (selectedOption == -1) {
                                            selectedOption = idx
                                            val answeredCorrect = idx == q.correctIndex
                                            markQuestionResult(q.id, answeredCorrect)
                                            activeQuizSession = session.copy(
                                                correctCount = session.correctCount + if (answeredCorrect) 1 else 0,
                                                wrongCount = session.wrongCount + if (!answeredCorrect) 1 else 0,
                                                wrongQuestionsInSession = if (!answeredCorrect && session.wrongQuestionsInSession.none { it.id == q.id }) {
                                                    session.wrongQuestionsInSession + q
                                                } else {
                                                    session.wrongQuestionsInSession
                                                }
                                            )
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${letters.getOrElse(idx) { "${idx + 1}" }})",
                                        color = themeStyle.primary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(optText, color = themeStyle.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    if (selectedOption != -1 && isCorrect) {
                                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        if (selectedOption != -1 && q.explanation.isNotBlank()) {
                            Surface(
                                color = themeStyle.bg,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = q.explanation,
                                    color = themeStyle.textSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (isLastQuestion) {
                            activeQuizSession = session.copy(isFinished = true)
                        } else {
                            activeQuizSession = session.copy(currentIndex = session.currentIndex + 1)
                        }
                    }) {
                        Text(if (isLastQuestion) "Testi Bitir & Puanı Gör" else "Sonraki Soru")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activeQuizSession = session.copy(isFinished = true)
                    }) {
                        Text("Puanla", color = themeStyle.textSecondary)
                    }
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

        var qSubject by remember { mutableStateOf("AUZEF Tarih") }
        var qText by remember { mutableStateOf("") }
        var optA by remember { mutableStateOf("") }
        var optB by remember { mutableStateOf("") }
        var optC by remember { mutableStateOf("") }
        var optD by remember { mutableStateOf("") }
        var optE by remember { mutableStateOf("") }
        var correctIdx by remember { mutableIntStateOf(0) }
        var qExplanation by remember { mutableStateOf("") }
        var bulkQuizJson by remember { mutableStateOf("") }
        var showAddQuestionForm by remember { mutableStateOf(false) }

        val exactAlarmAllowed = canUseExactAlarms(context)

        val dayOptions = listOf(
            Calendar.MONDAY to "Pzt",
            Calendar.TUESDAY to "Sal",
            Calendar.WEDNESDAY to "Çar",
            Calendar.THURSDAY to "Per",
            Calendar.FRIDAY to "Cum",
            Calendar.SATURDAY to "Cmt",
            Calendar.SUNDAY to "Paz"
        )

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Çoklu Saatli Bildirim & Test Programla", color = themeStyle.textPrimary, fontSize = 15.sp) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!exactAlarmAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Surface(
                            color = Color(0xFFF59E0B).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Tam saatli alarm izni kapalı; Android gün içi saatleri birleştirebilir.",
                                    color = themeStyle.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedButton(
                                    onClick = { openExactAlarmSettings(context) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("Tam Saatli Alarm İzni Ver", fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Text("Bildirim Türü:", color = themeStyle.textSecondary, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = ruleMode == "QUIZ", onClick = { ruleMode = "QUIZ" }, label = { Text("Test Sorusu", fontSize = 11.sp) })
                        FilterChip(selected = ruleMode == "NOTE", onClick = { ruleMode = "NOTE" }, label = { Text("Özel Not", fontSize = 11.sp) })
                        FilterChip(selected = ruleMode == "RSS", onClick = { ruleMode = "RSS" }, label = { Text("Manşet", fontSize = 11.sp) })
                    }

                    OutlinedTextField(
                        value = newRuleLabel,
                        onValueChange = { newRuleLabel = it },
                        label = { Text("Hatırlatma Başlığı") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Surface(
                        color = themeStyle.bg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Bildirim Saatleri (${timeSlots.size} kez/gün):", color = themeStyle.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                OutlinedButton(
                                    onClick = {
                                        TimePickerDialog(
                                            context,
                                            { _, h, m ->
                                                val formatted = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                                                if (formatted !in timeSlots) {
                                                    timeSlots = (timeSlots + formatted).sorted()
                                                }
                                            },
                                            12,
                                            0,
                                            true
                                        ).show()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Saat Ekle", fontSize = 10.sp)
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(timeSlots) { slot ->
                                    Surface(
                                        color = themeStyle.primary.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.border(1.dp, themeStyle.primary, RoundedCornerShape(8.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(slot, color = themeStyle.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            if (timeSlots.size > 1) {
                                                Spacer(Modifier.width(4.dp))
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Saati Kaldır",
                                                    tint = themeStyle.primary,
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clickable { timeSlots = timeSlots.filterNot { it == slot } }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                item {
                                    FilterChip(
                                        selected = false,
                                        onClick = { timeSlots = listOf("09:00", "11:00", "13:00", "15:00", "17:00", "19:00", "21:00") },
                                        label = { Text("2 Saatte Bir (7x)", fontSize = 10.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = false,
                                        onClick = { timeSlots = listOf("10:00", "14:00", "18:00", "22:00") },
                                        label = { Text("Günde 4 Kez", fontSize = 10.sp) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = false,
                                        onClick = { timeSlots = listOf("09:30", "20:30") },
                                        label = { Text("Sabah & Akşam", fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }

                    Text("Günler (Boş bırakılırsa Her Gün):", color = themeStyle.textSecondary, fontSize = 11.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(dayOptions) { (dayVal, dayName) ->
                            val isSel = dayVal in selectedDays
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedDays = if (isSel) selectedDays - dayVal else selectedDays + dayVal
                                },
                                label = { Text(dayName, fontSize = 10.sp) }
                            )
                        }
                    }

                    when (ruleMode) {
                        "QUIZ" -> {
                            Surface(
                                color = themeStyle.altCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.primary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Havuz: ${quizBank.size} Soru • Yanlışlar: ${wrongQuestionIds.size}", color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Soru Seçim Yöntemi:", color = themeStyle.textSecondary, fontSize = 11.sp)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        item {
                                            FilterChip(
                                                selected = quizStrategy == "FIVE_PER_COURSE",
                                                onClick = { quizStrategy = "FIVE_PER_COURSE" },
                                                label = { Text("Her Dersten 5 Soru", fontSize = 10.sp) }
                                            )
                                        }
                                        item {
                                            FilterChip(
                                                selected = quizStrategy == "RANDOM",
                                                onClick = { quizStrategy = "RANDOM" },
                                                label = { Text("Rastgele Karışık", fontSize = 10.sp) }
                                            )
                                        }
                                        item {
                                            FilterChip(
                                                selected = quizStrategy == "WRONG_ONLY",
                                                onClick = { quizStrategy = "WRONG_ONLY" },
                                                label = { Text("Yanlış Tekrarı (${wrongQuestionIds.size})", fontSize = 10.sp) }
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            quizFilePickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("JSON Dosyası Seç ve Yükle", fontSize = 11.sp)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { showAddQuestionForm = !showAddQuestionForm },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Text(if (showAddQuestionForm) "Formu Gizle" else "+ Manuel Soru", fontSize = 10.sp)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val built = buildQuizSession(quizBank, wrongQuestionIds, quizStrategy)
                                                if (built != null) {
                                                    showScheduleDialog = false
                                                    activeQuizSession = built
                                                } else {
                                                    Toast.makeText(context, "Bu mod için uygun soru bulunamadı", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Text("Şimdi Testi Başlat", fontSize = 10.sp)
                                        }
                                    }

                                    if (showAddQuestionForm) {
                                        OutlinedTextField(value = qSubject, onValueChange = { qSubject = it }, label = { Text("Ders / Konu") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Soru Metni") }, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("A Şıkkı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("B Şıkkı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("C Şıkkı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("D Şıkkı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        OutlinedTextField(value = optE, onValueChange = { optE = it }, label = { Text("E Şıkkı (İsteğe Bağlı)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Doğru:", color = themeStyle.textSecondary, fontSize = 11.sp)
                                            listOf("A", "B", "C", "D", "E").forEachIndexed { i, l ->
                                                FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text(l, fontSize = 10.sp) })
                                            }
                                        }
                                        OutlinedTextField(value = qExplanation, onValueChange = { qExplanation = it }, label = { Text("Kısa Açıklama (İsteğe Bağlı)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                        Button(
                                            onClick = {
                                                if (qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                                                    val opts = listOf(optA, optB, optC, optD, optE).map { it.trim() }.filter { it.isNotBlank() }
                                                    val newQ = QuizQuestionItem(
                                                        id = "q_${System.currentTimeMillis()}",
                                                        subject = qSubject.trim().ifBlank { "AUZEF" },
                                                        question = qText.trim(),
                                                        options = opts,
                                                        correctIndex = correctIdx.coerceIn(0, opts.lastIndex),
                                                        explanation = qExplanation.trim()
                                                    )
                                                    updateQuizBank(listOf(newQ) + quizBank)
                                                    qText = ""
                                                    optA = ""
                                                    optB = ""
                                                    optC = ""
                                                    optD = ""
                                                    optE = ""
                                                    qExplanation = ""
                                                    Toast.makeText(context, "Soru havuza eklendi", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Soruyu Havuza Kaydet", fontSize = 11.sp)
                                        }

                                        OutlinedTextField(
                                            value = bulkQuizJson,
                                            onValueChange = { bulkQuizJson = it },
                                            label = { Text("Kısa JSON Metni Yapıştır") },
                                            maxLines = 3,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                val imported = parseQuizBankJson(bulkQuizJson)
                                                if (imported.isNotEmpty()) {
                                                    updateQuizBank(imported + quizBank)
                                                    bulkQuizJson = ""
                                                    Toast.makeText(context, "${imported.size} test sorusu eklendi", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, "Geçerli JSON formatı girin", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Metinden İçe Aktar", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                        "NOTE" -> {
                            OutlinedTextField(
                                value = customMsg,
                                onValueChange = { customMsg = it },
                                label = { Text("Hatırlatma Metni") },
                                placeholder = { Text("Örn: AUZEF Sömürgecilik Tarihi 4. Ünite tekrarı", fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        else -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                item {
                                    FilterChip(selected = selectedCat == "Tümü", onClick = { selectedCat = "Tümü" }, label = { Text("Tüm Manşetler", fontSize = 10.sp) })
                                }
                                items(categories) { cat ->
                                    FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat, fontSize = 10.sp) })
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            val rule = ScheduledNotificationRule(
                                id = "rule_${System.currentTimeMillis()}",
                                label = newRuleLabel.trim().ifBlank { "Medya Hub" },
                                times = timeSlots.ifEmpty { listOf("10:00") },
                                daysOfWeek = selectedDays,
                                mode = ruleMode,
                                quizStrategy = quizStrategy,
                                categoryFilter = selectedCat,
                                customMessage = customMsg.trim(),
                                enabled = true
                            )
                            updateScheduledRules(listOf(rule) + scheduledRules)
                            Toast.makeText(
                                context,
                                "Günde ${rule.times.size} saat için programlandı",
                                Toast.LENGTH_SHORT
                            ).show()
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
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            val previewRule = ScheduledNotificationRule(
                                id = "preview_rule",
                                label = newRuleLabel.trim().ifBlank { "Medya Hub" },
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
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Send, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Şimdi Test Bildirimi Gönder", fontSize = 11.sp)
                    }

                    if (scheduledRules.isNotEmpty()) {
                        Text("Kurulu Alarmlar (${scheduledRules.size}):", color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        scheduledRules.forEach { r ->
                            val modeTag = when (r.mode) {
                                "QUIZ" -> when (r.quizStrategy) {
                                    "FIVE_PER_COURSE" -> "Her Dersten 5 Soru"
                                    "WRONG_ONLY" -> "Yanlış Tekrarı"
                                    else -> "Rastgele Soru"
                                }
                                "NOTE" -> "Özel Not"
                                else -> r.categoryFilter
                            }
                            Surface(
                                color = themeStyle.altCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "${r.label} (${r.times.size}x/gün)",
                                            color = themeStyle.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Saatler: ${r.times.joinToString(", ")}",
                                            color = themeStyle.primary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "${formatDaysLabel(r.daysOfWeek)} • $modeTag",
                                            color = themeStyle.textSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Switch(
                                        checked = r.enabled,
                                        onCheckedChange = { checked ->
                                            updateScheduledRules(
                                                scheduledRules.map { if (it.id == r.id) it.copy(enabled = checked) else it }
                                            )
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
                }
            },
            confirmButton = {
                TextButton(onClick = { showScheduleDialog = false }) { Text("Tamam") }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Arayüz Teması Seçin", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeStyle.values().forEach { style ->
                        val selected = style == themeStyle
                        Surface(
                            color = style.bg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) style.primary else style.border,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSelectTheme(style)
                                    showThemeDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(style.primary)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(style.label, color = style.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(if (style.isDark) "Koyu Arayüz" else "Açık Arayüz", color = style.textSecondary, fontSize = 11.sp)
                                }
                                if (selected) {
                                    Text("Aktif", color = style.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Kapat") }
            }
        )
    }

    if (showAddLiveDialog) {
        var chTitle by remember { mutableStateOf("") }
        var chType by remember { mutableStateOf("TV") }
        var chCat by remember { mutableStateOf("Haber") }
        var chUrl by remember { mutableStateOf("") }
        var chNote by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddLiveDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Canlı TV / Radyo Kanalı Ekle", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("TV", "Radyo").forEach { typeOpt ->
                            FilterChip(selected = chType == typeOpt, onClick = { chType = typeOpt }, label = { Text(typeOpt) })
                        }
                    }
                    OutlinedTextField(value = chTitle, onValueChange = { chTitle = it }, label = { Text("Kanal Adı") }, singleLine = true)
                    OutlinedTextField(value = chCat, onValueChange = { chCat = it }, label = { Text("Tür (Haber, Spor, Müzik)") }, singleLine = true)
                    OutlinedTextField(value = chUrl, onValueChange = { chUrl = it }, label = { Text("Canlı Yayın Linki (https://...)") }, singleLine = true)
                    OutlinedTextField(value = chNote, onValueChange = { chNote = it }, label = { Text("Açıklama") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val clean = normalizeUrl(chUrl)
                    if (chTitle.isNotBlank() && clean.length >= 8) {
                        val added = LiveBroadcastItem(
                            id = "custom_live_${System.currentTimeMillis()}",
                            title = chTitle.trim(),
                            type = chType,
                            category = chCat.trim().ifBlank { "Genel" },
                            streamUrl = clean,
                            note = chNote.trim().ifBlank { "Özel canlı yayın" }
                        )
                        updateBroadcasts(listOf(added) + broadcasts)
                        showAddLiveDialog = false
                        Toast.makeText(context, "${added.title} eklendi", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Ekle")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLiveDialog = false }) { Text("İptal", color = themeStyle.textSecondary) }
            }
        )
    }

    summarizingHeadline?.let { target ->
        AlertDialog(
            onDismissRequest = { summarizingHeadline = null },
            containerColor = themeStyle.card,
            title = { Text("Gemini Haber Özeti", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, color = themeStyle.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (isSummarizing) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("Haber içeriği özetleniyor...", color = themeStyle.textSecondary, fontSize = 12.sp)
                    } else {
                        Text(summaryResult, color = themeStyle.textPrimary, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val url = target.link
                    summarizingHeadline = null
                    openInCustomTabs(url)
                }) {
                    Text("Tamamını Oku")
                }
            },
            dismissButton = {
                TextButton(onClick = { summarizingHeadline = null }) { Text("Kapat", color = themeStyle.textSecondary) }
            }
        )
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Uygulama Güncelleme Kontrolü", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mevcut Sürüm: v$CURRENT_APP_VERSION", color = themeStyle.textSecondary, fontSize = 12.sp)
                    if (isCheckingUpdate) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("GitHub Releases kontrol ediliyor...", color = themeStyle.textSecondary, fontSize = 12.sp)
                    } else {
                        val info = releaseInfo
                        if (info == null) {
                            Text("Sürüm bilgisi alınamadı. İnternet bağlantınızı veya GitHub Releases sayfasını kontrol edin.", color = themeStyle.textSecondary, fontSize = 12.sp)
                        } else if (info.hasUpdate) {
                            Text("Yeni Sürüm Bulundu: ${info.releaseTitle} (v${info.latestVersion})", color = Color(0xFF16A34A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("İndirilen .apk dosyasını açtığınızda kayıtlı verileriniz silinmeden doğrudan güncellenir.", color = themeStyle.textSecondary, fontSize = 12.sp)
                        } else {
                            Text("Uygulamanız güncel (v${info.latestVersion}).", color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                val info = releaseInfo
                if (!isCheckingUpdate && info != null) {
                    Button(onClick = {
                        showUpdateDialog = false
                        openExternalUrl(info.downloadUrl)
                    }) {
                        Text(if (info.hasUpdate) "APK Güncellemesini İndir" else "Releases Sayfasını Aç")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateDialog = false }) { Text("Kapat", color = themeStyle.textSecondary) }
            }
        )
    }

    if (showCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Kategorileri & Üst Sekmeleri Yönet", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newCatName,
                            onValueChange = { newCatName = it },
                            label = { Text("Yeni Kategori Adı") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            val trimmed = newCatName.trim()
                            if (trimmed.isNotBlank() && trimmed != "Tümü" && categories.none { it.equals(trimmed, true) }) {
                                updateCategories(categories + trimmed)
                                togglePinnedCategoryTab(trimmed)
                                newCatName = ""
                                Toast.makeText(context, "$trimmed eklendi ve sekmeye sabitlendi", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Text("Ekle")
                        }
                    }
                    Text("Raptiye simgesini kapatarak istemediğiniz sekmeleri üst bardan kaldırabilirsiniz:", color = themeStyle.textSecondary, fontSize = 11.sp)
                    LazyColumn(modifier = Modifier.height(210.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(topUsedCategories) { cat ->
                            val isPinnedTab = cat in quickCategoryTabs
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(iconForCategory(cat, ""), null, tint = colorForCategory(cat, ""), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(cat, color = themeStyle.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = { togglePinnedCategoryTab(cat) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PushPin,
                                        "Üst Sekme Aç/Kapat",
                                        tint = if (isPinnedTab) themeStyle.primary else themeStyle.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (cat !in defaultCategories()) {
                                    IconButton(
                                        onClick = {
                                            val fallback = categories.firstOrNull { it != cat } ?: "Haberler"
                                            updateSources(sources.map { if (it.category == cat) it.copy(category = fallback) else it })
                                            updateCategories(categories.filterNot { it == cat })
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, "Sil", tint = themeStyle.textSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Tamam") }
            }
        )
    }

    if (showSettings) {
        var tempKey by remember { mutableStateOf(apiKey) }
        var tempReviewUrl by remember { mutableStateOf(googleReviewUrl) }
        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = themeStyle.card,
            title = { Text("Ayarlar & Hakkında", color = themeStyle.textPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showSettings = false
                            showSupportDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Favorite, null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Destek, Google Yorum & İletişim")
                    }
                    OutlinedButton(
                        onClick = {
                            showSettings = false
                            showScheduleDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AccessTime, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Çoklu Saatli Bildirim & Testleri Yönet ($totalDailyNotifs/gün)")
                    }
                    OutlinedButton(
                        onClick = {
                            restoreDefaultSources()
                            showSettings = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Silinen Varsayılan Akışları Geri Yükle")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("Otomatik Son Dakika Tarama", color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("30 dakikada bir yeni manşet kontrolü yapar", color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = autoBreakingEnabled,
                            onCheckedChange = { enabled ->
                                autoBreakingEnabled = enabled
                                prefs.edit().putBoolean("breaking_notifications_enabled", enabled).apply()
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        )
                    }
                    OutlinedTextField(
                        value = tempReviewUrl,
                        onValueChange = { tempReviewUrl = it },
                        label = { Text("Google Yorum Sayfası Linki") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempKey,
                        onValueChange = { tempKey = it },
                        label = { Text("Gemini API Anahtarı") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        color = themeStyle.bg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = COPYRIGHT_TEXT,
                            color = themeStyle.textSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim()
                    googleReviewUrl = tempReviewUrl.trim().ifBlank { DEFAULT_GOOGLE_REVIEW_URL }
                    prefs.edit()
                        .putString("gemini_api_key", apiKey)
                        .putString("google_review_url", googleReviewUrl)
                        .apply()
                    showSettings = false
                    Toast.makeText(context, "Kaydedildi", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettings = false }) { Text("İptal", color = themeStyle.textSecondary) }
            }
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
                    Text("Tüm kayıtlı kaynaklarınızı ve favorilerinizi dışa aktarabilir veya yapıştırıp geri yükleyebilirsiniz.", color = themeStyle.textSecondary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { copyToClipboard(serializeMediaSources(sources), "JSON yedeği kopyalandı") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kopyala", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { shareText(serializeMediaSources(sources)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Paylaş", fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        label = { Text("Yedek JSON Yapıştır") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = parseMediaSourcesJson(importJsonText)
                    if (parsed.isEmpty()) {
                        Toast.makeText(context, "Geçerli JSON bulunamadı", Toast.LENGTH_SHORT).show()
                    } else {
                        val importedCats = parsed.map { it.category }.distinct()
                        updateCategories((categories + importedCats).distinct())
                        val deletedIds = prefs.getStringSet("deleted_source_ids", emptySet()) ?: emptySet()
                        updateSources(mergeWithDefaults(parsed, deletedIds))
                        showBackupDialog = false
                        Toast.makeText(context, "${parsed.size} kaynak geri yüklendi", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("İçe Aktar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text("Kapat", color = themeStyle.textSecondary) }
            }
        )
    }

    editingItem?.let { current ->
        var editTitle by remember(current.id) { mutableStateOf(current.title) }
        var editUrl by remember(current.id) { mutableStateOf(current.url) }
        var editRssUrl by remember(current.id) { mutableStateOf(current.rssUrl) }
        var editNote by remember(current.id) { mutableStateOf(current.note) }
        var editCategory by remember(current.id) { mutableStateOf(current.category) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = themeStyle.card,
            title = { Text("Kaynağı Düzenle", color = themeStyle.textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Başlık") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(selected = editCategory == cat, onClick = { editCategory = cat }, label = { Text(cat, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = editUrl, onValueChange = { editUrl = it }, label = { Text("URL") }, singleLine = true)
                    OutlinedTextField(value = editRssUrl, onValueChange = { editRssUrl = it }, label = { Text("RSS Feed URL (İsteğe Bağlı)") }, singleLine = true)
                    OutlinedTextField(value = editNote, onValueChange = { editNote = it }, label = { Text("Not") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanUrl = normalizeUrl(editUrl)
                    val cleanRss = if (editRssUrl.isBlank()) "" else normalizeUrl(editRssUrl)
                    if (cleanUrl.length >= 8 && editTitle.isNotBlank()) {
                        val nextList = sources.map {
                            if (it.id == current.id) {
                                it.copy(
                                    title = editTitle.trim(),
                                    category = editCategory,
                                    url = cleanUrl,
                                    rssUrl = cleanRss,
                                    note = editNote.trim()
                                )
                            } else it
                        }
                        updateSources(nextList)
                        if (cleanRss.isNotBlank()) refreshHeadlines(nextList)
                        editingItem = null
                        Toast.makeText(context, "Güncellendi", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("İptal", color = themeStyle.textSecondary) }
            }
        )
    }
}

private fun defaultQuizQuestions(): List<QuizQuestionItem> = listOf(
    QuizQuestionItem(
        id = "def_q_1",
        subject = "AUZEF Osmanlı Tarihi",
        question = "Osmanlı Devleti'nde Batı tarzında açılan ilk modern askeri teknik okul aşağıdakilerden hangisidir?",
        options = listOf("Hendesehane", "Mekteb-i Mülkiye", "Darülfünun", "Mekteb-i Sultani"),
        correctIndex = 0,
        explanation = "Hendesehane, 1734 yılında I. Mahmud döneminde Humbaracı Ahmed Paşa'nın katkılarıyla Üsküdar'da açılmıştır."
    ),
    QuizQuestionItem(
        id = "def_q_2",
        subject = "AUZEF Sömürgecilik Tarihi",
        question = "Coğrafi Keşifler sonrasında İspanya ve Portekiz arasında dünyayı nüfuz alanlarına bölen 1494 tarihli antlaşma hangisidir?",
        options = listOf("Vestfalya Antlaşması", "Tordesillas Antlaşması", "Utrecht Antlaşması", "Nanking Antlaşması"),
        correctIndex = 1,
        explanation = "1494 Tordesillas Antlaşması ile Papa VI. Alexander arabuluculuğunda yeni keşfedilen topraklar İspanya ve Portekiz arasında paylaştırılmıştır."
    ),
    QuizQuestionItem(
        id = "def_q_3",
        subject = "AUZEF Yakınçağ Tarihi",
        question = "Osmanlı Devleti'nde 1876'da ilan edilen Kanun-i Esasi ile kurulan ilk meclisin iki kanadını oluşturan yapılar hangileridir?",
        options = listOf("Heyet-i Ayan ve Heyet-i Mebusan", "Meclis-i Vala ve Şura-yı Devlet", "Divan-ı Hümayun ve Encümen-i Daniş", "Meclis-i Ali ve Dar-ı Şura"),
        correctIndex = 0,
        explanation = "I. Meşrutiyet parlamentosu (Meclis-i Umumi), padişahın atadığı Heyet-i Ayan ile halkın seçtiği Heyet-i Mebusan'dan oluşuyordu."
    )
)

private fun formatCourseSubject(courseId: String, unit: Int): String {
    val baseName = when (courseId.lowercase()) {
        "gayrimuslimler_20yy" -> "20. yy. Gayrimüslimler"
        "osmanli_1789_1908" -> "Osmanlı Tarihi (1789-1908)"
        "osmanli_iktisat" -> "Osmanlı İktisat Tarihi"
        "osmanli_teskilat_kultur" -> "Osmanlı Teşkilat ve Kültür"
        "somurgecilik_tarihi" -> "Sömürgecilik Tarihi"
        "osmanli_diplomasi" -> "Osmanlı Diplomasi Tarihi"
        else -> courseId.replace("_", " ").replaceFirstChar { it.uppercase() }
    }
    return if (unit > 0) "$baseName (Ünite $unit)" else baseName
}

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

            val rawSubject = o.optString("subject", "").trim()
            val courseId = o.optString("courseId", "").trim()
            val unit = o.optInt("unit", 0)
            val finalSubject = when {
                rawSubject.isNotBlank() -> rawSubject
                courseId.isNotBlank() -> formatCourseSubject(courseId, unit)
                else -> "AUZEF"
            }

            val answerText = o.optString("answer", "").trim()
            val resolvedIndex = if (answerText.isNotBlank()) {
                val exactMatch = opts.indexOfFirst { it.equals(answerText, ignoreCase = true) }
                if (exactMatch >= 0) exactMatch else 0
            } else {
                o.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            }

            QuizQuestionItem(
                id = o.optString("id", "q_${System.currentTimeMillis()}_$i"),
                subject = finalSubject,
                question = o.optString("question", "").trim(),
                options = opts,
                correctIndex = resolvedIndex,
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
            val optsArr = JSONArray()
            q.options.forEach { optsArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", q.id)
                    put("subject", q.subject)
                    put("question", q.question)
                    put("options", optsArr)
                    put("correctIndex", q.correctIndex)
                    put("explanation", q.explanation)
                }
            )
        }
        prefs.edit().putString("quiz_bank_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun loadWrongQuestionIds(prefs: SharedPreferences): Set<String> {
    return prefs.getStringSet("wrong_quiz_question_ids", emptySet()) ?: emptySet()
}

private fun saveWrongQuestionIds(prefs: SharedPreferences, ids: Set<String>) {
    try {
        prefs.edit().putStringSet("wrong_quiz_question_ids", ids).apply()
    } catch (_: Exception) {
    }
}

private fun formatDaysLabel(days: List<Int>): String {
    if (days.isEmpty() || days.size == 7) return "Her Gün"
    val map = mapOf(
        Calendar.MONDAY to "Pzt",
        Calendar.TUESDAY to "Sal",
        Calendar.WEDNESDAY to "Çar",
        Calendar.THURSDAY to "Per",
        Calendar.FRIDAY to "Cum",
        Calendar.SATURDAY to "Cmt",
        Calendar.SUNDAY to "Paz"
    )
    return days.mapNotNull { map[it] }.joinToString(", ")
}

private fun loadScheduledNotificationRules(prefs: SharedPreferences): List<ScheduledNotificationRule> {
    val raw = prefs.getString("scheduled_notification_rules_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val daysArr = o.optJSONArray("days")
            val daysList = if (daysArr != null) {
                List(daysArr.length()) { d -> daysArr.optInt(d) }
            } else {
                emptyList()
            }
            val timesArr = o.optJSONArray("times")
            val timesList = if (timesArr != null && timesArr.length() > 0) {
                List(timesArr.length()) { t -> timesArr.optString(t) }.filter { it.contains(":") }
            } else {
                val legacyH = o.optInt("hour", 9)
                val legacyM = o.optInt("minute", 0)
                listOf(String.format(Locale.getDefault(), "%02d:%02d", legacyH, legacyM))
            }
            ScheduledNotificationRule(
                id = o.optString("id", "rule_$i"),
                label = o.optString("label", "Bildirim"),
                times = timesList.ifEmpty { listOf("09:00") },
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
            val daysArr = JSONArray()
            r.daysOfWeek.forEach { daysArr.put(it) }
            val timesArr = JSONArray()
            r.times.forEach { timesArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("label", r.label)
                    put("times", timesArr)
                    put("days", daysArr)
                    put("mode", r.mode)
                    put("quizStrategy", r.quizStrategy)
                    put("category", r.categoryFilter)
                    put("customMsg", r.customMessage)
                    put("quizId", r.quizQuestionId)
                    put("enabled", r.enabled)
                }
            )
        }
        prefs.edit().putString("scheduled_notification_rules_json", arr.toString()).apply()
    } catch (_: Exception) {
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

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box {
            Surface(
                color = themeStyle.card,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .border(1.dp, themeStyle.primary, RoundedCornerShape(12.dp))
                    .clickable { expanded = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Category, null, tint = themeStyle.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(selectedCategory, color = themeStyle.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, null, tint = themeStyle.primary, modifier = Modifier.size(18.dp))
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(themeStyle.card)
            ) {
                DropdownMenuItem(
                    text = { Text("Tümü (Hepsini Göster)", color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                    onClick = {
                        onSelectCategory("Tümü")
                        expanded = false
                    }
                )
                allCategories.forEach { cat ->
                    val isPinned = cat in pinnedTabCategories
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(cat, color = themeStyle.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                IconButton(
                                    onClick = { onTogglePinTab(cat) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PushPin,
                                        contentDescription = "Sekmeye Ekle/Kaldır",
                                        tint = if (isPinned) themeStyle.primary else themeStyle.textSecondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        },
                        onClick = {
                            onSelectCategory(cat)
                            expanded = false
                        }
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == "Tümü",
                    onClick = { onSelectCategory("Tümü") },
                    label = { Text("Tümü", fontSize = 11.sp) }
                )
            }
            items(pinnedTabCategories, key = { it }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat, fontSize = 11.sp) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Sekmeyi Kaldır",
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onTogglePinTab(cat) }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SourceVisualBadge(item: MediaSourceItem, sizeDp: Int = 40) {
    val accent = colorForCategory(item.category, item.url)
    val icon = iconForCategory(item.category, item.url)
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.15f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = item.category,
            tint = accent,
            modifier = Modifier.size((sizeDp * 0.55f).dp)
        )
    }
}

private fun colorForCategory(category: String, url: String): Color {
    val u = url.lowercase()
    return when {
        "youtube" in u -> Color(0xFFEF4444)
        "instagram" in u -> Color(0xFFEC4899)
        "twitter" in u || "x.com" in u -> Color(0xFF0284C7)
        "telegram" in u -> Color(0xFF0EA5E9)
        "reddit" in u -> Color(0xFFF97316)
        category.equals("Spor", true) -> Color(0xFF16A34A)
        category.equals("Haberler", true) -> Color(0xFF2563EB)
        category.equals("Sosyal", true) -> Color(0xFF9333EA)
        category.contains("Teknoloji", true) || category.contains("Bilim", true) -> Color(0xFF0891B2)
        category.contains("Eğitim", true) || category.contains("Tarih", true) || category.contains("AUZEF", true) -> Color(0xFFD97706)
        category.contains("Finans", true) || category.contains("Ekonomi", true) -> Color(0xFF0D9488)
        else -> Color(0xFF6366F1)
    }
}

private fun iconForCategory(category: String, url: String): ImageVector {
    val u = url.lowercase()
    return when {
        "youtube" in u || "video" in u -> Icons.Default.PlayCircleFilled
        "telegram" in u || "reddit" in u -> Icons.Default.Forum
        category.equals("Spor", true) -> Icons.Default.SportsSoccer
        category.equals("Haberler", true) -> Icons.Default.Newspaper
        category.equals("Sosyal", true) -> Icons.Default.Groups
        category.contains("Eğitim", true) || category.contains("Tarih", true) || category.contains("AUZEF", true) -> Icons.Default.School
        category.contains("Finans", true) || category.contains("Ekonomi", true) -> Icons.Default.TrendingUp
        else -> Icons.Default.Language
    }
}

@Composable
private fun MediaSourceCard(
    item: MediaSourceItem,
    latestHeadline: RssHeadlineItem?,
    themeStyle: AppThemeStyle,
    appInstalled: Boolean,
    onOpenPrimary: () -> Unit,
    onOpenWeb: () -> Unit,
    onOpenHeadline: (String) -> Unit,
    onShowSourceFeed: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = themeStyle.card,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (item.isPinned) themeStyle.primary else themeStyle.border, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SourceVisualBadge(item = item, sizeDp = 42)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.title, color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (item.openCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Text("• ${item.openCount}x", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(
                        "${item.category} • ${item.note}",
                        color = themeStyle.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePin, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = "Sabitle",
                        tint = if (item.isPinned) themeStyle.primary else themeStyle.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Edit, "Düzenle", tint = themeStyle.textSecondary, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.ContentCopy, "Kopyala", tint = themeStyle.textSecondary, modifier = Modifier.size(15.dp))
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Favori",
                        tint = if (item.isFavorite) Color(0xFFF59E0B) else themeStyle.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Akıştan Sil",
                        tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (latestHeadline != null) {
                Surface(
                    color = colorForCategory(item.category, item.url).copy(alpha = 0.09f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenHeadline(latestHeadline.link) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.RssFeed,
                            contentDescription = null,
                            tint = colorForCategory(item.category, item.url),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = latestHeadline.title,
                            color = themeStyle.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenPrimary,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (item.category == "Sosyal" && appInstalled) "Uygulamada Aç" else "Hızlı Aç",
                        fontSize = 11.sp
                    )
                }
                if (item.category == "Sosyal") {
                    OutlinedButton(
                        onClick = onOpenWeb,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.OpenInBrowser, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Web", fontSize = 11.sp)
                    }
                } else if (item.rssUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = onShowSourceFeed,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.RssFeed, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Manşetler", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

private suspend fun fetchAllRssHeadlines(sources: List<MediaSourceItem>): List<RssHeadlineItem> = withContext(Dispatchers.IO) {
    val rssSources = sources.filter { it.rssUrl.isNotBlank() }
    if (rssSources.isEmpty()) return@withContext emptyList()
    coroutineScope {
        rssSources.map { src ->
            async {
                fetchSingleRssFeed(src, maxItems = 5)
            }
        }.awaitAll().flatten()
    }
}

private fun fetchSingleRssFeed(source: MediaSourceItem, maxItems: Int = 5): List<RssHeadlineItem> {
    return try {
        val url = URL(source.rssUrl)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android; MediaHub/2.9)")
            setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml")
            instanceFollowRedirects = true
            connectTimeout = 7000
            readTimeout = 7000
        }
        if (conn.responseCode !in 200..299) return emptyList()
        val xmlContent = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        parseRssXml(xmlContent, source, maxItems)
    } catch (_: Exception) {
        emptyList()
    }
}

private fun parseRssXml(xml: String, source: MediaSourceItem, maxItems: Int): List<RssHeadlineItem> {
    val result = mutableListOf<RssHeadlineItem>()
    try {
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml.trim()))

        var eventType = parser.eventType
        var insideItem = false
        var currentTitle = ""
        var currentLink = ""
        var currentDate = ""
        var currentDesc = ""

        while (eventType != XmlPullParser.END_DOCUMENT && result.size < maxItems) {
            val tagName = parser.name?.lowercase() ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    if (tagName == "item" || tagName == "entry") {
                        insideItem = true
                        currentTitle = ""
                        currentLink = ""
                        currentDate = ""
                        currentDesc = ""
                    } else if (insideItem) {
                        when (tagName) {
                            "title" -> currentTitle = cleanHtmlText(parser.nextText())
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                currentLink = if (!href.isNullOrBlank()) href.trim() else parser.nextText().trim()
                            }
                            "description", "summary" -> currentDesc = cleanHtmlText(parser.nextText()).take(350)
                            "pubdate", "published", "updated" -> currentDate = formatShortPubDate(parser.nextText())
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if ((tagName == "item" || tagName == "entry") && insideItem) {
                        if (currentTitle.isNotBlank() && currentLink.startsWith("http")) {
                            result.add(
                                RssHeadlineItem(
                                    id = "${source.id}_${result.size}_${currentLink.hashCode()}",
                                    sourceId = source.id,
                                    sourceTitle = source.title,
                                    category = source.category,
                                    title = currentTitle,
                                    link = currentLink,
                                    pubDate = currentDate,
                                    summary = currentDesc
                                )
                            )
                        }
                        insideItem = false
                    }
                }
            }
            eventType = parser.next()
        }
    } catch (_: Exception) {
    }
    return result
}

private fun cleanHtmlText(raw: String): String {
    return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().replace(Regex("\\s+"), " ").trim()
}

private fun formatShortPubDate(raw: String): String {
    val cleaned = raw.trim()
    val timeMatch = Regex("""\b\d{2}:\d{2}\b""").find(cleaned)
    return timeMatch?.value ?: cleaned.take(16)
}

private suspend fun checkLatestGithubRelease(
    repo: String,
    currentVersion: String
): AppReleaseInfo? = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://api.github.com/repos/$repo/releases/latest")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "MediaHub-Android")
            connectTimeout = 8000
            readTimeout = 8000
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            return@withContext AppReleaseInfo(
                latestVersion = currentVersion,
                releaseTitle = "Medya Hub v$currentVersion",
                downloadUrl = "https://github.com/$repo/releases",
                hasUpdate = false
            )
        }
        val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        val tag = json.optString("tag_name", "v$currentVersion").removePrefix("v").trim()
        val title = json.optString("name", "Medya Hub v$tag")
        val htmlUrl = json.optString("html_url", "https://github.com/$repo/releases")
        val assets = json.optJSONArray("assets")
        var apkUrl = htmlUrl
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val browserUrl = asset.optString("browser_download_url", "")
                if (browserUrl.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = browserUrl
                    break
                }
            }
        }
        AppReleaseInfo(
            latestVersion = tag,
            releaseTitle = title,
            downloadUrl = apkUrl,
            hasUpdate = isNewerVersion(tag, currentVersion)
        )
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

private fun defaultLiveBroadcasts(): List<LiveBroadcastItem> = listOf(
    LiveBroadcastItem("tv_1", "TRT 1 Canlı", "TV", "Ulusal", "https://www.tabii.com/tr/watch/live/trt1", "Resmi HD canlı yayın"),
    LiveBroadcastItem("tv_2", "TRT Haber Canlı", "TV", "Haber", "https://www.trthaber.com/canli-yayin-izle.html", "7/24 kesintisiz haber yayını"),
    LiveBroadcastItem("tv_3", "TRT Spor Canlı", "TV", "Spor", "https://www.trtspor.com.tr/canli-yayin-izle/trt-spor/", "Canlı maçlar ve spor programları"),
    LiveBroadcastItem("tv_4", "TRT Belgesel Canlı", "TV", "Belgesel", "https://www.tabii.com/tr/watch/live/trtbelgesel", "Tarih, doğa ve bilim belgeselleri"),
    LiveBroadcastItem("tv_5", "NTV Canlı", "TV", "Haber", "https://www.ntv.com.tr/canli-yayin/ntv", "Canlı haber ve ekonomi yayını"),
    LiveBroadcastItem("tv_6", "Habertürk TV Canlı", "TV", "Haber", "https://www.haberturk.com/canliyayin", "Gündem ve tartışma programları"),
    LiveBroadcastItem("tv_7", "CNN Türk Canlı", "TV", "Haber", "https://www.cnnturk.com/canli-yayin", "Son dakika ve canlı yayın"),
    LiveBroadcastItem("tv_8", "A Spor Canlı", "TV", "Spor", "https://www.aspor.com.tr/webtv/canli-yayin", "Canlı futbol ve transfer yayını"),
    LiveBroadcastItem("tv_9", "beIN SPORTS Haber", "TV", "Spor", "https://beinsports.com.tr/canli-yayin", "Canlı spor haberleri ve özetler"),
    LiveBroadcastItem("tv_10", "FB TV", "TV", "Kulüp & Spor", "https://www.fenerbahce.org/fbtv", "Fenerbahçe resmi TV yayını"),
    LiveBroadcastItem("tv_11", "GS TV", "TV", "Kulüp & Spor", "https://www.galatasaray.org/sl/galatasaray-tv/6", "Galatasaray resmi TV yayını"),
    LiveBroadcastItem("tv_12", "TJK TV", "TV", "At Yarışı & Spor", "https://www.tjk.org/TR/YarisSever/Static/Page/TJKTV", "Canlı yarış yayınları"),
    LiveBroadcastItem("tv_13", "Tay TV", "TV", "Spor", "https://www.taytv.com.tr/canli-yayin", "At yarışı ve spor yayını"),
    LiveBroadcastItem("tv_14", "Sports TV", "TV", "Spor", "https://www.sportstv.com.tr/canli-yayin", "Çoklu spor yayınları"),
    LiveBroadcastItem("rd_1", "TRT FM Canlı", "Radyo", "Müzik", "https://www.trtdinle.com/radio/trt-fm", "Türkçe pop ve canlı yayın"),
    LiveBroadcastItem("rd_2", "TRT Radyo 1", "Radyo", "Haber & Kültür", "https://www.trtdinle.com/radio/radyo-1", "Haber, kültür ve eğitim programları"),
    LiveBroadcastItem("rd_3", "PowerTürk FM", "Radyo", "Müzik", "https://www.powerapp.com.tr/radyolar/powerturk", "Türkçe hit müzik yayını"),
    LiveBroadcastItem("rd_4", "Kral FM Canlı", "Radyo", "Müzik", "https://www.kralmuzik.com.tr/radyo/kral-fm", "Arabesk ve fantezi müzik"),
    LiveBroadcastItem("rd_5", "Best FM", "Radyo", "Türkçe Pop", "https://www.bestfm.com.tr", "Türkçe pop müzik yayını"),
    LiveBroadcastItem("rd_6", "Süper FM", "Radyo", "Türkçe Pop", "https://karnaval.com/radyolar/superfm", "Türkçe pop hitler"),
    LiveBroadcastItem("rd_7", "JoyTürk", "Radyo", "Slow & Akustik", "https://karnaval.com/radyolar/joyturk", "Türkçe slow ve akustik şarkılar"),
    LiveBroadcastItem("rd_8", "Joy FM", "Radyo", "Yabancı Slow", "https://karnaval.com/radyolar/joyfm", "Yabancı slow parçalar"),
    LiveBroadcastItem("rd_9", "Metro FM", "Radyo", "Yabancı Hit", "https://karnaval.com/radyolar/metrofm", "Yabancı hit müzik"),
    LiveBroadcastItem("rd_10", "Virgin Radio Türkiye", "Radyo", "Yabancı Pop", "https://karnaval.com/radyolar/virginradioturkiye", "Yabancı pop yayın"),
    LiveBroadcastItem("rd_11", "Radyo Fenomen", "Radyo", "Türkçe & Yabancı Hit", "https://www.radyofenomen.com", "Güncel hit şarkılar"),
    LiveBroadcastItem("rd_12", "Number1 FM", "Radyo", "Yabancı Müzik", "https://www.numberone.com.tr/radyo/number1-fm", "Yabancı müzik listeleri"),
    LiveBroadcastItem("rd_13", "Number1 Türk FM", "Radyo", "Türkçe Pop", "https://www.numberone.com.tr/radyo/number1-turk-fm", "Türkçe pop müzik"),
    LiveBroadcastItem("rd_14", "Slow Türk", "Radyo", "Türkçe Slow", "https://www.slowturk.com.tr", "Duygusal ve slow şarkılar"),
    LiveBroadcastItem("rd_15", "Radyo D", "Radyo", "Türkçe Pop", "https://www.radyod.com", "Türkçe pop müzik yayını"),
    LiveBroadcastItem("rd_16", "CNN Türk Radyo", "Radyo", "Haber", "https://www.cnnturk.com/radyo", "Canlı haber ve gündem radyosu"),
    LiveBroadcastItem("rd_17", "Habertürk Radyo", "Radyo", "Haber", "https://www.haberturkradyo.com.tr", "Haber ve ekonomi yayını"),
    LiveBroadcastItem("rd_18", "A Haber Radyo", "Radyo", "Haber", "https://www.ahaber.com.tr/radyo-dinle", "Canlı haber radyosu"),
    LiveBroadcastItem("rd_19", "Radyo Spor", "Radyo", "Spor", "https://www.radyospor.com", "Canlı spor programları"),
    LiveBroadcastItem("rd_20", "Lig Radyo", "Radyo", "Spor", "https://www.ligradyo.com.tr", "Futbol ve spor yayınları"),
    LiveBroadcastItem("rd_21", "Baba Radyo", "Radyo", "Arabesk & Fantezi", "https://www.babaradyo.com", "Arabesk ve fantezi müzik"),
    LiveBroadcastItem("rd_22", "Radyo Seymen", "Radyo", "Oyun Havası & Yöresel", "https://www.radyoseymen.com.tr", "Ankara oyun havaları ve yöresel"),
    LiveBroadcastItem("rd_23", "Radyo 45'lik", "Radyo", "Nostalji (70'ler-80'ler)", "https://www.radyo45lik.com", "70'ler ve 80'ler nostalji"),
    LiveBroadcastItem("rd_24", "Pal Nostalji", "Radyo", "Türkçe Nostalji", "https://www.palnostalji.com.tr", "Türkçe nostalji şarkılar")
)

private fun loadLiveBroadcasts(prefs: SharedPreferences): List<LiveBroadcastItem> {
    val raw = prefs.getString("live_broadcasts_json", null) ?: return defaultLiveBroadcasts()
    return try {
        val arr = JSONArray(raw)
        val parsed = List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            LiveBroadcastItem(
                id = o.optString("id", "live_$i"),
                title = o.optString("title", "Kanal"),
                type = o.optString("type", "TV"),
                category = o.optString("category", "Genel"),
                streamUrl = normalizeUrl(o.optString("url", "")),
                note = o.optString("note", "")
            )
        }.filter { it.streamUrl.isNotBlank() }
        val existingIds = parsed.map { it.id }.toSet()
        parsed + defaultLiveBroadcasts().filterNot { it.id in existingIds }
    } catch (_: Exception) {
        defaultLiveBroadcasts()
    }
}

private fun saveLiveBroadcasts(prefs: SharedPreferences, items: List<LiveBroadcastItem>) {
    try {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject().apply {
                    put("id", it.id)
                    put("title", it.title)
                    put("type", it.type)
                    put("category", it.category)
                    put("url", it.streamUrl)
                    put("note", it.note)
                }
            )
        }
        prefs.edit().putString("live_broadcasts_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun loadReadingList(prefs: SharedPreferences): List<RssHeadlineItem> {
    val raw = prefs.getString("reading_list_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            RssHeadlineItem(
                id = o.optString("id", "rl_$i"),
                sourceId = o.optString("sourceId", ""),
                sourceTitle = o.optString("sourceTitle", "Kaynak"),
                category = o.optString("category", "Haberler"),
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

private fun saveReadingList(prefs: SharedPreferences, items: List<RssHeadlineItem>) {
    try {
        val arr = JSONArray()
        items.forEach {
            arr.put(
                JSONObject().apply {
                    put("id", it.id)
                    put("sourceId", it.sourceId)
                    put("sourceTitle", it.sourceTitle)
                    put("category", it.category)
                    put("title", it.title)
                    put("link", it.link)
                    put("pubDate", it.pubDate)
                    put("summary", it.summary)
                }
            )
        }
        prefs.edit().putString("reading_list_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun defaultCategories(): List<String> = listOf("Spor", "Haberler", "AUZEF", "Teknoloji", "Ekonomi", "Sosyal")

private fun loadCategories(prefs: SharedPreferences): List<String> {
    val raw = prefs.getString("media_categories_json", null) ?: return defaultCategories()
    return try {
        val arr = JSONArray(raw)
        val list = List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() && it != "Tümü" }
        if (list.isEmpty()) defaultCategories() else (defaultCategories() + list).distinct()
    } catch (_: Exception) {
        defaultCategories()
    }
}

private fun saveCategories(prefs: SharedPreferences, cats: List<String>) {
    try {
        val arr = JSONArray()
        cats.forEach { arr.put(it) }
        prefs.edit().putString("media_categories_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun loadPinnedTabCategories(prefs: SharedPreferences): List<String> {
    val raw = prefs.getString("pinned_tab_categories_json", null) ?: return listOf("Spor", "Haberler", "AUZEF")
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { arr.optString(it) }.filter { it.isNotBlank() && it != "Tümü" }.distinct()
    } catch (_: Exception) {
        listOf("Spor", "Haberler", "AUZEF")
    }
}

private fun savePinnedTabCategories(prefs: SharedPreferences, cats: List<String>) {
    try {
        val arr = JSONArray()
        cats.forEach { arr.put(it) }
        prefs.edit().putString("pinned_tab_categories_json", arr.toString()).apply()
    } catch (_: Exception) {
    }
}

private fun defaultMediaSources(): List<MediaSourceItem> = listOf(
    MediaSourceItem("sp_1", "Mackolik", "Spor", "https://www.mackolik.com", "Canlı maç skorları ve puan durumları"),
    MediaSourceItem("sp_2", "SofaScore", "Spor", "https://www.sofascore.com", "Detaylı maç istatistikleri ve fikstür"),
    MediaSourceItem("sp_3", "TRT Spor", "Spor", "https://www.trtspor.com.tr", "Spor haberleri ve canlı yayınlar", rssUrl = "https://www.trtspor.com.tr/sondakika.rss"),
    MediaSourceItem("sp_4", "NTV Spor", "Spor", "https://www.ntvspor.net", "Gündem spor haberleri ve transfer", rssUrl = "https://www.ntvspor.net/rss"),
    MediaSourceItem("sp_5", "A Spor", "Spor", "https://www.aspor.com.tr", "Canlı yayın ve son dakika spor gelişmeleri", rssUrl = "https://www.aspor.com.tr/rss/anasayfa.xml"),
    MediaSourceItem("sp_6", "beIN SPORTS TR", "Spor", "https://beinsports.com.tr", "Süper Lig özetleri ve maç merkezi"),
    MediaSourceItem("sp_7", "Fanatik", "Spor", "https://www.fanatik.com.tr", "Transfer gündemi ve spor yorumları"),
    MediaSourceItem("sp_8", "Fotomaç", "Spor", "https://www.fotomac.com.tr", "Kulüp haberleri ve canlı skor", rssUrl = "https://www.fotomac.com.tr/rss/anasayfa.xml"),
    MediaSourceItem("nw_1", "NTV Haber", "Haberler", "https://www.ntv.com.tr", "Gündem, ekonomi ve dünya haberleri", rssUrl = "https://www.ntv.com.tr/son-dakika.rss"),
    MediaSourceItem("nw_2", "BBC Türkçe", "Haberler", "https://www.bbc.com/turkce", "Uluslararası haber ve analizler", rssUrl = "https://feeds.bbci.co.uk/turkce/rss.xml"),
    MediaSourceItem("nw_3", "Anadolu Ajansı", "Haberler", "https://www.aa.com.tr/tr", "Resmi haber akışı ve son dakika", rssUrl = "https://www.aa.com.tr/tr/rss/default?cat=guncel"),
    MediaSourceItem("nw_4", "TRT Haber", "Haberler", "https://www.trthaber.com", "Türkiye ve dünyadan güncel haberler", rssUrl = "https://www.trthaber.com/sondakika.rss"),
    MediaSourceItem("nw_5", "Habertürk", "Haberler", "https://www.haberturk.com", "Ekonomi, siyaset ve manşetler", rssUrl = "https://www.haberturk.com/rss"),
    MediaSourceItem("nw_6", "Sözcü", "Haberler", "https://www.sozcu.com.tr", "Gündem ve son dakika haberleri", rssUrl = "https://www.sozcu.com.tr/feeds-son-dakika"),
    MediaSourceItem("nw_7", "Cumhuriyet", "Haberler", "https://www.cumhuriyet.com.tr", "Siyaset, kültür ve dünya haberleri", rssUrl = "https://www.cumhuriyet.com.tr/rss/son_dakika.xml"),
    MediaSourceItem("nw_8", "Hürriyet", "Haberler", "https://www.hurriyet.com.tr", "Son dakika haber ve köşe yazıları", rssUrl = "https://www.hurriyet.com.tr/rss/anasayfa"),
    MediaSourceItem("nw_9", "Milliyet", "Haberler", "https://www.milliyet.com.tr", "Gündem ve güncel gelişmeler", rssUrl = "https://www.milliyet.com.tr/rss/rssnew/sondakikarss.xml"),
    MediaSourceItem("nw_10", "Sabah", "Haberler", "https://www.sabah.com.tr", "Türkiye ve dünya gündemi", rssUrl = "https://www.sabah.com.tr/rss/sondakika.xml"),
    MediaSourceItem("nw_11", "Yeni Şafak", "Haberler", "https://www.yenisafak.com", "Güncel haber ve analizler", rssUrl = "https://www.yenisafak.com/rss?xml=gundem"),
    MediaSourceItem("au_1", "AUZEF Öğrenme Sistemi", "AUZEF", "https://auzefalms.istanbul.edu.tr", "Ders videoları, PDF üniteler ve deneme sınavları", isPinned = true),
    MediaSourceItem("au_2", "İÜ AKSİS Portalı", "AUZEF", "https://aksis.istanbul.edu.tr", "Sınav giriş belgeleri, duyurular ve notlar", isPinned = true),
    MediaSourceItem("au_3", "Devlet Arşivleri", "AUZEF", "https://www.devletarsivleri.gov.tr", "Osmanlı ve Cumhuriyet arşiv belgeleri"),
    MediaSourceItem("au_4", "DergiPark Akademik", "AUZEF", "https://dergipark.org.tr", "Tarih ve sosyal bilimler akademik makaleleri"),
    MediaSourceItem("tk_1", "Webtekno", "Teknoloji", "https://www.webtekno.com", "Teknoloji, bilim ve mobil haberler", rssUrl = "https://www.webtekno.com/rss.xml"),
    MediaSourceItem("tk_2", "ShiftDelete.Net", "Teknoloji", "https://shiftdelete.net", "Donanım, yazılım ve incelemeler", rssUrl = "https://shiftdelete.net/feed"),
    MediaSourceItem("tk_3", "DonanımHaber", "Teknoloji", "https://www.donanimhaber.com", "Teknoloji gündemi ve forum", rssUrl = "https://www.donanimhaber.com/rss/tum/"),
    MediaSourceItem("ek_1", "Bloomberg HT", "Ekonomi", "https://www.bloomberght.com", "Borsa, döviz ve piyasa analizleri", rssUrl = "https://www.bloomberght.com/rss"),
    MediaSourceItem("ek_2", "Dünya Gazetesi", "Ekonomi", "https://www.dunya.com", "İş dünyası ve ekonomi haberleri", rssUrl = "https://www.dunya.com/rss"),
    MediaSourceItem("so_1", "YouTube", "Sosyal", "https://m.youtube.com", "Video akışı ve kanallar", "com.google.android.youtube"),
    MediaSourceItem("so_2", "X (Twitter)", "Sosyal", "https://x.com", "Canlı gündem ve paylaşımlar", "com.twitter.android"),
    MediaSourceItem("so_3", "Instagram", "Sosyal", "https://www.instagram.com", "Fotoğraf, reels ve hikaye akışı", "com.instagram.android"),
    MediaSourceItem("so_4", "Reddit", "Sosyal", "https://www.reddit.com", "Konu bazlı topluluk tartışmaları", "com.reddit.frontpage"),
    MediaSourceItem("so_5", "LinkedIn", "Sosyal", "https://www.linkedin.com", "Profesyonel ağ ve sektör paylaşımları", "com.linkedin.android"),
    MediaSourceItem("so_6", "Telegram Web", "Sosyal", "https://web.telegram.org", "Mesajlaşma ve kanallar", "org.telegram.messenger")
)

private fun mergeWithDefaults(existing: List<MediaSourceItem>, deletedIds: Set<String>): List<MediaSourceItem> {
    val defaultMap = defaultMediaSources().associateBy { it.id }
    val updatedExisting = existing
        .filterNot { it.id in deletedIds }
        .map { item ->
            if (item.rssUrl.isBlank() && defaultMap[item.id]?.rssUrl?.isNotBlank() == true) {
                item.copy(rssUrl = defaultMap[item.id]!!.rssUrl)
            } else {
                item
            }
        }
    val existingIds = updatedExisting.map { it.id }.toSet()
    val missingDefaults = defaultMediaSources().filterNot { it.id in existingIds || it.id in deletedIds }
    return updatedExisting + missingDefaults
}

private fun parseMediaSourcesJson(raw: String): List<MediaSourceItem> {
    return try {
        val arr = JSONArray(raw.trim())
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            MediaSourceItem(
                id = o.optString("id", "item_$i"),
                title = o.optString("title", "Kaynak"),
                category = o.optString("category", "Haberler"),
                url = normalizeUrl(o.optString("url", "https://example.com")),
                note = o.optString("note", ""),
                androidPackage = o.optString("pkg", "").ifBlank { null },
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

private fun serializeMediaSources(items: List<MediaSourceItem>): String {
    val arr = JSONArray()
    items.forEach {
        arr.put(
            JSONObject().apply {
                put("id", it.id)
                put("title", it.title)
                put("category", it.category)
                put("url", it.url)
                put("note", it.note)
                put("pkg", it.androidPackage ?: "")
                put("fav", it.isFavorite)
                put("pin", it.isPinned)
                put("cnt", it.openCount)
                put("rss", it.rssUrl)
            }
        )
    }
    return arr.toString(2)
}

private fun loadMediaSources(prefs: SharedPreferences): List<MediaSourceItem> {
    val deletedIds = prefs.getStringSet("deleted_source_ids", emptySet()) ?: emptySet()
    val raw = prefs.getString("media_sources_json", null)
        ?: return defaultMediaSources().filterNot { it.id in deletedIds }
    val parsed = parseMediaSourcesJson(raw)
    return if (parsed.isEmpty()) {
        defaultMediaSources().filterNot { it.id in deletedIds }
    } else {
        mergeWithDefaults(parsed, deletedIds)
    }
}

private fun saveMediaSources(prefs: SharedPreferences, items: List<MediaSourceItem>) {
    try {
        prefs.edit().putString("media_sources_json", serializeMediaSources(items)).apply()
    } catch (_: Exception) {
    }
}

private fun normalizeUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "https://$trimmed"
}

private fun extractFirstUrl(text: String): String? {
    val regex = Regex("""https?://[^\s]+""")
    return regex.find(text)?.value
}

private suspend fun summarizeHeadlineWithGemini(
    apiKey: String,
    headline: RssHeadlineItem
): String = withContext(Dispatchers.IO) {
    try {
        val contextInfo = if (headline.summary.isNotBlank()) "Özet metin: ${headline.summary}" else ""
        val prompt = """
            Aşağıdaki Türkçe haber başlığını ve bilgisini 3 kısa, anlaşılır madde halinde özetle:
            Kaynak: ${headline.sourceTitle}
            Başlık: ${headline.title}
            $contextInfo
        """.trimIndent()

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

        JSONObject(resText)
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
            .trim()
    } catch (_: Exception) {
        "Özet oluşturulurken bağlantı hatası oluştu."
    }
}

private suspend fun fetchAiMediaSuggestions(
    apiKey: String,
    topic: String,
    category: String
): List<MediaSourceItem> = withContext(Dispatchers.IO) {
    try {
        val prompt = """
            Kullanıcı "$category" kategorisinde şu konuda faydalı web siteleri arıyor: "$topic".
            Yalnızca geçerli JSON dizisi döndür (başka metin ekleme):
            [{"title":"Site Adı","url":"https://...","note":"Kısa açıklama"}]
            En fazla 5 güvenilir site öner.
        """.trimIndent()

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

        val rawText = JSONObject(resText)
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
            .replace("```json", "")
            .replace("```", "")
            .trim()

        val arr = JSONArray(rawText)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            MediaSourceItem(
                id = "sug_$i",
                title = o.optString("title", "Öneri ${i + 1}"),
                category = category,
                url = normalizeUrl(o.optString("url", "https://example.com")),
                note = o.optString("note", "Gemini önerisi")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}
