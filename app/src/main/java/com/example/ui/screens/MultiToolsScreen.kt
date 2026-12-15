package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.engine.MultiToolsEngine
import com.example.ui.ImperialChatViewModel
import java.text.SimpleDateFormat
import java.util.*

// Paleta estricta SIN MORADO (Dark Slate, Emerald, Gold, Sapphire, Cyan, Amber, Crimson)
private val DarkBackground = Color(0xFF0B1120)
private val DarkCardBg = Color(0xFF151F32)
private val CardBorderColor = Color(0xFF1E293B)
private val EmeraldPrimary = Color(0xFF10B981)
private val GoldAccent = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val AmberOrange = Color(0xFFF97316)
private val CrimsonAlert = Color(0xFFEF4444)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiToolsScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "SEO Intelligence",
        "Ad-Block Imperial",
        "M3 Expressive",
        "Fast Transcriber",
        "Device Mockups",
        "OpenAPI → MCP",
        "Overlay HUD"
    )

    val overlayConfig by viewModel.overlayConfig.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.2f))
                                .border(1.dp, EmeraldPrimary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Build,
                                contentDescription = "Multi-Tools",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Multi-Herramienta Imperial",
                                color = LightText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "SEO • AdBlock • M3 • WhisperKit 646 • Mockups • FastMCP • HUD",
                                color = EmeraldPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = LightText)
                    }
                },
                actions = {
                    // Quick HUD toggle indicator
                    IconButton(onClick = { viewModel.toggleOverlay(!overlayConfig.isActive) }) {
                        Icon(
                            Icons.Default.Layers,
                            contentDescription = "HUD F8",
                            tint = if (overlayConfig.isActive) EmeraldPrimary else MutedText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCardBg)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    val tabColor = when (index) {
                        0 -> EmeraldPrimary
                        1 -> CyberCyan
                        2 -> GoldAccent
                        3 -> SapphireBlue
                        4 -> AmberOrange
                        5 -> EmeraldPrimary
                        else -> CyberCyan
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) tabColor.copy(alpha = 0.25f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) tabColor else CardBorderColor,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedTab = index }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) tabColor else MutedText,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Tab Content
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> SeoIntelligenceTab(viewModel)
                    1 -> AdBlockImperialTab(viewModel)
                    2 -> M3ExpressiveDesignTab(viewModel)
                    3 -> FastTranscriberTab(viewModel)
                    4 -> DeviceMockupsTab(viewModel)
                    5 -> OpenApiToMcpTab(viewModel)
                    6 -> OverlayHudTab(viewModel)
                }

                // Interactive Floating Overlay HUD preview if active
                if (overlayConfig.isActive) {
                    FloatingOverlayHudView(viewModel, overlayConfig)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 1. SEO INTELLIGENCE TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun SeoIntelligenceTab(viewModel: ImperialChatViewModel) {
    val audits by viewModel.seoAudits.collectAsState()
    val keywords by viewModel.seoKeywords.collectAsState()
    val competitors by viewModel.seoCompetitors.collectAsState()

    var auditInputUrl by remember { mutableStateOf("https://imperial.ai.studio") }
    var keywordInputTopic by remember { mutableStateOf("ai agent orchestration") }
    var competitorInputUrl by remember { mutableStateOf("competitor-flow.io") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TravelExplore, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("OpenSEO — Auditoría & AI Visibility", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = auditInputUrl,
                        onValueChange = { auditInputUrl = it },
                        label = { Text("URL del Sitio Web a Auditar", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.runSeoAudit(auditInputUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejecutar Auditoría Completa (On-Page + AI Vis)", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Audits list
        items(audits) { audit ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(audit.targetUrl, color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Badge(containerColor = EmeraldPrimary.copy(alpha = 0.2f)) {
                            Text("${audit.overallHealthScore}/100 Global", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("SEO: ${audit.seoScore}/100", color = CyberCyan, fontSize = 12.sp)
                        Text("Perf: ${audit.performanceScore}/100", color = GoldAccent, fontSize = 12.sp)
                        Text("AI Visibility: ${audit.aiVisibilityScore}%", color = EmeraldPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Keyword Research Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Investigación de Keywords & SERP Intent", color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = keywordInputTopic,
                        onValueChange = { keywordInputTopic = it },
                        label = { Text("Tema o Industria", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.researchSeoKeywords(keywordInputTopic) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Generar Keywords con Dificultad & CPC", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(keywords.take(6)) { kw ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(kw.keyword, color = LightText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Vol: ${kw.searchVolume} | Dif: ${kw.difficulty}% | CPC: $${kw.cpcUsd}", color = MutedText, fontSize = 11.sp)
                    }
                    Badge(containerColor = if (kw.aiSearchPresence) EmeraldPrimary.copy(alpha = 0.2f) else CardBorderColor) {
                        Text(if (kw.aiSearchPresence) "AI Citation" else "Orgánica", color = if (kw.aiSearchPresence) EmeraldPrimary else MutedText, fontSize = 10.sp)
                    }
                }
            }
        }

        // Competitor section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CompareArrows, contentDescription = null, tint = SapphireBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Competitor Insights Profundo", color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = competitorInputUrl,
                        onValueChange = { competitorInputUrl = it },
                        label = { Text("Dominio Competidor", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.analyzeSeoCompetitor(competitorInputUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Analizar Brecha de Mercado & Backlinks", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(competitors) { comp ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(comp.domain, color = LightText, fontWeight = FontWeight.Bold)
                        Text("DA: ${comp.domainAuthority}/100", color = SapphireBlue, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Solapamiento: ${comp.marketOverlapScore}% • Keywords comunes: ${comp.commonKeywordsCount} • Backlinks: ${comp.backlinksCount}", color = MutedText, fontSize = 11.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. AD-BLOCK IMPERIAL TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun AdBlockImperialTab(viewModel: ImperialChatViewModel) {
    val session by viewModel.adBlockSession.collectAsState()
    val rules by viewModel.adBlockRules.collectAsState()

    var customPattern by remember { mutableStateOf("*://*.tracker-ads.com/*") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (session.isAdBlockActive) CyberCyan else CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = CyberCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Helium Ad-Block & Privacidad", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Switch(
                            checked = session.isAdBlockActive,
                            onCheckedChange = { viewModel.toggleAdBlock(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = CyberCyan,
                                uncheckedThumbColor = MutedText,
                                uncheckedTrackColor = DarkBackground
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Anuncios Bloqueados", color = MutedText, fontSize = 11.sp)
                            Text("${session.totalAdsBlocked}", color = CyberCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Trackers Detenidos", color = MutedText, fontSize = 11.sp)
                            Text("${session.totalTrackersBlocked}", color = EmeraldPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Datos Ahorrados", color = MutedText, fontSize = 11.sp)
                            Text("${session.bandwidthSavedKb / 1024} MB", color = GoldAccent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Modo Incógnito Seguro (Zero Cache RAM)", color = LightText, fontSize = 13.sp)
                        Switch(
                            checked = session.isPrivateModeActive,
                            onCheckedChange = { viewModel.toggleAdBlockPrivacy(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = EmeraldPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.simulateAdBlockTraffic() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Simular Tráfico Web & Bloqueo en Tiempo Real", color = CyberCyan, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Custom Rule Adder
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Añadir Filtro Personalizado", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customPattern,
                        onValueChange = { customPattern = it },
                        label = { Text("Patrón de Dominio / Regex", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (customPattern.isNotBlank()) {
                                viewModel.addAdBlockFilter(customPattern, "TRACKER")
                                customPattern = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Registrar Regla de Filtro", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Reglas de Filtro Activas (${rules.size})", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(rules) { rule ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rule.domainPattern, color = LightText, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("Fuente: ${rule.filterListSource} • Bloqueos: ${rule.hitCount}", color = MutedText, fontSize = 11.sp)
                    }
                    Badge(containerColor = if (rule.ruleType == "ADS") AmberOrange.copy(alpha = 0.2f) else CyberCyan.copy(alpha = 0.2f)) {
                        Text(rule.ruleType, color = if (rule.ruleType == "ADS") AmberOrange else CyberCyan, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. M3 EXPRESSIVE DESIGN TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun M3ExpressiveDesignTab(viewModel: ImperialChatViewModel) {
    val projects by viewModel.designProjects.collectAsState()
    val components by viewModel.designComponents.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    var selectedColorScheme by remember { mutableStateOf("EMERALD_GOLD") }
    var selectedShapeScale by remember { mutableStateOf("EXPRESSIVE") }
    var selectedTypeScale by remember { mutableStateOf("MODERN_EXPRESSIVE") }
    var selectedMotion by remember { mutableStateOf("EMPHASIZED_SPRING") }

    val infiniteTransition = rememberInfiniteTransition(label = "wavy_progress")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("M3E Canvas — Configuración de 4 Ejes", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Eje 1: Color (Sin morado)
                    Text("1. Color Scheme:", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("EMERALD_GOLD", "SAPPHIRE_CYAN", "SUNSET_AMBER").forEach { scheme ->
                            FilterChip(
                                selected = selectedColorScheme == scheme,
                                onClick = {
                                    selectedColorScheme = scheme
                                    viewModel.updateDesignTheme(scheme, selectedShapeScale, selectedTypeScale, selectedMotion)
                                },
                                label = { Text(scheme, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.25f),
                                    selectedLabelColor = GoldAccent
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    // Eje 2: Shape
                    Text("2. Shape Radius:", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("COMPACT (8dp)", "STANDARD (16dp)", "EXPRESSIVE (24dp)").forEach { shape ->
                            FilterChip(
                                selected = selectedShapeScale == shape.substringBefore(" "),
                                onClick = {
                                    val s = shape.substringBefore(" ")
                                    selectedShapeScale = s
                                    viewModel.updateDesignTheme(selectedColorScheme, s, selectedTypeScale, selectedMotion)
                                },
                                label = { Text(shape, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary.copy(alpha = 0.25f),
                                    selectedLabelColor = EmeraldPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    // Eje 3 & 4: Type & Motion
                    Text("3. Type: $selectedTypeScale | 4. Motion: $selectedMotion", color = CyberCyan, fontSize = 11.sp)
                }
            }
        }

        // Live Expressive Preview Components
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(24.dp), // Expressive radius
                border = androidx.compose.foundation.BorderStroke(2.dp, EmeraldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Vista Previa M3 Expressive (Phone + Desktop)", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Expressive Wavy Progress bar
                    Text("Loading Indicator Animado (Wavy Expressive):", color = MutedText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { waveOffset },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EmeraldPrimary,
                        trackColor = DarkBackground
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    // Expressive Segmented Buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.connectDesignComponents("comp_1", "comp_2") },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Magnetic Connect", color = Color.Black, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { /* Demo transition */ },
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Spring Gesture", color = GoldAccent, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Export prompt for AI
        item {
            val project = projects.firstOrNull()
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Prompt Output para Agentes AI", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(project?.generatedAiPrompt ?: ""))
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", tint = EmeraldPrimary)
                        }
                    }
                    Text(
                        project?.generatedAiPrompt ?: "Especificación M3 generada lista para exportar a Kotlin Compose.",
                        color = MutedText,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. FAST TRANSCRIBER TAB (646 IDIOMAS)
// ─────────────────────────────────────────────────────────────
@Composable
fun FastTranscriberTab(viewModel: ImperialChatViewModel) {
    val jobs by viewModel.transcriptionJobs.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    var selectedLangIso by remember { mutableStateOf("spa") }
    var audioInputSource by remember { mutableStateOf("conferencia_ia_multimodal.mp3") }
    var enableDiarization by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SapphireBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = SapphireBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("FastTranscriber — WhisperKit On-Device", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("646 Idiomas • Archivos hasta 15 GB • Identificación de Hablantes", color = SapphireBlue, fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = audioInputSource,
                        onValueChange = { audioInputSource = it },
                        label = { Text("Archivo de Audio/Video o URL", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Seleccionar Idioma de Reconocimiento (646 disponibles):", color = MutedText, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MultiToolsEngine.LANGUAGES_646_CATALOG.take(16).forEach { (iso, name) ->
                            FilterChip(
                                selected = selectedLangIso == iso,
                                onClick = { selectedLangIso = iso },
                                label = { Text(name, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SapphireBlue.copy(alpha = 0.3f),
                                    selectedLabelColor = SapphireBlue
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Diarización de Hablantes (Speaker 1, 2...)", color = LightText, fontSize = 13.sp)
                        Switch(
                            checked = enableDiarization,
                            onCheckedChange = { enableDiarization = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SapphireBlue
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.transcribeMedia(audioInputSource, selectedLangIso, enableDiarization)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Iniciar Transcripción WhisperKit (Gratis / Ilimitado)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Historial de Transcripciones Realizadas (${jobs.size})", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(jobs) { job ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(job.fileNameOrUrl, color = LightText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Badge(containerColor = SapphireBlue.copy(alpha = 0.2f)) {
                            Text(job.detectedLanguageName, color = SapphireBlue, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        job.transcriptText,
                        color = LightText,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(DarkBackground, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Hablantes: ${job.speakersCount} • ${job.executionTimeMs}ms", color = MutedText, fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { clipboardManager.setText(AnnotatedString(job.srtContent)) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("SRT", color = EmeraldPrimary, fontSize = 10.sp)
                            }
                            OutlinedButton(
                                onClick = { clipboardManager.setText(AnnotatedString(job.vttContent)) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("VTT", color = CyberCyan, fontSize = 10.sp)
                            }
                            OutlinedButton(
                                onClick = { clipboardManager.setText(AnnotatedString(job.transcriptText)) },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("TXT", color = LightText, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 5. DEVICE MOCKUPS TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun DeviceMockupsTab(viewModel: ImperialChatViewModel) {
    val mockups by viewModel.deviceMockups.collectAsState()

    var selectedFamily by remember { mutableStateOf("IPHONE") }
    var selectedModel by remember { mutableStateOf("iPhone 16 Pro Max") }
    var selectedOrientation by remember { mutableStateOf("PORTRAIT") }
    var selectedColor by remember { mutableStateOf("Natural Titanium") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AmberOrange)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = AmberOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("MockAppleDevice — Generador de Mockups", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    // Family selector
                    Text("Familia de Dispositivo:", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("IPHONE", "IPAD", "MACBOOK", "APPLE_WATCH").forEach { fam ->
                            FilterChip(
                                selected = selectedFamily == fam,
                                onClick = {
                                    selectedFamily = fam
                                    selectedModel = when (fam) {
                                        "IPHONE" -> "iPhone 16 Pro Max"
                                        "IPAD" -> "iPad Pro 13\""
                                        "MACBOOK" -> "MacBook Pro 16\""
                                        else -> "Apple Watch Ultra 2"
                                    }
                                },
                                label = { Text(fam, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmberOrange.copy(alpha = 0.3f),
                                    selectedLabelColor = AmberOrange
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    // Color finishes (Sin morado)
                    Text("Acabado y Color:", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Natural Titanium", "Space Black", "Desert Gold", "Silver").forEach { color ->
                            FilterChip(
                                selected = selectedColor == color,
                                onClick = { selectedColor = color },
                                label = { Text(color, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldAccent.copy(alpha = 0.3f),
                                    selectedLabelColor = GoldAccent
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    // Orientation
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedOrientation == "PORTRAIT",
                            onClick = { selectedOrientation = "PORTRAIT" },
                            label = { Text("Portrait (Vertical)") }
                        )
                        FilterChip(
                            selected = selectedOrientation == "LANDSCAPE",
                            onClick = { selectedOrientation = "LANDSCAPE" },
                            label = { Text("Landscape (Horizontal)") }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                viewModel.createDeviceMockup(selectedFamily, selectedModel, selectedOrientation, selectedColor)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberOrange),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Generar Mockup 4K", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.createDeviceMockup("IPHONE", "iPhone 16 Pro Max", "PORTRAIT", "Natural Titanium")
                                viewModel.createDeviceMockup("IPAD", "iPad Pro 13\"", "LANDSCAPE", "Space Black")
                                viewModel.createDeviceMockup("MACBOOK", "MacBook Pro 16\"", "LANDSCAPE", "Silver")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent)
                        ) {
                            Text("Exportar Lote", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(mockups) { mockup ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(mockup.cornerRadiusDp.coerceAtMost(24).dp),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color(android.graphics.Color.parseColor(mockup.finishColorHex)))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${mockup.deviceModel} (${mockup.orientation})", color = LightText, fontWeight = FontWeight.Bold)
                        Badge(containerColor = AmberOrange.copy(alpha = 0.2f)) {
                            Text(mockup.exportResolution, color = AmberOrange)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Acabado: ${mockup.finishColorName} • Sombras Naturales: Ambient + Rim Light • Radio: ${mockup.cornerRadiusDp}dp", color = MutedText, fontSize = 11.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 6. OPENAPI TO MCP TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun OpenApiToMcpTab(viewModel: ImperialChatViewModel) {
    val servers by viewModel.openApiMcpServers.collectAsState()
    var openApiUrl by remember { mutableStateOf("https://api.imperial.io/v3/openapi.json") }
    var selectedAuth by remember { mutableStateOf("OAUTH2_GOOGLE") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("FastMCP — OpenAPI 3.x to MCP Server", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = openApiUrl,
                        onValueChange = { openApiUrl = it },
                        label = { Text("URL o Esquema OpenAPI JSON/YAML", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Proveedor de Autenticación:", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("OAUTH2_GOOGLE", "OAUTH2_GITHUB", "OAUTH2_AZURE", "API_KEY").forEach { auth ->
                            FilterChip(
                                selected = selectedAuth == auth,
                                onClick = { selectedAuth = auth },
                                label = { Text(auth, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldPrimary.copy(alpha = 0.3f),
                                    selectedLabelColor = EmeraldPrimary
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.convertOpenApiToMcp(openApiUrl, selectedAuth) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Convertir OpenAPI a MCP & Iniciar SSE Gateway", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(servers) { srv ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(srv.serverName, color = LightText, fontWeight = FontWeight.Bold)
                        Badge(containerColor = EmeraldPrimary.copy(alpha = 0.2f)) {
                            Text("${srv.toolsGeneratedCount} Tools", color = EmeraldPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Base URL: ${srv.targetBaseUrl}", color = CyberCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Auth: ${srv.authType} • SSE Streaming: Activo", color = MutedText, fontSize = 11.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 7. OVERLAY HUD TAB (DLSS SWAPPER INSPIRED)
// ─────────────────────────────────────────────────────────────
@Composable
fun OverlayHudTab(viewModel: ImperialChatViewModel) {
    val config by viewModel.overlayConfig.collectAsState()

    var opacity by remember(config.opacityPercent) { mutableFloatStateOf(config.opacityPercent.toFloat()) }
    var scale by remember(config.scalePercent) { mutableFloatStateOf(config.scalePercent.toFloat()) }
    var fps by remember(config.targetFps) { mutableFloatStateOf(config.targetFps.toFloat()) }
    var sharpness by remember(config.sharpnessScore) { mutableFloatStateOf(config.sharpnessScore.toFloat()) }
    var temp by remember(config.aiTemperature) { mutableFloatStateOf(config.aiTemperature) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Layers, contentDescription = null, tint = CyberCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Overlay Imperial HUD (Tecla ${config.toggleHotkey})", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Switch(
                            checked = config.isActive,
                            onCheckedChange = { viewModel.toggleOverlay(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = CyberCyan
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    // Sliders en vivo
                    Text("Opacidad del Overlay: ${opacity.toInt()}%", color = MutedText, fontSize = 12.sp)
                    Slider(
                        value = opacity,
                        onValueChange = {
                            opacity = it
                            viewModel.updateOverlayParameters(opacity.toInt(), scale.toInt(), fps.toInt(), sharpness.toInt(), temp)
                        },
                        valueRange = 20f..100f,
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                    )

                    Text("FPS Target de Renderizado: ${fps.toInt()} FPS", color = MutedText, fontSize = 12.sp)
                    Slider(
                        value = fps,
                        onValueChange = {
                            fps = it
                            viewModel.updateOverlayParameters(opacity.toInt(), scale.toInt(), fps.toInt(), sharpness.toInt(), temp)
                        },
                        valueRange = 30f..144f,
                        colors = SliderDefaults.colors(thumbColor = EmeraldPrimary, activeTrackColor = EmeraldPrimary)
                    )

                    Text("Nitidez de Renderizado (Sharpness): ${sharpness.toInt()}%", color = MutedText, fontSize = 12.sp)
                    Slider(
                        value = sharpness,
                        onValueChange = {
                            sharpness = it
                            viewModel.updateOverlayParameters(opacity.toInt(), scale.toInt(), fps.toInt(), sharpness.toInt(), temp)
                        },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Temas HUD Personalizables (Sin morado):", color = MutedText, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "Emerald" to "#10B981",
                            "Azure" to "#3B82F6",
                            "Gold" to "#D4AF37",
                            "Cyan" to "#06B6D4"
                        ).forEach { (name, hex) ->
                            FilterChip(
                                selected = config.themeColorHex == hex,
                                onClick = { viewModel.updateOverlayTheme(name, hex) },
                                label = { Text(name, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(android.graphics.Color.parseColor(hex)).copy(alpha = 0.3f),
                                    selectedLabelColor = Color(android.graphics.Color.parseColor(hex))
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// FLOATING OVERLAY HUD VIEW (Renderizado en tiempo real)
// ─────────────────────────────────────────────────────────────
@Composable
fun FloatingOverlayHudView(
    viewModel: ImperialChatViewModel,
    config: OverlayConfigEntity
) {
    val themeColor = Color(android.graphics.Color.parseColor(config.themeColorHex))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Card(
            modifier = Modifier
                .width(280.dp)
                .background(Color.Transparent),
            colors = CardDefaults.cardColors(
                containerColor = DarkCardBg.copy(alpha = config.opacityPercent / 100f)
            ),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, themeColor)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(themeColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("HUD [${config.toggleHotkey}]", color = LightText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    IconButton(
                        onClick = { viewModel.toggleOverlay(false) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MutedText, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("FPS: ${config.targetFps} | Frame: 8.3ms", color = themeColor, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("Nitidez: ${config.sharpnessScore}% | Temp IA: ${config.aiTemperature}", color = LightText, fontSize = 10.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(
                        onClick = { /* Quick action */ },
                        colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Ajuste Rápido", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.toggleAdBlock(true) },
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, themeColor),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Shield", color = themeColor, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}
