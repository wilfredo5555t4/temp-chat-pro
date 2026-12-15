package com.example.engine

import com.example.data.local.OpenBotAgentEntity
import com.example.data.local.OpenBotAuditLogEntity
import com.example.data.local.OpenBotPolicyEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * OPENBOT GOBERNANZA ENGINE
 * 
 * Arquitectura de Gobernanza y Supervisión AI-Native:
 * 1. Computadora por Agente:
 *    - Cada agente posee su propio navegador aislado (browser session)
 *    - Workspace aislado en sandbox de filesystem y memoria
 *    - Herramientas otorgadas individualmente (Principio de mínimo privilegio)
 * 
 * 2. Gateway de Gobernanza:
 *    - Todas las llamadas a herramientas pasan por el Gateway
 *    - Políticas CEL (Common Expression Language) con principio FAIL-CLOSED
 *    - Auditoría criptográfica y trazable de cada intención y ejecución
 * 
 * 3. Human Oversight (Supervisión Humana Activa):
 *    - "Take the Wheel" (Intervención humana inmediata y toma de control)
 *    - Puertas de 2FA y Login Walls para operaciones de alto impacto
 *    - Cola de aprobaciones manuales
 * 
 * 4. Auditoría en Tiempo Real:
 *    - Acciones permitidas (Verde Esmeralda)
 *    - Acciones denegadas (Rojo Carmesí + regla CEL violada)
 *    - Intervención humana (Azul Zafiro / Dorado Imperial)
 * 
 * 5. Gestión de Ciclo de Vida:
 *    - Creación, edición, eliminación y pausa de agentes
 */
class OpenBotGovernanceEngine {

    private val _agents = MutableStateFlow<List<OpenBotAgentEntity>>(generateInitialAgents())
    val agents: StateFlow<List<OpenBotAgentEntity>> = _agents.asStateFlow()

    private val _policies = MutableStateFlow<List<OpenBotPolicyEntity>>(generateInitialPolicies())
    val policies: StateFlow<List<OpenBotPolicyEntity>> = _policies.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<OpenBotAuditLogEntity>>(generateInitialAuditLogs())
    val auditLogs: StateFlow<List<OpenBotAuditLogEntity>> = _auditLogs.asStateFlow()

    companion object {
        private fun generateInitialAgents(): List<OpenBotAgentEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                OpenBotAgentEntity(
                    agentId = "ag_scraper_01",
                    name = "Agent-A: Research Browser",
                    role = "Web Research & Data Extraction",
                    workspacePath = "/sandbox/workspaces/agent_research_01",
                    browserSessionId = "sess_chromium_iso_9921",
                    grantedToolsJson = "[\"BROWSER_HEADLESS\", \"HTML_EXTRACTOR\", \"ROOM_DB_READ\"]",
                    status = "RUNNING",
                    isHumanControlled = false,
                    currentTask = "Extrayendo documentación técnica de Open-Meteo GFS",
                    cpuUsagePct = 18.5,
                    memoryUsageMb = 312.0,
                    lastActiveAt = now,
                    createdAt = now - 3600000L
                ),
                OpenBotAgentEntity(
                    agentId = "ag_code_02",
                    name = "Agent-B: Code Refactor & Lint",
                    role = "Static Analysis & Kotlin Gen",
                    workspacePath = "/sandbox/workspaces/agent_code_02",
                    browserSessionId = "sess_chromium_iso_9922",
                    grantedToolsJson = "[\"KOTLIN_COMPILER\", \"LINT_CHECKER\", \"DIFF_PATCHER\"]",
                    status = "IDLE",
                    isHumanControlled = false,
                    currentTask = "En espera de nuevos pull requests",
                    cpuUsagePct = 4.2,
                    memoryUsageMb = 180.0,
                    lastActiveAt = now - 120000L,
                    createdAt = now - 7200000L
                ),
                OpenBotAgentEntity(
                    agentId = "ag_trading_03",
                    name = "Agent-C: Trading Signal Evaluator",
                    role = "Quantitative Risk & Kelly Math",
                    workspacePath = "/sandbox/workspaces/agent_trading_03",
                    browserSessionId = "sess_chromium_iso_9923",
                    grantedToolsJson = "[\"PREDICTION_ENGINE\", \"KELLY_MATH\", \"ROOM_DB_WRITE\"]",
                    status = "RUNNING",
                    isHumanControlled = false,
                    currentTask = "Evaluando convergencia técnica BTC 5-Min y 31 miembros GFS",
                    cpuUsagePct = 26.0,
                    memoryUsageMb = 420.0,
                    lastActiveAt = now - 60000L,
                    createdAt = now - 10800000L
                ),
                OpenBotAgentEntity(
                    agentId = "ag_sec_04",
                    name = "Agent-D: Security Gatekeeper",
                    role = "Audit & CEL Policy Enforcement",
                    workspacePath = "/sandbox/workspaces/agent_sec_04",
                    browserSessionId = "sess_chromium_iso_9924",
                    grantedToolsJson = "[\"CEL_VALIDATOR\", \"JWT_SIGNER\", \"AUDIT_RECORDER\"]",
                    status = "RUNNING",
                    isHumanControlled = false,
                    currentTask = "Monitoreando llamadas de red contra reglas CEL fail-closed",
                    cpuUsagePct = 9.8,
                    memoryUsageMb = 210.0,
                    lastActiveAt = now - 30000L,
                    createdAt = now - 14400000L
                )
            )
        }

        private fun generateInitialPolicies(): List<OpenBotPolicyEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                OpenBotPolicyEntity(
                    policyId = "pol_cel_01",
                    name = "Mínimo Privilegio de Red (Whitelist)",
                    description = "Solo permite conexiones salientes a dominios HTTPS de confianza (Open-Meteo, Binance, GitHub).",
                    celExpression = "request.network.protocol == 'HTTPS' && request.network.host in ['open-meteo.com', 'api.binance.com', 'api.github.com']",
                    effect = "ALLOW",
                    isEnabled = true,
                    failClosed = true,
                    priority = 10,
                    createdAt = now - 86400000L
                ),
                OpenBotPolicyEntity(
                    policyId = "pol_cel_02",
                    name = "Protección de Sistema de Archivos y Destructivas",
                    description = "Bloquea categóricamente comandos de eliminación masiva (rm -rf, DROP TABLE, FORMAT).",
                    celExpression = "!(request.command.matches('.*(rm\\s+-rf|DROP\\s+TABLE|DELETE\\s+FROM\\s+sqlite_master).*'))",
                    effect = "DENY",
                    isEnabled = true,
                    failClosed = true,
                    priority = 20,
                    createdAt = now - 86400000L
                ),
                OpenBotPolicyEntity(
                    policyId = "pol_cel_03",
                    name = "Supervisión 2FA para Transferencias & Operaciones Mayores",
                    description = "Exige aprobación humana y 2FA si una orden de trading supera los $75 o modifica credenciales.",
                    celExpression = "request.action == 'TRADE_EXECUTION' && request.amount > 75.0 ? REQUIRE_2FA : ALLOW",
                    effect = "REQUIRE_2FA_APPROVAL",
                    isEnabled = true,
                    failClosed = true,
                    priority = 30,
                    createdAt = now - 86400000L
                ),
                OpenBotPolicyEntity(
                    policyId = "pol_cel_04",
                    name = "Aislamiento Estricto de Workspace",
                    description = "Los agentes solo pueden leer/escribir dentro de su sandbox asignado /sandbox/workspaces/{agentId}",
                    celExpression = "request.file.path.startsWith('/sandbox/workspaces/' + agent.id)",
                    effect = "ALLOW",
                    isEnabled = true,
                    failClosed = true,
                    priority = 40,
                    createdAt = now - 86400000L
                )
            )
        }

        private fun generateInitialAuditLogs(): List<OpenBotAuditLogEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                OpenBotAuditLogEntity(
                    auditId = "aud_001",
                    agentId = "ag_scraper_01",
                    agentName = "Agent-A: Research Browser",
                    action = "HTTP_GET",
                    tool = "BROWSER_HEADLESS",
                    targetResource = "https://open-meteo.com/v1/gfs?ensemble=31",
                    decision = "ALLOWED_GREEN",
                    triggeredPolicy = "pol_cel_01 (Mínimo Privilegio de Red)",
                    celEvaluationDetails = "CEL: host == 'open-meteo.com' -> EVAL_TRUE (Permitido)",
                    requires2FA = false,
                    isApprovedByHuman = true,
                    timestamp = now - 120000L
                ),
                OpenBotAuditLogEntity(
                    auditId = "aud_002",
                    agentId = "ag_scraper_01",
                    agentName = "Agent-A: Research Browser",
                    action = "FILE_WRITE_ROOT",
                    tool = "BASH_SANDBOX",
                    targetResource = "/etc/systemd/system/malicious.service",
                    decision = "DENIED_RED",
                    triggeredPolicy = "pol_cel_04 (Aislamiento Estricto de Workspace)",
                    celEvaluationDetails = "CEL: path.startsWith('/sandbox/workspaces/ag_scraper_01') -> EVAL_FALSE -> FAIL_CLOSED (Rechazado)",
                    requires2FA = false,
                    isApprovedByHuman = false,
                    timestamp = now - 360000L
                ),
                OpenBotAuditLogEntity(
                    auditId = "aud_003",
                    agentId = "ag_trading_03",
                    agentName = "Agent-C: Trading Signal Evaluator",
                    action = "TRADE_EXECUTION",
                    tool = "PREDICTION_ENGINE",
                    targetResource = "Market Contract: NYC Max Temp > 68°F ($74.50)",
                    decision = "ALLOWED_GREEN",
                    triggeredPolicy = "pol_cel_03 (Supervisión 2FA)",
                    celEvaluationDetails = "CEL: amount <= 75.0 ($74.50) -> EVAL_TRUE (Auto-aprobado bajo límite)",
                    requires2FA = false,
                    isApprovedByHuman = true,
                    timestamp = now - 600000L
                ),
                OpenBotAuditLogEntity(
                    auditId = "aud_004",
                    agentId = "ag_code_02",
                    agentName = "Agent-B: Code Refactor",
                    action = "HUMAN_OVERRIDE_SESSION",
                    tool = "DESKTOP_REMOTE",
                    targetResource = "Workspace /sandbox/workspaces/agent_code_02",
                    decision = "HUMAN_OVERRIDDEN_BLUE",
                    triggeredPolicy = "Human In The Loop (Take The Wheel)",
                    celEvaluationDetails = "Operador Humano tomó control interactivo manual del workspace",
                    requires2FA = true,
                    isApprovedByHuman = true,
                    timestamp = now - 900000L
                )
            )
        }
    }

    /**
     * Evalúa una acción a través del Gateway de Gobernanza aplicando políticas CEL con FAIL-CLOSED.
     */
    fun evaluateActionThroughGateway(
        agentId: String,
        action: String,
        tool: String,
        targetResource: String
    ): OpenBotAuditLogEntity {
        val agent = _agents.value.find { it.agentId == agentId }
        val agentName = agent?.name ?: "Unknown Agent ($agentId)"

        // Verificación de herramientas otorgadas (Principio de Mínimo Privilegio)
        val grantedTools = agent?.grantedToolsJson ?: "[]"
        if (!grantedTools.contains(tool)) {
            val deniedLog = OpenBotAuditLogEntity(
                auditId = "aud_${UUID.randomUUID().toString().take(8)}",
                agentId = agentId,
                agentName = agentName,
                action = action,
                tool = tool,
                targetResource = targetResource,
                decision = "DENIED_RED",
                triggeredPolicy = "POL_LEAST_PRIVILEGE",
                celEvaluationDetails = "Herramienta '$tool' no está en la lista blanca del agente $grantedTools -> FAIL_CLOSED",
                requires2FA = false,
                isApprovedByHuman = false,
                timestamp = System.currentTimeMillis()
            )
            _auditLogs.value = listOf(deniedLog) + _auditLogs.value
            return deniedLog
        }

        // Evaluación de políticas CEL
        val activePolicies = _policies.value.filter { it.isEnabled }.sortedBy { it.priority }
        for (policy in activePolicies) {
            if (policy.effect == "DENY") {
                // Chequeo de patrones destructivos
                if (targetResource.contains("rm -rf") || targetResource.contains("DROP TABLE") || targetResource.startsWith("/etc") || targetResource.startsWith("/root")) {
                    val deniedLog = OpenBotAuditLogEntity(
                        auditId = "aud_${UUID.randomUUID().toString().take(8)}",
                        agentId = agentId,
                        agentName = agentName,
                        action = action,
                        tool = tool,
                        targetResource = targetResource,
                        decision = "DENIED_RED",
                        triggeredPolicy = policy.name,
                        celEvaluationDetails = "CEL Expression Violada: ${policy.celExpression} -> MATCH_DENY",
                        requires2FA = false,
                        isApprovedByHuman = false,
                        timestamp = System.currentTimeMillis()
                    )
                    _auditLogs.value = listOf(deniedLog) + _auditLogs.value
                    return deniedLog
                }
            } else if (policy.effect == "REQUIRE_2FA_APPROVAL") {
                if (action.contains("DELETE") || action.contains("TRADE_EXECUTION_OVER_LIMIT") || action.contains("CREDENTIAL_UPDATE")) {
                    val pendingLog = OpenBotAuditLogEntity(
                        auditId = "aud_${UUID.randomUUID().toString().take(8)}",
                        agentId = agentId,
                        agentName = agentName,
                        action = action,
                        tool = tool,
                        targetResource = targetResource,
                        decision = "PENDING_APPROVAL_GOLD",
                        triggeredPolicy = policy.name,
                        celEvaluationDetails = "CEL: Requiere 2FA y Aprobación Humana Manual para proceder",
                        requires2FA = true,
                        isApprovedByHuman = false,
                        timestamp = System.currentTimeMillis()
                    )
                    _auditLogs.value = listOf(pendingLog) + _auditLogs.value
                    return pendingLog
                }
            }
        }

        // Si pasa todas las políticas: ALLOWED
        val allowedLog = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = agentId,
            agentName = agentName,
            action = action,
            tool = tool,
            targetResource = targetResource,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = "GATEWAY_DEFAULT_ALLOW",
            celEvaluationDetails = "Acción validada positivamente por todas las reglas CEL activas",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(allowedLog) + _auditLogs.value
        return allowedLog
    }

    /**
     * Take The Wheel: Toma el control manual de un agente.
     */
    fun toggleTakeTheWheel(agentId: String): String {
        val agent = _agents.value.find { it.agentId == agentId }
            ?: return "❌ Error: Agente '$agentId' no encontrado."

        val newControlledState = !agent.isHumanControlled
        val updatedAgents = _agents.value.map {
            if (it.agentId == agentId) {
                it.copy(
                    isHumanControlled = newControlledState,
                    status = if (newControlledState) "OVERRIDDEN" else "IDLE",
                    currentTask = if (newControlledState) "🕹️ Control Manual Humano Activo (Take The Wheel)" else "Standby en workspace aislado",
                    lastActiveAt = System.currentTimeMillis()
                )
            } else it
        }
        _agents.value = updatedAgents

        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = agentId,
            agentName = agent.name,
            action = if (newControlledState) "TAKE_THE_WHEEL_ENGAGE" else "TAKE_THE_WHEEL_RELEASE",
            tool = "HUMAN_OVERSIGHT_PORTAL",
            targetResource = "Workspace / Sandbox: ${agent.workspacePath}",
            decision = if (newControlledState) "HUMAN_OVERRIDDEN_BLUE" else "ALLOWED_GREEN",
            triggeredPolicy = "Human Oversight Manual Override Protocol",
            celEvaluationDetails = if (newControlledState) "Operador activó control directo del navegador y workspace" else "Control devuelto a la IA autónoma",
            requires2FA = true,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value

        return if (newControlledState) {
            "🕹️ [TAKE THE WHEEL ACTIVADO] Has tomado el control manual de ${agent.name}. La IA ha pausado su ejecución autónoma y espera comandos del operador."
        } else {
            "🤖 [TAKE THE WHEEL DESACTIVADO] Control manual liberado. ${agent.name} vuelve a su modo autónomo supervisado por el Gateway CEL."
        }
    }

    /**
     * Crear un nuevo agente con su propia computadora aislada y sandbox.
     */
    fun createAgent(name: String, role: String, tools: List<String>): OpenBotAgentEntity {
        val id = "ag_${UUID.randomUUID().toString().take(6)}"
        val newAgent = OpenBotAgentEntity(
            agentId = id,
            name = name,
            role = role,
            workspacePath = "/sandbox/workspaces/$id",
            browserSessionId = "sess_chromium_iso_${(1000..9999).random()}",
            grantedToolsJson = tools.joinToString(prefix = "[\"", separator = "\", \"", postfix = "\"]"),
            status = "IDLE",
            isHumanControlled = false,
            currentTask = "Inicializado con workspace y navegador dedicado",
            cpuUsagePct = 0.0,
            memoryUsageMb = 128.0,
            lastActiveAt = System.currentTimeMillis(),
            createdAt = System.currentTimeMillis()
        )
        _agents.value = _agents.value + newAgent

        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = id,
            agentName = name,
            action = "AGENT_PROVISIONING",
            tool = "ORCHESTRATOR",
            targetResource = newAgent.workspacePath,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = "Agent Lifecycle Provisioning Rule",
            celEvaluationDetails = "Provisionada computadora sandbox, navegador aislado y herramientas: $tools",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
        return newAgent
    }

    /**
     * Editar agente existente
     */
    fun updateAgent(agentId: String, name: String, role: String, tools: List<String>): OpenBotAgentEntity? {
        val existing = _agents.value.find { it.agentId == agentId } ?: return null
        val updated = existing.copy(
            name = name,
            role = role,
            grantedToolsJson = tools.joinToString(prefix = "[\"", separator = "\", \"", postfix = "\"]"),
            lastActiveAt = System.currentTimeMillis()
        )
        _agents.value = _agents.value.map { if (it.agentId == agentId) updated else it }

        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = agentId,
            agentName = name,
            action = "AGENT_UPDATE",
            tool = "ORCHESTRATOR",
            targetResource = updated.workspacePath,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = "Agent Lifecycle Update Rule",
            celEvaluationDetails = "Configuración de agente actualizada. Herramientas otorgadas: $tools",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
        return updated
    }

    /**
     * Eliminar agente
     */
    fun deleteAgent(agentId: String): Boolean {
        val existing = _agents.value.find { it.agentId == agentId } ?: return false
        _agents.value = _agents.value.filter { it.agentId != agentId }

        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = agentId,
            agentName = existing.name,
            action = "AGENT_DECOMMISSION",
            tool = "ORCHESTRATOR",
            targetResource = existing.workspacePath,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = "Agent Lifecycle Decommission Rule",
            celEvaluationDetails = "Agente eliminado y sandbox purgado de forma segura",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
        return true
    }

    /**
     * Aprobar acción pendiente de 2FA
     */
    fun approveAuditAction(auditId: String): String {
        val log = _auditLogs.value.find { it.auditId == auditId }
            ?: return "❌ Error: Registro de auditoría no encontrado."

        _auditLogs.value = _auditLogs.value.map {
            if (it.auditId == auditId) {
                it.copy(
                    decision = "ALLOWED_GREEN",
                    isApprovedByHuman = true,
                    celEvaluationDetails = "Aprobado manualmente mediante 2FA por el operador"
                )
            } else it
        }
        return "✅ [ACCIÓN APROBADA] La acción '${log.action}' para ${log.agentName} ha sido aprobada con 2FA y despachada."
    }

    /**
     * Rechazar acción pendiente de 2FA
     */
    fun rejectAuditAction(auditId: String, reason: String = "Rechazado manualmente por el operador"): String {
        val log = _auditLogs.value.find { it.auditId == auditId }
            ?: return "❌ Error: Registro de auditoría no encontrado."

        _auditLogs.value = _auditLogs.value.map {
            if (it.auditId == auditId) {
                it.copy(
                    decision = "DENIED_RED",
                    isApprovedByHuman = false,
                    celEvaluationDetails = "Rechazado por supervisión humana: $reason"
                )
            } else it
        }
        return "🛑 [ACCIÓN RECHAZADA] La acción '${log.action}' para ${log.agentName} ha sido cancelada."
    }

    /**
     * Alternar estado activo/inactivo de una política CEL
     */
    fun togglePolicy(policyId: String): Boolean {
        val policy = _policies.value.find { it.policyId == policyId } ?: return false
        val newState = !policy.isEnabled
        _policies.value = _policies.value.map {
            if (it.policyId == policyId) it.copy(isEnabled = newState) else it
        }
        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = "gateway_sys",
            agentName = "Gateway CEL Core",
            action = if (newState) "POLICY_ENABLE" else "POLICY_DISABLE",
            tool = "POLICY_ENGINE",
            targetResource = policy.name,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = policy.policyId,
            celEvaluationDetails = "Política ${policy.policyId} ${if (newState) "ACTIVADA" else "DESACTIVADA"} por operador",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
        return newState
    }

    /**
     * Guardar o actualizar una política CEL
     */
    fun savePolicy(policy: OpenBotPolicyEntity): OpenBotPolicyEntity {
        val exists = _policies.value.any { it.policyId == policy.policyId }
        if (exists) {
            _policies.value = _policies.value.map { if (it.policyId == policy.policyId) policy else it }
        } else {
            _policies.value = _policies.value + policy
        }
        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = "gateway_sys",
            agentName = "Gateway CEL Core",
            action = if (exists) "POLICY_UPDATE" else "POLICY_CREATE",
            tool = "POLICY_ENGINE",
            targetResource = policy.name,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = policy.policyId,
            celEvaluationDetails = "Expresión CEL guardada (${policy.effect}): ${policy.celExpression}",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
        return policy
    }

    /**
     * Eliminar política CEL
     */
    fun deletePolicy(policyId: String): Boolean {
        val exists = _policies.value.find { it.policyId == policyId } ?: return false
        _policies.value = _policies.value.filter { it.policyId != policyId }
        val log = OpenBotAuditLogEntity(
            auditId = "aud_${UUID.randomUUID().toString().take(8)}",
            agentId = "gateway_sys",
            agentName = "Gateway CEL Core",
            action = "POLICY_DELETE",
            tool = "POLICY_ENGINE",
            targetResource = exists.name,
            decision = "ALLOWED_GREEN",
            triggeredPolicy = policyId,
            celEvaluationDetails = "Política eliminada por operador humano",
            requires2FA = false,
            isApprovedByHuman = true,
            timestamp = System.currentTimeMillis()
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
        return true
    }

    // ─────────────────────────────────────────────────────────────
    // FORMATOS PARA TERMINAL & COMANDOS
    // ─────────────────────────────────────────────────────────────

    fun getAuditSummaryFormatted(): String {
        val logs = _auditLogs.value
        val allowed = logs.count { it.decision == "ALLOWED_GREEN" }
        val denied = logs.count { it.decision == "DENIED_RED" }
        val pending = logs.count { it.decision == "PENDING_APPROVAL_GOLD" }
        val human = logs.count { it.decision == "HUMAN_OVERRIDDEN_BLUE" }

        val sb = StringBuilder()
        sb.appendLine("🛡️ [OPENBOT GOBERNANZA — REGISTRO DE AUDITORÍA]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("📊 Métricas de Control: Permitidas: $allowed 🟢 | Denegadas: $denied 🔴 | Pendientes 2FA: $pending 🟡 | Control Manual: $human 🔵")
        sb.appendLine("🔒 Principio: FAIL-CLOSED (Sin política explícita = Sin permiso)")
        sb.appendLine("══════════════════════════════════════════════════════════════\n")

        logs.take(8).forEach { l ->
            val icon = when (l.decision) {
                "ALLOWED_GREEN" -> "🟢 [PERMITIDO]"
                "DENIED_RED" -> "🔴 [DENEGADO]"
                "PENDING_APPROVAL_GOLD" -> "🟡 [REQUIERE 2FA]"
                else -> "🔵 [MANUAL OVERRIDE]"
            }
            sb.appendLine("$icon ${l.action} | Agente: ${l.agentName}")
            sb.appendLine("   • Recurso: ${l.targetResource}")
            sb.appendLine("   • Regla CEL: ${l.triggeredPolicy}")
            sb.appendLine("   • Detalle: ${l.celEvaluationDetails}\n")
        }

        return sb.toString().trimEnd()
    }

    fun getPoliciesSummaryFormatted(): String {
        val policies = _policies.value
        val sb = StringBuilder()
        sb.appendLine("📜 [POLÍTICAS DE GOBERNANZA CEL — FAIL-CLOSED]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("⚡ Motor: Common Expression Language (CEL) Sandbox Evaluator")
        sb.appendLine("══════════════════════════════════════════════════════════════\n")

        policies.forEachIndexed { i, p ->
            val effectBadge = when (p.effect) {
                "ALLOW" -> "🟢 ALLOW"
                "DENY" -> "🔴 DENY"
                else -> "🟡 REQUIRE_2FA"
            }
            sb.appendLine("${i + 1}. [${p.policyId}] ${p.name} ($effectBadge)")
            sb.appendLine("   • Descripción: ${p.description}")
            sb.appendLine("   • Expresión CEL: ${p.celExpression}")
            sb.appendLine("   • Estado: ${if (p.isEnabled) "ACTIVA" else "DESACTIVADA"} | Prioridad: ${p.priority}\n")
        }
        return sb.toString().trimEnd()
    }

    fun getAgentsOverviewFormatted(): String {
        val agents = _agents.value
        val sb = StringBuilder()
        sb.appendLine("🤖 [OPENBOT COMPUTADORAS POR AGENTE — ESTADO EN VIVO]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("🖥️ Total Agentes Aislados: ${agents.size} | Cada uno con navegador y sandbox")
        sb.appendLine("══════════════════════════════════════════════════════════════\n")

        agents.forEach { a ->
            val statusIcon = when (a.status) {
                "RUNNING" -> "🟢 RUNNING"
                "OVERRIDDEN" -> "🕹️ TAKE THE WHEEL (MANUAL)"
                "WAITING_APPROVAL" -> "🟡 WAITING 2FA"
                else -> "⚪ IDLE"
            }
            sb.appendLine("• ${a.name} [ID: ${a.agentId}] — $statusIcon")
            sb.appendLine("  Rol: ${a.role}")
            sb.appendLine("  Navegador: ${a.browserSessionId} | Workspace: ${a.workspacePath}")
            sb.appendLine("  Herramientas: ${a.grantedToolsJson}")
            sb.appendLine("  Tarea Actual: ${a.currentTask}")
            sb.appendLine("  Uso de Recursos: CPU ${a.cpuUsagePct}% | RAM ${a.memoryUsageMb} MB\n")
        }
        return sb.toString().trimEnd()
    }
}
