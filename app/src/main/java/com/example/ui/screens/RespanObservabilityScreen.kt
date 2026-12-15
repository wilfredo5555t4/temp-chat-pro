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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.local.RespanEvalEntity
import com.example.data.local.RespanLocalSavingsEntity
import com.example.data.local.RespanPromptVersionEntity
import com.example.data.local.RespanTraceEntity
import com.example.ui.ImperialChatViewModel
import java.text.SimpleDateFormat
import java.util.*

// Strict No-Purple Color Palette
private val EmeraldGreen = Color(0xFF10B981)
private val ImperialGold = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val CrimsonRed = Color(0xFFEF4444)
private val DarkSlate = Color(0xFF0F172A)
private val CardBackground = Color(0xFF1E293B)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RespanObservabilityScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val traces by viewModel.respanTraces.collectAsState()
    val evals by viewModel.respanEvals.collectAsState()
    val prompts by viewModel.respanPrompts.collectAsState()
    val savings by viewModel.respanLocalSavings.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf(
        "Telemetría (44 Motores)",
        "Evaluación & Benchmarks",
        "Prompt Management",
        "Ahorro & Local Transition"
    )

    var showOptimizeDialog by remember { mutableStateOf(false) }
    var newPromptName by remember { mutableStateOf("") }
    var newPromptCategory by remember { mutableStateOf("REASONING") }
    var newPromptContent by remember { mutableStateOf("") }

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
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "Respan Observability",
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Respan Observabilidad",
                                fontWeight = FontWeight.Bold,
                                color = LightText,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "44 Motores Traced • OpenLLMetry • Zero-Purple",
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("respan_back_btn")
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
                        onClick = {
                            // Simular llamada de prueba y trace en vivo
                            viewModel.recordRespanTrace(
                                engineId = "motor_44_ox_alpha",
                                engineName = "Ox Alpha (1M Free On-Device)",
                                isLocal = true,
                                promptTokens = (800..2500).random(),
                                completionTokens = (300..900).random(),
                                latencyMs = (150L..280L).random(),
                                costUsd = 0.0,
                                taskType = "LIVE_BENCHMARK"
                            )
                        },
                        modifier = Modifier.testTag("respan_trigger_trace_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Disparar Trace",
                            tint = ImperialGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlate
                )
            )
        },
        floatingActionButton = {
            if (selectedTab == 2) {
                ExtendedFloatingActionButton(
                    onClick = { showOptimizeDialog = true },
                    containerColor = EmeraldGreen,
                    contentColor = DarkSlate,
                    icon = { Icon(Icons.Default.AutoFixHigh, contentDescription = null) },
                    text = { Text("Optimizar Prompt", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("respan_optimize_prompt_fab")
                )
            }
        },
        containerColor = DarkSlate
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Metrics Banner
            RespanTopMetricsBar(traces = traces, savings = savings)

            // Scrollable Tab Selector
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkSlate,
                contentColor = LightText,
                edgePadding = 16.dp,
                divider = {}
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier.testTag("respan_tab_$index"),
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index) CyberCyan else MutedText,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Content Tab
            when (selectedTab) {
                0 -> TracesTelemetryTab(traces = traces)
                1 -> EvalsBenchmarksTab(evals = evals)
                2 -> PromptManagementTab(prompts = prompts)
                3 -> LocalSavingsTab(savings = savings)
            }
        }
    }

    if (showOptimizeDialog) {
        AlertDialog(
            onDismissRequest = { showOptimizeDialog = false },
            title = {
                Text(
                    "Optimizar y Versionar Prompt (Respan)",
                    fontWeight = FontWeight.Bold,
                    color = LightText
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = newPromptName,
                        onValueChange = { newPromptName = it },
                        label = { Text("Nombre del Prompt") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = MutedText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("respan_input_prompt_name")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPromptCategory,
                        onValueChange = { newPromptCategory = it },
                        label = { Text("Categoría (REASONING, SDLC, TRADING)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = MutedText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPromptContent,
                        onValueChange = { newPromptContent = it },
                        label = { Text("Contenido del Prompt") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText,
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = MutedText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("respan_input_prompt_content")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPromptName.isNotBlank() && newPromptContent.isNotBlank()) {
                            viewModel.optimizeAndSaveRespanPrompt(
                                newPromptName,
                                newPromptCategory,
                                newPromptContent
                            )
                            showOptimizeDialog = false
                            newPromptName = ""
                            newPromptContent = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.testTag("respan_confirm_optimize_btn")
                ) {
                    Text("Optimizar", color = DarkSlate, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOptimizeDialog = false }) {
                    Text("Cancelar", color = MutedText)
                }
            },
            containerColor = CardBackground
        )
    }
}

@Composable
private fun RespanTopMetricsBar(
    traces: List<RespanTraceEntity>,
    savings: List<RespanLocalSavingsEntity>
) {
    val totalCalls = traces.size
    val avgLatency = if (totalCalls > 0) traces.map { it.latencyMs }.average().toLong() else 0L
    val totalCost = traces.sumOf { it.costUsd }
    val totalSaved = savings.sumOf { it.savedUsd }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricItem(title = "Traces", value = "$totalCalls spans", color = CyberCyan)
            MetricItem(title = "Latencia P50", value = "${avgLatency}ms", color = ImperialGold)
            MetricItem(title = "Gasto Cloud", value = "$${"%.3f".format(totalCost)}", color = SapphireBlue)
            MetricItem(title = "Ahorro Local", value = "$${"%.2f".format(totalSaved)}", color = EmeraldGreen)
        }
    }
}

@Composable
private fun MetricItem(title: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, fontSize = 11.sp, color = MutedText)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun TracesTelemetryTab(traces: List<RespanTraceEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Telemetría OpenLLMetry en Tiempo Real (44 Motores)",
                color = LightText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        items(traces, key = { it.traceId }) { trace ->
            TraceCard(trace = trace)
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun TraceCard(trace: RespanTraceEntity) {
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val timeStr = dateFormat.format(Date(trace.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("respan_trace_card_${trace.traceId}"),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (trace.isSuccess) EmeraldGreen else CrimsonRed)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = trace.engineName,
                        fontWeight = FontWeight.Bold,
                        color = LightText,
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = timeStr,
                    fontSize = 11.sp,
                    color = MutedText
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgeChip(
                    text = if (trace.isLocal) "💻 LOCAL ($0.00)" else "☁️ CLOUD API",
                    color = if (trace.isLocal) EmeraldGreen else SapphireBlue
                )
                BadgeChip(
                    text = trace.taskType,
                    color = CyberCyan
                )
                BadgeChip(
                    text = "Span: ${trace.spanId}",
                    color = ImperialGold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "⏱️ ${trace.latencyMs}ms",
                    fontSize = 12.sp,
                    color = ImperialGold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "🪙 ${trace.totalTokens} Tok (P:${trace.promptTokens}/C:${trace.completionTokens})",
                    fontSize = 12.sp,
                    color = LightText,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "💵 $${"%.5f".format(trace.costUsd)}",
                    fontSize = 12.sp,
                    color = if (trace.costUsd == 0.0) EmeraldGreen else SapphireBlue,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun EvalsBenchmarksTab(evals: List<RespanEvalEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Evaluación Algorítmica y Benchmark Ranking",
                color = LightText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        items(evals, key = { it.evalId }) { eval ->
            EvalCard(eval = eval)
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun EvalCard(eval: RespanEvalEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("respan_eval_card_${eval.evalId}"),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ImperialGold.copy(alpha = 0.2f))
                            .border(1.dp, ImperialGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${eval.overallRank}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = eval.engineName,
                            fontWeight = FontWeight.Bold,
                            color = LightText,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Tarea: ${eval.taskType}",
                            fontSize = 11.sp,
                            color = CyberCyan
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(EmeraldGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${eval.qualityScore}/100",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Score bars
            ScoreRow(label = "Facticidad", score = eval.factualityScore, color = CyberCyan)
            ScoreRow(label = "Coherencia", score = eval.coherenceScore, color = SapphireBlue)
            ScoreRow(label = "Velocidad", score = eval.latencyScore, color = ImperialGold)
            ScoreRow(label = "Eficiencia Costo", score = eval.costEfficiencyScore, color = EmeraldGreen)

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "💡 ${eval.recommendationSummary}",
                fontSize = 12.sp,
                color = MutedText,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ScoreRow(label: String, score: Double, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 11.sp, color = MutedText, modifier = Modifier.width(90.dp))
        LinearProgressIndicator(
            progress = { (score / 100.0).toFloat() },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = DarkSlate
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${score.toInt()}%",
            fontSize = 11.sp,
            color = LightText,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun PromptManagementTab(prompts: List<RespanPromptVersionEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Catálogo de Prompts Versionados & A/B Testing",
                color = LightText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        items(prompts, key = { it.promptId }) { prompt ->
            PromptCard(prompt = prompt)
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun PromptCard(prompt: RespanPromptVersionEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("respan_prompt_card_${prompt.promptId}"),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = prompt.name,
                        fontWeight = FontWeight.Bold,
                        color = LightText,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Categoría: ${prompt.category} • ${prompt.version}",
                        fontSize = 11.sp,
                        color = CyberCyan
                    )
                }

                if (prompt.isAbTestingActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ImperialGold.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "A/B: Grupo ${prompt.abVariantGroup}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkSlate)
                    .padding(10.dp)
            ) {
                Text(
                    text = "\"${prompt.content}\"",
                    fontSize = 12.sp,
                    color = LightText,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🪙 Tokens: ${prompt.tokenCount}",
                    fontSize = 11.sp,
                    color = MutedText
                )
                Text(
                    text = "🎯 Calidad: ${prompt.avgQualityScore}%",
                    fontSize = 11.sp,
                    color = EmeraldGreen
                )
                Text(
                    text = "🧪 Runs: ${prompt.testRunsCount}",
                    fontSize = 11.sp,
                    color = SapphireBlue
                )
            }
        }
    }
}

@Composable
private fun LocalSavingsTab(savings: List<RespanLocalSavingsEntity>) {
    val totalSaved = savings.sumOf { it.savedUsd }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmeraldGreen.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Savings,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Ahorro Total Acumulado",
                            fontSize = 12.sp,
                            color = LightText
                        )
                        Text(
                            text = "$${"%.2f".format(totalSaved)} USD",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                        Text(
                            text = "Migraciones automáticas a Ollama & Ox Alpha",
                            fontSize = 11.sp,
                            color = MutedText
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Desglose de Ahorro & Recomendaciones de Transición",
                color = LightText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(savings, key = { it.id }) { s ->
            SavingsCard(savings = s)
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun SavingsCard(savings: RespanLocalSavingsEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("respan_savings_card_${savings.id}"),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${savings.cloudEngine} ➡️ ${savings.localAlternative}",
                    fontWeight = FontWeight.Bold,
                    color = LightText,
                    fontSize = 13.sp
                )
                Text(
                    text = "+$${"%.2f".format(savings.savedUsd)}",
                    fontWeight = FontWeight.Bold,
                    color = EmeraldGreen,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Llamadas: ${savings.callsCount}",
                    fontSize = 11.sp,
                    color = MutedText
                )
                Text(
                    text = "Latencia: ${savings.latencyDeltaMs}ms",
                    fontSize = 11.sp,
                    color = ImperialGold
                )
                Text(
                    text = "Calidad: +${savings.qualityDeltaPct}%",
                    fontSize = 11.sp,
                    color = CyberCyan
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "✅ ${savings.recommendationText}",
                fontSize = 12.sp,
                color = LightText,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun BadgeChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
