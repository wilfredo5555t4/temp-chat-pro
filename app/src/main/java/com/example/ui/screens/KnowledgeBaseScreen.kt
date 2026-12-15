package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ImperialBookEntryEntity
import com.example.data.local.ImperialKnowledgeEntryEntity
import com.example.data.local.ImperialKnowledgeTopicEntity
import com.example.engine.*
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeBaseScreen(viewModel: ImperialChatViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf(
        "🔍 Buscador Unificado",
        "📖 80 Libros",
        "📚 80 Temas",
        "📥 Ingesta & API",
        "📊 Estado e Índices"
    )

    val entries by viewModel.imperialKnowledgeEntries.collectAsState()
    val books by viewModel.imperialTechnicalBooks.collectAsState()
    val topics by viewModel.imperialKnowledgeTopics.collectAsState()
    val lastReport by viewModel.imperialKnowledgeIngestReport.collectAsState()
    val unifiedSearchResult by viewModel.imperialUnifiedSearchResult.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TravelExplore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Buscador Unificado Multimedia",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "80 Temas • 80 Libros • 7 Modos • Jerarquía 3 Niveles",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = {
                                viewModel.ingestKnowledgeBaseFile()
                                viewModel.ingestBooksFile()
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("quick_sync_all_button")
                        ) {
                            Icon(imageVector = Icons.Default.Sync, contentDescription = "Sync", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Re-indexar (160)", fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tab Selector
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {}
                ) {
                    tabTitles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = if (selectedTab == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
        }

        // Tab Content
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> UnifiedMultimediaSearchTab(viewModel, unifiedSearchResult)
                1 -> TechnicalBooksCatalogTab(books, viewModel)
                2 -> TechnicalTopicsCatalogTab(entries, topics, viewModel)
                3 -> IngestionAndApiTab(lastReport, viewModel)
                4 -> IndexStatusAndTaxonomyTab(entries.size, books.size, topics, viewModel)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 1. BUSCADOR UNIFICADO MULTIMEDIA (3 NIVELES)
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedMultimediaSearchTab(
    viewModel: ImperialChatViewModel,
    searchResult: UnifiedTieredSearchResult?
) {
    var rawInputText by remember { mutableStateOf("") }
    var manualSelectedMode by remember { mutableStateOf<UnifiedSearchMode?>(null) }

    // Detección automática en tiempo real para feedback visual
    val (autoDetectedMode, cleanTerm) = remember(rawInputText, manualSelectedMode) {
        val lower = rawInputText.trim().lowercase()
        when {
            lower.startsWith("libro ") || lower.startsWith("book ") -> Pair(UnifiedSearchMode.LIBRO, rawInputText.trim().substringAfter(" "))
            lower.startsWith("video ") || lower.startsWith("clip ") -> Pair(UnifiedSearchMode.VIDEO, rawInputText.trim().substringAfter(" "))
            lower.startsWith("imagen ") || lower.startsWith("foto ") || lower.startsWith("image ") -> Pair(UnifiedSearchMode.IMAGEN, rawInputText.trim().substringAfter(" "))
            lower.startsWith("emoji ") || lower.startsWith("emojis ") -> Pair(UnifiedSearchMode.EMOJI, rawInputText.trim().substringAfter(" "))
            lower.startsWith("animado ") || lower.startsWith("animated ") -> Pair(UnifiedSearchMode.TEXTO_ANIMADO, rawInputText.trim().substringAfter(" "))
            lower.startsWith("texto en movimiento ") -> Pair(UnifiedSearchMode.TEXTO_ANIMADO, rawInputText.trim().removePrefix("texto en movimiento ").trim())
            lower.startsWith("color ") || lower.startsWith("rainbow ") -> Pair(UnifiedSearchMode.TEXTO_COLOR, rawInputText.trim().substringAfter(" "))
            lower.startsWith("texto color ") -> Pair(UnifiedSearchMode.TEXTO_COLOR, rawInputText.trim().removePrefix("texto color ").trim())
            else -> Pair(manualSelectedMode ?: UnifiedSearchMode.TEMA, rawInputText.trim())
        }
    }

    val activeMode = manualSelectedMode ?: autoDetectedMode

    // Ejecutar búsqueda inicial al cargar si no hay resultado
    LaunchedEffect(Unit) {
        if (searchResult == null) {
            viewModel.executeUnifiedSearch("Sistemas Distribuidos", UnifiedSearchMode.TEMA)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Search Input Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header con badge de modo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Barra Inteligente de Búsqueda",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = getModeIcon(activeMode),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "MODO: ${activeMode.displayName.uppercase()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // TextField
                    OutlinedTextField(
                        value = rawInputText,
                        onValueChange = { rawInputText = it },
                        placeholder = {
                            Text(
                                "Escribe prefijo: 'libro ', 'video ', 'imagen ', 'emoji ', 'animado ', 'color '...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
                        },
                        trailingIcon = {
                            if (rawInputText.isNotEmpty()) {
                                IconButton(onClick = { rawInputText = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unified_search_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Manual Selector Chips
                    Text(
                        text = "Selector Manual de Modo:",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UnifiedSearchMode.values().forEach { mode ->
                            val isSelected = activeMode == mode
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    manualSelectedMode = if (manualSelectedMode == mode) null else mode
                                },
                                label = { Text(mode.displayName, fontSize = 11.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = getModeIcon(mode),
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Action Search Button
                    Button(
                        onClick = {
                            viewModel.executeUnifiedSearch(rawInputText, manualSelectedMode)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_unified_search_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buscar en 3 Niveles (Mejor / Medio / Básico)")
                    }
                }
            }
        }

        // Summary Bar & Honesty Notification
        if (searchResult != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Resultados para: \"${searchResult.query}\"",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "⚡ ${searchResult.executionTimeMs} ms • 3 Niveles",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary)
                        )
                    }

                    if (searchResult.honestyNote != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = searchResult.honestyNote,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 🥇 NIVEL 1 | MEJOR
            item {
                TierSectionHeader(
                    tier = SearchTier.LEVEL_1_MEJOR,
                    count = searchResult.level1Best.size,
                    accentColor = Color(0xFFFFD700)
                )
            }
            items(searchResult.level1Best) { item ->
                TierItemCard(item, accentColor = Color(0xFFFFD700), detectedMode = searchResult.detectedMode)
            }

            // 🥈 NIVEL 2 | MEDIO
            item {
                Spacer(modifier = Modifier.height(8.dp))
                TierSectionHeader(
                    tier = SearchTier.LEVEL_2_MEDIO,
                    count = searchResult.level2Medium.size,
                    accentColor = Color(0xFF00E5FF)
                )
            }
            items(searchResult.level2Medium) { item ->
                TierItemCard(item, accentColor = Color(0xFF00E5FF), detectedMode = searchResult.detectedMode)
            }

            // 🥉 NIVEL 3 | BÁSICO
            item {
                Spacer(modifier = Modifier.height(8.dp))
                TierSectionHeader(
                    tier = SearchTier.LEVEL_3_BASICO,
                    count = searchResult.level3Basic.size,
                    accentColor = Color(0xFFFF9100)
                )
            }
            items(searchResult.level3Basic) { item ->
                TierItemCard(item, accentColor = Color(0xFFFF9100), detectedMode = searchResult.detectedMode)
            }
        }
    }
}

@Composable
fun TierSectionHeader(tier: SearchTier, count: Int, accentColor: Color) {
    Surface(
        color = accentColor.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tier.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "(${tier.tagDescription})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "$count resultados",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun TierItemCard(
    item: TierItem,
    accentColor: Color,
    detectedMode: UnifiedSearchMode
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.6f), MaterialTheme.colorScheme.outlineVariant))),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tier_item_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = item.badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.detail,
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)),
                lineHeight = 18.sp
            )

            // Dynamic payload rendering based on mode
            when (detectedMode) {
                UnifiedSearchMode.TEXTO_ANIMADO -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    AnimatedTextInteractivePreview(text = item.codeOrPayload, effectType = item.extraAccent)
                }
                UnifiedSearchMode.TEXTO_COLOR -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorTextInteractivePreview(paletteType = item.extraAccent, item = item)
                }
                UnifiedSearchMode.EMOJI -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.codeOrPayload,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                else -> {
                    if (item.codeOrPayload.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFF0F172A),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.codeOrPayload,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF38BDF8),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tags: ${item.tags}",
                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString("${item.title}\n${item.subtitle}\n${item.detail}\n${item.codeOrPayload}"))
                        copied = true
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (copied) "Copiado" else "Copiar", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AnimatedTextInteractivePreview(text: String, effectType: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "kinetic")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    Surface(
        color = Color(0xFF0A0E1A),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (effectType) {
                "NEON_SHIMMER" -> {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFF00E5FF),
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                "MATRIX_TICKER" -> {
                    Text(
                        text = ">>> $text <<<",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676)
                        )
                    )
                }
                else -> {
                    Text(
                        text = "$text █",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFFFD700)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ColorTextInteractivePreview(paletteType: String, item: TierItem) {
    val gradientColors = when (paletteType) {
        "GOLD_PALETTE" -> listOf(Color(0xFFFFD700), Color(0xFFFF9100), Color(0xFFFF3D00))
        "CYBERPUNK_PALETTE" -> listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFF50057))
        else -> listOf(Color(0xFF00E676), Color(0xFF00B0FF))
    }

    Surface(
        color = Color(0xFF090D16),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Brush.horizontalGradient(gradientColors))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.codeOrPayload,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color(0xFFE2E8F0)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. CATÁLOGO DE 80 LIBROS TÉCNICOS EXACTOS
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicalBooksCatalogTab(books: List<ImperialBookEntryEntity>, viewModel: ImperialChatViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var selectedBookDetail by remember { mutableStateOf<ImperialBookEntryEntity?>(null) }

    val categories = remember(books) {
        listOf("ALL") + books.map { it.category }.distinct().sorted()
    }

    val filteredBooks = remember(books, searchQuery, selectedCategory) {
        books.filter { b ->
            val matchCat = selectedCategory == "ALL" || b.category.equals(selectedCategory, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                    b.title.contains(searchQuery, ignoreCase = true) ||
                    b.author.contains(searchQuery, ignoreCase = true) ||
                    b.description.contains(searchQuery, ignoreCase = true) ||
                    b.year.toString().contains(searchQuery)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Biblioteca Técnica Imperial (80 Libros Exactos)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Obras cumbre indexadas en Qdrant (1536-D) y Morphik Graph RAG.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar por título, autor, año o concepto...", fontSize = 12.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(if (cat == "ALL") "Todos (80)" else cat, fontSize = 11.sp) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Mostrando ${filteredBooks.size} de ${books.size} libros",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            )
        }

        items(filteredBooks) { book ->
            TechnicalBookCard(book, onClick = { selectedBookDetail = book })
        }
    }

    // Detail Dialog
    if (selectedBookDetail != null) {
        val b = selectedBookDetail!!
        AlertDialog(
            onDismissRequest = { selectedBookDetail = null },
            title = {
                Column {
                    Text(b.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${b.author} • ${b.year}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(b.description, fontSize = 13.sp, lineHeight = 19.sp)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), shape = RoundedCornerShape(8.dp)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("💡 Takeaway Clave:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            Text(b.keyTakeaway, fontSize = 12.sp)
                        }
                    }
                    Text("• Editorial: ${b.editorial}", fontSize = 12.sp)
                    Text("• ISBN: ${b.isbn}", fontSize = 12.sp)
                    Text("• Categoría: ${b.category}", fontSize = 12.sp)
                    Text("• Vector Collection: ${b.qdrantCollection} (1536-D)", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBookDetail = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun TechnicalBookCard(book: ImperialBookEntryEntity, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("book_card_${book.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${book.year}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "${book.author} • ${book.editorial}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = book.keyTakeaway,
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. CATÁLOGO DE 80 TEMAS TÉCNICOS
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicalTopicsCatalogTab(
    entries: List<ImperialKnowledgeEntryEntity>,
    topics: List<ImperialKnowledgeTopicEntity>,
    viewModel: ImperialChatViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    val categories = remember(topics) {
        listOf("ALL") + topics.map { it.topicKey }
    }

    val filteredEntries = remember(entries, searchQuery, selectedCategoryFilter) {
        entries.filter { e ->
            val matchCat = selectedCategoryFilter == "ALL" || e.category.equals(selectedCategoryFilter, ignoreCase = true)
            val matchQuery = searchQuery.isBlank() ||
                    e.title.contains(searchQuery, ignoreCase = true) ||
                    e.content.contains(searchQuery, ignoreCase = true) ||
                    e.tags.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Base de Conocimiento Real Termux (80 Temas)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filtrar temas o código...", fontSize = 12.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategoryFilter == cat,
                                onClick = { selectedCategoryFilter = cat },
                                label = { Text(if (cat == "ALL") "Todos (${entries.size})" else cat, fontSize = 11.sp) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Mostrando ${filteredEntries.size} de ${entries.size} entradas técnicas",
                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            )
        }

        items(filteredEntries) { entry ->
            KnowledgeEntryCard(entry)
        }
    }
}

@Composable
fun KnowledgeEntryCard(entry: ImperialKnowledgeEntryEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("topic_entry_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = entry.category,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = entry.id,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 18.sp
            )

            if (entry.codeSnippet.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.codeSnippet,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. INGESTA & API SIMULATOR
// ─────────────────────────────────────────────────────────────

@Composable
fun IngestionAndApiTab(lastReport: IngestReport?, viewModel: ImperialChatViewModel) {
    var apiPayload by remember {
        mutableStateOf(
            """
            {
              "origin": "termux://storage/shared/base_conocimiento_imperial_final.json",
              "vectorDimension": 1536,
              "deduplication": "SHA-256",
              "qdrantCollection": "qdrant_imperial_knowledge",
              "booksCollection": "qdrant_imperial_books",
              "morphikPipeline": "morphik_termux_rag_v2",
              "action": "FULL_SYNC"
            }
            """.trimIndent()
        )
    }
    var apiResponseText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Endpoint REST: POST /api/v1/ingest",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Ingesta y desduplicación de catálogos JSON en tiempo real.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = apiPayload,
                        onValueChange = { apiPayload = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.callKnowledgeApiIngest(apiPayload) { response ->
                                    apiResponseText = response
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Enviar POST Ingest")
                        }

                        FilledTonalButton(
                            onClick = {
                                viewModel.ingestKnowledgeBaseFile("base_conocimiento_imperial_final.json")
                                viewModel.ingestBooksFile("libros_80_exactos.json")
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Ingerir Ambos (160)")
                        }
                    }
                }
            }
        }

        if (apiResponseText.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Respuesta del Endpoint (200 OK):",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = apiResponseText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFF1F5F9)
                        )
                    }
                }
            }
        }

        if (lastReport != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Último Reporte de Ingesta:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("• Estado: ${lastReport.status}", fontSize = 12.sp)
                        Text("• Archivo: ${lastReport.sourceFile}", fontSize = 12.sp)
                        Text("• Ingestionados: ${lastReport.totalIngested} / ${lastReport.totalReceived}", fontSize = 12.sp)
                        Text("• Duplicados omitidos: ${lastReport.duplicatesSkipped}", fontSize = 12.sp)
                        Text("• Colección Qdrant: ${lastReport.qdrantCollection}", fontSize = 12.sp)
                        Text("• Tiempo: ${lastReport.executionTimeMs} ms", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 5. ESTADO E ÍNDICES
// ─────────────────────────────────────────────────────────────

@Composable
fun IndexStatusAndTaxonomyTab(
    entriesCount: Int,
    booksCount: Int,
    topics: List<ImperialKnowledgeTopicEntity>,
    viewModel: ImperialChatViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Arquitectura de Índices Unificada",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("80 Temas Técnicos", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("$entriesCount indexados", fontSize = 12.sp)
                        }
                        Column {
                            Text("80 Libros Exactos", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("$booksCount indexados", fontSize = 12.sp)
                        }
                        Column {
                            Text("Qdrant HNSW", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("1536-D Vector", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Taxonomías & Dominios Especializados:",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(topics) { topic ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(topic.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(topic.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text("${topic.entryCount} items", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}

fun getModeIcon(mode: UnifiedSearchMode): ImageVector {
    return when (mode) {
        UnifiedSearchMode.TEMA -> Icons.Default.FolderSpecial
        UnifiedSearchMode.LIBRO -> Icons.Default.MenuBook
        UnifiedSearchMode.VIDEO -> Icons.Default.PlayCircle
        UnifiedSearchMode.IMAGEN -> Icons.Default.Image
        UnifiedSearchMode.EMOJI -> Icons.Default.Mood
        UnifiedSearchMode.TEXTO_ANIMADO -> Icons.Default.Animation
        UnifiedSearchMode.TEXTO_COLOR -> Icons.Default.Palette
    }
}
