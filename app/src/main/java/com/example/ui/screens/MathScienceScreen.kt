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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.ui.ImperialChatViewModel

// Paleta estricta SIN MORADO (Dark Slate, Emerald, Gold, Sapphire, Cyan, Amber)
private val DarkBackground = Color(0xFF0B1120)
private val DarkCardBg = Color(0xFF151F32)
private val CardBorderColor = Color(0xFF1E293B)
private val EmeraldPrimary = Color(0xFF10B981)
private val GoldAccent = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val AmberOrange = Color(0xFFF97316)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathScienceScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "1. Matemáticas",
        "2. Física",
        "3. Química",
        "4. Biología",
        "5. Medicina",
        "6. Ingeniería",
        "7. Verificación & Papers"
    )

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
                                Icons.Default.Calculate,
                                contentDescription = "Math & Science",
                                tint = SapphireBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Math & Science Engine",
                                color = LightText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Fórmula + Derivación + Unidades SI + Bayes",
                                color = CyberCyan,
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
            // Horizontal Disciplines Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCardBg)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    val tabColor = when (index) {
                        0 -> SapphireBlue
                        1 -> CyberCyan
                        2 -> AmberOrange
                        3 -> EmeraldPrimary
                        4 -> CrimsonWarning
                        5 -> GoldAccent
                        else -> EmeraldPrimary
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) tabColor.copy(alpha = 0.25f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (isSelected) tabColor else CardBorderColor,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedTab = index }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) tabColor else MutedText,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Tab Panels
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> MathematicsTab(viewModel)
                    1 -> PhysicsTab(viewModel)
                    2 -> ChemistryTab(viewModel)
                    3 -> BiologyTab(viewModel)
                    4 -> MedicineEvidenceTab(viewModel)
                    5 -> EngineeringTab(viewModel)
                    6 -> VerificationAndPapersTab(viewModel)
                }
            }
        }
    }
}

private val CrimsonWarning = Color(0xFFEF4444)

// ─────────────────────────────────────────────────────────────
// 1. MATEMÁTICAS AVANZADAS (CÁLCULO, ÁLGEBRA, PROBABILIDAD)
// ─────────────────────────────────────────────────────────────
@Composable
fun MathematicsTab(viewModel: ImperialChatViewModel) {
    val derivations by viewModel.mathDerivations.collectAsState()
    val equations by viewModel.mathEquations.collectAsState()
    val topics by viewModel.scienceDisciplineTopics.collectAsState()
    val mathTopics = topics.filter { it.discipline == "MATHEMATICS" }

    var formulaToDerive by remember { mutableStateOf("sin(x) * e^(2*x)") }
    var equationToSolve by remember { mutableStateOf("d^2y/dx^2 + 4*y = 0") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SapphireBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Functions, contentDescription = null, tint = SapphireBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cálculo Diferencial & Derivación Analítica", color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = formulaToDerive,
                        onValueChange = { formulaToDerive = it },
                        label = { Text("Expresión matemática f(x)", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.deriveMathFormula(formulaToDerive, "x") },
                        colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Calcular Derivada Analítica Paso a Paso", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Derivations list
        items(derivations) { d ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SapphireBlue.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("df/d${d.variable} [${d.originalExpression}]", color = LightText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Badge(containerColor = SapphireBlue.copy(alpha = 0.2f)) {
                            Text(d.rulesApplied, color = SapphireBlue, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        d.derivativeResult,
                        color = CyberCyan,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(DarkBackground, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Procedimiento analítico:\n• " + d.stepByStepJson.replace(" || ", "\n• "),
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Equation Solver Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Architecture, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Solucionador de Ecuaciones & EDOs", color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = equationToSolve,
                        onValueChange = { equationToSolve = it },
                        label = { Text("Ecuación o Sistema Diferencial", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.solveMathEquation(equationToSolve) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Resolver con Álgebra Simbólica", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(equations) { eq ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(eq.rawEquation, color = LightText, fontWeight = FontWeight.Bold)
                        Text(eq.equationType, color = GoldAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        eq.analyticSolutionLatex,
                        color = LightText,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(DarkBackground, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Convergencia: ${eq.convergenceCriteria}", color = MutedText, fontSize = 11.sp)
                }
            }
        }

        item {
            Text("Fundamentos Canónicos de Matemáticas", color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(mathTopics) { topic ->
            ScienceTopicCard(topic, SapphireBlue)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 2. FÍSICA (MECÁNICA, ELECTROMAGNETISMO, TERMODINÁMICA, CUÁNTICA)
// ─────────────────────────────────────────────────────────────
@Composable
fun PhysicsTab(viewModel: ImperialChatViewModel) {
    val topics by viewModel.scienceDisciplineTopics.collectAsState()
    val physicsTopics = topics.filter { it.discipline == "PHYSICS" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BannerHeader(
                title = "Física Clásica, Relativista & Cuántica",
                subtitle = "Leyes de Conservación, Maxwell, Entropía de Boltzmann y Schrödinger",
                icon = Icons.Default.Bolt,
                accentColor = CyberCyan
            )
        }

        items(physicsTopics) { topic ->
            ScienceTopicCard(topic, CyberCyan)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 3. QUÍMICA (ORGÁNICA, BIOQUÍMICA, FISICOQUÍMICA)
// ─────────────────────────────────────────────────────────────
@Composable
fun ChemistryTab(viewModel: ImperialChatViewModel) {
    val topics by viewModel.scienceDisciplineTopics.collectAsState()
    val chemistryTopics = topics.filter { it.discipline == "CHEMISTRY" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BannerHeader(
                title = "Química Analítica, Termodinámica & Bioquímica",
                subtitle = "Energía de Gibbs, Cinética de Michaelis-Menten y Catálisis Enzimática",
                icon = Icons.Default.Science,
                accentColor = AmberOrange
            )
        }

        items(chemistryTopics) { topic ->
            ScienceTopicCard(topic, AmberOrange)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 4. BIOLOGÍA (MOLECULAR, GENÉTICA, NEUROCIENCIA)
// ─────────────────────────────────────────────────────────────
@Composable
fun BiologyTab(viewModel: ImperialChatViewModel) {
    val topics by viewModel.scienceDisciplineTopics.collectAsState()
    val bioTopics = topics.filter { it.discipline == "BIOLOGY" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BannerHeader(
                title = "Biología Molecular, Genética & Neurociencia",
                subtitle = "Equilibrio Hardy-Weinberg, Ecuación de Nernst-Planck y Patch-Clamp",
                icon = Icons.Default.Biotech,
                accentColor = EmeraldPrimary
            )
        }

        items(bioTopics) { topic ->
            ScienceTopicCard(topic, EmeraldPrimary)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 5. MEDICINA BASADA EN EVIDENCIA (BIOESTADÍSTICA, EPIDEMIOLOGÍA)
// ─────────────────────────────────────────────────────────────
@Composable
fun MedicineEvidenceTab(viewModel: ImperialChatViewModel) {
    val topics by viewModel.scienceDisciplineTopics.collectAsState()
    val medTopics = topics.filter { it.discipline == "MEDICINE" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BannerHeader(
                title = "Medicina Basada en Evidencia (EBM)",
                subtitle = "Odds Ratio (OR), NNT, Dinámica Epidémica R0 y Aclaramiento Plasmático",
                icon = Icons.Default.LocalHospital,
                accentColor = CrimsonWarning
            )
        }

        items(medTopics) { topic ->
            ScienceTopicCard(topic, CrimsonWarning)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 6. INGENIERÍA (SEÑALES, CONTROL, DSP, DEEP LEARNING)
// ─────────────────────────────────────────────────────────────
@Composable
fun EngineeringTab(viewModel: ImperialChatViewModel) {
    val topics by viewModel.scienceDisciplineTopics.collectAsState()
    val engTopics = topics.filter { it.discipline == "ENGINEERING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BannerHeader(
                title = "Ingeniería de Sistemas, DSP & Deep Learning",
                subtitle = "Transformada de Fourier, Control PID, Backpropagation y Transformers",
                icon = Icons.Default.Memory,
                accentColor = GoldAccent
            )
        }

        items(engTopics) { topic ->
            ScienceTopicCard(topic, GoldAccent)
        }
    }
}

// ─────────────────────────────────────────────────────────────
// 7. VERIFICACIÓN CIENTÍFICA & PAPERS
// ─────────────────────────────────────────────────────────────
@Composable
fun VerificationAndPapersTab(viewModel: ImperialChatViewModel) {
    val verifications by viewModel.scientificVerifications.collectAsState()
    val papers by viewModel.scientificPapers.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    var theoryInput by remember { mutableStateOf("Entropía de Boltzmann y segunda ley termodinámica") }
    var paperQuery by remember { mutableStateOf("Transformers Attention") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Verification Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verificación Científica Rigurosa", color = LightText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Text("Fórmula Matemática + Derivación + Unidades SI + Inferencia Bayesiana", color = MutedText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = theoryInput,
                        onValueChange = { theoryInput = it },
                        label = { Text("Teoría, Ley o Hipótesis a Verificar", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.verifyScientificTheory(theoryInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ejecutar Verificación Formal & Bayes", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Verifications list
        items(verifications) { v ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(v.hypothesisOrTheory, color = LightText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Badge(containerColor = EmeraldPrimary.copy(alpha = 0.25f)) {
                            Text(v.verdict, color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        v.mathematicalFormulaLatex,
                        color = CyberCyan,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(DarkBackground, RoundedCornerShape(6.dp))
                            .padding(8.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(v.siUnitsCheck, color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Cálculo Bayesiano: P(H|E) = ${String.format("%.4f", v.bayesPosteriorProbability * 100)}% de confianza posterior.",
                        color = EmeraldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Paper Search Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SapphireBlue)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = SapphireBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Búsqueda de Papers Revisados por Pares", color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = paperQuery,
                        onValueChange = { paperQuery = it },
                        label = { Text("Tema, Autor o Concepto", color = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SapphireBlue,
                            unfocusedBorderColor = CardBorderColor,
                            focusedTextColor = LightText,
                            unfocusedTextColor = LightText
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.searchScientificPapers(paperQuery) },
                        colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Localizar Publicaciones Científicas", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(papers) { p ->
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.title, color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${p.year}", color = SapphireBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text("${p.authors} • ${p.journalOrArxiv}", color = MutedText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        p.coreFormula,
                        color = GoldAccent,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(DarkBackground, RoundedCornerShape(4.dp))
                            .padding(6.dp)
                            .fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(p.abstractSummary, color = LightText, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Unidades: ${p.siValidation}", color = CyberCyan, fontSize = 10.sp)
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString("${p.title}\n${p.authors} (${p.year})\n${p.coreFormula}"))
                            }
                        ) {
                            Text("Copiar Cita", color = EmeraldPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// COMPONENTES AUXILIARES REUTILIZABLES
// ─────────────────────────────────────────────────────────────
@Composable
fun BannerHeader(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, accentColor: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.2f))
                    .border(1.dp, accentColor, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = LightText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = MutedText, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun ScienceTopicCard(topic: ScienceDisciplineTopicEntity, accentColor: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(topic.title, color = LightText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Badge(containerColor = accentColor.copy(alpha = 0.2f)) {
                    Text(topic.branch, color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            // Mathematical Formula
            Text(
                topic.formulaLatex,
                color = CyberCyan,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(DarkBackground, RoundedCornerShape(6.dp))
                    .padding(8.dp)
                    .fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Derivación analítica:", color = LightText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            val stepsClean = topic.derivationStepsJson
                .replace("[\"", "")
                .replace("\"]", "")
                .split("\", \"")
            stepsClean.forEach { step ->
                Text("• $step", color = MutedText, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Unidades SI: ${topic.unitsSi}", color = GoldAccent, fontSize = 10.sp)
                Text("Certeza Bayes: ${topic.bayesConfidencePercent}%", color = EmeraldPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Evidencia: ${topic.empiricalEvidence}", color = MutedText, fontSize = 10.sp)
        }
    }
}
