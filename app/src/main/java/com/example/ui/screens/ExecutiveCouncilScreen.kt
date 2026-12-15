package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExecutiveMemberEntity
import com.example.ui.ImperialChatViewModel

// Paleta Estricta SIN MORADO
private val DarkBackground = Color(0xFF0A0F1D)
private val DarkCardBg = Color(0xFF131B2E)
private val CardBorderColor = Color(0xFF1E293B)
private val GoldAccent = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val EmeraldPrimary = Color(0xFF10B981)
private val AmberOrange = Color(0xFFF97316)
private val CrimsonRed = Color(0xFFEF4444)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExecutiveCouncilScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("8 Agentes C-Level", "Memoria Episódica", "Scheduler Proactivo", "6 Canales Sync")

    val members by viewModel.executiveMembers.collectAsState()
    val memories by viewModel.executiveMemories.collectAsState()
    val tasks by viewModel.executiveTasks.collectAsState()
    val syncLogs by viewModel.executiveSyncLogs.collectAsState()

    var queryText by remember { mutableStateOf("") }
    var selectedRoleForQuery by remember { mutableStateOf("BOARD") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SapphireBlue.copy(alpha = 0.2f))
                                .border(1.dp, SapphireBlue, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AccountBalance,
                                contentDescription = "Executive Council",
                                tint = SapphireBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Executive Council Engine",
                                color = LightText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "8 Agentes C-Level + Memoria Episódica + 6 Canales",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = LightText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCardBg)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) SapphireBlue.copy(alpha = 0.25f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) SapphireBlue else CardBorderColor,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedTab = index }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) SapphireBlue else MutedText,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Quick Consultation Bar
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(0.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val roles = listOf("BOARD", "CFO", "CSO", "GC", "COO", "CHRO", "CMO", "CPO")
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            roles.forEach { r ->
                                val isSel = selectedRoleForQuery == r
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectedRoleForQuery = r },
                                    label = { Text(r, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldAccent.copy(alpha = 0.25f),
                                        selectedLabelColor = GoldAccent
                                    )
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = queryText,
                            onValueChange = { queryText = it },
                            placeholder = { Text("Consultar a $selectedRoleForQuery...", color = MutedText, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SapphireBlue,
                                unfocusedBorderColor = CardBorderColor,
                                focusedTextColor = LightText,
                                unfocusedTextColor = LightText
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (queryText.isNotBlank()) {
                                    viewModel.consultExecutiveCouncil(selectedRoleForQuery, queryText, "Web")
                                    queryText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }

            // Tab Panels
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> MembersTab(members)
                    1 -> EpisodicMemoriesTab(memories)
                    2 -> ScheduledTasksTab(tasks)
                    3 -> ChannelsSyncTab(syncLogs)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 1. MIEMBROS DEL CONSEJO (8 AGENTES C-LEVEL)
// ─────────────────────────────────────────────────────────────
@Composable
fun MembersTab(members: List<ExecutiveMemberEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(members) { m ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(m.roleId, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(m.fullName, color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(m.title, color = CyberCyan, fontSize = 11.sp)
                            }
                        }
                        Badge(containerColor = EmeraldPrimary.copy(alpha = 0.2f)) {
                            Text("${m.decisionsCount} Decisiones", color = EmeraldPrimary, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(m.mandate, color = MutedText, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Canales Activos: ${m.activeInterfaceChannels}",
                        color = SapphireBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. MEMORIA EPISÓDICA (ROOM SQLITE)
// ─────────────────────────────────────────────────────────────
@Composable
fun EpisodicMemoriesTab(memories: List<com.example.data.local.ExecutiveEpisodicMemoryEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(memories) { mem ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mem.topicCategory, color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Badge(containerColor = GoldAccent.copy(alpha = 0.2f)) {
                            Text(mem.roleId, color = GoldAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(mem.contextSummary, color = MutedText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Resolución Estratégica:\n${mem.strategicResolution}",
                        color = LightText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Canal: ${mem.interfaceOrigin}", color = CyberCyan, fontSize = 10.sp)
                        Text("ID: ${mem.memoryId.take(8)}", color = MutedText, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. SCHEDULER PROACTIVO
// ─────────────────────────────────────────────────────────────
@Composable
fun ScheduledTasksTab(tasks: List<com.example.data.local.ExecutiveScheduledTaskEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tasks) { task ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(task.taskTitle, color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Badge(containerColor = if (task.priority == "CRITICAL") CrimsonRed.copy(alpha = 0.2f) else EmeraldPrimary.copy(alpha = 0.2f)) {
                            Text(task.priority, color = if (task.priority == "CRITICAL") CrimsonRed else EmeraldPrimary, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(task.objectiveDescription, color = MutedText, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cron: ${task.cronSchedule}", color = GoldAccent, fontSize = 11.sp)
                        Text("Canal: ${task.executionChannel}", color = SapphireBlue, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. 6 CANALES SYNC (WEB, SLACK, EMAIL, TELEGRAM, GOOGLE CHAT, DISCORD)
// ─────────────────────────────────────────────────────────────
@Composable
fun ChannelsSyncTab(logs: List<com.example.data.local.ExecutiveChannelSyncEntity>) {
    val channels = listOf(
        "Web" to Icons.Default.Language,
        "Slack" to Icons.Default.Work,
        "Email" to Icons.Default.Email,
        "Telegram" to Icons.Default.Send,
        "Google Chat" to Icons.Default.Forum,
        "Discord" to Icons.Default.Headset
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Interfaces de Comunicación Integradas (6 Canales)", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                channels.forEach { (name, icon) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                        modifier = Modifier.width(130.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, contentDescription = name, tint = CyberCyan, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(name, color = LightText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Activo & Sincronizado", color = EmeraldPrimary, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Registro de Sincronización en Tiempo Real", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(logs) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Canal: ${log.channelType} -> ${log.agentRoleId}", color = LightText, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("${log.latencyMs} ms", color = CyberCyan, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("In: ${log.inboundPayload}", color = MutedText, fontSize = 11.sp)
                    Text("Out: ${log.outboundResponse}", color = LightText, fontSize = 11.sp)
                }
            }
        }
    }
}
