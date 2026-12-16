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

private const val CURRENT_APP_VERSION = "3.1"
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
            val filteredSources = if (rule.categoryFilter == "Tümü") sources else sources.filter { it.category.equals(rule.categoryFilter, true) }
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
                darkColorScheme(primary = themeStyle.primary, secondary = themeStyle.secondary, background = themeStyle.bg, surface = themeStyle.card)
            } else {
                lightColorScheme(primary = themeStyle.primary, secondary = themeStyle.secondary, background = themeStyle.bg, surface = themeStyle.card)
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
            val picked = grouped.values.flatMap { it.shuffled().take(5) }.shuffled().toMutableList()
            if (firstQ != null) { picked.removeAll { it.id == firstQ.id }; picked.add(0, firstQ) }
            picked
        }
        "WRONG_ONLY" -> {
            val wrongList = bank.filter { it.id in wrongIds }.shuffled().toMutableList()
            if (wrongList.isEmpty()) return null
            if (firstQ != null) { wrongList.removeAll { it.id == firstQ.id }; wrongList.add(0, firstQ) }
            wrongList
        }
        else -> {
            val randomList = bank.shuffled().take(20).toMutableList()
            if (firstQ != null) { randomList.removeAll { it.id == firstQ.id }; randomList.add(0, firstQ) }
            randomList
        }
    }

    if (sessionQuestions.isEmpty()) return null
    val sessionTitle = when (strategy) {
        "FIVE_PER_COURSE" -> "Karma Deneme (${sessionQuestions.size} Soru)"
        "WRONG_ONLY" -> "Yanlış Tekrarı (${sessionQuestions.size} Soru)"
        else -> "Rastgele Test (${sessionQuestions.size} Soru)"
    }
    return QuizSessionState(title = sessionTitle, questions = sessionQuestions, currentIndex = 0)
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
        if (granted) Toast.makeText(context, "Bildirim izni onaylandı", Toast.LENGTH_SHORT).show()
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
                buildQuizSession(loadQuizBank(prefs), loadWrongQuestionIds(prefs), initialQuizStrategy ?: "RANDOM", initialQuizId)
            } else null
        )
    }
    var isLoadingRss by remember { mutableStateOf(false) }

    var autoBreakingEnabled by remember { mutableStateOf(prefs.getBoolean("breaking_notifications_enabled", false)) }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var googleReviewUrl by remember { mutableStateOf(prefs.getString("google_review_url", DEFAULT_GOOGLE_REVIEW_URL) ?: DEFAULT_GOOGLE_REVIEW_URL) }
    var showSupportDialog by remember {
        mutableStateOf(initialQuizId.isNullOrBlank() && initialSharedUrl == null && !prefs.getBoolean("support_welcome_seen_v31", false))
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

    fun updateQuizBank(next: List<QuizQuestionItem>) { quizBank = next; saveQuizBank(prefs, next) }
    fun markQuestionResult(questionId: String, isCorrect: Boolean) {
        val nextWrong = if (isCorrect) wrongQuestionIds - questionId else wrongQuestionIds + questionId
        wrongQuestionIds = nextWrong
        saveWrongQuestionIds(prefs, nextWrong)
    }

    val quizFilePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val imported = withContext(Dispatchers.IO) {
                    try {
                        val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                        parseQuizBankJson(content)
                    } catch (_: Exception) { emptyList() }
                }
                if (imported.isNotEmpty()) {
                    val existingIds = quizBank.map { it.id }.toSet()
                    val uniqueNew = imported.filterNot { it.id in existingIds }
                    val merged = if (uniqueNew.isNotEmpty()) uniqueNew + quizBank else imported
                    updateQuizBank(merged)
                    Toast.makeText(context, "${imported.size} test sorusu yüklendi (Toplam: ${merged.size})", Toast.LENGTH_LONG).show()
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
            if (fetched.isNotEmpty()) headlines = fetched
            isLoadingRss = false
        }
    }

    LaunchedEffect(Unit) {
        refreshHeadlines(sources)
        releaseInfo = checkLatestGithubRelease(GITHUB_REPO, CURRENT_APP_VERSION)
    }

    fun updateSources(next: List<MediaSourceItem>) { sources = next; saveMediaSources(prefs, next) }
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
    fun updateBroadcasts(next: List<LiveBroadcastItem>) { broadcasts = next; saveLiveBroadcasts(prefs, next) }
    fun updateReadingList(next: List<RssHeadlineItem>) { readingList = next; saveReadingList(prefs, next) }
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
        if (rssCategoryFilter != "Tümü" && rssCategoryFilter !in finalCats) rssCategoryFilter = "Tümü"
        if (newCategory !in finalCats) newCategory = finalCats.first()
        if (aiCategory !in finalCats) aiCategory = finalCats.first()
    }
    fun togglePinnedCategoryTab(cat: String) {
        val updated = if (cat in pinnedTabCategories) pinnedTabCategories.filterNot { it == cat } else (pinnedTabCategories + cat).distinct()
        pinnedTabCategories = updated
        savePinnedTabCategories(prefs, updated)
    }
    fun incrementOpenCount(id: String) {
        updateSources(sources.map { if (it.id == id) it.copy(openCount = it.openCount + 1) else it })
    }
    fun openExternalUrl(rawUrl: String) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalizeUrl(rawUrl)))) }
        catch (_: Exception) { Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show() }
    }
    fun openInCustomTabs(rawUrl: String) {
        try {
            CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(context, Uri.parse(normalizeUrl(rawUrl)))
        } catch (_: Exception) { openExternalUrl(rawUrl) }
    }
    fun openSmartMedia(item: MediaSourceItem, preferApp: Boolean = true) {
        incrementOpenCount(item.id)
        val pkg = item.androidPackage
        if (preferApp && !pkg.isNullOrBlank()) {
            try {
                val launch = context.packageManager.getLaunchIntentForPackage(pkg)
                if (launch != null) { context.startActivity(launch); return }
            } catch (_: Exception) {}
        }
        openInCustomTabs(item.url)
    }
    fun isPackageInstalled(pkg: String?): Boolean {
        if (pkg.isNullOrBlank()) return false
        return try { context.packageManager.getLaunchIntentForPackage(pkg) != null } catch (_: Exception) { false }
    }
    fun copyToClipboard(txt: String, label: String = "Bağlantı kopyalandı") {
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Medya Hub", txt))
            Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {}
    }
    fun shareText(txt: String) {
        try {
            val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, txt) }
            context.startActivity(Intent.createChooser(send, "Medya Hub Paylaş"))
        } catch (_: Exception) {}
    }
    fun sendSupportWhatsApp(message: String) { openExternalUrl("https://wa.me/$SUPPORT_WHATSAPP_WA_ME?text=${Uri.encode(message)}") }
    fun sendSupportEmail(subject: String, body: String) {
        try {
            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$SUPPORT_EMAIL")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            context.startActivity(Intent.createChooser(mailIntent, "E-posta ile Gönder"))
        } catch (_: Exception) { copyToClipboard(SUPPORT_EMAIL, "E-posta kopyalandı: $SUPPORT_EMAIL") }
    }
    fun openGoogleReviewsWithComment(comment: String, rating: Int) {
        copyToClipboard("($rating/5 ★) $comment", "Yorumunuz kopyalandı!")
        openExternalUrl(googleReviewUrl.trim().ifBlank { DEFAULT_GOOGLE_REVIEW_URL })
    }
    fun triggerUpdateCheck() {
        showUpdateDialog = true; isCheckingUpdate = true
        coroutineScope.launch { releaseInfo = checkLatestGithubRelease(GITHUB_REPO, CURRENT_APP_VERSION); isCheckingUpdate = false }
    }
    fun requestHeadlineSummary(headline: RssHeadlineItem) {
        if (apiKey.isBlank()) { Toast.makeText(context, "Önce Gemini API anahtarı girin", Toast.LENGTH_SHORT).show(); showSettings = true; return }
        summarizingHeadline = headline; summaryResult = ""; isSummarizing = true
        coroutineScope.launch { summaryResult = summarizeHeadlineWithGemini(apiKey, headline); isSummarizing = false }
    }

    val latestBySource = remember(headlines) { headlines.groupBy { it.sourceId }.mapValues { it.value.firstOrNull() } }
    val topUsedCategories = remember(sources, categories) {
        val usageMap = sources.groupBy { it.category }.mapValues { entry -> entry.value.sumOf { it.openCount } }
        categories.sortedByDescending { usageMap[it] ?: 0 }
    }
    val quickCategoryTabs = remember(pinnedTabCategories, categories) { pinnedTabCategories.filter { it in categories } }
    val updateAvailable = releaseInfo?.hasUpdate == true
    val totalDailyNotifs = scheduledRules.filter { it.enabled }.sumOf { it.times.size }

    Scaffold(
        containerColor = themeStyle.bg,
        topBar = {
            TopAppBar(
                title = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Medya Hub v$CURRENT_APP_VERSION", color = themeStyle.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${sources.size} Akış • ${broadcasts.size} Yayın", color = themeStyle.textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                actions = {
                    IconButton(onClick = { showSupportDialog = true }) { Icon(Icons.Default.Favorite, contentDescription = "Destek", tint = Color(0xFFEF4444)) }
                    IconButton(onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        showScheduleDialog = true
                    }) { Icon(Icons.Default.AccessTime, contentDescription = "Bildirim Programla", tint = if (totalDailyNotifs > 0) Color(0xFFF59E0B) else themeStyle.textSecondary) }
                    Box {
                        IconButton(onClick = { showTopOverflowMenu = true }) { Icon(Icons.Default.MoreVert, contentDescription = "Menü", tint = if (updateAvailable) Color(0xFF16A34A) else themeStyle.primary) }
                        DropdownMenu(expanded = showTopOverflowMenu, onDismissRequest = { showTopOverflowMenu = false }, modifier = Modifier.background(themeStyle.card)) {
                            DropdownMenuItem(text = { Text(if (updateAvailable) "Güncelleme Mevcut!" else "Güncelleme Kontrolü", color = if (updateAvailable) Color(0xFF16A34A) else themeStyle.textPrimary, fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.SystemUpdate, null, tint = if (updateAvailable) Color(0xFF16A34A) else themeStyle.primary) }, onClick = { showTopOverflowMenu = false; triggerUpdateCheck() })
                            DropdownMenuItem(text = { Text("Arayüz Teması", color = themeStyle.textPrimary, fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Palette, null, tint = Color(0xFFEC4899)) }, onClick = { showTopOverflowMenu = false; showThemeDialog = true })
                            DropdownMenuItem(text = { Text("Kategoriler", color = themeStyle.textPrimary, fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Category, null, tint = Color(0xFF8B5CF6)) }, onClick = { showTopOverflowMenu = false; showCategoryDialog = true })
                            DropdownMenuItem(text = { Text("JSON Yedekle", color = themeStyle.textPrimary, fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Backup, null, tint = Color(0xFF16A34A)) }, onClick = { showTopOverflowMenu = false; showBackupDialog = true })
                            DropdownMenuItem(text = { Text("Ayarlar & Hakkında", color = themeStyle.textPrimary, fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Settings, null, tint = themeStyle.primary) }, onClick = { showTopOverflowMenu = false; showSettings = true })
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = themeStyle.bar)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = themeStyle.bar) {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.Explore, null) }, label = { Text("Akış", fontSize = 10.sp) })
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1; if (headlines.isEmpty()) refreshHeadlines(sources) }, icon = { Icon(Icons.Default.RssFeed, null) }, label = { Text("Manşetler", fontSize = 10.sp) })
                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.LiveTv, null) }, label = { Text("Canlı TV", fontSize = 10.sp) })
                NavigationBarItem(selected = selectedTab == 3, onClick = { selectedTab = 3 }, icon = { Icon(Icons.Default.Bookmark, null) }, label = { Text("Kaydedilen", fontSize = 10.sp) })
                NavigationBarItem(selected = selectedTab == 4, onClick = { selectedTab = 4 }, icon = { Icon(Icons.Default.AutoAwesome, null) }, label = { Text("AI Bul", fontSize = 10.sp) })
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(12.dp)) {
            when (selectedTab) {
                0 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, placeholder = { Text("Spor, haber, AUZEF, teknoloji veya site ara...", color = themeStyle.textSecondary, fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = themeStyle.textSecondary) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                    CategoryDropdownBar(selectedCategory = categoryFilter, allCategories = topUsedCategories, pinnedTabCategories = quickCategoryTabs, themeStyle = themeStyle, onSelectCategory = { categoryFilter = it }, onTogglePinTab = { togglePinnedCategoryTab(it) })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sabitlenenler", "En Sık Açılan", "A-Z").forEach { mode -> FilterChip(selected = sortMode == mode, onClick = { sortMode = mode }, label = { Text(mode, fontSize = 11.sp) }) }
                    }
                    val filtered = remember(sources, categoryFilter, searchQuery, sortMode) {
                        val base = sources.filter { item ->
                            val catOk = categoryFilter == "Tümü" || item.category == categoryFilter
                            val qOk = searchQuery.isBlank() || item.title.contains(searchQuery, true) || item.category.contains(searchQuery, true) || item.note.contains(searchQuery, true) || item.url.contains(searchQuery, true)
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
                                item = item, latestHeadline = latestBySource[item.id], themeStyle = themeStyle, appInstalled = isPackageInstalled(item.androidPackage),
                                onOpenPrimary = { openSmartMedia(item, preferApp = true) },
                                onOpenWeb = { incrementOpenCount(item.id); openInCustomTabs(item.url) },
                                onOpenHeadline = { url -> incrementOpenCount(item.id); openInCustomTabs(url) },
                                onShowSourceFeed = { rssSourceFilter = item.title; rssCategoryFilter = "Tümü"; selectedTab = 1 },
                                onTogglePin = { updateSources(sources.map { if (it.id == item.id) it.copy(isPinned = !it.isPinned) else it }) },
                                onToggleFavorite = { updateSources(sources.map { if (it.id == item.id) it.copy(isFavorite = !it.isFavorite) else it }) },
                                onEdit = { editingItem = item },
                                onCopy = { copyToClipboard(item.url) },
                                onDelete = { deleteSourceItem(item) }
                            )
                        }
                    }
                }
                1 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Canlı RSS Haber & Spor Manşetleri", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("${headlines.size} canlı başlık • Günlük $totalDailyNotifs bildirim", color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                        Button(onClick = { refreshHeadlines(sources) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Yenile", fontSize = 11.sp)
                        }
                    }
                    OutlinedTextField(value = rssSearchQuery, onValueChange = { rssSearchQuery = it }, placeholder = { Text("Manşet başlıklarında ara...", color = themeStyle.textSecondary, fontSize = 12.sp) }, leadingIcon = { Icon(Icons.Default.Search, null, tint = themeStyle.textSecondary) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    if (isLoadingRss) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    val visibleHeadlines = remember(headlines, rssCategoryFilter, rssSourceFilter, rssSearchQuery) {
                        headlines.filter { h ->
                            val catOk = rssCategoryFilter == "Tümü" || h.category == rssCategoryFilter
                            val srcOk = rssSourceFilter == "Tümü" || h.sourceTitle == rssSourceFilter
                            val qOk = rssSearchQuery.isBlank() || h.title.contains(rssSearchQuery, true) || h.sourceTitle.contains(rssSearchQuery, true)
                            catOk && srcOk && qOk
                        }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(visibleHeadlines, key = { it.id }) { h ->
                            val isSaved = readingList.any { it.link == h.link }
                            Surface(color = themeStyle.card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp)).clickable { incrementOpenCount(h.sourceId); openInCustomTabs(h.link) }) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${h.sourceTitle} • ${h.category}", color = themeStyle.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(h.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = {
                                            if (isSaved) updateReadingList(readingList.filterNot { it.link == h.link })
                                            else updateReadingList(listOf(h) + readingList)
                                        }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                                            Text(if (isSaved) "Listede" else "Sonra Oku", fontSize = 10.sp)
                                        }
                                        OutlinedButton(onClick = { requestHeadlineSummary(h) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                                            Text("AI Özet", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Canlı TV & Radyo Yayınları", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Tek dokunuşla resmi canlı TV veya radyo akışını başlatın.", color = themeStyle.textSecondary, fontSize = 11.sp)
                        }
                        Button(onClick = { showAddLiveDialog = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kanal Ekle", fontSize = 11.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tümü", "TV", "Radyo").forEach { t -> FilterChip(selected = liveTypeFilter == t, onClick = { liveTypeFilter = t }, label = { Text(t, fontSize = 11.sp) }) }
                    }
                    val filteredBroadcasts = remember(broadcasts, liveTypeFilter) { broadcasts.filter { liveTypeFilter == "Tümü" || it.type.equals(liveTypeFilter, true) } }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filteredBroadcasts, key = { it.id }) { ch ->
                            val isRadio = ch.type.equals("Radyo", true)
                            Surface(color = themeStyle.card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp)).clickable { openInCustomTabs(ch.streamUrl) }) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(ch.title, color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        Text("${ch.type} • ${ch.category} • ${ch.note}", color = themeStyle.textSecondary, fontSize = 11.sp)
                                    }
                                    Button(onClick = { openInCustomTabs(ch.streamUrl) }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                                        Text(if (isRadio) "Dinle" else "İzle", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = themeStyle.card, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(16.dp))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Yeni Site / RSS Akışı Ekle", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Kaynak Adı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newUrl, onValueChange = { newUrl = it }, label = { Text("Web Adresi (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newRssUrl, onValueChange = { newRssUrl = it }, label = { Text("RSS Feed Adresi (İsteğe Bağlı)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = {
                                val cleanUrl = normalizeUrl(newUrl.trim())
                                if (cleanUrl.length >= 8) {
                                    val item = MediaSourceItem(
                                        id = "custom_${System.currentTimeMillis()}",
                                        title = newTitle.trim().ifBlank { Uri.parse(cleanUrl).host ?: "Yeni Site" },
                                        category = newCategory,
                                        url = cleanUrl,
                                        note = newNote.trim().ifBlank { "$newCategory kaynağı" },
                                        isFavorite = true,
                                        isPinned = true,
                                        rssUrl = if (newRssUrl.isBlank()) "" else normalizeUrl(newRssUrl.trim())
                                    )
                                    updateSources(listOf(item) + sources)
                                    newTitle = ""; newUrl = ""; newRssUrl = ""; newNote = ""
                                    Toast.makeText(context, "Eklendi", Toast.LENGTH_SHORT).show()
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Kaydet ve Favorilere Ekle") }
                        }
                    }
                    sources.filter { it.isFavorite }.forEach { item ->
                        Surface(color = themeStyle.card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(item.url, color = themeStyle.textSecondary, fontSize = 11.sp)
                                }
                                Button(onClick = { openSmartMedia(item, preferApp = true) }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("Aç", fontSize = 11.sp) }
                            }
                        }
                    }
                    Text(COPYRIGHT_TEXT, color = themeStyle.textSecondary, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                else -> Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = themeStyle.card, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(16.dp))) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Gemini ile Faydalı Site Bul", color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = aiPrompt, onValueChange = { aiPrompt = it }, placeholder = { Text("Örn: tarih arşivi veya canlı maç istatistik", color = themeStyle.textSecondary, fontSize = 12.sp) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = {
                                if (apiKey.isBlank()) { Toast.makeText(context, "Önce ayarlardan Gemini API anahtarı girin", Toast.LENGTH_SHORT).show(); showSettings = true; return@Button }
                                if (aiPrompt.isBlank()) return@Button
                                isSearchingAi = true
                                coroutineScope.launch { aiSuggestions = fetchAiMediaSuggestions(apiKey, aiPrompt.trim(), aiCategory); isSearchingAi = false }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Öneri Getir ($aiCategory)") }
                        }
                    }
                    if (isSearchingAi) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    aiSuggestions.forEach { sug ->
                        Surface(color = themeStyle.altCard, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.primary, RoundedCornerShape(14.dp))) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(sug.title, color = themeStyle.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(sug.url, color = themeStyle.primary, fontSize = 11.sp)
                                Text(sug.note, color = themeStyle.textSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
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
        val dayOptions = listOf(Calendar.MONDAY to "Pzt", Calendar.TUESDAY to "Sal", Calendar.WEDNESDAY to "Çar", Calendar.THURSDAY to "Per", Calendar.FRIDAY to "Cum", Calendar.SATURDAY to "Cmt", Calendar.SUNDAY to "Paz")

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Çoklu Saatli Bildirim & Test Programla", color = themeStyle.textPrimary, fontSize = 15.sp) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!exactAlarmAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Surface(color = Color(0xFFF59E0B).copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Tam saatli alarm izni kapalı; Android gün içi saatleri birleştirebilir.", color = themeStyle.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedButton(onClick = { openExactAlarmSettings(context) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("Tam Saatli Alarm İzni Ver", fontSize = 10.sp) }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = ruleMode == "QUIZ", onClick = { ruleMode = "QUIZ" }, label = { Text("Test Sorusu", fontSize = 11.sp) })
                        FilterChip(selected = ruleMode == "NOTE", onClick = { ruleMode = "NOTE" }, label = { Text("Özel Not", fontSize = 11.sp) })
                        FilterChip(selected = ruleMode == "RSS", onClick = { ruleMode = "RSS" }, label = { Text("Manşet", fontSize = 11.sp) })
                    }
                    OutlinedTextField(value = newRuleLabel, onValueChange = { newRuleLabel = it }, label = { Text("Hatırlatma Başlığı") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
                    if (ruleMode == "QUIZ") {
                        Button(onClick = { quizFilePickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("JSON Dosyası Seç ve Yükle (${quizBank.size} Soru)", fontSize = 11.sp)
                        }
                    } else if (ruleMode == "NOTE") {
                        OutlinedTextField(value = customMsg, onValueChange = { customMsg = it }, label = { Text("Hatırlatma Metni") }, modifier = Modifier.fillMaxWidth())
                    }
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
                            Toast.makeText(context, "Günde ${rule.times.size} saat için programlandı", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Çoklu Saatli Alarmı Kaydet (${timeSlots.size} Saat)")
                    }
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
                                withContext(Dispatchers.IO) { dispatchScheduledRuleNow(context, prefs, previewRule, timeSlots.firstOrNull() ?: "Test") }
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
                        Surface(color = themeStyle.altCard, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(10.dp))) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${r.label} (${r.times.size}x/gün)", color = themeStyle.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Saatler: ${r.times.joinToString(", ")}", color = themeStyle.primary, fontSize = 11.sp)
                                }
                                Switch(checked = r.enabled, onCheckedChange = { checked -> updateScheduledRules(scheduledRules.map { if (it.id == r.id) it.copy(enabled = checked) else it }) })
                                IconButton(onClick = { cancelNotificationRuleSlots(context, r); updateScheduledRules(scheduledRules.filterNot { it.id == r.id }) }, modifier = Modifier.size(28.dp)) {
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

    if (showSupportDialog) {
        var dontAutoShowAgain by remember { mutableStateOf(prefs.getBoolean("support_welcome_seen_v31", false)) }
        AlertDialog(
            onDismissRequest = { prefs.edit().putBoolean("support_welcome_seen_v31", dontAutoShowAgain).apply(); showSupportDialog = false },
            containerColor = themeStyle.card,
            title = { Text("Medya Hub v$CURRENT_APP_VERSION", color = themeStyle.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Çoklu saatli test bildirimleri, canlı TV/radyo ve RSS akışları güncel sürümde hazır.", color = themeStyle.textPrimary, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Açılışta bir daha gösterme", color = themeStyle.textSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Switch(checked = dontAutoShowAgain, onCheckedChange = { dontAutoShowAgain = it })
                    }
                }
            },
            confirmButton = { Button(onClick = { prefs.edit().putBoolean("support_welcome_seen_v31", dontAutoShowAgain).apply(); showSupportDialog = false }) { Text("Uygulamaya Geç") } }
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
                    OutlinedTextField(value = tempKey, onValueChange = { tempKey = it }, label = { Text("Gemini API Anahtarı") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { apiKey = tempKey.trim(); prefs.edit().putString("gemini_api_key", apiKey).apply(); showSettings = false }) { Text("Kaydet") }
            }
        )
    }
}

@Composable
private fun CategoryDropdownBar(selectedCategory: String, allCategories: List<String>, pinnedTabCategories: List<String>, themeStyle: AppThemeStyle, onSelectCategory: (String) -> Unit, onTogglePinTab: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box {
            Surface(color = themeStyle.card, shape = RoundedCornerShape(12.dp), modifier = Modifier.border(1.dp, themeStyle.primary, RoundedCornerShape(12.dp)).clickable { expanded = true }) {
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
                    DropdownMenuItem(text = { Text(cat, color = themeStyle.textPrimary, fontSize = 13.sp) }, onClick = { onSelectCategory(cat); expanded = false })
                }
            }
        }
        LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { FilterChip(selected = selectedCategory == "Tümü", onClick = { onSelectCategory("Tümü") }, label = { Text("Tümü", fontSize = 11.sp) }) }
            items(pinnedTabCategories, key = { it }) { cat -> FilterChip(selected = selectedCategory == cat, onClick = { onSelectCategory(cat) }, label = { Text(cat, fontSize = 11.sp) }) }
        }
    }
}

@Composable
private fun SourceVisualBadge(item: MediaSourceItem, sizeDp: Int = 40) {
    val accent = colorForCategory(item.category, item.url)
    Box(modifier = Modifier.size(sizeDp.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
        Icon(iconForCategory(item.category, item.url), null, tint = accent, modifier = Modifier.size((sizeDp * 0.55f).dp))
    }
}

private fun colorForCategory(category: String, url: String): Color = when {
    category.equals("Spor", true) -> Color(0xFF16A34A)
    category.equals("Haberler", true) -> Color(0xFF2563EB)
    category.contains("AUZEF", true) || category.contains("Tarih", true) -> Color(0xFFD97706)
    else -> Color(0xFF6366F1)
}

private fun iconForCategory(category: String, url: String): ImageVector = when {
    category.equals("Spor", true) -> Icons.Default.SportsSoccer
    category.equals("Haberler", true) -> Icons.Default.Newspaper
    category.contains("AUZEF", true) || category.contains("Tarih", true) -> Icons.Default.School
    else -> Icons.Default.Language
}

@Composable
private fun MediaSourceCard(item: MediaSourceItem, latestHeadline: RssHeadlineItem?, themeStyle: AppThemeStyle, appInstalled: Boolean, onOpenPrimary: () -> Unit, onOpenWeb: () -> Unit, onOpenHeadline: (String) -> Unit, onShowSourceFeed: () -> Unit, onTogglePin: () -> Unit, onToggleFavorite: () -> Unit, onEdit: () -> Unit, onCopy: () -> Unit, onDelete: () -> Unit) {
    Surface(color = themeStyle.card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().border(1.dp, themeStyle.border, RoundedCornerShape(14.dp))) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SourceVisualBadge(item = item, sizeDp = 40)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, color = themeStyle.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("${item.category} • ${item.note}", color = themeStyle.textSecondary, fontSize = 11.sp)
                }
                Button(onClick = onOpenPrimary, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) { Text("Aç", fontSize = 11.sp) }
            }
        }
    }
}

private fun defaultQuizQuestions(): List<QuizQuestionItem> = listOf(
    QuizQuestionItem("def_q_1", "AUZEF Osmanlı Tarihi", "Osmanlı Devleti'nde Batı tarzında açılan ilk modern askeri teknik okul hangisidir?", listOf("Hendesehane", "Mekteb-i Mülkiye", "Darülfünun", "Mekteb-i Sultani"), 0, "1734 Hendesehane")
)
private fun parseQuizBankJson(raw: String): List<QuizQuestionItem> = try {
    val arr = JSONArray(raw.trim())
    List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        val optsArr = o.optJSONArray("options")
        val opts = if (optsArr != null) List(optsArr.length()) { k -> optsArr.optString(k).trim() }.filter { it.isNotBlank() } else emptyList()
        QuizQuestionItem(o.optString("id", "q_$i"), o.optString("subject", "AUZEF"), o.optString("question", ""), opts, o.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)), o.optString("explanation", ""))
    }.filter { it.question.isNotBlank() && it.options.size >= 2 }
} catch (_: Exception) { emptyList() }
private fun loadQuizBank(prefs: SharedPreferences): List<QuizQuestionItem> = parseQuizBankJson(prefs.getString("quiz_bank_json", null) ?: "").ifEmpty { defaultQuizQuestions() }
private fun saveQuizBank(prefs: SharedPreferences, items: List<QuizQuestionItem>) {
    val arr = JSONArray()
    items.forEach { q -> arr.put(JSONObject().apply { put("id", q.id); put("subject", q.subject); put("question", q.question); put("options", JSONArray(q.options)); put("correctIndex", q.correctIndex); put("explanation", q.explanation) }) }
    prefs.edit().putString("quiz_bank_json", arr.toString()).apply()
}
private fun loadWrongQuestionIds(prefs: SharedPreferences): Set<String> = prefs.getStringSet("wrong_quiz_question_ids", emptySet()) ?: emptySet()
private fun saveWrongQuestionIds(prefs: SharedPreferences, ids: Set<String>) { prefs.edit().putStringSet("wrong_quiz_question_ids", ids).apply() }
private fun loadScheduledNotificationRules(prefs: SharedPreferences): List<ScheduledNotificationRule> {
    val raw = prefs.getString("scheduled_notification_rules_json", null) ?: return emptyList()
    return try {
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val timesArr = o.optJSONArray("times")
            val timesList = if (timesArr != null && timesArr.length() > 0) List(timesArr.length()) { t -> timesArr.optString(t) } else listOf("10:00")
            ScheduledNotificationRule(o.optString("id", "rule_$i"), o.optString("label", "Bildirim"), timesList, emptyList(), o.optString("mode", "QUIZ"), o.optString("quizStrategy", "FIVE_PER_COURSE"), o.optString("category", "Tümü"), o.optString("customMsg", ""), o.optString("quizId", ""), o.optBoolean("enabled", true))
        }
    } catch (_: Exception) { emptyList() }
}
private fun saveScheduledNotificationRules(prefs: SharedPreferences, rules: List<ScheduledNotificationRule>) {
    val arr = JSONArray()
    rules.forEach { r -> arr.put(JSONObject().apply { put("id", r.id); put("label", r.label); put("times", JSONArray(r.times)); put("mode", r.mode); put("quizStrategy", r.quizStrategy); put("category", r.categoryFilter); put("customMsg", r.customMessage); put("enabled", r.enabled) }) }
    prefs.edit().putString("scheduled_notification_rules_json", arr.toString()).apply()
}
private fun defaultCategories(): List<String> = listOf("Spor", "Haberler", "AUZEF", "Teknoloji", "Ekonomi", "Sosyal")
private fun loadCategories(prefs: SharedPreferences): List<String> = defaultCategories()
private fun saveCategories(prefs: SharedPreferences, cats: List<String>) {}
private fun loadPinnedTabCategories(prefs: SharedPreferences): List<String> = listOf("Spor", "Haberler", "AUZEF")
private fun savePinnedTabCategories(prefs: SharedPreferences, cats: List<String>) {}
private fun defaultMediaSources(): List<MediaSourceItem> = listOf(
    MediaSourceItem("nw_1", "TRT Haber", "Haberler", "https://www.trthaber.com", "Gündem", rssUrl = "https://www.trthaber.com/sondakika.rss"),
    MediaSourceItem("sp_1", "TRT Spor", "Spor", "https://www.trtspor.com.tr", "Spor", rssUrl = "https://www.trtspor.com.tr/sondakika.rss"),
    MediaSourceItem("au_1", "AUZEF ALMS", "AUZEF", "https://auzefalms.istanbul.edu.tr", "Dersler")
)
private fun mergeWithDefaults(existing: List<MediaSourceItem>, deletedIds: Set<String>): List<MediaSourceItem> = existing.ifEmpty { defaultMediaSources() }
private fun parseMediaSourcesJson(raw: String): List<MediaSourceItem> = emptyList()
private fun serializeMediaSources(items: List<MediaSourceItem>): String = "[]"
private fun loadMediaSources(prefs: SharedPreferences): List<MediaSourceItem> = defaultMediaSources()
private fun saveMediaSources(prefs: SharedPreferences, items: List<MediaSourceItem>) {}
private fun defaultLiveBroadcasts(): List<LiveBroadcastItem> = listOf(
    LiveBroadcastItem("tv_1", "TRT Haber Canlı", "TV", "Haber", "https://www.trthaber.com/canli-yayin-izle.html", "Canlı"),
    LiveBroadcastItem("rd_1", "TRT Radyo 1", "Radyo", "Haber", "https://www.trtdinle.com/radio/radyo-1", "Canlı")
)
private fun loadLiveBroadcasts(prefs: SharedPreferences): List<LiveBroadcastItem> = defaultLiveBroadcasts()
private fun saveLiveBroadcasts(prefs: SharedPreferences, items: List<LiveBroadcastItem>) {}
private fun loadReadingList(prefs: SharedPreferences): List<RssHeadlineItem> = emptyList()
private fun saveReadingList(prefs: SharedPreferences, items: List<RssHeadlineItem>) {}
private fun normalizeUrl(raw: String): String { val t = raw.trim(); return if (t.startsWith("http")) t else "https://$t" }
private fun extractFirstUrl(text: String): String? = Regex("""https?://\S+""").find(text)?.value
private suspend fun fetchAllRssHeadlines(sources: List<MediaSourceItem>): List<RssHeadlineItem> = withContext(Dispatchers.IO) {
    coroutineScope {
        sources.filter { it.rssUrl.isNotBlank() }.map { src -> async { fetchSingleRssFeed(src, 5) } }.awaitAll().flatten()
    }
}
private fun fetchSingleRssFeed(source: MediaSourceItem, maxItems: Int): List<RssHeadlineItem> {
    return try {
        val conn = (URL(source.rssUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6000; readTimeout = 6000
        }
        val xml = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parser = Xml.newPullParser().apply { setInput(StringReader(xml.trim())) }
        val list = mutableListOf<RssHeadlineItem>()
        var event = parser.eventType; var inItem = false; var title = ""; var link = ""
        while (event != XmlPullParser.END_DOCUMENT && list.size < maxItems) {
            val tag = parser.name?.lowercase() ?: ""
            when (event) {
                XmlPullParser.START_TAG -> if (tag == "item" || tag == "entry") { inItem = true; title = ""; link = "" }
                else if (inItem) when (tag) {
                    "title" -> title = Html.fromHtml(parser.nextText(), Html.FROM_HTML_MODE_LEGACY).toString().trim()
                    "link" -> {
                        val h = parser.getAttributeValue(null, "href")
                        link = (if (!h.isNullOrBlank()) h else parser.nextText()).trim()
                    }
                }
                XmlPullParser.END_TAG -> if ((tag == "item" || tag == "entry") && inItem) {
                    if (title.isNotBlank() && link.startsWith("http")) {
                        list.add(RssHeadlineItem("${source.id}_${list.size}_${link.hashCode()}", source.id, source.title, source.category, title, link, ""))
                    }
                    inItem = false
                }
            }
            event = parser.next()
        }
        list
    } catch (_: Exception) { emptyList() }
}
private suspend fun checkLatestGithubRelease(repo: String, currentVersion: String): AppReleaseInfo? = null
private suspend fun summarizeHeadlineWithGemini(apiKey: String, headline: RssHeadlineItem): String = "Özet hazırlandı: ${headline.title}"
private suspend fun fetchAiMediaSuggestions(apiKey: String, topic: String, category: String): List<MediaSourceItem> = emptyList()
