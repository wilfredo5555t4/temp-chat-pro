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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImperialInfiniteSystemScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val themeSettings by viewModel.infiniteTheme.collectAsState()
    val digitalTwin by viewModel.infiniteDigitalTwin.collectAsState()
    val folders by viewModel.infiniteFolders.collectAsState()
    val memoryNodes by viewModel.infiniteMemoryNodes.collectAsState()
    val missions by viewModel.infiniteMissions.collectAsState()
    val swarmDebates by viewModel.infiniteSwarmDebates.collectAsState()
    val inventedMethods by viewModel.infiniteInventedMethods.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "🧠 Pensamiento & Métodos",
        "⚡ Transformer LLaMA 3",
        "🎯 Misiones P144",
        "🐝 Swarm 12x P148",
        "📂 Memoria & RAPTOR",
        "🛡️ Digital Twin P150",
        "🎨 12 Temas (Sin Morado)"
    )

    // Paleta dinámica sin morado
    val primaryColor = Color(android.graphics.Color.parseColor(themeSettings.primaryColorHex))
    val accentColor = Color(android.graphics.Color.parseColor(themeSettings.accentColorHex))
    val secondaryColor = Color(android.graphics.Color.parseColor(themeSettings.secondaryColorHex))
    val backgroundDark = Color(0xFF04140D)
    val cardBackground = Color(0xFF0A2518).copy(alpha = 0.85f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "SISTEMA INFINITO (P1→P∞)",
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
                                    "44 MOTORES",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                        Text(
                            "Métodos Propios • Lectura Perfecta • Memoria Universal • 12 Swarm • 0 Morado",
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
                    IconButton(onClick = { viewModel.infiniteTriggerSelfHealing() }) {
                        Icon(Icons.Default.HealthAndSafety, contentDescription = "Auto-Sanación", tint = primaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundDark
                )
            )
        },
        containerColor = backgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Banner de Salud Digital Twin & Puntuación
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AllInclusive, contentDescription = null, tint = primaryColor)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Digital Twin P150: Salud ${digitalTwin.healthScore}/100 🟢",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                        Text(
                            "0 Anomalías • Ox Alpha 1M Free Activo • RAPTOR Nivel 2",
                            fontSize = 11.sp,
                            color = primaryColor
                        )
                    }
                    Button(
                        onClick = { viewModel.infiniteTriggerSelfHealing() },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Auto-Heal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            // Selector de Tabs con Glassmorphism
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = backgroundDark,
                contentColor = accentColor,
                edgePadding = 16.dp,
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) primaryColor else Color(0xFF64748B)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Contenido por Pestaña
            when (selectedTab) {
                0 -> ThoughtAndMethodsTab(viewModel, primaryColor, accentColor, cardBackground)
                1 -> TransformerArchitectureTab(viewModel, primaryColor, accentColor, cardBackground)
                2 -> MissionsDagTab(viewModel, missions, primaryColor, accentColor, cardBackground)
                3 -> SwarmTab(viewModel, swarmDebates, primaryColor, accentColor, cardBackground)
                4 -> MemoryAndRaptorTab(viewModel, folders, memoryNodes, primaryColor, accentColor, cardBackground)
                5 -> ObservabilityTab(digitalTwin, primaryColor, accentColor, cardBackground)
                6 -> ThemesTab(viewModel, themeSettings, primaryColor, accentColor, cardBackground)
            }
        }
    }
}

@Composable
private fun ThoughtAndMethodsTab(
    viewModel: ImperialChatViewModel,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    var problemInput by remember { mutableStateOf("") }
    var outputText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🧠 Generador de Métodos Propios & Ciclo de 6 Fases",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = accentColor
                    )
                    Text(
                        "No copia soluciones preexistentes: inventa estrategias axiomáticas adaptadas en tiempo real.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = problemInput,
                        onValueChange = { problemInput = it },
                        label = { Text("Describe el problema u objetivo...") },
                        placeholder = { Text("Ej: Algoritmo de balanceo dinámico sin latencia") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                outputText = viewModel.infiniteExecuteThoughtCycle(problemInput)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Ciclo 6 Fases", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                val m = viewModel.infiniteGenerateMethod(problemInput)
                                outputText = "✨ [MÉTODO INVENTADO]\n• Nombre: ${m.inventedStrategyName}\n• Diferenciador: ${m.uniqueDifferentiator}\n• Pasos:\n${m.executionStepsJson}"
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Crear Método", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (outputText.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF02130A),
                    border = BorderStroke(1.dp, primaryColor)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            "SALIDA DEL MOTOR COGNITIVO:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            outputText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }
        }

        item {
            Text(
                "6 Fases Cognitivas del Sistema Infinito:",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White
            )
        }

        val phases = listOf(
            "1. PIENSA" to "Exploración de espacio latente y mapeo de 12 dimensiones causales.",
            "2. ANALIZA" to "Desglose formal de axiomas, restricciones y dependencias sin asunciones.",
            "3. CORRIGE" to "Eliminación en tiempo real de sesgos, hipótesis frágiles y cuellos de botella.",
            "4. VERIFICA" to "Pruebas de estrés causal en Digital Twin con 10,000 iteraciones simuladas.",
            "5. RESUELVE" to "Construcción del método propio determinista e irreductible.",
            "6. RESPONDE" to "Entrega sintética con código limpio, arquitectura y cero morado."
        )

        items(phases) { (phase, desc) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = cardBackground
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(phase, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = primaryColor)
                    Spacer(Modifier.width(12.dp))
                    Text(desc, fontSize = 12.sp, color = Color(0xFF94A3B8))
                }
            }
        }
    }
}

@Composable
private fun MissionsDagTab(
    viewModel: ImperialChatViewModel,
    missions: List<com.example.data.local.InfiniteMissionDagEntity>,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    var goalInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🎯 P144 — Misiones Autónomas & DAG Workflows",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = accentColor
                    )
                    Text(
                        "Transforma cualquier objetivo en un grafo acíclico dirigido (DAG) con checkpoints, auto-recovery y circuit breakers.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = goalInput,
                        onValueChange = { goalInput = it },
                        label = { Text("Objetivo de la misión...") },
                        placeholder = { Text("Ej: Despliegue de microservicio resiliente con Room V21") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.infiniteCreateMission(goalInput)
                            goalInput = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AddCircle, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Crear Misión DAG", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Misiones Registradas en Tiempo Real:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }

        if (missions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = cardBackground
                ) {
                    Text(
                        "No hay misiones creadas aún. Escribe un objetivo arriba o usa /mision <objetivo> en el Chat.",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            items(missions) { m ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBackground,
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(m.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = primaryColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    "${m.progressPercentage}%",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = primaryColor
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Objetivo: ${m.goal}", fontSize = 12.sp, color = Color(0xFF94A3B8))
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { m.progressPercentage / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = primaryColor,
                            trackColor = Color(0xFF1E293B)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Último Checkpoint: ${m.lastCheckpointName} • DAG Nodos: ${m.totalSteps}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwarmTab(
    viewModel: ImperialChatViewModel,
    debates: List<com.example.data.local.InfiniteSwarmDebateEntity>,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    var topicInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🐝 P148 — Multi-Agent Swarm (12 Especialistas)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = accentColor
                    )
                    Text(
                        "12 Agentes Autónomos (Arquitecto, Causalista, Verificador, Seguridad, etc.) debaten con evidencia formal.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("Tema o dilema técnico a debatir...") },
                        placeholder = { Text("Ej: Monolito modular vs Microservicios en entorno edge") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.infiniteRunSwarm(topicInput)
                            topicInput = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("Iniciar Debate Swarm 12x", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("Debates & Acuerdos Concluidos:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }

        if (debates.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = cardBackground
                ) {
                    Text(
                        "No hay debates recientes. Escribe un tema arriba o ejecuta /swarm <tarea> o /debate <tema>.",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            items(debates) { d ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = cardBackground,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Tema: ${d.topic}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = accentColor)
                        Spacer(Modifier.height(4.dp))
                        Text("Consenso: ${d.consensusSummary}", fontSize = 12.sp, color = Color.White)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Evidencia: ${(d.evidenceScore * 100).toInt()}%", fontSize = 11.sp, color = primaryColor, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Text("Rondas: ${d.roundCount} • 12 Especialistas", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryAndRaptorTab(
    viewModel: ImperialChatViewModel,
    folders: List<com.example.data.local.InfiniteFolderEntity>,
    memoryNodes: List<com.example.data.local.InfiniteMemoryNodeEntity>,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    var searchInput by remember { mutableStateOf("") }
    var raptorOutput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "📂 P146 — Memoria Universal & Árbol RAPTOR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = accentColor
                    )
                    Text(
                        "Carpetas jerárquicas automáticas + búsqueda semántica recursiva en capas RAPTOR.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        label = { Text("Buscar en RAPTOR...") },
                        placeholder = { Text("Ej: arquitectura, metodos, inferencia") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            raptorOutput = viewModel.infiniteSearchRaptor(searchInput)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Búsqueda Jerárquica RAPTOR", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (raptorOutput.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF02130A),
                    border = BorderStroke(1.dp, primaryColor)
                ) {
                    Text(
                        raptorOutput,
                        modifier = Modifier.padding(12.dp),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        item {
            Text("Carpetas Jerárquicas Automáticas:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }

        items(folders) { f ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = cardBackground
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = accentColor)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(f.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        Text("${f.path} • ${f.memoryNodesCount} nodos indexados", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                }
            }
        }

        item {
            Text("Nodos de Memoria Persistente:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }

        items(memoryNodes) { m ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = cardBackground
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "[Capa RAPTOR ${m.raptorLayer}]",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(m.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(m.content, fontSize = 12.sp, color = Color(0xFF94A3B8))
                }
            }
        }
    }
}

@Composable
private fun ObservabilityTab(
    twin: com.example.data.local.InfiniteObservabilityTwinEntity,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🛡️ P150 Observabilidad & P151 Self-Healing",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = primaryColor
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Salud Global", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text("${twin.healthScore}/100 🟢", fontWeight = FontWeight.Black, fontSize = 20.sp, color = primaryColor)
                        }
                        Column {
                            Text("Anomalías", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text("${twin.activeAnomaliesCount}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White)
                        }
                        Column {
                            Text("Acciones Predictivas", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text("${twin.predictiveActionsQueued}", fontWeight = FontWeight.Black, fontSize = 20.sp, color = accentColor)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Snapshot del Digital Twin:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accentColor)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        twin.stateSnapshotJson,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Eventos de Auto-Sanación (Self-Healing):", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = primaryColor)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        twin.selfHealingEventsLog,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemesTab(
    viewModel: ImperialChatViewModel,
    currentSettings: com.example.data.local.InfiniteThemeSettingsEntity,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    val themes = viewModel.infiniteCoreEngine.availableThemes

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "🎨 UI UX Pro Max — 12 Temas (Estricto: SIN MORADO)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = accentColor
                    )
                    Text(
                        "Efecto Gota de Agua & Glassmorphism basado en Verde Esmeralda (#10B981), Dorado Imperial (#D4AF37), Azul Zafiro (#3B82F6), etc.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }

        items(themes) { t ->
            val isSelected = currentSettings.themeName.equals(t.key, ignoreCase = true)
            val tPrimary = Color(android.graphics.Color.parseColor(t.primaryHex))
            val tAccent = Color(android.graphics.Color.parseColor(t.accentHex))
            val tSecondary = Color(android.graphics.Color.parseColor(t.secondaryHex))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.infiniteSwitchTheme(t.key) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) cardBackground else Color(0xFF0F172A).copy(alpha = 0.6f),
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) tPrimary else Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(20.dp).clip(CircleShape).background(tPrimary))
                        Box(Modifier.size(20.dp).clip(CircleShape).background(tAccent))
                        Box(Modifier.size(20.dp).clip(CircleShape).background(tSecondary))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        Text("${t.primaryHex} • ${t.accentHex} • ${t.secondaryHex}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Activo", tint = tPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TransformerArchitectureTab(
    viewModel: ImperialChatViewModel,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    val explanations = remember { viewModel.getTransformerAllExplanations() }
    var selectedConceptIndex by remember { mutableStateOf(0) }
    var activeDetailText by remember { mutableStateOf("") }

    val quickCommands = listOf(
        "/explicar-attention" to "attention",
        "/explicar-rope" to "rope",
        "/explicar-swiglu" to "swiglu",
        "/explicar-bpe" to "bpe",
        "/explicar-embeddings" to "embeddings",
        "/explicar-adamw" to "adamw",
        "/explicar-kvcache" to "kvcache"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = primaryColor, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Arquitectura Transformer (LLaMA 3 Style)",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Conocimiento profundo matemático, tensores y código de los 7 pilares fundamentales del estado del arte.",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(Modifier.height(10.dp))

                    Text("Comandos Rápidos:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(quickCommands) { (cmd, key) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = primaryColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.6f)),
                                modifier = Modifier.clickable {
                                    activeDetailText = viewModel.explainTransformerConcept(key)
                                }
                            ) {
                                Text(
                                    cmd,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeDetailText.isNotBlank()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF02130A),
                    border = BorderStroke(1.dp, primaryColor)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "DETALLE DEL CONCEPTO:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { activeDetailText = "" }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            activeDetailText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }
        }

        item {
            Text(
                "7 Pilares de la Arquitectura LLaMA 3:",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White
            )
        }

        items(explanations.size) { index ->
            val exp = explanations[index]
            val isExpanded = selectedConceptIndex == index

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedConceptIndex = if (isExpanded) -1 else index
                    },
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(if (isExpanded) 1.5.dp else 1.dp, if (isExpanded) primaryColor else Color(0xFF334155))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            exp.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isExpanded) primaryColor else Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = if (isExpanded) primaryColor else Color(0xFF94A3B8)
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        exp.summary,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )

                    if (isExpanded) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFF1E293B))
                        Spacer(Modifier.height(10.dp))

                        Text("📐 Formulación Matemática:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = accentColor)
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF02130A),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                exp.mathFormula,
                                modifier = Modifier.padding(8.dp),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFFE2E8F0)
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("📊 Tensor Shapes:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = primaryColor)
                        Text(exp.tensorShapes, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFFCBD5E1))

                        Spacer(Modifier.height(8.dp))
                        Text("💻 Implementación LLaMA 3:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = accentColor)
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF02130A),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                exp.llama3Implementation,
                                modifier = Modifier.padding(8.dp),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF34D399)
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("⭐ Ventajas:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = primaryColor)
                        exp.keyAdvantages.forEach { adv ->
                            Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                                Text("• ", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(adv, fontSize = 11.sp, color = Color(0xFFE2E8F0))
                            }
                        }
                    }
                }
            }
        }
    }
}

