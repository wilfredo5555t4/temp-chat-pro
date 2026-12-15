package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HyperExtractDocumentEntity
import com.example.engine.HyperExtractEngine
import com.example.ui.ImperialChatViewModel

// Paleta estrictamente sin morado
private val DarkSlateBg = Color(0xFF0F172A)
private val CardSurface = Color(0xFF1E293B)
private val CardBorder = Color(0xFF334155)
private val EmeraldGreen = Color(0xFF10B981)
private val ImperialGold = Color(0xFFF59E0B)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val CrimsonRed = Color(0xFFEF4444)
private val TextWhite = Color(0xFFF8FAFC)
private val TextMuted = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeExtractorScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val documents by viewModel.hyperExtractDocuments.collectAsState()
    val nodes by viewModel.hyperExtractNodes.collectAsState()
    val edges by viewModel.hyperExtractEdges.collectAsState()
    val templates by viewModel.hyperExtractTemplates.collectAsState()
    val evolutionLogs by viewModel.hyperExtractEvolutionLogs.collectAsState()
    val currentStructure by viewModel.hyperExtractSelectedStructure.collectAsState()
    val currentEngine by viewModel.hyperExtractSelectedEngine.collectAsState()
    val currentDomain by viewModel.hyperExtractSelectedDomain.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "🌐 Grafo Topológico",
        "📄 Lector & Extracción",
        "📋 Plantillas YAML (80+)",
        "🔄 Evolución",
        "💎 Export Obsidian",
        "🔍 Búsqueda RAG"
    )

    // Estado del formulario de extracción
    var docTitleInput by remember { mutableStateOf("") }
    var docContentInput by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf("PDF") }
    var lastExtractedDoc by remember { mutableStateOf<HyperExtractDocumentEntity?>(null) }

    // Estado de búsqueda
    var searchQuery by remember { mutableStateOf("") }
    var searchResult by remember { mutableStateOf<HyperExtractEngine.GraphSearchResult?>(null) }

    // Estado de evolución
    var deltaContentInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Knowledge Extractor",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = SapphireBlue.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SapphireBlue)
                            ) {
                                Text(
                                    text = "HYPER-EXTRACT",
                                    color = SapphireBlue,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "8 Estructuras • 10+ Motores • 80+ Plantillas YAML • Vault Obsidian",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_back_knowledge_extractor")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = TextWhite
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val export = viewModel.exportHyperExtractObsidianMarkdown()
                            clipboardManager.setText(AnnotatedString(export))
                            Toast.makeText(context, "Bóveda Obsidian copiada al portapapeles", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("btn_quick_export_obsidian")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export Obsidian",
                            tint = ImperialGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlateBg
                )
            )
        },
        containerColor = DarkSlateBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Pestañas scrollables
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = DarkSlateBg,
                contentColor = EmeraldGreen,
                edgePadding = 16.dp,
                divider = { HorizontalDivider(color = CardBorder) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTabIndex == index) EmeraldGreen else TextMuted,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tab_knowledge_$index")
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> GraphTopologyTab(
                    currentStructure = currentStructure,
                    currentEngine = currentEngine,
                    currentDomain = currentDomain,
                    nodes = nodes,
                    edges = edges,
                    onStructureSelected = { viewModel.setHyperExtractStructure(it) },
                    onEngineSelected = { viewModel.setHyperExtractEngine(it) }
                )
                1 -> DocumentIngestTab(
                    documents = documents,
                    currentStructure = currentStructure,
                    currentEngine = currentEngine,
                    currentDomain = currentDomain,
                    selectedFormat = selectedFormat,
                    onFormatSelected = { selectedFormat = it },
                    docTitle = docTitleInput,
                    onTitleChange = { docTitleInput = it },
                    docContent = docContentInput,
                    onContentChange = { docContentInput = it },
                    onParse = {
                        val parsed = viewModel.parseHyperExtractDocument(
                            title = docTitleInput,
                            format = selectedFormat,
                            rawContent = docContentInput,
                            structure = currentStructure,
                            engine = currentEngine,
                            domain = currentDomain
                        )
                        lastExtractedDoc = parsed
                        docTitleInput = ""
                        docContentInput = ""
                        Toast.makeText(context, "Conocimiento extraído: ${parsed.extractedNodesCount} nodos, ${parsed.extractedEdgesCount} aristas", Toast.LENGTH_LONG).show()
                    },
                    lastExtractedDoc = lastExtractedDoc
                )
                2 -> YamlTemplatesTab(
                    templates = templates,
                    currentDomain = currentDomain,
                    onDomainSelected = { viewModel.setHyperExtractDomain(it) },
                    onApplyTemplate = { tmpl ->
                        viewModel.setHyperExtractStructure(tmpl.defaultStructure)
                        viewModel.setHyperExtractDomain(tmpl.domain)
                        Toast.makeText(context, "Plantilla '${tmpl.name}' activada (${tmpl.defaultStructure})", Toast.LENGTH_SHORT).show()
                    }
                )
                3 -> EvolutionTab(
                    documents = documents,
                    evolutionLogs = evolutionLogs,
                    deltaContent = deltaContentInput,
                    onDeltaContentChange = { deltaContentInput = it },
                    onEvolve = { docId ->
                        if (deltaContentInput.isNotBlank()) {
                            val log = viewModel.evolveHyperExtractKnowledgeGraph(docId, deltaContentInput)
                            deltaContentInput = ""
                            Toast.makeText(context, log.summary, Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Ingresa texto adicional para evolucionar el grafo", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                4 -> ObsidianExportTab(
                    documents = documents,
                    nodes = nodes,
                    edges = edges,
                    onCopyVault = {
                        val vault = viewModel.exportHyperExtractObsidianMarkdown()
                        clipboardManager.setText(AnnotatedString(vault))
                        Toast.makeText(context, "Bóveda Obsidian completa copiada", Toast.LENGTH_SHORT).show()
                    }
                )
                5 -> GraphSearchTab(
                    searchQuery = searchQuery,
                    onQueryChange = { searchQuery = it },
                    searchResult = searchResult,
                    onExecuteSearch = {
                        if (searchQuery.isNotBlank()) {
                            searchResult = viewModel.searchHyperExtractKnowledgeBase(searchQuery)
                        }
                    }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 0: GRAFO TOPOLÓGICO & ESTRUCTURAS DE CONOCIMIENTO
// ─────────────────────────────────────────────────────────────
@Composable
private fun GraphTopologyTab(
    currentStructure: String,
    currentEngine: String,
    currentDomain: String,
    nodes: List<com.example.data.local.HyperExtractNodeEntity>,
    edges: List<com.example.data.local.HyperExtractEdgeEntity>,
    onStructureSelected: (String) -> Unit,
    onEngineSelected: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Selector de las 8 Estructuras
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "8 Estructuras de Conocimiento",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        )
                        Surface(
                            color = CyberCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = currentStructure,
                                color = CyberCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "Selecciona la representación matemática y topológica de destino para las extracciones:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        items(HyperExtractEngine.STRUCTURE_TYPES) { struct ->
                            val isSelected = struct == currentStructure
                            FilterChip(
                                selected = isSelected,
                                onClick = { onStructureSelected(struct) },
                                label = { Text(struct, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreen,
                                    selectedLabelColor = DarkSlateBg,
                                    containerColor = DarkSlateBg,
                                    labelColor = TextWhite
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = EmeraldGreen
                                ),
                                modifier = Modifier.testTag("chip_struct_$struct")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = getStructureDescription(currentStructure),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextWhite,
                            fontFamily = FontFamily.Monospace
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSlateBg, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    )
                }
            }
        }

        // Selector de 10+ Motores
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "10+ Motores de Extracción de Grafos",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold
                        )
                    )
                    Text(
                        text = "Motor activo: $currentEngine",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(HyperExtractEngine.EXTRACTION_ENGINES) { eng ->
                            val isSelected = eng == currentEngine
                            FilterChip(
                                selected = isSelected,
                                onClick = { onEngineSelected(eng) },
                                label = { Text(eng, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold,
                                    selectedLabelColor = DarkSlateBg,
                                    containerColor = DarkSlateBg,
                                    labelColor = TextWhite
                                ),
                                modifier = Modifier.testTag("chip_engine_$eng")
                            )
                        }
                    }
                }
            }
        }

        // Métricas Topológicas del Grafo
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniCard(
                    title = "Nodos Totales",
                    value = "${nodes.size}",
                    color = EmeraldGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    title = "Aristas / Enlaces",
                    value = "${edges.size}",
                    color = SapphireBlue,
                    modifier = Modifier.weight(1f)
                )
                MetricMiniCard(
                    title = "Hiperaristas",
                    value = "${edges.count { it.isHyperedge }}",
                    color = CyberCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Lista de Nodos y Entidades Cardinales
        item {
            Text(
                text = "Nodos Cardinales en el Grafo (${nodes.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
        }

        items(nodes.sortedByDescending { it.degreeCentrality }) { node ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = node.obsidianWikilink,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = SapphireBlue.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = node.nodeType,
                                    color = SapphireBlue,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (node.spatialCoordinates.isNotBlank()) {
                            Text(
                                text = "📍 Anclaje Espacial: ${node.spatialCoordinates}",
                                fontSize = 11.sp,
                                color = CyberCyan
                            )
                        }
                        if (node.hyperedgeIdsJson != "[]") {
                            Text(
                                text = "🔗 Hipergrafo: ${node.hyperedgeIdsJson}",
                                fontSize = 11.sp,
                                color = ImperialGold
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Centralidad",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "%.2f".format(node.degreeCentrality),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ImperialGold
                            )
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 1: LECTOR & EXTRACCIÓN (PDF, DOCX, XLSX, MD, TXT)
// ─────────────────────────────────────────────────────────────
@Composable
private fun DocumentIngestTab(
    documents: List<HyperExtractDocumentEntity>,
    currentStructure: String,
    currentEngine: String,
    currentDomain: String,
    selectedFormat: String,
    onFormatSelected: (String) -> Unit,
    docTitle: String,
    onTitleChange: (String) -> Unit,
    docContent: String,
    onContentChange: (String) -> Unit,
    onParse: () -> Unit,
    lastExtractedDoc: HyperExtractDocumentEntity?
) {
    val formats = listOf("PDF", "DOCX", "XLSX", "MARKDOWN", "TXT")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Lector & Extractor Multi-Formato",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    )
                    Text(
                        text = "Soporte para PDF, DOCX, XLSX, Markdown y TXT con motor $currentEngine ($currentStructure)",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Selector de formato
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        formats.forEach { fmt ->
                            val isSel = fmt == selectedFormat
                            FilterChip(
                                selected = isSel,
                                onClick = { onFormatSelected(fmt) },
                                label = { Text(fmt, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreen,
                                    selectedLabelColor = DarkSlateBg,
                                    containerColor = DarkSlateBg,
                                    labelColor = TextWhite
                                ),
                                modifier = Modifier.testTag("chip_fmt_$fmt")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = onTitleChange,
                        label = { Text("Título del Documento") },
                        placeholder = { Text("ej. Balance Financiero 2026 / Contrato de Suministro") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_doc_title"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = docContent,
                        onValueChange = onContentChange,
                        label = { Text("Contenido del Documento ($selectedFormat)") },
                        placeholder = { Text("Pega o escribe el contenido para extraer nodos, hiperaristas y relaciones...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("input_doc_content"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Botón para cargar plantilla de muestra
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                onTitleChange("Auditoría de Liquidez y Riesgo Sistémico Q4")
                                onContentChange("El Banco Central aprobó líneas de contingencia por 800 millones de USD. El ratio de cobertura de liquidez (LCR) subió al 142%, mientras los activos ponderados por riesgo (RWA) se redujeron un 4.1%. Las reservas en bonos soberanos mitigan el riesgo de crédito según Basilea IV.")
                            },
                            modifier = Modifier.testTag("btn_sample_corpus")
                        ) {
                            Text("Cargar Muestra de Prueba", color = CyberCyan, fontSize = 12.sp)
                        }

                        Button(
                            onClick = onParse,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_extract_parse")
                        ) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = DarkSlateBg)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Extraer Conocimiento", color = DarkSlateBg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (lastExtractedDoc != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Extracción Exitosa: ${lastExtractedDoc.title}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen
                                )
                            )
                        }
                        Text(
                            text = "Estructura: ${lastExtractedDoc.structureType} | Motor: ${lastExtractedDoc.extractionEngine} | ${lastExtractedDoc.extractedNodesCount} Nodos | ${lastExtractedDoc.extractedEdgesCount} Aristas",
                            fontSize = 12.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Text(
                            text = lastExtractedDoc.obsidianExportPreview,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = CyberCyan,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardSurface, RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        )
                    }
                }
            }
        }

        // Historial de Documentos
        item {
            Text(
                text = "Documentos Indexados en la Base (${documents.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
        }

        items(documents) { doc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = CyberCyan.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = doc.format,
                                color = CyberCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = doc.rawContent.take(100) + "...",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "🧠 ${doc.extractedNodesCount} Nodos | 🔗 ${doc.extractedEdgesCount} Aristas",
                            fontSize = 11.sp,
                            color = EmeraldGreen
                        )
                        Text(
                            text = "⚙️ ${doc.extractionEngine}",
                            fontSize = 11.sp,
                            color = SapphireBlue
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 2: PLANTILLAS YAML (80+)
// ─────────────────────────────────────────────────────────────
@Composable
private fun YamlTemplatesTab(
    templates: List<com.example.data.local.HyperExtractTemplateEntity>,
    currentDomain: String,
    onDomainSelected: (String) -> Unit,
    onApplyTemplate: (com.example.data.local.HyperExtractTemplateEntity) -> Unit
) {
    var selectedTemplate by remember { mutableStateOf<com.example.data.local.HyperExtractTemplateEntity?>(null) }
    val filteredTemplates = templates.filter { it.domain.equals(currentDomain, ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "80+ Plantillas YAML Declarativas",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold
                        )
                    )
                    Text(
                        text = "Explora esquemas ontológicos predefinidos en Finance, Legal, Medical, TCM, Industry y General:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        items(HyperExtractEngine.DOMAINS) { domain ->
                            val isSel = domain == currentDomain
                            FilterChip(
                                selected = isSel,
                                onClick = { onDomainSelected(domain) },
                                label = { Text(domain, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold,
                                    selectedLabelColor = DarkSlateBg,
                                    containerColor = DarkSlateBg,
                                    labelColor = TextWhite
                                ),
                                modifier = Modifier.testTag("chip_domain_$domain")
                            )
                        }
                    }
                }
            }
        }

        // Si hay una plantilla seleccionada, mostrar visor YAML
        if (selectedTemplate != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Esquema YAML: ${selectedTemplate!!.name}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan
                                )
                            )
                            Button(
                                onClick = { onApplyTemplate(selectedTemplate!!) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("btn_apply_tmpl")
                            ) {
                                Text("Aplicar Esquema", color = DarkSlateBg, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Text(
                            text = selectedTemplate!!.yamlSchema,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .background(CardSurface, RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Plantillas Disponibles en $currentDomain (${filteredTemplates.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
        }

        items(filteredTemplates) { tmpl ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTemplate = tmpl }
                    .testTag("card_tmpl_${tmpl.templateId}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tmpl.name,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        )
                        Text(
                            text = tmpl.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                        Text(
                            text = "Estructura por Defecto: ${tmpl.defaultStructure}",
                            fontSize = 11.sp,
                            color = EmeraldGreen
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "Ver YAML",
                        tint = ImperialGold
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 3: EVOLUCIÓN INCREMENTAL
// ─────────────────────────────────────────────────────────────
@Composable
private fun EvolutionTab(
    documents: List<HyperExtractDocumentEntity>,
    evolutionLogs: List<com.example.data.local.HyperExtractEvolutionLogEntity>,
    deltaContent: String,
    onDeltaContentChange: (String) -> Unit,
    onEvolve: (String) -> Unit
) {
    var selectedDocId by remember { mutableStateOf(documents.firstOrNull()?.id ?: "") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Evolución Incremental de Grafos",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    )
                    Text(
                        text = "Agrega documentos nuevos a grafos existentes. El motor fusiona entidades (Deduplicación Jaccard), refina relaciones y recalcula centralidades.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Selecciona Grafo a Evolucionar:", fontSize = 12.sp, color = TextWhite)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        items(documents) { doc ->
                            val isSel = doc.id == selectedDocId
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedDocId = doc.id },
                                label = { Text(doc.title.take(24), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreen,
                                    selectedLabelColor = DarkSlateBg,
                                    containerColor = DarkSlateBg,
                                    labelColor = TextWhite
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = deltaContent,
                        onValueChange = onDeltaContentChange,
                        label = { Text("Contenido Delta / Actualización Diacrónica") },
                        placeholder = { Text("Nuevos datos para enriquecer y conectar con el grafo existente...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("input_delta_content"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { onEvolve(selectedDocId) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_execute_evolve")
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = DarkSlateBg)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Evolucionar Grafo Incrementalmente", color = DarkSlateBg, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Historial de Refinamiento y Fusión (${evolutionLogs.size})",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
        }

        items(evolutionLogs) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = log.evolutionType,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        )
                        Text(
                            text = "🔗 ${log.nodesMerged} fusionados | ⚡ ${log.edgesRefined} refinadas",
                            fontSize = 11.sp,
                            color = ImperialGold
                        )
                    }
                    Text(
                        text = log.summary,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextWhite),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 4: EXPORT OBSIDIAN
// ─────────────────────────────────────────────────────────────
@Composable
private fun ObsidianExportTab(
    documents: List<HyperExtractDocumentEntity>,
    nodes: List<com.example.data.local.HyperExtractNodeEntity>,
    edges: List<com.example.data.local.HyperExtractEdgeEntity>,
    onCopyVault: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Export Obsidian Vault",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ImperialGold
                            )
                        )
                        Button(
                            onClick = onCopyVault,
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialGold),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("btn_copy_obsidian")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = DarkSlateBg)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copiar Bóveda", color = DarkSlateBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Text(
                        text = "Generación directa de notas interconectadas con [[wikilinks]], tags y metadatos frontmatter YAML compatibles con Obsidian Vault.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    Surface(
                        color = DarkSlateBg,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "📁 Estructura del Vault Generado:",
                                style = MaterialTheme.typography.labelMedium.copy(color = CyberCyan, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = """
                                ├── /01_Model_Axioms/
                                ├── /02_Concept_Nodes/ (${nodes.size} notas .md con [[wikilinks]])
                                ├── /03_Hyperedges/ (Relaciones n-arias)
                                ├── /04_Temporal_Chronology/
                                ├── /05_Obsidian_Graph_Config.json
                                └── Index_Master.md
                                """.trimIndent(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = TextWhite
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Previsualizador de Notas Markdown con [[wikilinks]]:",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            )
        }

        items(documents) { doc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Nota: ${doc.title}.md",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    )
                    Text(
                        text = doc.obsidianExportPreview,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = TextMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .background(CardSurface, RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 5: BÚSQUEDA RAG EN GRAFO
// ─────────────────────────────────────────────────────────────
@Composable
private fun GraphSearchTab(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    searchResult: HyperExtractEngine.GraphSearchResult?,
    onExecuteSearch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Búsqueda RAG en Base de Conocimiento",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SapphireBlue
                        )
                    )
                    Text(
                        text = "Recuperación semántica guiada por la topología del grafo y caminos relacionales:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onQueryChange,
                            placeholder = { Text("ej. Liquidez, Basilea IV, Yin Qiao San...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_graph_search"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SapphireBlue,
                                unfocusedBorderColor = CardBorder,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onExecuteSearch,
                            colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("btn_do_graph_search")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = DarkSlateBg)
                        }
                    }

                    // Chips de búsquedas rápidas
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Liquidez", "Basilea IV", "Yin Qiao San", "EBITDA").forEach { quick ->
                            SuggestionChip(
                                onClick = {
                                    onQueryChange(quick)
                                    onExecuteSearch()
                                },
                                label = { Text(quick, fontSize = 10.sp) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = DarkSlateBg,
                                    labelColor = CyberCyan
                                )
                            )
                        }
                    }
                }
            }
        }

        if (searchResult != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SapphireBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "💡 Síntesis RAG Topológica:",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = SapphireBlue
                            )
                        )
                        Text(
                            text = searchResult.synthesizedAnswer,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextWhite),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 6.dp))

                        Text(
                            text = "🧠 Nodos Cardinales Coincidentes (${searchResult.matchedNodes.size}):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                        searchResult.matchedNodes.forEach { n ->
                            Text(
                                text = "• ${n.obsidianWikilink} [${n.nodeType}] — Centralidad: ${"%.2f".format(n.degreeCentrality)}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "🔗 Aristas y Vínculos Relevantes (${searchResult.matchedEdges.size}):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold
                        )
                        searchResult.matchedEdges.take(4).forEach { e ->
                            Text(
                                text = "• ${e.sourceNodeId} ──[${e.relationType}]──> ${e.targetNodeId} (Peso: ${e.weight})",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// COMPONENTES AUXILIARES
// ─────────────────────────────────────────────────────────────
@Composable
private fun MetricMiniCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 11.sp, color = TextMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            )
        }
    }
}

private fun getStructureDescription(struct: String): String {
    return when (struct) {
        "MODEL" -> "MODEL: Estructura formal paramétrica con axiomas, variables de entrada/salida y ecuaciones de estado."
        "LIST" -> "LIST: Secuencia lineal de razonamiento, silogismos inductivos y pasos cronológicos."
        "SET" -> "SET: Conjunto discreto de clases, ontologías disjuntas y taxonomías categóricas sin solapamiento."
        "GRAPH" -> "GRAPH: Grafo binario estándar Nodo-Arista-Nodo con tipos ontológicos y pesos de correlación."
        "HYPERGRAPH" -> "HYPERGRAPH: Hiperaristas n-arias que vinculan 3 o más entidades simultáneamente en un contexto semántico común."
        "TEMPORAL_GRAPH" -> "TEMPORAL_GRAPH: Red diacrónica con instantes y rangos válidos [t_inicio, t_fin] y causalidad temporal."
        "SPATIAL_GRAPH" -> "SPATIAL_GRAPH: Grafo con coordenadas métricas (lat, lon) y relaciones de proximidad topológica."
        "SPATIO_TEMPORAL_GRAPH" -> "SPATIO_TEMPORAL_GRAPH: Red espacio-temporal multidimensional que unifica geoposición y dinámica temporal."
        else -> "Estructura ontológica relacional."
    }
}
