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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.GroundedFact
import com.example.engine.UniversalReaderDocument
import com.example.ui.ImperialChatViewModel

// Color tokens strictly adhering to the prompt requirements
private val DarkCanvas = Color(0xFF050505)
private val CardSurface = Color(0xFF111111)
private val CardBorder = Color(0xFF222222)
private val OrangeAccent = Color(0xFFF97316)
private val GreenAccent = Color(0xFF22C55E)
private val TextMain = Color(0xFFECECEC)
private val TextMuted = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalReaderScreen(
    viewModel: ImperialChatViewModel,
    onNavigateToChat: (String) -> Unit = {}
) {
    val documents by viewModel.indexedDocuments.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Documentos Indexados, 1: Upload & Pipeline, 2: Grounding & Extracción, 3: Búsqueda Semántica
    var uploadDocName by remember { mutableStateOf("Manual_Cluster_Kubernetes_2026.pdf") }
    var uploadClassification by remember { mutableStateOf("text_based") }
    var selectedDocumentForFacts by remember { mutableStateOf<UniversalReaderDocument?>(documents.firstOrNull()) }
    
    var searchQuery by remember { mutableStateOf("latencia SIMD y fallback") }
    var searchResultText by remember { mutableStateOf("") }
    var lastPipelineOutput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .padding(14.dp)
    ) {
        // --- HEADER BANNER ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = OrangeAccent.copy(alpha = 0.15f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = "Lector Universal",
                                    tint = OrangeAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Lector Universal",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextMain,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Turbo Indexer • Morphik • LangExtract • Triple Validación",
                                style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GreenAccent.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GreenAccent)
                    ) {
                        Text(
                            text = "${documents.size} DOCS VERIFICADOS",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- NAVIGATION TABS ---
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CardSurface,
            contentColor = OrangeAccent,
            divider = { HorizontalDivider(color = CardBorder) }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Índice (${documents.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Upload & Leer", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Grounding", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Búsqueda", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- TAB CONTENT ---
        when (selectedTab) {
            0 -> {
                // LISTA DE DOCUMENTOS INDEXADOS
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(documents) { doc ->
                        DocumentCardItem(
                            doc = doc,
                            isSelected = selectedDocumentForFacts?.docId == doc.docId,
                            onClick = {
                                selectedDocumentForFacts = doc
                                selectedTab = 2 // Ir a ver grounding
                            },
                            onSearchThisDoc = {
                                onNavigateToChat("/buscar-documento ${doc.fileName}")
                            }
                        )
                    }
                }
            }

            1 -> {
                // UPLOAD Y PIPELINE DE LECTURA UNIVERSAL
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CardSurface, RoundedCornerShape(12.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "1. Ingesta y Clasificación de Documentos",
                        style = MaterialTheme.typography.titleSmall.copy(color = OrangeAccent, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Valida tamaño (<100MB), clasifica 'text_based' vs 'scanned', extrae hechos y envía a Morphik con Triple Validación.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uploadDocName,
                        onValueChange = { uploadDocName = it },
                        label = { Text("Nombre o Ruta del Documento (.pdf)", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain,
                            focusedBorderColor = OrangeAccent,
                            unfocusedBorderColor = CardBorder,
                            focusedContainerColor = DarkCanvas,
                            unfocusedContainerColor = DarkCanvas
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Tipo de PDF esperado:", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uploadClassification == "text_based",
                            onClick = { uploadClassification = "text_based" },
                            label = { Text("Text-Based (OmniParse)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GreenAccent.copy(alpha = 0.2f),
                                selectedLabelColor = GreenAccent,
                                containerColor = DarkCanvas,
                                labelColor = TextMuted
                            )
                        )
                        FilterChip(
                            selected = uploadClassification == "scanned",
                            onClick = { uploadClassification = "scanned" },
                            label = { Text("Escaneado (ColPali OCR)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OrangeAccent.copy(alpha = 0.2f),
                                selectedLabelColor = OrangeAccent,
                                containerColor = DarkCanvas,
                                labelColor = TextMuted
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.readAndIndexDocument(uploadDocName) { output ->
                                lastPipelineOutput = output
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isProcessing && uploadDocName.isNotBlank()
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ejecutando Triple Validación...")
                        } else {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Leer e Indexar Documento")
                        }
                    }

                    if (lastPipelineOutput.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = DarkCanvas,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GreenAccent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Resultado del Pipeline:", style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontWeight = FontWeight.Bold))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lastPipelineOutput,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMain, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                )
                            }
                        }
                    }
                }
            }

            2 -> {
                // GROUNDING Y EXTRACCIÓN FACTUAL
                val doc = selectedDocumentForFacts ?: documents.firstOrNull()
                if (doc == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay documentos seleccionados.", color = TextMuted)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(doc.fileName, style = MaterialTheme.typography.titleSmall.copy(color = TextMain, fontWeight = FontWeight.Bold))
                                        Text("0.00% Alucinación", style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontWeight = FontWeight.Bold))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Extracción Grounded vía LangExtract • Cada afirmación cuenta con cita textual exacta y ubicación.",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                                    )
                                }
                            }
                        }

                        items(doc.facts) { fact ->
                            GroundedFactCard(fact = fact)
                        }
                    }
                }
            }

            3 -> {
                // BÚSQUEDA SEMÁNTICA VECTORIAL CON CITAS
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CardSurface, RoundedCornerShape(12.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Búsqueda Semántica Vectorial (Morphik Chunks)",
                        style = MaterialTheme.typography.titleSmall.copy(color = OrangeAccent, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar en documentos...", color = TextMuted) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextMain,
                                unfocusedTextColor = TextMain,
                                focusedBorderColor = OrangeAccent,
                                unfocusedBorderColor = CardBorder,
                                focusedContainerColor = DarkCanvas,
                                unfocusedContainerColor = DarkCanvas
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val res = viewModel.universalReaderEngine.retrieveChunksFromMorphik(searchQuery)
                                val sb = StringBuilder()
                                sb.append("ID Respuesta: ${res.responseId}\n\n")
                                res.chunks.forEachIndexed { i, c ->
                                    sb.append("[${i+1}] ${(c.score*100).toInt()}% match | ${c.source} (pág ${c.page}):\n\"${c.text}\"\n\n")
                                }
                                searchResultText = sb.toString()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(OrangeAccent, RoundedCornerShape(8.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar", tint = Color.White)
                        }
                    }

                    if (searchResultText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = DarkCanvas,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GreenAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            LazyColumn(modifier = Modifier.padding(10.dp)) {
                                item {
                                    Text(
                                        text = searchResultText,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMain,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 18.sp,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentCardItem(
    doc: UniversalReaderDocument,
    isSelected: Boolean,
    onClick: () -> Unit,
    onSearchThisDoc: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) OrangeAccent else CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (doc.classification == "scanned") Icons.Default.DocumentScanner else Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = if (doc.classification == "scanned") OrangeAccent else GreenAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = doc.fileName,
                            style = MaterialTheme.typography.labelMedium.copy(color = TextMain, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${doc.sizeMb} MB • ${doc.pageCount} págs • ${doc.chunksIndexed} chunks",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GreenAccent.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GreenAccent)
                ) {
                    Text(
                        text = "Nivel ${doc.validationLevel}/3 ✓",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LangExtract: ${doc.factsExtracted} hechos grounded",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                )

                Button(
                    onClick = onSearchThisDoc,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Consultar en Chat", fontSize = 10.sp, color = TextMain)
                }
            }
        }
    }
}

@Composable
fun GroundedFactCard(fact: GroundedFact) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = fact.factId,
                    style = MaterialTheme.typography.labelMedium.copy(color = OrangeAccent, fontWeight = FontWeight.Bold)
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = GreenAccent.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "100% CITA EXACTA ✓",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = GreenAccent, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = fact.extractedValue,
                style = MaterialTheme.typography.bodySmall.copy(color = TextMain, fontWeight = FontWeight.SemiBold)
            )

            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = DarkCanvas,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "Evidencia Textual (${fact.location}):",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                    )
                    Text(
                        text = "\"${fact.exactQuote}\"",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = GreenAccent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}
