package com.example.mediahub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.text.Html
import android.util.Xml
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private const val CURRENT_APP_VERSION = "1.9"
private const val GITHUB_REPO = "ozzasci/MediaHub"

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

data class AppReleaseInfo(
    val latestVersion: String,
    val releaseTitle: String,
    val downloadUrl: String,
    val hasUpdate: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedUrl = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            extractFirstUrl(intent.getStringExtra(Intent.EXTRA_TEXT) ?: "")
        } else {
            null
        }

        setContent {
            val prefs = remember { getSharedPreferences("MediaHubPrefs", Context.MODE_PRIVATE) }
            var isLightTheme by remember { mutableStateOf(prefs.getBoolean("light_theme", true)) }

            val scheme = if (isLightTheme) {
                lightColorScheme(
                    primary = Color(0xFF0A84FF),
                    secondary = Color(0xFF16A34A),
                    background = Color(0xFFF1F5F9),
                    surface = Color(0xFFFFFFFF)
                )
            } else {
                darkColorScheme(
                    primary = Color(0xFF0A84FF),
                    secondary = Color(0xFF30D158),
                    background = Color(0xFF0B0D12),
                    surface = Color(0xFF151922)
                )
            }

            MaterialTheme(colorScheme = scheme) {
                MediaHubApp(
                    isLightTheme = isLightTheme,
                    initialSharedUrl = sharedUrl,
                    onToggleTheme = {
                        isLightTheme = !isLightTheme
                        prefs.edit().putBoolean("light_theme", isLightTheme).apply()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaHubApp(
    isLightTheme: Boolean,
    initialSharedUrl: String?,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("MediaHubPrefs", Context.MODE_PRIVATE) }
    val coroutineScope = rememberCoroutineScope()

    val bgColor = if (isLightTheme) Color(0xFFF1F5F9) else Color(0xFF0B0D12)
    val barColor = if (isLightTheme) Color(0xFFFFFFFF) else Color(0xFF121620)
    val cardColor = if (isLightTheme) Color(0xFFFFFFFF) else Color(0xFF151922)
    val altCardColor = if (isLightTheme) Color(0xFFE0F2FE) else Color(0xFF172033)
    val borderColor = if (isLightTheme) Color(0xFFCBD5E1) else Color(0xFF252B3B)
    val textPrimary = if (isLightTheme) Color(0xFF0F172A) else Color.White
    val textSecondary = if (isLightTheme) Color(0xFF475569) else Color(0xFF9EA6B8)

    var selectedTab by remember { mutableIntStateOf(if (initialSharedUrl != null) 3 else 0) }
    var categories by remember { mutableStateOf(loadCategories(prefs)) }
    var categoryFilter by remember { mutableStateOf("Tümü") }
    var rssCategoryFilter by remember { mutableStateOf("Tümü") }
    var rssSourceFilter by remember { mutableStateOf("Tümü") }
    var rssSearchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("Sabitlenenler") }
    var searchQuery by remember { mutableStateOf("") }

    var sources by remember { mutableStateOf(loadMediaSources(prefs)) }
    var headlines by remember { mutableStateOf<List<RssHeadlineItem>>(emptyList()) }
    var readingList by remember { mutableStateOf(loadReadingList(prefs)) }
    var isLoadingRss by remember { mutableStateOf(false) }

    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var showSettings by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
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

    fun updateReadingList(next: List<RssHeadlineItem>) {
        readingList = next
        saveReadingList(prefs, next)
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

    val updateAvailable = releaseInfo?.hasUpdate == true

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Medya Hub v$CURRENT_APP_VERSION", color = textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${headlines.size} Manşet • ${readingList.size} Okuma Listesi", color = textSecondary, fontSize = 11.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { triggerUpdateCheck() }) {
                        Icon(
                            Icons.Default.SystemUpdate,
                            contentDescription = "Güncelleme",
                            tint = if (updateAvailable) Color(0xFF16A34A) else Color(0xFF0EA5E9)
                        )
                    }
                    IconButton(onClick = { showCategoryDialog = true }) {
                        Icon(Icons.Default.Category, contentDescription = "Kategoriler", tint = Color(0xFF8B5CF6))
                    }
                    IconButton(onClick = { showBackupDialog = true }) {
                        Icon(Icons.Default.Backup, contentDescription = "Yedekle", tint = Color(0xFF16A34A))
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(Icons.Default.LightMode, contentDescription = "Tema", tint = Color(0xFFF59E0B))
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color(0xFF0A84FF))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = barColor)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = barColor) {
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
                    icon = { Icon(Icons.Default.Groups, null) },
                    label = { Text("Sosyal", fontSize = 10.sp) }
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
                        placeholder = { Text("Spor, haber, kategori veya site ara...", color = textSecondary, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = textSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            FilterChip(
                                selected = categoryFilter == "Tümü",
                                onClick = { categoryFilter = "Tümü" },
                                label = { Text("Tümü", fontSize = 11.sp) }
                            )
                        }
                        items(categories) { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { showCategoryDialog = true },
                                label = { Text("+ Kategori", fontSize = 11.sp, color = Color(0xFF0A84FF)) }
                            )
                        }
                    }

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
                                cardColor = cardColor,
                                borderColor = if (item.isPinned) Color(0xFF0A84FF) else borderColor,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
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
                                onCopy = { copyToClipboard(item.url) }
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
                            Text("Canlı RSS Haber & Spor Manşetleri", color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Haberi okuyabilir, sonra okumak için kaydedebilir veya özetletebilirsiniz.", color = textSecondary, fontSize = 11.sp)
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
                        placeholder = { Text("Manşet başlıklarında ara...", color = textSecondary, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = textSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (isLoadingRss) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    val rssSources = remember(sources) { sources.filter { it.rssUrl.isNotBlank() } }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = rssCategoryFilter == "Tümü" && rssSourceFilter == "Tümü" && rssSearchQuery.isBlank(),
                                onClick = {
                                    rssCategoryFilter = "Tümü"
                                    rssSourceFilter = "Tümü"
                                    rssSearchQuery = ""
                                },
                                label = { Text("Tümü (${headlines.size})", fontSize = 11.sp) }
                            )
                        }
                        items(categories.filter { cat -> rssSources.any { it.category == cat } }) { cat ->
                            FilterChip(
                                selected = rssCategoryFilter == cat && rssSourceFilter == "Tümü",
                                onClick = {
                                    rssCategoryFilter = cat
                                    rssSourceFilter = "Tümü"
                                },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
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
                            color = cardColor,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Eşleşen manşet bulunamadı", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Filtreyi temizleyebilir veya Yenile butonuna basarak güncel başlıkları çekebilirsiniz.", color = textSecondary, fontSize = 12.sp)
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(visibleHeadlines, key = { it.id }) { h ->
                                val isSaved = readingList.any { it.link == h.link }
                                Surface(
                                    color = cardColor,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, borderColor, RoundedCornerShape(14.dp))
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
                                                        Text(h.pubDate, color = textSecondary, fontSize = 10.sp)
                                                    }
                                                }
                                                Text(
                                                    text = h.title,
                                                    color = textPrimary,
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
                                                    tint = if (isSaved) Color(0xFF16A34A) else Color(0xFF0A84FF),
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
                                                Icon(Icons.Default.Share, "Paylaş", tint = textSecondary, modifier = Modifier.size(16.dp))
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
                    val socialItems = remember(sources) { sources.filter { it.category == "Sosyal" } }
                    Text("Sosyal Medya & İletişim Platformları", color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Uygulama yüklüyse doğrudan açar; Web butonuyla tarayıcı oturumunda açabilirsiniz.", color = textSecondary, fontSize = 12.sp)

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(socialItems, key = { it.id }) { item ->
                            MediaSourceCard(
                                item = item,
                                latestHeadline = latestBySource[item.id],
                                cardColor = cardColor,
                                borderColor = borderColor,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary,
                                appInstalled = isPackageInstalled(item.androidPackage),
                                onOpenPrimary = { openSmartMedia(item, preferApp = true) },
                                onOpenWeb = {
                                    incrementOpenCount(item.id)
                                    openInCustomTabs(item.url)
                                },
                                onOpenHeadline = { url -> openInCustomTabs(url) },
                                onShowSourceFeed = {
                                    rssSourceFilter = item.title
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
                                onCopy = { copyToClipboard(item.url) }
                            )
                        }
                    }
                }

                3 -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (readingList.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Sonra Oku Listesi (${readingList.size})", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { updateReadingList(emptyList()) }) {
                                Text("Tümünü Temizle", fontSize = 11.sp, color = Color(0xFFEF4444))
                            }
                        }
                        readingList.forEach { savedItem ->
                            Surface(
                                color = altCardColor,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Color(0xFF0A84FF).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .clickable { openInCustomTabs(savedItem.link) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${savedItem.sourceTitle} • ${savedItem.category}", color = Color(0xFF0A84FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(savedItem.title, color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { requestHeadlineSummary(savedItem) }) {
                                        Icon(Icons.Default.Summarize, "Özetle", tint = Color(0xFF8B5CF6))
                                    }
                                    IconButton(onClick = {
                                        updateReadingList(readingList.filterNot { it.link == savedItem.link })
                                    }) {
                                        Icon(Icons.Default.Delete, "Sil", tint = textSecondary)
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        color = cardColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Yeni Site / RSS Akışı Ekle", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
                            Text("Kategori Seçin:", color = textSecondary, fontSize = 11.sp)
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
                    Text("Favori Siteler (${favs.size})", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    favs.forEach { item ->
                        Surface(
                            color = cardColor,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SourceVisualBadge(item = item, sizeDp = 36)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("${item.category} • ${item.url}", color = textSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = { openSmartMedia(item, preferApp = true) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Aç", fontSize = 11.sp)
                                }
                                IconButton(
                                    onClick = {
                                        updateSources(
                                            if (item.id.startsWith("custom_") || item.id.startsWith("ai_")) {
                                                sources.filterNot { it.id == item.id }
                                            } else {
                                                sources.map { if (it.id == item.id) it.copy(isFavorite = false) else it }
                                            }
                                        )
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, "Kaldır", tint = textSecondary)
                                }
                            }
                        }
                    }
                }

                else -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = cardColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Gemini ile Faydalı Site Bul", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Hedef kategoriyi seçin ve aradığınız konuyu yazın:", color = textSecondary, fontSize = 12.sp)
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
                                placeholder = { Text("Örn: tarih arşivi veya canlı basketbol istatistik", color = textSecondary, fontSize = 12.sp) },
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
                            color = altCardColor,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF0A84FF), RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SourceVisualBadge(item = sug, sizeDp = 34)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(sug.title, color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("${sug.category} • ${sug.url}", color = Color(0xFF0A84FF), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Text(sug.note, color = textSecondary, fontSize = 11.sp)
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

    summarizingHeadline?.let { target ->
        AlertDialog(
            onDismissRequest = { summarizingHeadline = null },
            containerColor = cardColor,
            title = { Text("Gemini Haber Özeti", color = textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(target.title, color = Color(0xFF0A84FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (isSummarizing) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("Haber içeriği özetleniyor...", color = textSecondary, fontSize = 12.sp)
                    } else {
                        Text(summaryResult, color = textPrimary, fontSize = 13.sp)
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
                TextButton(onClick = { summarizingHeadline = null }) { Text("Kapat", color = textSecondary) }
            }
        )
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            containerColor = cardColor,
            title = { Text("Uygulama Güncelleme Kontrolü", color = textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Mevcut Sürüm: v$CURRENT_APP_VERSION", color = textSecondary, fontSize = 12.sp)
                    if (isCheckingUpdate) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text("GitHub Releases kontrol ediliyor...", color = textSecondary, fontSize = 12.sp)
                    } else {
                        val info = releaseInfo
                        if (info == null) {
                            Text("Sürüm bilgisi alınamadı. İnternet bağlantınızı veya GitHub Releases sayfasını kontrol edin.", color = textSecondary, fontSize = 12.sp)
                        } else if (info.hasUpdate) {
                            Text("Yeni Sürüm Bulundu: ${info.releaseTitle} (v${info.latestVersion})", color = Color(0xFF16A34A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("İndirilen .apk dosyasını açtığınızda kayıtlı verileriniz silinmeden doğrudan güncellenir.", color = textSecondary, fontSize = 12.sp)
                        } else {
                            Text("Uygulamanız güncel (v${info.latestVersion}).", color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                TextButton(onClick = { showUpdateDialog = false }) { Text("Kapat", color = textSecondary) }
            }
        )
    }

    if (showCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            containerColor = cardColor,
            title = { Text("Kategorileri Yönet", color = textPrimary, fontSize = 16.sp) },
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
                                newCatName = ""
                                Toast.makeText(context, "$trimmed eklendi", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Text("Ekle")
                        }
                    }
                    Text("Mevcut Kategoriler:", color = textSecondary, fontSize = 12.sp)
                    LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(categories) { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(iconForCategory(cat, ""), null, tint = colorForCategory(cat, ""), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(cat, color = textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                if (cat !in defaultCategories()) {
                                    IconButton(
                                        onClick = {
                                            val fallback = categories.firstOrNull { it != cat } ?: "Haberler"
                                            updateSources(sources.map { if (it.category == cat) it.copy(category = fallback) else it })
                                            updateCategories(categories.filterNot { it == cat })
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, "Sil", tint = textSecondary, modifier = Modifier.size(16.dp))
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
        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = cardColor,
            title = { Text("Gemini API Ayarı", color = textPrimary) },
            text = {
                OutlinedTextField(
                    value = tempKey,
                    onValueChange = { tempKey = it },
                    label = { Text("Gemini API Anahtarı") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    apiKey = tempKey.trim()
                    prefs.edit().putString("gemini_api_key", apiKey).apply()
                    showSettings = false
                    Toast.makeText(context, "Kaydedildi", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettings = false }) { Text("İptal", color = textSecondary) }
            }
        )
    }

    if (showBackupDialog) {
        var importJsonText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = cardColor,
            title = { Text("JSON Yedekle & Geri Yükle", color = textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tüm kayıtlı kaynaklarınızı ve favorilerinizi dışa aktarabilir veya yapıştırıp geri yükleyebilirsiniz.", color = textSecondary, fontSize = 12.sp)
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
                        updateSources(mergeWithDefaults(parsed))
                        showBackupDialog = false
                        Toast.makeText(context, "${parsed.size} kaynak geri yüklendi", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("İçe Aktar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text("Kapat", color = textSecondary) }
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
            containerColor = cardColor,
            title = { Text("Kaynağı Düzenle", color = textPrimary, fontSize = 16.sp) },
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
                TextButton(onClick = { editingItem = null }) { Text("İptal", color = textSecondary) }
            }
        )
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
        category.contains("Eğitim", true) || category.contains("Tarih", true) -> Color(0xFFD97706)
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
        category.contains("Eğitim", true) || category.contains("Tarih", true) -> Icons.Default.School
        category.contains("Finans", true) || category.contains("Ekonomi", true) -> Icons.Default.TrendingUp
        else -> Icons.Default.Language
    }
}

@Composable
private fun MediaSourceCard(
    item: MediaSourceItem,
    latestHeadline: RssHeadlineItem?,
    cardColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    appInstalled: Boolean,
    onOpenPrimary: () -> Unit,
    onOpenWeb: () -> Unit,
    onOpenHeadline: (String) -> Unit,
    onShowSourceFeed: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        color = cardColor,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SourceVisualBadge(item = item, sizeDp = 42)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(item.title, color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        if (item.openCount > 0) {
                            Spacer(Modifier.width(6.dp))
                            Text("• ${item.openCount}x", color = Color(0xFF0A84FF), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text(
                        "${item.category} • ${item.note}",
                        color = textSecondary,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePin, modifier = Modifier.size(30.dp)) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = "Sabitle",
                        tint = if (item.isPinned) Color(0xFF0A84FF) else textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.Edit, "Düzenle", tint = textSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.ContentCopy, "Kopyala", tint = textSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Favori",
                        tint = if (item.isFavorite) Color(0xFFF59E0B) else textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (latestHeadline != null) {
                Surface(
                    color = colorForCategory(item.category, item.url).copy(alpha = 0.08f),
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
                            color = textPrimary,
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
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android; MediaHub/1.9)")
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

private fun defaultCategories(): List<String> = listOf("Spor", "Haberler", "Sosyal")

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
    MediaSourceItem("nw_3", "Reuters", "Haberler", "https://www.reuters.com", "Küresel son dakika haber ajansı"),
    MediaSourceItem("nw_4", "Anadolu Ajansı", "Haberler", "https://www.aa.com.tr/tr", "Resmi haber akışı ve son dakika", rssUrl = "https://www.aa.com.tr/tr/rss/default?cat=guncel"),
    MediaSourceItem("nw_5", "TRT Haber", "Haberler", "https://www.trthaber.com", "Türkiye ve dünyadan güncel haberler", rssUrl = "https://www.trthaber.com/sondakika.rss"),
    MediaSourceItem("nw_6", "Habertürk", "Haberler", "https://www.haberturk.com", "Ekonomi, siyaset ve manşetler", rssUrl = "https://www.haberturk.com/rss"),
    MediaSourceItem("so_1", "YouTube", "Sosyal", "https://m.youtube.com", "Video akışı ve kanallar", "com.google.android.youtube"),
    MediaSourceItem("so_2", "X (Twitter)", "Sosyal", "https://x.com", "Canlı gündem ve paylaşımlar", "com.twitter.android"),
    MediaSourceItem("so_3", "Instagram", "Sosyal", "https://www.instagram.com", "Fotoğraf, reels ve hikaye akışı", "com.instagram.android"),
    MediaSourceItem("so_4", "Reddit", "Sosyal", "https://www.reddit.com", "Konu bazlı topluluk tartışmaları", "com.reddit.frontpage"),
    MediaSourceItem("so_5", "LinkedIn", "Sosyal", "https://www.linkedin.com", "Profesyonel ağ ve sektör paylaşımları", "com.linkedin.android"),
    MediaSourceItem("so_6", "Telegram Web", "Sosyal", "https://web.telegram.org", "Mesajlaşma ve kanallar", "org.telegram.messenger")
)

private fun mergeWithDefaults(existing: List<MediaSourceItem>): List<MediaSourceItem> {
    val defaultMap = defaultMediaSources().associateBy { it.id }
    val updatedExisting = existing.map { item ->
        if (item.rssUrl.isBlank() && defaultMap[item.id]?.rssUrl?.isNotBlank() == true) {
            item.copy(rssUrl = defaultMap[item.id]!!.rssUrl)
        } else {
            item
        }
    }
    val existingIds = updatedExisting.map { it.id }.toSet()
    val missingDefaults = defaultMediaSources().filterNot { it.id in existingIds }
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
    val raw = prefs.getString("media_sources_json", null) ?: return defaultMediaSources()
    val parsed = parseMediaSourcesJson(raw)
    return if (parsed.isEmpty()) defaultMediaSources() else mergeWithDefaults(parsed)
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
    } catch (e: Exception) {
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
