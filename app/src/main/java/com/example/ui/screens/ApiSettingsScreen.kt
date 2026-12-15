package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ApiProviderEntity
import com.example.ui.ImperialChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiSettingsScreen(viewModel: ImperialChatViewModel) {
    val apiProviders by viewModel.apiProviders.collectAsState()
    var testStatusMap by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF212121))
            .padding(16.dp)
    ) {
        // Header banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2F2F2F))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SettingsInputComponent,
                        contentDescription = "API Settings",
                        tint = Color(0xFF10A37F),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Configuración Multi-API",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color(0xFFECECEC),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Imperial API es la PRINCIPAL (Prioridad 1, se consulta PRIMERO). Si falla o no está configurada, se ejecuta el enrutamiento y fallback automático a Qwen 3.8-27B, Gemini, OpenAI, Claude y Ollama.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB4B4B4), lineHeight = 18.sp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(apiProviders.sortedBy { it.priority }, key = { it.providerId }) { provider ->
                ApiProviderCard(
                    provider = provider,
                    testResult = testStatusMap[provider.providerId],
                    onUpdate = { updated -> viewModel.updateApiProvider(updated) },
                    onTestConnection = {
                        testStatusMap = testStatusMap + (provider.providerId to "Probando conexión...")
                        viewModel.testApiConnection(provider) { status ->
                            testStatusMap = testStatusMap + (provider.providerId to status)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiProviderCard(
    provider: ApiProviderEntity,
    testResult: String?,
    onUpdate: (ApiProviderEntity) -> Unit,
    onTestConnection: () -> Unit
) {
    var url by remember(provider.url) { mutableStateOf(provider.url) }
    var apiKey by remember(provider.apiKey) { mutableStateOf(provider.apiKey) }
    var model by remember(provider.model) { mutableStateOf(provider.model) }
    var isEnabled by remember(provider.isEnabled) { mutableStateOf(provider.isEnabled) }
    var showApiKey by remember { mutableStateOf(false) }
    var enableThinking by remember(provider.enableThinking) { mutableStateOf(provider.enableThinking) }
    var reasoningEffort by remember(provider.reasoningEffort) { mutableStateOf(provider.reasoningEffort) }

    val isImperial = provider.providerId == "imperial"
    val isQwen = provider.providerId == "qwen"

    // Status styling
    val (statusColor, statusText) = when (provider.status.lowercase()) {
        "connected" -> Pair(Color(0xFF10A37F), "● Conectado")
        "testing" -> Pair(Color(0xFFF59E0B), "● Probando")
        "error" -> Pair(Color(0xFFEF4444), "● Sin conexión")
        else -> Pair(Color(0xFF6B7280), "○ No configurado")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isImperial) Color(0xFF2A2E2B) else Color(0xFF262626)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row with Title, Priority badge and Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isImperial) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Imperial Primary",
                            tint = Color(0xFF10A37F),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Column {
                        Text(
                            text = provider.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color(0xFFECECEC),
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Prioridad #${provider.priority}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF10A37F),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isEnabled) "HABILITADA" else "DESHABILITADA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isEnabled) Color(0xFF10A37F) else Color(0xFF8E8EA0),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { checked ->
                            isEnabled = checked
                            onUpdate(
                                provider.copy(
                                    isEnabled = checked,
                                    url = url,
                                    apiKey = apiKey,
                                    model = model,
                                    enableThinking = enableThinking,
                                    reasoningEffort = reasoningEffort
                                )
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF10A37F),
                            uncheckedThumbColor = Color(0xFFB4B4B4),
                            uncheckedTrackColor = Color(0xFF424242)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Campo: URL del Endpoint
            if (isImperial || provider.providerId == "ollama" || provider.providerId == "qwen" || provider.url.isNotEmpty()) {
                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it
                        onUpdate(provider.copy(url = it, apiKey = apiKey, model = model, isEnabled = isEnabled, enableThinking = enableThinking, reasoningEffort = reasoningEffort))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("URL del Endpoint", color = Color(0xFFB4B4B4)) },
                    placeholder = { Text(if (isImperial) "https://tu-api.imperial.com" else "http://localhost:11434", color = Color(0xFF6B7280)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFECECEC),
                        unfocusedTextColor = Color(0xFFECECEC),
                        focusedBorderColor = Color(0xFF10A37F),
                        unfocusedBorderColor = Color(0xFF424242),
                        focusedContainerColor = Color(0xFF1F1F1F),
                        unfocusedContainerColor = Color(0xFF1F1F1F)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Campo: API Key (con mostrar/ocultar)
            if (provider.providerId != "ollama") {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        onUpdate(provider.copy(apiKey = it, url = url, model = model, isEnabled = isEnabled, enableThinking = enableThinking, reasoningEffort = reasoningEffort))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("API Key ${if (isImperial) "(Bearer Token)" else ""}", color = Color(0xFFB4B4B4)) },
                    placeholder = { Text("Ingrese API Key", color = Color(0xFF6B7280)) },
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showApiKey) "Ocultar" else "Mostrar",
                                tint = Color(0xFFB4B4B4)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFFECECEC),
                        unfocusedTextColor = Color(0xFFECECEC),
                        focusedBorderColor = Color(0xFF10A37F),
                        unfocusedBorderColor = Color(0xFF424242),
                        focusedContainerColor = Color(0xFF1F1F1F),
                        unfocusedContainerColor = Color(0xFF1F1F1F)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Campo: Nombre del Modelo
            OutlinedTextField(
                value = model,
                onValueChange = {
                    model = it
                    onUpdate(provider.copy(model = it, url = url, apiKey = apiKey, isEnabled = isEnabled, enableThinking = enableThinking, reasoningEffort = reasoningEffort))
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre del Modelo", color = Color(0xFFB4B4B4)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFFECECEC),
                    unfocusedTextColor = Color(0xFFECECEC),
                    focusedBorderColor = Color(0xFF10A37F),
                    unfocusedBorderColor = Color(0xFF424242),
                    focusedContainerColor = Color(0xFF1F1F1F),
                    unfocusedContainerColor = Color(0xFF1F1F1F)
                )
            )

            // OpenRouter Model Presets
            if (provider.providerId == "openrouter") {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Modelos populares en OpenRouter:", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 10.sp))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("deepseek/deepseek-r1", "meta-llama/llama-3.3-70b-instruct:free", "google/gemini-2.0-flash-exp:free").forEach { mPreset ->
                        FilterChip(
                            selected = model == mPreset,
                            onClick = {
                                model = mPreset
                                onUpdate(provider.copy(model = mPreset, url = url, apiKey = apiKey, isEnabled = isEnabled, enableThinking = enableThinking, reasoningEffort = reasoningEffort))
                            },
                            label = { Text(mPreset.substringBefore(":").substringAfter("/"), fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF10A37F),
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFF222222),
                                labelColor = Color(0xFFB4B4B4)
                            )
                        )
                    }
                }
            }

            // Extra Settings for Qwen (Thinking mode + Reasoning Effort)
            if (isQwen) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E1E1E),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = "Thinking Mode",
                                    tint = Color(0xFF10A37F),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Thinking Mode (Razonamiento)",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFECECEC), fontWeight = FontWeight.Bold)
                                )
                            }
                            Switch(
                                checked = enableThinking,
                                onCheckedChange = {
                                    enableThinking = it
                                    onUpdate(provider.copy(enableThinking = it, url = url, apiKey = apiKey, model = model, reasoningEffort = reasoningEffort, isEnabled = isEnabled))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10A37F)
                                )
                            )
                        }

                        if (enableThinking) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Nivel de Reasoning Effort:",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB4B4B4))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("low" to "Low (2k)", "medium" to "Medium (8k)", "xhigh" to "X-High (16k)").forEach { (key, label) ->
                                    FilterChip(
                                        selected = reasoningEffort == key,
                                        onClick = {
                                            reasoningEffort = key
                                            onUpdate(provider.copy(reasoningEffort = key, enableThinking = enableThinking, url = url, apiKey = apiKey, model = model, isEnabled = isEnabled))
                                        },
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF10A37F),
                                            selectedLabelColor = Color.White,
                                            containerColor = Color(0xFF2F2F2F),
                                            labelColor = Color(0xFFB4B4B4)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics Row: Last test & Latency display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (provider.lastTest.isNotBlank()) "Última prueba: ${provider.lastTest}" else "Última prueba: No ejecutada",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8E8EA0), fontSize = 10.sp)
                    )
                    Text(
                        text = if (provider.latencyMs > 0) "Latencia: ${provider.latencyMs} ms" else "Latencia: -- ms",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (provider.latencyMs > 0) Color(0xFF10A37F) else Color(0xFF8E8EA0),
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    )
                }

                // Botón: "PROBAR CONEXIÓN" (Ping REAL)
                Button(
                    onClick = onTestConnection,
                    modifier = Modifier.height(38.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isImperial) Color(0xFF10A37F) else Color(0xFF2F2F2F),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.NetworkCheck,
                        contentDescription = "Test",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PROBAR CONEXIÓN", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp))
                }
            }

            // Real test result log box
            if (!testResult.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1B1B1B)
                ) {
                    Text(
                        text = testResult,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (testResult.contains("● Conectado")) Color(0xFF10A37F) else if (testResult.contains("● Probando")) Color(0xFFF59E0B) else Color(0xFFECECEC),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }
}
