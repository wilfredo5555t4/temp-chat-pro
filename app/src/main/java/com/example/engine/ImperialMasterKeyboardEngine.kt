package com.example.engine

import com.example.data.local.KeyboardIntentEventEntity
import com.example.data.local.KeyboardMacroDao
import com.example.data.local.KeyboardMacroEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * ⌨️ IMPERIAL MASTER KEYBOARD ENGINE & INTENTS CONTRACT
 * Teclado virtual de desarrollador, hub de macros y bus de eventos Chat ↔ Teclado.
 */
class ImperialMasterKeyboardEngine(
    private val macroDao: KeyboardMacroDao? = null
) {
    private val _macros = MutableStateFlow<List<KeyboardMacroEntity>>(
        listOf(
            KeyboardMacroEntity(
                macroId = "MACRO-01",
                name = "Arquitectura C4",
                triggerKey = "@c4",
                snippetCode = "/architect Modelo C4 con Contratos SLO y 14 Shapes",
                category = "PROMPT",
                targetCommand = "/architect",
                usageCount = 42
            ),
            KeyboardMacroEntity(
                macroId = "MACRO-02",
                name = "Bóveda Guardar",
                triggerKey = "@vault",
                snippetCode = "/vault Guardar especificación técnica con validación 100%",
                category = "PROMPT",
                targetCommand = "/vault",
                usageCount = 38
            ),
            KeyboardMacroEntity(
                macroId = "MACRO-03",
                name = "Grok 3 Reasoning",
                triggerKey = "@grok",
                snippetCode = "/grok-agent Razonamiento profundo multi-paso con tool-use",
                category = "PROMPT",
                targetCommand = "/grok-agent",
                usageCount = 57
            ),
            KeyboardMacroEntity(
                macroId = "MACRO-04",
                name = "Vibe App Builder",
                triggerKey = "@vibe",
                snippetCode = "/crear-app Dashboard IoT en tiempo real con Compose",
                category = "PROMPT",
                targetCommand = "/crear-app",
                usageCount = 29
            ),
            KeyboardMacroEntity(
                macroId = "MACRO-05",
                name = "StateFlow Boilerplate",
                triggerKey = "@stateflow",
                snippetCode = "private val _uiState = MutableStateFlow(UiState())\nval uiState: StateFlow<UiState> = _uiState.asStateFlow()",
                category = "KOTLIN",
                targetCommand = "",
                usageCount = 18
            ),
            KeyboardMacroEntity(
                macroId = "MACRO-06",
                name = "Fast OCR Scanner",
                triggerKey = "@ocr",
                snippetCode = "/ocr Extracción de texto ultra-velocidad en paralelo",
                category = "PROMPT",
                targetCommand = "/ocr",
                usageCount = 23
            ),
            KeyboardMacroEntity(
                macroId = "MACRO-07",
                name = "Search OS Ingest",
                triggerKey = "@ingerir",
                snippetCode = "/ingerir https://docs.imperial.ai/spec-v9",
                category = "PROMPT",
                targetCommand = "/ingerir",
                usageCount = 15
            )
        )
    )
    val macros: StateFlow<List<KeyboardMacroEntity>> = _macros.asStateFlow()

    private val _recentIntents = MutableStateFlow<List<KeyboardIntentEventEntity>>(emptyList())
    val recentIntents: StateFlow<List<KeyboardIntentEventEntity>> = _recentIntents.asStateFlow()

    // Shared flow to emit intents directly to Chat Input
    private val _chatInputEvents = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val chatInputEvents = _chatInputEvents.asSharedFlow()

    suspend fun triggerMacro(macroId: String): String {
        val macro = _macros.value.find { it.macroId == macroId }
        val updated = macro?.let { m ->
            m.copy(usageCount = m.usageCount + 1).also { up ->
                _macros.value = _macros.value.map { if (it.macroId == macroId) up else it }
                macroDao?.updateMacro(up)
            }
        }
        val event = KeyboardIntentEventEntity(
            eventId = "INTENT-${UUID.randomUUID().toString().take(8)}",
            timestamp = System.currentTimeMillis(),
            intentType = "MACRO_TRIGGER",
            sourceModule = "IMPERIAL_MASTER_KEYBOARD",
            payloadJson = """{"macroId":"$macroId","name":"${macro?.name ?: ""}"}""",
            isExecuted = true
        )
        _recentIntents.value = listOf(event) + _recentIntents.value.take(20)
        macroDao?.logIntent(event)
        
        if (macro != null && macro.snippetCode.isNotBlank()) {
            sendSnippetToChat(macro.snippetCode)
        }
        return "⚡ Macro '${macro?.name ?: macroId}' activado y enviado al chat."
    }

    suspend fun sendSnippetToChat(snippet: String) {
        _chatInputEvents.emit(snippet)
        val event = KeyboardIntentEventEntity(
            eventId = "INTENT-CHAT-${UUID.randomUUID().toString().take(8)}",
            timestamp = System.currentTimeMillis(),
            intentType = "SEND_TO_CHAT",
            sourceModule = "MASTER_KEYBOARD",
            payloadJson = """{"snippet":"${snippet.replace("\"", "\\\"").replace("\n", "\\n")}"}""",
            isExecuted = true
        )
        _recentIntents.value = listOf(event) + _recentIntents.value.take(20)
        macroDao?.logIntent(event)
    }

    suspend fun createCustomMacro(name: String, triggerKey: String, snippet: String, category: String): KeyboardMacroEntity {
        val macro = KeyboardMacroEntity(
            macroId = "MACRO-${UUID.randomUUID().toString().take(6).uppercase()}",
            name = name,
            triggerKey = if (triggerKey.startsWith("@")) triggerKey else "@$triggerKey",
            snippetCode = snippet,
            category = category.uppercase(),
            targetCommand = "",
            isSystemDefault = false,
            usageCount = 0
        )
        _macros.value = listOf(macro) + _macros.value
        macroDao?.insertMacro(macro)
        return macro
    }
}
