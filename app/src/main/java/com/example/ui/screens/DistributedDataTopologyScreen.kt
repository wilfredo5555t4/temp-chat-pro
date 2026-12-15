package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.local.LiveMigrationJobEntity
import com.example.data.local.ShardGroupEntity
import com.example.data.local.TableTopologyEntity
import com.example.engine.QueryRoutingResult
import com.example.engine.ShardStrategy
import com.example.ui.ImperialChatViewModel

enum class TopologyTab(val title: String, val icon: String) {
    QUERY_ROUTER("Enrutador", "🧭"),
    SHARD_GROUPS("Grupos Hex", "🗄️"),
    HIERARCHY_TABLES("Jerarquía", "🏛️"),
    LIVE_MIGRATION("Migración", "🚀"),
    JSON_CONFIG("Config JSON", "📋")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributedDataTopologyScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topologyConfig by viewModel.topologyConfig.collectAsState()
    val shardGroups by viewModel.shardGroups.collectAsState()
    val tableTopologies by viewModel.tableTopologies.collectAsState()
    val migrationJobs by viewModel.migrationJobs.collectAsState()
    val lastRoutingResult by viewModel.lastRoutingResult.collectAsState()

    var selectedTab by remember { mutableStateOf(TopologyTab.QUERY_ROUTER) }
    var sqlInput by remember { mutableStateOf("SELECT * FROM users WHERE user_id = 'usr_98124'") }
    var customRoutingResult by remember { mutableStateOf<QueryRoutingResult?>(null) }

    // Resharding Form State
    var selectedMigrateTable by remember { mutableStateOf("users") }
    var selectedTargetStrategy by remember { mutableStateOf(ShardStrategy.HASH_XXHASH64) }
    var targetShardKeyInput by remember { mutableStateOf("tenant_id") }
    var lastExecutedMigration by remember { mutableStateOf<LiveMigrationJobEntity?>(null) }

    val isClusterConnected = topologyConfig?.isRealClusterConnected ?: true

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Topología de Datos Distribuidos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isClusterConnected) Color(0xFF00C853).copy(alpha = 0.2f) else MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        viewModel.toggleClusterConnection(!isClusterConnected)
                                    }
                                    .testTag("toggle_cluster_connection_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isClusterConnected) Color(0xFF00C853) else MaterialTheme.colorScheme.error)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isClusterConnected) "🟢 PostgreSQL Activo" else "⚪ Inactivo (Local)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isClusterConnected) Color(0xFF00E676) else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Neki-PlanetScale Architecture // Sharded PostgreSQL 16 + Qdrant/Morphik Mesh",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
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
            TopologyMetricsRibbon(
                isClusterConnected = isClusterConnected,
                shardGroups = shardGroups,
                tableCount = tableTopologies.size
            )

            // TABS ROW
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                edgePadding = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                TopologyTab.values().forEach { tab ->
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

            // TAB CONTENT
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    TopologyTab.QUERY_ROUTER -> {
                        QueryRouterTabContent(
                            sqlInput = sqlInput,
                            onSqlInputChange = { sqlInput = it },
                            onExecuteRoute = { query ->
                                val res = viewModel.routeDistributedQuery(query)
                                customRoutingResult = res
                            },
                            currentResult = customRoutingResult ?: lastRoutingResult,
                            isClusterConnected = isClusterConnected
                        )
                    }
                    TopologyTab.SHARD_GROUPS -> {
                        ShardGroupsTabContent(shardGroups = shardGroups)
                    }
                    TopologyTab.HIERARCHY_TABLES -> {
                        HierarchyTablesTabContent(tableTopologies = tableTopologies)
                    }
                    TopologyTab.LIVE_MIGRATION -> {
                        LiveMigrationTabContent(
                            tableTopologies = tableTopologies,
                            migrationJobs = migrationJobs,
                            selectedTable = selectedMigrateTable,
                            onSelectTable = { selectedMigrateTable = it },
                            selectedStrategy = selectedTargetStrategy,
                            onSelectStrategy = { selectedTargetStrategy = it },
                            shardKey = targetShardKeyInput,
                            onShardKeyChange = { targetShardKeyInput = it },
                            lastExecutedMigration = lastExecutedMigration,
                            onExecuteMigration = { table, strat, key ->
                                val job = viewModel.startTableMigration(table, strat, key)
                                lastExecutedMigration = job
                            }
                        )
                    }
                    TopologyTab.JSON_CONFIG -> {
                        JsonConfigTabContent(
                            topologyConfig = topologyConfig,
                            shardGroups = shardGroups,
                            tables = tableTopologies
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// COMPONENTES DE VISTA (TAB VIEWS)
// ─────────────────────────────────────────────────────────────

@Composable
fun TopologyMetricsRibbon(
    isClusterConnected: Boolean,
    shardGroups: List<ShardGroupEntity>,
    tableCount: Int
) {
    val totalRecords = shardGroups.sumOf { it.totalRecords }
    val totalQps = shardGroups.sumOf { it.qpsThroughput }
    val totalMb = shardGroups.sumOf { it.storageBytesMb }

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
            MetricChip(label = "SHARDS", value = "${shardGroups.size * 4} (${shardGroups.size} Grupos)", color = MaterialTheme.colorScheme.primary)
            MetricChip(label = "REGISTROS", value = String.format("%,d", totalRecords), color = MaterialTheme.colorScheme.secondary)
            MetricChip(label = "THROUGHPUT", value = "⚡ ${String.format("%,.0f", totalQps)} QPS", color = Color(0xFF00E676))
            MetricChip(label = "STORAGE", value = "${String.format("%.1f", totalMb)} MB", color = MaterialTheme.colorScheme.tertiary)
            MetricChip(label = "TABLAS", value = "$tableCount Particionadas", color = MaterialTheme.colorScheme.primary)
            MetricChip(label = "QDRANT VECTORS", value = "1536-D Sharded", color = Color(0xFFFF9100))
            MetricChip(label = "MORPHIK GRAPH", value = "Distributed Subgraphs", color = Color(0xFF00B0FF))
        }
    }
}

@Composable
fun MetricChip(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 1: ENRUTADOR DE CONSULTAS
// ─────────────────────────────────────────────────────────────

@Composable
fun QueryRouterTabContent(
    sqlInput: String,
    onSqlInputChange: (String) -> Unit,
    onExecuteRoute: (String) -> Unit,
    currentResult: QueryRoutingResult?,
    isClusterConnected: Boolean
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
                    text = "🧭 Simulador de Enrutamiento Inteligente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Escribe una sentencia SQL (SELECT/INSERT/UPDATE) o una clave de fragmento (ej. usr_102, tenant_corp_5). El enrutador calculará el hash xxHash64, resolverá el rango hexadecimal [0000-FFFF] y determinará el nodo réplica o scatter-gather.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = sqlInput,
                    onValueChange = onSqlInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sql_router_input_field"),
                    label = { Text("Sentencia SQL o Shard Key") },
                    placeholder = { Text("SELECT * FROM users WHERE user_id = 'usr_8899'") },
                    trailingIcon = {
                        IconButton(
                            onClick = { onExecuteRoute(sqlInput) },
                            modifier = Modifier.testTag("btn_execute_route")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Enrutar", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                )

                // Quick presets
                Text("Ejemplos rápidos:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SuggestionChip(
                        onClick = {
                            val q = "SELECT * FROM users WHERE user_id = 'usr_98124'"
                            onSqlInputChange(q)
                            onExecuteRoute(q)
                        },
                        label = { Text("Point Query: users (usr_98124)") }
                    )
                    SuggestionChip(
                        onClick = {
                            val q = "INSERT INTO orders (order_id, tenant_id, amount) VALUES ('ord_771', 'tenant_05', 450.0)"
                            onSqlInputChange(q)
                            onExecuteRoute(q)
                        },
                        label = { Text("Insert Order: tenant_05") }
                    )
                    SuggestionChip(
                        onClick = {
                            val q = "SELECT count(*) FROM users WHERE status = 'ACTIVE'"
                            onSqlInputChange(q)
                            onExecuteRoute(q)
                        },
                        label = { Text("Scatter-Gather (Cross-Shard)") }
                    )
                    SuggestionChip(
                        onClick = {
                            val q = "SELECT * FROM knowledge_vectors WHERE doc_id = 'doc_ai_systems_2026'"
                            onSqlInputChange(q)
                            onExecuteRoute(q)
                        },
                        label = { Text("Vector RAG Shard") }
                    )
                }
            }
        }

        // RESULT CARD
        if (currentResult != null) {
            val res = currentResult
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (res.isScatterGather) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("routing_result_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (res.isScatterGather) "⚠️ RUTA MULTI-SHARD (SCATTER-GATHER)" else "🎯 RUTA DIRECTA (SINGLE SHARD)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (res.isScatterGather) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "⚡ ${res.routingLatencyUs} µs",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E676)
                            )
                        }
                    }

                    HorizontalDivider()

                    // Plan details
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DetailBadge(title = "TABLA", value = res.identifiedTable, modifier = Modifier.weight(1f))
                        DetailBadge(title = "CLAVE", value = res.shardKeyValue ?: "N/A (Multi-Key)", modifier = Modifier.weight(1f))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DetailBadge(title = "ESTRATEGIA", value = res.strategyUsed.displayName, modifier = Modifier.weight(1f))
                        DetailBadge(title = "HEX HASH", value = if (res.isScatterGather) "SCATTER (ALL)" else "0x${res.calculatedHexHash}", modifier = Modifier.weight(1f))
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DetailBadge(title = "RANGO HEX DESTINO", value = "[${res.targetHexRange}]", modifier = Modifier.weight(1f))
                        DetailBadge(title = "GRUPO DE SHARD", value = res.targetShardGroupId, modifier = Modifier.weight(1f))
                    }

                    DetailBadge(
                        title = "NODO POSTGRESQL (${res.nodeRole})",
                        value = res.targetHost,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Distributed Vector & Graph Integration
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🧠 Integración de Vectores & Grafos Distribuidos:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("• Qdrant Vector Segment: ${res.qdrantDistributedSegment}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF9100), fontFamily = FontFamily.Monospace)
                            Text("• Morphik Relational Subgrafo: ${res.morphikGraphClusterNode}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF00B0FF), fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Execution Plan Code
                    Text("Detalle de Ejecución:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        color = Color(0xFF121212),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = res.executionPlanSummary,
                            color = Color(0xFF00E676),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailBadge(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 2: GRUPOS DE FRAGMENTOS (SHARD GROUPS)
// ─────────────────────────────────────────────────────────────

@Composable
fun ShardGroupsTabContent(shardGroups: List<ShardGroupEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "🗄️ Particionamiento en Espacio Hexadecimal [0000 - FFFF]",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Inspirado en Vitess/PlanetScale Neki. Cada grupo cubre un rango continuo de 16-bit del hash. Almacenan réplicas síncronas en distintas zonas y sincronizan vectores con particiones de Qdrant.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(shardGroups) { group ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shard_group_card_${group.shardGroupId}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "[${group.hexRangeStart} - ${group.hexRangeEnd}]",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(group.shardGroupId, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF00C853).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "🟢 ${group.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PRIMARIO (WRITER)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text(group.primaryHost, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LAG REPLICACIÓN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text("${group.replicationLagMs} ms", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("REGISTROS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text(String.format("%,d", group.totalRecords), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("STORAGE / QPS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text("${group.storageBytesMb} MB • ⚡ ${group.qpsThroughput} QPS", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Vector & Graph nodes
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Qdrant: ${String.format("%,d", group.qdrantVectorPointCount)} vectores", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF9100))
                            Text("Morphik: ${group.morphikNodesCount} nodos grafo", style = MaterialTheme.typography.bodySmall, color = Color(0xFF00B0FF))
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 3: JERARQUÍA & TABLAS
// ─────────────────────────────────────────────────────────────

@Composable
fun HierarchyTablesTabContent(tableTopologies: List<TableTopologyEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🏛️ Jerarquía de Distribución",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tabla ➜ Esquema (public) ➜ Base de Datos (imperial_enterprise_db) ➜ Clúster (imperial-pg-distributed-mesh)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Las tablas con el mismo 'Colocation Group' comparten particionado y clave de enrutamiento para permitir JOINs locales en cada fragmento sin coste de red.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(tableTopologies) { table ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("table_topology_card_${table.tableName}")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📋 ${table.tableName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = table.shardStrategy,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Text(
                        text = "Ruta: ${table.databaseName}.${table.schemaName}.${table.tableName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily.Monospace
                    )

                    HorizontalDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SHARD KEY COLUMN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text(table.shardKeyColumn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("GRUPO COLOCACIÓN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text(table.colocationGroup, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("VECTOR BINDING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text(table.vectorBindingColumn, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF9100), fontFamily = FontFamily.Monospace)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ESTADO / SHARDS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            Text("✅ ${table.status} (${table.activeShardsCount} shards)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (table.ddlDefinition.isNotBlank()) {
                        Surface(
                            color = Color(0xFF121212),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = table.ddlDefinition,
                                color = Color(0xFF81D4FA),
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
}

// ─────────────────────────────────────────────────────────────
// TAB 4: MIGRACIÓN EN VIVO (LIVE RESHARDING)
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveMigrationTabContent(
    tableTopologies: List<TableTopologyEntity>,
    migrationJobs: List<LiveMigrationJobEntity>,
    selectedTable: String,
    onSelectTable: (String) -> Unit,
    selectedStrategy: ShardStrategy,
    onSelectStrategy: (ShardStrategy) -> Unit,
    shardKey: String,
    onShardKeyChange: (String) -> Unit,
    lastExecutedMigration: LiveMigrationJobEntity?,
    onExecuteMigration: (String, ShardStrategy, String) -> Unit
) {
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
                    text = "🚀 Re-sharding & Migración en Vivo (Zero-Downtime)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Permite cambiar la estrategia de fragmentación (Hash, Módulo, Rango) o la columna de clave de fragmento en caliente, utilizando CDC dual-writing y validación de corte sin interrumpir el tráfico.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Select Table
                Text("Seleccionar Tabla:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tableTopologies.forEach { t ->
                        FilterChip(
                            selected = selectedTable == t.tableName,
                            onClick = { onSelectTable(t.tableName) },
                            label = { Text(t.tableName) },
                            modifier = Modifier.testTag("filter_chip_table_${t.tableName}")
                        )
                    }
                }

                // Select Strategy
                Text("Estrategia Destino:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShardStrategy.values().forEach { s ->
                        FilterChip(
                            selected = selectedStrategy == s,
                            onClick = { onSelectStrategy(s) },
                            label = { Text(s.displayName) },
                            modifier = Modifier.testTag("filter_chip_strat_${s.name.lowercase()}")
                        )
                    }
                }

                // Shard Key
                OutlinedTextField(
                    value = shardKey,
                    onValueChange = onShardKeyChange,
                    label = { Text("Nueva Clave de Fragmento (Shard Key Column)") },
                    placeholder = { Text("tenant_id o user_id") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_shard_key_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        onExecuteMigration(selectedTable, selectedStrategy, shardKey)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_start_live_migration"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ejecutar Migración en Vivo (Zero-Downtime Cutover)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CURRENT / LAST EXECUTED JOB
        val activeJob = lastExecutedMigration ?: migrationJobs.firstOrNull()
        if (activeJob != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📋 Trabajo: ${activeJob.jobId}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF00C853).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "🟢 ${activeJob.status}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E676),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { activeJob.progressPct / 100f },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Registros: ${String.format("%,d", activeJob.recordsCopied)} / ${String.format("%,d", activeJob.totalRecords)}", style = MaterialTheme.typography.bodySmall)
                        Text("Dual-write lag: ${activeJob.dualWriteLagMs} ms", style = MaterialTheme.typography.bodySmall, color = Color(0xFF00E676))
                    }

                    Surface(
                        color = Color(0xFF121212),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = activeJob.logsSummary,
                            color = Color(0xFF00E676),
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

// ─────────────────────────────────────────────────────────────
// TAB 5: CONFIGURACIÓN JSON (PLANETSCALE SPEC)
// ─────────────────────────────────────────────────────────────

@Composable
fun JsonConfigTabContent(
    topologyConfig: com.example.data.local.DistributedTopologyConfigEntity?,
    shardGroups: List<ShardGroupEntity>,
    tables: List<TableTopologyEntity>
) {
    val jsonContent = topologyConfig?.globalTopologyJson ?: """
    {
      "cluster": {
        "name": "imperial-pg-distributed-mesh",
        "engine": "PostgreSQL 16 Enterprise Sharded",
        "sharding_model": "Neki-PlanetScale Architecture"
      }
    }
    """.trimIndent()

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
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "📋 Especificación de Topología JSON (PlanetScale Spec)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Configuración declarativa de índices de fragmento, grupos de partición, colocation groups y colecciones vectoriales distribuidas de Qdrant.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            color = Color(0xFF121212),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = jsonContent,
                color = Color(0xFF80D8FF),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(16.dp)
                    .testTag("topology_json_view")
            )
        }
    }
}
