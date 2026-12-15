package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import java.io.File
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CausalInferenceReport
import com.example.engine.ImperialDocumentMemory
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch

enum class BrainMasterTab(val title: String, val icon: String) {
    REASONING_P1("P1 Razonamiento", "🧠"),
    RAG_TOTAL("RAG Total", "📚"),
    CAUSAL("Inferencia Causal", "⚖️"),
    TITAN_MEM("Titan 3 PB", "💾"),
    COORDINATION("135+ Softwares", "👑"),
    PDF_EXPORTER("PDF Oficial", "📄")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImperialBrainMasterScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val documents by viewModel.imperialBrainMasterEngine.documentsMemory.collectAsState()
    val causalReports by viewModel.imperialBrainMasterEngine.causalReports.collectAsState()
    val coordinatedSoftwares by viewModel.imperialBrainMasterEngine.coordinatedSoftwares.collectAsState()
    val deepReasonings by viewModel.imperialBrainMasterEngine.deepReasonings.collectAsState()
    val latestInsight by viewModel.imperialBrainMasterEngine.latestMasterInsight.collectAsState()

    var selectedTab by remember { mutableStateOf(BrainMasterTab.REASONING_P1) }

    // Paleta Imperial Estricta (CERO MORADO)
    val gold = Color(0xFFD4AF37)
    val emerald = Color(0xFF10B981)
    val blue = Color(0xFF3B82F6)
    val cyan = Color(0xFF06B6D4)
    val bgDark = Color(0xFF05070A)
    val surfaceDark = Color(0xFF0F172A)
    val borderDark = Color(0xFF1E293B)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape),
                            color = gold,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("👑", fontSize = 18.sp)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "CEREBRO MASTER DEFINITIVO",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = gold
                            )
                            Text(
                                "Titan 3 PB • RAG Total • Inferencia Causal",
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val msg = viewModel.executeMasterCoordinateAll()
                            Toast.makeText(context, "Coordinación 135+ completada", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = "Sincronizar", tint = emerald)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = surfaceDark)
            )
        },
        containerColor = bgDark,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // HUD DE ESTADO IMPERIAL
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, gold.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ESTADO CEREBRO MASTER", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = gold)
                        Text(latestInsight, fontSize = 11.sp, color = Color.White, maxLines = 1)
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = emerald.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, emerald)
                    ) {
                        Text(
                            "ACTIVO ∞",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = emerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // TABS ROW
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                containerColor = bgDark,
                contentColor = gold,
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                BrainMasterTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text(
                                "${tab.icon} ${tab.title}",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == tab) gold else Color(0xFF94A3B8)
                            )
                        },
                        modifier = Modifier.testTag("tab_brain_${tab.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // TAB CONTENT
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
            ) {
                when (selectedTab) {
                    BrainMasterTab.REASONING_P1 -> DeepReasoningP1View(viewModel, deepReasonings, gold, emerald, blue, cyan, surfaceDark, borderDark)
                    BrainMasterTab.RAG_TOTAL -> RagTotalView(viewModel, documents, gold, emerald, surfaceDark, borderDark)
                    BrainMasterTab.CAUSAL -> CausalInferenceView(viewModel, causalReports, gold, cyan, surfaceDark, borderDark)
                    BrainMasterTab.TITAN_MEM -> TitanMemoryView(viewModel, documents, gold, blue, surfaceDark, borderDark)
                    BrainMasterTab.COORDINATION -> SoftwaresCoordinationView(coordinatedSoftwares, gold, emerald, surfaceDark, borderDark)
                    BrainMasterTab.PDF_EXPORTER -> PdfExporterView(viewModel, context, gold, emerald, surfaceDark, borderDark)
                }
            }
        }
    }
}

@Composable
private fun RagTotalView(
    viewModel: ImperialChatViewModel,
    documents: List<ImperialDocumentMemory>,
    gold: Color,
    emerald: Color,
    surfaceDark: Color,
    borderDark: Color
) {
    var inputDocTitle by remember { mutableStateOf("") }
    var inputDocType by remember { mutableStateOf("PDF") }
    var inputDocContent by remember { mutableStateOf("") }

    val fileTypes = listOf("PDF", "DOCX", "CODE", "PROMPT", "DIAGRAM", "OCR", "AUDIO", "VIDEO", "REPO")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("📥 INGESTA UNIVERSAL RAG TOTAL", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = gold)
                    Text("Procesa cualquier formato con los 44 motores de IA, RAPTOR y Ox Alpha.", fontSize = 11.sp, color = Color(0xFF94A3B8))

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = inputDocTitle,
                        onValueChange = { inputDocTitle = it },
                        label = { Text("Título / Nombre del Recurso") },
                        placeholder = { Text("Ej: Algoritmo_Cuántico_Distributed.py") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gold,
                            unfocusedBorderColor = borderDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))

                    Text("Tipo de Archivo / Modalidad:", fontSize = 11.sp, color = Color.White)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(fileTypes) { type ->
                            FilterChip(
                                selected = inputDocType == type,
                                onClick = { inputDocType = type },
                                label = { Text(type, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = gold,
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = inputDocContent,
                        onValueChange = { inputDocContent = it },
                        label = { Text("Contenido, Código, Prompt o Ruta") },
                        placeholder = { Text("Pega el texto, fragmento de código, log de diagrama o descripción...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gold,
                            unfocusedBorderColor = borderDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (inputDocContent.isNotBlank()) {
                                viewModel.executeMasterUniversalRead(inputDocTitle, inputDocType, inputDocContent)
                                inputDocTitle = ""
                                inputDocContent = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = emerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Procesar & Guardar en Titan 3 PB", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Documentos Ingestados en Titan 3 PB (${documents.size}):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = gold)
        }

        items(documents) { doc ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = gold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, gold)
                        ) {
                            Text(doc.fileType, fontSize = 9.sp, color = gold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(doc.semanticSummary, fontSize = 11.sp, color = Color(0xFFCBD5E1))

                    Spacer(Modifier.height(6.dp))
                    Text("Conceptos: ${doc.entitiesAndConcepts.joinToString(" • ")}", fontSize = 10.sp, color = emerald)

                    Spacer(Modifier.height(6.dp))
                    Text("Sugerencias de Mejora Automáticas:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = gold)
                    doc.suggestedImprovements.take(2).forEach {
                        Text("• $it", fontSize = 10.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }
    }
}

@Composable
private fun CausalInferenceView(
    viewModel: ImperialChatViewModel,
    reports: List<CausalInferenceReport>,
    gold: Color,
    cyan: Color,
    surfaceDark: Color,
    borderDark: Color
) {
    var actionInput by remember { mutableStateOf("") }
    var outcomeInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("⚖️ INFERENCIA CAUSAL (arXiv:2403.02467)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = cyan)
                    Text("Double Machine Learning y DAGs contrafactuales: 'Si haces X ➔ pasará Y con Z% confianza'.", fontSize = 11.sp, color = Color(0xFF94A3B8))

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = actionInput,
                        onValueChange = { actionInput = it },
                        label = { Text("Acción / Tratamiento X") },
                        placeholder = { Text("Ej: Aumentar el tamaño de la ventana de contexto a 1M tokens") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cyan,
                            unfocusedBorderColor = borderDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = outcomeInput,
                        onValueChange = { outcomeInput = it },
                        label = { Text("Resultado Esperado Y") },
                        placeholder = { Text("Ej: Reducción del 85% en tiempo de síntesis de código") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cyan,
                            unfocusedBorderColor = borderDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (actionInput.isNotBlank() && outcomeInput.isNotBlank()) {
                                viewModel.executeMasterCausalAnalysis(actionInput, outcomeInput)
                                actionInput = ""
                                outcomeInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = cyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Timeline, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Calcular Inferencia Causal & ATE", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Modelos Causales Registrados (${reports.size}):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cyan)
        }

        items(reports) { rep ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, cyan.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Confianza Causal: ${rep.confidencePercent}%", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = cyan)
                        Text("ATE: ${rep.averageTreatmentEffect}", fontSize = 11.sp, color = gold, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(6.dp))
                    Text("Tratamiento X: ${rep.actionX}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Resultado Y: ${rep.outcomeY}", fontSize = 11.sp, color = Color(0xFFCBD5E1))

                    Spacer(Modifier.height(6.dp))
                    Text("Contrafactual: ${rep.counterfactualAlternative}", fontSize = 10.sp, color = Color(0xFF94A3B8))

                    Spacer(Modifier.height(4.dp))
                    Text("Confusores Controlados: ${rep.confoundersControlled.joinToString(", ")}", fontSize = 9.sp, color = Color(0xFF64748B))
                }
            }
        }
    }
}

@Composable
private fun TitanMemoryView(
    viewModel: ImperialChatViewModel,
    documents: List<ImperialDocumentMemory>,
    gold: Color,
    blue: Color,
    surfaceDark: Color,
    borderDark: Color
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = if (searchQuery.isBlank()) documents else documents.filter {
        it.title.contains(searchQuery, true) || it.semanticSummary.contains(searchQuery, true)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = surfaceDark,
            border = BorderStroke(1.dp, blue.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                Text("💾 TITAN 3 PB — NUNCA OLVIDA (CAPA ∞ INFINITO)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = blue)
                Text("Memoria perenne con búsqueda instantánea por embeddings y hash criptográfico.", fontSize = 11.sp, color = Color(0xFF94A3B8))

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar en Titan 3 PB...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = blue) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = blue,
                        unfocusedBorderColor = borderDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered) { item ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = surfaceDark,
                    border = BorderStroke(1.dp, borderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        Text(item.semanticSummary, fontSize = 10.sp, color = Color(0xFF94A3B8))
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Capa: ${item.titanStorageLayer}", fontSize = 9.sp, color = blue)
                            Text("SHA-256: ${item.sha256Fingerprint.take(12)}...", fontSize = 9.sp, color = gold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoftwaresCoordinationView(
    softwares: List<com.example.engine.ImperialMasterSoftwareStatus>,
    gold: Color,
    emerald: Color,
    surfaceDark: Color,
    borderDark: Color
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text("👑 COORDINACIÓN MAESTRA DE 135+ SOFTWARES", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = gold)
                    Text("Geo LiDAR, 3D Premium, AI Orchestrator, Telemetry, Servidor Premium y Canvas Command conectados.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
            }
        }

        items(softwares) { sw ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(sw.softwareName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        Text("Categoría: ${sw.category} • Motor: ${sw.activeEngine}", fontSize = 10.sp, color = Color(0xFF94A3B8))
                        Text("Memoria: ${sw.memoryUsageMb} MB • Telemetría: ${(sw.telemetryScore * 100).toInt()}%", fontSize = 9.sp, color = Color(0xFF64748B))
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = emerald.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, emerald)
                    ) {
                        Text(
                            sw.syncStatus,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = emerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfExporterView(
    viewModel: ImperialChatViewModel,
    context: Context,
    gold: Color,
    emerald: Color,
    surfaceDark: Color,
    borderDark: Color
) {
    var reportTopic by remember { mutableStateOf("Auditoría General del Cerebro Master") }
    var generatedFileName by remember { mutableStateOf<String?>(null) }
    var isGenerating by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = surfaceDark,
            border = BorderStroke(1.dp, gold.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("📄 PDF DOCUMENTADOR OFICIAL (FIRMA PAdES-B-LTA)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = gold)
                Text("Genera un documento PDF oficial en estándar A4 con métricas del RAG Total, Titan 3 PB, Inferencia Causal y firma criptográfica SHA-256.", fontSize = 11.sp, color = Color(0xFF94A3B8))

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = reportTopic,
                    onValueChange = { reportTopic = it },
                    label = { Text("Tema o Título del Reporte") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = gold,
                        unfocusedBorderColor = borderDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = {
                        isGenerating = true
                        try {
                            val file = viewModel.generateMasterReportPdf(context, reportTopic)
                            generatedFileName = file.name
                            Toast.makeText(context, "PDF Generado: ${file.name}", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isGenerating = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = gold),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isGenerating
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isGenerating) "Generando PDF..." else "Generar PDF Certificado PAdES", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (generatedFileName != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = emerald.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, emerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = emerald, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("PDF Generado con Éxito", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = emerald)
                        Text(generatedFileName ?: "", fontSize = 10.sp, color = Color.White)
                        Text("Firma digital PAdES-B-LTA y SHA-256 aplicadas correctamente.", fontSize = 9.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }
    }
}

@Composable
private fun DeepReasoningP1View(
    viewModel: ImperialChatViewModel,
    reasonings: List<com.example.engine.DeepReasoningResult>,
    gold: Color,
    emerald: Color,
    blue: Color,
    cyan: Color,
    surfaceDark: Color,
    borderDark: Color
) {
    var promptInput by remember { mutableStateOf("") }
    var contextInput by remember { mutableStateOf("") }
    var isExecuting by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("🧠 P1 — RAZONAMIENTO TOTAL & COMPRENSIÓN HUMANA", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = gold)
                    Text(
                        "Analiza con 44 motores en paralelo, detecta patrones RAPTOR, proyecta implicaciones Ox Alpha, lee entre líneas y almacena en Titan 3 PB.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = { Text("Pregunta, Dilema o Problema Complejo") },
                        placeholder = { Text("Ej: ¿Cómo optimizar el clúster distribuido manteniendo consistencia causal?") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = gold,
                            unfocusedBorderColor = borderDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        minLines = 2
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = contextInput,
                        onValueChange = { contextInput = it },
                        label = { Text("Contexto Adicional de Conversación (Opcional)") },
                        placeholder = { Text("Contexto de conversaciones previas o restricciones operativas...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = blue,
                            unfocusedBorderColor = borderDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (promptInput.isNotBlank()) {
                                isExecuting = true
                                viewModel.executeMasterDeepReasoning(promptInput, contextInput)
                                promptInput = ""
                                contextInput = ""
                                isExecuting = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = gold),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isExecuting
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isExecuting) "Razonando profundamente..." else "Ejecutar P1 — Razonamiento Total",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "HISTORIAL DE RAZONAMIENTOS GUARDADOS (${reasonings.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = gold
                )
                Text(
                    "Titan 3 PB Memoria Activa",
                    fontSize = 10.sp,
                    color = emerald
                )
            }
        }

        items(reasonings) { res ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = surfaceDark,
                border = BorderStroke(1.dp, borderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "💡 ${res.query.take(45)}...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = emerald.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, emerald)
                        ) {
                            Text(
                                "44 Motores || 6 Ángulos",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 9.sp,
                                color = emerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text("📝 Respuesta Lógica Profunda:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = gold)
                    Text(res.deepLogicResponse, fontSize = 11.sp, color = Color.White)

                    Spacer(Modifier.height(6.dp))

                    Text("🔍 Explicación en Lenguaje Natural:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF94A3B8))
                    Text(res.naturalLanguageExplanation, fontSize = 10.sp, color = Color(0xFFCBD5E1))

                    Spacer(Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF05070A),
                        border = BorderStroke(1.dp, borderDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("👁️ Comprensión Profunda (Entre Líneas & Subtexto):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = cyan)
                            Text("• Entre Líneas: ${res.comprehension.readBetweenTheLines}", fontSize = 9.sp, color = Color.White)
                            Text("• Intención: ${res.comprehension.explicitIntentions.firstOrNull() ?: "Directa"}", fontSize = 9.sp, color = Color.White)
                            Text("• Solución Creativa: ${res.comprehension.creativeSolutions.firstOrNull() ?: "Solución Integral"}", fontSize = 9.sp, color = emerald)
                            Text("• RAPTOR: ${res.raptorThoughtPattern}", fontSize = 9.sp, color = Color(0xFF94A3B8))
                            Text("• Ox Alpha: ${res.oxAlphaImplications}", fontSize = 9.sp, color = Color(0xFF94A3B8))
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("🧠 Pasos de Pensamiento: ${res.thoughtSteps.size}", fontSize = 9.sp, color = Color(0xFF64748B))
                        Text("💾 Titan 3 PB: Guardado Perenne", fontSize = 9.sp, color = emerald)
                    }
                }
            }
        }
    }
}

