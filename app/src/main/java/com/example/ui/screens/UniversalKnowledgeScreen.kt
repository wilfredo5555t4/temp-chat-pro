package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.local.UniversalKnowledgeEntity
import com.example.ui.ImperialChatViewModel

// Paleta Estricta SIN MORADO
private val DarkBackground = Color(0xFF0A0F1D)
private val DarkCardBg = Color(0xFF131B2E)
private val CardBorderColor = Color(0xFF1E293B)
private val GoldAccent = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val EmeraldPrimary = Color(0xFF10B981)
private val AmberOrange = Color(0xFFF97316)
private val CrimsonRed = Color(0xFFEF4444)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalKnowledgeScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val entries by viewModel.universalKnowledgeEntries.collectAsState()
    var selectedDomain by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    val domains = listOf(
        "ALL" to "Todas",
        "ECONOMICS" to "Economía & Cripto",
        "LAW" to "Derecho & GDPR",
        "LINGUISTICS" to "Lingüística 646",
        "PSYCHOLOGY" to "Psicología & Sesgos",
        "GEOLOGY" to "Geología & Sismos",
        "ASTRONOMY" to "Astronomía FLRW",
        "ENVIRONMENTAL" to "Clima & ECS",
        "MATERIALS" to "Materiales & Grafeno",
        "ARCHITECTURE" to "Estructuras & Sismo",
        "ART_MUSIC" to "Música & Temperamento"
    )

    val filteredEntries = entries.filter { entry ->
        (selectedDomain == "ALL" || entry.domain == selectedDomain) &&
        (searchQuery.isBlank() ||
         entry.topicTitle.contains(searchQuery, ignoreCase = true) ||
         entry.subField.contains(searchQuery, ignoreCase = true) ||
         entry.fundamentalTheory.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldAccent.copy(alpha = 0.2f))
                                .border(1.dp, GoldAccent, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Public,
                                contentDescription = "Universal Knowledge",
                                tint = GoldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Universal Knowledge Engine",
                                color = LightText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "10 Grandes Disciplinas Científicas & Humanísticas",
                                color = CyberCyan,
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
            // Horizontal Domain Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCardBg)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                domains.forEach { (domId, domLabel) ->
                    val isSelected = selectedDomain == domId
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) GoldAccent.copy(alpha = 0.25f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) GoldAccent else CardBorderColor,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedDomain = domId }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = domLabel,
                            color = if (isSelected) GoldAccent else MutedText,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Search and Live Analysis Card
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar concepto, modelo o ley científica...", color = MutedText) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null, tint = MutedText)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = CardBorderColor,
                        focusedTextColor = LightText,
                        unfocusedTextColor = LightText
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            viewModel.analyzeUniversalKnowledge(selectedDomain, searchQuery)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ejecutar Análisis de Conocimiento Universal", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            // Results List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredEntries) { entry ->
                    UniversalKnowledgeCard(entry, clipboardManager)
                }
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun UniversalKnowledgeCard(
    entry: UniversalKnowledgeEntity,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager
) {
    val domainColor = when (entry.domain) {
        "ECONOMICS" -> EmeraldPrimary
        "LAW" -> SapphireBlue
        "LINGUISTICS" -> CyberCyan
        "PSYCHOLOGY" -> AmberOrange
        "GEOLOGY" -> CrimsonRed
        "ASTRONOMY" -> GoldAccent
        "ENVIRONMENTAL" -> EmeraldPrimary
        "MATERIALS" -> CyberCyan
        "ARCHITECTURE" -> AmberOrange
        "ART_MUSIC" -> GoldAccent
        else -> SapphireBlue
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, domainColor.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(entry.topicTitle, color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Badge(containerColor = domainColor.copy(alpha = 0.2f)) {
                    Text(entry.subField, color = domainColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Fundamental Theory
            Text(entry.fundamentalTheory, color = LightText, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Analytical Model / Formula
            Text(
                entry.analyticalModelOrFormula,
                color = CyberCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(DarkBackground, RoundedCornerShape(6.dp))
                    .padding(8.dp)
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Normative / Empirical Rule
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(entry.normativeOrEmpiricalRule, color = MutedText, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))

            // Real-world dataset or case study
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Storage, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Dataset / Caso Real: ${entry.realWorldDatasetOrCaseStudy}", color = MutedText, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Certeza: ${entry.confidenceScore}% (Verificado)", color = EmeraldPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = {
                        clipboardManager.setText(
                            AnnotatedString("${entry.topicTitle}\n${entry.fundamentalTheory}\n${entry.analyticalModelOrFormula}\n${entry.normativeOrEmpiricalRule}")
                        )
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copiar Cita", color = GoldAccent, fontSize = 11.sp)
                }
            }
        }
    }
}
