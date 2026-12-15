package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GithubWorkflowAuditEntity
import com.example.data.local.WorkflowSecurityIssueEntity
import com.example.engine.WorkflowAuditReport
import com.example.ui.ImperialChatViewModel

enum class GithubSecurityTab(val title: String, val icon: String) {
    SCANNER("Escáner & Fix", "🛡️"),
    ISSUES("Vulnerabilidades", "🚨"),
    PERMISSIONS_MATRIX("Permisos & Secretos", "🔒"),
    WORKFLOWS_LIST("Historial", "📋")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GithubSecurityAuditScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val audits by viewModel.workflowAudits.collectAsState()
    val allIssues by viewModel.workflowIssues.collectAsState()
    val lastReport by viewModel.lastWorkflowAuditReport.collectAsState()

    var selectedTab by remember { mutableStateOf(GithubSecurityTab.SCANNER) }

    // Scanner state
    var workflowPathInput by remember { mutableStateOf(".github/workflows/ci.yml") }
    var workflowNameInput by remember { mutableStateOf("CI/CD Pipeline") }
    var yamlInput by remember {
        mutableStateOf(
            """
            name: Issue Auto Notifier
            on:
              issues:
                types: [opened, edited]
              pull_request_target:
                types: [opened]

            jobs:
              notify:
                runs-on: ubuntu-latest
                steps:
                  - uses: actions/checkout@v3
                    with:
                      ref: ${'$'}{{ github.event.pull_request.head.sha }}
                  - name: Log issue details
                    run: |
                      echo "Issue Title: ${'$'}{{ github.event.issue.title }}"
                      echo "Issue Body: ${'$'}{{ github.event.issue.body }}"
                      echo "Secret API Key: ${'$'}{{ secrets.NOTIFICATION_API_KEY }}"
                  - name: Run user command
                    run: |
                      echo "Processing PR from ${'$'}{{ github.head_ref }}"
                      bash -c "echo PR by ${'$'}{{ github.event.pull_request.user.login }}"
            """.trimIndent()
        )
    }

    var activeReport by remember { mutableStateOf<WorkflowAuditReport?>(null) }
    var selectedIssueFilter by remember { mutableStateOf("ALL") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Seguridad GitHub Actions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF00C853).copy(alpha = 0.2f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF00C853))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "DevSecOps Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E676)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Auditoría de inyección de comandos, pull_request_target y mínimos permisos",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // METRICS RIBBON
            GhMetricsRibbon(audits = audits, issues = allIssues)

            // TABS
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                GithubSecurityTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text("${tab.icon} ${tab.title}", fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal)
                        },
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                    )
                }
            }

            // CONTENT
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    GithubSecurityTab.SCANNER -> {
                        GhScannerTabContent(
                            path = workflowPathInput,
                            onPathChange = { workflowPathInput = it },
                            name = workflowNameInput,
                            onNameChange = { workflowNameInput = it },
                            yaml = yamlInput,
                            onYamlChange = { yamlInput = it },
                            onAudit = { p, n, y ->
                                val rep = viewModel.auditWorkflow(p, n, y)
                                activeReport = rep
                            },
                            currentReport = activeReport ?: lastReport,
                            onSelectPreset = { p, n, y ->
                                workflowPathInput = p
                                workflowNameInput = n
                                yamlInput = y
                                val rep = viewModel.auditWorkflow(p, n, y)
                                activeReport = rep
                            }
                        )
                    }
                    GithubSecurityTab.ISSUES -> {
                        GhIssuesTabContent(
                            issues = allIssues,
                            selectedFilter = selectedIssueFilter,
                            onFilterChange = { selectedIssueFilter = it }
                        )
                    }
                    GithubSecurityTab.PERMISSIONS_MATRIX -> {
                        GhPermissionsMatrixTabContent()
                    }
                    GithubSecurityTab.WORKFLOWS_LIST -> {
                        GhWorkflowsListTabContent(
                            audits = audits,
                            onSelectAudit = { audit ->
                                workflowPathInput = audit.workflowPath
                                workflowNameInput = audit.workflowName
                                yamlInput = audit.contentRaw
                                val rep = viewModel.auditWorkflow(audit.workflowPath, audit.workflowName, audit.contentRaw)
                                activeReport = rep
                                selectedTab = GithubSecurityTab.SCANNER
                            }
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// METRICS RIBBON
// ─────────────────────────────────────────────────────────────

@Composable
fun GhMetricsRibbon(audits: List<GithubWorkflowAuditEntity>, issues: List<WorkflowSecurityIssueEntity>) {
    val criticalCount = issues.count { it.severity == "CRITICAL" }
    val injectionCount = issues.count { it.issueType == "COMMAND_INJECTION" }
    val secretCount = issues.count { it.issueType == "EXPOSED_SECRET" }
    val permCount = issues.count { it.issueType == "EXCESSIVE_PERMISSIONS" }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GhMetricChip(label = "WORKFLOWS", value = "${audits.size} Auditados", color = MaterialTheme.colorScheme.primary)
            GhMetricChip(label = "CRÍTICOS", value = "$criticalCount Hallazgos", color = if (criticalCount > 0) MaterialTheme.colorScheme.error else Color(0xFF00E676))
            GhMetricChip(label = "INYECCIÓN COMANDO", value = "$injectionCount Riesgos", color = Color(0xFFFF9100))
            GhMetricChip(label = "SECRETOS LOG", value = "$secretCount Fugas", color = Color(0xFFFF5252))
            GhMetricChip(label = "PERMISOS TOKEN", value = "$permCount Excesivos", color = Color(0xFF00B0FF))
        }
    }
}

@Composable
fun GhMetricChip(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 1: SCANNER & FIX
// ─────────────────────────────────────────────────────────────

@Composable
fun GhScannerTabContent(
    path: String,
    onPathChange: (String) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    yaml: String,
    onYamlChange: (String) -> Unit,
    onAudit: (String, String, String) -> Unit,
    currentReport: WorkflowAuditReport?,
    onSelectPreset: (String, String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "🔍 Escáner Estático de Vulnerabilidades (.yml)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pega o selecciona un workflow de GitHub Actions. El motor analizará inyecciones de comandos en 'run:', uso de pull_request_target sin checkout seguro, fugas de secretos y permisos excesivos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Presets
                Text("Plantillas de prueba:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SuggestionChip(
                        onClick = {
                            onSelectPreset(
                                ".github/workflows/issue-notifier.yml",
                                "Issue & PR Auto Notifier",
                                """
                                name: Issue Auto Notifier
                                on:
                                  issues:
                                    types: [opened, edited]
                                  pull_request_target:
                                    types: [opened]

                                jobs:
                                  notify:
                                    runs-on: ubuntu-latest
                                    steps:
                                      - uses: actions/checkout@v3
                                        with:
                                          ref: ${'$'}{{ github.event.pull_request.head.sha }}
                                      - name: Log issue details
                                        run: |
                                          echo "Issue Title: ${'$'}{{ github.event.issue.title }}"
                                          echo "Issue Body: ${'$'}{{ github.event.issue.body }}"
                                          echo "Secret API Key: ${'$'}{{ secrets.NOTIFICATION_API_KEY }}"
                                      - name: Run user command
                                        run: |
                                          echo "Processing PR from ${'$'}{{ github.head_ref }}"
                                          bash -c "echo PR by ${'$'}{{ github.event.pull_request.user.login }}"
                                """.trimIndent()
                            )
                        },
                        label = { Text("🚨 Vulnerable: Issue & PR (Injection + Secrets)") }
                    )

                    SuggestionChip(
                        onClick = {
                            onSelectPreset(
                                ".github/workflows/ci-writeall.yml",
                                "CI Write-All Excessive Perms",
                                """
                                name: CI Pipeline
                                on: [push, pull_request]
                                permissions: write-all

                                jobs:
                                  build:
                                    runs-on: ubuntu-latest
                                    steps:
                                      - uses: actions/checkout@v4
                                      - name: Build
                                        run: |
                                          echo "Building for branch: ${'$'}{{ github.ref_name }}"
                                          ./gradlew assembleDebug
                                """.trimIndent()
                            )
                        },
                        label = { Text("⚠️ Excesivo: write-all GITHUB_TOKEN") }
                    )

                    SuggestionChip(
                        onClick = {
                            onSelectPreset(
                                ".github/workflows/secure-hardened.yml",
                                "Hardened Release Pipeline",
                                """
                                name: Hardened Release Pipeline
                                on:
                                  push:
                                    tags: ['v*']

                                permissions:
                                  contents: read

                                jobs:
                                  release:
                                    runs-on: ubuntu-latest
                                    permissions:
                                      contents: write
                                    steps:
                                      - uses: actions/checkout@b4ffde65f46336ab88eb53be808477a3936bae11
                                      - name: Publish Release
                                        env:
                                          TAG_NAME: ${'$'}{{ github.ref_name }}
                                          GITHUB_TOKEN: ${'$'}{{ secrets.GITHUB_TOKEN }}
                                        run: |
                                          gh release create "${'$'}TAG_NAME" --generate-notes
                                """.trimIndent()
                            )
                        },
                        label = { Text("✅ Seguro: Least Privilege + Pin SHA") }
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = path,
                        onValueChange = onPathChange,
                        label = { Text("Ruta del Archivo") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Nombre del Workflow") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = yaml,
                    onValueChange = onYamlChange,
                    label = { Text("Contenido YAML de GitHub Actions") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .testTag("yaml_input_field"),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                )

                Button(
                    onClick = { onAudit(path, name, yaml) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_audit_workflow"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auditar y Sanear Workflow", fontWeight = FontWeight.Bold)
                }
            }
        }

        // AUDIT RESULTS & REMEDIATION
        if (currentReport != null) {
            val rep = currentReport
            val riskColor = when (rep.riskLevel) {
                "CRITICAL" -> MaterialTheme.colorScheme.error
                "HIGH" -> Color(0xFFFF9100)
                "MEDIUM" -> Color(0xFFFFD600)
                "LOW" -> Color(0xFF00B0FF)
                else -> Color(0xFF00E676)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("audit_report_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🛡️ Resultado de Auditoría",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(rep.workflowPath, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = riskColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "RIESGO: ${rep.riskLevel} (${rep.riskScore}/100)",
                                color = riskColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    HorizontalDivider()

                    // Issues summary
                    if (rep.issues.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF00C853).copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00E676))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("¡Excelente! Este workflow cumple con las directrices de seguridad de GitHub Actions.", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        Text(
                            text = "🚨 Vulnerabilidades Identificadas (${rep.issues.size}):",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        rep.issues.forEach { issue ->
                            val sevColor = when (issue.severity) {
                                "CRITICAL" -> MaterialTheme.colorScheme.error
                                "HIGH" -> Color(0xFFFF9100)
                                "MEDIUM" -> Color(0xFFFFD600)
                                else -> Color(0xFF00B0FF)
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "• ${issue.issueType}",
                                            fontWeight = FontWeight.Bold,
                                            color = sevColor,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "Línea ${issue.lineNumber} [${issue.severity}]",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        color = Color(0xFF121212),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = issue.codeSnippet,
                                            color = Color(0xFFFF5252),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }

                                    Text(
                                        text = issue.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = "💡 Remedio: ${issue.remediation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF00E676)
                                    )

                                    if (issue.suggestedEnvReplacement.isNotBlank()) {
                                        Surface(
                                            color = Color(0xFF1A237E).copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Reemplazo con env:\n" + issue.suggestedEnvReplacement,
                                                color = Color(0xFF80D8FF),
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // SANEADO AUTOMÁTICO
                    Text(
                        text = "✨ YAML Saneado & Refactorizado:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        color = Color(0xFF121212),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = rep.sanitizedYaml,
                            color = Color(0xFF81D4FA),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .padding(12.dp)
                                .testTag("sanitized_yaml_output")
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 2: ISSUES LIST
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GhIssuesTabContent(
    issues: List<WorkflowSecurityIssueEntity>,
    selectedFilter: String,
    onFilterChange: (String) -> Unit
) {
    val filters = listOf("ALL", "CRITICAL", "COMMAND_INJECTION", "EXPOSED_SECRET", "EXCESSIVE_PERMISSIONS", "UNTRUSTED_PR_TARGET")

    val filtered = when (selectedFilter) {
        "ALL" -> issues
        "CRITICAL" -> issues.filter { it.severity == "CRITICAL" }
        else -> issues.filter { it.issueType == selectedFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "🚨 Registro Global de Vulnerabilidades en CI/CD",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Filtra los hallazgos por severidad o categoría de amenaza para aplicar parches inmediatos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = { onFilterChange(f) },
                        label = { Text(f) },
                        modifier = Modifier.testTag("filter_issue_$f")
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No hay vulnerabilidades en esta categoría.",
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        items(filtered) { issue ->
            val sevColor = when (issue.severity) {
                "CRITICAL" -> MaterialTheme.colorScheme.error
                "HIGH" -> Color(0xFFFF9100)
                "MEDIUM" -> Color(0xFFFFD600)
                else -> Color(0xFF00B0FF)
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = issue.issueType,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = sevColor
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = sevColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "${issue.severity} • Línea ${issue.lineNumber}",
                                color = sevColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text("Workflow: ${issue.workflowId}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Surface(
                        color = Color(0xFF121212),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = issue.codeSnippet,
                            color = Color(0xFFFF5252),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Text(issue.description, style = MaterialTheme.typography.bodySmall)
                    Text("💡 Remedio: ${issue.remediation}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 3: PERMISSIONS & SECRETS MATRIX
// ─────────────────────────────────────────────────────────────

@Composable
fun GhPermissionsMatrixTabContent() {
    var contentsPerm by remember { mutableStateOf("read") }
    var issuesPerm by remember { mutableStateOf("none") }
    var pullRequestsPerm by remember { mutableStateOf("none") }
    var packagesPerm by remember { mutableStateOf("none") }
    var idTokenPerm by remember { mutableStateOf("none") }

    val generatedYaml = buildString {
        appendLine("permissions:")
        if (contentsPerm != "none") appendLine("  contents: $contentsPerm")
        if (issuesPerm != "none") appendLine("  issues: $issuesPerm")
        if (pullRequestsPerm != "none") appendLine("  pull-requests: $pullRequestsPerm")
        if (packagesPerm != "none") appendLine("  packages: $packagesPerm")
        if (idTokenPerm != "none") appendLine("  id-token: $idTokenPerm # Requerido para OIDC AWS/GCP/Vault")
        if (contentsPerm == "none" && issuesPerm == "none" && pullRequestsPerm == "none" && packagesPerm == "none" && idTokenPerm == "none") {
            appendLine("  contents: read # Mínimo recomendado")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "🔒 Generador de Permisos Mínimos (Least-Privilege)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Evita dar 'write-all' o permisos globales no acotados. Configura scopes granulares por trabajo para reducir el radio de explosión ante dependencias comprometidas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Scope Selectors
                PermSelectorRow("contents (Código)", contentsPerm) { contentsPerm = it }
                PermSelectorRow("issues (Tickets)", issuesPerm) { issuesPerm = it }
                PermSelectorRow("pull-requests (Comentarios en PR)", pullRequestsPerm) { pullRequestsPerm = it }
                PermSelectorRow("packages (GitHub Packages)", packagesPerm) { packagesPerm = it }
                PermSelectorRow("id-token (OIDC Cloud Auth)", idTokenPerm) { idTokenPerm = it }
            }
        }

        // Generated Permissions Block
        Text("Bloque YAML Generado:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Surface(
            color = Color(0xFF121212),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = generatedYaml,
                color = Color(0xFF00E676),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                modifier = Modifier.padding(16.dp)
            )
        }

        // Secrets best practices card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "🛡️ Reglas de Oro para Secretos en GitHub Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("1. **Nunca imprimas secretos:** Evita `echo \${{ secrets.API_KEY }}` o `cat credentials.json`.", style = MaterialTheme.typography.bodySmall)
                Text("2. **Usa variables de entorno:** Asigna en `env:` a nivel de paso para evitar inyección en scripts.", style = MaterialTheme.typography.bodySmall)
                Text("3. **Autenticación OIDC:** Prefiere `id-token: write` con Workload Identity Federation (GCP/AWS/Azure) en lugar de tokens estáticos de larga duración.", style = MaterialTheme.typography.bodySmall)
                Text("4. **Protección en pull_request_target:** Nunca combines `pull_request_target` con `actions/checkout` del head no confiable si el trabajo accede a secretos.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun PermSelectorRow(label: String, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("none", "read", "write").forEach { option ->
                val isSel = selected == option
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(option) }
                ) {
                    Text(
                        text = option,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 4: WORKFLOWS LIST
// ─────────────────────────────────────────────────────────────

@Composable
fun GhWorkflowsListTabContent(
    audits: List<GithubWorkflowAuditEntity>,
    onSelectAudit: (GithubWorkflowAuditEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "📋 Flujos de Trabajo Auditados en el Repositorio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Toca cualquier flujo para inspeccionarlo en el editor y aplicar las correcciones automáticas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(audits) { audit ->
            val riskColor = when (audit.riskLevel) {
                "CRITICAL" -> MaterialTheme.colorScheme.error
                "HIGH" -> Color(0xFFFF9100)
                "MEDIUM" -> Color(0xFFFFD600)
                "LOW" -> Color(0xFF00B0FF)
                else -> Color(0xFF00E676)
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectAudit(audit) }
                    .testTag("workflow_audit_item_${audit.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = audit.workflowName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = riskColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${audit.riskLevel} (${audit.riskScore}/100)",
                                color = riskColor,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text("Ruta: ${audit.workflowPath}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vulnerabilidades: ${audit.issuesFoundCount}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("• Inyección: ${if (audit.hasInjectionVulnerability) "❌" else "✅"}", style = MaterialTheme.typography.bodySmall)
                        Text("• Secretos: ${if (audit.hasSecretExposure) "❌" else "✅"}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
