package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.IngestedItemEntity
import com.example.data.local.LinkwardenBookmarkEntity
import com.example.data.local.SystemDesignChapterEntity
import com.example.engine.*
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch

private val OrangeAccent = Color(0xFFF97316)
private val GreenAccent = Color(0xFF22C55E)
private val BlueAccent = Color(0xFF38BDF8)
private val PurpleAccent = Color(0xFFA855F7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeEngineHubScreen(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("System Design (28 Cap.)", "Linkwarden Web", "Búsqueda & Ingesta API")

    val chapters by viewModel.systemDesignChapters.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val ingestedItems by viewModel.ingestedItems.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {
        // Tab Selector Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF111111),
            contentColor = OrangeAccent,
            edgePadding = 12.dp,
            divider = { HorizontalDivider(color = Color(0xFF222222)) }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) OrangeAccent else Color(0xFFB4B4B4)
                            )
                        )
                    },
                    modifier = Modifier.testTag("knowledge_tab_$index")
                )
            }
        }

        when (selectedTab) {
            0 -> SystemDesignTab(
                chapters = chapters.ifEmpty { viewModel.systemDesignEngine.allChapters },
                engine = viewModel.systemDesignEngine,
                onSendToChat = onSendToChat
            )
            1 -> LinkwardenTab(
                bookmarks = bookmarks.ifEmpty { viewModel.linkwardenEngine.bookmarks.value },
                engine = viewModel.linkwardenEngine,
                onSendToChat = onSendToChat
            )
            2 -> SearchIngestionTab(
                items = ingestedItems.ifEmpty { viewModel.searchIngestionEngine.ingestedItems.value },
                engine = viewModel.searchIngestionEngine,
                onSendToChat = onSendToChat
            )
        }
    }
}

@Composable
fun SystemDesignTab(
    chapters: List<SystemDesignChapterEntity>,
    engine: SystemDesignKnowledgeEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var selectedChapter by remember { mutableStateOf<SystemDesignChapterEntity?>(null) }
    var outputText by remember { mutableStateOf<String?>(null) }

    // Estimator State
    var estimSystem by remember { mutableStateOf("chat") }
    var estimDau by remember { mutableStateOf("10000000") }
    var estimReqs by remember { mutableStateOf("20") }

    val filteredChapters = remember(searchQuery, chapters) {
        if (searchQuery.isBlank()) chapters else {
            chapters.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.keyPatterns.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF222222))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountTree,
                            contentDescription = null,
                            tint = OrangeAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "System Design Interview (28 Capítulos)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Base de conocimiento con 28 capítulos de arquitectura de alta escala, patrones distribuidos, estimaciones de capacidad y comparador de bases de datos.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), lineHeight = 18.sp)
                    )
                }
            }
        }

        // Search Box
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar en 28 capítulos (ej. Snowflake, Redis, Video)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = OrangeAccent) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = OrangeAccent,
                    unfocusedBorderColor = Color(0xFF333333)
                )
            )
        }

        // Estimator Tool
        item {
            Surface(
                color = Color(0xFF141414),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⚡ Herramienta Rápida: Estimar Capacidad",
                        style = MaterialTheme.typography.labelMedium.copy(color = OrangeAccent, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = estimSystem,
                            onValueChange = { estimSystem = it },
                            label = { Text("Sistema") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        OutlinedTextField(
                            value = estimDau,
                            onValueChange = { estimDau = it },
                            label = { Text("DAU") },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        OutlinedTextField(
                            value = estimReqs,
                            onValueChange = { estimReqs = it },
                            label = { Text("Req/Día") },
                            modifier = Modifier.weight(0.8f),
                            shape = RoundedCornerShape(6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val d = estimDau.toLongOrNull() ?: 10_000_000L
                                val r = estimReqs.toIntOrNull() ?: 20
                                outputText = engine.estimateCapacity(estimSystem, d, r)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("📊 Calcular", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onSendToChat("/estimar-capacidad $estimSystem $estimDau $estimReqs")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("💬 Enviar al Chat", fontSize = 12.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF1A150D),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OrangeAccent)
                ) {
                    Text(
                        text = outputText ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        ),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Chapters List
        item {
            Text(
                text = "Índice de Capítulos (${filteredChapters.size} de ${chapters.size}):",
                style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFB4B4B4), fontWeight = FontWeight.Bold)
            )
        }

        items(filteredChapters) { ch ->
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF242424)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedChapter = if (selectedChapter?.chapterId == ch.chapterId) null else ch
                    }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ch.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = ch.category,
                                style = MaterialTheme.typography.labelSmall.copy(color = BlueAccent, fontSize = 10.sp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Patrones: ${ch.keyPatterns}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF9CA3AF), fontSize = 11.sp)
                    )

                    if (selectedChapter?.chapterId == ch.chapterId) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFF2A2A2A))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = ch.fullSummary,
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), lineHeight = 18.sp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "📐 Trade-offs: ${ch.tradeOffs}",
                            style = MaterialTheme.typography.bodySmall.copy(color = OrangeAccent, fontSize = 11.sp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onSendToChat("/diseñar-sistema ${ch.title.substringAfter(". ")}") },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("💬 Diseñar este Sistema en el Chat", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LinkwardenTab(
    bookmarks: List<LinkwardenBookmarkEntity>,
    engine: LinkwardenEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("https://martinfowler.com/articles/patterns-of-distributed-systems/") }
    var colInput by remember { mutableStateOf("Arquitectura") }
    var tagsInput by remember { mutableStateOf("system-design, distributed") }
    var searchQuery by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf<String?>(null) }

    val filteredList = remember(searchQuery, bookmarks) {
        if (searchQuery.isBlank()) bookmarks else {
            bookmarks.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.url.contains(searchQuery, ignoreCase = true) ||
                it.tags.contains(searchQuery, ignoreCase = true) ||
                it.collection.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF222222))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = GreenAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Linkwarden — Preservación Web & Archivo Offline",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Captura páginas web con triple respaldo (Screenshot 1080p, PDF vectorial, HTML sanitizado), lector con anotaciones y etiquetado automático por IA.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), lineHeight = 18.sp)
                    )
                }
            }
        }

        // Add Bookmark Form
        item {
            Surface(
                color = Color(0xFF141414),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🔖 Preservar Nuevo Enlace",
                        style = MaterialTheme.typography.labelMedium.copy(color = GreenAccent, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("URL de la página web") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = colInput,
                            onValueChange = { colInput = it },
                            label = { Text("Colección") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        )
                        OutlinedTextField(
                            value = tagsInput,
                            onValueChange = { tagsInput = it },
                            label = { Text("Etiquetas (separadas por coma)") },
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val bm = engine.saveBookmark(urlInput, colInput, tagsInput)
                                    outputText = "✓ Enlace '${bm.title}' preservado con éxito en [${bm.collection}]."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("📥 Guardar Enlace", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onSendToChat("/guardar-enlace $urlInput $colInput $tagsInput") },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("💬 Enviar al Chat", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF0F2618),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GreenAccent)
                ) {
                    Text(
                        text = outputText ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(color = GreenAccent),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar en marcadores y etiquetas...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GreenAccent) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
        }

        // Bookmarks List
        items(filteredList) { bm ->
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF242424)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = bm.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bm.url,
                        style = MaterialTheme.typography.bodySmall.copy(color = BlueAccent, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bm.description,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), lineHeight = 16.sp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Screenshot ✓", "PDF ✓", "HTML ✓").forEach { badge ->
                            Surface(
                                color = Color(0xFF0F2618),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = badge,
                                    style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontSize = 10.sp),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "📁 Colección: ${bm.collection} | Tags: ${bm.tags}",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF9CA3AF), fontSize = 10.sp)
                    )
                }
            }
        }
    }
}

@Composable
fun SearchIngestionTab(
    items: List<IngestedItemEntity>,
    engine: SearchIngestionEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchInput by remember { mutableStateOf("consistent hashing") }
    var ingestInput by remember { mutableStateOf("https://qdrant.tech/documentation/concepts/hybrid-queries/") }
    var searchHits by remember { mutableStateOf<List<SearchResultHit>>(emptyList()) }
    var outputText by remember { mutableStateOf<String?>(null) }
    var isSearching by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF222222))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ManageSearch,
                            contentDescription = null,
                            tint = BlueAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Motor de Búsqueda & API de Ingesta 24/7",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "• Ingesta: POST /api/v1/ingest (URLs, PDF, texto).\n• Búsqueda: GET /api/v1/search?q=... en Qdrant Vector Cluster & Morphik.\n• Citas de Fuentes: Grounding verificable sin alucinación.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        // Ingest Form
        item {
            Surface(
                color = Color(0xFF141414),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📥 POST /api/v1/ingest (Ingesta Semántica)",
                        style = MaterialTheme.typography.labelMedium.copy(color = BlueAccent, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = ingestInput,
                        onValueChange = { ingestInput = it },
                        label = { Text("URL, archivo o texto a indexar") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val res = engine.postApiV1Ingest(ingestInput, ingestInput, "URL")
                                    outputText = "✓ Ingesta ${res.status.uppercase()}: ${res.chunksIndexed} chunks vectorizados (Dimensión: ${res.vectorDimension}-d)."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("POST /api/v1/ingest", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    outputText = engine.reindexAll()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🔄 /reindexar", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        // Search Form
        item {
            Surface(
                color = Color(0xFF141414),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🔍 GET /api/v1/search (Búsqueda Vectorial)",
                        style = MaterialTheme.typography.labelMedium.copy(color = OrangeAccent, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        label = { Text("Consulta semántica (q=...)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isSearching = true
                                    searchHits = engine.getApiV1Search(searchInput)
                                    isSearching = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("GET /api/v1/search", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onSendToChat("/buscar $searchInput") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("💬 Buscar en Chat", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF13222E),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BlueAccent)
                ) {
                    Text(
                        text = outputText ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(color = BlueAccent),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        if (searchHits.isNotEmpty()) {
            item {
                Text(
                    text = "Resultados de Búsqueda Semántica (${searchHits.size}):",
                    style = MaterialTheme.typography.labelMedium.copy(color = OrangeAccent, fontWeight = FontWeight.Bold)
                )
            }

            items(searchHits) { hit ->
                Surface(
                    color = Color(0xFF111111),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A2A2A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = hit.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${"%.1f".format(hit.score * 100)}% Similitud",
                                style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = hit.snippet,
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), lineHeight = 16.sp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "📑 Cita Verificada: ${hit.verifiedCitation}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF9CA3AF), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Índice de Documentos Almacenados (${items.size}):",
                style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFB4B4B4), fontWeight = FontWeight.Bold)
            )
        }

        items(items) { itm ->
            Surface(
                color = Color(0xFF111111),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF222222)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = itm.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
                        Text(text = "${itm.contentType} | ${itm.chunkCount} chunks | ${itm.tokensCount} tokens | ${itm.vectorDb}", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF888888), fontSize = 10.sp))
                    }
                    if (itm.autoCrawled) {
                        Surface(color = Color(0xFF0F2618), shape = RoundedCornerShape(4.dp)) {
                            Text("Crawler 24/7", color = GreenAccent, fontSize = 9.sp, modifier = Modifier.padding(4.dp))
                        }
                    }
                }
            }
        }
    }
}
