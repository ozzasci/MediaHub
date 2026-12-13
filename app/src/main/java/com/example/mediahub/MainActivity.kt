package com.example.mediahub

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class MediaSourceItem(
    val id: String,
    val title: String,
    val category: String,
    val url: String,
    val note: String,
    val androidPackage: String? = null,
    val isFavorite: Boolean = false,
    val openCount: Int = 0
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

    var selectedTab by remember { mutableIntStateOf(if (initialSharedUrl != null) 2 else 0) }
    var categoryFilter by remember { mutableStateOf("Tümü") }
    var sortMode by remember { mutableStateOf("Varsayılan") }
    var searchQuery by remember { mutableStateOf("") }

    var sources by remember { mutableStateOf(loadMediaSources(prefs)) }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var showSettings by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MediaSourceItem?>(null) }

    var aiPrompt by remember { mutableStateOf("") }
    var aiCategory by remember { mutableStateOf("Spor") }
    var isSearchingAi by remember { mutableStateOf(false) }
    var aiSuggestions by remember { mutableStateOf<List<MediaSourceItem>>(emptyList()) }

    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Haberler") }
    var newUrl by remember { mutableStateOf(initialSharedUrl ?: "") }
    var newNote by remember { mutableStateOf("") }

    fun updateSources(next: List<MediaSourceItem>) {
        sources = next
        saveMediaSources(prefs, next)
    }

    fun incrementOpenCount(id: String) {
        updateSources(sources.map { if (it.id == id) it.copy(openCount = it.openCount + 1) else it })
    }

    fun openInCustomTabs(rawUrl: String) {
        try {
            val normalized = normalizeUrl(rawUrl)
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabsIntent.launchUrl(context, Uri.parse(normalized))
        } catch (_: Exception) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizeUrl(rawUrl)))
                context.startActivity(browserIntent)
            } catch (_: Exception) {
                Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
            }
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
            context.startActivity(Intent.createChooser(send, "Medya Hub Yedeği Paylaş"))
        } catch (_: Exception) {
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Medya Hub v1.1", color = textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Spor • Haberler • Sosyal Medya", color = textSecondary, fontSize = 11.sp)
                    }
                },
                actions = {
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
                    label = { Text("Akış", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Groups, null) },
                    label = { Text("Sosyal", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Bookmark, null) },
                    label = { Text("Kaydedilen", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.AutoAwesome, null) },
                    label = { Text("AI Bul", fontSize = 11.sp) }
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
                        placeholder = { Text("Spor, haber veya kaynak ara...", color = textSecondary, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = textSecondary) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tümü", "Spor", "Haberler", "Sosyal").forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Varsayılan", "En Sık Açılan", "A-Z").forEach { mode ->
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
                                item.note.contains(searchQuery, true) ||
                                item.url.contains(searchQuery, true)
                            catOk && qOk
                        }
                        when (sortMode) {
                            "En Sık Açılan" -> base.sortedByDescending { it.openCount }
                            "A-Z" -> base.sortedBy { it.title.lowercase() }
                            else -> base
                        }
                    }

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered, key = { it.id }) { item ->
                            MediaSourceCard(
                                item = item,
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
                    val socialItems = remember(sources) { sources.filter { it.category == "Sosyal" } }
                    Text("Sosyal Medya & İletişim Platformları", color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Uygulama yüklüyse doğrudan açar; Web butonuyla tarayıcı oturumunda açabilirsiniz.", color = textSecondary, fontSize = 12.sp)

                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(socialItems, key = { it.id }) { item ->
                            MediaSourceCard(
                                item = item,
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

                2 -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = cardColor,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Yeni Site / Bağlantı Ekle", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                label = { Text("Kaynak Adı") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Spor", "Haberler", "Sosyal").forEach { cat ->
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
                                    val title = newTitle.trim().ifBlank { Uri.parse(cleanUrl).host ?: "Yeni Site" }
                                    val item = MediaSourceItem(
                                        id = "custom_${System.currentTimeMillis()}",
                                        title = title,
                                        category = newCategory,
                                        url = cleanUrl,
                                        note = newNote.trim().ifBlank { "Özel eklenen kaynak" },
                                        isFavorite = true
                                    )
                                    updateSources(listOf(item) + sources)
                                    newTitle = ""
                                    newUrl = ""
                                    newNote = ""
                                    Toast.makeText(context, "Kaydedildi", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Listeye ve Favorilere Ekle")
                            }
                        }
                    }

                    val favs = sources.filter { it.isFavorite }
                    Text("Favoriler (${favs.size})", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                            Text("Aradığınız konuyu yazın; önerilen siteleri tek dokunuşla akışa ekleyin.", color = textSecondary, fontSize = 12.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Spor", "Haberler", "Sosyal").forEach { cat ->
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
                                placeholder = { Text("Örn: canlı basketbol istatistik veya ekonomi haberleri", color = textSecondary, fontSize = 12.sp) },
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
                                Text("Öneri Getir")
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
                                Text(sug.title, color = textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(sug.note, color = textSecondary, fontSize = 11.sp)
                                Text(sug.url, color = Color(0xFF0A84FF), fontSize = 11.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val saved = sug.copy(id = "ai_${System.currentTimeMillis()}", isFavorite = true)
                                            updateSources(listOf(saved) + sources)
                                            Toast.makeText(context, "Akışa eklendi", Toast.LENGTH_SHORT).show()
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
        var editNote by remember(current.id) { mutableStateOf(current.note) }
        var editCategory by remember(current.id) { mutableStateOf(current.category) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            containerColor = cardColor,
            title = { Text("Kaynağı Düzenle", color = textPrimary, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Başlık") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Spor", "Haberler", "Sosyal").forEach { cat ->
                            FilterChip(selected = editCategory == cat, onClick = { editCategory = cat }, label = { Text(cat, fontSize = 11.sp) })
                        }
                    }
                    OutlinedTextField(value = editUrl, onValueChange = { editUrl = it }, label = { Text("URL") }, singleLine = true)
                    OutlinedTextField(value = editNote, onValueChange = { editNote = it }, label = { Text("Not") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanUrl = normalizeUrl(editUrl)
                    if (cleanUrl.length >= 8 && editTitle.isNotBlank()) {
                        updateSources(
                            sources.map {
                                if (it.id == current.id) {
                                    it.copy(
                                        title = editTitle.trim(),
                                        category = editCategory,
                                        url = cleanUrl,
                                        note = editNote.trim()
                                    )
                                } else it
                            }
                        )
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
private fun MediaSourceCard(
    item: MediaSourceItem,
    cardColor: Color,
    borderColor: Color,
    textPrimary: Color,
    textSecondary: Color,
    appInstalled: Boolean,
    onOpenPrimary: () -> Unit,
    onOpenWeb: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        color = cardColor,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().border(1.dp, borderColor, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                }
            }
        }
    }
}

private fun defaultMediaSources(): List<MediaSourceItem> = listOf(
    MediaSourceItem("sp_1", "Mackolik", "Spor", "https://www.mackolik.com", "Canlı maç skorları ve puan durumları"),
    MediaSourceItem("sp_2", "SofaScore", "Spor", "https://www.sofascore.com", "Detaylı maç istatistikleri ve fikstür"),
    MediaSourceItem("sp_3", "TRT Spor", "Spor", "https://www.trtspor.com.tr", "Spor haberleri ve canlı yayınlar"),
    MediaSourceItem("sp_4", "NTV Spor", "Spor", "https://www.ntvspor.net", "Gündem spor haberleri ve transfer"),
    MediaSourceItem("sp_5", "A Spor", "Spor", "https://www.aspor.com.tr", "Canlı yayın ve son dakika spor gelişmeleri"),
    MediaSourceItem("sp_6", "beIN SPORTS TR", "Spor", "https://beinsports.com.tr", "Süper Lig özetleri ve maç merkezi"),
    MediaSourceItem("sp_7", "Fanatik", "Spor", "https://www.fanatik.com.tr", "Transfer gündemi ve spor yorumları"),
    MediaSourceItem("sp_8", "Fotomaç", "Spor", "https://www.fotomac.com.tr", "Kulüp haberleri ve canlı skor"),
    MediaSourceItem("nw_1", "NTV Haber", "Haberler", "https://www.ntv.com.tr", "Gündem, ekonomi ve dünya haberleri"),
    MediaSourceItem("nw_2", "BBC Türkçe", "Haberler", "https://www.bbc.com/turkce", "Uluslararası haber ve analizler"),
    MediaSourceItem("nw_3", "Reuters", "Haberler", "https://www.reuters.com", "Küresel son dakika haber ajansı"),
    MediaSourceItem("nw_4", "Anadolu Ajansı", "Haberler", "https://www.aa.com.tr/tr", "Resmi haber akışı ve son dakika"),
    MediaSourceItem("nw_5", "TRT Haber", "Haberler", "https://www.trthaber.com", "Türkiye ve dünyadan güncel haberler"),
    MediaSourceItem("nw_6", "Habertürk", "Haberler", "https://www.haberturk.com", "Ekonomi, siyaset ve manşetler"),
    MediaSourceItem("so_1", "YouTube", "Sosyal", "https://m.youtube.com", "Video akışı ve kanallar", "com.google.android.youtube"),
    MediaSourceItem("so_2", "X (Twitter)", "Sosyal", "https://x.com", "Canlı gündem ve paylaşımlar", "com.twitter.android"),
    MediaSourceItem("so_3", "Instagram", "Sosyal", "https://www.instagram.com", "Fotoğraf, reels ve hikaye akışı", "com.instagram.android"),
    MediaSourceItem("so_4", "Reddit", "Sosyal", "https://www.reddit.com", "Konu bazlı topluluk tartışmaları", "com.reddit.frontpage"),
    MediaSourceItem("so_5", "LinkedIn", "Sosyal", "https://www.linkedin.com", "Profesyonel ağ ve sektör paylaşımları", "com.linkedin.android"),
    MediaSourceItem("so_6", "Telegram Web", "Sosyal", "https://web.telegram.org", "Mesajlaşma ve kanallar", "org.telegram.messenger")
)

private fun mergeWithDefaults(existing: List<MediaSourceItem>): List<MediaSourceItem> {
    val existingIds = existing.map { it.id }.toSet()
    val missingDefaults = defaultMediaSources().filterNot { it.id in existingIds }
    return existing + missingDefaults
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
                openCount = o.optInt("cnt", 0)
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
                put("cnt", it.openCount)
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
