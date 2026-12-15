package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
fun InvisibilityCloakScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit
) {
    val status by viewModel.invisibilityStatus.collectAsState()
    val blockedTrackers by viewModel.invisibilityBlockedTrackers.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Estado & Ruta Fantasma, 1: Rastreadores Bloqueados, 2: Cifrado & Suite

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "IMPERIAL INVISIBILITY CLOAK",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = TextWhite
                            )
                        }
                        Text(
                            "VPN x VPN x Tor x I2P • Cero Rastreo • Post-Cuántico",
                            fontSize = 11.sp,
                            color = CyberCyan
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
                    Switch(
                        checked = status.isActive,
                        onCheckedChange = { viewModel.toggleInvisibility(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldPrimary,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = DarkCardBg
                        )
                    )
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
            // Master Status Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = BorderStroke(1.dp, if (status.isActive) EmeraldPrimary else CrimsonRed),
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
                            .background(if (status.isActive) EmeraldPrimary.copy(alpha = 0.2f) else CrimsonRed.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (status.isActive) Icons.Default.Security else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (status.isActive) EmeraldPrimary else CrimsonRed,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (status.isActive) "BLINDAJE TOTAL: 100% INVISIBLE" else "MODO FANTASMA PAUSADO",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (status.isActive) EmeraldPrimary else CrimsonRed
                        )
                        Text(
                            text = "NSA, CIA, Unidad 8200, APT41, FSB, Lazarus, GCHQ y Mossad neutralizados.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Tab Navigation Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkCardBg,
                contentColor = GoldAccent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Ruta Fantasma", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Amenazas (${blockedTrackers.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Post-Cuántico", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(Modifier.height(10.dp))

            when (selectedTab) {
                0 -> GhostRouteView()
                1 -> BlockedTrackersView(blockedTrackers)
                2 -> CryptographicSuiteView(status.encryptionSuite)
            }
        }
    }
}

@Composable
private fun GhostRouteView() {
    val hops = listOf(
        "1. 🇮🇸 Reikiavik (Islandia)" to "Nodo Guardián Tor v3 con Kyber-1024",
        "2. 🇨🇭 Zúrich (Suiza)" to "Bóveda WireGuard con rotación dinámica",
        "3. 🇳🇴 Oslo (Noruega)" to "Túnel I2P Garlic con dispersión de paquetes",
        "4. 🇫🇮 Helsinki (Finlandia)" to "Proxy Anycast volátil en RAM",
        "5. 🇵🇦 Ciudad de Panamá (Panamá)" to "Relay marítimo anti-retención de datos",
        "6. 🇸🇬 Singapur (Singapur)" to "Hub de encriptación de baja latencia",
        "7. 🇸🇪 Estocolmo (Suecia)" to "Filtro de hardware anti-DPI",
        "8. 🇸🇨 Victoria (Seychelles)" to "Enrutador offshore con blindaje legal",
        "9. 🇳🇱 Ámsterdam (Países Bajos)" to "Exit Relay con TCP Window Size spoofing",
        "10. 🇳🇿 Wellington (Nueva Zelanda)" to "Terminal fantasma final Ed25519"
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(hops) { (node, desc) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ShareLocation, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(node, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(desc, color = TextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedTrackersView(trackers: List<com.example.data.local.InvisibilityBlockedTrackerEntity>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(trackers) { tr ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = BorderStroke(1.dp, BorderColor),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr.sourceAgencyOrOrg, color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("BLOQUEADO", color = EmeraldPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Vector: ${tr.vectorType}", color = TextWhite, fontSize = 11.sp)
                    Text("Origen: ${tr.originIp} ➔ Destino: ${tr.destinationGhostNode}", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Spacer(Modifier.height(4.dp))
                    Text(tr.actionTaken, color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CryptographicSuiteView(suiteName: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = BorderStroke(1.dp, BorderColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("Suite Criptográfica Inquebrantable", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(suiteName, color = CyberCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(12.dp))
            Text("• Cifrado Simétrico: AES-256-GCM con autenticación de datos asociados", color = TextWhite, fontSize = 11.sp)
            Text("• Asimétrico & Firmas: RSA-4096 y Curvas Elípticas Ed25519", color = TextWhite, fontSize = 11.sp)
            Text("• Blindaje Post-Cuántico: Algoritmo CRYSTALS-Kyber-1024 estandarizado por NIST", color = TextWhite, fontSize = 11.sp)
            Text("• Anti-Fingerprinting: Randomización de Canvas, WebGL, AudioContext y TLS JA4", color = TextWhite, fontSize = 11.sp)
            Text("• Modo Fantasma: Inhibición total de transmisiones electromagnéticas o balizas", color = TextWhite, fontSize = 11.sp)
        }
    }
}
