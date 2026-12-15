package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MitosisComponentEntity
import com.example.ui.ImperialChatViewModel

// Paleta Estricta SIN MORADO
private val DarkBackground = Color(0xFF0A0F1D)
private val DarkCardBg = Color(0xFF131B2E)
private val CardBorderColor = Color(0xFF1E293B)
private val GoldAccent = Color(0xFFD4AF37)
private val SapphireBlue = Color(0xFF3B82F6)
private val CyberCyan = Color(0xFF06B6D4)
private val EmeraldPrimary = Color(0xFF10B981)
private val AmberOrange = Color(0xFFF97316)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MitosisScreen(
    viewModel: ImperialChatViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val components by viewModel.mitosisComponents.collectAsState()
    var componentNameInput by remember { mutableStateOf("") }
    var componentSpecInput by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: React, 1: Vue, 2: Angular, 3: Svelte, 4: Solid
    val frameworkNames = listOf("React", "Vue 3", "Angular 17", "Svelte 5", "Solid.js")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(GoldAccent.copy(alpha = 0.2f))
                                .border(1.dp, GoldAccent, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Mitosis Multi-Framework", color = LightText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("1 Código Universal → React, Vue, Angular, Svelte, Solid", color = CyberCyan, fontSize = 11.sp)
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
            // New Component Input
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(0.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Crear Componente Canónico Mitosis:", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = componentNameInput,
                            onValueChange = { componentNameInput = it },
                            placeholder = { Text("Nombre (ej. ImperialCard)", color = MutedText, fontSize = 12.sp) },
                            modifier = Modifier.weight(0.4f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = CardBorderColor,
                                focusedTextColor = LightText,
                                unfocusedTextColor = LightText
                            ),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = componentSpecInput,
                            onValueChange = { componentSpecInput = it },
                            placeholder = { Text("Especificación / Props...", color = MutedText, fontSize = 12.sp) },
                            modifier = Modifier.weight(0.6f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = CardBorderColor,
                                focusedTextColor = LightText,
                                unfocusedTextColor = LightText
                            ),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (componentNameInput.isNotBlank()) {
                                viewModel.compileMitosis(componentNameInput, componentSpecInput.ifBlank { "High-performance reactive component" })
                                componentNameInput = ""
                                componentSpecInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compilar a los 5 Frameworks Simultáneamente", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Framework Target Tab Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = DarkCardBg,
                contentColor = GoldAccent
            ) {
                frameworkNames.forEachIndexed { index, name ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(name, fontSize = 11.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            // List of Compiled Components
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(components) { c ->
                    MitosisComponentCard(c, selectedTab)
                }
            }
        }
    }
}

@Composable
fun MitosisComponentCard(c: MitosisComponentEntity, selectedTab: Int) {
    val code = when (selectedTab) {
        0 -> c.compiledReactCode
        1 -> c.compiledVueCode
        2 -> c.compiledAngularCode
        3 -> c.compiledSvelteCode
        else -> c.compiledSolidCode
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(c.componentName, color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                SeverityPill(c.compilationStatus, EmeraldPrimary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Mitosis Source Spec: ${c.mitosisSourceJson}", color = MutedText, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(10.dp))

            // Code Output
            Text(
                code,
                color = LightText,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                modifier = Modifier
                    .background(DarkBackground, RoundedCornerShape(6.dp))
                    .padding(10.dp)
                    .fillMaxWidth()
            )
        }
    }
}
