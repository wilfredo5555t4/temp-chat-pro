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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MitosisComponentEntity
import com.example.data.local.SocialTrackerEntity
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
fun SocialTrackerScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val records by viewModel.socialTrackerRecords.collectAsState()
    var targetInput by remember { mutableStateOf("") }
    var selectedScanType by remember { mutableIntStateOf(0) }
    val scanTypes = listOf("Sherlock (400+ Redes)", "Master OSINT (14 Módulos)", "Leaker (12 Brechas)")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyberCyan.copy(alpha = 0.2f))
                                .border(1.dp, CyberCyan, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ManageSearch, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Social Tracker & OSINT Hub", color = LightText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("Sherlock 400+ | Master OSINT | 12 Fuentes Leaker", color = GoldAccent, fontSize = 11.sp)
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
            // Scanner Selection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCardBg)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scanTypes.forEachIndexed { index, name ->
                    val isSel = selectedScanType == index
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedScanType = index },
                        label = { Text(name, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.25f),
                            selectedLabelColor = CyberCyan
                        )
                    )
                }
            }

            // Input Bar
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(0.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = targetInput,
                        onValueChange = { targetInput = it },
                        placeholder = {
                            val hint = when (selectedScanType) {
                                0 -> "Username / Handle (ej. satoshi_nakamoto)..."
                                1 -> "Dominio o IP (ej. target.com)..."
                                else -> "Email o Cuenta (ej. user@target.com)..."
                            }
                            Text(hint, color = MutedText, fontSize = 12.sp)
                        },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (targetInput.isNotBlank()) {
                                when (selectedScanType) {
                                    0 -> viewModel.searchSocialUsername(targetInput)
                                    1 -> viewModel.runMasterOsint(targetInput)
                                    2 -> viewModel.checkBreachLeaks(targetInput)
                                }
                                targetInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Radar, contentDescription = null, tint = Color.Black)
                    }
                }
            }

            // Record Results
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(records) { r ->
                    SocialRecordCard(r)
                }
            }
        }
    }
}

@Composable
fun SocialRecordCard(r: SocialTrackerEntity) {
    val threatColor = when (r.threatLevel) {
        "CRITICAL" -> CrimsonRed
        "HIGH" -> CrimsonRed
        "MEDIUM" -> AmberOrange
        else -> EmeraldPrimary
    }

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
                Text(r.targetQuery, color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                SeverityPill(r.threatLevel, threatColor)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Categoría: ${r.platformCategory} | Certeza: ${r.confidenceScore}%", color = CyberCyan, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Text("Hallazgos & Cuentas Detectadas:", color = MutedText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                r.detectedAccountsJson.replace("\", \"", "\n• ").replace("[\"", "• ").replace("\"]", ""),
                color = LightText,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .background(DarkBackground, RoundedCornerShape(6.dp))
                    .padding(8.dp)
                    .fillMaxWidth()
            )

            if (r.leakExposuresJson != "[]") {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Brechas & Exposiciones:", color = AmberOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    r.leakExposuresJson.replace("\", \"", "\n• ").replace("[\"", "• ").replace("\"]", ""),
                    color = LightText,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(DarkBackground, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SeverityPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
