package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SshKeyEntity
import com.example.data.local.SshProfileEntity
import com.example.engine.TerminalLine
import com.example.engine.TerminalLineType
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch

enum class SshTerminalTab(val title: String, val icon: String) {
    TERMINAL("Terminal Ghostty", "💻"),
    PROFILES("Perfiles Host", "🖥️"),
    KEYGEN("Claves SSH", "🔑")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteSshTerminalScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profiles by viewModel.sshProfiles.collectAsState()
    val keys by viewModel.sshKeys.collectAsState()
    val terminalBuffer by viewModel.sshTerminalBuffer.collectAsState()
    val connectionStatus by viewModel.sshConnectionStatus.collectAsState()

    var selectedTab by remember { mutableStateOf(SshTerminalTab.TERMINAL) }
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog state for adding new profile
    var showAddProfileDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var newProfileHost by remember { mutableStateOf("") }
    var newProfilePort by remember { mutableStateOf("22") }
    var newProfileUser by remember { mutableStateOf("imperial") }
    var newProfileAuthType by remember { mutableStateOf("TAILSCALE") }
    var newProfileIsTailscale by remember { mutableStateOf(true) }

    // Dialog state for keygen
    var showKeygenDialog by remember { mutableStateOf(false) }
    var newKeyName by remember { mutableStateOf("") }
    var newKeyType by remember { mutableStateOf("ED25519") }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Terminal SSH Remota",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (connectionStatus.isConnected) Color(0xFF00C853).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (connectionStatus.isConnected) Color(0xFF00E676) else Color.Gray)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (connectionStatus.isConnected) "${connectionStatus.currentProfile?.name ?: "Conectado"} • ${connectionStatus.latencyMs}ms" else "Desconectado",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (connectionStatus.isConnected) Color(0xFF00E676) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Motor Chuchu (libghostty) // Tailscale WireGuard SSH & Vault Cifrado",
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
                actions = {
                    if (connectionStatus.isConnected) {
                        IconButton(
                            onClick = { viewModel.disconnectSsh() },
                            modifier = Modifier.testTag("btn_disconnect_ssh")
                        ) {
                            Icon(Icons.Default.PowerSettingsNew, contentDescription = "Desconectar", tint = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        IconButton(
                            onClick = { viewModel.connectSsh("prof-imperial-ai") },
                            modifier = Modifier.testTag("btn_connect_imperial_quick")
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = "Conectar a Imperial AI", tint = Color(0xFF00E676))
                        }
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
            // TAB ROW
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.fillMaxWidth()
            ) {
                SshTerminalTab.values().forEach { tab ->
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
                    SshTerminalTab.TERMINAL -> {
                        GhosttyTerminalView(
                            buffer = terminalBuffer,
                            isConnected = connectionStatus.isConnected,
                            status = connectionStatus,
                            onSendCommand = { cmd -> viewModel.executeTerminalCommand(cmd) },
                            onClear = { viewModel.clearTerminal() },
                            onConnectImperial = { viewModel.connectSsh("prof-imperial-ai") }
                        )
                    }
                    SshTerminalTab.PROFILES -> {
                        SshProfilesView(
                            profiles = profiles,
                            activeProfileId = connectionStatus.currentProfile?.id,
                            onConnect = { profile ->
                                viewModel.connectSsh(profile.id)
                                selectedTab = SshTerminalTab.TERMINAL
                            },
                            onDelete = { profileId -> viewModel.deleteSshProfile(profileId) },
                            onAddProfileClick = { showAddProfileDialog = true },
                            onConnectImperial = {
                                viewModel.connectSsh("prof-imperial-ai")
                                selectedTab = SshTerminalTab.TERMINAL
                            }
                        )
                    }
                    SshTerminalTab.KEYGEN -> {
                        SshKeygenView(
                            keys = keys,
                            onGenerateKeyClick = { showKeygenDialog = true },
                            onCopyKey = { pubKey ->
                                clipboardManager.setText(AnnotatedString(pubKey))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Clave pública copiada al portapapeles.")
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // DIALOG: ADD PROFILE
    if (showAddProfileDialog) {
        AlertDialog(
            onDismissRequest = { showAddProfileDialog = false },
            title = { Text("Nuevo Perfil SSH") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newProfileName,
                        onValueChange = { newProfileName = it },
                        label = { Text("Nombre del Host (ej: GPU Server)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newProfileHost,
                        onValueChange = { newProfileHost = it },
                        label = { Text("Host / MagicDNS (ej: node-01.ts.net)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newProfileUser,
                            onValueChange = { newProfileUser = it },
                            label = { Text("Usuario") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newProfilePort,
                            onValueChange = { newProfilePort = it },
                            label = { Text("Puerto") },
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = newProfileIsTailscale,
                            onCheckedChange = { newProfileIsTailscale = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Usar Tailscale WireGuard SSH", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProfileName.isNotBlank() && newProfileHost.isNotBlank()) {
                            val port = newProfilePort.toIntOrNull() ?: 22
                            viewModel.addSshProfile(
                                name = newProfileName,
                                host = newProfileHost,
                                port = port,
                                username = newProfileUser.ifBlank { "imperial" },
                                authType = if (newProfileIsTailscale) "TAILSCALE" else "KEY",
                                isTailscale = newProfileIsTailscale
                            )
                            showAddProfileDialog = false
                            newProfileName = ""
                            newProfileHost = ""
                        }
                    }
                ) {
                    Text("Guardar Perfil")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddProfileDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // DIALOG: KEYGEN
    if (showKeygenDialog) {
        AlertDialog(
            onDismissRequest = { showKeygenDialog = false },
            title = { Text("Generar Par de Claves SSH") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newKeyName,
                        onValueChange = { newKeyName = it },
                        label = { Text("Nombre de la Clave (ej: id_ed25519_deploy)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Algoritmo Criptográfico:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = newKeyType == "ED25519",
                            onClick = { newKeyType = "ED25519" },
                            label = { Text("Ed25519 (256-bit)") }
                        )
                        FilterChip(
                            selected = newKeyType == "RSA_4096",
                            onClick = { newKeyType = "RSA_4096" },
                            label = { Text("RSA (4096-bit)") }
                        )
                    }
                    Text(
                        "Nota: La clave privada se generará localmente y se almacenará cifrada en la base de datos Room. Nunca se expondrá en los chats.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.generateSshKey(newKeyName.ifBlank { "id_${newKeyType.lowercase()}" }, newKeyType)
                        showKeygenDialog = false
                        newKeyName = ""
                    }
                ) {
                    Text("Generar Clave")
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeygenDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 1: GHOSTTY TERMINAL VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun GhosttyTerminalView(
    buffer: List<TerminalLine>,
    isConnected: Boolean,
    status: com.example.engine.SshConnectionStatus,
    onSendCommand: (String) -> Unit,
    onClear: () -> Unit,
    onConnectImperial: () -> Unit
) {
    var commandInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(buffer.size) {
        if (buffer.isNotEmpty()) {
            listState.animateScrollToItem(buffer.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090A0F))
    ) {
        // TERMINAL STATUS HEADER
        Surface(
            color = Color(0xFF141721),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF5F56))
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFBD2E))
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF27C93F))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isConnected) "${status.remoteHostDisplay} (${status.connectionType.take(20)})" else "Terminal Local (No conectado)",
                        color = Color(0xFFB0BEC5),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!isConnected) {
                        Button(
                            onClick = onConnectImperial,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                        ) {
                            Text("⚡ Conectar Imperial", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(onClick = onClear, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Limpiar", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // TERMINAL OUTPUT CANVAS
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(buffer, key = { it.id }) { line ->
                val textColor = when (line.type) {
                    TerminalLineType.PROMPT -> Color(0xFF00E676)
                    TerminalLineType.INPUT -> Color(0xFFFFFFFF)
                    TerminalLineType.ERROR -> Color(0xFFFF5252)
                    TerminalLineType.SYSTEM -> Color(0xFF80D8FF)
                    TerminalLineType.OUTPUT -> Color(0xFFE0E0E0)
                }

                Text(
                    text = line.text,
                    color = textColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // ACCESSORY HOTKEYS BAR (Ctrl, Esc, Tab, Arrow, Pipe, Presets)
        Surface(
            color = Color(0xFF141721),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GhosttyKeyChip(label = "ESC") { commandInput += "\u001B" }
                GhosttyKeyChip(label = "TAB") { commandInput += "\t" }
                GhosttyKeyChip(label = "CTRL+C") { onSendCommand("^C") }
                GhosttyKeyChip(label = "CTRL+L") { onClear() }
                GhosttyKeyChip(label = "|") { commandInput += " | " }
                GhosttyKeyChip(label = "~") { commandInput += "~" }
                GhosttyKeyChip(label = "fastfetch") { onSendCommand("fastfetch") }
                GhosttyKeyChip(label = "tailscale") { onSendCommand("tailscale status") }
                GhosttyKeyChip(label = "nvidia-smi") { onSendCommand("nvidia-smi") }
                GhosttyKeyChip(label = "docker ps") { onSendCommand("docker ps") }
                GhosttyKeyChip(label = "htop") { onSendCommand("htop") }
                GhosttyKeyChip(label = "imperial-status") { onSendCommand("imperial-status") }
            }
        }

        // INPUT FIELD & SEND BUTTON
        Surface(
            color = Color(0xFF0F1118),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isConnected) "$" else ">",
                    color = if (isConnected) Color(0xFF00E676) else Color.Cyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )

                OutlinedTextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    placeholder = { Text(if (isConnected) "Escribe comando remoto (ej: ls, fastfetch, docker ps)..." else "Escribe 'imperial' o 'ssh <perfil>'...", fontSize = 12.sp, color = Color.Gray) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("terminal_input_field"),
                    shape = RoundedCornerShape(8.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E676),
                        unfocusedBorderColor = Color(0xFF37474F),
                        focusedContainerColor = Color(0xFF141721),
                        unfocusedContainerColor = Color(0xFF141721)
                    ),
                    singleLine = true
                )

                IconButton(
                    onClick = {
                        if (commandInput.isNotBlank()) {
                            onSendCommand(commandInput)
                            commandInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF00E676))
                        .testTag("btn_send_terminal_command")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color.Black)
                }
            }
        }
    }
}

@Composable
fun GhosttyKeyChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF212638),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            color = Color(0xFF80D8FF),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 2: PROFILES VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun SshProfilesView(
    profiles: List<SshProfileEntity>,
    activeProfileId: String?,
    onConnect: (SshProfileEntity) -> Unit,
    onDelete: (String) -> Unit,
    onAddProfileClick: () -> Unit,
    onConnectImperial: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🖥️ Perfiles de Servidores SSH",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Conexiones guardadas con Tailscale MagicDNS y autenticación segura.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onAddProfileClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_add_ssh_profile")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo")
                }
            }
        }

        // HERO CARD: IMPERIAL AI CLUSTER
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⭐ Imperial AI Server (Cluster 01)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Tailscale SSH Active",
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text("Host: imperial-ai-cluster-01.internal.ts.net (Port 22)", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    Text("Usuario: imperial | Direct: /home/imperial/workspace", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Button(
                        onClick = onConnectImperial,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_connect_hero_imperial"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Iniciar Sesión Terminal Ghostty", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(profiles) { profile ->
            val isConnected = profile.id == activeProfileId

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
                            text = profile.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        if (profile.isTailscaleSsh) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF00B0FF).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Tailscale WireGuard",
                                    color = Color(0xFF00B0FF),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text("`ssh ${profile.username}@${profile.host}:${profile.port}`", fontFamily = FontFamily.Monospace, fontSize = 12.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auth: ${profile.authType}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (profile.id != "prof-imperial-ai") {
                                IconButton(onClick = { onDelete(profile.id) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Button(
                                onClick = { onConnect(profile) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isConnected) Color(0xFF00E676) else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(if (isConnected) "Conectado" else "Conectar")
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// TAB 3: KEYGEN & VAULT VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun SshKeygenView(
    keys: List<SshKeyEntity>,
    onGenerateKeyClick: () -> Unit,
    onCopyKey: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🔑 Bóveda de Claves SSH (/ssh-keygen)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Generación y gestión de claves Ed25519 y RSA con almacenamiento cifrado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onGenerateKeyClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_generate_new_ssh_key")
                ) {
                    Icon(Icons.Default.VpnKey, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Generar Clave")
                }
            }
        }

        items(keys) { key ->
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
                            text = key.keyName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = key.keyType,
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text("Fingerprint: ${key.fingerprint}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Surface(
                        color = Color(0xFF121212),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = key.publicKey,
                            color = Color(0xFF80D8FF),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔒 Clave privada cifrada en Room", fontSize = 11.sp, color = Color(0xFF00E676))

                        OutlinedButton(
                            onClick = { onCopyKey(key.publicKey) },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copiar Clave Pública", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
