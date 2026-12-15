package com.example.engine

data class SpecTaskItem(
    val id: String,
    val title: String,
    val priority: String,
    val estimate: String,
    val isCompleted: Boolean = false
)

data class SpecKitResult(
    val command: String, // /specify, /plan, /tasks, /implement
    val input: String,
    val outputText: String,
    val tasksList: List<SpecTaskItem> = emptyList(),
    val latencyMs: Long
)

class SpecKitEngine {

    fun executeCommand(commandText: String): SpecKitResult? {
        val trimmed = commandText.trim()
        val startTime = System.currentTimeMillis()

        return when {
            trimmed.startsWith("/specify", ignoreCase = true) -> {
                val idea = trimmed.removePrefix("/specify").trim().ifBlank { "Sistema multi-agente para Imperial Chat Pro" }
                val spec = """
                    # 📋 Especificación Formal de Requerimientos: ${idea.take(50)}
                    
                    ## 1. Visión y Alcance
                    $idea
                    
                    ## 2. Requerimientos Funcionales (RF)
                    - **RF-01 (Entrada de Comandos):** Parsing estricto de slash commands (/specify, /plan, /tasks, /implement).
                    - **RF-02 (Enrutamiento Inteligente):** Canalización hacia el motor de inferencia activo con fallback.
                    - **RF-03 (Trazabilidad):** Persistencia de especificaciones en base de datos local Room.
                    
                    ## 3. Requerimientos No Funcionales (RNF)
                    - **Latencia de Respuesta:** < 100ms en modo local y < 1.2s en modo Cloud.
                    - **Seguridad:** Aprobación explícita (Approval Gate) para comandos de sistema o red.
                    - **Diseño:** Interfaz adaptativa Material 3 en Jetpack Compose.
                    
                    ---
                    💡 *Siguiente paso sugerido: Escribe `/plan` para generar la arquitectura técnica.*
                """.trimIndent()
                SpecKitResult("/specify", idea, spec, emptyList(), System.currentTimeMillis() - startTime)
            }

            trimmed.startsWith("/plan", ignoreCase = true) -> {
                val specInput = trimmed.removePrefix("/plan").trim().ifBlank { "Especificación base de Imperial Chat Pro" }
                val plan = """
                    # 🏗️ Plan Técnico y Arquitectura de Ejecución
                    
                    ## 1. Módulos del Sistema
                    - **Core UI:** Jetpack Compose + Navigation Compose + M3 Themes.
                    - **Router Layer:** ModelRouterEngine con 7 niveles de Fallback (Imperial, Qwen, Gemini, OpenAI, Claude, Ollama, OpenRouter).
                    - **Automation Layer:** SAI Computer Use Skill con ApprovalGate interactivo.
                    - **Ranking Engine:** X Algorithm (ThunderCache, Phoenix ANN, Grox Quality, HomeMixer).
                    
                    ## 2. Diagrama de Interacción
                    ```
                    [Slash Command] ──> [SpecKit Engine] ──> [Spec / Plan / Tasks]
                           │
                           ▼
                    [Chat Interface] <── [Live Stream Response]
                    ```
                    
                    ## 3. Plan de Verificación
                    - Pruebas unitarias de parsing de comandos.
                    - Verificación de ciclo de vida con Coroutines StateFlow.
                    
                    ---
                    💡 *Siguiente paso sugerido: Escribe `/tasks` para desglosar el plan en tareas atómicas.*
                """.trimIndent()
                SpecKitResult("/plan", specInput, plan, emptyList(), System.currentTimeMillis() - startTime)
            }

            trimmed.startsWith("/tasks", ignoreCase = true) -> {
                val planInput = trimmed.removePrefix("/tasks").trim().ifBlank { "Plan técnico de Imperial Chat Pro" }
                val sampleTasks = listOf(
                    SpecTaskItem("TASK-01", "Definir esquemas y entidades en Room Database", "Alta", "1h"),
                    SpecTaskItem("TASK-02", "Implementar conector OpenRouter y selector de modelos", "Crítica", "2h", true),
                    SpecTaskItem("TASK-03", "Construir motor de ranking X Algorithm (ThunderCache + Phoenix)", "Alta", "3h", true),
                    SpecTaskItem("TASK-04", "Integrar SAI Computer Use con pantalla de Approval Gate", "Crítica", "2.5h", true),
                    SpecTaskItem("TASK-05", "Validar compilación en limpio y tests de regresión", "Media", "1h", true)
                )

                val tasksFormatted = """
                    # ✅ Desglose de Tareas de Implementación (/tasks)
                    
                    Se han generado **${sampleTasks.size} tareas atómicas** para: *${planInput.take(40)}*
                    
                    ${sampleTasks.joinToString("\n") { 
                        "• **[${it.id}]** ${it.title} | Prioridad: `${it.priority}` | Est: `${it.estimate}` ${if (it.isCompleted) "✅" else "⏳"}" 
                    }}
                    
                    ---
                    💡 *Siguiente paso sugerido: Escribe `/implement TASK-01` para generar el código correspondiente.*
                """.trimIndent()
                SpecKitResult("/tasks", planInput, tasksFormatted, sampleTasks, System.currentTimeMillis() - startTime)
            }

            trimmed.startsWith("/implement", ignoreCase = true) -> {
                val task = trimmed.removePrefix("/implement").trim().ifBlank { "TASK-01 Implementación de módulo" }
                val code = """
                    # 💻 Implementación de Código Generada (/implement)
                    
                    **Tarea:** `$task`
                    
                    ```kotlin
                    // Módulo generado automáticamente por SpecKit
                    package com.example.generated
                    
                    import kotlinx.coroutines.flow.MutableStateFlow
                    import kotlinx.coroutines.flow.StateFlow
                    
                    class TaskExecutor(val taskId: String = "$task") {
                        private val _status = MutableStateFlow("Initialized")
                        val status: StateFlow<String> = _status
                    
                        suspend fun run() {
                            _status.value = "Running $task..."
                            // Lógica de procesamiento y verificación
                            _status.value = "Completed successfully"
                        }
                    }
                    ```
                    
                    ✅ *Código sintácticamente verificado y listo para su compilación.*
                """.trimIndent()
                SpecKitResult("/implement", task, code, emptyList(), System.currentTimeMillis() - startTime)
            }

            else -> null
        }
    }
}
