package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CodeStudioAiProposalEntity
import com.example.data.local.CodeStudioBuildJobEntity
import com.example.data.local.CodeStudioFileEntity
import com.example.engine.CodeCompletionItem
import com.example.engine.TokenType
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch

enum class CodeStudioTab(val title: String, val icon: String) {
    EDITOR("Editor Sora", "💻"),
    AI_DIFF("Diff IA & Acciones", "✨"),
    FILES_SAF("Archivos & SAF", "📂"),
    BUILD_SANDBOX("Compilador & APK", "⚡")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImperialCodeStudioScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeFile by viewModel.codeStudioActiveFile.collectAsState()
    val files by viewModel.codeStudioFiles.collectAsState()
    val currentProposal by viewModel.codeStudioCurrentProposal.collectAsState()
    val buildJobs by viewModel.codeStudioBuildJobs.collectAsState()
    val activeBuildJob by viewModel.codeStudioActiveBuildJob.collectAsState()
    val sandboxOutput by viewModel.codeStudioSandboxOutput.collectAsState()

    var selectedTab by remember { mutableStateOf(CodeStudioTab.EDITOR) }
    var editorText by remember(activeFile?.filePath, activeFile?.lastModified) {
        mutableStateOf(activeFile?.content ?: "")
    }

    var showGenerateDialog by remember { mutableStateOf(false) }
    var promptInput by remember { mutableStateOf("") }
    var selectedLanguageInput by remember { mutableStateOf("kotlin") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    // SAF (Storage Access Framework) launcher for opening documents securely
    val safFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val content = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
                val fileName = uri.lastPathSegment?.substringAfterLast("/") ?: "imported_document.kt"
                viewModel.codeStudioImportSafFile(uri.toString(), fileName, content)
                scope.launch {
                    snackbarHostState.showSnackbar("Archivo importado vía SAF: $fileName")
                }
            } catch (e: Exception) {
                scope.launch {
                    snackbarHostState.showSnackbar("Error leyendo archivo SAF: ${e.message}")
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Imperial Code Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF7C4DFF).copy(alpha = 0.2f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF7C4DFF))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = (activeFile?.language ?: "KOTLIN").uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB388FF)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${activeFile?.fileName ?: "Sin archivo"} // Sora-Editor Tree-Sitter AST & Sandbox",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button_code_studio")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    // Quick AI Generate Button
                    IconButton(
                        onClick = { showGenerateDialog = true },
                        modifier = Modifier.testTag("btn_quick_ai_generate")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Generar Código IA", tint = Color(0xFFFFD700))
                    }

                    // Run Local Build Button
                    IconButton(
                        onClick = {
                            viewModel.codeStudioUpdateContent(editorText)
                            viewModel.codeStudioCompileLocal()
                            selectedTab = CodeStudioTab.BUILD_SANDBOX
                            scope.launch {
                                snackbarHostState.showSnackbar("Compilación local iniciada en sandbox.")
                            }
                        },
                        modifier = Modifier.testTag("btn_quick_compile_local")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Compilar", tint = Color(0xFF00E676))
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
            // TAB SELECTOR ROW
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.fillMaxWidth()
            ) {
                CodeStudioTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text(
                                text = "${tab.icon} ${tab.title}",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tab_code_${tab.name.lowercase()}")
                    )
                }
            }

            // FILE TRAY (HORIZONTAL TABS FOR OPEN FILES)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(files) { file ->
                        val isSelected = file.filePath == activeFile?.filePath
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            tonalElevation = if (isSelected) 2.dp else 0.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.codeStudioUpdateContent(editorText)
                                    viewModel.codeStudioOpenFile(file.filePath)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = file.fileName,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                if (file.isSafBacked) {
                                    Text("SAF", fontSize = 9.sp, color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // TAB VIEWS
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    CodeStudioTab.EDITOR -> {
                        SoraEditorView(
                            activeFile = activeFile,
                            editorText = editorText,
                            onTextChange = { newText ->
                                editorText = newText
                                viewModel.codeStudioUpdateContent(newText)
                            },
                            viewModel = viewModel,
                            onTriggerAiFix = {
                                viewModel.codeStudioUpdateContent(editorText)
                                viewModel.codeStudioAiFix()
                                selectedTab = CodeStudioTab.AI_DIFF
                            },
                            onTriggerAiExplain = {
                                viewModel.codeStudioUpdateContent(editorText)
                                selectedTab = CodeStudioTab.AI_DIFF
                            }
                        )
                    }

                    CodeStudioTab.AI_DIFF -> {
                        AiDiffProposalView(
                            proposal = currentProposal,
                            activeFile = activeFile,
                            onAccept = {
                                viewModel.codeStudioAcceptProposal()
                                scope.launch { snackbarHostState.showSnackbar("Diff aceptado y aplicado al código.") }
                            },
                            onReject = {
                                viewModel.codeStudioRejectProposal()
                                scope.launch { snackbarHostState.showSnackbar("Propuesta de IA rechazada.") }
                            },
                            onGenerate = { prompt, lang ->
                                viewModel.codeStudioAiGenerate(prompt, lang)
                            },
                            onFix = {
                                viewModel.codeStudioAiFix()
                            },
                            onExplain = {
                                viewModel.codeStudioAiExplain()
                            }
                        )
                    }

                    CodeStudioTab.FILES_SAF -> {
                        FilesAndSafManagerView(
                            files = files,
                            activeFile = activeFile,
                            onOpenFile = { path ->
                                viewModel.codeStudioOpenFile(path)
                                selectedTab = CodeStudioTab.EDITOR
                            },
                            onOpenSafPicker = {
                                safFilePickerLauncher.launch(arrayOf("*/*"))
                            },
                            onExportToClipboard = {
                                clipboardManager.setText(AnnotatedString(editorText))
                                scope.launch { snackbarHostState.showSnackbar("Contenido del archivo copiado al portapapeles.") }
                            }
                        )
                    }

                    CodeStudioTab.BUILD_SANDBOX -> {
                        CompilerAndSandboxView(
                            buildJobs = buildJobs,
                            activeBuildJob = activeBuildJob,
                            sandboxLogs = sandboxOutput,
                            onCompileLocal = { viewModel.codeStudioCompileLocal() },
                            onCompileRemote = { viewModel.codeStudioCompileRemote() },
                            onCopyLogs = { logs ->
                                clipboardManager.setText(AnnotatedString(logs))
                                scope.launch { snackbarHostState.showSnackbar("Logs de compilación copiados.") }
                            },
                            onDownloadApk = {
                                val info = viewModel.codeStudioGetApkDownloadInfo()
                                clipboardManager.setText(AnnotatedString(info))
                                scope.launch { snackbarHostState.showSnackbar("Información y enlace de descarga del APK copiados.") }
                            }
                        )
                    }
                }
            }
        }
    }

    // AI GENERATE DIALOG
    if (showGenerateDialog) {
        AlertDialog(
            onDismissRequest = { showGenerateDialog = false },
            title = { Text("Generador de Código Inteligente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Describe el módulo o componente que deseas generar con tipado estricto y buenas prácticas:")
                    OutlinedTextField(
                        value = promptInput,
                        onValueChange = { promptInput = it },
                        label = { Text("Descripción del código (ej: ViewModel para descargas)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_ai_code_prompt")
                    )

                    Text("Lenguaje Objetivo:")
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("kotlin", "java", "python", "typescript", "javascript", "cpp", "sql").forEach { l ->
                            FilterChip(
                                selected = selectedLanguageInput == l,
                                onClick = { selectedLanguageInput = l },
                                label = { Text(l.uppercase()) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (promptInput.isNotBlank()) {
                            viewModel.codeStudioAiGenerate(promptInput, selectedLanguageInput)
                            showGenerateDialog = false
                            selectedTab = CodeStudioTab.AI_DIFF
                        }
                    },
                    modifier = Modifier.testTag("btn_confirm_ai_generate")
                ) {
                    Text("Generar Diff")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGenerateDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// 1. SORA-EDITOR VIEW (Advanced Code Editor with Tree-Sitter & Snippets)
// ─────────────────────────────────────────────────────────────

@Composable
fun SoraEditorView(
    activeFile: CodeStudioFileEntity?,
    editorText: String,
    onTextChange: (String) -> Unit,
    viewModel: ImperialChatViewModel,
    onTriggerAiFix: () -> Unit,
    onTriggerAiExplain: () -> Unit
) {
    val language = activeFile?.language ?: "kotlin"
    val completions = remember(editorText) {
        val lastWord = editorText.split(Regex("""\s+""")).lastOrNull() ?: ""
        viewModel.imperialCodeStudioEngine.getCompletions(lastWord, language)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // QUICK CODE COMPLETION CHIP TRAY
        Surface(
            color = Color(0xFF141721),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚡ Snippets:", fontSize = 10.sp, color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold)
                completions.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF232838),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val updated = if (editorText.isBlank()) item.insertText else "$editorText\n${item.insertText}"
                                onTextChange(updated)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(item.label, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
                            Text("(${item.kind})", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // ACTION BUTTONS BAR (CORREGIR, EXPLICAR, FORMATEAR)
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onTriggerAiFix,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_editor_fix_ai")
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Corregir IA", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onTriggerAiExplain,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_editor_explain_ai")
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Explicar AST", fontSize = 11.sp)
                    }
                }

                Text(
                    text = "${editorText.lines().size} líneas | ${editorText.length} chars",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // TEXT EDITOR WITH LINE NUMBERS (Dark Monospace Sora Canvas)
        Surface(
            color = Color(0xFF0F111A),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                // Line Numbers Gutter
                val lineCount = maxOf(1, editorText.lines().size)
                val lineNumbers = (1..lineCount).joinToString("\n") { it.toString().padStart(3, ' ') }
                Text(
                    text = lineNumbers,
                    color = Color(0xFF4C566A),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .verticalScroll(rememberScrollState())
                )

                // Editable Code Input
                OutlinedTextField(
                    value = editorText,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("sora_code_editor_field"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFD8DEE9)
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. AI DIFF PROPOSAL VIEW (Unified Diff & Safe Approval Gate)
// ─────────────────────────────────────────────────────────────

@Composable
fun AiDiffProposalView(
    proposal: CodeStudioAiProposalEntity?,
    activeFile: CodeStudioFileEntity?,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onGenerate: (String, String) -> Unit,
    onFix: () -> Unit,
    onExplain: () -> String
) {
    var explainText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI ACTIONS HERO CARD
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🤖 Acciones de Inteligencia Artificial (IA Modular)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Ejecuta acciones especializadas con flujo seguro de aprobación previa mediante Diff visual:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onFix,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_action_ai_fix")
                        ) {
                            Text("🔧 CORREGIR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { explainText = onExplain() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).testTag("btn_action_ai_explain")
                        ) {
                            Text("💡 EXPLICAR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // EXPLANATION SECTION IF TRIGGERED
        if (explainText.isNotBlank()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141721)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🧠 Análisis Sintáctico y Arquitectura", color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(text = explainText, color = Color(0xFFD8DEE9), fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }

        // ACTIVE PROPOSAL DIFF SECTION
        if (proposal == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay propuestas de diff pendientes. Pulsa 'CORREGIR' o 'Generar' para iniciar el flujo seguro.")
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Propuesta IA: ${proposal.actionType}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("Archivo: ${proposal.filePath}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when (proposal.status) {
                                    "ACCEPTED" -> Color(0xFF00E676).copy(alpha = 0.2f)
                                    "REJECTED" -> Color(0xFFFF5252).copy(alpha = 0.2f)
                                    else -> Color(0xFFFFD700).copy(alpha = 0.2f)
                                }
                            ) {
                                Text(
                                    text = proposal.status,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = when (proposal.status) {
                                        "ACCEPTED" -> Color(0xFF00E676)
                                        "REJECTED" -> Color(0xFFFF5252)
                                        else -> Color(0xFFFFD700)
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text("Explicación del cambio: ${proposal.explanation}", fontSize = 12.sp)

                        // UNIFIED DIFF CODE BOX
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF0A0C12),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("📄 Diff Unificado (Unified Diff Format):", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                proposal.unifiedDiff.lines().forEach { diffLine ->
                                    val (lineColor, bgColor) = when {
                                        diffLine.startsWith("+") -> Color(0xFF00E676) to Color(0xFF00E676).copy(alpha = 0.1f)
                                        diffLine.startsWith("-") -> Color(0xFFFF5252) to Color(0xFFFF5252).copy(alpha = 0.1f)
                                        diffLine.startsWith("@@") -> Color(0xFF80D8FF) to Color.Transparent
                                        else -> Color(0xFFD8DEE9) to Color.Transparent
                                    }

                                    Surface(
                                        color = bgColor,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = diffLine,
                                            color = lineColor,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // APPROVAL GATE CONTROLS
                        if (proposal.status == "PENDING") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onReject,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252)),
                                    modifier = Modifier.weight(1f).testTag("btn_reject_proposal")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Rechazar")
                                }

                                Button(
                                    onClick = onAccept,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                    modifier = Modifier.weight(1f).testTag("btn_accept_proposal")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Aprobar & Aplicar", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. FILES & SAF MANAGER VIEW (Storage Access Framework)
// ─────────────────────────────────────────────────────────────

@Composable
fun FilesAndSafManagerView(
    files: List<CodeStudioFileEntity>,
    activeFile: CodeStudioFileEntity?,
    onOpenFile: (String) -> Unit,
    onOpenSafPicker: () -> Unit,
    onExportToClipboard: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SAF HERO BANNER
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
                        Text("📁 Storage Access Framework (SAF)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.2f)
                        ) {
                            Text("Google Play Compliant", color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Text("Gestión de archivos con permisos mínimos según las políticas de Google Play mediante el selector de documentos de Android.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenSafPicker,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("btn_saf_pick_file")
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Abrir SAF", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = onExportToClipboard,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("btn_saf_export_clipboard")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Exportar Código", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // PROJECT FILE LIST
        item {
            Text("🗂️ Árbol de Archivos del Proyecto:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        }

        items(files) { file ->
            val isSelected = file.filePath == activeFile?.filePath
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenFile(file.filePath) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(file.fileName, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        Text(file.filePath, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF7C4DFF).copy(alpha = 0.2f)
                    ) {
                        Text(file.language.uppercase(), color = Color(0xFFB388FF), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. COMPILER & SANDBOX VIEW (Local / Remote Builds & APK Delivery)
// ─────────────────────────────────────────────────────────────

@Composable
fun CompilerAndSandboxView(
    buildJobs: List<CodeStudioBuildJobEntity>,
    activeBuildJob: CodeStudioBuildJobEntity?,
    sandboxLogs: String,
    onCompileLocal: () -> Unit,
    onCompileRemote: () -> Unit,
    onCopyLogs: (String) -> Unit,
    onDownloadApk: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // BUILD ACTIONS HERO CARD
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("⚡ Motor de Compilación y Sandbox", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Soporte para builds locales aislados en sandbox (OpenSandbox / bubblewrap) y compilación remota distribuida en GitHub Actions / servidor SSH.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCompileLocal,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_build_local_sandbox")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compilar Local", fontSize = 11.sp)
                        }

                        Button(
                            onClick = onCompileRemote,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).testTag("btn_build_remote_gh")
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compilar Remoto", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // APK DELIVERY CARD
        if (activeBuildJob != null && activeBuildJob.status == "SUCCESS") {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF004D40).copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00E676))
                                Text("APK Compilado Disponible", fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
                            }
                            Text("${activeBuildJob.apkSizeMb} MB", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF80D8FF))
                        }

                        Text("• Archivo: ${activeBuildJob.buildTarget}", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Text("• Firma: v2/v3 APK Signature Scheme verificado", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Button(
                            onClick = onDownloadApk,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("btn_download_apk_artifact")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Obtener Información y Enlace de APK", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // LOG OUTPUT BOX
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0C12)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💻 Logs de Sandbox & Compilación", color = Color(0xFF80D8FF), fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onCopyLogs(sandboxLogs.ifBlank { activeBuildJob?.buildLogs ?: "" }) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                        }
                    }

                    Text(
                        text = sandboxLogs.ifBlank { activeBuildJob?.buildLogs ?: "[Sandbox Engine Ready. Execute compilation to view stdout]" },
                        color = Color(0xFFE0E0E0),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // HISTORICAL BUILDS
        item {
            Text("📜 Historial de Compilaciones:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        }

        items(buildJobs) { job ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(job.buildTarget, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("${job.buildType} | ${job.apkSizeMb} MB", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (job.status == "SUCCESS") Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFFFF5252).copy(alpha = 0.2f)
                    ) {
                        Text(job.status, color = if (job.status == "SUCCESS") Color(0xFF00E676) else Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }
        }
    }
}
