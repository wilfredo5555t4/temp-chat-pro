package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CreativeFlowItemEntity
import com.example.data.local.MuApiJobEntity
import com.example.data.local.NotebookLmPodcastEntity
import com.example.data.local.OpenMontageProjectEntity
import com.example.data.local.VibeVoiceSessionEntity
import com.example.engine.*
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreativeStudioHubScreen(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "MUAPI (500+ Modelos)" to Icons.Default.Palette,
        "OpenMontage (10+ Pipelines)" to Icons.Default.Movie,
        "Local-NotebookLM (Podcasts)" to Icons.Default.Mic,
        "Creative Flow (10 Tools)" to Icons.Default.AutoAwesome,
        "VibeVoice (60m & TTS)" to Icons.Default.GraphicEq
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Creative Studio Pro",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "MUAPI · OpenMontage · Local-NotebookLM · Creative Flow · VibeVoice",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onSendToChat("/muapi-modelos") },
                        modifier = Modifier.testTag("action_creative_help")
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = "Ayuda Creativa")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, (title, icon) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(title, fontSize = 13.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> MuApiTabContent(viewModel = viewModel, onSendToChat = onSendToChat)
                    1 -> OpenMontageTabContent(viewModel = viewModel, onSendToChat = onSendToChat)
                    2 -> LocalNotebookLmTabContent(viewModel = viewModel, onSendToChat = onSendToChat)
                    3 -> CreativeFlowTabContent(viewModel = viewModel, onSendToChat = onSendToChat)
                    4 -> VibeVoiceTabContent(viewModel = viewModel, onSendToChat = onSendToChat)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 1. MUAPI TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun MuApiTabContent(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit
) {
    val jobs by viewModel.muApiJobs.collectAsState()
    val engine = viewModel.muApiEngine
    var promptInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("IMAGE") }
    var selectedModel by remember { mutableStateOf<MuApiModelInfo?>(engine.catalog.first()) }
    var isGenerating by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("MUAPI — Generador Multi-Modelo (500+ Modelos)", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Enrutador unificado de imagen, video y audio con enriquecimiento automático de prompt, escalado 4K/8K y optimización de latencia.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("IMAGE" to "🎨 Imagen", "VIDEO" to "🎬 Video", "AUDIO" to "🎵 Audio").forEach { (cat, label) ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            selectedModel = engine.catalog.firstOrNull { it.category == cat }
                        },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                label = { Text("Prompt creativo o descripción del proyecto") },
                placeholder = { Text(if (selectedCategory == "IMAGE") "Cyberpunk neon city street 8k..." else if (selectedCategory == "VIDEO") "FPV drone racing through cyberpunk temple..." else "Synthwave orchestral master with electric guitar...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("muapi_prompt_input"),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )
        }

        item {
            Text("Seleccionar Modelo (${engine.catalog.count { it.category == selectedCategory }} disponibles):", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(engine.catalog.filter { it.category == selectedCategory }) { model ->
                    val isSelected = selectedModel?.id == model.id
                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { selectedModel = model },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(model.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                            Text("Por: ${model.provider}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Score: ${model.qualityScore}/10", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                Text("~${model.speedSeconds}s", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (promptInput.isNotBlank()) {
                        isGenerating = true
                        viewModel.triggerMuApiGeneration(
                            prompt = promptInput,
                            mediaType = selectedCategory,
                            model = selectedModel?.name
                        ) {
                            isGenerating = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("muapi_generate_button"),
                enabled = promptInput.isNotBlank() && !isGenerating,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Renderizando en Cluster GPU...")
                } else {
                    Icon(Icons.Default.FlashOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generar con ${selectedModel?.name ?: "Modelo"}")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Trabajos Generados Recientes (${jobs.size})", fontWeight = FontWeight.Bold)
                TextButton(onClick = { onSendToChat("/generar-imagen cybernetic tiger neon --modelo \"FLUX.1 Pro Ultra\"") }) {
                    Text("Ejecutar en Chat", fontSize = 12.sp)
                }
            }
        }

        items(jobs) { job ->
            MuApiJobCard(job = job, onOpenInChat = {
                onSendToChat("/generar-${job.mediaType.lowercase()} ${job.prompt}")
            })
        }
    }
}

@Composable
fun MuApiJobCard(job: MuApiJobEntity, onOpenInChat: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val icon = when (job.mediaType) {
                        "VIDEO" -> Icons.Default.Videocam
                        "AUDIO" -> Icons.Default.Audiotrack
                        else -> Icons.Default.Image
                    }
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(job.modelName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Score: ${job.qualityScore}/10", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text("\"${job.prompt}\"", style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚡ ${job.generationTimeMs}ms · ${job.status}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onOpenInChat, contentPadding = PaddingValues(0.dp)) {
                    Text("Probar Variación", fontSize = 12.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. OPENMONTAGE TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun OpenMontageTabContent(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit
) {
    val projects by viewModel.openMontageProjects.collectAsState()
    val engine = viewModel.openMontageEngine
    var selectedPipeline by remember { mutableStateOf(engine.pipelines.first()) }
    var scriptInput by remember { mutableStateOf("") }
    var isRendering by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MovieCreation, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("OpenMontage — Video Production Suite", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "10+ Pipelines de producción de video profesional con quality gates, scoring de proveedores (Sora, Runway, Kling) y desglose de guión a planos.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Text("10+ Pipelines de Producción:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(engine.pipelines) { pipe ->
                    val isSelected = selectedPipeline.id == pipe.id
                    Card(
                        modifier = Modifier
                            .width(200.dp)
                            .clickable { selectedPipeline = pipe },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(pipe.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            Text(pipe.targetPlatform, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("${pipe.defaultScenes} escenas · ${pipe.recommendedProvider}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = scriptInput,
                onValueChange = { scriptInput = it },
                label = { Text("Tema o Guión del Video") },
                placeholder = { Text("Ejemplo: Demostración de microservicios con Raft Consensus y tolerancia a fallos...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )
        }

        item {
            Button(
                onClick = {
                    if (scriptInput.isNotBlank()) {
                        isRendering = true
                        viewModel.triggerOpenMontagePipeline(
                            title = scriptInput.take(40),
                            pipelineId = selectedPipeline.id,
                            script = scriptInput
                        ) {
                            isRendering = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = scriptInput.isNotBlank() && !isRendering,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isRendering) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generando Tomas & Storyboard...")
                } else {
                    Icon(Icons.Default.Videocam, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Producir con Pipeline '${selectedPipeline.name.take(18)}...'")
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("🏆 Quality Gates & Scoring de Proveedores de Video:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    engine.providerScores.take(3).forEach { sc ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(sc.providerName, fontSize = 11.sp)
                            Text("Overall: ${sc.overallScore}/10 | Coherence: ${sc.temporalCoherence}/10", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        item {
            Text("Proyectos de Video Producidos (${projects.size})", fontWeight = FontWeight.Bold)
        }

        items(projects) { proj ->
            OpenMontageProjectCard(project = proj, onOpenInChat = {
                onSendToChat("/montaje-pipeline ${proj.pipelineType} ${proj.script}")
            })
        }
    }
}

@Composable
fun OpenMontageProjectCard(project: OpenMontageProjectEntity, onOpenInChat: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(project.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Surface(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(project.pipelineType.uppercase(), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(project.script, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(6.dp))
            Text("🎬 ${project.sceneCount} Escenas · Proveedor: ${project.primaryModelProvider} (${project.providerScore}/10)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onOpenInChat) {
                    Text("Ver Desglose de Tomas", fontSize = 12.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. LOCAL-NOTEBOOKLM TAB
// ─────────────────────────────────────────────────────────────
@Composable
fun LocalNotebookLmTabContent(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit
) {
    val podcasts by viewModel.notebookPodcasts.collectAsState()
    var topicInput by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf("podcast") }
    var isConverting by remember { mutableStateOf(false) }

    val formats = listOf(
        "podcast" to "🎙️ Podcast (2 Anfitriones)",
        "debate" to "⚔️ Debate Dialéctico",
        "entrevista" to "🎤 Entrevista a Experto",
        "resumen" to "⚡ Resumen Ejecutivo"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Podcasts, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Local-NotebookLM — PDF to Audio Engine", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Convierte PDFs y notas en conversaciones dramatizadas, debates e intervenciones de expertos con inflexiones acústicas [laughs], [sighs] y síntesis multi-hablante.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Text("Formato de Audio:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                formats.forEach { (fmt, label) ->
                    FilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = fmt },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = topicInput,
                onValueChange = { topicInput = it },
                label = { Text("Tema, Texto o Título de PDF a convertir") },
                placeholder = { Text("Ej: Arquitectura de Baja Latencia y Escalabilidad Horizontal...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )
        }

        item {
            Button(
                onClick = {
                    if (topicInput.isNotBlank()) {
                        isConverting = true
                        viewModel.triggerNotebookLmConvert(topicInput, selectedFormat) {
                            isConverting = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = topicInput.isNotBlank() && !isConverting,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isConverting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generando Diálogo & Síntesis...")
                } else {
                    Icon(Icons.Default.Headphones, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generar Episodio de Audio (${selectedFormat.uppercase()})")
                }
            }
        }

        item {
            Text("Episodios y Podcasts Generados (${podcasts.size})", fontWeight = FontWeight.Bold)
        }

        items(podcasts) { pod ->
            NotebookLmPodcastCard(podcast = pod, onOpenInChat = {
                onSendToChat("/podcast ${pod.sourceTitle} --formato ${pod.format}")
            })
        }
    }
}

@Composable
fun NotebookLmPodcastCard(podcast: NotebookLmPodcastEntity, onOpenInChat: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(podcast.sourceTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Surface(
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("${podcast.durationMinutes} min", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("🎙️ ${podcast.hostsDescription}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎧 Formato: ${podcast.format.uppercase()}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onOpenInChat) {
                    Text("Escuchar Diálogo", fontSize = 12.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. CREATIVE FLOW TAB (10 TOOLS)
// ─────────────────────────────────────────────────────────────
@Composable
fun CreativeFlowTabContent(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit
) {
    val engine = viewModel.creativeFlowEngine
    val projects by viewModel.creativeFlowItems.collectAsState()
    var selectedTool by remember { mutableStateOf(engine.tools.first()) }
    var toolInput by remember { mutableStateOf("") }
    var isExecuting by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Brush, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Creative Flow — Suite de 10 Herramientas Pro", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Video Gen, Image Inpaint, Type Overlays, Storyboard, Shaders GLSL, Mockup 3D, Grid Composer, 360 VR, Color LUTs y Sound Foley.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Text("Selecciona una de las 10 Herramientas:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(engine.tools) { tool ->
                    val isSelected = selectedTool.id == tool.id
                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { selectedTool = tool },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("#${tool.toolNumber} ${tool.name}", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                            Text(tool.category, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(tool.outputFormat, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Herramienta Activa: #${selectedTool.toolNumber} ${selectedTool.name}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(selectedTool.description, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Presets: ${selectedTool.presets.joinToString(", ")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            OutlinedTextField(
                value = toolInput,
                onValueChange = { toolInput = it },
                label = { Text("Parámetros o idea para ${selectedTool.name}") },
                placeholder = { Text("Ej: ${selectedTool.presets.first()} con resolución 4K...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            Button(
                onClick = {
                    isExecuting = true
                    viewModel.triggerCreativeFlowTool(selectedTool.toolNumber.toString(), toolInput) {
                        isExecuting = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !isExecuting,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isExecuting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Procesando con ${selectedTool.name}...")
                } else {
                    Icon(Icons.Default.Build, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ejecutar ${selectedTool.name}")
                }
            }
        }

        item {
            Text("Proyectos de Creative Flow (${projects.size})", fontWeight = FontWeight.Bold)
        }

        items(projects) { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(p.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(p.outputPreviewDescription, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 5. VIBEVOICE TAB (60 MIN RECOGNITION & REALTIME TTS)
// ─────────────────────────────────────────────────────────────
@Composable
fun VibeVoiceTabContent(
    viewModel: ImperialChatViewModel,
    onSendToChat: (String) -> Unit
) {
    val engine = viewModel.vibeVoiceEngine
    val sessions by viewModel.vibeVoiceSessions.collectAsState()
    var selectedVoice by remember { mutableStateOf(engine.voices.first()) }
    var ttsTextInput by remember { mutableStateOf("") }
    var emotionInput by remember { mutableStateOf("Conversacional Natural") }
    var speedSlider by remember { mutableFloatStateOf(1.0f) }
    var isSynthesizing by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VoiceChat, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("VibeVoice — Audio 60 Min & Realtime Neural TTS", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Reconocimiento continuo de voz (hasta 60 min) con diarización de hablantes y marcas de tiempo, junto a un motor TTS en tiempo real con latencia sub-50ms y 12 voces.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Text("12 Voces Neuronales de Estudio:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(engine.voices) { voice ->
                    val isSelected = selectedVoice.id == voice.id
                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { selectedVoice = voice },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(voice.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${voice.language} (${voice.accent})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(voice.tone, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = ttsTextInput,
                onValueChange = { ttsTextInput = it },
                label = { Text("Texto para síntesis en tiempo real") },
                placeholder = { Text("Escribe cualquier texto para reproducir con la voz de ${selectedVoice.name}...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 2
            )
        }

        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Velocidad de Voz: ${"%.1f".format(speedSlider)}x", fontSize = 12.sp)
                    Text("Latencia de Síntesis: ~45ms", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = speedSlider,
                    onValueChange = { speedSlider = it },
                    valueRange = 0.5f..2.0f,
                    steps = 5
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (ttsTextInput.isNotBlank()) {
                            isSynthesizing = true
                            viewModel.triggerVibeVoiceTts(
                                text = ttsTextInput,
                                voice = selectedVoice.name,
                                emotion = emotionInput,
                                speed = speedSlider.toDouble()
                            ) {
                                isSynthesizing = false
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    enabled = ttsTextInput.isNotBlank() && !isSynthesizing,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hablar Ahora")
                }

                OutlinedButton(
                    onClick = {
                        viewModel.triggerVibeVoiceTranscription("Grabación de Conferencia Larga")
                    },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Transcribir 60m")
                }
            }
        }

        item {
            Text("Sesiones de Voz & Transcripción (${sessions.size})", fontWeight = FontWeight.Bold)
        }

        items(sessions) { s ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(s.sessionType, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(s.transcriptText, fontSize = 11.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("🗣️ ${s.voiceName} · ${s.emotion}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
