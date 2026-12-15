package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GuidedIdeDiagramNodeEntity
import com.example.data.local.GuidedIdeRouteEntity
import com.example.data.local.GuidedIdeSuggestionEntity
import com.example.ui.ImperialChatViewModel

// Strict Zero-Purple Palette
private val EmeraldGreen = Color(0xFF10B981)
private val ImperialGold = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val CrimsonRed = Color(0xFFEF4444)
private val DarkSlate = Color(0xFF0F172A)
private val CardBackground = Color(0xFF1E293B)
private val CodeEditorBg = Color(0xFF0D1117)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedIdeScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val currentCode by viewModel.guidedIdeCode.collectAsState()
    val activeDiagramType by viewModel.guidedIdeActiveDiagramType.collectAsState()
    val diagramNodes by viewModel.guidedIdeDiagramNodes.collectAsState()
    val diagramRoutes by viewModel.guidedIdeDiagramRoutes.collectAsState()
    val suggestions by viewModel.guidedIdeSuggestions.collectAsState()
    val lastExecutionResult by viewModel.guidedIdeLastExecutionResult.collectAsState()

    var viewMode by remember { mutableStateOf("DUAL") } // "DUAL", "CODE", "DIAGRAM"
    var chatInputText by remember { mutableStateOf("") }
    var isVoiceActive by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showShareCardDialog by remember { mutableStateOf(false) }
    var shareCardContent by remember { mutableStateOf("") }

    val diagramTypes = listOf("ARCH", "FLOW", "SEQ", "DATA", "LIFE")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldGreen.copy(alpha = 0.2f))
                                .border(1.dp, EmeraldGreen, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.IntegrationInstructions,
                                contentDescription = "Guided IDE",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Guided IDE + Live Diagram",
                                fontWeight = FontWeight.Bold,
                                color = LightText,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Dual View • 24/7 Chat & Voice • Route Tracing",
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("guided_ide_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = LightText
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.testTag("guided_ide_export_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Exportar Diagrama",
                            tint = CyberCyan
                        )
                    }
                    IconButton(
                        onClick = {
                            val msg = "Haz el 1 y 2"
                            val res = viewModel.executeGuidedIdeVoiceCommand(msg)
                            if (res != null) {
                                shareCardContent = res
                                showShareCardDialog = true
                            }
                        },
                        modifier = Modifier.testTag("guided_ide_quick_auto_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "Auto-Ejecutar 1 y 2",
                            tint = ImperialGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlate
                )
            )
        },
        bottomBar = {
            // Chat 24/7 & Voice Commander Persistent Panel
            GuidedIdeBottomChatBar(
                chatInputText = chatInputText,
                onChatInputChanged = { chatInputText = it },
                isVoiceActive = isVoiceActive,
                onToggleVoice = {
                    isVoiceActive = !isVoiceActive
                    if (isVoiceActive) {
                        viewModel.speakText("Guided IDE activo. Puedes decir 'Haz el 1', 'Haz el 2 y 3' o modificar tu código.")
                    }
                },
                onSendMessage = { text ->
                    if (text.isNotBlank()) {
                        val autoResult = viewModel.executeGuidedIdeVoiceCommand(text)
                        if (autoResult != null) {
                            shareCardContent = autoResult
                            showShareCardDialog = true
                        } else {
                            viewModel.sendMessage(text)
                        }
                        chatInputText = ""
                    }
                },
                onQuickSuggestion = { sugCmd ->
                    val res = viewModel.executeGuidedIdeVoiceCommand(sugCmd)
                    if (res != null) {
                        shareCardContent = res
                        showShareCardDialog = true
                    }
                }
            )
        },
        containerColor = DarkSlate
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header Bar: View Mode Switcher & Diagram Type Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // View Mode (DUAL / CODE / DIAGRAM)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CardBackground)
                        .padding(2.dp)
                ) {
                    listOf("DUAL", "CÓDIGO", "DIAGRAMA").forEach { mode ->
                        val isSelected = viewMode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) CyberCyan else Color.Transparent)
                                .clickable { viewMode = mode }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("guided_ide_viewmode_$mode")
                        ) {
                            Text(
                                text = mode,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DarkSlate else LightText
                            )
                        }
                    }
                }

                // Diagram Type Selector (ARCH, FLOW, SEQ, DATA, LIFE)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    items(diagramTypes) { type ->
                        val isSelected = activeDiagramType == type
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) ImperialGold else CardBackground)
                                .border(1.dp, if (isSelected) ImperialGold else MutedText.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .clickable { viewModel.setGuidedIdeDiagramType(type) }
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                                .testTag("guided_ide_diagtype_$type")
                        ) {
                            Text(
                                text = type,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DarkSlate else LightText
                            )
                        }
                    }
                }
            }

            // Numbered Suggestions Horizontal Strip
            SuggestionsQuickBar(
                suggestions = suggestions,
                onApply = { num ->
                    val res = viewModel.applyGuidedIdeSuggestions(listOf(num))
                    shareCardContent = res
                    showShareCardDialog = true
                    viewModel.speakText("Sugerencia $num integrada automáticamente.")
                }
            )

            // Main Dual View Layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                when (viewMode) {
                    "DUAL" -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Top: Code Editor (45% height)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            ) {
                                CodeEditorPanel(
                                    code = currentCode,
                                    onCodeChanged = { viewModel.updateGuidedIdeCode(it) }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Bottom: Live Diagram & Route Tracing (55% height)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.2f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, ImperialGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            ) {
                                LiveDiagramPanel(
                                    diagramType = activeDiagramType,
                                    nodes = diagramNodes,
                                    routes = diagramRoutes
                                )
                            }
                        }
                    }
                    "CÓDIGO" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, CyberCyan, RoundedCornerShape(10.dp))
                        ) {
                            CodeEditorPanel(
                                code = currentCode,
                                onCodeChanged = { viewModel.updateGuidedIdeCode(it) }
                            )
                        }
                    }
                    "DIAGRAMA" -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, ImperialGold, RoundedCornerShape(10.dp))
                        ) {
                            LiveDiagramPanel(
                                diagramType = activeDiagramType,
                                nodes = diagramNodes,
                                routes = diagramRoutes
                            )
                        }
                    }
                }
            }
        }
    }

    // Share Card Dialog
    if (showShareCardDialog) {
        AlertDialog(
            onDismissRequest = { showShareCardDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = EmeraldGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ejecución Automática Exitosa", fontWeight = FontWeight.Bold, color = LightText, fontSize = 16.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlate)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = shareCardContent,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = LightText
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showShareCardDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.testTag("guided_ide_sharecard_close_btn")
                ) {
                    Text("Aceptar", color = DarkSlate, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground
        )
    }

    // Export Diagram Dialog
    if (showExportDialog) {
        val mermaidCode = viewModel.getGuidedIdeExportMermaid()
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar Diagrama en Vivo", fontWeight = FontWeight.Bold, color = LightText, fontSize = 16.sp)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Formato Mermaid.js listo para exportar:", color = MutedText, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlate)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            text = mermaidCode,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = LightText
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showExportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.testTag("guided_ide_export_close_btn")
                ) {
                    Text("Copiar / Cerrar", color = DarkSlate, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground
        )
    }
}

// ─────────────────────────────────────────────────────────────
// COMPONENTES UI GUIDED IDE
// ─────────────────────────────────────────────────────────────

@Composable
private fun SuggestionsQuickBar(
    suggestions: List<GuidedIdeSuggestionEntity>,
    onApply: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(suggestions, key = { it.id }) { sug ->
            val isApplied = sug.isApplied
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isApplied) EmeraldGreen.copy(alpha = 0.2f) else CardBackground)
                    .border(
                        1.dp,
                        if (isApplied) EmeraldGreen else SapphireBlue.copy(alpha = 0.5f),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onApply(sug.number) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("guided_ide_sug_chip_${sug.number}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (isApplied) EmeraldGreen else SapphireBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${sug.number}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isApplied) DarkSlate else LightText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = sug.title.take(30) + (if (sug.title.length > 30) "..." else ""),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LightText
                        )
                        Text(
                            text = if (isApplied) "✅ Aplicado" else "⚡ Clic para auto-integrar",
                            fontSize = 9.sp,
                            color = if (isApplied) EmeraldGreen else ImperialGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeEditorPanel(
    code: String,
    onCodeChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CodeEditorBg)
    ) {
        // Code Editor Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBackground)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Code, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Editor de Código (Kotlin / Auto-Sync)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LightText)
            }
            Text("⚡ Diagrama se actualiza SOLO", fontSize = 10.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
        }

        // Code Text Area
        OutlinedTextField(
            value = code,
            onValueChange = onCodeChanged,
            modifier = Modifier
                .fillMaxSize()
                .testTag("guided_ide_code_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = LightText,
                unfocusedTextColor = LightText,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = CodeEditorBg,
                unfocusedContainerColor = CodeEditorBg
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        )
    }
}

@Composable
private fun LiveDiagramPanel(
    diagramType: String,
    nodes: List<GuidedIdeDiagramNodeEntity>,
    routes: List<GuidedIdeRouteEntity>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardBackground)
    ) {
        // Diagram Header & Telemetry
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSlate)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Hub, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Diagrama en Vivo [$diagramType]", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LightText)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldGreen)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("${nodes.size} Nodos • ${routes.size} Rutas", fontSize = 10.sp, color = MutedText)
            }
        }

        // Live Nodes and Connections List/Canvas View
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "📦 Estructura del Código en Tiempo Real:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Render Nodes
            items(nodes, key = { it.nodeId }) { node ->
                DiagramNodeCard(node = node)
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "🛣️ Route Tracing de Conexiones Activas:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ImperialGold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Render Routes
            items(routes, key = { it.routeId }) { route ->
                RouteTraceCard(route = route)
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DiagramNodeCard(node: GuidedIdeDiagramNodeEntity) {
    val nodeColor = when (node.nodeType) {
        "FUNCTION" -> EmeraldGreen
        "CLASS" -> CyberCyan
        "SERVICE" -> SapphireBlue
        "DATABASE" -> ImperialGold
        "GATEWAY" -> ImperialGold
        else -> LightText
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diagram_node_${node.nodeId}"),
        colors = CardDefaults.cardColors(containerColor = DarkSlate),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(nodeColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = node.label,
                        fontWeight = FontWeight.Bold,
                        color = LightText,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = node.description,
                        color = MutedText,
                        fontSize = 10.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(nodeColor.copy(alpha = 0.2f))
                    .border(1.dp, nodeColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = node.nodeType,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = nodeColor
                )
            }
        }
    }
}

@Composable
private fun RouteTraceCard(route: GuidedIdeRouteEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("route_trace_${route.routeId}"),
        colors = CardDefaults.cardColors(containerColor = DarkSlate.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AltRoute,
                    contentDescription = null,
                    tint = ImperialGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${route.fromNodeId} ──▶ ${route.toNodeId}",
                    fontSize = 11.sp,
                    color = LightText,
                    fontFamily = FontFamily.Monospace
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "\"${route.label}\"",
                    fontSize = 10.sp,
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${route.latencyWeight}ms",
                    fontSize = 10.sp,
                    color = EmeraldGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun GuidedIdeBottomChatBar(
    chatInputText: String,
    onChatInputChanged: (String) -> Unit,
    isVoiceActive: Boolean,
    onToggleVoice: () -> Unit,
    onSendMessage: (String) -> Unit,
    onQuickSuggestion: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSlate)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // Quick Action Command Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            item {
                QuickCommandChip("⚡ Haz el 1", EmeraldGreen) { onQuickSuggestion("Haz el 1") }
            }
            item {
                QuickCommandChip("🚀 Haz el 2 y 3", ImperialGold) { onQuickSuggestion("Haz el 2 y 3") }
            }
            item {
                QuickCommandChip("🌐 /chat-mapa", CyberCyan) { onSendMessage("/chat-mapa") }
            }
            item {
                QuickCommandChip("🛣️ /chat-rutas", SapphireBlue) { onSendMessage("/chat-rutas") }
            }
            item {
                QuickCommandChip("📥 Exportar", LightText) { onSendMessage("/chat-export-diagrama") }
            }
        }

        // Input Field & Voice Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Voice Commander Toggle
            IconButton(
                onClick = onToggleVoice,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isVoiceActive) CrimsonRed else EmeraldGreen)
                    .testTag("guided_ide_voice_btn")
            ) {
                Icon(
                    imageVector = if (isVoiceActive) Icons.Default.Mic else Icons.Default.MicNone,
                    contentDescription = "Voice Commander",
                    tint = DarkSlate,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Chat Input Field
            OutlinedTextField(
                value = chatInputText,
                onValueChange = onChatInputChanged,
                placeholder = { Text("Escribe o di 'Haz el 2 y 3'...", fontSize = 12.sp, color = MutedText) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .testTag("guided_ide_chat_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = LightText,
                    unfocusedTextColor = LightText,
                    focusedBorderColor = CyberCyan,
                    unfocusedBorderColor = MutedText.copy(alpha = 0.4f),
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground
                ),
                shape = RoundedCornerShape(20.dp),
                maxLines = 2
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Send Button
            IconButton(
                onClick = { onSendMessage(chatInputText) },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CyberCyan)
                    .testTag("guided_ide_send_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    tint = DarkSlate,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickCommandChip(text: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
