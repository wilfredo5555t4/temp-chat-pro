package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.SpecKitEngine
import com.example.engine.SpecKitResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpecKitScreen(
    onSendToChat: (String) -> Unit = {}
) {
    val specEngine = remember { SpecKitEngine() }
    var selectedTab by remember { mutableStateOf(0) } // 0: /specify, 1: /plan, 2: /tasks, 3: /implement
    var ideaInput by remember { mutableStateOf("Desarrollar un sistema de orquestación de agentes con Computer Use y fallback multi-modelo") }
    var currentResult by remember { mutableStateOf<SpecKitResult?>(null) }

    LaunchedEffect(selectedTab) {
        val cmd = when (selectedTab) {
            0 -> "/specify $ideaInput"
            1 -> "/plan $ideaInput"
            2 -> "/tasks $ideaInput"
            3 -> "/implement TASK-01 Módulo de conexión Room y API"
            else -> "/specify $ideaInput"
        }
        currentResult = specEngine.executeCommand(cmd)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF181818))
            .padding(16.dp)
    ) {
        // --- HEADER ---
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
                            imageVector = Icons.Default.Article,
                            contentDescription = "Spec Kit",
                            tint = Color(0xFF10A37F),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Spec Kit — Desarrollo Guiado por Especificaciones",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFFECECEC),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "/specify • /plan • /tasks • /implement",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF10A37F))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- COMMAND TABS ---
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF202020),
            contentColor = Color(0xFF10A37F),
            divider = {}
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("/specify", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("/plan", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("/tasks", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("/implement", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- INPUT PROMPT BAR ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = ideaInput,
                onValueChange = { ideaInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("speckit_input_field"),
                placeholder = { Text("Escribe la idea o requerimiento...", color = Color(0xFF8E8EA0)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFFECECEC),
                    unfocusedTextColor = Color(0xFFECECEC),
                    focusedBorderColor = Color(0xFF10A37F),
                    unfocusedBorderColor = Color(0xFF424242),
                    focusedContainerColor = Color(0xFF202020),
                    unfocusedContainerColor = Color(0xFF202020)
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val cmdPrefix = when (selectedTab) {
                        0 -> "/specify"
                        1 -> "/plan"
                        2 -> "/tasks"
                        3 -> "/implement"
                        else -> "/specify"
                    }
                    currentResult = specEngine.executeCommand("$cmdPrefix $ideaInput")
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A37F)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(52.dp).testTag("speckit_generate_button")
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Generar")
                Spacer(modifier = Modifier.width(4.dp))
                Text("EJECUTAR", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- RESULT VIEW ---
        currentResult?.let { res ->
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF242424)),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF153326)
                        ) {
                            Text(
                                text = "Comando: ${res.command}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF10A37F),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }

                        Text(
                            text = "${res.latencyMs} ms",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontFamily = FontFamily.Monospace)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f)
                    ) {
                        item {
                            Text(
                                text = res.outputText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFECECEC),
                                    fontFamily = if (res.command == "/implement") FontFamily.Monospace else FontFamily.Default,
                                    lineHeight = 20.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSendToChat("${res.command} $ideaInput")
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF10A37F))
                        ) {
                            Icon(imageVector = Icons.Default.Chat, contentDescription = "Chat", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar al Chat Principal", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
