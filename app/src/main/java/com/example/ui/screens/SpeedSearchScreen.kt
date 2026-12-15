package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SpeedSearchJobEntity
import com.example.engine.SpeedCountResult
import com.example.engine.SpeedSearchResult
import com.example.engine.VirtualGbFile
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedSearchScreen(
    viewModel: ImperialChatViewModel,
    modifier: Modifier = Modifier
) {
    val speedEngine = viewModel.imperialSpeedEngine
    val jobs by viewModel.speedSearchJobs.collectAsState()
    val virtualFiles = remember { speedEngine.getVirtualFiles() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("⚡ Búsqueda GB", "📊 Conteo SIMD", "🚀 Arquitectura", "🌐 API REST")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFF9100)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Imperial Speed Engine",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Búsqueda & Extracción Gigabytes • OpenMP • NEON SIMD • No-mmap",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFFFF9100).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00E676))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "5.2 GB/s Throughput",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9100)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Metrics Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpeedMetricItem(
                        icon = Icons.Default.Memory,
                        label = "Bloques",
                        value = "16 / 32 MB",
                        accentColor = Color(0xFFFF9100)
                    )
                    Divider(modifier = Modifier.height(28.dp).width(1.dp))
                    SpeedMetricItem(
                        icon = Icons.Default.Shield,
                        label = "No-mmap (>100MB)",
                        value = "ACTIVO",
                        accentColor = Color(0xFF00E676)
                    )
                    Divider(modifier = Modifier.height(28.dp).width(1.dp))
                    SpeedMetricItem(
                        icon = Icons.Default.Bolt,
                        label = "Vector SIMD",
                        value = "NEON 128-bit",
                        accentColor = Color(0xFF00B0FF)
                    )
                    Divider(modifier = Modifier.height(28.dp).width(1.dp))
                    SpeedMetricItem(
                        icon = Icons.Default.Layers,
                        label = "Alineación",
                        value = "64 Bytes",
                        accentColor = Color(0xFF7C4DFF)
                    )
                }
            }

            // Tab Bar
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Tab Contents
            when (selectedTab) {
                0 -> SearchAndExtractTab(
                    viewModel = viewModel,
                    virtualFiles = virtualFiles
                )
                1 -> SimdCountTab(
                    viewModel = viewModel,
                    virtualFiles = virtualFiles
                )
                2 -> ArchitectureTab(
                    status = speedEngine.getSpeedStatus()
                )
                3 -> LocalApiTab(
                    viewModel = viewModel,
                    jobs = jobs
                )
            }
        }
    }
}

@Composable
fun SearchAndExtractTab(
    viewModel: ImperialChatViewModel,
    virtualFiles: List<VirtualGbFile>
) {
    var selectedFilePath by remember { mutableStateOf(virtualFiles.first().path) }
    var patternInput by remember { mutableStateOf("ERROR") }
    var selectedChunkSize by remember { mutableIntStateOf(32) }
    var selectedFormat by remember { mutableStateOf("CSV") }
    var searchResult by remember { mutableStateOf<SpeedSearchResult?>(null) }
    var isRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🎯 Configuración de Búsqueda & Extracción",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Archivo de Entrada (Gigabytes):", style = MaterialTheme.typography.labelMedium)
                    virtualFiles.forEach { vf ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFilePath = vf.path }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedFilePath == vf.path,
                                onClick = { selectedFilePath = vf.path }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "${vf.path} (${vf.sizeMb / 1024.0} GB)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = vf.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = patternInput,
                        onValueChange = { patternInput = it },
                        label = { Text("Patrón a Buscar / Regex") },
                        placeholder = { Text("Ej: ERROR, CRITICAL, SELECT, TIMEOUT") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Block Size and Format Selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Tamaño de Bloque:", style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(16, 32).forEach { size ->
                                    FilterChip(
                                        selected = selectedChunkSize == size,
                                        onClick = { selectedChunkSize = size },
                                        label = { Text("${size} MB", fontSize = 11.sp) }
                                    )
                                }
                            }
                        }

                        Column {
                            Text("Formato de Exportación:", style = MaterialTheme.typography.labelSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("CSV", "JSON", "MARKDOWN").forEach { fmt ->
                                    FilterChip(
                                        selected = selectedFormat == fmt,
                                        onClick = { selectedFormat = fmt },
                                        label = { Text(fmt, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                isRunning = true
                                scope.launch {
                                    val res = viewModel.imperialSpeedEngine.searchPattern(
                                        selectedFilePath,
                                        patternInput,
                                        selectedChunkSize,
                                        25
                                    )
                                    searchResult = res
                                    isRunning = false
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_speed_search"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9100))
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Buscar en GBs")
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    viewModel.extractAndExportPattern(selectedFilePath, patternInput, selectedFormat)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Extraer a $selectedFormat")
                        }
                    }
                }
            }
        }

        searchResult?.let { res ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚡ Resultados de Extracción (${res.totalMatches} matches)",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Surface(
                                color = Color(0xFF00E676).copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${String.format("%.2f", res.throughputGbps)} GB/s (${res.durationMs} ms)",
                                    color = Color(0xFF00E676),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "🛡️ ${res.memoryPolicy}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF9100)
                        )
                        Text(
                            text = "⚙️ ${res.hardwareAcceleration}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            res.extractedLines.take(8).forEach { line ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Línea: #${line.lineNumber}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color(0xFFFF9100)
                                            )
                                            Text(
                                                text = "Offset: 0x${line.byteOffset.toString(16)}",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = line.content,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun SimdCountTab(
    viewModel: ImperialChatViewModel,
    virtualFiles: List<VirtualGbFile>
) {
    var countResult by remember { mutableStateOf<SpeedCountResult?>(null) }
    var patternInput by remember { mutableStateOf("CRITICAL") }
    var selectedFilePath by remember { mutableStateOf(virtualFiles.first().path) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 Conteo Ultrarrápido de Patrones (SIMD Vector Scan)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Calcula la frecuencia exacta de un token en datasets de decenas de GBs sin cargar el archivo completo en memoria.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = patternInput,
                        onValueChange = { patternInput = it },
                        label = { Text("Patrón a Contar") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                countResult = viewModel.imperialSpeedEngine.countMatches(selectedFilePath, patternInput)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejecutar Conteo SIMD")
                    }
                }
            }
        }

        countResult?.let { res ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Coincidencias Exactas", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${res.totalCount}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF00E676)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Escaneados ${res.chunksScanned} bloques de 32 MB en ${res.durationMs} ms (${String.format("%.2f", res.throughputGbps)} GB/s)",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ArchitectureTab(
    status: com.example.engine.SpeedEngineStatus
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Arquitectura de Rendimiento Imperial",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Ingeniería de bajo nivel para procesamiento streaming de GBs/TBs a velocidad de hardware.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            ArchSpecCard(
                title = "1. Protocolo No-mmap (>100 MB)",
                detail = "Archivos mayores a 100 MB evitan mmap() por diseño. El mapeo en memoria de gigabytes causa sobrecarga en tablas de páginas, VMA exhaustion y SIGBUS si el archivo es modificado concurrentemente.",
                icon = Icons.Default.Shield,
                color = Color(0xFF00E676)
            )
        }

        item {
            ArchSpecCard(
                title = "2. Lectura por Bloques Alineados (16/32 MB)",
                detail = "Buffers circulares de 16/32 MB asignados con posix_memalign a 64 bytes para coincidir exactamente con las líneas de caché L1/L2 del CPU, eliminando desalineación y reintentos de bus.",
                icon = Icons.Default.Layers,
                color = Color(0xFFFF9100)
            )
        }

        item {
            ArchSpecCard(
                title = "3. Paralelismo Multihilo OpenMP",
                detail = "Planificación dinámica sobre ${status.activeThreads} núcleos de CPU. Cada hilo procesa bloques independientes mediante algoritmo lock-free con agregación atómica de contadores.",
                icon = Icons.Default.Groups,
                color = Color(0xFF00B0FF)
            )
        }

        item {
            ArchSpecCard(
                title = "4. Vectorización SIMD (ARM NEON & AVX2)",
                detail = "Instrucciones vectoriales de 128/256 bits procesan 16 a 32 caracteres por ciclo de reloj, logrando un rendimiento sostenido de ${status.sustainedThroughputGbps} GB/s.",
                icon = Icons.Default.Bolt,
                color = Color(0xFF7C4DFF)
            )
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun LocalApiTab(
    viewModel: ImperialChatViewModel,
    jobs: List<SpeedSearchJobEntity>
) {
    var requestJson by remember {
        mutableStateOf(
            """
            {
              "filePath": "/data/logs/cluster_telemetry_12gb.log",
              "pattern": "ERROR",
              "chunkSizeMb": 32,
              "exportFormat": "JSON",
              "extractLines": true
            }
            """.trimIndent()
        )
    }
    var responseJson by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🌐 API REST Local: POST /api/v1/search-extract",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Endpoint local de alta concurrencia para microservicios y agentes externos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = requestJson,
                        onValueChange = { requestJson = it },
                        label = { Text("Request Payload JSON") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 6,
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                responseJson = viewModel.imperialSpeedEngine.handleApiSearchExtract(requestJson)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B0FF))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejecutar POST /api/v1/search-extract")
                    }
                }
            }
        }

        if (responseJson.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "🟢 HTTP 200 OK — JSON Response",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = responseJson,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Historial de Trabajos en Room",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(jobs.take(10), key = { it.jobId }) { job ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = job.jobId, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(text = "${String.format("%.2f", job.throughputGbps)} GB/s", color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Text(text = "📁 ${job.filePath} (${job.fileSizeMb / 1024.0} GB)", style = MaterialTheme.typography.labelSmall)
                    Text(text = "🎯 Patrón: \"${job.pattern}\" | ${job.totalMatches} matches | ${job.durationMs} ms", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ArchSpecCard(
    title: String,
    detail: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SpeedMetricItem(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
    }
}
