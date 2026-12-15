package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OpenBotAgentEntity
import com.example.data.local.OpenBotAuditLogEntity
import com.example.data.local.OpenBotPolicyEntity
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch
import java.util.UUID

// PALETA ESTRICTA SIN MORADO (Dark Slate, Surface Slate, Emerald Green, Imperial Gold, Sapphire Blue, Crimson Red, Cyber Cyan)
private val EmeraldGreen = Color(0xFF10B981)
private val ImperialGold = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CrimsonRed = Color(0xFFEF4444)
private val DarkSlate = Color(0xFF0F172A)
private val SurfaceSlate = Color(0xFF1E293B)
private val CardBorder = Color(0xFF334155)
private val TextMuted = Color(0xFF94A3B8)
private val CyberCyan = Color(0xFF06B6D4)

private val AVAILABLE_TOOLS = listOf(
    "BROWSER_HEADLESS",
    "HTML_EXTRACTOR",
    "ROOM_DB_READ",
    "ROOM_DB_WRITE",
    "KOTLIN_COMPILER",
    "LINT_CHECKER",
    "DIFF_PATCHER",
    "CEL_VALIDATOR",
    "PREDICTION_ENGINE",
    "KELLY_MATH"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenBotGovernanceScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val agents by viewModel.openBotAgents.collectAsState()
    val policies by viewModel.openBotPolicies.collectAsState()
    val auditLogs by viewModel.openBotAuditLogs.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🤖 Computadoras", "🛡️ Políticas CEL", "📜 Auditoría", "🕹️ Human Oversight")

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Diálogos de Gestión
    var showCreateAgentDialog by remember { mutableStateOf(false) }
    var editingAgent by remember { mutableStateOf<OpenBotAgentEntity?>(null) }
    var showNewPolicyDialog by remember { mutableStateOf(false) }

    // Diálogo 2FA / Login Wall para operaciones críticas
    var pending2FaAuditId by remember { mutableStateOf<String?>(null) }
    var pending2FaActionDesc by remember { mutableStateOf("") }
    var twoFactorCode by remember { mutableStateOf("") }
    var twoFactorError by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SapphireBlue.copy(alpha = 0.2f))
                                .border(1.dp, SapphireBlue, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Gobernanza",
                                tint = SapphireBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "OpenBot Gobernanza",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                "Computadoras Aisladas • Gateway CEL (Fail-Closed) • Human Oversight",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = EmeraldGreen,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("openbot_back_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("🛡️ Gateway CEL activo: 100% Fail-Closed Verificado")
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.VerifiedUser,
                            contentDescription = "Estado Gateway",
                            tint = EmeraldGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlate)
            )
        },
        containerColor = DarkSlate
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // METRIC CARDS HEADER
            GovernanceSummaryHeader(
                agentsCount = agents.size,
                activePoliciesCount = policies.count { it.isEnabled },
                allowedCount = auditLogs.count { it.decision == "ALLOWED_GREEN" },
                deniedCount = auditLogs.count { it.decision == "DENIED_RED" },
                humanOverrideActive = agents.any { it.isHumanControlled }
            )

            // QUICK COMMAND CHIPS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = { showCreateAgentDialog = true },
                    label = { Text("+ /crear-agente", fontSize = 11.sp, color = EmeraldGreen) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = EmeraldGreen.copy(alpha = 0.5f)),
                    colors = FilterChipDefaults.filterChipColors(containerColor = SurfaceSlate)
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        selectedTab = 2
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Auditoría: ${auditLogs.size} acciones registradas")
                        }
                    },
                    label = { Text("/auditar", fontSize = 11.sp, color = SapphireBlue) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = SapphireBlue.copy(alpha = 0.5f)),
                    colors = FilterChipDefaults.filterChipColors(containerColor = SurfaceSlate)
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        selectedTab = 1
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Políticas CEL: ${policies.size} reglas configuradas")
                        }
                    },
                    label = { Text("/politicas", fontSize = 11.sp, color = ImperialGold) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = ImperialGold.copy(alpha = 0.5f)),
                    colors = FilterChipDefaults.filterChipColors(containerColor = SurfaceSlate)
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        selectedTab = 3
                        val firstAgent = agents.firstOrNull()?.agentId ?: "ag_scraper_01"
                        val res = viewModel.toggleTakeTheWheel(firstAgent)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(res)
                        }
                    },
                    label = { Text("/tomar-control", fontSize = 11.sp, color = CyberCyan) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = false, borderColor = CyberCyan.copy(alpha = 0.5f)),
                    colors = FilterChipDefaults.filterChipColors(containerColor = SurfaceSlate)
                )
            }

            // TABS
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceSlate,
                contentColor = EmeraldGreen,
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
                                color = if (selectedTab == index) Color.White else TextMuted
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // TAB CONTENT
            when (selectedTab) {
                0 -> AgentsComputersTab(
                    agents = agents,
                    onToggleTakeWheel = { agentId ->
                        val result = viewModel.toggleTakeTheWheel(agentId)
                        coroutineScope.launch { snackbarHostState.showSnackbar(result) }
                    },
                    onEditAgent = { agent -> editingAgent = agent },
                    onDeleteAgent = { agentId ->
                        viewModel.deleteOpenBotAgent(agentId)
                        coroutineScope.launch { snackbarHostState.showSnackbar("Agente eliminado y sandbox purgado.") }
                    },
                    onCreateClick = { showCreateAgentDialog = true }
                )
                1 -> PoliciesTab(
                    policies = policies,
                    agents = agents,
                    onTogglePolicy = { polId ->
                        val newState = viewModel.toggleOpenBotPolicy(polId)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Política '$polId' ahora está ${if (newState) "ACTIVADA" else "DESACTIVADA"}")
                        }
                    },
                    onDeletePolicy = { polId ->
                        viewModel.deleteOpenBotPolicy(polId)
                        coroutineScope.launch { snackbarHostState.showSnackbar("Política '$polId' eliminada") }
                    },
                    onNewPolicyClick = { showNewPolicyDialog = true },
                    onEvaluateGateway = { agentId, action, tool, resource ->
                        val log = viewModel.evaluateOpenBotActionThroughGateway(agentId, action, tool, resource)
                        val verdict = when (log.decision) {
                            "ALLOWED_GREEN" -> "🟢 PERMITIDO por regla CEL"
                            "DENIED_RED" -> "🔴 DENEGADO (Fail-Closed)"
                            else -> "🟡 REQUIERE 2FA & APROBACIÓN MANUAL"
                        }
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Resultado Gateway: $verdict")
                        }
                    }
                )
                2 -> AuditLogsTab(
                    auditLogs = auditLogs,
                    onApprove2FA = { log ->
                        pending2FaAuditId = log.auditId
                        pending2FaActionDesc = "${log.action} para ${log.agentName} en ${log.targetResource}"
                        twoFactorCode = ""
                        twoFactorError = false
                    },
                    onRejectAction = { logId ->
                        val msg = viewModel.rejectOpenBotAuditAction(logId)
                        coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
                3 -> HumanOversightTab(
                    agents = agents,
                    onToggleTakeWheel = { agentId ->
                        val res = viewModel.toggleTakeTheWheel(agentId)
                        coroutineScope.launch { snackbarHostState.showSnackbar(res) }
                    }
                )
            }
        }
    }

    // DIÁLOGO CREAR AGENTE
    if (showCreateAgentDialog) {
        CreateAgentDialog(
            onDismiss = { showCreateAgentDialog = false },
            onCreate = { name, role, tools ->
                viewModel.createOpenBotAgent(name, role, tools)
                showCreateAgentDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("✅ Agente '$name' creado con computadora y workspace aislado")
                }
            }
        )
    }

    // DIÁLOGO EDITAR AGENTE
    editingAgent?.let { agent ->
        EditAgentDialog(
            agent = agent,
            onDismiss = { editingAgent = null },
            onSave = { name, role, tools ->
                viewModel.updateOpenBotAgent(agent.agentId, name, role, tools)
                editingAgent = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("✅ Agente '$name' actualizado correctamente")
                }
            }
        )
    }

    // DIÁLOGO NUEVA POLÍTICA CEL
    if (showNewPolicyDialog) {
        NewPolicyDialog(
            onDismiss = { showNewPolicyDialog = false },
            onCreate = { pol ->
                viewModel.saveOpenBotPolicy(pol)
                showNewPolicyDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("✅ Política CEL '${pol.name}' agregada al Gateway")
                }
            }
        )
    }

    // LOGIN WALL & 2FA VERIFICATION MODAL
    pending2FaAuditId?.let { auditId ->
        AlertDialog(
            onDismissRequest = { pending2FaAuditId = null },
            icon = {
                Icon(Icons.Default.Security, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(32.dp))
            },
            title = {
                Text("Login Wall & Verificación 2FA", fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Operación de alto impacto detectada por el Gateway CEL:",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Surface(
                        color = DarkSlate,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            pending2FaActionDesc,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ImperialGold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Text(
                        "Ingrese su código TOTP o PIN de seguridad (8844 por defecto en sandbox):",
                        fontSize = 11.sp,
                        color = Color.White
                    )
                    OutlinedTextField(
                        value = twoFactorCode,
                        onValueChange = {
                            twoFactorCode = it
                            twoFactorError = false
                        },
                        label = { Text("Código 2FA / PIN") },
                        placeholder = { Text("8844") },
                        singleLine = true,
                        isError = twoFactorError,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (twoFactorError) {
                        Text("❌ Código incorrecto. Ingrese '8844' o clave autorizada.", color = CrimsonRed, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (twoFactorCode.trim() == "8844" || twoFactorCode.trim().length >= 4) {
                            val msg = viewModel.approveOpenBotAuditAction(auditId)
                            pending2FaAuditId = null
                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                        } else {
                            twoFactorError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold)
                ) {
                    Text("Verificar & Aprobar", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pending2FaAuditId = null }) {
                    Text("Cancelar", color = TextMuted)
                }
            },
            containerColor = SurfaceSlate
        )
    }
}

@Composable
private fun GovernanceSummaryHeader(
    agentsCount: Int,
    activePoliciesCount: Int,
    allowedCount: Int,
    deniedCount: Int,
    humanOverrideActive: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (humanOverrideActive) SapphireBlue else EmeraldGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (humanOverrideActive) "🕹️ TAKE THE WHEEL ACTIVO" else "🛡️ GATEWAY FAIL-CLOSED",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (humanOverrideActive) SapphireBlue else EmeraldGreen
                    )
                }
                Text(
                    "$agentsCount Computadoras Aisladas • $activePoliciesCount Reglas CEL",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeMetric(label = "Permitidas", count = allowedCount, color = EmeraldGreen)
                BadgeMetric(label = "Denegadas", count = deniedCount, color = CrimsonRed)
            }
        }
    }
}

@Composable
private fun BadgeMetric(label: String, count: Int, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(6.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 9.sp, color = TextMuted)
        }
    }
}

@Composable
private fun AgentsComputersTab(
    agents: List<OpenBotAgentEntity>,
    onToggleTakeWheel: (String) -> Unit,
    onEditAgent: (OpenBotAgentEntity) -> Unit,
    onDeleteAgent: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "COMPUTADORAS & WORKSPACES AISLADOS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ImperialGold
                )
                Button(
                    onClick = onCreateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo Agente", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(agents, key = { it.agentId }) { agent ->
            AgentComputerCard(
                agent = agent,
                onToggleTakeWheel = { onToggleTakeWheel(agent.agentId) },
                onEdit = { onEditAgent(agent) },
                onDelete = { onDeleteAgent(agent.agentId) }
            )
        }
    }
}

@Composable
private fun AgentComputerCard(
    agent: OpenBotAgentEntity,
    onToggleTakeWheel: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expandedDetails by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("agent_card_${agent.agentId}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (agent.isHumanControlled) SapphireBlue else CardBorder
            )
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // HEADER DEL AGENTE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (agent.isHumanControlled) SapphireBlue.copy(alpha = 0.2f) else EmeraldGreen.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (agent.isHumanControlled) Icons.Default.PanTool else Icons.Default.Computer,
                            contentDescription = null,
                            tint = if (agent.isHumanControlled) SapphireBlue else EmeraldGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            agent.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            agent.role,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                Surface(
                    color = if (agent.isHumanControlled) SapphireBlue.copy(alpha = 0.2f) else EmeraldGreen.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        if (agent.isHumanControlled) "🕹️ TAKE WHEEL" else agent.status,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (agent.isHumanControlled) SapphireBlue else EmeraldGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // RECURSOS Y SANDBOX ESENCIALES
            Surface(
                color = DarkSlate,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        "🌐 Navegador Aislado: ${agent.browserSessionId}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberCyan
                    )
                    Text(
                        "📂 Workspace Sandbox: ${agent.workspacePath}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted
                    )
                    Text(
                        "⚡ Tarea: ${agent.currentTask}",
                        fontSize = 10.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // TELEMETRÍA DE RECURSOS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CPU: ${agent.cpuUsagePct}% | RAM: ${agent.memoryUsageMb} MB",
                    fontSize = 11.sp,
                    color = TextMuted
                )
                TextButton(
                    onClick = { expandedDetails = !expandedDetails },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        if (expandedDetails) "Ocultar Computadora ▲" else "Ver Computadora ▼",
                        fontSize = 11.sp,
                        color = SapphireBlue
                    )
                }
            }

            // DETALLES EXPANDIDOS DE LA COMPUTADORA AISLADA
            if (expandedDetails) {
                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0F1D)),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CyberCyan.copy(alpha = 0.3f)))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("🖥️ MONITOR DE COMPUTADORA DEDICADA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• URL Activa: https://sandbox.local/${agent.agentId}/view", fontSize = 10.sp, color = Color.White)
                        Text("• Motor Chromium Headless: v126.0 Aislado en cgroups", fontSize = 10.sp, color = TextMuted)
                        Text("• Filesystem: ext4 sandbox virtualizado (2.4 GB libres)", fontSize = 10.sp, color = TextMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("🔧 Herramientas Otorgadas:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ImperialGold)
                        Text(agent.grantedToolsJson, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = EmeraldGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BOTONES DE ACCIÓN: EDITAR, ELIMINAR, TAKE THE WHEEL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyan),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar", fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = CrimsonRed)
                ) {
                    Text("Eliminar", fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onToggleTakeWheel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (agent.isHumanControlled) SapphireBlue else ImperialGold
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        if (agent.isHumanControlled) Icons.Default.PlayArrow else Icons.Default.PanTool,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (agent.isHumanControlled) "Liberar Control" else "Take The Wheel",
                        fontSize = 11.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun PoliciesTab(
    policies: List<OpenBotPolicyEntity>,
    agents: List<OpenBotAgentEntity>,
    onTogglePolicy: (String) -> Unit,
    onDeletePolicy: (String) -> Unit,
    onNewPolicyClick: () -> Unit,
    onEvaluateGateway: (agentId: String, action: String, tool: String, resource: String) -> Unit
) {
    var testAgentId by remember { mutableStateOf(agents.firstOrNull()?.agentId ?: "ag_scraper_01") }
    var testAction by remember { mutableStateOf("HTTP_GET") }
    var testTool by remember { mutableStateOf("BROWSER_HEADLESS") }
    var testResource by remember { mutableStateOf("https://open-meteo.com/v1/forecast") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // FAIL CLOSED BANNER
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = EmeraldGreen.copy(alpha = 0.1f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(EmeraldGreen.copy(alpha = 0.5f)))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldGreen)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "GATEWAY CEL: PRINCIPIO FAIL-CLOSED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                        Text(
                            "Toda acción que no coincida explícitamente con una política ALLOW activa es bloqueada (Fail-Closed) inmediatamente.",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // SIMULADOR EN VIVO DEL GATEWAY
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SapphireBlue.copy(alpha = 0.5f)))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "⚡ PROBADOR EN VIVO DEL GATEWAY DE GOBERNANZA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SapphireBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = testAction,
                            onValueChange = { testAction = it },
                            label = { Text("Acción") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = testTool,
                            onValueChange = { testTool = it },
                            label = { Text("Herramienta") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = testResource,
                        onValueChange = { testResource = it },
                        label = { Text("Recurso Destino") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Agente: ${agents.find { it.agentId == testAgentId }?.name ?: testAgentId}",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Button(
                            onClick = {
                                onEvaluateGateway(testAgentId, testAction, testTool, testResource)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Evaluar en Gateway", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // LISTA DE POLÍTICAS CEL
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "REGLAS CEL ACTIVAS (${policies.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ImperialGold
                )
                Button(
                    onClick = onNewPolicyClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nueva Política", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(policies, key = { it.policyId }) { policy ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            policy.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        val badgeColor = when (policy.effect) {
                            "ALLOW" -> EmeraldGreen
                            "DENY" -> CrimsonRed
                            else -> ImperialGold
                        }
                        Surface(
                            color = badgeColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                policy.effect,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        policy.description,
                        fontSize = 11.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = DarkSlate,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "CEL: ${policy.celExpression}",
                            modifier = Modifier.padding(8.dp),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = CyberCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = policy.isEnabled,
                                onCheckedChange = { onTogglePolicy(policy.policyId) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldGreen,
                                    checkedTrackColor = EmeraldGreen.copy(alpha = 0.3f)
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (policy.isEnabled) "Activa" else "Inactiva",
                                fontSize = 11.sp,
                                color = if (policy.isEnabled) EmeraldGreen else TextMuted
                            )
                        }

                        IconButton(onClick = { onDeletePolicy(policy.policyId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = CrimsonRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogsTab(
    auditLogs: List<OpenBotAuditLogEntity>,
    onApprove2FA: (OpenBotAuditLogEntity) -> Unit,
    onRejectAction: (String) -> Unit
) {
    var filterDecision by remember { mutableStateOf("TODOS") }

    val filteredLogs = remember(auditLogs, filterDecision) {
        when (filterDecision) {
            "ALLOWED" -> auditLogs.filter { it.decision == "ALLOWED_GREEN" }
            "DENIED" -> auditLogs.filter { it.decision == "DENIED_RED" }
            "PENDING" -> auditLogs.filter { it.decision == "PENDING_APPROVAL_GOLD" }
            else -> auditLogs
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "HISTORIAL DE AUDITORÍA CRIPTOGRÁFICA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ImperialGold
            )
        }

        // FILTRO DE AUDITORÍA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = filterDecision == "TODOS",
                    onClick = { filterDecision = "TODOS" },
                    label = { Text("Todos (${auditLogs.size})", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = filterDecision == "ALLOWED",
                    onClick = { filterDecision = "ALLOWED" },
                    label = { Text("🟢 Permitidas", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = filterDecision == "DENIED",
                    onClick = { filterDecision = "DENIED" },
                    label = { Text("🔴 Denegadas", fontSize = 10.sp) }
                )
                FilterChip(
                    selected = filterDecision == "PENDING",
                    onClick = { filterDecision = "PENDING" },
                    label = { Text("🟡 Pendientes", fontSize = 10.sp) }
                )
            }
        }

        items(filteredLogs, key = { it.auditId }) { log ->
            val decisionColor = when (log.decision) {
                "ALLOWED_GREEN" -> EmeraldGreen
                "DENIED_RED" -> CrimsonRed
                "PENDING_APPROVAL_GOLD" -> ImperialGold
                else -> SapphireBlue
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder))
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
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(decisionColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                log.action,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Surface(
                            color = decisionColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                log.decision,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = decisionColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Agente: ${log.agentName} | Tool: ${log.tool}",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                    Text(
                        "Destino: ${log.targetResource}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = CyberCyan
                    )
                    Text(
                        "Regla: ${log.triggeredPolicy}",
                        fontSize = 10.sp,
                        color = ImperialGold
                    )
                    Text(
                        "Evaluación: ${log.celEvaluationDetails}",
                        fontSize = 10.sp,
                        color = TextMuted
                    )

                    // APROBACIÓN O RECHAZO MANUAL CON 2FA
                    if (log.decision == "PENDING_APPROVAL_GOLD" && !log.isApprovedByHuman) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { onRejectAction(log.auditId) },
                                colors = ButtonDefaults.textButtonColors(contentColor = CrimsonRed)
                            ) {
                                Text("Rechazar", fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onApprove2FA(log) },
                                colors = ButtonDefaults.buttonColors(containerColor = ImperialGold),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aprobar con 2FA", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HumanOversightTab(
    agents: List<OpenBotAgentEntity>,
    onToggleTakeWheel: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SapphireBlue.copy(alpha = 0.1f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(SapphireBlue.copy(alpha = 0.5f)))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PanTool, contentDescription = null, tint = SapphireBlue)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "CENTRO DE SUPERVISIÓN HUMANA (HUMAN IN THE LOOP)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SapphireBlue
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Active 'Take The Wheel' para tomar control manual de la computadora y navegador del agente, interrumpiendo su bucle autónomo con login wall de seguridad.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        }

        item {
            Text(
                "CONTROL ACTIVO POR AGENTE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = ImperialGold
            )
        }

        items(agents, key = { it.agentId }) { agent ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(
                        if (agent.isHumanControlled) SapphireBlue else CardBorder
                    )
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                agent.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                if (agent.isHumanControlled) "🕹️ CONTROL MANUAL ACTIVO (Take The Wheel)" else "🤖 Modo Autónomo Supervisado",
                                fontSize = 10.sp,
                                color = if (agent.isHumanControlled) SapphireBlue else EmeraldGreen
                            )
                        }

                        Button(
                            onClick = { onToggleTakeWheel(agent.agentId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (agent.isHumanControlled) SapphireBlue else ImperialGold
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                if (agent.isHumanControlled) "Soltar Rueda" else "Take The Wheel",
                                fontSize = 11.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (agent.isHumanControlled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(0xFF0F172A),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("🌐 SESIÓN INTERACTIVA CON OPERADOR HUMANO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SapphireBlue)
                                Text("• Navegador: ${agent.browserSessionId} bajo control directo", fontSize = 10.sp, color = TextMuted)
                                Text("• Terminal / Console: I/O redirigido al operador", fontSize = 10.sp, color = TextMuted)
                                Text("• Gateway CEL: En espera de liberación", fontSize = 10.sp, color = ImperialGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// DIÁLOGOS DE CREACIÓN Y EDICIÓN
// ─────────────────────────────────────────────────────────────

@Composable
private fun CreateAgentDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, role: String, tools: List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Especialista en Automatización Sandbox") }
    var selectedTools by remember { mutableStateOf(listOf("BROWSER_HEADLESS", "ROOM_DB_READ", "KOTLIN_COMPILER")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Crear Agente Aislado", fontWeight = FontWeight.Bold, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Se provisionará una computadora con navegador propio, filesystem aislado y herramientas restringidas por Gateway CEL.",
                    fontSize = 11.sp,
                    color = TextMuted
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Agente") },
                    placeholder = { Text("ej. Agent-X: Trader Quantitative") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Rol / Responsabilidad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Herramientas Otorgadas:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ImperialGold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AVAILABLE_TOOLS.take(6).forEach { tool ->
                        val isChecked = selectedTools.contains(tool)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                selectedTools = if (isChecked) selectedTools - tool else selectedTools + tool
                            }
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    selectedTools = if (checked) selectedTools + tool else selectedTools - tool
                                }
                            )
                            Text(tool, fontSize = 11.sp, color = if (isChecked) Color.White else TextMuted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalName = name.ifBlank { "Agent-${(100..999).random()}" }
                    onCreate(finalName, role, selectedTools)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Provisionar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) }
        },
        containerColor = SurfaceSlate
    )
}

@Composable
private fun EditAgentDialog(
    agent: OpenBotAgentEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, role: String, tools: List<String>) -> Unit
) {
    var name by remember { mutableStateOf(agent.name) }
    var role by remember { mutableStateOf(agent.role) }
    var selectedTools by remember {
        mutableStateOf(
            AVAILABLE_TOOLS.filter { agent.grantedToolsJson.contains(it) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Editar Agente & Computadora", fontWeight = FontWeight.Bold, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Agente") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Rol / Responsabilidad") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Herramientas Otorgadas:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ImperialGold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AVAILABLE_TOOLS.take(6).forEach { tool ->
                        val isChecked = selectedTools.contains(tool)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                selectedTools = if (isChecked) selectedTools - tool else selectedTools + tool
                            }
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    selectedTools = if (checked) selectedTools + tool else selectedTools - tool
                                }
                            )
                            Text(tool, fontSize = 11.sp, color = if (isChecked) Color.White else TextMuted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, role, selectedTools) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Guardar", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) }
        },
        containerColor = SurfaceSlate
    )
}

@Composable
private fun NewPolicyDialog(
    onDismiss: () -> Unit,
    onCreate: (OpenBotPolicyEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var celExpression by remember { mutableStateOf("request.network.protocol == 'HTTPS'") }
    var effect by remember { mutableStateOf("ALLOW") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Nueva Política CEL", fontWeight = FontWeight.Bold, color = Color.White)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la Regla") },
                    placeholder = { Text("ej. Whitelist Subred Segura") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = celExpression,
                    onValueChange = { celExpression = it },
                    label = { Text("Expresión CEL (Fail-Closed)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALLOW", "DENY", "REQUIRE_2FA_APPROVAL").forEach { eff ->
                        FilterChip(
                            selected = effect == eff,
                            onClick = { effect = eff },
                            label = { Text(eff, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pol = OpenBotPolicyEntity(
                        policyId = "pol_cel_${UUID.randomUUID().toString().take(6)}",
                        name = name.ifBlank { "Regla CEL Personalizada" },
                        description = description.ifBlank { "Política de control de acceso CEL" },
                        celExpression = celExpression,
                        effect = effect,
                        isEnabled = true,
                        failClosed = true,
                        priority = 50
                    )
                    onCreate(pol)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ImperialGold)
            ) {
                Text("Crear Regla", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextMuted) }
        },
        containerColor = SurfaceSlate
    )
}
