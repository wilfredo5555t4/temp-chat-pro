package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EnhancedCommandPalette
import com.example.data.local.ChatMessageEntity
import com.example.ui.ImperialChatViewModel

private val OrangeAccent = Color(0xFFF97316)
private val GreenAccent = Color(0xFF22C55E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ImperialChatViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsState()
    val selectedModel by viewModel.selectedModel.collectAsState()
    val isCompareMode by viewModel.isCompareMode.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()

    val pendingApprovals by viewModel.pendingApprovals.collectAsState()
    val hasImageAttachment by viewModel.hasImageAttachment.collectAsState()
    val hasVideoAttachment by viewModel.hasVideoAttachment.collectAsState()
    val thinkingEnabled by viewModel.thinkingEnabled.collectAsState()
    val reasoningEffort by viewModel.reasoningEffort.collectAsState()

    var inputText by remember { mutableStateOf("") }
    var showModelMenu by remember { mutableStateOf(false) }
    var showCommandPalette by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val quickSkills = listOf(
        "/generar-imagen",
        "/generar-video",
        "/generar-audio",
        "/montaje-pipeline",
        "/podcast",
        "/debate",
        "/audio-pdf",
        "/creative-tool",
        "/shader",
        "/mockup",
        "/transcribir",
        "/voz-tiempo-real",
        "/voz-voces",
        "/diseñar-sistema",
        "/estimar-capacidad",
        "/patron",
        "/comparar-bases",
        "/guardar-enlace",
        "/mis-marcadores",
        "/buscar",
        "/ingerir",
        "/fuentes",
        "/leer",
        "/tile-kernels",
        "/gpu-estado",
        "/navegar",
        "/scrape-maps",
        "/rendimiento",
        "/extraer-web",
        "@read",
        "@computer",
        "/specify",
        "@OpenRouter",
        "@XAlgo",
        "@MUAPI",
        "@OpenMontage",
        "@NotebookLM",
        "@CreativeFlow",
        "@VibeVoice",
        "/whatsapp-start",
        "/whatsapp-bandeja",
        "/whatsapp-soltar",
        "/whatsapp-objecion",
        "/whatsapp-agenda",
        "/lusha",
        "/n8n",
        "/hlbuilder-plan",
        "/hlbuilder-network",
        "/hlbuilder-bom",
        "/hlbuilder-catalogo",
        "@WhatsAppCloser",
        "@lusha",
        "@n8n",
        "@HLBuilder",
        "/vault",
        "/vault-buscar",
        "/vault-resumir",
        "/vault-codigo",
        "@vault",
        "/teclado",
        "/macro",
        "/macro-ejecutar",
        "@keyboard",
        "/buscar-os",
        "/ingerir",
        "/fuentes-os",
        "@searchos",
        "/grok",
        "/grok-agent",
        "@grok",
        "/ruta",
        "/crear-app",
        "/agente-crear",
        "@chatllm",
        "/escanear-qr",
        "/leer-qr",
        "/ocr",
        "@qr",
        "@ocr",
        "/plugin-listar",
        "/plugin-activar",
        "/plugin-desactivar",
        "/plugin-instalar",
        "/web-ui",
        "/flujo",
        "/deepseek",
        "@harness",
        "@deepseek",
        "/buscar",
        "/extraer",
        "/contar",
        "/speed-busqueda",
        "@speed",
        "@fastsearch",
        "/sdlc-status",
        "/sdlc-plan",
        "/sdlc-build",
        "/sdlc-test",
        "/sdlc-deploy",
        "/sdlc-monitor",
        "@sdlc",
        "/btc-signal",
        "/weather-signal",
        "/edge",
        "/kelly",
        "/dashboard",
        "@trading",
        "/crear-agente",
        "/auditar",
        "/politicas",
        "/tomar-control",
        "@openbot",
        "@gobernanza",
        "/respan-status",
        "/respan-traces",
        "/respan-evals",
        "/respan-ranking",
        "/respan-ahorro",
        "/respan-prompts",
        "@respan",
        "/chat-ide",
        "/chat-diagrama",
        "/chat-mapa",
        "/chat-rutas",
        "/chat-export-diagrama",
        "@guidedide",
        "/docetl-map",
        "/docetl-reduce",
        "/docetl-pipeline",
        "/docetl-optimizar",
        "/docetl-resultados",
        "@docetl",
        "/extract-parse",
        "/extract-search",
        "/extract-show",
        "/extract-export",
        "/extract-template",
        "/extract-evolve",
        "@extract",
        "/security-scan",
        "/security-hardening",
        "/secrets-manage",
        "/security-scan-secrets",
        "/security-honeytoken",
        "/security-vault",
        "/compliance-check",
        "@security",
        "/invisible-on",
        "/invisible-off",
        "/invisible-ruta",
        "/invisible-rastreo",
        "/firewall-estado",
        "/firewall-bloquear",
        "/firewall-pase",
        "/firewall-registro",
        "@invisible",
        "@firewall",
        "/chat-leer",
        "/chat-entender",
        "/chat-recordar",
        "/chat-mejorar",
        "/chat-coordinar",
        "/chat-causal",
        "/chat-pdf",
        "/chat-todo",
        "@cerebro",
        "@master",
        "@causal"
    )




    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
    ) {
        // --- TOP BAR: Model Selector & Multimodal/Thinking Controls ---
        Surface(
            color = Color(0xFF111111),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Model Dropdown Trigger
                    Box {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF1F1F1F),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF333333)),
                            modifier = Modifier
                                .testTag("model_selector_button")
                                .clickable { showModelMenu = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Memory,
                                    contentDescription = "Model",
                                    tint = OrangeAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = selectedModel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = Color(0xFFECECEC),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown",
                                    tint = Color(0xFFB4B4B4),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showModelMenu,
                            onDismissRequest = { showModelMenu = false }
                        ) {
                            listOf(
                                "Auto (Imperial API + Fallbacks)",
                                "Imperial API (Principal)",
                                "Qwen 3.8-27B (Multimodal)",
                                "OpenRouter (DeepSeek R1 / 100+ Models)",
                                "Gemini 3.5 Flash (Cloud)",
                                "OpenAI GPT-4o (Cloud)",
                                "Claude Sonnet (Advisor)",
                                "Ollama Local (Llama4)"
                            ).forEach { model ->
                                DropdownMenuItem(
                                    text = { Text(model) },
                                    onClick = {
                                        viewModel.setSelectedModel(model)
                                        showModelMenu = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (model.contains("Imperial")) Icons.Default.Star else if (model.contains("Qwen")) Icons.Default.AutoAwesome else if (model.contains("OpenRouter")) Icons.Default.Public else if (model.contains("Local")) Icons.Default.Storage else Icons.Default.Cloud,
                                            contentDescription = null,
                                            tint = if (model.contains("Imperial")) OrangeAccent else Color(0xFFB4B4B4)
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Thinking Mode & Compare Toggle Controls
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = thinkingEnabled,
                            onClick = { viewModel.toggleThinking() },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = "Thinking",
                                    modifier = Modifier.size(14.dp),
                                    tint = if (thinkingEnabled) Color.White else Color(0xFFB4B4B4)
                                )
                            },
                            label = { Text(if (thinkingEnabled) "Thinking: $reasoningEffort" else "Fast", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenAccent,
                                selectedLabelColor = Color.Black,
                                containerColor = Color(0xFF1F1F1F),
                                labelColor = Color(0xFFB4B4B4)
                            )
                        )

                        FilterChip(
                            selected = isCompareMode,
                            onClick = { viewModel.toggleCompareMode() },
                            label = { Text("VS", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OrangeAccent,
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFF1F1F1F),
                                labelColor = Color(0xFFB4B4B4)
                            ),
                            modifier = Modifier.testTag("compare_mode_chip")
                        )
                    }
                }

                // Quick Command / Skill Chips Row
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickSkills) { skill ->
                        val isReader = skill in listOf("/leer", "/buscar-documento", "/estado-indice", "/fuentes", "@read")
                        val isComputer = skill == "@computer"
                        val isSpec = skill in listOf("/specify", "/plan", "/tasks", "/implement")

                        AssistChip(
                            onClick = {
                                if (!inputText.contains(skill)) {
                                    inputText = "$skill $inputText".trim()
                                }
                            },
                            leadingIcon = {
                                if (isReader) {
                                    Icon(imageVector = Icons.Default.MenuBook, contentDescription = null, tint = GreenAccent, modifier = Modifier.size(14.dp))
                                } else if (isComputer) {
                                    Icon(imageVector = Icons.Default.Computer, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(14.dp))
                                } else if (isSpec) {
                                    Icon(imageVector = Icons.Default.Code, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                                }
                            },
                            label = {
                                Text(
                                    text = skill,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isReader) GreenAccent else if (isComputer) OrangeAccent else if (isSpec) Color(0xFF38BDF8) else Color(0xFFECECEC)
                                    )
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isReader) Color(0xFF0F291E) else if (isComputer) Color(0xFF2E1708) else Color(0xFF1A1A1A)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isReader) GreenAccent.copy(alpha = 0.5f) else if (isComputer) OrangeAccent.copy(alpha = 0.5f) else Color(0xFF333333)
                            )
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFF222222), thickness = 1.dp)

        // --- CHAT MESSAGES LIST ---
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatMessageBubble(message = msg)
            }

            if (isProcessing) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = OrangeAccent
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Procesando en Imperial Router con Lector Universal...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrangeAccent,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }

        // --- INLINE APPROVAL GATE PANEL (DENY / APPROVE) ---
        if (pendingApprovals.isNotEmpty()) {
            Surface(
                color = Color(0xFF2D1808),
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, OrangeAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Approval Gate",
                                tint = OrangeAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Approval Gate: ${pendingApprovals.size} Acción(es) esperando autorización",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = OrangeAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    pendingApprovals.forEach { req ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1C1109), RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "[${req.actionType.uppercase()}] ${req.details}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFFECECEC),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Button(
                                    onClick = { viewModel.denyRequest(req.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Deny", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { viewModel.approveRequest(req.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenAccent),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("Approve", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ATTACHMENT STATUS PREVIEW ---
        if (hasImageAttachment || hasVideoAttachment) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasImageAttachment) {
                    InputChip(
                        selected = true,
                        onClick = { viewModel.toggleImageAttachment() },
                        label = { Text("📷 Imagen adjunta", fontSize = 11.sp, color = Color.White) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Quitar",
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = Color(0xFF374151)
                        )
                    )
                }

                if (hasVideoAttachment) {
                    InputChip(
                        selected = true,
                        onClick = { viewModel.toggleVideoAttachment() },
                        label = { Text("🎬 Video adjunto", fontSize = 11.sp, color = Color.White) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Quitar",
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = Color(0xFF374151)
                        )
                    )
                }
            }
        }

        // --- QUICK ACTION CHIPS ROW ---
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141414))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val quickCommands = listOf(
                "/chat-todo",
                "/chat-causal",
                "/chat-leer",
                "/chat-recordar",
                "/chat-coordinar",
                "/chat-pdf",
                "/3d-simular",
                "/3d-materiales",
                "/3d-diagrama",
                "/3d-pdf",
                "/3d-historial",
                "/extract-show",
                "/extract-parse",
                "/extract-search",
                "/extract-export",
                "/extract-template",
                "/extract-evolve",
                "@hyperextract",
                "/docetl-pipeline",
                "/auditar"
            )
            items(quickCommands) { cmd ->
                SuggestionChip(
                    onClick = {
                        inputText = cmd
                    },
                    label = { Text(cmd, fontSize = 11.sp, color = Color(0xFF10B981)) },
                    colors = SuggestionChipDefaults.suggestionChipColors(
                        containerColor = Color(0xFF1F1F1F)
                    ),
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        enabled = true,
                        borderColor = Color(0xFF333333)
                    ),
                    modifier = Modifier.testTag("chip_cmd_$cmd")
                )
            }
        }

        // --- INPUT BAR ---
        Surface(
            color = Color(0xFF111111),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (!inputText.contains("/leer")) {
                            inputText = "/leer $inputText".trim()
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Lector Universal",
                        tint = GreenAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleImageAttachment() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Adjuntar Imagen",
                        tint = if (hasImageAttachment) OrangeAccent else Color(0xFFB4B4B4),
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = { showCommandPalette = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Command Palette",
                        tint = Color(0xFFD4AF37),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Escribe /leer, /buscar-documento o consulta...", color = Color(0xFF8E8EA0), fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (inputText.isNotBlank()) {
                            viewModel.sendMessage(inputText)
                            inputText = ""
                        }
                    }),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFECECEC),
                        unfocusedTextColor = Color(0xFFECECEC),
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = Color(0xFF333333),
                        focusedContainerColor = Color(0xFF1F1F1F),
                        unfocusedContainerColor = Color(0xFF1F1F1F)
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            viewModel.sendMessage(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isNotBlank()) OrangeAccent else Color(0xFF222222))
                        .testTag("send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = if (inputText.isNotBlank()) Color.White else Color(0xFF8E8EA0),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        EnhancedCommandPalette(
            isVisible = showCommandPalette,
            onDismiss = { showCommandPalette = false },
            onSelectCommand = { cmd ->
                inputText = cmd
            }
        )
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessageEntity) {
    val isUser = message.sender == "user"
    val isSystem = message.sender == "system"

    if (isSystem) {
        Surface(
            color = Color(0xFF171717),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF262626)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = OrangeAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFECECEC),
                        lineHeight = 18.sp
                    )
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp, end = 4.dp)
        ) {
            val isReaderMsg = message.modelUsed.contains("Lector") || message.modelUsed.contains("Morphik")
            Icon(
                imageVector = if (isUser) Icons.Default.Person else if (isReaderMsg) Icons.Default.MenuBook else if (message.modelUsed.contains("Computer")) Icons.Default.Computer else Icons.Default.SmartToy,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (isUser) GreenAccent else if (isReaderMsg) GreenAccent else OrangeAccent
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isUser) "Tú" else message.modelUsed,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color(0xFFB4B4B4),
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Surface(
            color = if (isUser) Color(0xFF1E1E1E) else Color(0xFF111111),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            border = if (!isUser) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF222222)) else null,
            modifier = Modifier
                .widthIn(max = 340.dp)
                .testTag("chat_bubble_${message.id}")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFECECEC),
                        fontFamily = if (!isUser && (message.content.contains("✓") || message.content.contains("```") || message.content.contains("───"))) FontFamily.Monospace else FontFamily.Default,
                        lineHeight = 20.sp
                    )
                )

                if (message.skillsTriggered.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Skills: ${message.skillsTriggered}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = GreenAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
