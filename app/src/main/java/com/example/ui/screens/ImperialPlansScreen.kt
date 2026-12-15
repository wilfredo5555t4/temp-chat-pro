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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CommunityCollaborationEntity
import com.example.data.local.ImperialUserPlanEntity
import com.example.ui.ImperialChatViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PlansTab(val title: String, val icon: String) {
    PLANS("Planes y Precios", "💎"),
    CONSENT("Consentimiento", "📝"),
    COMMUNITY("Comunidad & Estado", "🌐")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImperialPlansScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userPlan by viewModel.userPlan.collectAsState()
    val communityMetrics by viewModel.communityMetrics.collectAsState()

    var selectedTab by remember { mutableStateOf(PlansTab.PLANS) }
    var showConsentDialog by remember { mutableStateOf(false) }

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
                                text = "Planes y Suscripciones",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val (badgeColor, badgeText) = when (userPlan.planType) {
                                "ULTRA" -> Color(0xFFFFD700) to "ULTRA ($100)"
                                "PREMIUM" -> Color(0xFF80D8FF) to "PREMIUM ($50)"
                                else -> Color(0xFF00E676) to "PRUEBA (GRATIS)"
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = badgeColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = badgeText,
                                    color = badgeColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Prueba Gratis Colaborativo • Premium $50 • Ultra $100",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_plans")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val cmd = "/estado-plan"
                            val info = viewModel.imperialPlansEngine.executeSlashCommand(cmd, "")
                            clipboardManager.setText(AnnotatedString(info))
                            scope.launch { snackbarHostState.showSnackbar("Estado de suscripción copiado.") }
                        },
                        modifier = Modifier.testTag("btn_copy_plan_status")
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info del Plan", tint = Color(0xFF80D8FF))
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
            // TABS
            TabRow(
                selectedTabIndex = selectedTab.ordinal,
                modifier = Modifier.fillMaxWidth()
            ) {
                PlansTab.values().forEach { tab ->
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
                        modifier = Modifier.testTag("tab_plans_${tab.name.lowercase()}")
                    )
                }
            }

            // TAB CONTENT
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    PlansTab.PLANS -> {
                        PlansComparisonView(
                            currentPlan = userPlan,
                            onSelectPlan = { planType ->
                                if (planType == "PRUEBA" && !userPlan.consentAccepted) {
                                    showConsentDialog = true
                                } else {
                                    viewModel.planSwitch(planType)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Plan $planType activado correctamente.")
                                    }
                                }
                            },
                            onOpenConsentTab = { selectedTab = PlansTab.CONSENT }
                        )
                    }

                    PlansTab.CONSENT -> {
                        CollaborativeConsentView(
                            currentPlan = userPlan,
                            onAccept = {
                                viewModel.planAcceptConsent()
                                scope.launch {
                                    snackbarHostState.showSnackbar("✅ Consentimiento aceptado. Plan Prueba activo.")
                                }
                            },
                            onDecline = {
                                viewModel.planDeclineConsent()
                                scope.launch {
                                    snackbarHostState.showSnackbar("❌ Consentimiento no aceptado. Funciones de prueba limitadas.")
                                }
                            }
                        )
                    }

                    PlansTab.COMMUNITY -> {
                        CommunityMetricsView(
                            currentPlan = userPlan,
                            metrics = communityMetrics,
                            onCopyCommand = { cmd ->
                                clipboardManager.setText(AnnotatedString(cmd))
                                scope.launch { snackbarHostState.showSnackbar("Comando '$cmd' copiado.") }
                            }
                        )
                    }
                }
            }
        }
    }

    // DIALOGO RÁPIDO DE CONSENTIMIENTO
    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { showConsentDialog = false },
            icon = { Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = Color(0xFF00E676)) },
            title = { Text("Aviso de Consentimiento Colaborativo", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "El Plan PRUEBA (Gratis) opera bajo un modelo de innovación colaborativa comunitaria. " +
                            "Al aceptar, participas en el pool de mejora continua y disfrutas de 1 proyecto de prueba con vista previa interactiva (sin descarga de APK).",
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.planAcceptConsent()
                        viewModel.planSwitch("PRUEBA")
                        showConsentDialog = false
                        scope.launch { snackbarHostState.showSnackbar("Plan Prueba activado con consentimiento.") }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                    modifier = Modifier.testTag("btn_dialog_accept_consent")
                ) {
                    Text("ACEPTO", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.planDeclineConsent()
                        showConsentDialog = false
                    },
                    modifier = Modifier.testTag("btn_dialog_decline_consent")
                ) {
                    Text("NO ACEPTO")
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// 1. COMPARATIVA DE PLANES VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun PlansComparisonView(
    currentPlan: ImperialUserPlanEntity,
    onSelectPlan: (String) -> Unit,
    onOpenConsentTab: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // BANNER DE ESTADO ACTUAL
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tu Plan Actual: ${currentPlan.planType}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = if (currentPlan.planType == "PRUEBA") {
                                if (currentPlan.consentAccepted) "Plan Colaborativo Activo (Consentimiento ✅)" else "Consentimiento Pendiente ⚠️"
                            } else if (currentPlan.planType == "PREMIUM") {
                                "8 Apps de Chat • 50k tokens c/u • 2 Apps/mes"
                            } else {
                                "Apps y Tokens Ilimitados • Publicación Play Store ✅"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 1. PLAN PRUEBA (GRATIS)
        item {
            PlanCard(
                title = "1. PRUEBA (Gratis)",
                price = "$0 / mes",
                badge = "COLABORATIVO",
                badgeColor = Color(0xFF00E676),
                isCurrent = currentPlan.planType == "PRUEBA",
                features = listOf(
                    "✓ 1 proyecto de prueba interactivo" to true,
                    "✓ Solo vista previa (Web & Sandbox)" to true,
                    "✗ No puede descargar APK (Bloqueado)" to false,
                    "✗ No puede publicar en Google Play Store" to false,
                    "✓ Requiere Consentimiento Colaborativo" to true
                ),
                buttonText = if (currentPlan.planType == "PRUEBA") "PLAN ACTIVO" else "ACTIVAR PLAN PRUEBA",
                buttonEnabled = currentPlan.planType != "PRUEBA",
                onButtonClick = { onSelectPlan("PRUEBA") },
                extraContent = {
                    if (currentPlan.planType == "PRUEBA" && !currentPlan.consentAccepted) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFB300).copy(alpha = 0.15f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clickable { onOpenConsentTab() }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                                Text("Aviso: Debes confirmar tu consentimiento.", color = Color(0xFFFFB300), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            )
        }

        // 2. PLAN PREMIUM ($50/MES)
        item {
            PlanCard(
                title = "2. PREMIUM ($50/mes)",
                price = "$50 / mes",
                badge = "POPULAR",
                badgeColor = Color(0xFF80D8FF),
                isCurrent = currentPlan.planType == "PREMIUM",
                features = listOf(
                    "✓ 8 apps de chat incluidas" to true,
                    "✓ 50,000 tokens POR CADA app (Total: 400,000)" to true,
                    "✓ Crear 2 apps/mes básicas" to true,
                    "✓ Descarga de APK habilitada (Debug/Release)" to true,
                    "✗ NO publicar en Play Store (Exclusivo Ultra)" to false
                ),
                buttonText = if (currentPlan.planType == "PREMIUM") "PLAN ACTIVO" else "SUSCRIBIRSE POR $50/MES",
                buttonEnabled = currentPlan.planType != "PREMIUM",
                onButtonClick = { onSelectPlan("PREMIUM") }
            )
        }

        // 3. PLAN ULTRA ($100/MES)
        item {
            PlanCard(
                title = "3. ULTRA ($100/mes)",
                price = "$100 / mes",
                badge = "TODO ILIMITADO",
                badgeColor = Color(0xFFFFD700),
                isCurrent = currentPlan.planType == "ULTRA",
                features = listOf(
                    "✓ 8 apps ilimitadas" to true,
                    "✓ Tokens ilimitados en todas las apps" to true,
                    "✓ Crear apps ilimitadas (Web, Mobile, Backend)" to true,
                    "✓ SÍ publicar en Google Play Store (AAB firmado, ASO)" to true,
                    "✓ Todas las funciones avanzadas (SSH, Tree-sitter AST, Soporte 24/7)" to true
                ),
                buttonText = if (currentPlan.planType == "ULTRA") "PLAN ACTIVO" else "DESBLOQUEAR ULTRA POR $100/MES",
                buttonEnabled = currentPlan.planType != "ULTRA",
                onButtonClick = { onSelectPlan("ULTRA") }
            )
        }
    }
}

@Composable
fun PlanCard(
    title: String,
    price: String,
    badge: String,
    badgeColor: Color,
    isCurrent: Boolean,
    features: List<Pair<String, Boolean>>,
    buttonText: String,
    buttonEnabled: Boolean,
    onButtonClick: () -> Unit,
    extraContent: @Composable () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isCurrent) 2.dp else 1.dp,
                color = if (isCurrent) badgeColor else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = badge,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(price, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = badgeColor)

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                features.forEach { (feature, isPositive) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isPositive) Icons.Default.CheckCircle else Icons.Default.Cancel,
                            contentDescription = null,
                            tint = if (isPositive) Color(0xFF00E676) else Color(0xFFFF5252),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = feature,
                            fontSize = 11.sp,
                            color = if (isPositive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            extraContent()

            Button(
                onClick = onButtonClick,
                enabled = buttonEnabled,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = badgeColor,
                    disabledContainerColor = badgeColor.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_plan_${title.take(3).lowercase()}")
            ) {
                Text(
                    text = buttonText,
                    color = if (badgeColor == Color(0xFFFFD700) || badgeColor == Color(0xFF00E676)) Color.Black else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. CONSENTIMIENTO COLABORATIVO VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun CollaborativeConsentView(
    currentPlan: ImperialUserPlanEntity,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HEADER CONSENT
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1A24)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Handshake, contentDescription = null, tint = Color(0xFF00E676))
                        Text("Aviso de Consentimiento Colaborativo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(
                        text = "Términos del Plan PRUEBA (Gratis) y Gobernanza Comunitaria de Imperial Chat Pro.",
                        fontSize = 12.sp,
                        color = Color(0xFFB0BEC5)
                    )
                }
            }
        }

        // TÉRMINOS DETALLADOS
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("📜 Cláusulas de Participación:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    Text(
                        "1. MODELO COLABORATIVO:\nEl Plan Prueba proporciona acceso sin costo a 1 proyecto con previsualización en vivo en sandbox aislado. A cambio, el usuario contribuye con telemetría de rendimiento y modelos compartidos anónimos al pool comunitario.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    Text(
                        "2. LIMITACIÓN DE ARTIFACTS:\nEl usuario comprende que el Plan Prueba NO permite la descarga de ejecutables APK/AAB ni la publicación en tiendas. Para compilaciones listas para producción, se requiere Plan Premium o Ultra.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    Text(
                        "3. PRIVACIDAD Y SEGURIDAD:\nNo se compartirán contraseñas, secretos ni datos privados del usuario. Toda telemetría es cifrada bajo estándares TLS 1.3 y procesada localmente con Room.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // ESTADO DE CONSENTIMIENTO
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (currentPlan.consentAccepted) Color(0xFF1B382B) else Color(0xFF3E2723)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (currentPlan.consentAccepted) "ESTADO: CONSENTIMIENTO ACEPTADO" else "ESTADO: CONSENTIMIENTO NO ACEPTADO",
                            fontWeight = FontWeight.Bold,
                            color = if (currentPlan.consentAccepted) Color(0xFF00E676) else Color(0xFFFF5252),
                            fontSize = 12.sp
                        )
                        if (currentPlan.consentTimestamp > 0) {
                            Text(
                                text = "Firmado el: ${dateFormat.format(Date(currentPlan.consentTimestamp))}",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Icon(
                        imageVector = if (currentPlan.consentAccepted) Icons.Default.Verified else Icons.Default.GppBad,
                        contentDescription = null,
                        tint = if (currentPlan.consentAccepted) Color(0xFF00E676) else Color(0xFFFF5252)
                    )
                }
            }
        }

        // BOTONES ACEPTO / NO ACEPTO
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_consent_accept")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ACEPTO", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDecline,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_consent_decline")
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFFF5252))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NO ACEPTO", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. ESTADO Y COMUNIDAD VIEW
// ─────────────────────────────────────────────────────────────

@Composable
fun CommunityMetricsView(
    currentPlan: ImperialUserPlanEntity,
    metrics: CommunityCollaborationEntity,
    onCopyCommand: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // COMMUNITY METRICS CARD
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141926)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🌐 Red Comunitaria Imperial", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF00E676).copy(alpha = 0.2f)) {
                            Text("100% Sincronizado", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(label = "Miembros Activos", value = "${metrics.activeCommunityMembers}", modifier = Modifier.weight(1f))
                        MetricBox(label = "Tokens en Pool", value = "12.5M", modifier = Modifier.weight(1f))
                        MetricBox(label = "Apps Compartidas", value = "${metrics.sharedProjectsCount}", modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // COMANDOS SLASH DISPONIBLES
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("⌨️ Comandos Slash de Planes:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    listOf(
                        "/plan-gratis" to "Activa el Plan Prueba (Gratis colaborativo)",
                        "/plan-premium" to "Activa el Plan Premium ($50/mes, 8 apps, 50k tokens c/u)",
                        "/plan-ultra" to "Activa el Plan Ultra ($100/mes, todo ilimitado + Play Store)",
                        "/estado-plan" to "Consulta el desglose y consumo de tu suscripción",
                        "/estado-comunidad" to "Visualiza las estadísticas de la red comunitaria"
                    ).forEach { (cmd, desc) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0A0C12),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCopyCommand(cmd) }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(cmd, color = Color(0xFF00E676), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(desc, color = Color.Gray, fontSize = 10.sp)
                                }
                                Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0A0D14),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color(0xFF80D8FF))
            Text(label, fontSize = 9.sp, color = Color.Gray, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}
