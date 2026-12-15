package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.example.engine.ApprovalRequest
import com.example.engine.ComputerActionLog
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComputerUseScreen(
    viewModel: ImperialChatViewModel
) {
    val pendingApprovals by viewModel.pendingApprovals.collectAsState()
    val approvalHistory by viewModel.approvalHistory.collectAsState()
    val actionLogs by viewModel.computerActionLogs.collectAsState()

    var testUrl by remember { mutableStateOf("https://github.com/imperial-ai/workspace") }
    var testText by remember { mutableStateOf("sudo apt-get update && build_engine") }
    var testCoordX by remember { mutableStateOf("540") }
    var testCoordY by remember { mutableStateOf("960") }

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
                            imageVector = Icons.Default.Computer,
                            contentDescription = "Computer Use",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Computer Use (SAI Architecture)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFFECECEC),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Control de GUI • screenshot() • click() • type_text() • navigate()",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF38BDF8))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- APPROVAL GATE PANEL (CRITICAL SECURITY) ---
        if (pendingApprovals.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF332014)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Shield, contentDescription = "Security", tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Approval Gate — ${pendingApprovals.size} Solicitud(es) Pendiente(s)",
                            style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    pendingApprovals.forEach { req ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF221610),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${req.id}: [${req.actionType.uppercase()}]",
                                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = req.details,
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB4B4B4), fontSize = 11.sp)
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { viewModel.denyRequest(req.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(36.dp).testTag("deny_btn_${req.id}")
                                    ) {
                                        Text("Deny", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { viewModel.approveRequest(req.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A37F)),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(36.dp).testTag("approve_btn_${req.id}")
                                    ) {
                                        Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // --- COMPUTER USE ACTIONS DISPATCHER ---
        Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF242424)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Disparador de Acciones @computer",
                    style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Action 1: screenshot()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1. screenshot()", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), fontFamily = FontFamily.Monospace))
                    Button(
                        onClick = {
                            viewModel.modelRouter.computerUseSkill.screenshot()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Capturar", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action 2: click(x, y)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("2. click(540, 960)", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), fontFamily = FontFamily.Monospace))
                    Button(
                        onClick = {
                            val x = testCoordX.toIntOrNull() ?: 540
                            val y = testCoordY.toIntOrNull() ?: 960
                            viewModel.modelRouter.computerUseSkill.click(x, y, requireApproval = true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Solicitar Clic", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action 3: navigate(url)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3. navigate(url)", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), fontFamily = FontFamily.Monospace))
                    Button(
                        onClick = {
                            viewModel.modelRouter.computerUseSkill.navigate(testUrl, requireApproval = true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10A37F)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Navegar URL", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- ACTION LOGS & AUDIT TRAIL ---
        Text(
            text = "Registro de Auditoría de Acciones GUI",
            style = MaterialTheme.typography.titleSmall.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(actionLogs) { log ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF222222),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.size(8.dp)
                        ) {}
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(log.action, style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF38BDF8), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold))
                                Text(log.timestamp, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 10.sp))
                            }
                            Text(log.description, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB4B4B4), fontSize = 11.sp))
                        }
                    }
                }
            }
        }
    }
}
