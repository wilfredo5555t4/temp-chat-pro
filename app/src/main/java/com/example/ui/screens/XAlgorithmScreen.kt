package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.engine.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XAlgorithmScreen() {
    val engine = remember { XAlgorithmEngine() }
    var queryText by remember { mutableStateOf("algoritmo de recomendación y ranking con IA") }
    var candidates by remember { mutableStateOf(XAlgorithmEngine.getSampleCandidates()) }
    var rankingResult by remember { mutableStateOf<XAlgorithmResult?>(null) }
    var activeTab by remember { mutableStateOf(0) } // 0: Ranked Feed, 1: 21 Hydrators, 2: Engagement Matrix, 3: Architecture

    LaunchedEffect(Unit) {
        rankingResult = engine.runRankingPipeline(queryText, candidates)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF181818))
            .padding(16.dp)
    ) {
        // --- HEADER BANNER ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF242424))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AllInclusive,
                            contentDescription = "X Algorithm",
                            tint = Color(0xFF1D9BF0),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "X Algorithm — Sistema de Ranking",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFFECECEC),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "ThunderCache • Phoenix Retrieval • Grox • HomeMixer • O(M×L)",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF1D9BF0))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- QUERY INPUT & SIMULATION TRIGGER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = queryText,
                onValueChange = { queryText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("x_algo_query_input"),
                placeholder = { Text("Query semántica para Phoenix ANN...", color = Color(0xFF8E8EA0)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFFECECEC),
                    unfocusedTextColor = Color(0xFFECECEC),
                    focusedBorderColor = Color(0xFF1D9BF0),
                    unfocusedBorderColor = Color(0xFF424242),
                    focusedContainerColor = Color(0xFF202020),
                    unfocusedContainerColor = Color(0xFF202020)
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    rankingResult = engine.runRankingPipeline(queryText, candidates)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D9BF0)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(52.dp).testTag("run_x_algo_button")
            ) {
                Icon(imageVector = Icons.Default.Bolt, contentDescription = "Run", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("RANKING", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- TELEMETRY ROW ---
        rankingResult?.let { res ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Latency Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF222222),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Latencia Pipeline", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 10.sp))
                        Text("${res.pipelineLatencyMs} ms", style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFF10A37F), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                    }
                }

                // ThunderCache Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF222222),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("ThunderCache Hit", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 10.sp))
                        Text("${res.cacheStats.hitRatePct}% (<1ms)", style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFF1D9BF0), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                    }
                }

                // Candidate Isolation Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF222222),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Isolation O(M×L)", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 10.sp))
                        Text(res.isolationMetrics.efficiencyGainPct, style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- TABS ---
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color(0xFF202020),
            contentColor = Color(0xFF1D9BF0),
            divider = {}
        ) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Feed Clasificado", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("21 Hidratadores", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Engagement (15)", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("Arquitectura", fontSize = 11.sp, fontWeight = FontWeight.Bold) })
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- TAB CONTENT ---
        rankingResult?.let { res ->
            when (activeTab) {
                0 -> {
                    // TAB 0: Ranked Feed List
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(res.rankedCandidates) { index, cand ->
                            RankedCandidateCard(index = index + 1, candidate = cand)
                        }
                    }
                }
                1 -> {
                    // TAB 1: 21 Hydrators View
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(res.rankedCandidates) { index, cand ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF242424)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#$index @${cand.author}", style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold))
                                        Text("Score: ${cand.rankScore}", style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF1D9BF0), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    cand.hydratedSignals.forEach { (signal, value) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(signal, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB4B4B4), fontSize = 11.sp))
                                            Text(value.toString(), style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF10A37F), fontFamily = FontFamily.Monospace, fontSize = 11.sp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // TAB 2: Engagement Predictions Matrix
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(res.rankedCandidates) { index, cand ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF242424)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("#$index @${cand.author} — Predicciones de Acción", style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    cand.engagementPredictions.entries.chunked(3).forEach { rowEntries ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowEntries.forEach { (action, prob) ->
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFF1A1A1A),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(modifier = Modifier.padding(6.dp)) {
                                                        Text(action, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 9.sp))
                                                        Text(prob.toString(), style = MaterialTheme.typography.labelMedium.copy(color = if (action.startsWith("p_block") || action.startsWith("p_mute")) Color(0xFFEF4444) else Color(0xFF10A37F), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // TAB 3: Architecture Specs
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF242424)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Especificaciones X Algorithm", style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(10.dp))

                            listOf(
                                "A. ThunderCache" to "Caché L1 sub-milisegundo en memoria con TTL y telemetría de hit rate.",
                                "B. Phoenix Retrieval" to "ANN Two-Tower Transformer para embeddings de candidatos y búsqueda semántica.",
                                "C. Grox Quality" to "Filtro anti-spam y analizador de slop con umbral estricto (slop_score_threshold: 0.7).",
                                "D. HomeMixer" to "21 hidratadores de contexto (Social Graph, Freshness, Reputación, Velocidad, Media, etc.).",
                                "E. Engagement Predictor" to "Vector multi-tarea prediciendo 15 acciones (dwell_time, like, repost, share, copy, save, etc.).",
                                "F. Candidate Isolation" to "Atención lineal O(M×L) en vez de cuadrática O(M²×L) con ahorro >80% en FLOPs."
                            ).forEach { (title, desc) ->
                                Text(title, style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1D9BF0), fontWeight = FontWeight.Bold))
                                Text(desc, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB4B4B4), lineHeight = 18.sp))
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankedCandidateCard(index: Int, candidate: RankedCandidate) {
    val isSpam = candidate.isSpam
    val passed = candidate.passedQualityFilter

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSpam) Color(0xFF2C1E1E) else Color(0xFF242424)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (index == 1) Color(0xFF1D9BF0) else Color(0xFF383838),
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "#$index",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "@${candidate.author}",
                        style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold)
                    )
                    if (candidate.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verified", tint = Color(0xFF1D9BF0), modifier = Modifier.size(16.dp))
                    }
                }

                // Rank Score Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSpam) Color(0xFF4C1D1D) else Color(0xFF1D3557)
                ) {
                    Text(
                        text = "Score: ${candidate.rankScore}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSpam) Color(0xFFEF4444) else Color(0xFF64B5F6),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Content Snippet
            Text(
                text = candidate.content,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (candidate.content.contains("```")) Color(0xFF10A37F) else Color(0xFFECECEC),
                    fontFamily = if (candidate.content.contains("```")) FontFamily.Monospace else FontFamily.Default,
                    lineHeight = 18.sp
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Badges Row (Grox Quality, Phoenix Sim, Spam Filter)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF1A1A1A)
                ) {
                    Text(
                        text = "Phoenix Sim: ${candidate.phoenixSimilarity}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB4B4B4), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF1A1A1A)
                ) {
                    Text(
                        text = "Grox Calidad: ${candidate.qualityScore}",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(color = if (passed) Color(0xFF10A37F) else Color(0xFFEF4444), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    )
                }

                if (isSpam) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEF4444)
                    ) {
                        Text(
                            text = "SPAM DETECTADO",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
