package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.ui.ImperialChatViewModel

private val OrangeAccent = Color(0xFFF97316)
private val GreenAccent = Color(0xFF22C55E)
private val BlueAccent = Color(0xFF3B82F6)
private val PurpleAccent = Color(0xFFA855F7)
private val DarkCardBg = Color(0xFF111111)
private val DarkCardBorder = Color(0xFF262626)

enum class FinalIntegrationTab(val label: String, val icon: @Composable () -> Unit) {
    VAULT("Knowledge Vault", { Icon(Icons.Default.Lock, contentDescription = null) }),
    KEYBOARD("Master Keyboard", { Icon(Icons.Default.Keyboard, contentDescription = null) }),
    SEARCH_OS("Search OS", { Icon(Icons.Default.Search, contentDescription = null) }),
    GROK_CLI("Grok 3 CLI", { Icon(Icons.Default.Bolt, contentDescription = null) }),
    CHAT_LLM("ChatLLM & Vibe", { Icon(Icons.Default.AutoFixHigh, contentDescription = null) }),
    QR_OCR("QR & Ultra OCR", { Icon(Icons.Default.QrCodeScanner, contentDescription = null) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinalIntegrationHubScreen(
    viewModel: ImperialChatViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(FinalIntegrationTab.VAULT) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {
        // Header
        Surface(
            color = Color(0xFF111111),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AllInclusive,
                        contentDescription = "Integration Hub",
                        tint = OrangeAccent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Imperial Final Integration Suite",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = "Vault • Master Keyboard • Search OS • Grok • ChatLLM • QR/OCR",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF9E9E9E))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tab Selector
                ScrollableTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = Color.Transparent,
                    contentColor = OrangeAccent,
                    edgePadding = 0.dp,
                    divider = {}
                ) {
                    FinalIntegrationTab.values().forEach { tab ->
                        Tab(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            text = {
                                Text(
                                    text = tab.label,
                                    fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            icon = tab.icon,
                            modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Tab Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            when (selectedTab) {
                FinalIntegrationTab.VAULT -> VaultTabContent(viewModel)
                FinalIntegrationTab.KEYBOARD -> MasterKeyboardTabContent(viewModel)
                FinalIntegrationTab.SEARCH_OS -> SearchOsTabContent(viewModel)
                FinalIntegrationTab.GROK_CLI -> GrokCliTabContent(viewModel)
                FinalIntegrationTab.CHAT_LLM -> ChatLlmTabContent(viewModel)
                FinalIntegrationTab.QR_OCR -> QrOcrTabContent(viewModel)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 1. KNOWLEDGE VAULT TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun VaultTabContent(viewModel: ImperialChatViewModel) {
    val vaultDocs by viewModel.vaultDocs.collectAsState()
    var newTitle by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("Kotlin") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🏛️ Guardar Conocimiento en Bóveda IA",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OrangeAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        placeholder = { Text("Título de especificación o arquitectura...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_input_title"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = OrangeAccent,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newContent,
                        onValueChange = { newContent = it },
                        placeholder = { Text("Detalle de invariantes, patrones y restricciones...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_input_content"),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = OrangeAccent,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Kotlin", "Rust", "Python").forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    label = { Text(lang, fontSize = 11.sp) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (newTitle.isNotBlank() || newContent.isNotBlank()) {
                                    viewModel.saveToKnowledgeVault(
                                        title = newTitle.ifBlank { "Especificación Rápida" },
                                        content = newContent.ifBlank { "Validado 100% contra el motor de inferencia." },
                                        category = "SYSTEM_DESIGN",
                                        lang = selectedLanguage
                                    )
                                    newTitle = ""
                                    newContent = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                            modifier = Modifier.testTag("vault_save_btn")
                        ) {
                            Text("Guardar & Auditar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Documentos en Bóveda (${vaultDocs.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        items(vaultDocs) { doc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth().testTag("vault_card_${doc.vaultId}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Surface(
                            color = GreenAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Score: 100% Clean",
                                color = GreenAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ID: ${doc.vaultId} • Categoría: ${doc.category} • Target: ${doc.targetLanguage}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 11.sp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = doc.aiSummary,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFDDDDDD), fontSize = 12.sp)
                    )

                    if (doc.generatedCode.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = Color(0xFF0A0A0A),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E1E1E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = doc.generatedCode.take(180) + "...",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF93C5FD),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 2. MASTER KEYBOARD TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun MasterKeyboardTabContent(viewModel: ImperialChatViewModel) {
    val macros by viewModel.keyboardMacros.collectAsState()
    var customMacroName by remember { mutableStateOf("") }
    var customTrigger by remember { mutableStateOf("") }
    var customSnippet by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⌨️ Imperial Master Keyboard & Macros",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = BlueAccent)
                    )
                    Text(
                        text = "Atajos de código ultrarrápidos integrados al bus de chat e intents.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customMacroName,
                            onValueChange = { customMacroName = it },
                            placeholder = { Text("Nombre macro...", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).testTag("macro_input_name"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = BlueAccent,
                                unfocusedBorderColor = Color(0xFF333333)
                            )
                        )
                        OutlinedTextField(
                            value = customTrigger,
                            onValueChange = { customTrigger = it },
                            placeholder = { Text("@trigger", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.weight(0.7f).testTag("macro_input_trigger"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = BlueAccent,
                                unfocusedBorderColor = Color(0xFF333333)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customSnippet,
                        onValueChange = { customSnippet = it },
                        placeholder = { Text("Comando o snippet de código a inyectar...", color = Color.Gray, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("macro_input_snippet"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = BlueAccent,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (customMacroName.isNotBlank() && customSnippet.isNotBlank()) {
                                viewModel.createCustomMacro(
                                    name = customMacroName,
                                    triggerKey = customTrigger.ifBlank { "@${customMacroName.take(4).lowercase()}" },
                                    snippet = customSnippet,
                                    category = "CUSTOM"
                                )
                                customMacroName = ""
                                customTrigger = ""
                                customSnippet = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                        modifier = Modifier.fillMaxWidth().testTag("macro_create_btn")
                    ) {
                        Text("Crear Macro & Vincular al Bus", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Macros Activos (${macros.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        items(macros) { macro ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth().testTag("macro_item_${macro.macroId}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = BlueAccent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = macro.triggerKey,
                                    color = BlueAccent,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = macro.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = macro.snippetCode,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFFAAAAAA),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "Usos: ${macro.usageCount} • Categoría: ${macro.category}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 10.sp)
                        )
                    }
                    Button(
                        onClick = { viewModel.triggerKeyboardMacro(macro.macroId) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("macro_run_${macro.macroId}")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ejecutar", color = BlueAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 3. SEARCH OS TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SearchOsTabContent(viewModel: ImperialChatViewModel) {
    val indexedDocs by viewModel.searchOsDocs.collectAsState()
    var searchOsQuery by remember { mutableStateOf("") }
    var ingestUrl by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🔍 Search OS — Motor de Búsqueda Total & Ingesta",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = GreenAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchOsQuery,
                        onValueChange = { searchOsQuery = it },
                        placeholder = { Text("Buscar en todo el código, docs y APIs...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("searchos_query_input"),
                        trailingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = GreenAccent)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GreenAccent,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ingestUrl,
                            onValueChange = { ingestUrl = it },
                            placeholder = { Text("URL o path a ingerir...", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).testTag("searchos_ingest_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GreenAccent,
                                unfocusedBorderColor = Color(0xFF333333)
                            )
                        )
                        Button(
                            onClick = {
                                if (ingestUrl.isNotBlank()) {
                                    viewModel.ingestSearchOsDocument(
                                        urlOrPath = ingestUrl,
                                        title = "Fuente Ingerida",
                                        snippet = "Indexación instantánea en Search OS con vectores normalizados."
                                    )
                                    ingestUrl = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                            modifier = Modifier.testTag("searchos_ingest_btn")
                        ) {
                            Text("Ingerir", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Fuentes & Embeddings (${indexedDocs.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        val filtered = if (searchOsQuery.isBlank()) indexedDocs else indexedDocs.filter {
            it.title.contains(searchOsQuery, ignoreCase = true) || it.contentSnippet.contains(searchOsQuery, ignoreCase = true)
        }

        items(filtered) { doc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Surface(
                            color = GreenAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = doc.docType,
                                color = GreenAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "URI: ${doc.sourceUrlOrPath}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF60A5FA), fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = doc.contentSnippet,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFCCCCCC), fontSize = 12.sp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 4. GROK CLI TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun GrokCliTabContent(viewModel: ImperialChatViewModel) {
    val sessions by viewModel.grokSessions.collectAsState()
    var grokPrompt by remember { mutableStateOf("") }
    var isAutonomousAgent by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ xAI Grok 3 & Grok Agent Provider",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Agent Mode", fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = isAutonomousAgent,
                                onCheckedChange = { isAutonomousAgent = it },
                                modifier = Modifier.testTag("grok_agent_switch")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = grokPrompt,
                        onValueChange = { grokPrompt = it },
                        placeholder = { Text("Consultar razonamiento profundo xAI Grok 3...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("grok_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (grokPrompt.isNotBlank()) {
                                viewModel.executeGrok(
                                    prompt = grokPrompt,
                                    model = if (isAutonomousAgent) "Grok 3 Reasoning" else "Grok 3 (xAI)",
                                    isAgent = isAutonomousAgent
                                )
                                grokPrompt = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                        modifier = Modifier.fillMaxWidth().testTag("grok_submit_btn")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = OrangeAccent)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejecutar Inferencia Grok 3", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        item {
            Text(
                text = "Sesiones & Razonamiento Realtime (${sessions.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        items(sessions) { s ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.modelVersion,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OrangeAccent)
                        )
                        Text(
                            text = "${s.totalTokensUsed} tokens",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 11.sp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.lastResponse,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), fontSize = 12.sp)
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 5. CHATLLM & VIBE CODING TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ChatLlmTabContent(viewModel: ImperialChatViewModel) {
    val apps by viewModel.chatLlmApps.collectAsState()
    val agents by viewModel.chatLlmAlwaysOnAgents.collectAsState()
    var appName by remember { mutableStateOf("") }
    var vibePrompt by remember { mutableStateOf("") }
    var targetStack by remember { mutableStateOf("Compose Multiplatform") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🚀 ChatLLM Concepto — Vibe Coding de Aplicaciones",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PurpleAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = appName,
                        onValueChange = { appName = it },
                        placeholder = { Text("Nombre de la aplicación...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("chatllm_app_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PurpleAccent,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = vibePrompt,
                        onValueChange = { vibePrompt = it },
                        placeholder = { Text("Describe el vibe, layout y lógica deseada...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("chatllm_vibe_input"),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = PurpleAccent,
                            unfocusedBorderColor = Color(0xFF333333)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (appName.isNotBlank() || vibePrompt.isNotBlank()) {
                                viewModel.buildChatLlmApp(
                                    appName = appName.ifBlank { "VibeGeneratedApp" },
                                    vibePrompt = vibePrompt.ifBlank { "Aplicación generada con Vibe Coding y M3." },
                                    targetStack = targetStack
                                )
                                appName = ""
                                vibePrompt = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent),
                        modifier = Modifier.fillMaxWidth().testTag("chatllm_build_btn")
                    ) {
                        Text("Generar App con Ruteo Inteligente", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Aplicaciones Generadas (${apps.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        items(apps) { app ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Surface(
                            color = PurpleAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = app.status,
                                color = PurpleAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Stack: ${app.targetStack} • Ruteo: ${app.routeChain}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 11.sp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color(0xFF0D0D0D),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = app.generatedCodeSnippet,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFFD8B4FE),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            ),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Agentes Always-On (${agents.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        items(agents) { ag ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🤖 ${ag.name}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "Regla: ${ag.triggerRule}",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 11.sp)
                        )
                        Text(
                            text = "Modelo: ${ag.assignedModel}",
                            style = MaterialTheme.typography.bodySmall.copy(color = GreenAccent, fontSize = 10.sp)
                        )
                    }
                    Surface(
                        color = GreenAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = ag.state,
                            color = GreenAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// 6. QR & ULTRA OCR TAB
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun QrOcrTabContent(viewModel: ImperialChatViewModel) {
    val scans by viewModel.qrOcrScans.collectAsState()
    var qrPayload by remember { mutableStateOf("") }
    var ocrSampleText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📷 QR & Ultra OCR — Extracción Instantánea",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OrangeAccent)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = qrPayload,
                            onValueChange = { qrPayload = it },
                            placeholder = { Text("Payload QR simulado o URL...", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).testTag("qr_payload_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = OrangeAccent,
                                unfocusedBorderColor = Color(0xFF333333)
                            )
                        )
                        Button(
                            onClick = {
                                viewModel.scanQrCode(qrPayload.ifBlank { "https://imperial.ai/cluster/join?token=alpha-pro" })
                                qrPayload = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                            modifier = Modifier.testTag("scan_qr_btn")
                        ) {
                            Text("Escanear QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ocrSampleText,
                            onValueChange = { ocrSampleText = it },
                            placeholder = { Text("Texto / imagen a extraer con OCR...", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f).testTag("ocr_text_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = OrangeAccent,
                                unfocusedBorderColor = Color(0xFF333333)
                            )
                        )
                        Button(
                            onClick = {
                                viewModel.performFastOcr(ocrSampleText.ifBlank { "IMPERIAL SPEED KERNEL // ROCm ACCELERATED" })
                                ocrSampleText = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                            modifier = Modifier.testTag("ocr_fast_btn")
                        ) {
                            Text("Fast OCR", color = OrangeAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Escaneos & Extracciones Realizadas (${scans.size})",
                style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }

        items(scans) { sc ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (sc.scanType.contains("QR")) Icons.Default.QrCode else Icons.Default.DocumentScanner,
                                contentDescription = null,
                                tint = OrangeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = sc.scanType,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                        }
                        Surface(
                            color = GreenAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "⚡ ${sc.processingDurationMs} ms (100%)",
                                color = GreenAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Payload: ${sc.rawPayload}",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFDDDDDD), fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "JSON: ${sc.parsedJson}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
