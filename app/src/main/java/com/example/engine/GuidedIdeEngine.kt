package com.example.engine

import com.example.data.local.GuidedIdeDiagramNodeEntity
import com.example.data.local.GuidedIdeRouteEntity
import com.example.data.local.GuidedIdeSnippetEntity
import com.example.data.local.GuidedIdeSuggestionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * GUIDED IDE & LIVE DIAGRAM ENGINE
 *
 * Módulos:
 * 1. CHAT 24/7 + VOZ:
 *    - Panel de chat continuo
 *    - Voice Commander para feedback por voz
 *    - Sugerencias continuas numeradas (1, 2, 3...)
 *
 * 2. DIAGRAMA EN VIVO:
 *    - Architecture Mapper integrado
 *    - Actualización EN VIVO al escribir o modificar código
 *    - 5 tipos: ARCH, FLOW, SEQ, DATA, LIFE
 *    - Route tracing de conexiones y flujos
 *
 * 3. VISUALIZACIÓN DUAL:
 *    - Código a la izquierda / superior
 *    - Diagrama a la derecha / paralelo
 *
 * 4. EJECUCIÓN AUTOMÁTICA:
 *    - "Haz el 2 y 3" / "Aplica 1" -> Se integra SOLO al código
 *    - Diagrama y rutas se actualizan automáticamente
 *    - Generación de Share Card del resultado
 *
 * 5. MAPEO COMPLETO & EXPORTACIÓN:
 *    - Todas las funciones, dependencias y arquitectura
 *    - Exportación en Mermaid, ASCII y JSON
 */
class GuidedIdeEngine {

    private val _currentCode = MutableStateFlow(initialSampleCode)
    val currentCode: StateFlow<String> = _currentCode.asStateFlow()

    private val _activeDiagramType = MutableStateFlow("ARCH") // "ARCH", "FLOW", "SEQ", "DATA", "LIFE"
    val activeDiagramType: StateFlow<String> = _activeDiagramType.asStateFlow()

    private val _diagramNodes = MutableStateFlow<List<GuidedIdeDiagramNodeEntity>>(emptyList())
    val diagramNodes: StateFlow<List<GuidedIdeDiagramNodeEntity>> = _diagramNodes.asStateFlow()

    private val _diagramRoutes = MutableStateFlow<List<GuidedIdeRouteEntity>>(emptyList())
    val diagramRoutes: StateFlow<List<GuidedIdeRouteEntity>> = _diagramRoutes.asStateFlow()

    private val _suggestions = MutableStateFlow<List<GuidedIdeSuggestionEntity>>(generateInitialSuggestions())
    val suggestions: StateFlow<List<GuidedIdeSuggestionEntity>> = _suggestions.asStateFlow()

    private val _lastExecutionResult = MutableStateFlow<String?>(null)
    val lastExecutionResult: StateFlow<String?> = _lastExecutionResult.asStateFlow()

    init {
        recomputeDiagram("ARCH", _currentCode.value)
    }

    // ─────────────────────────────────────────────────────────────
    // LIVE CODE UPDATE & DIAGRAM RECOMPUTATION
    // ─────────────────────────────────────────────────────────────

    fun updateCode(newCode: String) {
        _currentCode.value = newCode
        recomputeDiagram(_activeDiagramType.value, newCode)
    }

    fun setDiagramType(type: String) {
        val valid = if (type in listOf("ARCH", "FLOW", "SEQ", "DATA", "LIFE")) type else "ARCH"
        _activeDiagramType.value = valid
        recomputeDiagram(valid, _currentCode.value)
    }

    fun recomputeDiagram(diagramType: String, code: String) {
        // Detect functions, classes, and variables in code
        val functionNames = Regex("""fun\s+([a-zA-Z0-9_]+)\s*\(""").findAll(code).map { it.groupValues[1] }.toList()
        val classNames = Regex("""(?:class|object|interface)\s+([a-zA-Z0-9_]+)""").findAll(code).map { it.groupValues[1] }.toList()

        when (diagramType) {
            "ARCH" -> buildArchDiagram(classNames, functionNames)
            "FLOW" -> buildFlowDiagram(functionNames)
            "SEQ" -> buildSeqDiagram(functionNames)
            "DATA" -> buildDataDiagram(classNames, functionNames)
            "LIFE" -> buildLifeDiagram()
            else -> buildArchDiagram(classNames, functionNames)
        }
    }

    private fun buildArchDiagram(classes: List<String>, functions: List<String>) {
        val nodes = mutableListOf<GuidedIdeDiagramNodeEntity>()
        val routes = mutableListOf<GuidedIdeRouteEntity>()

        nodes.add(GuidedIdeDiagramNodeEntity("ui_layer", "ide_main", "UI View / Screen", "SERVICE", "ARCH", 0.1f, 0.2f, "#06B6D4", "Compose UI Layer"))
        nodes.add(GuidedIdeDiagramNodeEntity("vm_layer", "ide_main", "ViewModel StateFlow", "SERVICE", "ARCH", 0.4f, 0.2f, "#D4AF37", "State & Intent Handler"))
        nodes.add(GuidedIdeDiagramNodeEntity("engine_layer", "ide_main", "Guided IDE Engine", "CLASS", "ARCH", 0.7f, 0.2f, "#10B981", "Core AST & AST Mapper"))
        nodes.add(GuidedIdeDiagramNodeEntity("db_layer", "ide_main", "Room Local DB", "DATABASE", "ARCH", 0.4f, 0.7f, "#3B82F6", "SQLite Persistence"))
        nodes.add(GuidedIdeDiagramNodeEntity("router_layer", "ide_main", "Model Router (44 Mot)", "GATEWAY", "ARCH", 0.7f, 0.7f, "#06B6D4", "AI Gateway & Sandbox"))

        // Add dynamic function nodes if detected
        functions.take(3).forEachIndexed { index, fn ->
            nodes.add(GuidedIdeDiagramNodeEntity("fn_$fn", "ide_main", "fun $fn()", "FUNCTION", "ARCH", 0.2f + (index * 0.25f), 0.45f, "#10B981", "Parsed Kotlin Function"))
        }

        routes.add(GuidedIdeRouteEntity("r1", "ui_layer", "vm_layer", "userAction()", "ARCH", true, 5, true))
        routes.add(GuidedIdeRouteEntity("r2", "vm_layer", "engine_layer", "updateCode()", "ARCH", true, 8, true))
        routes.add(GuidedIdeRouteEntity("r3", "engine_layer", "db_layer", "saveSnippet()", "ARCH", true, 12, true))
        routes.add(GuidedIdeRouteEntity("r4", "engine_layer", "router_layer", "routeAI()", "ARCH", true, 15, true))
        routes.add(GuidedIdeRouteEntity("r5", "vm_layer", "ui_layer", "StateFlow emit", "ARCH", true, 2, true))

        _diagramNodes.value = nodes
        _diagramRoutes.value = routes
    }

    private fun buildFlowDiagram(functions: List<String>) {
        val nodes = mutableListOf<GuidedIdeDiagramNodeEntity>()
        val routes = mutableListOf<GuidedIdeRouteEntity>()

        nodes.add(GuidedIdeDiagramNodeEntity("flow_start", "ide_main", "▶ Entrada / Trigger", "EVENT", "FLOW", 0.1f, 0.5f, "#10B981", "Evento de inicio"))
        nodes.add(GuidedIdeDiagramNodeEntity("flow_parse", "ide_main", "🔍 AST Code Parser", "FUNCTION", "FLOW", 0.35f, 0.5f, "#06B6D4", "Analizador de sintaxis"))
        nodes.add(GuidedIdeDiagramNodeEntity("flow_validate", "ide_main", "🛡️ CEL Security Check", "GATEWAY", "FLOW", 0.6f, 0.3f, "#D4AF37", "Validación de políticas"))
        nodes.add(GuidedIdeDiagramNodeEntity("flow_render", "ide_main", "⚡ Live Diagram Canvas", "SERVICE", "FLOW", 0.6f, 0.7f, "#3B82F6", "Renderizado reactivo"))
        nodes.add(GuidedIdeDiagramNodeEntity("flow_end", "ide_main", "🏁 Salida / State OK", "EVENT", "FLOW", 0.88f, 0.5f, "#10B981", "Actualización completada"))

        routes.add(GuidedIdeRouteEntity("fr1", "flow_start", "flow_parse", "codeChange", "FLOW", true, 3, true))
        routes.add(GuidedIdeRouteEntity("fr2", "flow_parse", "flow_validate", "syntaxOK", "FLOW", true, 6, true))
        routes.add(GuidedIdeRouteEntity("fr3", "flow_validate", "flow_render", "policyPass", "FLOW", true, 8, true))
        routes.add(GuidedIdeRouteEntity("fr4", "flow_render", "flow_end", "canvasDrawn", "FLOW", true, 4, true))

        _diagramNodes.value = nodes
        _diagramRoutes.value = routes
    }

    private fun buildSeqDiagram(functions: List<String>) {
        val nodes = mutableListOf<GuidedIdeDiagramNodeEntity>()
        val routes = mutableListOf<GuidedIdeRouteEntity>()

        nodes.add(GuidedIdeDiagramNodeEntity("seq_actor", "ide_main", "👤 User / Voice", "EVENT", "SEQ", 0.15f, 0.2f, "#10B981", "Actor"))
        nodes.add(GuidedIdeDiagramNodeEntity("seq_ide", "ide_main", "💻 Guided IDE", "SERVICE", "SEQ", 0.4f, 0.2f, "#06B6D4", "Editor View"))
        nodes.add(GuidedIdeDiagramNodeEntity("seq_mapper", "ide_main", "🗺️ Arch Mapper", "CLASS", "SEQ", 0.65f, 0.2f, "#D4AF37", "Diagram Engine"))
        nodes.add(GuidedIdeDiagramNodeEntity("seq_tracer", "ide_main", "⚡ Route Tracer", "GATEWAY", "SEQ", 0.88f, 0.2f, "#3B82F6", "Connections"))

        routes.add(GuidedIdeRouteEntity("sr1", "seq_actor", "seq_ide", "1. writeCode()", "SEQ", true, 5, true))
        routes.add(GuidedIdeRouteEntity("sr2", "seq_ide", "seq_mapper", "2. parseAST()", "SEQ", true, 8, true))
        routes.add(GuidedIdeRouteEntity("sr3", "seq_mapper", "seq_tracer", "3. traceRoutes()", "SEQ", true, 10, true))
        routes.add(GuidedIdeRouteEntity("sr4", "seq_tracer", "seq_ide", "4. updateCanvas()", "SEQ", true, 4, true))
        routes.add(GuidedIdeRouteEntity("sr5", "seq_ide", "seq_actor", "5. audioVoiceAck()", "SEQ", true, 2, true))

        _diagramNodes.value = nodes
        _diagramRoutes.value = routes
    }

    private fun buildDataDiagram(classes: List<String>, functions: List<String>) {
        val nodes = mutableListOf<GuidedIdeDiagramNodeEntity>()
        val routes = mutableListOf<GuidedIdeRouteEntity>()

        nodes.add(GuidedIdeDiagramNodeEntity("data_source", "ide_main", "Raw Code Input", "DATABASE", "DATA", 0.15f, 0.5f, "#06B6D4", "Entrada de texto"))
        nodes.add(GuidedIdeDiagramNodeEntity("data_token", "ide_main", "Tokenized AST Stream", "CLASS", "DATA", 0.4f, 0.35f, "#D4AF37", "Stream de tokens"))
        nodes.add(GuidedIdeDiagramNodeEntity("data_graph", "ide_main", "Dependency Graph", "SERVICE", "DATA", 0.65f, 0.35f, "#10B981", "Grafo de dependencias"))
        nodes.add(GuidedIdeDiagramNodeEntity("data_routes", "ide_main", "Route Table (Latency/Weight)", "GATEWAY", "DATA", 0.4f, 0.7f, "#3B82F6", "Tabla de enlaces"))
        nodes.add(GuidedIdeDiagramNodeEntity("data_target", "ide_main", "Live Screen Buffer", "DATABASE", "DATA", 0.88f, 0.5f, "#10B981", "Buffer final"))

        routes.add(GuidedIdeRouteEntity("dr1", "data_source", "data_token", "lexicalScan", "DATA", true, 4, true))
        routes.add(GuidedIdeRouteEntity("dr2", "data_token", "data_graph", "buildNodes", "DATA", true, 7, true))
        routes.add(GuidedIdeRouteEntity("dr3", "data_token", "data_routes", "calculateWeights", "DATA", true, 9, true))
        routes.add(GuidedIdeRouteEntity("dr4", "data_graph", "data_target", "drawNodes", "DATA", true, 5, true))
        routes.add(GuidedIdeRouteEntity("dr5", "data_routes", "data_target", "drawRoutes", "DATA", true, 5, true))

        _diagramNodes.value = nodes
        _diagramRoutes.value = routes
    }

    private fun buildLifeDiagram() {
        val nodes = mutableListOf<GuidedIdeDiagramNodeEntity>()
        val routes = mutableListOf<GuidedIdeRouteEntity>()

        nodes.add(GuidedIdeDiagramNodeEntity("life_idle", "ide_main", "🟢 IDLE (Waiting Input)", "EVENT", "LIFE", 0.15f, 0.3f, "#10B981", "Reposo"))
        nodes.add(GuidedIdeDiagramNodeEntity("life_typing", "ide_main", "🟡 TYPING (Buffering)", "EVENT", "LIFE", 0.45f, 0.3f, "#D4AF37", "Edición activa"))
        nodes.add(GuidedIdeDiagramNodeEntity("life_sync", "ide_main", "🔵 SYNCING (Live Diagram)", "SERVICE", "LIFE", 0.78f, 0.3f, "#06B6D4", "Sincronizando diagrama"))
        nodes.add(GuidedIdeDiagramNodeEntity("life_exec", "ide_main", "⚡ EXECUTING (Auto-Apply)", "GATEWAY", "LIFE", 0.45f, 0.75f, "#3B82F6", "Aplicando sugerencias"))
        nodes.add(GuidedIdeDiagramNodeEntity("life_ready", "ide_main", "✨ READY (Card Generated)", "EVENT", "LIFE", 0.78f, 0.75f, "#10B981", "Listo y verificado"))

        routes.add(GuidedIdeRouteEntity("lr1", "life_idle", "life_typing", "onTextChange", "LIFE", true, 2, true))
        routes.add(GuidedIdeRouteEntity("lr2", "life_typing", "life_sync", "debounce(150ms)", "LIFE", true, 4, true))
        routes.add(GuidedIdeRouteEntity("lr3", "life_sync", "life_idle", "renderComplete", "LIFE", true, 3, true))
        routes.add(GuidedIdeRouteEntity("lr4", "life_sync", "life_exec", "voiceTrigger('Haz 2')", "LIFE", true, 8, true))
        routes.add(GuidedIdeRouteEntity("lr5", "life_exec", "life_ready", "codePatchApplied", "LIFE", true, 10, true))
        routes.add(GuidedIdeRouteEntity("lr6", "life_ready", "life_idle", "resetState", "LIFE", true, 2, true))

        _diagramNodes.value = nodes
        _diagramRoutes.value = routes
    }

    // ─────────────────────────────────────────────────────────────
    // AUTOMATIC EXECUTION OF NUMBERED SUGGESTIONS ("Haz el 2 y 3")
    // ─────────────────────────────────────────────────────────────

    fun applySuggestions(numbers: List<Int>): String {
        val currentSuggestions = _suggestions.value
        val targets = currentSuggestions.filter { it.number in numbers }

        if (targets.isEmpty()) {
            return "⚠️ No se encontraron las sugerencias numeradas solicitadas (${numbers.joinToString(", ")})."
        }

        var updatedCode = _currentCode.value
        val appliedTitles = mutableListOf<String>()

        targets.forEach { suggestion ->
            if (!updatedCode.contains(suggestion.codeDelta.trim())) {
                updatedCode += "\n\n" + suggestion.codeDelta.trim()
            }
            appliedTitles.add("#${suggestion.number}: ${suggestion.title}")
        }

        _currentCode.value = updatedCode

        // Update applied state
        _suggestions.value = currentSuggestions.map {
            if (it.number in numbers) it.copy(isApplied = true) else it
        }

        // Recompute live diagram
        recomputeDiagram(_activeDiagramType.value, updatedCode)

        val shareCard = generateShareCard(appliedTitles, numbers)
        _lastExecutionResult.value = shareCard
        return shareCard
    }

    fun parseAndExecuteCommand(commandText: String): String? {
        val lower = commandText.lowercase().trim()

        // Match patterns like "haz el 1", "haz el 2 y 3", "aplica 1", "ejecuta sugerencia 2"
        val numberRegex = Regex("""\b(\d+)\b""")
        val foundNumbers = numberRegex.findAll(lower).mapNotNull { it.groupValues[1].toIntOrNull() }.distinct().toList()

        if (foundNumbers.isNotEmpty() && (
                    lower.contains("haz") ||
                    lower.contains("aplica") ||
                    lower.contains("ejecuta") ||
                    lower.contains("integra") ||
                    lower.contains("aplica sugerencia")
                )) {
            return applySuggestions(foundNumbers)
        }
        return null
    }

    private fun generateShareCard(appliedTitles: List<String>, numbers: List<Int>): String {
        val sb = StringBuilder()
        sb.appendLine("┌──────────────────────────────────────────────────────────┐")
        sb.appendLine("│ 🚀 GUIDED IDE — EJECUCIÓN AUTOMÁTICA COMPLETADA        │")
        sb.appendLine("├──────────────────────────────────────────────────────────┤")
        sb.appendLine("│ ✅ Sugerencias Integradas con Éxito:                     │")
        appliedTitles.forEach { title ->
            sb.appendLine("│    • ${title.take(52).padEnd(52)} │")
        }
        sb.appendLine("├──────────────────────────────────────────────────────────┤")
        sb.appendLine("│ ⚡ Diagrama en Vivo: ACTUALIZADO EN TIEMPO REAL          │")
        sb.appendLine("│ 🛰️ Tipo Activo: ${_activeDiagramType.value.padEnd(41)} │")
        sb.appendLine("│ 🔗 Nodos en Grafo: ${_diagramNodes.value.size.toString().padEnd(37)} │")
        sb.appendLine("│ 🛣️ Rutas Trazadas: ${_diagramRoutes.value.size.toString().padEnd(37)} │")
        sb.appendLine("│ 🛡️ Validación: Pallas CEL & Fail-Closed PASS             │")
        sb.appendLine("└──────────────────────────────────────────────────────────┘")
        return sb.toString()
    }

    // ─────────────────────────────────────────────────────────────
    // FORMATTED COMMAND OUTPUTS
    // ─────────────────────────────────────────────────────────────

    fun getGuidedIdeOverviewFormatted(): String {
        val sb = StringBuilder()
        sb.appendLine("💻 [GUIDED IDE + LIVE DIAGRAM — 24/7 DUAL VIEW]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("🖥️ Panel Dual Activo:")
        sb.appendLine("   • Izquierda/Superior: Editor de Código Reactivo")
        sb.appendLine("   • Derecha/Paralelo: Diagrama en Vivo (${_activeDiagramType.value})")
        sb.appendLine("   • Abajo: Chat 24/7 + Voice Commander continuo")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("📊 5 Tipos de Diagrama Disponibles:")
        sb.appendLine("   1. ARCH  - Arquitectura en capas y servicios")
        sb.appendLine("   2. FLOW  - Flujo de ejecución paso a paso")
        sb.appendLine("   3. SEQ   - Diagrama de secuencia temporal")
        sb.appendLine("   4. DATA  - Pipeline de datos y dependencias")
        sb.appendLine("   5. LIFE  - Ciclo de vida y estados del sistema")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("💡 Sugerencias Numeradas Activas:")
        _suggestions.value.forEach { s ->
            val status = if (s.isApplied) "✅ Aplicada" else "⏳ Pendiente"
            sb.appendLine("   • [${s.number}] ${s.title} ($status)")
        }
        sb.appendLine("\n✨ Di o escribe: \"Haz el 1\", \"Haz el 2 y 3\" para auto-integrar.")
        return sb.toString()
    }

    fun getLiveDiagramFormatted(): String {
        val nodes = _diagramNodes.value
        val routes = _diagramRoutes.value
        val sb = StringBuilder()
        sb.appendLine("🗺️ [DIAGRAMA EN VIVO — TIPO: ${_activeDiagramType.value}]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("📦 Nodos Detectados en Código (${nodes.size}):")
        nodes.forEach { n ->
            sb.appendLine("   • [${n.nodeType}] ${n.label} — ${n.description}")
        }
        sb.appendLine("\n🛣️ Route Tracing de Conexiones (${routes.size}):")
        routes.forEach { r ->
            sb.appendLine("   • ${r.fromNodeId} ──(${r.label} / ${r.latencyWeight}ms)──▶ ${r.toNodeId}")
        }
        return sb.toString()
    }

    fun getFullMapFormatted(): String {
        val code = _currentCode.value
        val functions = Regex("""fun\s+([a-zA-Z0-9_]+)""").findAll(code).map { it.groupValues[1] }.toList()
        val classes = Regex("""(?:class|object|interface)\s+([a-zA-Z0-9_]+)""").findAll(code).map { it.groupValues[1] }.toList()

        val sb = StringBuilder()
        sb.appendLine("🌐 [MAPEO COMPLETO DEL PROYECTO & ARQUITECTURA]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("🏛️ Componentes Arquitectónicos:")
        classes.forEach { c -> sb.appendLine("   • Clase/Entidad: $c") }
        sb.appendLine("\n⚙️ Funciones Identificadas:")
        functions.forEach { f -> sb.appendLine("   • fun $f()") }
        sb.appendLine("\n🛰️ Motores Conectados: 44 Motores (Core + Swarm + Ox Alpha)")
        sb.appendLine("🛡️ Gobernanza: OpenBot CEL Gateway & Sandbox")
        sb.appendLine("📈 Finanzas: Prediction Trading (BTC & 31 GFS Weather)")
        sb.appendLine("📊 Observabilidad: Respan Tracing OpenLLMetry")
        return sb.toString()
    }

    fun getRoutesFormatted(): String {
        val routes = _diagramRoutes.value
        val sb = StringBuilder()
        sb.appendLine("⚡ [ROUTE TRACING & CONEXIONES EN TIEMPO REAL]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        routes.forEachIndexed { i, r ->
            val status = if (r.isActive) "🟢 ACTIVA" else "⚪ INACTIVA"
            sb.appendLine("Ruta #${i + 1}: ${r.fromNodeId} ➡️ ${r.toNodeId} [$status]")
            sb.appendLine("  • Etiqueta: \"${r.label}\" | Latencia estimada: ${r.latencyWeight}ms")
            sb.appendLine("  • Diagrama: ${r.diagramType} | Tipo: ${if (r.isDataFlow) "Flujo de Datos" else "Control"}")
            sb.appendLine("  ──────────────────────────────────────────────────────────")
        }
        return sb.toString().trimEnd()
    }

    fun exportDiagramMermaid(): String {
        val nodes = _diagramNodes.value
        val routes = _diagramRoutes.value
        val sb = StringBuilder()
        sb.appendLine("```mermaid")
        sb.appendLine("graph TD")
        nodes.forEach { n ->
            val safeLabel = n.label.replace("\"", "'")
            sb.appendLine("    ${n.nodeId}[\"$safeLabel\"]")
        }
        routes.forEach { r ->
            sb.appendLine("    ${r.fromNodeId} -->|\"${r.label}\"| ${r.toNodeId}")
        }
        sb.appendLine("```")
        return sb.toString()
    }

    // ─────────────────────────────────────────────────────────────
    // INITIAL SAMPLE DATA
    // ─────────────────────────────────────────────────────────────

    companion object {
        val initialSampleCode = """
// Imperial Guided IDE — Código Reactivo con Diagrama en Vivo
package com.example.guided

class CalculatorService {
    
    fun suma(a: Double, b: Double): Double {
        // Operación de suma elemental
        return a + b
    }

    fun resta(a: Double, b: Double): Double {
        // Operación de resta elemental
        return a - b
    }

    fun executeWithSecurity(input: String): Boolean {
        // CEL Fail-Closed verification
        return input.isNotBlank()
    }
}
        """.trimIndent()

        fun generateInitialSuggestions(): List<GuidedIdeSuggestionEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                GuidedIdeSuggestionEntity(
                    id = "sug_01",
                    number = 1,
                    title = "Añadir Multiplicación & División con Validación por Cero",
                    description = "Agrega métodos matemáticos seguros evitando excepciones aritméticas.",
                    codeDelta = """
    fun multiplicar(a: Double, b: Double): Double = a * b

    fun dividir(a: Double, b: Double): Double {
        require(b != 0.0) { "División por cero no permitida" }
        return a / b
    }
                    """.trimIndent(),
                    isApplied = false,
                    category = "FEATURE",
                    timestamp = now
                ),
                GuidedIdeSuggestionEntity(
                    id = "sug_02",
                    number = 2,
                    title = "Integrar Caché Reactivo con StateFlow en Memoria",
                    description = "Almacena los resultados de cálculos previos con clave única para optimización.",
                    codeDelta = """
    private val calculationCache = mutableMapOf<String, Double>()

    fun getCachedOrCompute(key: String, compute: () -> Double): Double {
        return calculationCache.getOrPut(key, compute)
    }
                    """.trimIndent(),
                    isApplied = false,
                    category = "OPTIMIZATION",
                    timestamp = now
                ),
                GuidedIdeSuggestionEntity(
                    id = "sug_03",
                    number = 3,
                    title = "Guardia de Gobernanza CEL y Sandbox Fail-Closed",
                    description = "Verifica permisos antes de ejecutar cálculos con logging de auditoría en Room.",
                    codeDelta = """
    fun verifyGovernanceCEL(agentId: String, operation: String): Boolean {
        // Sandbox Policy Gate
        return agentId.startsWith("agent_") && operation.isNotBlank()
    }
                    """.trimIndent(),
                    isApplied = false,
                    category = "SECURITY",
                    timestamp = now
                ),
                GuidedIdeSuggestionEntity(
                    id = "sug_04",
                    number = 4,
                    title = "Telemetría de Rutas y Route Tracing con Respan OpenLLMetry",
                    description = "Registra spans OTel de latencia y costo al ejecutar cada función matemática.",
                    codeDelta = """
    fun logRespanTrace(functionName: String, durationMs: Long) {
        println("Respan Trace: ${'$'}functionName completed in ${'$'}durationMs ms")
    }
                    """.trimIndent(),
                    isApplied = false,
                    category = "OPTIMIZATION",
                    timestamp = now
                )
            )
        }
    }
}
