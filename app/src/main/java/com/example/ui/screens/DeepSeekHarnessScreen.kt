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
import com.example.data.local.*
import com.example.ui.ImperialChatViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepSeekHarnessScreen(
    viewModel: ImperialChatViewModel,
    modifier: Modifier = Modifier
) {
    val plugins by viewModel.harnessPlugins.collectAsState()
    val flows by viewModel.harnessFlows.collectAsState()
    val webUiSession by viewModel.harnessWebUiSession.collectAsState()
    val executions by viewModel.harnessExecutions.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("🧩 Plugins", "🌊 Flujos Cordis", "🕸️ Orquestación", "🌐 Web UI Local")

    var showInstallDialog by remember { mutableStateOf(false) }
    var showCreateFlowDialog by remember { mutableStateOf(false) }
    var showExecuteFlowDialog by remember { mutableStateOf(false) }
    var selectedFlowForExec by remember { mutableStateOf<DeepSeekHarnessFlowEntity?>(null) }
    var flowInputContext by remember { mutableStateOf("") }

    var pluginFilter by remember { mutableStateOf("ALL") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0066FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Extension, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "DeepSeek Harness Platform",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Todo-en-Plugins (MIT) • AutoGen • LangGraph • UTIM • Cordis",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFF0066FF).copy(alpha = 0.15f),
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
                                text = "DeepSeek R1 / V3",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0066FF)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> {
                    FloatingActionButton(
                        onClick = { showInstallDialog = true },
                        containerColor = Color(0xFF0066FF),
                        contentColor = Color.White,
                        modifier = Modifier.testTag("install_plugin_fab")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = "Instalar Plugin")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Instalar Plugin", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                1 -> {
                    FloatingActionButton(
                        onClick = { showCreateFlowDialog = true },
                        containerColor = Color(0xFF7C4DFF),
                        contentColor = Color.White,
                        modifier = Modifier.testTag("create_flow_fab")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountTree, contentDescription = "Crear Flujo")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nuevo Flujo", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Metrics Header Strip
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
                    MetricItem(
                        icon = Icons.Default.Extension,
                        label = "Plugins",
                        value = "${plugins.count { it.isEnabled }}/${plugins.size}",
                        accentColor = Color(0xFF0066FF)
                    )
                    Divider(modifier = Modifier.height(28.dp).width(1.dp))
                    MetricItem(
                        icon = Icons.Default.AccountTree,
                        label = "Flujos Cordis",
                        value = "${flows.size}",
                        accentColor = Color(0xFF7C4DFF)
                    )
                    Divider(modifier = Modifier.height(28.dp).width(1.dp))
                    MetricItem(
                        icon = Icons.Default.Public,
                        label = "Web UI",
                        value = ":${webUiSession.port}",
                        accentColor = Color(0xFF00B0FF)
                    )
                    Divider(modifier = Modifier.height(28.dp).width(1.dp))
                    MetricItem(
                        icon = Icons.Default.Hub,
                        label = "Orquestadores",
                        value = "4 Enlazados",
                        accentColor = Color(0xFF00E676)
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

            // Tab Content
            when (selectedTab) {
                0 -> PluginsTabContent(
                    plugins = plugins,
                    activeFilter = pluginFilter,
                    onFilterSelected = { pluginFilter = it },
                    onTogglePlugin = { plugin ->
                        if (plugin.isEnabled) viewModel.deactivateHarnessPlugin(plugin.pluginId)
                        else viewModel.activateHarnessPlugin(plugin.pluginId)
                    }
                )
                1 -> CordisFlowsTabContent(
                    flows = flows,
                    onExecuteFlow = { flow ->
                        selectedFlowForExec = flow
                        flowInputContext = ""
                        showExecuteFlowDialog = true
                    }
                )
                2 -> MultiAgentOrchestrationTabContent(
                    viewModel = viewModel
                )
                3 -> LocalWebUiTabContent(
                    session = webUiSession,
                    executions = executions
                )
            }
        }
    }

    // Dialog: Instalar Plugin
    if (showInstallDialog) {
        var pName by remember { mutableStateOf("") }
        var pType by remember { mutableStateOf("TOOL") }
        var pDesc by remember { mutableStateOf("") }
        var pHooks by remember { mutableStateOf("BEFORE_PROMPT,ON_EXECUTE,AFTER_RESPONSE") }

        AlertDialog(
            onDismissRequest = { showInstallDialog = false },
            title = { Text("Instalar Plugin en DeepSeek Harness", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pName,
                        onValueChange = { pName = it },
                        label = { Text("Nombre del Plugin") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Tipo de Plugin:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("SKILL", "MODEL", "TOOL", "CONNECTOR", "AGENT").forEach { type ->
                            FilterChip(
                                selected = pType == type,
                                onClick = { pType = type },
                                label = { Text(type, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = pDesc,
                        onValueChange = { pDesc = it },
                        label = { Text("Descripción de funcionalidad") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pHooks,
                        onValueChange = { pHooks = it },
                        label = { Text("Hook Points (separados por coma)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pName.isNotBlank()) {
                            viewModel.installHarnessPlugin(pName, pType, pDesc, pHooks)
                            showInstallDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066FF))
                ) {
                    Text("Instalar en Runtime")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInstallDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Dialog: Crear Flujo Cordis
    if (showCreateFlowDialog) {
        var fName by remember { mutableStateOf("") }
        var fDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateFlowDialog = false },
            title = { Text("Crear Nuevo Flujo Estilo Cordis", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fName,
                        onValueChange = { fName = it },
                        label = { Text("Nombre del Flujo DAG") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = fDesc,
                        onValueChange = { fDesc = it },
                        label = { Text("Objetivo del Pipeline") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        color = Color(0xFF7C4DFF).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Orquestación enlazada automáticamente con AutoGen ➔ LangGraph ➔ UTIM ➔ OpenSandbox.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp),
                            color = Color(0xFF7C4DFF)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (fName.isNotBlank()) {
                            viewModel.createCordisFlow(fName, fDesc)
                            showCreateFlowDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF))
                ) {
                    Text("Guardar y Compilar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFlowDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Dialog: Ejecutar Flujo Cordis
    if (showExecuteFlowDialog && selectedFlowForExec != null) {
        AlertDialog(
            onDismissRequest = { showExecuteFlowDialog = false },
            title = { Text("Ejecutar Flujo: ${selectedFlowForExec?.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = selectedFlowForExec?.description.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = flowInputContext,
                        onValueChange = { flowInputContext = it },
                        label = { Text("Entrada de contexto / instrucción") },
                        placeholder = { Text("Ej: Sintetizar microservicio en Rust y verificar cobertura de tests") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedFlowForExec?.let { flow ->
                            viewModel.executeCordisFlow(flow.name, flowInputContext)
                        }
                        showExecuteFlowDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF))
                ) {
                    Text("Iniciar Pipeline")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExecuteFlowDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun PluginsTabContent(
    plugins: List<DeepSeekHarnessPluginEntity>,
    activeFilter: String,
    onFilterSelected: (String) -> Unit,
    onTogglePlugin: (DeepSeekHarnessPluginEntity) -> Unit
) {
    val filters = listOf("ALL", "SKILL", "MODEL", "TOOL", "CONNECTOR", "AGENT")
    val filtered = if (activeFilter == "ALL") plugins else plugins.filter { it.pluginType == activeFilter }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Filter chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { f ->
                    FilterChip(
                        selected = activeFilter == f,
                        onClick = { onFilterSelected(f) },
                        label = { Text(f, fontSize = 12.sp, fontWeight = if (activeFilter == f) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        items(filtered, key = { it.pluginId }) { plugin ->
            PluginCard(plugin = plugin, onToggle = { onTogglePlugin(plugin) })
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun PluginCard(
    plugin: DeepSeekHarnessPluginEntity,
    onToggle: () -> Unit
) {
    val typeColor = when (plugin.pluginType) {
        "SKILL" -> Color(0xFFFF9100)
        "MODEL" -> Color(0xFF0066FF)
        "TOOL" -> Color(0xFF00E676)
        "CONNECTOR" -> Color(0xFF7C4DFF)
        "AGENT" -> Color(0xFFFF4081)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (plugin.isEnabled) typeColor.copy(alpha = 0.3f) else Color.Transparent,
                RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = typeColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = plugin.pluginType,
                            color = typeColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "v${plugin.version}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = plugin.isEnabled,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.testTag("toggle_${plugin.pluginId}")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = plugin.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = plugin.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Hooks and Author Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🪝 Hooks: ${plugin.hookPoints}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "⚙️ ${plugin.executionCount} ejecuciones",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CordisFlowsTabContent(
    flows: List<DeepSeekHarnessFlowEntity>,
    onExecuteFlow: (DeepSeekHarnessFlowEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Composición de Flujos Estilo Cordis",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Grafos de ejecución DAG interactivos con orquestación DeepSeek R1, AutoGen, LangGraph y Sandbox.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(flows, key = { it.flowId }) { flow ->
            CordisFlowCard(flow = flow, onExecute = { onExecuteFlow(flow) })
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun CordisFlowCard(
    flow: DeepSeekHarnessFlowEntity,
    onExecute: () -> Unit
) {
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
                    text = flow.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = Color(0xFF7C4DFF).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = flow.triggerType,
                        color = Color(0xFF7C4DFF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = flow.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // DAG Visual Chain
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "🔗 DAG Pipeline:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Input ➔ DeepSeek R1 CoT ➔ AutoGen Debate ➔ OpenSandbox ➔ UTIM Commit",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF7C4DFF)
                    )
                }
            }

            if (flow.executionSummary.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "📊 ${flow.executionSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF00E676)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onExecute,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exec_flow_${flow.flowId}"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF))
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ejecutar Flujo Cordis")
            }
        }
    }
}

@Composable
fun MultiAgentOrchestrationTabContent(
    viewModel: ImperialChatViewModel
) {
    var promptInput by remember { mutableStateOf("") }
    var isExecuting by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Orquestación Cuádruple Conectada",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "DeepSeek Harness enlaza cuatro motores de orquestación en una topología unificada:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OrchestratorNodeCard(
                name = "1. AutoGen Multi-Agent Broker",
                role = "Debate Dialéctico & Consenso Multi-Rol",
                detail = "Coordina rondas de conversación entre agentes sintetizadores y críticos antes del commit final.",
                icon = Icons.Default.Groups,
                accentColor = Color(0xFF0066FF)
            )
        }

        item {
            OrchestratorNodeCard(
                name = "2. LangGraph State Machine",
                role = "Grafos Cíclicos & Checkpoints",
                detail = "Garantiza transiciones deterministas de estado y bucles de corrección de código sin pérdida de contexto.",
                icon = Icons.Default.Loop,
                accentColor = Color(0xFFFF9100)
            )
        }

        item {
            OrchestratorNodeCard(
                name = "3. UTIM Task Sentinel",
                role = "Memoria Episódica & Invariantes",
                detail = "Captura snapshots de intención del usuario y audita la coherencia a largo plazo.",
                icon = Icons.Default.Psychology,
                accentColor = Color(0xFF7C4DFF)
            )
        }

        item {
            OrchestratorNodeCard(
                name = "4. OpenSandbox Zero-Trust",
                role = "Ejecución Segura Aislada",
                detail = "Valida código en entornos gVisor/seccomp con verificación de tipos y métricas de seguridad.",
                icon = Icons.Default.Shield,
                accentColor = Color(0xFF00E676)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🧪 Ejecución de Prueba en Orquestador DeepSeek R1",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = { Text("Prompt para el arnés multi-agente") },
                        placeholder = { Text("Ej: Diseñar arquitectura tolerante a fallos para 100k req/s") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (promptInput.isNotBlank()) {
                                viewModel.executeDeepSeekReasoningPrompt(promptInput)
                                promptInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066FF))
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Disparar Orquestación R1")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun OrchestratorNodeCard(
    name: String,
    role: String,
    detail: String,
    icon: ImageVector,
    accentColor: Color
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
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Text(text = role, color = accentColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun LocalWebUiTabContent(
    session: DeepSeekWebUiSessionEntity,
    executions: List<DeepSeekHarnessExecutionEntity>
) {
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Servidor Web UI Local",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = Color(0xFF00E676).copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = session.status,
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("📍 Endpoint: ${session.dashboardRoute}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF0066FF))
                            Text("🔌 Clientes WebSocket: ${session.activeWebsocketClients} activos", style = MaterialTheme.typography.labelSmall)
                            Text("📊 Peticiones Servidas: ${session.totalRequestsServed} reqs", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Historial de Ejecuciones del Arnés",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (executions.isEmpty()) {
            item {
                Text(
                    text = "No hay ejecuciones registradas todavía. Ejecuta un comando /flujo o /deepseek.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(executions, key = { it.executionId }) { exec ->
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
                            Text(text = exec.executionId, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = "${exec.durationMs} ms", color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Text(text = "🤖 Modelo: ${exec.targetModel}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0066FF))
                        Text(text = "🕸️ Orquestación: ${exec.orchestratorsInvolved}", style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Entrada: \"${exec.inputPrompt}\"", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun MetricItem(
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
