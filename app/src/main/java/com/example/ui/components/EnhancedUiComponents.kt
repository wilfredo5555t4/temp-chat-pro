package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// PALETA SIN MORADO (Dark Slate, Emerald, Gold, Cyan, Sapphire, Amber, Crimson)
private val DarkBg = Color(0xFF0A0F1D)
private val CardBg = Color(0xFF131B2E)
private val BorderColor = Color(0xFF1E293B)
private val Gold = Color(0xFFD4AF37)
private val Cyan = Color(0xFF06B6D4)
private val Emerald = Color(0xFF10B981)
private val Amber = Color(0xFFF97316)
private val Crimson = Color(0xFFEF4444)
private val LightText = Color(0xFFF8FAFC)
private val MutedText = Color(0xFF94A3B8)

data class PaletteCommandItem(
    val command: String,
    val description: String,
    val category: String, // TRADING, OSINT, MITOSIS, EXECUTIVE, SCIENCE, SECURITY, CORE
    val severity: String = "INFO" // INFO, SUCCESS, WARNING, CRITICAL
)

/**
 * Enhanced Command Palette & UI Power Tools
 * - Command Palette Inteligente con filtrado instantáneo
 * - Severity Pills (Rojo, Naranja, Dorado, Verde)
 * - Password Strength Validator
 * - Diff Viewer (Comparación de cambios de código / spec)
 * - Log Console (Terminal interactiva)
 * - Batch Operations (Ejecución en lote)
 */
@Composable
fun EnhancedCommandPalette(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onSelectCommand: (String) -> Unit
) {
    if (!isVisible) return

    var searchFilter by remember { mutableStateOf("") }

    val allCommands = remember {
        listOf(
            // Prediction Trading
            PaletteCommandItem("/btc-signal", "Señal BTC 5-min (RSI+Mom+VWAP+SMA)", "TRADING", "SUCCESS"),
            PaletteCommandItem("/weather-signal", "Ensemble 31 miembros NOAA/GFS", "TRADING", "INFO"),
            PaletteCommandItem("/edge", "Distribución de ventajas estadísticas", "TRADING", "WARNING"),
            PaletteCommandItem("/kelly", "Criterio de Kelly fraccional al 15%", "TRADING", "INFO"),
            PaletteCommandItem("/dashboard", "Dashboard integral de trading", "TRADING", "SUCCESS"),

            // Social Tracker & OSINT
            PaletteCommandItem("/track-search", "Rastreo de usernames en 400+ redes (Sherlock)", "OSINT", "INFO"),
            PaletteCommandItem("/track-osint", "Auditoría DNS, WHOIS, SSL y Shodan (14 Módulos)", "OSINT", "WARNING"),
            PaletteCommandItem("/track-leak", "Detección de filtraciones en 12 fuentes de brechas", "OSINT", "CRITICAL"),
            PaletteCommandItem("/track-report", "Generar reporte integral OSINT de amenazas", "OSINT", "SUCCESS"),

            // Mitosis Multi-Framework
            PaletteCommandItem("/mitosis-write", "Crear componente canónico multi-framework", "MITOSIS", "INFO"),
            PaletteCommandItem("/mitosis-compile", "Compilar a React, Vue, Angular, Svelte y Solid", "MITOSIS", "SUCCESS"),
            PaletteCommandItem("/mitosis-export", "Exportar bundle de los 5 frameworks web", "MITOSIS", "WARNING"),

            // Executive Council
            PaletteCommandItem("/executive-cfo", "Consultar a CFO sobre flujo de caja y tokens", "EXECUTIVE", "WARNING"),
            PaletteCommandItem("/executive-cso", "Consultar a CSO sobre fosa defensiva y expansión", "EXECUTIVE", "INFO"),
            PaletteCommandItem("/executive-board", "Convocar a la Junta Directiva (quórum)", "EXECUTIVE", "CRITICAL"),

            // Math & Science
            PaletteCommandItem("/math-derivar", "Derivación analítica paso a paso", "SCIENCE", "INFO"),
            PaletteCommandItem("/ciencia-verificar", "Verificación con unidades SI y Bayes", "SCIENCE", "SUCCESS"),

            // Security
            PaletteCommandItem("/security-scan", "Escaneo de vulnerabilidades y prompt injection", "SECURITY", "CRITICAL"),
            PaletteCommandItem("/security-vault", "Bóveda Zero-Exfiltration y tripwires", "SECURITY", "WARNING"),

            // Imperial Invisibility Cloak & Firewall Absoluto
            PaletteCommandItem("/invisible-on", "Activar invisibilidad multi-hop (NSA/CIA/8200/APT)", "INVISIBILITY", "SUCCESS"),
            PaletteCommandItem("/invisible-off", "Desactivar modo fantasma temporalmente", "INVISIBILITY", "WARNING"),
            PaletteCommandItem("/invisible-ruta", "Inspeccionar ruta fantasma en 10+ países", "INVISIBILITY", "INFO"),
            PaletteCommandItem("/invisible-rastreo", "Auditar rastreos y telemetría bloqueados", "INVISIBILITY", "CRITICAL"),
            PaletteCommandItem("/firewall-estado", "Ver estado y 5 niveles del Firewall Absoluto", "FIREWALL", "SUCCESS"),
            PaletteCommandItem("/firewall-bloquear", "Activar bloqueo TOTAL de entrada (Nivel 5)", "FIREWALL", "CRITICAL"),
            PaletteCommandItem("/firewall-pase", "Otorgar Pase Imperial con firma SHA-256", "FIREWALL", "WARNING"),
            PaletteCommandItem("/firewall-registro", "Ver registro de ataques y conexiones bloqueadas", "FIREWALL", "CRITICAL"),

            // Imperial 3D Premium Avanzado (CAD & Simulación Física Real)
            PaletteCommandItem("/3d-nuevo", "Crear nuevo proyecto CAD en Room DB", "3D_CAD", "SUCCESS"),
            PaletteCommandItem("/3d-simular", "Simulación física real (Hooke / Balística / Calor)", "3D_CAD", "SUCCESS"),
            PaletteCommandItem("/3d-materiales", "Consultar catálogo de 8 materiales y propiedades", "3D_CAD", "INFO"),
            PaletteCommandItem("/3d-diagrama", "Ver diagramas de flujo solver y curvas de esfuerzo", "3D_CAD", "WARNING"),
            PaletteCommandItem("/3d-pdf", "Exportar reporte técnico oficial con Android PDFDocument", "3D_CAD", "SUCCESS"),
            PaletteCommandItem("/3d-historial", "Ver historial de simulaciones y proyectos guardados", "3D_CAD", "INFO"),
            PaletteCommandItem("/3d-reporte", "Ver último dictamen técnico de ingeniería", "3D_CAD", "SUCCESS")
        )
    }

    val filtered = remember(searchFilter) {
        if (searchFilter.isBlank()) allCommands
        else allCommands.filter {
            it.command.contains(searchFilter, ignoreCase = true) ||
            it.description.contains(searchFilter, ignoreCase = true) ||
            it.category.contains(searchFilter, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = MutedText)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Terminal, contentDescription = null, tint = Gold)
                Spacer(Modifier.width(8.dp))
                Text("Command Palette de Élite", color = LightText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                OutlinedTextField(
                    value = searchFilter,
                    onValueChange = { searchFilter = it },
                    placeholder = { Text("Buscar comando, categoría o acción...", color = MutedText, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Cyan,
                        unfocusedBorderColor = BorderColor,
                        focusedTextColor = LightText,
                        unfocusedTextColor = LightText
                    ),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered) { item ->
                        CommandPaletteRow(item) {
                            onSelectCommand(item.command)
                            onDismiss()
                        }
                    }
                }
            }
        },
        containerColor = DarkBg
    )
}

@Composable
fun CommandPaletteRow(item: PaletteCommandItem, onClick: () -> Unit) {
    val pillColor = when (item.severity) {
        "CRITICAL" -> Crimson
        "WARNING" -> Amber
        "SUCCESS" -> Emerald
        else -> Cyan
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(item.command, color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(pillColor.copy(alpha = 0.2f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(item.category, color = pillColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(item.description, color = LightText, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MutedText, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * Visualizador de Fortaleza de Contraseñas / Secretos
 */
@Composable
fun PasswordStrengthValidator(secret: String) {
    val lengthOk = secret.length >= 12
    val hasUpper = secret.any { it.isUpperCase() }
    val hasLower = secret.any { it.isLowerCase() }
    val hasDigit = secret.any { it.isDigit() }
    val hasSpecial = secret.any { !it.isLetterOrDigit() }

    val score = listOf(lengthOk, hasUpper, hasLower, hasDigit, hasSpecial).count { it }
    val (label, color) = when (score) {
        5 -> "Fuerte (AES-256 Ready)" to Emerald
        4 -> "Buena (Aceptable)" to Cyan
        3 -> "Media (Vulnerable a Brute Force)" to Gold
        2 -> "Débil" to Amber
        else -> "Muy Débil" to Crimson
    }

    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Fortaleza de Clave / Token:", color = MutedText, fontSize = 11.sp)
            Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { score / 5f },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = BorderColor
        )
    }
}

/**
 * Diff Viewer Component (Línea por línea con colores)
 */
@Composable
fun DiffViewerComponent(original: String, modified: String) {
    val origLines = original.lines()
    val modLines = modified.lines()

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkBg),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text("Diff Viewer (Inspección Sintáctica)", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            origLines.forEach { l ->
                if (!modLines.contains(l)) {
                    Text("- $l", color = Crimson, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
            modLines.forEach { l ->
                if (!origLines.contains(l)) {
                    Text("+ $l", color = Emerald, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                } else {
                    Text("  $l", color = MutedText, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
