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
import com.example.engine.*
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperStudioHubScreen(
    viewModel: ImperialChatViewModel,
    onMenuClick: () -> Unit
) {
    val architectBlueprints by viewModel.architectBlueprints.collectAsState()
    val githubRepos by viewModel.githubRepos.collectAsState()
    val githubPullRequests by viewModel.githubPullRequests.collectAsState()
    val githubWorkflows by viewModel.githubWorkflows.collectAsState()
    val utimSnapshots by viewModel.utimSnapshots.collectAsState()
    val utimSubagents by viewModel.utimSubagents.collectAsState()
    val codexWorktrees by viewModel.codexWorktrees.collectAsState()
    val openSandboxInstances by viewModel.openSandboxInstances.collectAsState()
    val frameworkAgents by viewModel.frameworkAgents.collectAsState()
    val frameworkMemories by viewModel.frameworkMemories.collectAsState()
    val penechoCanvases by viewModel.penechoCanvases.collectAsState()
    val penechoElements by viewModel.penechoActiveElements.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "🏛️ THE ARCHITECT",
        "🐙 GITHUB ULTIMATE",
        "⚡ UTIM CLI",
        "🐧 CODEX LINUX",
        "🛡️ OPENSANDBOX",
        "🌐 6 REPOSITORIOS",
        "🎨 PENECHO CANVAS"
    )

    var actionFeedback by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Developer Studio Suite",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Architect v2.5 • GitHub • UTIM • Codex • OpenSandbox • 6-Repos • Penecho",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("dev_studio_menu_button")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { actionFeedback = "Sincronización completa con Room DB y subagentes MCP." },
                        modifier = Modifier.testTag("dev_studio_refresh_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Scrollable Tab Selector
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dev_studio_tabs")
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            actionFeedback?.let { msg ->
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { actionFeedback = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar")
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> ArchitectSection(
                        blueprints = architectBlueprints,
                        shapes = viewModel.architectEngine.shapes,
                        phases = viewModel.architectEngine.phases,
                        sections20 = viewModel.architectEngine.blueprintSections20,
                        onAdvancePhase = { id ->
                            val res = viewModel.architectEngine.advancePhase(id)
                            actionFeedback = "Blueprint $id avanzado a ${res?.currentPhase}. Gate status verificado."
                        },
                        onAudit = { id ->
                            actionFeedback = viewModel.architectEngine.auditBlueprint(id)
                        }
                    )
                    1 -> GithubUltimateSection(
                        repos = githubRepos,
                        prs = githubPullRequests,
                        workflows = githubWorkflows,
                        onMergePr = { id ->
                            val (msg, _) = viewModel.githubUltimateEngine.mergePullRequest(id)
                            actionFeedback = msg
                        }
                    )
                    2 -> UtimCliSection(
                        snapshots = utimSnapshots,
                        subagents = utimSubagents,
                        onExecutePlan = {
                            actionFeedback = viewModel.utimEngine.executePlan()
                        },
                        onUndo = {
                            val (msg, _) = viewModel.utimEngine.undoLastSnapshot()
                            actionFeedback = msg
                        }
                    )
                    3 -> CodexLinuxSection(
                        worktrees = codexWorktrees,
                        diffs = viewModel.codexLinuxEngine.getSampleDiffs(),
                        onSpawn = { branch, agent ->
                            viewModel.codexLinuxEngine.spawnWorktree(branch, agent)
                            actionFeedback = "Worktree $branch desplegado en sandbox Bubblewrap."
                        }
                    )
                    4 -> OpenSandboxSection(
                        sandboxes = openSandboxInstances,
                        onExecute = { id, cmd ->
                            val (res, _) = viewModel.openSandboxEngine.executeCode(id, cmd)
                            actionFeedback = res
                        }
                    )
                    5 -> FrameworksHubSection(
                        agents = frameworkAgents,
                        memories = frameworkMemories,
                        onOptimize = {
                            actionFeedback = viewModel.frameworksHubEngine.optimizePrompts("High-throughput microservices gRPC pipeline")
                        },
                        onSimulate = {
                            actionFeedback = viewModel.frameworksHubEngine.simulateTinyTroupe("Enterprise adoption of 14 shapes & bwrap sandbox")
                        }
                    )
                    6 -> PenechoCanvasSection(
                        canvases = penechoCanvases,
                        elements = penechoElements,
                        onAddElement = { type, content ->
                            viewModel.penechoCanvasEngine.addElement(type, content)
                            actionFeedback = "Elemento $type agregado al canvas."
                        },
                        onExport = { fmt ->
                            actionFeedback = viewModel.penechoCanvasEngine.exportCanvas("CNV-001", fmt)
                        }
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 1. THE ARCHITECT v2.5 UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun ArchitectSection(
    blueprints: List<ArchitectBlueprintEntity>,
    shapes: List<ArchitectShape>,
    phases: List<ArchitectPhase>,
    sections20: List<String>,
    onAdvancePhase: (String) -> Unit,
    onAudit: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Blueprints & Gates") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("14 Shapes Grid") })
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("20 Secciones C4") })
        }

        when (subTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "THE ARCHITECT v2.5 — Framework Enterprise",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Contrato estricto: Do ➔ Done ➔ Verify ➔ Checkpoint. Validación por Gate 1 (Architecture Sign-Off) y Gate 2 (Production Readiness).",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                items(blueprints) { bp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bp.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "ID: ${bp.blueprintId} • Tipo: ${bp.projectType}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(bp.currentPhase, fontWeight = FontWeight.Bold) }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Gates status
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GateBadge(
                                    title = "Gate 1: Architecture",
                                    isPassed = bp.gate1SignedOff,
                                    modifier = Modifier.weight(1f)
                                )
                                GateBadge(
                                    title = "Gate 2: Production",
                                    isPassed = bp.gate2SignedOff,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Checkpoint: ${bp.lastCheckpointSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onAdvancePhase(bp.blueprintId) },
                                    modifier = Modifier.weight(1f).testTag("architect_advance_button")
                                ) {
                                    Icon(Icons.Default.SkipNext, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Avanzar Fase")
                                }
                                OutlinedButton(
                                    onClick = { onAudit(bp.blueprintId) },
                                    modifier = Modifier.weight(1f).testTag("architect_audit_button")
                                ) {
                                    Icon(Icons.Default.Verified, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Auditar (Score)")
                                }
                            }
                        }
                    }
                }
            }

            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "14 Architectural Shapes Formales",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                items(shapes) { shape ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(shape.id.takeLast(2), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(shape.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("(${shape.patternType})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(shape.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            2 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "20 Secciones de Blueprint C4 & SLOs",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                items(sections20) { sec ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(sec, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GateBadge(title: String, isPassed: Boolean, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isPassed) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isPassed) Icons.Default.CheckCircle else Icons.Default.HourglassEmpty,
                contentDescription = null,
                tint = if (isPassed) Color(0xFF166534) else Color(0xFF92400E),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = if (isPassed) Color(0xFF166534) else Color(0xFF92400E)
                )
                Text(
                    text = if (isPassed) "FIRMADO" else "PENDIENTE",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                    color = if (isPassed) Color(0xFF166534) else Color(0xFF92400E)
                )
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 2. GITHUB ULTIMATE UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun GithubUltimateSection(
    repos: List<GithubRepoEntity>,
    prs: List<GithubPrEntity>,
    workflows: List<GithubWorkflowEntity>,
    onMergePr: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Repositorios & MCP GitHub Integration",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(repos) { repo ->
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(repo.repoId, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFEAB308), modifier = Modifier.size(16.dp))
                            Text(" ${repo.starsCount}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(repo.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Ramas: ${repo.activeBranches}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Gitingest Digest: ${repo.gitingestSummary}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Text(
                text = "Pull Requests Activos (CI & Merge Gate)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(prs) { pr ->
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${pr.prId}: ${pr.title}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        SuggestionChip(
                            onClick = {},
                            label = { Text(pr.status, fontSize = 10.sp) }
                        )
                    }
                    Text("Rama: ${pr.sourceBranch} ➔ ${pr.targetBranch}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Diff: ${pr.diffStats}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(10.dp))

                    if (pr.status == "OPEN") {
                        Button(
                            onClick = { onMergePr(pr.prId) },
                            modifier = Modifier.fillMaxWidth().testTag("github_merge_pr_button")
                        ) {
                            Icon(Icons.Default.CallMerge, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Solicitar Aprobación & Merge")
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 3. UTIM CLI UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun UtimCliSection(
    snapshots: List<UtimSnapshotEntity>,
    subagents: List<UtimSubagentEntity>,
    onExecutePlan: () -> Unit,
    onUndo: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Terminal, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "UTIM Autonomous Coding Engine",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Orquesta 5 subagentes en paralelo, indexa semántica con ChromaDB y preserva timeline con snapshots /undo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onExecutePlan,
                            modifier = Modifier.weight(1f).testTag("utim_execute_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ejecutar Plan")
                        }
                        OutlinedButton(
                            onClick = onUndo,
                            modifier = Modifier.weight(1f).testTag("utim_undo_button")
                        ) {
                            Icon(Icons.Default.Undo, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("/undo Rollback")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Enjambre de Subagentes UTIM",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(subagents) { agent ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${agent.agentId} (${agent.role})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(agent.currentTask, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${agent.tokenUsage} tkn", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        item {
            Text(
                text = "Timeline de Snapshots AST",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(snapshots) { snap ->
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(snap.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(snap.snapshotId, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                    Text(snap.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Commit: ${snap.commitHash} • ChromaDB: ${snap.chromaDbIndexHash} • Nodos AST: ${snap.totalAstNodesModified}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 4. CODEX LINUX UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun CodexLinuxSection(
    worktrees: List<CodexLinuxWorktreeEntity>,
    diffs: List<DiffBlock>,
    onSpawn: (String, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Codex Linux — Open Source Multi-Agent Worktrees",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Aislamiento estricto de agentes en ramas independientes montadas con Bubblewrap (bwrap), namespaces unshare y diffs visuales.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Text(
                text = "Worktrees Activos en Sandbox Bubblewrap",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(worktrees) { wt ->
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(wt.worktreeId, fontWeight = FontWeight.Bold)
                        Text(wt.sandboxMode, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Text("Ruta: ${wt.path}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text("Agente: ${wt.assignedAgent} • Rama: ${wt.branch}", fontSize = 11.sp)
                    Text("Estado Aislamiento: ${wt.isolationStatus}", fontSize = 11.sp, color = Color(0xFF166534))
                }
            }
        }

        item {
            Text(
                text = "Inspector de Diffs Visuales",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(diffs) { d ->
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("📄 ${d.fileName}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = d.newContent,
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 5. OPENSANDBOX UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun OpenSandboxSection(
    sandboxes: List<OpenSandboxInstanceEntity>,
    onExecute: (String, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Instancias OpenSandbox (Docker / MicroVMs)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(sandboxes) { sb ->
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(sb.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("ID: ${sb.sandboxId} • Runtime: ${sb.runtimeType}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        SuggestionChip(
                            onClick = {},
                            label = { Text(sb.status, fontSize = 10.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Límites: ${sb.memoryLimitMb}MB RAM • ${sb.cpuLimitCores} Cores • Red: ${if (sb.networkIsolated) "Aislada" else "Bridge"}", fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = Color(0xFF0F172A),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("$ ${sb.lastCommand}", color = Color(0xFF22C55E), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Text(sb.stdoutLog, color = Color(0xFFE2E8F0), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onExecute(sb.sandboxId, "pytest -v && cargo test") },
                        modifier = Modifier.fillMaxWidth().testTag("sandbox_execute_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejecutar Suite de Pruebas")
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 6. 6-REPOSITORIOS FRAMEWORKS HUB UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun FrameworksHubSection(
    agents: List<FrameworkAgentEntity>,
    memories: List<FrameworkMemoryEntity>,
    onOptimize: () -> Unit,
    onSimulate: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Hub de 6 Frameworks de Agentes y Memoria",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AutoGen • LangGraph • Mem0 • Letta • DSPy (MIPRO) • TinyTroupe",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOptimize,
                            modifier = Modifier.weight(1f).testTag("framework_optimize_button")
                        ) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DSPy Teleprompter")
                        }
                        OutlinedButton(
                            onClick = onSimulate,
                            modifier = Modifier.weight(1f).testTag("framework_simulate_button")
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Simular Personas")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Agentes y Motores de Estado",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(agents) { ag ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ag.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        SuggestionChip(onClick = {}, label = { Text(ag.framework, fontSize = 10.sp) })
                    }
                    Text(ag.personaRole, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Score de Razonamiento: ${(ag.promptScore * 100).toInt()}% • Teleprompter: ${if (ag.teleprompterOptimized) "✅ Optimizado" else "Estándar"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Text(
                text = "Memorias Persistentes (Mem0 & Letta Core Blocks)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(memories) { m ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("[${m.framework}] ${m.key}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text("${m.memoryType} (${(m.relevanceScore * 100).toInt()}%)", fontSize = 10.sp)
                    }
                    Text(m.value, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 7. PENECHO SMART CANVAS UI SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun PenechoCanvasSection(
    canvases: List<PenechoCanvasEntity>,
    elements: List<PenechoElementEntity>,
    onAddElement: (String, String) -> Unit,
    onExport: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Penecho — Smart Visual Canvas Multimodal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Lienzo de dibujo libre, fórmulas matemáticas LaTeX y diagramas de arquitectura Mermaid exportables a PNG/SVG/JSON.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onAddElement("MERMAID_DIAGRAM", "graph LR\nA[Cliente] --> B[API Gateway]\nB --> C[Microservicios]")
                            },
                            modifier = Modifier.weight(1f).testTag("canvas_add_diagram_button")
                        ) {
                            Icon(Icons.Default.Schema, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+ Diagrama")
                        }
                        OutlinedButton(
                            onClick = { onExport("MERMAID") },
                            modifier = Modifier.weight(1f).testTag("canvas_export_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exportar")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Elementos Renderizados en el Lienzo",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        items(elements) { el ->
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${el.elementId} (${el.elementType})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3B82F6))
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = el.contentData,
                            color = Color(0xFF38BDF8),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
