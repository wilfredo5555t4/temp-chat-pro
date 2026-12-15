package com.example.engine

import com.example.data.local.ChatLlmAlwaysOnAgentEntity
import com.example.data.local.ChatLlmAppEntity
import com.example.data.local.ChatLlmDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * 🚀 CHATLLM CONCEPTO ENGINE
 * Ruteo inteligente de modelos, Vibe Coding de aplicaciones y Agentes Always-On.
 */
class ChatLlmEngine(
    private val chatLlmDao: ChatLlmDao? = null
) {
    private val _apps = MutableStateFlow<List<ChatLlmAppEntity>>(
        listOf(
            ChatLlmAppEntity(
                appId = "APP-01",
                appName = "Fintech Realtime Trading Terminal",
                vibePrompt = "Terminal de trading con WebSocket streaming, libro de órdenes de baja latencia y gráficos M3.",
                targetStack = "Compose Multiplatform + Rust",
                routeChain = "Grok 3 Reasoning ➔ DeepSeek R1 ➔ Gemini 3.5 Flash",
                generatedCodeSnippet = "@Composable\nfun TradingTerminalApp() { /* 100% Native */ }",
                status = "ALWAYS_ON",
                activeAgentsCount = 4
            ),
            ChatLlmAppEntity(
                appId = "APP-02",
                appName = "Autonomous Homelab Ops Center",
                vibePrompt = "Centro de control de microservicios Proxmox con telemetría de energía y red.",
                targetStack = "FastAPI + Next.js 15",
                routeChain = "Claude 3.5 Sonnet ➔ Gemini 3.7 Flash",
                generatedCodeSnippet = "class HomelabOpsService: async def monitor(self): pass",
                status = "DEPLOYED_SANDBOX",
                activeAgentsCount = 2
            )
        )
    )
    val apps: StateFlow<List<ChatLlmAppEntity>> = _apps.asStateFlow()

    private val _alwaysOnAgents = MutableStateFlow<List<ChatLlmAlwaysOnAgentEntity>>(
        listOf(
            ChatLlmAlwaysOnAgentEntity(
                agentId = "AGENT-A01",
                name = "Sentry Bug Hunter",
                triggerRule = "Escuchar logs de error > 0 y generar PRs correctivos",
                assignedModel = "DeepSeek R1 + UTIM",
                state = "MONITORING"
            ),
            ChatLlmAlwaysOnAgentEntity(
                agentId = "AGENT-A02",
                name = "Continuous Architect Sentinel",
                triggerRule = "Auditar derivas de arquitectura contra el contrato C4",
                assignedModel = "THE ARCHITECT v2.5",
                state = "ACTIVE"
            )
        )
    )
    val alwaysOnAgents: StateFlow<List<ChatLlmAlwaysOnAgentEntity>> = _alwaysOnAgents.asStateFlow()

    suspend fun buildVibeApp(
        appName: String,
        vibePrompt: String,
        targetStack: String = "Compose Multiplatform"
    ): ChatLlmAppEntity {
        val routeChain = "Gemini 3.5 Flash ➔ DeepSeek R1 ➔ Grok 3 Reasoning"
        val cleanName = appName.filter { it.isLetterOrDigit() }.ifBlank { "VibeApp" }.capitalize()
        val codeSnippet = """
        // Vibe Coding Application: $appName
        // Target Stack: $targetStack
        
        @Composable
        fun ${cleanName}Screen() {
            var activeState by remember { mutableStateOf("LIVE") }
            
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "$appName", style = MaterialTheme.typography.headlineMedium)
                Text(text = "$vibePrompt", style = MaterialTheme.typography.bodyMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("Estado de Ejecución: ${'$'}activeState", modifier = Modifier.padding(16.dp))
                }
            }
        }
        """.trimIndent()

        val app = ChatLlmAppEntity(
            appId = "APP-${UUID.randomUUID().toString().take(6).uppercase()}",
            appName = appName,
            vibePrompt = vibePrompt,
            targetStack = targetStack,
            routeChain = routeChain,
            generatedCodeSnippet = codeSnippet,
            status = "GENERATED",
            activeAgentsCount = 2,
            createdAt = System.currentTimeMillis()
        )
        _apps.value = listOf(app) + _apps.value
        chatLlmDao?.insertApp(app)
        return app
    }

    suspend fun createAlwaysOnAgent(name: String, triggerRule: String, model: String): ChatLlmAlwaysOnAgentEntity {
        val agent = ChatLlmAlwaysOnAgentEntity(
            agentId = "AGENT-${UUID.randomUUID().toString().take(6).uppercase()}",
            name = name,
            triggerRule = triggerRule,
            assignedModel = model,
            state = "MONITORING",
            lastHeartbeat = System.currentTimeMillis()
        )
        _alwaysOnAgents.value = listOf(agent) + _alwaysOnAgents.value
        chatLlmDao?.insertAgent(agent)
        return agent
    }

    fun computeSmartRoute(taskDescription: String): String {
        return when {
            taskDescription.contains("math", ignoreCase = true) || taskDescription.contains("razon", ignoreCase = true) || taskDescription.contains("algoritmo", ignoreCase = true) ->
                "Grok 3 Reasoning (xAI) + DeepSeek R1"
            taskDescription.contains("ui", ignoreCase = true) || taskDescription.contains("compose", ignoreCase = true) || taskDescription.contains("vibe", ignoreCase = true) ->
                "Gemini 3.7 Flash + Claude 3.5 Sonnet Router"
            taskDescription.contains("speed", ignoreCase = true) || taskDescription.contains("ocr", ignoreCase = true) || taskDescription.contains("qr", ignoreCase = true) ->
                "ROCm Local Kernel + Grok Mini High-Throughput"
            else ->
                "Hybrid Ensemble (Gemini + Grok 3 + Local ROCm)"
        }
    }
}
