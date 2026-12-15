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
import com.example.data.local.DocEtlDocumentEntity
import com.example.data.local.DocEtlExecutionMetricEntity
import com.example.data.local.DocEtlOptimizationEntity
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
fun DocEtlScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val pipeline by viewModel.docEtlPipeline.collectAsState()
    val documents by viewModel.docEtlDocuments.collectAsState()
    val optimizations by viewModel.docEtlOptimizations.collectAsState()
    val metrics by viewModel.docEtlMetrics.collectAsState()
    val yamlConfig by viewModel.docEtlYamlConfig.collectAsState()
    val isProcessing by viewModel.docEtlIsProcessing.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("YAML PIPELINE", "OPERACIONES", "OPTIMIZACIÓN", "RESULTADOS", "PYTHON API")

    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var showDialogInfo by remember { mutableStateOf<Pair<String, String>?>(null) }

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
                                imageVector = Icons.Default.AccountTree,
                                contentDescription = "DocETL",
                                tint = CyberCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DocETL — LLM Data Engine",
                                fontWeight = FontWeight.Bold,
                                color = LightText,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Declarativo • Orquestación Paralela • 44 Motores",
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("docetl_back_btn")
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
                            val res = viewModel.optimizeDocEtlPipeline()
                            bannerMessage = "⚡ Optimización automática aplicada con éxito: Ahorro ${pipeline.savingsPct}%"
                        },
                        modifier = Modifier.testTag("docetl_top_optimize_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoFixHigh,
                            contentDescription = "Optimizar Pipeline",
                            tint = ImperialGold
                        )
                    }
                    IconButton(
                        onClick = {
                            val res = viewModel.runDocEtlPipeline()
                            bannerMessage = "🚀 Pipeline ejecutado: 120 docs procesados en paralelo."
                        },
                        modifier = Modifier.testTag("docetl_top_run_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Ejecutar Pipeline",
                            tint = EmeraldGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlate)
            )
        },
        containerColor = DarkSlate
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Pipeline Summary Card (Status, Docs, Cost, Savings)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("docetl_status_card"),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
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
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (pipeline.status == "COMPLETED" || pipeline.status == "OPTIMIZED") EmeraldGreen else ImperialGold)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pipeline: ${pipeline.status}",
                                fontWeight = FontWeight.Bold,
                                color = LightText,
                                fontSize = 13.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldGreen.copy(alpha = 0.2f))
                                .border(1.dp, EmeraldGreen, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "📉 Ahorro: ${pipeline.savingsPct}%",
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge("Documentos", "${pipeline.processedDocs} / ${pipeline.totalDocs}", CyberCyan)
                        StatBadge("Costo Real", "$${"%.2f".format(pipeline.optimizedCostUsd)}", EmeraldGreen)
                        StatBadge("Costo Base", "$${"%.2f".format(pipeline.originalCostUsd)}", CrimsonRed)
                        StatBadge("Motores", "44 Activos", ImperialGold)
                    }
                }
            }

            // Banner Message
            bannerMessage?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreen)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = msg, color = LightText, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { bannerMessage = null }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MutedText, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Navigation Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkSlate,
                contentColor = LightText,
                edgePadding = 14.dp,
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) CyberCyan else MutedText
                            )
                        },
                        modifier = Modifier.testTag("docetl_tab_$index")
                    )
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                when (selectedTab) {
                    0 -> YamlPipelineTab(
                        yaml = yamlConfig,
                        onExecute = {
                            val res = viewModel.runDocEtlPipeline(it)
                            bannerMessage = "🚀 Pipeline YAML ejecutado correctamente."
                        },
                        onOptimize = {
                            val res = viewModel.optimizeDocEtlPipeline()
                            bannerMessage = "⚡ Pipeline optimizado: Reducción en tokens y model switching aplicados."
                        }
                    )
                    1 -> DeclarativeOperationsTab(
                        onExecuteMap = { prompt ->
                            val res = viewModel.executeDocEtlMap(prompt)
                            showDialogInfo = "Operación Map Completada" to res
                        },
                        onExecuteReduce = { cat ->
                            val res = viewModel.executeDocEtlReduce(cat)
                            showDialogInfo = "Operación Reduce Completada" to res
                        },
                        onExecuteFilter = { cond ->
                            val res = viewModel.executeDocEtlFilter(cond)
                            showDialogInfo = "Operación Filter Ejecutada" to res
                        },
                        onExecuteResolve = {
                            val res = viewModel.executeDocEtlResolve()
                            showDialogInfo = "Resolución de Entidades" to res
                        },
                        onExecuteSplit = {
                            val res = viewModel.executeDocEtlSplit(450)
                            showDialogInfo = "División de Documentos (Split)" to res
                        },
                        onExecuteGather = {
                            val res = viewModel.executeDocEtlGather()
                            showDialogInfo = "Recolección (Gather)" to res
                        }
                    )
                    2 -> OptimizationsTab(optimizations = optimizations)
                    3 -> ResultsDatasetTab(documents = documents)
                    4 -> PythonApiAndMetricsTab(
                        metrics = metrics,
                        pythonCode = viewModel.getDocEtlPythonScript()
                    )
                }
            }
        }
    }

    // Detail Dialog
    showDialogInfo?.let { (title, content) ->
        AlertDialog(
            onDismissRequest = { showDialogInfo = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(title, fontWeight = FontWeight.Bold, color = LightText, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlate)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = content,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = LightText
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDialogInfo = null },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.testTag("docetl_dialog_close_btn")
                ) {
                    Text("Cerrar", color = DarkSlate, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CardBackground
        )
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 0: YAML DECLARATIVO
// ─────────────────────────────────────────────────────────────

@Composable
private fun YamlPipelineTab(
    yaml: String,
    onExecute: (String) -> Unit,
    onOptimize: () -> Unit
) {
    var editableYaml by remember { mutableStateOf(yaml) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📄 Configuración YAML Declarativa:", fontWeight = FontWeight.Bold, color = LightText, fontSize = 13.sp)
            Row {
                Button(
                    onClick = onOptimize,
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("docetl_tab_optimize_btn")
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = DarkSlate, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Optimizar", color = DarkSlate, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = { onExecute(editableYaml) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("docetl_tab_run_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = DarkSlate, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ejecutar", color = DarkSlate, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 460.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .background(CodeEditorBg)
        ) {
            OutlinedTextField(
                value = editableYaml,
                onValueChange = { editableYaml = it },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("docetl_yaml_input"),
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
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text("💡 Ventajas del Pipeline Declarativo:", fontWeight = FontWeight.Bold, color = CyberCyan, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("• Sin código Python necesario para definir transformaciones complejas.", color = MutedText, fontSize = 11.sp)
                Text("• Reproducible en cualquier entorno o clúster distribuido.", color = MutedText, fontSize = 11.sp)
                Text("• Optimizador automático reescribe operaciones para reducir costo en 80%+.", color = MutedText, fontSize = 11.sp)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 1: OPERACIONES DECLARATIVAS
// ─────────────────────────────────────────────────────────────

@Composable
private fun DeclarativeOperationsTab(
    onExecuteMap: (String) -> Unit,
    onExecuteReduce: (String) -> Unit,
    onExecuteFilter: (String) -> Unit,
    onExecuteResolve: () -> Unit,
    onExecuteSplit: () -> Unit,
    onExecuteGather: () -> Unit
) {
    var mapPrompt by remember { mutableStateOf("Extrae métricas financieras, riesgos y entidades clave") }
    var reduceCategory by remember { mutableStateOf("Finanzas") }
    var filterCondition by remember { mutableStateOf("confidence > 0.8") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. MAP
        item {
            OperationCard(
                title = "1. Map (Procesar Cada Documento)",
                desc = "Ejecuta una transformación basada en prompt de LLM sobre cada documento del dataset en paralelo.",
                accentColor = CyberCyan,
                buttonText = "Ejecutar Map",
                onExecute = { onExecuteMap(mapPrompt) }
            ) {
                OutlinedTextField(
                    value = mapPrompt,
                    onValueChange = { mapPrompt = it },
                    label = { Text("Prompt de Extracción Map", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = LightText,
                        unfocusedTextColor = LightText,
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = MutedText.copy(alpha = 0.4f),
                        focusedContainerColor = DarkSlate,
                        unfocusedContainerColor = DarkSlate
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                )
            }
        }

        // 2. REDUCE
        item {
            OperationCard(
                title = "2. Reduce (Resumir por Categoría)",
                desc = "Agrupa documentos por clave o clúster semántico y genera una síntesis consolidada condensada.",
                accentColor = ImperialGold,
                buttonText = "Ejecutar Reduce",
                onExecute = { onExecuteReduce(reduceCategory) }
            ) {
                OutlinedTextField(
                    value = reduceCategory,
                    onValueChange = { reduceCategory = it },
                    label = { Text("Categoría Objetivo (ej. Finanzas, Legal, TODAS)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = LightText,
                        unfocusedTextColor = LightText,
                        focusedBorderColor = ImperialGold,
                        unfocusedBorderColor = MutedText.copy(alpha = 0.4f),
                        focusedContainerColor = DarkSlate,
                        unfocusedContainerColor = DarkSlate
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                )
            }
        }

        // 3. FILTER
        item {
            OperationCard(
                title = "3. Filter (Filtrar por Condición)",
                desc = "Evalúa predicados semánticos o lógicos. Auto-reemplazable por código nativo cuando es numérico o regex.",
                accentColor = EmeraldGreen,
                buttonText = "Ejecutar Filter",
                onExecute = { onExecuteFilter(filterCondition) }
            ) {
                OutlinedTextField(
                    value = filterCondition,
                    onValueChange = { filterCondition = it },
                    label = { Text("Condición de Filtro (ej. confidence > 0.8)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = LightText,
                        unfocusedTextColor = LightText,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = MutedText.copy(alpha = 0.4f),
                        focusedContainerColor = DarkSlate,
                        unfocusedContainerColor = DarkSlate
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp)
                )
            }
        }

        // 4. RESOLVE
        item {
            OperationCard(
                title = "4. Resolve (Resolver Entidades)",
                desc = "Deduplica y unifica entidades con nombres variantes hacia identificadores canónicos únicos.",
                accentColor = SapphireBlue,
                buttonText = "Ejecutar Resolve",
                onExecute = onExecuteResolve
            ) {
                Text(
                    text = "Detecta y canonicaliza tickers, organizaciones, jurisdicciones y códigos clínicos.",
                    fontSize = 11.sp,
                    color = MutedText
                )
            }
        }

        // 5. SPLIT
        item {
            OperationCard(
                title = "5. Split (Dividir Documentos)",
                desc = "Fragmenta documentos extensos en chunks semánticos con solapamiento sin pérdida de contexto.",
                accentColor = ImperialGold,
                buttonText = "Ejecutar Split",
                onExecute = onExecuteSplit
            ) {
                Text(
                    text = "Chunks: 450 tokens • Overlap: 50 tokens • Ventana deslizante",
                    fontSize = 11.sp,
                    color = MutedText
                )
            }
        }

        // 6. GATHER
        item {
            OperationCard(
                title = "6. Gather (Recolectar Datos)",
                desc = "Fusiona todos los resultados intermedios en un DataFrame estructurado y verificado.",
                accentColor = CyberCyan,
                buttonText = "Ejecutar Gather",
                onExecute = onExecuteGather
            ) {
                Text(
                    text = "Salida lista para Parquet, SQLite Room y exportación en JSON.",
                    fontSize = 11.sp,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun OperationCard(
    title: String,
    desc: String,
    accentColor: Color,
    buttonText: String,
    onExecute: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Bold, color = accentColor, fontSize = 13.sp)
                Button(
                    onClick = onExecute,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(buttonText, color = DarkSlate, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(desc, color = MutedText, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 2: OPTIMIZACIÓN AUTOMÁTICA
// ─────────────────────────────────────────────────────────────

@Composable
private fun OptimizationsTab(optimizations: List<DocEtlOptimizationEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmeraldGreen.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Savings, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Optimizador Automático Activo", fontWeight = FontWeight.Bold, color = LightText, fontSize = 13.sp)
                        Text("Reescritura de prompts + Model Switching + Code Replacement automáticos.", color = MutedText, fontSize = 11.sp)
                    }
                }
            }
        }

        items(optimizations, key = { it.id }) { opt ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt.targetOperation,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            fontSize = 12.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(EmeraldGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "-${opt.costReductionPct}% costo",
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Antes (Sin Optimizar):", fontSize = 10.sp, color = CrimsonRed, fontWeight = FontWeight.Bold)
                            Text(opt.beforeSpec, fontSize = 11.sp, color = MutedText)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Después (DocETL):", fontSize = 10.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                            Text(opt.afterSpec, fontSize = 11.sp, color = LightText)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 3: RESULTADOS & DATASET
// ─────────────────────────────────────────────────────────────

@Composable
private fun ResultsDatasetTab(documents: List<DocEtlDocumentEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "📊 Dataset de Documentos Procesados (${documents.size}):",
                fontWeight = FontWeight.Bold,
                color = LightText,
                fontSize = 13.sp
            )
        }

        items(documents, key = { it.id }) { doc ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("docetl_doc_${doc.id}"),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(doc.docTitle, fontWeight = FontWeight.Bold, color = LightText, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (doc.isFiltered) CrimsonRed.copy(alpha = 0.2f) else EmeraldGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (doc.isFiltered) "Filtrado" else doc.category,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (doc.isFiltered) CrimsonRed else EmeraldGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Datos Mapeados: ${doc.mappedData}",
                        fontSize = 10.sp,
                        color = CyberCyan,
                        fontFamily = FontFamily.Monospace
                    )

                    if (doc.resolvedEntities.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "🔗 ${doc.resolvedEntities}",
                            fontSize = 10.sp,
                            color = ImperialGold
                        )
                    }

                    if (doc.reducedSummary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "📝 Síntesis: ${doc.reducedSummary}",
                            fontSize = 10.sp,
                            color = MutedText
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Motor: ${doc.assignedEngine}", fontSize = 9.sp, color = MutedText)
                        Text("Latencia: ${doc.processingTimeMs}ms", fontSize = 9.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 4: MÉTRICAS & PYTHON API
// ─────────────────────────────────────────────────────────────

@Composable
private fun PythonApiAndMetricsTab(
    metrics: List<DocEtlExecutionMetricEntity>,
    pythonCode: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("⚡ Métricas de Rendimiento en Vivo:", fontWeight = FontWeight.Bold, color = ImperialGold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))

        metrics.take(4).forEach { m ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[${m.operationType}] ${m.docsProcessed} docs",
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${"%.1f".format(m.throughputDocsPerSec)} docs/seg",
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "${m.durationMs}ms",
                        color = MutedText,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("🐍 Python API Script (Producción & Notebooks):", fontWeight = FontWeight.Bold, color = LightText, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CodeEditorBg)
                .border(1.dp, SapphireBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = pythonCode,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = LightText,
                lineHeight = 15.sp
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────
// COMPONENTES AUXILIARES
// ─────────────────────────────────────────────────────────────

@Composable
private fun StatBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.Bold, color = color, fontSize = 13.sp)
        Text(text = label, color = MutedText, fontSize = 9.sp)
    }
}
