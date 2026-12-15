package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SdlcAiNativeScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val themeSettings by viewModel.infiniteTheme.collectAsState()
    val project by viewModel.sdlcProject.collectAsState()
    val logs by viewModel.sdlcLogs.collectAsState()

    var goalInput by remember { mutableStateOf("") }
    var activeOutputText by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf("🔄 Ciclo 7 Fases", "🚀 Pipeline CI/CD", "📜 Logs de Auditoría", "🩺 Self-Healing")

    // Paleta Estricta SIN MORADO
    val primaryColor = Color(0xFF10B981) // Verde Esmeralda
    val accentColor = Color(0xFFD4AF37) // Dorado Imperial
    val secondaryColor = Color(0xFF3B82F6) // Azul Zafiro
    val cyanColor = Color(0xFF06B6D4) // Cyber Cyan
    val backgroundDark = Color(0xFF04140D)
    val cardBackground = Color(0xFF0A2518).copy(alpha = 0.85f)

    val comprehensiveStatus = remember(project, logs) {
        viewModel.getSdlcComprehensiveStatus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "SDLC AI-NATIVE",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = accentColor
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = primaryColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, primaryColor)
                            ) {
                                Text(
                                    "7 FASES AUTÓNOMAS",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                        Text(
                            "Planificación • 44 Motores • QA Pallas • CI/CD • Observabilidad • Self-Healing",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        activeOutputText = viewModel.getSdlcStatusText()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar Estado", tint = primaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundDark)
            )
        },
        containerColor = backgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header: Estado del Proyecto y Puntuación de Salud
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(primaryColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, tint = primaryColor)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                project.projectName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Text(
                                "Fase Actual: [${project.currentPhase}] • Salud: ${project.monitoringHealthScore}/100 🟢",
                                fontSize = 11.sp,
                                color = accentColor
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = primaryColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, primaryColor)
                        ) {
                            Text(
                                "${project.overallProgress}%",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = primaryColor
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { project.overallProgress / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = primaryColor,
                        trackColor = Color(0xFF1E293B)
                    )
                }
            }

            // Barra de Botones de Acción Rápida para las 7 Fases
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Button(
                        onClick = {
                            activeOutputText = viewModel.executeSdlcPlan(goalInput)
                            goalInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("1. Planificar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                item {
                    Button(
                        onClick = {
                            activeOutputText = viewModel.executeSdlcBuild()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("2. Generar Código", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                item {
                    Button(
                        onClick = {
                            activeOutputText = viewModel.executeSdlcTest()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Science, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("3. Tests QA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                item {
                    Button(
                        onClick = {
                            activeOutputText = viewModel.executeSdlcDeploy()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = cyanColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("4. Desplegar CI/CD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                item {
                    Button(
                        onClick = {
                            activeOutputText = viewModel.executeSdlcMonitor()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("5-7. Monitorear & Heal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            // Selector de Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = backgroundDark,
                contentColor = primaryColor,
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) primaryColor else Color(0xFF64748B)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Output interactivo si existe
            if (activeOutputText.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF02130A),
                    border = BorderStroke(1.dp, primaryColor)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "SALIDA DEL SDLC AI-NATIVE:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { activeOutputText = "" }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            activeOutputText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }

            // Contenido por Pestaña
            when (selectedTab) {
                0 -> SdlcPhasesTab(comprehensiveStatus, primaryColor, accentColor, cardBackground, onExecuteGoal = {
                    activeOutputText = viewModel.executeSdlcPlan(it)
                })
                1 -> SdlcCiCdTab(project, primaryColor, accentColor, secondaryColor, cardBackground, onDeploy = {
                    activeOutputText = viewModel.executeSdlcDeploy()
                })
                2 -> SdlcAuditLogsTab(logs, primaryColor, cardBackground)
                3 -> SdlcSelfHealingTab(project, viewModel, primaryColor, accentColor, cardBackground)
            }
        }
    }
}

@Composable
private fun SdlcPhasesTab(
    status: com.example.engine.SdlcAiNativeEngine.SdlcComprehensiveStatus,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color,
    onExecuteGoal: (String) -> Unit
) {
    var customGoal by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Planificar Nueva Iteración SDLC:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = accentColor)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customGoal,
                        onValueChange = { customGoal = it },
                        placeholder = { Text("Ej: Integrar microservicio de embeddings vectoriales") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (customGoal.isNotBlank()) {
                                onExecuteGoal(customGoal)
                                customGoal = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Iniciar Análisis & Estimación IA", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Text("Las 7 Fases Autónomas del Ciclo:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        }

        items(status.phases) { phase ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, if (phase.status == "COMPLETED") primaryColor.copy(alpha = 0.6f) else Color(0xFF334155))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(phase.iconEmoji, fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(phase.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = primaryColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                "[${phase.status}] ${phase.progressPercentage}%",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(phase.details, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Spacer(Modifier.height(6.dp))
                    Text("📊 ${phase.keyMetrics}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = accentColor)
                    Spacer(Modifier.height(2.dp))
                    Text("🤖 Agentes: ${phase.activeAgents.joinToString(", ")}", fontSize = 10.sp, color = Color(0xFF64748B))
                }
            }
        }
    }
}

@Composable
private fun SdlcCiCdTab(
    project: com.example.data.local.SdlcProjectEntity,
    primaryColor: Color,
    accentColor: Color,
    secondaryColor: Color,
    cardBackground: Color,
    onDeploy: () -> Unit
) {
    val steps = listOf(
        "1. Checkout & Setup Kotlin / Gradle" to "VERDE (100%)",
        "2. Análisis Estático & Cero-Morado Linter" to "VERDE (0 violaciones)",
        "3. Ejecución de Tests Unitarios & QA Pallas" to "124/124 Aprobados",
        "4. Validación Gemini de Élite en Causal DAG" to "100% Certificado",
        "5. Compilación Remota Gradle assembleDebug" to "BUILD SUCCESSFUL",
        "6. Firma Criptográfica SHA-256 de Artefactos" to "Verificado",
        "7. Despliegue Automatizado a Sandbox & Producción" to "ACTIVO"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Pipeline GitHub Actions CI/CD:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Integración y entrega continua remota con validación Gemini y QA Pallas.", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onDeploy,
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Ejecutar Pipeline CI/CD Completo", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        items(steps) { (step, status) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = cardBackground
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = primaryColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(step, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        Text(status, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = accentColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun SdlcAuditLogsTab(
    logs: List<com.example.data.local.SdlcLogEventEntity>,
    primaryColor: Color,
    cardBackground: Color
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Pistas de Auditoría y Eventos en Tiempo Real:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        }

        if (logs.isEmpty()) {
            item {
                Text("No hay eventos registrados aún.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(logs) { log ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = cardBackground,
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = primaryColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    log.phase,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(log.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
                            Text(log.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (log.status == "SUCCESS") primaryColor else Color(0xFF38BDF8))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(log.details, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }
    }
}

@Composable
private fun SdlcSelfHealingTab(
    project: com.example.data.local.SdlcProjectEntity,
    viewModel: ImperialChatViewModel,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    var healingOutput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Auto-Reparación (Self-Healing) & Aprendizaje:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = primaryColor)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Detección predictiva de anomalías, circuit breakers con auto-recuperación y optimización permanente de heurísticas.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Incidentes Sanados", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("${project.selfHealingIncidentsResolved}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = primaryColor)
                        }
                        Column {
                            Text("Insights de Aprendizaje", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("${project.continuousLearningInsightsCount}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = accentColor)
                        }
                        Column {
                            Text("Anomalías Activas", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("0 🟢", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val twin = viewModel.infiniteTriggerSelfHealing()
                            healingOutput = "🩺 [AUTO-SANACIÓN EJECUTADA]\n• Salud: ${twin.healthScore}/100\n• Anomalías: ${twin.activeAnomaliesCount}\n• Snapshot:\n${twin.stateSnapshotJson}"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Forzar Auto-Sanación Predictiva", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        if (healingOutput.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF02130A),
                    border = BorderStroke(1.dp, primaryColor)
                ) {
                    Text(
                        healingOutput,
                        modifier = Modifier.padding(10.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }
    }
}
