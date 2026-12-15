package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.local.Imperial3dMaterialEntity
import com.example.engine.Model3D
import com.example.engine.Point3D
import com.example.ui.ImperialChatViewModel
import java.io.File
import java.util.Locale
import kotlin.math.sqrt

// Paleta Imperial Estricta — CERO MORADO
private val ImperialBgDark = Color(0xFF05070A)
private val ImperialSurfaceDark = Color(0xFF0F172A)
private val ImperialBorder = Color(0xFF1E293B)
private val ImperialGold = Color(0xFFD4AF37)
private val ImperialEmerald = Color(0xFF10B981)
private val ImperialBlue = Color(0xFF3B82F6)
private val ImperialCyan = Color(0xFF06B6D4)
private val ImperialOrange = Color(0xFFF97316)
private val ImperialRed = Color(0xFFEF4444)
private val ImperialTextWhite = Color(0xFFF8FAFC)
private val ImperialTextMuted = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Imperial3dScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val engine = viewModel.imperial3dEngine

    val projects by engine.projects.collectAsState()
    val materials by engine.materials.collectAsState()
    val simulations by engine.simulations.collectAsState()
    val latestResult by engine.latestResult.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    // 0: Simulación Física
    // 1: Visor 3D Interactivo
    // 2: Materiales & Fórmulas
    // 3: Diagramas & Gráficos
    // 4: Reporte PDF
    // 5: Historial

    var generatedPdfFile by remember { mutableStateOf<File?>(null) }
    var showNewProjectDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ImperialBgDark,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Logo Imperial 36dp con reborde dorado
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(ImperialSurfaceDark, CircleShape)
                                .background(ImperialGold.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "👑",
                                fontSize = 18.sp
                            )
                        }

                        Column {
                            Text(
                                text = "IMPERIAL 3D PREMIUM AVANZADO",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = ImperialGold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Simulación Multifísica & Modelado CAD Determínico",
                                fontSize = 10.sp,
                                color = ImperialCyan
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("imperial_3d_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar",
                            tint = ImperialGold
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showNewProjectDialog = true },
                        modifier = Modifier.testTag("imperial_3d_new_project_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddBox,
                            contentDescription = "Nuevo Proyecto",
                            tint = ImperialCyan
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ImperialSurfaceDark
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(ImperialBgDark)
        ) {
            // Scrollable Tab Navigation
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = ImperialSurfaceDark,
                contentColor = ImperialGold,
                edgePadding = 8.dp,
                divider = { HorizontalDivider(color = ImperialBorder) }
            ) {
                val tabs = listOf(
                    "Simulación" to Icons.Default.Science,
                    "Visor 3D" to Icons.Default.ViewInAr,
                    "Materiales" to Icons.Default.Layers,
                    "Diagramas" to Icons.Default.BarChart,
                    "Reporte PDF" to Icons.Default.PictureAsPdf,
                    "Historial" to Icons.Default.History
                )

                tabs.forEachIndexed { index, (title, icon) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        modifier = Modifier.testTag("imperial_3d_tab_$index"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (selectedTab == index) ImperialGold else ImperialTextMuted
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) ImperialGold else ImperialTextMuted
                                )
                            }
                        }
                    )
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                when (selectedTab) {
                    0 -> SimulationTabContent(
                        materials = materials,
                        onRunHooke = { matId, force, area, length ->
                            engine.runHookeStressSimulation("proj_01", matId, force, area, length)
                        },
                        onRunProjectile = { v0, angle, h0 ->
                            engine.runProjectileSimulation("proj_03", v0, angle, h0)
                        },
                        onRunThermal = { matId, mass, t0, tf, area, thick ->
                            engine.runThermalSimulation("proj_02", matId, mass, t0, tf, area, thick)
                        },
                        latestResult = latestResult
                    )
                    1 -> Viewer3dTabContent(engine = engine)
                    2 -> MaterialsTabContent(materials = materials)
                    3 -> DiagramsTabContent(materials = materials, latestResult = latestResult)
                    4 -> PdfTabContent(
                        latestResult = latestResult,
                        materials = materials,
                        projects = projects,
                        generatedPdf = generatedPdfFile,
                        onGeneratePdf = { proj, mat, res ->
                            try {
                                val file = engine.generatePdfReport(context, proj, mat, res)
                                generatedPdfFile = file
                                Toast.makeText(context, "PDF Imperial generado: ${file.name}", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error al generar PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onSharePdf = { file ->
                            try {
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Compartir Reporte Imperial PDF"))
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error al compartir: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    5 -> HistoryTabContent(
                        projects = projects,
                        simulations = simulations,
                        onNewProject = { showNewProjectDialog = true }
                    )
                }
            }
        }
    }

    // Modal para Crear Proyecto
    if (showNewProjectDialog) {
        var projName by remember { mutableStateOf("") }
        var projDesc by remember { mutableStateOf("") }
        var projCat by remember { mutableStateOf("MECANICA") }

        AlertDialog(
            onDismissRequest = { showNewProjectDialog = false },
            containerColor = ImperialSurfaceDark,
            title = {
                Text(
                    text = "Nuevo Proyecto de Simulación 3D",
                    color = ImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = projName,
                        onValueChange = { projName = it },
                        label = { Text("Nombre del Proyecto", color = ImperialTextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ImperialTextWhite,
                            unfocusedTextColor = ImperialTextWhite,
                            focusedBorderColor = ImperialGold,
                            unfocusedBorderColor = ImperialBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = projDesc,
                        onValueChange = { projDesc = it },
                        label = { Text("Descripción / Criterio Físico", color = ImperialTextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ImperialTextWhite,
                            unfocusedTextColor = ImperialTextWhite,
                            focusedBorderColor = ImperialGold,
                            unfocusedBorderColor = ImperialBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MECANICA", "TERMODINAMICA", "BALISTICA").forEach { cat ->
                            FilterChip(
                                selected = projCat == cat,
                                onClick = { projCat = cat },
                                label = { Text(cat, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (projName.isNotBlank()) {
                            engine.addProject(projName, projDesc.ifBlank { "Sin descripción" }, projCat)
                            showNewProjectDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold)
                ) {
                    Text("Registrar en Room DB", color = ImperialBgDark, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewProjectDialog = false }) {
                    Text("Cancelar", color = ImperialTextMuted)
                }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────
// 1. PESTAÑA: SIMULACIÓN FÍSICA REAL
// ─────────────────────────────────────────────────────────────
@Composable
fun SimulationTabContent(
    materials: List<Imperial3dMaterialEntity>,
    onRunHooke: (String, Double, Double, Double) -> Unit,
    onRunProjectile: (Double, Double, Double) -> Unit,
    onRunThermal: (String, Double, Double, Double, Double, Double) -> Unit,
    latestResult: com.example.data.local.Imperial3dResultEntity?
) {
    var simType by remember { mutableStateOf(0) } // 0: Hooke (Resistencia), 1: Tiro Parabólico, 2: Termodinámica
    val scrollState = rememberScrollState()

    // Estados para Hooke
    var selectedMaterialId by remember { mutableStateOf(materials.firstOrNull()?.id ?: "") }
    var forceText by remember { mutableStateOf("95000") }
    var areaText by remember { mutableStateOf("120") }
    var lengthText by remember { mutableStateOf("500") }

    // Estados para Tiro Parabólico
    var velocityText by remember { mutableStateOf("120") }
    var angleText by remember { mutableStateOf("45") }
    var heightText by remember { mutableStateOf("10") }

    // Estados para Termodinámica
    var massText by remember { mutableStateOf("15") }
    var tempInitText by remember { mutableStateOf("25") }
    var tempFinalText by remember { mutableStateOf("180") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Selector de tipo de simulación
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val simTypes = listOf("Resistencia de Materiales", "Balística 2D", "Termodinámica")
            simTypes.forEachIndexed { index, name ->
                Button(
                    onClick = { simType = index },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (simType == index) ImperialGold else ImperialSurfaceDark
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = name,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (simType == index) ImperialBgDark else ImperialTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Panel de Parámetros
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
            border = BorderStroke(1.dp, ImperialBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "CONDICIONES DE CONTORNO & ENTRADA DETERMINISTA",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ImperialCyan,
                    fontFamily = FontFamily.Monospace
                )

                when (simType) {
                    0 -> {
                        // Resistencia de Materiales
                        Text("Material Seleccionado:", fontSize = 11.sp, color = ImperialTextMuted)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            materials.take(4).forEach { mat ->
                                FilterChip(
                                    selected = selectedMaterialId == mat.id,
                                    onClick = { selectedMaterialId = mat.id },
                                    label = { Text(mat.symbol, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ImperialEmerald,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = forceText,
                                onValueChange = { forceText = it },
                                label = { Text("Fuerza Axial (N)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ImperialTextWhite,
                                    unfocusedTextColor = ImperialTextWhite,
                                    focusedBorderColor = ImperialGold,
                                    unfocusedBorderColor = ImperialBorder
                                )
                            )
                            OutlinedTextField(
                                value = areaText,
                                onValueChange = { areaText = it },
                                label = { Text("Área Sección (mm²)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ImperialTextWhite,
                                    unfocusedTextColor = ImperialTextWhite,
                                    focusedBorderColor = ImperialGold,
                                    unfocusedBorderColor = ImperialBorder
                                )
                            )
                        }

                        OutlinedTextField(
                            value = lengthText,
                            onValueChange = { lengthText = it },
                            label = { Text("Longitud Inicial L₀ (mm)", fontSize = 10.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ImperialTextWhite,
                                unfocusedTextColor = ImperialTextWhite,
                                focusedBorderColor = ImperialGold,
                                unfocusedBorderColor = ImperialBorder
                            )
                        )

                        Button(
                            onClick = {
                                val f = forceText.toDoubleOrNull() ?: 1000.0
                                val a = areaText.toDoubleOrNull() ?: 100.0
                                val l = lengthText.toDoubleOrNull() ?: 500.0
                                onRunHooke(selectedMaterialId.ifBlank { materials.first().id }, f, a, l)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_run_hooke_sim"),
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialEmerald),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ImperialBgDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EJECUTAR SOLVER FSI & HOOKE", color = ImperialBgDark, fontWeight = FontWeight.Black)
                        }
                    }
                    1 -> {
                        // Balística
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = velocityText,
                                onValueChange = { velocityText = it },
                                label = { Text("Velocidad Inicial v₀ (m/s)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ImperialTextWhite,
                                    unfocusedTextColor = ImperialTextWhite,
                                    focusedBorderColor = ImperialGold,
                                    unfocusedBorderColor = ImperialBorder
                                )
                            )
                            OutlinedTextField(
                                value = angleText,
                                onValueChange = { angleText = it },
                                label = { Text("Ángulo de Tiro θ (°)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ImperialTextWhite,
                                    unfocusedTextColor = ImperialTextWhite,
                                    focusedBorderColor = ImperialGold,
                                    unfocusedBorderColor = ImperialBorder
                                )
                            )
                        }

                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = { Text("Altura Inicial y₀ (m)", fontSize = 10.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ImperialTextWhite,
                                unfocusedTextColor = ImperialTextWhite,
                                focusedBorderColor = ImperialGold,
                                unfocusedBorderColor = ImperialBorder
                            )
                        )

                        Button(
                            onClick = {
                                val v = velocityText.toDoubleOrNull() ?: 50.0
                                val ang = angleText.toDoubleOrNull() ?: 45.0
                                val h = heightText.toDoubleOrNull() ?: 0.0
                                onRunProjectile(v, ang, h)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_run_projectile_sim"),
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialCyan),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Timeline, contentDescription = null, tint = ImperialBgDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("CALCULAR TRAYECTORIA PARABÓLICA", color = ImperialBgDark, fontWeight = FontWeight.Black)
                        }
                    }
                    2 -> {
                        // Termodinámica
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = massText,
                                onValueChange = { massText = it },
                                label = { Text("Masa del Cuerpo (kg)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ImperialTextWhite,
                                    unfocusedTextColor = ImperialTextWhite,
                                    focusedBorderColor = ImperialGold,
                                    unfocusedBorderColor = ImperialBorder
                                )
                            )
                            OutlinedTextField(
                                value = tempInitText,
                                onValueChange = { tempInitText = it },
                                label = { Text("Temp Inicial T₀ (°C)", fontSize = 10.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ImperialTextWhite,
                                    unfocusedTextColor = ImperialTextWhite,
                                    focusedBorderColor = ImperialGold,
                                    unfocusedBorderColor = ImperialBorder
                                )
                            )
                        }

                        OutlinedTextField(
                            value = tempFinalText,
                            onValueChange = { tempFinalText = it },
                            label = { Text("Temp Final Tf (°C)", fontSize = 10.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ImperialTextWhite,
                                unfocusedTextColor = ImperialTextWhite,
                                focusedBorderColor = ImperialGold,
                                unfocusedBorderColor = ImperialBorder
                            )
                        )

                        Button(
                            onClick = {
                                val m = massText.toDoubleOrNull() ?: 10.0
                                val t0 = tempInitText.toDoubleOrNull() ?: 20.0
                                val tf = tempFinalText.toDoubleOrNull() ?: 100.0
                                onRunThermal(selectedMaterialId.ifBlank { materials.first().id }, m, t0, tf, 0.5, 0.02)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_run_thermal_sim"),
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialOrange),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Whatshot, contentDescription = null, tint = ImperialBgDark)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RESOLVER GRADIENTE TÉRMICO (Q = mcΔT)", color = ImperialBgDark, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // Panel de Resultados en Tiempo Real
        if (latestResult != null) {
            val res = latestResult
            val verdictColor = when (res.verdict) {
                "APROBADO" -> ImperialEmerald
                "PRECAUCION" -> ImperialOrange
                else -> ImperialRed
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
                border = BorderStroke(1.5.dp, verdictColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DICTAMEN DEL SOLVER:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialTextMuted
                        )
                        Box(
                            modifier = Modifier
                                .background(verdictColor.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = res.verdict,
                                color = verdictColor,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Magnitud Crítica Principal", fontSize = 11.sp, color = ImperialTextMuted)
                            Text(
                                text = "${"%.2f".format(Locale.US, res.primaryValue)} ${res.primaryUnit}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = ImperialGold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Factor de Seguridad (SF)", fontSize = 11.sp, color = ImperialTextMuted)
                            Text(
                                text = "%.2f".format(Locale.US, res.safetyFactor),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = verdictColor,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (res.safetyFactor / 3.0).toFloat().coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = verdictColor,
                        trackColor = ImperialBorder
                    )

                    HorizontalDivider(color = ImperialBorder)

                    Text(
                        text = res.summaryText,
                        fontSize = 11.sp,
                        color = ImperialTextWhite,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. PESTAÑA: VISOR 3D INTERACTIVO CON PROYECCIÓN EN CANVAS
// ─────────────────────────────────────────────────────────────
@Composable
fun Viewer3dTabContent(engine: com.example.engine.Imperial3dEngine) {
    var selectedPrimitive by remember { mutableStateOf(0) } // 0: Cubo, 1: Cilindro, 2: Esfera, 3: Toroide, 4: Pirámide
    var isWireframe by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1.2f) }
    var rotX by remember { mutableFloatStateOf(0.45f) } // Pitch
    var rotY by remember { mutableFloatStateOf(0.65f) } // Yaw

    val currentModel = remember(selectedPrimitive) {
        when (selectedPrimitive) {
            0 -> engine.createCube(90f)
            1 -> engine.createCylinder(55f, 110f, 16)
            2 -> engine.createSphere(65f, 8, 12)
            3 -> engine.createTorus(60f, 20f, 12, 8)
            4 -> engine.createPyramid(95f, 110f)
            else -> engine.createCube(90f)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Barra superior de primitivas 3D
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val prims = listOf("Cubo", "Cilindro", "Esfera", "Toroide", "Pirámide")
            prims.forEachIndexed { index, name ->
                Button(
                    onClick = { selectedPrimitive = index },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedPrimitive == index) ImperialGold else ImperialSurfaceDark
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = name,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedPrimitive == index) ImperialBgDark else ImperialTextMuted
                    )
                }
            }
        }

        // Lienzo 3D con Detección de Gestos de Arrastre para Rotación 360°
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF030508)),
            border = BorderStroke(1.5.dp, ImperialBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                rotY += dragAmount.x * 0.01f
                                rotX -= dragAmount.y * 0.01f
                            }
                        }
                ) {
                    val centerX = size.width / 2f
                    val centerY = size.height / 2f
                    val cameraDistance = 350f

                    // Matriz de rotación y proyección de vértices
                    val transformedVertices = currentModel.vertices.map { v ->
                        val rX = v.rotateX(rotX)
                        val rY = rX.rotateY(rotY)
                        val zCam = rY.z + cameraDistance
                        val scale = (cameraDistance / zCam.coerceAtLeast(10f)) * zoomScale
                        val screenX = centerX + rY.x * scale
                        val screenY = centerY - rY.y * scale
                        Triple(screenX, screenY, rY.z)
                    }

                    // Vector de Luz Direccional normalizado para Iluminación Lambertiana
                    val lightVector = Point3D(0.577f, 0.577f, 0.577f)

                    if (isWireframe) {
                        // Modo Alambre (Wireframe)
                        currentModel.edges.forEach { (i1, i2) ->
                            if (i1 < transformedVertices.size && i2 < transformedVertices.size) {
                                val p1 = transformedVertices[i1]
                                val p2 = transformedVertices[i2]
                                drawLine(
                                    color = ImperialCyan,
                                    start = Offset(p1.first, p1.second),
                                    end = Offset(p2.first, p2.second),
                                    strokeWidth = 2f
                                )
                            }
                        }
                    } else {
                        // Modo Sólido Sombreado con Ordenamiento Z (Painter's Algorithm)
                        val sortedFaces = currentModel.faces.map { face ->
                            val avgZ = face.vertexIndices.map { transformedVertices[it].third }.average()
                            face to avgZ
                        }.sortedBy { it.second } // De más lejana a más cercana

                        sortedFaces.forEach { (face, _) ->
                            val normalRot = face.normal.rotateX(rotX).rotateY(rotY)
                            // Producto punto N · L
                            val dot = (normalRot.x * lightVector.x + normalRot.y * lightVector.y + normalRot.z * lightVector.z)
                                .coerceIn(0.2f, 1.0f)

                            val faceColor = ImperialGold.copy(
                                red = (ImperialGold.red * dot).coerceIn(0f, 1f),
                                green = (ImperialGold.green * dot).coerceIn(0f, 1f),
                                blue = (ImperialGold.blue * dot).coerceIn(0f, 1f),
                                alpha = 0.95f
                            )

                            val path = Path()
                            face.vertexIndices.forEachIndexed { idx, vIdx ->
                                val pt = transformedVertices[vIdx]
                                if (idx == 0) {
                                    path.moveTo(pt.first, pt.second)
                                } else {
                                    path.lineTo(pt.first, pt.second)
                                }
                            }
                            path.close()

                            // Dibujar cara rellena con sombreado
                            drawPath(path, color = faceColor)
                            // Contorno de arista para definición técnica CAD
                            drawPath(path, color = ImperialBgDark, style = Stroke(width = 1.2f))
                        }
                    }
                }

                // HUD Informativo Superpuesto en el Lienzo 3D
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(ImperialSurfaceDark.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "CAD: ${currentModel.name}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ImperialGold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Vértices: ${currentModel.vertices.size} | Caras: ${currentModel.faces.size}",
                        fontSize = 9.sp,
                        color = ImperialCyan
                    )
                    Text(
                        text = "Yaw: ${"%.1f".format(rotY)} rad | Pitch: ${"%.1f".format(rotX)} rad",
                        fontSize = 9.sp,
                        color = ImperialTextMuted
                    )
                }

                // Control Rápido de Wireframe en esquina superior derecha
                IconButton(
                    onClick = { isWireframe = !isWireframe },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(ImperialSurfaceDark.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isWireframe) Icons.Default.GridOn else Icons.Default.Category,
                        contentDescription = "Alternar Modo",
                        tint = if (isWireframe) ImperialCyan else ImperialGold
                    )
                }
            }
        }

        // Controles de Visualización: Zoom & Reset
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
            border = BorderStroke(1.dp, ImperialBorder),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.ZoomIn, contentDescription = null, tint = ImperialCyan, modifier = Modifier.size(20.dp))
                Slider(
                    value = zoomScale,
                    onValueChange = { zoomScale = it },
                    valueRange = 0.5f..2.5f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = ImperialGold,
                        activeTrackColor = ImperialCyan,
                        inactiveTrackColor = ImperialBorder
                    )
                )
                Text("${"%.1f".format(zoomScale)}x", fontSize = 11.sp, color = ImperialTextWhite, fontFamily = FontFamily.Monospace)

                OutlinedButton(
                    onClick = {
                        rotX = 0.45f
                        rotY = 0.65f
                        zoomScale = 1.2f
                    },
                    border = BorderStroke(1.dp, ImperialBorder),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("Reiniciar", fontSize = 10.sp, color = ImperialTextMuted)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. PESTAÑA: BIBLIOTECA DE MATERIALES & CONVERTIDOR DE UNIDADES
// ─────────────────────────────────────────────────────────────
@Composable
fun MaterialsTabContent(materials: List<Imperial3dMaterialEntity>) {
    var selectedCategory by remember { mutableStateOf("TODOS") }
    val filtered = if (selectedCategory == "TODOS") materials else materials.filter { it.category == selectedCategory }

    // Estados del convertidor
    var inputVal by remember { mutableStateOf("100") }
    var convType by remember { mutableStateOf(0) } // 0: Presión (MPa -> psi/bar), 1: Temperatura (°C -> K/°F), 2: Longitud (m -> ft/in)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Conversor de Unidades Físicas
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
                border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CONVERSOR DE UNIDADES CIENTÍFICAS DE ALTA PRECISIÓN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ImperialGold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Presión / Esfuerzo", "Temperatura", "Longitud").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = convType == idx,
                                onClick = { convType = idx },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialCyan,
                                    selectedLabelColor = ImperialBgDark
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = inputVal,
                        onValueChange = { inputVal = it },
                        label = { Text("Valor numérico a convertir", fontSize = 10.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ImperialTextWhite,
                            unfocusedTextColor = ImperialTextWhite,
                            focusedBorderColor = ImperialGold,
                            unfocusedBorderColor = ImperialBorder
                        )
                    )

                    val num = inputVal.toDoubleOrNull() ?: 0.0
                    val conversionResult = when (convType) {
                        0 -> {
                            val psi = num * 145.038
                            val bar = num * 10.0
                            val gpa = num / 1000.0
                            "$num MPa = ${"%.2f".format(Locale.US, psi)} psi | ${"%.2f".format(Locale.US, bar)} bar | ${"%.4f".format(Locale.US, gpa)} GPa"
                        }
                        1 -> {
                            val kelvin = num + 273.15
                            val fahr = (num * 9.0 / 5.0) + 32.0
                            "$num °C = ${"%.2f".format(Locale.US, kelvin)} K | ${"%.2f".format(Locale.US, fahr)} °F"
                        }
                        else -> {
                            val feet = num * 3.28084
                            val inch = num * 39.3701
                            val mm = num * 1000.0
                            "$num m = ${"%.2f".format(Locale.US, feet)} ft | ${"%.2f".format(Locale.US, inch)} in | ${"%.1f".format(Locale.US, mm)} mm"
                        }
                    }

                    Text(
                        text = conversionResult,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ImperialEmerald,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Filtro de categorías de materiales
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("TODOS", "METAL", "COMPUESTO", "CERAMICO", "AVANZADO").forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ImperialBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Listado de materiales
        items(filtered) { mat ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
                border = BorderStroke(1.dp, ImperialBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mat.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialGold
                        )
                        Box(
                            modifier = Modifier
                                .background(ImperialBlue.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(mat.symbol, fontSize = 10.sp, color = ImperialCyan, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Módulo Young: ${mat.youngModulusGpa} GPa", fontSize = 11.sp, color = ImperialTextWhite)
                            Text("Fluencia: ${mat.yieldStrengthMpa} MPa", fontSize = 11.sp, color = ImperialTextWhite)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Densidad: ${mat.densityKgM3} kg/m³", fontSize = 11.sp, color = ImperialTextMuted)
                            Text("Conductividad: ${mat.thermalConductivityWMk} W/(m·K)", fontSize = 11.sp, color = ImperialTextMuted)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. PESTAÑA: DIAGRAMAS & GRÁFICOS (CANVAS)
// ─────────────────────────────────────────────────────────────
@Composable
fun DiagramsTabContent(
    materials: List<Imperial3dMaterialEntity>,
    latestResult: com.example.data.local.Imperial3dResultEntity?
) {
    var diagramType by remember { mutableStateOf(0) } // 0: Diagrama de Flujo Solver, 1: Comparativa Materiales, 2: Curva Hooke
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val dTypes = listOf("Flujo Solver FSI", "Comparativa Materiales", "Curva Esfuerzo-Deformación")
            dTypes.forEachIndexed { index, name ->
                Button(
                    onClick = { diagramType = index },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (diagramType == index) ImperialGold else ImperialSurfaceDark
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = name,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (diagramType == index) ImperialBgDark else ImperialTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF070B14)),
            border = BorderStroke(1.5.dp, ImperialBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    when (diagramType) {
                        0 -> {
                            // DIAGRAMA DE FLUJO EN 5 ETAPAS (CANVAS)
                            val stepLabels = listOf(
                                "1. Input Parámetros",
                                "2. Mallado CAD",
                                "3. Matriz [K]",
                                "4. Solver Von Mises",
                                "5. Dictamen PAdES"
                            )
                            val blockWidth = size.width * 0.7f
                            val blockHeight = 40f
                            val startY = 20f
                            val gap = 60f
                            val leftX = (size.width - blockWidth) / 2f

                            stepLabels.forEachIndexed { i, label ->
                                val topY = startY + i * gap
                                val color = when (i) {
                                    0 -> ImperialCyan
                                    1 -> ImperialBlue
                                    2 -> ImperialGold
                                    3 -> ImperialOrange
                                    else -> ImperialEmerald
                                }

                                // Bloque
                                drawRoundRect(
                                    color = color.copy(alpha = 0.2f),
                                    topLeft = Offset(leftX, topY),
                                    size = androidx.compose.ui.geometry.Size(blockWidth, blockHeight),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                                )
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(leftX, topY),
                                    size = androidx.compose.ui.geometry.Size(blockWidth, blockHeight),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f),
                                    style = Stroke(width = 2f)
                                )

                                // Flecha hacia el siguiente bloque
                                if (i < stepLabels.size - 1) {
                                    val arrowStartY = topY + blockHeight
                                    val arrowEndY = arrowStartY + 20f
                                    val midX = size.width / 2f
                                    drawLine(
                                        color = ImperialGold,
                                        start = Offset(midX, arrowStartY),
                                        end = Offset(midX, arrowEndY),
                                        strokeWidth = 2f
                                    )
                                    // Punta de flecha
                                    drawLine(
                                        color = ImperialGold,
                                        start = Offset(midX - 5f, arrowEndY - 5f),
                                        end = Offset(midX, arrowEndY),
                                        strokeWidth = 2f
                                    )
                                    drawLine(
                                        color = ImperialGold,
                                        start = Offset(midX + 5f, arrowEndY - 5f),
                                        end = Offset(midX, arrowEndY),
                                        strokeWidth = 2f
                                    )
                                }
                            }
                        }
                        1 -> {
                            // GRÁFICO DE BARRAS: Límite de Fluencia de Materiales
                            val maxStrength = 1600.0
                            val barSpacing = size.height / (materials.take(6).size + 1)
                            materials.take(6).forEachIndexed { i, mat ->
                                val y = (i + 1) * barSpacing
                                val barLength = (mat.yieldStrengthMpa / maxStrength) * (size.width - 80f)
                                val barColor = when (mat.category) {
                                    "METAL" -> ImperialBlue
                                    "COMPUESTO" -> ImperialEmerald
                                    "CERAMICO" -> ImperialOrange
                                    else -> ImperialGold
                                }

                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(10f, y - 12f),
                                    size = androidx.compose.ui.geometry.Size(barLength.toFloat().coerceAtLeast(10f), 24f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                                )
                            }
                        }
                        2 -> {
                            // CURVA DE HOOKE: Esfuerzo vs Deformación
                            val padding = 40f
                            val originX = padding
                            val originY = size.height - padding

                            // Ejes cartesianos
                            drawLine(
                                color = ImperialBorder,
                                start = Offset(originX, originY),
                                end = Offset(size.width - 20f, originY),
                                strokeWidth = 2f
                            )
                            drawLine(
                                color = ImperialBorder,
                                start = Offset(originX, originY),
                                end = Offset(originX, 20f),
                                strokeWidth = 2f
                            )

                            // Curva elástica ideal (Ley de Hooke: pendiente = E)
                            val endElasticX = size.width * 0.5f
                            val endElasticY = originY - size.height * 0.6f

                            drawLine(
                                color = ImperialEmerald,
                                start = Offset(originX, originY),
                                end = Offset(endElasticX, endElasticY),
                                strokeWidth = 3f
                            )

                            // Zona Plástica
                            val endPlasticX = size.width * 0.85f
                            val endPlasticY = endElasticY - 15f
                            drawLine(
                                color = ImperialOrange,
                                start = Offset(endElasticX, endElasticY),
                                end = Offset(endPlasticX, endPlasticY),
                                strokeWidth = 2.5f
                            )

                            // Punto de fractura
                            drawCircle(
                                color = ImperialRed,
                                radius = 6f,
                                center = Offset(endPlasticX, endPlasticY)
                            )
                        }
                    }
                }

                // Leyenda explicativa
                Text(
                    text = when (diagramType) {
                        0 -> "FLUJO FSI: Discretización ➔ Matrices Constitutivas ➔ Criterio Von Mises"
                        1 -> "BARRAS COMPARATIVAS: Límite Elástico de Fluencia (MPa) por Material"
                        else -> "CURVA ESFUERZO-DEFORMACIÓN: Zona Elástica (Verde) y Plástica (Naranja)"
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    fontSize = 10.sp,
                    color = ImperialTextMuted,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 5. PESTAÑA: REPORTE PDF DE INGENIERÍA REAL
// ─────────────────────────────────────────────────────────────
@Composable
fun PdfTabContent(
    latestResult: com.example.data.local.Imperial3dResultEntity?,
    materials: List<Imperial3dMaterialEntity>,
    projects: List<com.example.data.local.Imperial3dProjectEntity>,
    generatedPdf: File?,
    onGeneratePdf: (com.example.data.local.Imperial3dProjectEntity, Imperial3dMaterialEntity, com.example.data.local.Imperial3dResultEntity) -> Unit,
    onSharePdf: (File) -> Unit
) {
    val project = projects.firstOrNull() ?: com.example.data.local.Imperial3dProjectEntity("proj_01", "Chasis Principal", "Análisis estructural", "MECANICA")
    val material = materials.firstOrNull() ?: materials.first()
    val result = latestResult ?: com.example.data.local.Imperial3dResultEntity(
        id = "res_preview",
        simulationId = "sim_preview",
        summaryText = "Simulación Determinista de Esfuerzo Axial en Titanio Grado 5.",
        primaryValue = 791.67,
        primaryUnit = "MPa",
        safetyFactor = 1.11,
        verdict = "PRECAUCION",
        dataPointsJson = "[]"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
            border = BorderStroke(1.dp, ImperialGold),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPORTACIÓN DE REPORTE TÉCNICO PDF",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ImperialGold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    text = "Genera un documento PDF oficial cumpliendo con estándares de ingeniería para análisis de elementos finitos y certificación criptográfica.",
                    fontSize = 11.sp,
                    color = ImperialTextMuted
                )

                HorizontalDivider(color = ImperialBorder)

                Text("• Proyecto: ${project.name}", fontSize = 11.sp, color = ImperialTextWhite)
                Text("• Material: ${material.name} (${material.symbol})", fontSize = 11.sp, color = ImperialTextWhite)
                Text("• Valor Crítico: ${"%.2f".format(Locale.US, result.primaryValue)} ${result.primaryUnit}", fontSize = 11.sp, color = ImperialCyan)
                Text("• Factor de Seguridad: ${"%.2f".format(Locale.US, result.safetyFactor)} (${result.verdict})", fontSize = 11.sp, color = ImperialEmerald)

                Button(
                    onClick = { onGeneratePdf(project, material, result) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_generate_pdf"),
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = ImperialBgDark)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("COMPILAR REPORTE PDF DETERMINISTA", color = ImperialBgDark, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (generatedPdf != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
                border = BorderStroke(1.dp, ImperialEmerald),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ImperialEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DOCUMENTO PDF LISTO Y VALIDADO",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ImperialEmerald
                        )
                    }

                    Text("Archivo: ${generatedPdf.name}", fontSize = 11.sp, color = ImperialTextWhite)
                    Text("Tamaño: ${generatedPdf.length() / 1024} KB", fontSize = 11.sp, color = ImperialTextMuted)
                    Text("Ruta: ${generatedPdf.absolutePath}", fontSize = 9.sp, color = ImperialTextMuted)

                    Button(
                        onClick = { onSharePdf(generatedPdf) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_share_pdf"),
                        colors = ButtonDefaults.buttonColors(containerColor = ImperialEmerald),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = ImperialBgDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("COMPARTIR REPORTE PDF", color = ImperialBgDark, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 6. PESTAÑA: HISTORIAL DE PROYECTOS & SIMULACIONES
// ─────────────────────────────────────────────────────────────
@Composable
fun HistoryTabContent(
    projects: List<com.example.data.local.Imperial3dProjectEntity>,
    simulations: List<com.example.data.local.Imperial3dSimulationEntity>,
    onNewProject: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PROYECTOS CAD ALMACENADOS EN ROOM DB",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ImperialGold,
                    fontFamily = FontFamily.Monospace
                )
                Button(
                    onClick = onNewProject,
                    colors = ButtonDefaults.buttonColors(containerColor = ImperialCyan),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("+ Crear", color = ImperialBgDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(projects) { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
                border = BorderStroke(1.dp, ImperialBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ImperialTextWhite)
                        Box(
                            modifier = Modifier
                                .background(ImperialGold.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(p.category, fontSize = 9.sp, color = ImperialGold, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(p.description, fontSize = 11.sp, color = ImperialTextMuted)
                    Text("ID: ${p.id}", fontSize = 9.sp, color = ImperialCyan, fontFamily = FontFamily.Monospace)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "REGISTRO DE SIMULACIONES RECIENTES (${simulations.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ImperialCyan,
                fontFamily = FontFamily.Monospace
            )
        }

        items(simulations) { sim ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = ImperialSurfaceDark),
                border = BorderStroke(1.dp, ImperialBorder),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(sim.simType, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ImperialEmerald)
                        Text(sim.status, fontSize = 9.sp, color = ImperialTextMuted)
                    }
                    Text("Parámetros: ${sim.parametersJson}", fontSize = 10.sp, color = ImperialTextMuted, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
