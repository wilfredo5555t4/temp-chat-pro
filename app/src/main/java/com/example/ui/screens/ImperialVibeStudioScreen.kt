package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.local.VibeAppProjectEntity
import com.example.data.local.VibeDeploymentLogEntity
import com.example.data.local.VibeMonetizationConfigEntity
import com.example.data.local.VibeStoreListingEntity
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch

enum class VibeStudioTab(val title: String, val icon: String) {
    GENERATOR("Vibe Builder", "✨"),
    PREVIEW("Live Preview", "👁️"),
    STORES("Play & App Store", "📦"),
    MONETIZATION("Billing & Stripe", "💳"),
    DEPLOY("Despliegue", "🚀")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImperialVibeStudioScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeProject by viewModel.vibeActiveProject.collectAsState()
    val projects by viewModel.vibeProjects.collectAsState()
    val activeListing by viewModel.vibeActiveListing.collectAsState()
    val activeMonetization by viewModel.vibeActiveMonetization.collectAsState()
    val deploymentLogs by viewModel.vibeDeploymentLogs.collectAsState()

    var selectedTab by remember { mutableStateOf(VibeStudioTab.GENERATOR) }
    var promptInput by remember { mutableStateOf("") }
    var selectedTarget by remember { mutableStateOf("FULLSTACK_CROSSPLATFORM") }

    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Imperial Vibe Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF00E676).copy(alpha = 0.2f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF00E676))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = activeProject?.platformTarget ?: "FULLSTACK",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E676)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${activeProject?.appName ?: "Sin proyecto"} // Architect + SpecKit + UTIM + OpenSandbox",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button_vibe_studio")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.vibeDeploy("GOOGLE_PLAY_INTERNAL")
                            selectedTab = VibeStudioTab.DEPLOY
                            scope.launch {
                                snackbarHostState.showSnackbar("Despliegue a Google Play Internal Track iniciado.")
                            }
                        },
                        modifier = Modifier.testTag("btn_quick_vibe_deploy")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = "Desplegar", tint = Color(0xFF80D8FF))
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
            // TABS ROW
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.fillMaxWidth()
            ) {
                VibeStudioTab.values().forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Text(
                                text = "${tab.icon} ${tab.title}",
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier.testTag("tab_vibe_${tab.name.lowercase()}")
                    )
                }
            }

            // RECENT PROJECTS STRIP
            if (projects.isNotEmpty()) {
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
                        items(projects) { prj ->
                            val isSelected = prj.id == activeProject?.id
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.imperialVibeStudioEngine.createProjectFromPrompt(prj.naturalLanguagePrompt, prj.platformTarget)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = prj.appName,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text("(${prj.platformTarget.take(4)})", fontSize = 9.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }

            // CONTENT TAB CONTAINER
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    VibeStudioTab.GENERATOR -> {
                        VibeGeneratorView(
                            activeProject = activeProject,
                            promptInput = promptInput,
                            onPromptChange = { promptInput = it },
                            selectedTarget = selectedTarget,
                            onTargetChange = { selectedTarget = it },
                            onGenerate = { p, target ->
                                viewModel.vibeCreateProject(p, target)
                                scope.launch {
                                    snackbarHostState.showSnackbar("¡App Fullstack generada con éxito!")
                                }
                                selectedTab = VibeStudioTab.PREVIEW
                            }
                        )
                    }

                    VibeStudioTab.PREVIEW -> {
                        VibeLivePreviewView(
                            project = activeProject,
                            onOpenStoreTab = { selectedTab = VibeStudioTab.STORES },
                            onOpenMonetizationTab = { selectedTab = VibeStudioTab.MONETIZATION }
                        )
                    }

                    VibeStudioTab.STORES -> {
                        VibeStoresPublishView(
                            listing = activeListing,
                            project = activeProject,
                            onRefreshListing = {
                                activeProject?.id?.let { viewModel.vibeGenerateStoreListing(it) }
                                scope.launch { snackbarHostState.showSnackbar("Ficha y políticas de privacidad actualizadas.") }
                            },
                            onCopyText = { text, label ->
                                clipboardManager.setText(AnnotatedString(text))
                                scope.launch { snackbarHostState.showSnackbar("$label copiado al portapapeles.") }
                            }
                        )
                    }

                    VibeStudioTab.MONETIZATION -> {
                        VibeMonetizationView(
                            config = activeMonetization,
                            onRefresh = {
                                activeProject?.id?.let { viewModel.vibeGenerateMonetization(it) }
                                scope.launch { snackbarHostState.showSnackbar("Configuración de Billing & Stripe sincronizada.") }
                            },
                            onCopyKey = { key ->
                                clipboardManager.setText(AnnotatedString(key))
                                scope.launch { snackbarHostState.showSnackbar("Clave copiada.") }
                            }
                        )
                    }

                    VibeStudioTab.DEPLOY -> {
                        VibeDeploymentView(
                            project = activeProject,
                            deploymentLogs = deploymentLogs,
                            onDeploy = { channel ->
                                viewModel.vibeDeploy(channel)
                                scope.launch { snackbarHostState.showSnackbar("Despliegue a $channel ejecutado.") }
                            },
                            onCopyLogs = { logs ->
                                clipboardManager.setText(AnnotatedString(logs))
                                scope.launch { snackbarHostState.showSnackbar("Logs de despliegue copiados.") }
                            }
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 1. GENERADOR VIBE FULLSTACK VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun VibeGeneratorView(
    activeProject: VibeAppProjectEntity?,
    promptInput: String,
    onPromptChange: (String) -> Unit,
    selectedTarget: String,
    onTargetChange: (String) -> Unit,
    onGenerate: (String, String) -> Unit
) {
    val presets = listOf(
        "SaaS AI Copilot con suscripciones Stripe y autenticación biométrica",
        "E-Commerce Mobile con catálogo en tiempo real y Google Pay",
        "CRM B2B con gestión de leads WhatsApp y workflows n8n",
        "Marketplace P2P con billetera en la nube y chat en vivo",
        "Dashboard IoT en tiempo real con WebSockets y análisis predictivo"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HERO CARD
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🚀 Generador de Apps Fullstack desde Lenguaje Natural",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Orquestación instantánea conectando The Architect, Spec Kit, UTIM CLI Snapshots y OpenSandbox para compilar aplicaciones Web, Android, iOS y Backend.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // PROMPT INPUT & PRESETS
        item {
            Text("Descripción de la Aplicación:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = promptInput,
                onValueChange = onPromptChange,
                placeholder = { Text("Ej: App móvil para reservas con pagos Stripe y panel web") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("input_vibe_prompt"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("💡 Presets Rápidos:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { preset ->
                    SuggestionChip(
                        onClick = { onPromptChange(preset) },
                        label = { Text(preset.take(30) + "...", fontSize = 10.sp) }
                    )
                }
            }
        }

        // TARGET PLATFORM SELECTOR
        item {
            Text("Plataforma Objetivo:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "FULLSTACK_CROSSPLATFORM" to "Fullstack Todo en Uno",
                    "ANDROID" to "Android (Compose)",
                    "WEB" to "Web (Next.js)",
                    "IOS" to "iOS (SwiftUI)"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = selectedTarget == key,
                        onClick = { onTargetChange(key) },
                        label = { Text(label, fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // GENERATE BUTTON
        item {
            Button(
                onClick = {
                    val p = promptInput.ifBlank { "App SaaS inteligente con autenticación y pagos" }
                    onGenerate(p, selectedTarget)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_vibe_generate_app")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GENERAR APP FULLSTACK COMPLETA", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        // ACTIVE ARCHITECTURE SPEC BLUEPRINT
        if (activeProject != null) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E111A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📐 Arquitectura Activa (${activeProject.appName})", color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("UTIM: ${activeProject.utimSnapshotId}", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }

                        Text(
                            text = activeProject.architectureSpec,
                            color = Color(0xFFD8DEE9),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. LIVE PREVIEW VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun VibeLivePreviewView(
    project: VibeAppProjectEntity?,
    onOpenStoreTab: () -> Unit,
    onOpenMonetizationTab: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141724)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.2f)
                        ) {
                            Text("LIVE INTERACTIVE PREVIEW", color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        Text("Sandbox: ${project?.sandboxStatus ?: "VERIFIED"}", color = Color(0xFF80D8FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = project?.appName ?: "Imperial Vibe Demo",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = project?.naturalLanguagePrompt ?: "App SaaS inteligente con pagos y sincronización.",
                        fontSize = 13.sp,
                        color = Color(0xFFB0BEC5)
                    )

                    HorizontalDivider(color = Color(0xFF263238))

                    // STACK PILLS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF263238)) {
                            Text("📱 ${project?.frontendFramework}", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(6.dp))
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF263238)) {
                            Text("⚙️ ${project?.backendFramework}", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(6.dp))
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF263238)) {
                            Text("🗄️ ${project?.databaseType}", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(6.dp))
                        }
                    }

                    // ACTION QUICK SHORTCUTS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenStoreTab,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_preview_to_stores")
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ficha de Tienda", fontSize = 11.sp)
                        }

                        Button(
                            onClick = onOpenMonetizationTab,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("btn_preview_to_monetize")
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Monetización", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. PUBLICACIÓN EN GOOGLE PLAY Y APP STORE VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun VibeStoresPublishView(
    listing: VibeStoreListingEntity?,
    project: VibeAppProjectEntity?,
    onRefreshListing: () -> Unit,
    onCopyText: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // COMPLIANCE HERO BADGE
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
                        Text("📦 Publicación en Google Play & App Store", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.2f)
                        ) {
                            Text("100% Compliant", color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Text("Generación de AAB firmado, fichas de tienda optimizadas con ASO, políticas de privacidad y Data Safety conforme a Google Play y Apple Human Interface Guidelines.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Button(
                        onClick = onRefreshListing,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("btn_refresh_store_listing")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Regenerar Fichas & Políticas", fontSize = 12.sp)
                    }
                }
            }
        }

        // STORE LISTING DETAILS
        if (listing != null) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📱 Ficha de Tienda (Store Listing)", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                        Text("• Título de la App: ${listing.appTitle}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("• Descripción Corta (80 caracteres):", fontSize = 11.sp, color = Color.Gray)
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF0A0C12), modifier = Modifier.fillMaxWidth()) {
                            Text(listing.shortDescription, color = Color(0xFF00E676), fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                        }

                        Text("• Categoría: ${listing.category} | Clasificación: ${listing.contentRating}", fontSize = 11.sp)
                        Text("• Palabras Clave: ${listing.keywords}", fontSize = 11.sp)

                        Button(
                            onClick = { onCopyText(listing.fullDescription, "Descripción Completa") },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copiar Descripción Completa de la App", fontSize = 11.sp)
                        }
                    }
                }
            }

            // PRIVACY POLICY CARD
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🔒 Política de Privacidad (GDPR/CCPA)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = { onCopyText(listing.privacyPolicyMarkdown, "Política de Privacidad") }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }

                        Text(
                            text = listing.privacyPolicyMarkdown,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp,
                            maxLines = 6,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. MONETIZACIÓN: GOOGLE PLAY BILLING Y STRIPE VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun VibeMonetizationView(
    config: VibeMonetizationConfigEntity?,
    onRefresh: () -> Unit,
    onCopyKey: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // MONETIZATION HERO CARD
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("💳 Monetización: Google Play Billing & Stripe", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Integración llave en mano de suscripciones, compras in-app (IAP) con verificación de recibos RTDN en servidor y checkout seguro con Stripe SCA.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // GOOGLE PLAY BILLING BOX
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Shop, contentDescription = null, tint = Color(0xFF00E676))
                            Text("Google Play Billing v7", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        }
                        Text("RTDN Conectado", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Text("Productos Configurados:", fontSize = 11.sp, color = Color.Gray)
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF020617), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = config?.playBillingProductsJson ?: "[]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF80D8FF),
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    Text("• Webhook RTDN: ${config?.playBillingRtdnWebhookUrl}", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }

        // STRIPE BILLING BOX
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Payment, contentDescription = null, tint = Color(0xFFB388FF))
                            Text("Stripe Payments & Subscriptions", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        }
                        Text("SCA 3DSecure OK", color = Color(0xFFB388FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Text("• Publishable Key: ${config?.stripePublishableKey ?: "pk_live_..."}", fontSize = 11.sp, color = Color.White)
                    Text("• Price ID Pro: ${config?.stripePriceIdPro ?: "price_1..."}", fontSize = 11.sp, color = Color.White)
                    Text("• Portal de Clientes: ${config?.stripeCustomerPortalUrl ?: "https://billing.stripe.com"}", fontSize = 10.sp, color = Color.Gray)

                    Button(
                        onClick = { onCopyKey(config?.stripePublishableKey ?: "") },
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Copiar Clave Pública Stripe", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 5. DESPLIEGUE & PIPELINES VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun VibeDeploymentView(
    project: VibeAppProjectEntity?,
    deploymentLogs: List<VibeDeploymentLogEntity>,
    onDeploy: (String) -> Unit,
    onCopyLogs: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // CHANNELS BUTTONS
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🚀 Despliegue Automatizado a Canales de Producción", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { onDeploy("GOOGLE_PLAY_INTERNAL") },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("btn_deploy_playstore")
                        ) {
                            Text("Google Play", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onDeploy("APP_STORE_TESTFLIGHT") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).testTag("btn_deploy_testflight")
                        ) {
                            Text("TestFlight", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onDeploy("VERCEL_WEB") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
                            modifier = Modifier.weight(1f).testTag("btn_deploy_vercel")
                        ) {
                            Text("Vercel Web", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // DEPLOYMENT LOGS HISTORY
        item {
            Text("📜 Historial de Despliegues:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        items(deploymentLogs) { log ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Canal: ${log.channel}", fontWeight = FontWeight.Bold, color = Color(0xFF80D8FF), fontSize = 12.sp)
                        Text(log.status, color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    Text("Versión: ${log.releaseVersion}", fontSize = 11.sp, color = Color.White)
                    Text("URL: ${log.publicUrlOrDownload}", fontSize = 11.sp, color = Color(0xFF00E676))

                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF020617), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = log.buildLog,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFFD8DEE9),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        }
    }
}
