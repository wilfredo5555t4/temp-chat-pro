package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ImperialChatViewModel

// Paleta Estricta SIN MORADO (Dark Slate, Imperial Gold, Cyber Cyan, Emerald Green, Amber, Crimson Red)
private val DarkBackground = Color(0xFF0A0F1D)
private val DarkCardBg = Color(0xFF131B2E)
private val BorderColor = Color(0xFF1E293B)
private val GoldAccent = Color(0xFFD4AF37)
private val CyberCyan = Color(0xFF06B6D4)
private val EmeraldPrimary = Color(0xFF10B981)
private val AmberOrange = Color(0xFFF97316)
private val CrimsonRed = Color(0xFFEF4444)
private val TextWhite = Color(0xFFF8FAFC)
private val TextMuted = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FirewallAbsolutoScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit
) {
    val status by viewModel.firewallStatus.collectAsState()
    val passes by viewModel.firewallPasses.collectAsState()
    val logs by viewModel.firewallBlockedLogs.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Estado General & 5 Niveles, 1: Pases Imperiales, 2: Logs de Bloqueo
    var showNewPassDialog by remember { mutableStateOf(false) }
    var targetService by remember { mutableStateOf("") }
    var passPurpose by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = CrimsonRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "FIREWALL ABSOLUTO",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = TextWhite
                            )
                        }
                        Text(
                            "Bloqueo TOTAL de Entrada • Solo Salida con Pase Imperial",
                            fontSize = 11.sp,
                            color = GoldAccent
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = GoldAccent
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { viewModel.blockAllInboundFirewall() },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("DROP TOTAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp)
        ) {
            // Master Metrics Card
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = BorderStroke(1.dp, CrimsonRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CrimsonRed.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GppGood,
                            contentDescription = null,
                            tint = CrimsonRed,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NIVEL 5: PROTECCIÓN ABSOLUTA ACTIVA",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = CrimsonRed
                        )
                        Text(
                            text = "NADA ENTRA SIN PERMISO. Ni hackers, ni anuncios, ni correos no autorizados.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Intrusiones Neutralizadas: ${status.totalInboundBlockedCount} | Pases de Salida: ${passes.size}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkCardBg,
                contentColor = GoldAccent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("5 Niveles", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Pases Imperiales (${passes.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Registros (${logs.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(Modifier.height(10.dp))

            when (selectedTab) {
                0 -> ProtectionLevelsView()
                1 -> PassesListView(passes) { showNewPassDialog = true }
                2 -> BlockedLogsView(logs)
            }
        }
    }

    if (showNewPassDialog) {
        AlertDialog(
            onDismissRequest = { showNewPassDialog = false },
            title = { Text("Otorgar Pase Imperial de Salida", color = GoldAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = targetService,
                        onValueChange = { targetService = it },
                        label = { Text("Servicio / Destino (Ej: Gemini API)", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, focusedTextColor = TextWhite)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passPurpose,
                        onValueChange = { passPurpose = it },
                        label = { Text("Propósito de Salida Autorizado", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyberCyan, focusedTextColor = TextWhite)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetService.isNotBlank()) {
                            viewModel.grantImperialPass(targetService, passPurpose.ifBlank { "Tránsito Autorizado" })
                            targetService = ""
                            passPurpose = ""
                            showNewPassDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Emitir Pase con Firma SHA-256", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewPassDialog = false }) {
                    Text("Cancelar", color = TextMuted)
                }
            },
            containerColor = DarkBackground
        )
    }
}

@Composable
private fun ProtectionLevelsView() {
    val levels = listOf(
        "Nivel 1: Filtrado de Anuncios y Telemetría" to "Eliminación de trackers de Google, Meta y telemetría de apps en segundo plano.",
        "Nivel 2: Cierre de Puertos y Protección SYN" to "Blindaje contra escaneos de puertos Nmap y neutralización de SYN Floods.",
        "Nivel 3: Blindaje Anti-Exploit e Inspección DPI" to "Prevención de Zero-Days, inyección SQL, JNDI y exploits de memoria.",
        "Nivel 4: Anti-Phishing y Aislamiento de Correo" to "Descarta todo correo o mensaje que no cuente con firma criptográfica válida.",
        "Nivel 5: BLOQUEO TOTAL IMPERIAL (Activo)" to "CERO ENTRADA. Drop silencioso absoluto. Solo sale tráfico con Pase Imperial firmado."
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(levels) { (title, desc) ->
            val isMax = title.contains("Nivel 5")
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = BorderStroke(1.dp, if (isMax) CrimsonRed else BorderColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isMax) Icons.Default.CheckCircle else Icons.Default.Shield,
                        contentDescription = null,
                        tint = if (isMax) EmeraldPrimary else CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(title, color = if (isMax) CrimsonRed else TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(desc, color = TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PassesListView(passes: List<com.example.data.local.FirewallImperialPassEntity>, onAddPass: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pases de Tránsito Saliente", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            OutlinedButton(
                onClick = onAddPass,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Nuevo Pase", color = EmeraldPrimary, fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(passes) { pass ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    border = BorderStroke(1.dp, BorderColor),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pass.grantedTo, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("AUTORIZADO 🟢", color = EmeraldPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(pass.purpose, color = TextMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(2.dp))
                        Text("Firma SHA-256: ${pass.tokenSignatureSha256}", color = CyberCyan, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedLogsView(logs: List<com.example.data.local.FirewallBlockedLogEntity>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(logs) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(log.attackCategory, color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("NIVEL ${log.protectionLevelEnforced}", color = AmberOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("Origen: ${log.inboundOrigin}", color = TextWhite, fontSize = 11.sp)
                    Text("Destino: ${log.targetPortOrResource}", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Spacer(Modifier.height(2.dp))
                    Text(log.reason, color = CyberCyan, fontSize = 10.sp)
                }
            }
        }
    }
}
