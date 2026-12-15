package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.engine.*
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch

private val OrangeAccent = Color(0xFFF97316)
private val GreenAccent = Color(0xFF22C55E)
private val BlueAccent = Color(0xFF38BDF8)
private val PurpleAccent = Color(0xFFA855F7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfrastructureHubScreen(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("GPU & ROCm", "Tile Kernels", "Lightpanda", "Chrome CDP", "WebClaw", "Maps Scrapper")
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {
        // Tab Row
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
                    modifier = Modifier.testTag("infra_tab_$index")
                )
            }
        }

        when (selectedTab) {
            0 -> RocmGpuTab(viewModel.rocmGpuDetectorEngine, onSendToChat)
            1 -> TileKernelsTab(viewModel.tileKernelEngine, onSendToChat)
            2 -> LightpandaTab(viewModel.lightpandaEngine, onSendToChat)
            3 -> ChromeCdpTab(viewModel.chromeDevToolsEngine, onSendToChat)
            4 -> WebClawTab(viewModel.webClawEngine, onSendToChat)
            5 -> MapsScrapperTab(viewModel.mapsScrapperEngine, onSendToChat)
        }
    }
}

@Composable
fun RocmGpuTab(
    detector: RocmGpuDetectorEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var outputText by remember { mutableStateOf<String?>(null) }
    var isAuditing by remember { mutableStateOf(false) }

    val env = remember { detector.detectEnvironment() }
    val rocm = remember { detector.detectRocmStack() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Default.DeveloperBoard,
                            contentDescription = null,
                            tint = PurpleAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Virtual GPU & ROCm Detector (Linux/PC/Android)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "• Runtime: ${env.osName} (${env.arch})\n• Kernel: ${env.kernelVersion}\n• Stack ROCm: ${if (rocm.hasRocm) "AMD ROCm 6.2 Activo" else "No detectado (Android Fallback)"}\n• Acelerador: SIMD NEON + OpenMP Native",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = Color(0xFF1C130A),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = rocm.fallbackReason,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrangeAccent,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isAuditing = true
                            outputText = detector.executeSlashCommand("/gpu-detectar")
                            isAuditing = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🔍 Detectar", fontSize = 12.sp, color = Color.White)
                }

                Button(
                    onClick = {
                        scope.launch {
                            isAuditing = true
                            outputText = detector.executeSlashCommand("/gpu-benchmark")
                            isAuditing = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("⚡ Benchmark", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onSendToChat("/gpu-estado") },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("💬 Enviar Chat", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isAuditing) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = PurpleAccent, modifier = Modifier.size(24.dp))
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF141414),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Resultado de Diagnóstico:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GreenAccent,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = outputText ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFFECECEC),
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 18.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TileKernelsTab(
    engine: TileKernelEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var outputText by remember { mutableStateOf<String?>(null) }
    val status = remember { engine.evaluateGpuCapabilities() }
    var currentQ by remember { mutableStateOf(engine.currentQuantization) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = OrangeAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Tile Kernels (SM90+ / llama.cpp Fallback)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• Requisito GPU: NVIDIA SM90+ (Hopper H100 / Blackwell B200)\n• Backend Activo: ${status.activeBackend}\n• Cuantización: $currentQ\n• Bandwidth Memoria: ${status.memoryBandwidthGbps} GB/s",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = Color(0xFF1C1109),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, OrangeAccent)
                    ) {
                        Text(
                            text = "Hook GPU Vacío y Honesto:\n${status.emptyGpuHookReason}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrangeAccent,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Modo de Cuantización llama.cpp:",
                style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFB4B4B4), fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Q4_K_M (4-bit)", "Q8_0 (8-bit)", "FP16").forEach { q ->
                    FilterChip(
                        selected = currentQ == q,
                        onClick = {
                            currentQ = q
                            engine.setQuantization(q)
                        },
                        label = { Text(q, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenAccent,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            outputText = engine.executeSlashCommand("/tile-benchmark", "")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("⚡ Benchmark GEMM", fontSize = 12.sp, color = Color.White)
                }

                Button(
                    onClick = { onSendToChat("/tile-kernels") },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("💬 Ver en Chat", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF141414),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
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
    }
}

@Composable
fun LightpandaTab(
    engine: LightpandaBrowserEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("https://news.ycombinator.com") }
    var selectorInput by remember { mutableStateOf(".titleline > a") }
    var outputText by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val crawler = remember { engine.getCrawlerStatus() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = GreenAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Lightpanda Rust Headless Browser & Crawler 24/7",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• Crawler 24/7 Estado: ACTIVO (${crawler.crawledToday} páginas hoy)\n• Rendimiento: ${crawler.throughputPagesPerSec} páginas/s\n• Consumo RAM Promedio: ${crawler.averageMemoryMb} MB (vs ~450MB en Chrome)\n• Protocolo MCP: Expuesto para agentes autónomos",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("URL a navegar / extraer") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = GreenAccent,
                    unfocusedBorderColor = Color(0xFF333333)
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            outputText = engine.executeSlashCommand("/navegar", urlInput)
                            isLoading = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🌐 /navegar", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            outputText = engine.executeSlashCommand("/extraer-datos", "$urlInput $selectorInput")
                            isLoading = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📑 /extraer-datos", fontSize = 12.sp, color = Color.White)
                }

                Button(
                    onClick = { onSendToChat("/navegar $urlInput") },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("💬 Chat", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isLoading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = GreenAccent, modifier = Modifier.size(24.dp))
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF141414),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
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
    }
}

@Composable
fun ChromeCdpTab(
    engine: ChromeDevToolsEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var targetUrl by remember { mutableStateOf("https://imperial-chat.local") }
    var outputText by remember { mutableStateOf<String?>(null) }
    val status = remember { engine.checkCdpConnection() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Default.BugReport,
                            contentDescription = null,
                            tint = BlueAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Chrome DevTools Protocol (CDP) MCP Server",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• Estado: ${if (status.isDesktopChromeActive) "Chrome Desktop 9222 Conectado" else "CDP Bridge Remoto Activo"}\n• Endpoint: ${status.endpointUrl}\n• Versión: ${status.cdpVersion}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = status.environmentNotice,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = BlueAccent,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = targetUrl,
                onValueChange = { targetUrl = it },
                label = { Text("URL a auditar con Chrome CDP") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = BlueAccent,
                    unfocusedBorderColor = Color(0xFF333333)
                )
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            outputText = engine.executeSlashCommand("/rendimiento", targetUrl)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("⚡ Rendimiento", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        scope.launch {
                            outputText = engine.executeSlashCommand("/red", targetUrl)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🌐 Red", fontSize = 11.sp, color = Color.White)
                }

                Button(
                    onClick = { onSendToChat("/debug-pagina $targetUrl") },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("💬 Chat", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF141414),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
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
    }
}

@Composable
fun WebClawTab(
    engine: WebClawEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("https://kotlinlang.org") }
    var outputText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = OrangeAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "WebClaw — Extractor Web a Markdown & JSON",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Convierte cualquier web en Markdown limpio, genera esquemas JSON listos para LLMs, mapea sitemaps y extrae identidad de marca.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("URL para WebClaw") },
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            outputText = engine.executeSlashCommand("/extraer-web", urlInput)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📄 /extraer-web", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        scope.launch {
                            outputText = engine.executeSlashCommand("/marca-web", urlInput)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1F1F1F)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🎨 /marca-web", fontSize = 11.sp, color = Color.White)
                }

                Button(
                    onClick = { onSendToChat("/mapear-sitio $urlInput") },
                    colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("🗺️ Sitemap", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF141414),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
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
    }
}

@Composable
fun MapsScrapperTab(
    engine: MapsScrapperEngine,
    onSendToChat: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var queryInput by remember { mutableStateOf("restaurantes") }
    var locationInput by remember { mutableStateOf("Madrid") }
    var limitInput by remember { mutableStateOf("5") }
    var outputText by remember { mutableStateOf<String?>(null) }
    var isScraping by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = GreenAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Google Maps Scrapper Lead Gen",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Extracción de negocios con Playwright Headless. Incluye normalización telefónica, geolocalización, anti-bot delay adaptativo (1.8s) y exportación a CSV.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFECECEC),
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = queryInput,
                    onValueChange = { queryInput = it },
                    label = { Text("Término / Categoría") },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GreenAccent,
                        unfocusedBorderColor = Color(0xFF333333)
                    )
                )

                OutlinedTextField(
                    value = locationInput,
                    onValueChange = { locationInput = it },
                    label = { Text("Ubicación") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GreenAccent,
                        unfocusedBorderColor = Color(0xFF333333)
                    )
                )

                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { limitInput = it },
                    label = { Text("Límite") },
                    modifier = Modifier.weight(0.6f),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GreenAccent,
                        unfocusedBorderColor = Color(0xFF333333)
                    )
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            isScraping = true
                            outputText = engine.executeSlashCommand("/scrape-maps", "\"$queryInput\" \"$locationInput\" ${limitInput.toIntOrNull() ?: 5}")
                            isScraping = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📍 Scrapear Leads", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onSendToChat("/scrape-maps \"$queryInput\" \"$locationInput\" $limitInput") },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("💬 Enviar a Chat", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isScraping) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = GreenAccent, modifier = Modifier.size(24.dp))
                }
            }
        }

        if (outputText != null) {
            item {
                Surface(
                    color = Color(0xFF141414),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E2E2E))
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
    }
}
