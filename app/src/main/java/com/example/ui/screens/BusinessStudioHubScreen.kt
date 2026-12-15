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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.data.local.HlHomelabProjectEntity
import com.example.data.local.LushaContactEntity
import com.example.data.local.N8nWorkflowEntity
import com.example.data.local.WhatsAppLeadEntity
import com.example.engine.HlHardwareItem
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessStudioHubScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("WhatsApp Closer", "Lusha + n8n", "HLBuilder Homelab")

    val whatsAppLeads by viewModel.whatsAppLeads.collectAsState()
    val lushaContacts by viewModel.lushaContacts.collectAsState()
    val n8nWorkflows by viewModel.n8nWorkflows.collectAsState()
    val hlProjects by viewModel.hlHomelabProjects.collectAsState()

    var showNewLeadDialog by remember { mutableStateOf(false) }
    var showNewPlanDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag("business_studio_hub_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Imperial Business & Sales Hub",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            "WhatsApp Closer • Lusha • n8n • HLBuilder",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_button_business")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = {
                            when (selectedTab) {
                                0 -> showNewLeadDialog = true
                                2 -> showNewPlanDialog = true
                                else -> viewModel.enrichLushaQuery("Mercado Libre Latam")
                            }
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("action_button_business")
                    ) {
                        Icon(
                            imageVector = when (selectedTab) {
                                0 -> Icons.Default.PersonAdd
                                2 -> Icons.Default.AddHome
                                else -> Icons.Default.Search
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when (selectedTab) {
                                0 -> "+ Lead"
                                2 -> "+ Plan"
                                else -> "+ Lusha"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = when (index) {
                                    0 -> Icons.Default.Forum
                                    1 -> Icons.Default.Hub
                                    else -> Icons.Default.Dns
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }

            AnimatedContent(targetState = selectedTab, label = "business_tab_anim") { tabIndex ->
                when (tabIndex) {
                    0 -> WhatsAppCloserSection(
                        leads = whatsAppLeads,
                        onReleaseDraft = { leadId -> viewModel.releaseWhatsAppDraft(leadId) },
                        onSchedule = { leadId, dt -> viewModel.scheduleWhatsAppCalendar(leadId, dt) }
                    )
                    1 -> LushaN8nSection(
                        contacts = lushaContacts,
                        workflows = n8nWorkflows,
                        onEnrich = { q -> viewModel.enrichLushaQuery(q) },
                        onTriggerWf = { id -> viewModel.triggerN8nWorkflow(id) }
                    )
                    2 -> HlBuilderSection(
                        projects = hlProjects,
                        hardware = viewModel.hlBuilderEngine.hardwareCatalog,
                        vlans = viewModel.hlBuilderEngine.defaultVlans,
                        onGeneratePlan = { tier, purp -> viewModel.generateHomelabPlan(tier, purp) }
                    )
                }
            }
        }
    }

    if (showNewLeadDialog) {
        NewLeadDialog(
            onDismiss = { showNewLeadDialog = false },
            onConfirm = { name, phone, company, pain ->
                viewModel.startWhatsAppLead(name, phone, company, pain)
                showNewLeadDialog = false
            }
        )
    }

    if (showNewPlanDialog) {
        NewHomelabPlanDialog(
            onDismiss = { showNewPlanDialog = false },
            onConfirm = { tier, purpose ->
                viewModel.generateHomelabPlan(tier, purpose)
                showNewPlanDialog = false
            }
        )
    }
}

// -------------------------------------------------------------------------------------------------
// 1. WHATSAPP CLOSER SECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun WhatsAppCloserSection(
    leads: List<WhatsAppLeadEntity>,
    onReleaseDraft: (String) -> Unit,
    onSchedule: (String, String) -> Unit
) {
    var showPlaybookSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Modo Borrador Activo (Draft Guard)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        FilledTonalButton(
                            onClick = { showPlaybookSheet = !showPlaybookSheet },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Playbook Objeciones", fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "El agente analiza objeciones y redacta respuestas automáticas en 6 fases. NINGÚN mensaje se envía al cliente hasta que tú lo apruebes.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (showPlaybookSheet) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "🛡️ Playbook Rápido de Objeciones",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        PlaybookItemMini("💰 Precio", "Desviar a ROI: 'Ahorra 14h de ingeniería semanales, paga la plataforma en 3 semanas'")
                        PlaybookItemMini("⏳ Tiempo", "Bajo compromiso: 'Video resumen de 3 min por aquí para cuando tengas respiro'")
                        PlaybookItemMini("👔 Autoridad", "Aliado interno: 'Te preparo un one-pager ejecutivo con métricas para tu CTO'")
                        PlaybookItemMini("⚔️ Competencia", "Soberanía y latencia: 'Enrutamiento ROCm local y fallback multi-proveedor'")
                    }
                }
            }
        }

        item {
            Text(
                "Leads en Pipeline de Cierre (${leads.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        items(leads) { lead ->
            WhatsAppLeadCard(
                lead = lead,
                onReleaseDraft = { onReleaseDraft(lead.leadId) },
                onSchedule = { onSchedule(lead.leadId, "2026-08-22 15:00 UTC - Demo VIP") }
            )
        }
    }
}

@Composable
private fun PlaybookItemMini(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Text(body, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WhatsAppLeadCard(
    lead: WhatsAppLeadEntity,
    onReleaseDraft: () -> Unit,
    onSchedule: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        lead.contactName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "${lead.company} • ${lead.phoneNumber}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SuggestionChip(
                    onClick = {},
                    label = {
                        Text(
                            lead.stage.replace("_", " "),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    )
                )
            }

            Spacer(Modifier.height(10.dp))

            // Pain & Objection tags
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = {},
                    label = { Text("🎯 ${lead.detectedPain.take(28)}...", fontSize = 11.sp) }
                )
                if (lead.activeObjection != "NINGUNA") {
                    AssistChip(
                        onClick = {},
                        label = { Text("⚠️ ${lead.activeObjection}", fontSize = 11.sp, color = MaterialTheme.colorScheme.error) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Last message box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(10.dp)
            ) {
                Column {
                    Text(
                        if (lead.lastMessageDirection == "INBOUND") "📩 Cliente dijo:" else "📤 Enviado:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "\"${lead.lastMessageText}\"",
                        fontSize = 12.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }

            if (lead.pendingDraftMessage.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                // Pending Draft box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Borrador de IA Listo para Aprobación:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            lead.pendingDraftMessage,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onReleaseDraft,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Aprobar & Enviar", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onSchedule,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Google Cal", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 2. LUSHA & N8N SECTION
// -------------------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LushaN8nSection(
    contacts: List<LushaContactEntity>,
    workflows: List<N8nWorkflowEntity>,
    onEnrich: (String) -> Unit,
    onTriggerWf: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar contacto o dominio (ej. Globant)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Button(
                onClick = {
                    if (searchQuery.isNotBlank()) onEnrich(searchQuery)
                    else onEnrich("Mercado Libre")
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
            }
        }

        Spacer(Modifier.height(12.dp))

        SecondaryTabRow(selectedTabIndex = subTab) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text("Contactos Enriquecidos Lusha (${contacts.size})", fontSize = 12.sp) }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Workflows n8n (${workflows.size})", fontSize = 12.sp) }
            )
        }

        Spacer(Modifier.height(12.dp))

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(contacts) { contact ->
                    LushaContactCard(contact = contact)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(workflows) { wf ->
                    N8nWorkflowCard(workflow = wf, onTrigger = { onTriggerWf(wf.workflowId) })
                }
            }
        }
    }
}

@Composable
private fun LushaContactCard(contact: LushaContactEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(contact.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(contact.jobTitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "${contact.companyName} (${contact.companyDomain})",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Badge(containerColor = Color(0xFF2E7D32)) {
                    Text("Intent ${contact.intentScore}/100", modifier = Modifier.padding(4.dp), color = Color.White)
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ContactDetailRow(Icons.Default.Email, contact.directWorkEmail)
                ContactDetailRow(Icons.Default.Phone, contact.directPhoneNumber)
                ContactDetailRow(Icons.Default.Business, "${contact.companyEmployeeCount} • ARR: ${contact.companyAnnualRevenue}")
                ContactDetailRow(Icons.Default.Memory, "Tech: ${contact.techStackTags}")
            }
        }
    }
}

@Composable
private fun ContactDetailRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun N8nWorkflowCard(workflow: N8nWorkflowEntity, onTrigger: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(workflow.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Trigger: ${workflow.triggerType} • ${workflow.nodeCount} Nodos",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(onClick = onTrigger, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(workflow.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ejecuciones: ${workflow.executionCount}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("Estado: ✅ ${workflow.lastStatus}", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 3. HLBUILDER SECTION
// -------------------------------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HlBuilderSection(
    projects: List<HlHomelabProjectEntity>,
    hardware: List<HlHardwareItem>,
    vlans: List<com.example.engine.HlSubnetVlan>,
    onGeneratePlan: (String, String) -> Unit
) {
    var selectedSubSection by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        SecondaryTabRow(selectedTabIndex = selectedSubSection) {
            Tab(selected = selectedSubSection == 0, onClick = { selectedSubSection = 0 }, text = { Text("Planes (${projects.size})", fontSize = 12.sp) })
            Tab(selected = selectedSubSection == 1, onClick = { selectedSubSection = 1 }, text = { Text("Canvas VLANs (${vlans.size})", fontSize = 12.sp) })
            Tab(selected = selectedSubSection == 2, onClick = { selectedSubSection = 2 }, text = { Text("Catálogo Hardware (${hardware.size})", fontSize = 12.sp) })
        }

        Spacer(Modifier.height(14.dp))

        when (selectedSubSection) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(projects) { p ->
                        HlProjectCard(project = p)
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vlans) { v ->
                        HlVlanCard(vlan = v)
                    }
                }
            }
            2 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(hardware) { h ->
                        HlHardwareCard(item = h)
                    }
                }
            }
        }
    }
}

@Composable
private fun HlProjectCard(project: HlHomelabProjectEntity) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(project.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Nivel: ${project.tierLevel}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$$${project.totalCostUsd} USD", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                    Text("⚡ ${project.totalPowerWatts}W TDP", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(10.dp))

            Text("🖥️ Hipervisor: ${project.primaryHypervisor}", fontSize = 12.sp)
            Text("💾 Almacenamiento: ${project.storageTopology}", fontSize = 12.sp)
            Text("🌐 Red: Subnet ${project.subnetCidr} (${project.vlanCount} VLANs)", fontSize = 12.sp)
        }
    }
}

@Composable
private fun HlVlanCard(vlan: com.example.engine.HlSubnetVlan) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(vlan.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                SuggestionChip(onClick = {}, label = { Text("VLAN ID: ${vlan.vlanId}", fontSize = 10.sp) })
            }
            Text("CIDR: ${vlan.cidr} • Gateway: ${vlan.gateway}", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(4.dp))
            Text(vlan.purpose, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text("DHCP: ${vlan.dhcpPool}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun HlHardwareCard(item: HlHardwareItem) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${item.category} • ${item.tierLevel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("$$${item.priceUsd}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("⚡ ${item.powerWattsTdp}W", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(item.specs, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Text("Rol: ${item.recommendedRole}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// -------------------------------------------------------------------------------------------------
// DIALOGS
// -------------------------------------------------------------------------------------------------
@Composable
private fun NewLeadDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var pain by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Nuevo Lead en Pipeline") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("WhatsApp (+52...)") })
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Empresa") })
                OutlinedTextField(value = pain, onValueChange = { pain = it }, label = { Text("Dolor Detectado") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) onConfirm(name, phone, company, pain)
                }
            ) {
                Text("Iniciar Cierre")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewHomelabPlanDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var tier by remember { mutableStateOf("2") }
    var purpose by remember { mutableStateOf("Proxmox HA Cluster + ZFS Storage + LLM Local") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Generar Plan Homelab") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Nivel de Arquitectura:")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tier == "1", onClick = { tier = "1" }, label = { Text("Tier 1 Budget") })
                    FilterChip(selected = tier == "2", onClick = { tier = "2" }, label = { Text("Tier 2 Prosumer") })
                    FilterChip(selected = tier == "3", onClick = { tier = "3" }, label = { Text("Tier 3 Enterprise") })
                }
                OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Propósito / Cargas de Trabajo") })
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(tier, purpose) }) { Text("Generar Arquitectura") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
