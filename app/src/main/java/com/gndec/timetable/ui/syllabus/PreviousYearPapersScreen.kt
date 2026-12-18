package com.gndec.timetable.ui.syllabus

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gndec.timetable.ui.motion.pressFeedback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.Locale

private data class PreviousYearPaper(
    val id: String,
    val session: String,
    val title: String,
    val fileName: String,
    val pdfUrl: String,
    val downloadUrl: String,
    /** Lowercased title/fileName/session for phrase search */
    val haystack: String,
    /** Hyphen/space/underscore stripped for course-code matching (HSMC101 ≡ HSMC-101) */
    val compact: String
)

/** Strip separators so HSMC-101, HSMC_101, HSMC 101, HSMC101 all match. */
private fun compactKey(value: String): String =
    value.lowercase(Locale.ROOT).replace(Regex("[-_.\\s·]+"), "")

/**
 * Remote catalog: the paper list lives in this repository as
 * docs/previous_year_papers.json. Editing that file on GitHub updates the app's
 * catalog without shipping a new APK — the app fetches it at runtime.
 *
 * Two equivalent sources are tried in order:
 * 1. raw.githubusercontent.com — the fast CDN copy (occasionally lags a fresh
 *    commit by a few minutes),
 * 2. the GitHub contents API with `raw` accept-header — always current, and it
 *    works unauthenticated for public repositories on the shared rate limit.
 */
private val PAPERS_JSON_SOURCES = listOf(
    "https://raw.githubusercontent.com/lsgzt/nextlecture-android/main/docs/previous_year_papers.json",
    "https://api.github.com/repos/lsgzt/nextlecture-android/contents/docs/previous_year_papers.json"
)

/** Disk cache location under the app's cache dir, so a cold start doesn't re-download. */
private const val PAPERS_CACHE_FILE = "previous_year_papers.json"

/** Cache considered fresh for this long before a re-fetch is attempted. */
private const val PAPERS_CACHE_MAX_AGE_MS = 6 * 60 * 60 * 1000L // 6 hours

private fun parsePapers(json: String): List<PreviousYearPaper> = runCatching {
    val array = JSONObject(json).getJSONArray("papers")
    buildList(array.length()) {
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val title = item.optString("title")
            val fileName = item.optString("fileName")
            val session = item.optString("session")
            val haystack = "$title\n$fileName\n$session".lowercase(Locale.ROOT)
            val compact = compactKey("$title $fileName $session")
            add(
                PreviousYearPaper(
                    id = item.optString("id"),
                    session = session,
                    title = title,
                    fileName = fileName,
                    pdfUrl = item.optString("pdfUrl"),
                    downloadUrl = item.optString("downloadUrl"),
                    haystack = haystack,
                    compact = compact
                )
            )
        }
    }
}.getOrDefault(emptyList())

/**
 * Loads the catalog, preferring the freshest source in order:
 * 1. a fresh (< 6h old) disk cache of the GitHub file,
 * 2. a live fetch from the GitHub raw URL (which then seeds the cache),
 * 3. a stale disk cache (offline but previously downloaded),
 * 4. the bundled asset — an offline first-run fallback.
 * Returns the parsed list plus the origin, so the UI can show where data came from.
 */
private fun loadPreviousYearPapers(context: Context): PapersResult {
    val cache = File(context.cacheDir, PAPERS_CACHE_FILE)
    val cached = runCatching { cache.takeIf { it.isFile }?.let { Pair(it.readText(), it.lastModified()) } }.getOrNull()
    val now = System.currentTimeMillis()
    if (cached != null && now - cached.second < PAPERS_CACHE_MAX_AGE_MS) {
        val papers = parsePapers(cached.first)
        if (papers.isNotEmpty()) return PapersResult(papers, fromCache = true, offline = false)
    }
    val downloaded = PAPERS_JSON_SOURCES.asSequence().mapNotNull { source ->
        runCatching {
            val connection = java.net.URL(source).openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("Cache-Control", "no-cache")
            // The contents-API source returns JSON-wrapped metadata unless asked for raw bytes.
            if (source.contains("api.github.com")) {
                connection.setRequestProperty("Accept", "application/vnd.github.raw+json")
            }
            try {
                if (connection.responseCode !in 200..299) null
                else connection.inputStream.bufferedReader().use { it.readText() }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }.firstOrNull { !it.isNullOrBlank() }
    if (!downloaded.isNullOrBlank()) {
        val papers = parsePapers(downloaded)
        if (papers.isNotEmpty()) {
            runCatching { cache.parentFile?.mkdirs(); cache.writeText(downloaded) }
            return PapersResult(papers, fromCache = false, offline = false)
        }
    }
    // Offline path: fall back to a stale cache first, then the bundled asset.
    if (cached != null) {
        val papers = parsePapers(cached.first)
        if (papers.isNotEmpty()) return PapersResult(papers, fromCache = true, offline = true)
    }
    val bundled = runCatching {
        context.assets.open(PAPERS_CACHE_FILE).bufferedReader().use { it.readText() }
    }.getOrNull().orEmpty()
    return PapersResult(parsePapers(bundled), fromCache = false, offline = true)
}

/** Catalog load outcome; [offline] marks "served from cache or bundle, network failed". */
private data class PapersResult(
    val papers: List<PreviousYearPaper>,
    val fromCache: Boolean,
    val offline: Boolean
)

private fun filterPapers(papers: List<PreviousYearPaper>, query: String): List<PreviousYearPaper> {
    val raw = query.trim().lowercase(Locale.ROOT)
    if (raw.isEmpty()) return papers
    val tokens = raw.split(Regex("\\s+")).filter { it.isNotEmpty() }
    val compactQuery = compactKey(raw)
    return papers.filter { paper ->
        // Phrase / multi-word match on original text (sessions, titles)
        tokens.all { token -> paper.haystack.contains(token) } ||
            // Course-code style: ignore hyphens/spaces (HSMC101 ↔ HSMC-101)
            (compactQuery.length >= 2 && paper.compact.contains(compactQuery))
    }
}

@Composable
fun PreviousYearPapersScreen(
    context: Context,
    onBack: () -> Unit,
    onOpenFrequentlyAsked: () -> Unit = {}
) {
    val papersResult by produceState<PapersResult?>(
        initialValue = null,
        context
    ) {
        value = withContext(Dispatchers.IO) { loadPreviousYearPapers(context) }
    }
    val papers = papersResult?.papers.orEmpty()
    var query by rememberSaveable { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }

    // Debounce so we don't re-filter ~11k rows on every keystroke
    LaunchedEffect(query) {
        delay(140)
        debouncedQuery = query
    }

    val filtered = remember(papers, debouncedQuery) {
        filterPapers(papers, debouncedQuery)
    }
    val uriHandler = LocalUriHandler.current
    val showingSearch = debouncedQuery.trim().isNotEmpty()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    Text("Previous year papers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "Question papers from previous GNDEC examinations",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // The Frequently Asked entry card is temporarily hidden from users.
            // The screen, route and analysis code all stay in the repository —
            // flip this flag (and restore the entry card below) to re-enable.
            // FrequentlyAskedEntryCard(onClick = onOpenFrequentlyAsked)

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Search course code, year..") },
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )

            if (papers.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (papersResult == null) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Couldn't load papers.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                "Check your connection and reopen this page.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "No previous paper matches your search.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    item {
                        Text(
                            if (!showingSearch) {
                                if (papersResult?.offline == true) {
                                    "${papers.size} papers · couldn't reach GitHub, showing saved list"
                                } else {
                                    "${papers.size} papers · live from GitHub repo"
                                }
                            } else {
                                "${filtered.size} matching papers"
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    itemsIndexed(filtered, key = { _, paper -> paper.id }) { index, paper ->
                        val previous = filtered.getOrNull(index - 1)
                        Column(Modifier.animateItem(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            if (previous?.session != paper.session) {
                                Text(
                                    paper.session,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = if (index == 0) 0.dp else 12.dp)
                                )
                            }
                            PreviousYearPaperCard(
                                paper = paper,
                                onOpen = { uriHandler.openUri(paper.pdfUrl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviousYearPaperCard(
    paper: PreviousYearPaper,
    onOpen: () -> Unit
) {
    val cardInteraction = remember { MutableInteractionSource() }
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth().pressFeedback(cardInteraction),
        interactionSource = cardInteraction,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(23.dp)
            )
            Spacer(Modifier.size(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    paper.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    paper.fileName,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.size(8.dp))
            Icon(
                Icons.Default.OpenInNew,
                contentDescription = "Open PDF",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
