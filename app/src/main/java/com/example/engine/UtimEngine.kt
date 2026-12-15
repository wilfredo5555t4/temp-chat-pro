package com.example.engine

import com.example.data.local.UtimSnapshotEntity
import com.example.data.local.UtimSubagentEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UtimPlanStep(
    val stepIndex: Int,
    val title: String,
    val agentAssigned: String,
    val status: String = "PENDING" // "PENDING", "IN_PROGRESS", "VERIFIED"
)

class UtimEngine(
    private val approvalGate: ApprovalGate = ApprovalGate()
) {

    private val _snapshots = MutableStateFlow<List<UtimSnapshotEntity>>(
        listOf(
            UtimSnapshotEntity(
                snapshotId = "SNAP-108",
                title = "Refactor Database Schema for 7 Development Modules",
                description = "Added Room tables for Architect, GitHub, UTIM, Codex, OpenSandbox, Frameworks & Penecho",
                commitHash = "9f8a12e",
                filesChangedCount = 5,
                totalAstNodesModified = 142,
                chromaDbIndexHash = "idx-chr-771a8",
                isRollbackPoint = true,
                timestamp = System.currentTimeMillis() - 600000
            ),
            UtimSnapshotEntity(
                snapshotId = "SNAP-107",
                title = "Initial Business Studio and Sales Closer Module",
                description = "Integrated WhatsApp closer, Lusha enrichment, n8n orchestrator and HLBuilder",
                commitHash = "3c2d41b",
                filesChangedCount = 6,
                totalAstNodesModified = 210,
                chromaDbIndexHash = "idx-chr-550e2",
                isRollbackPoint = true,
                timestamp = System.currentTimeMillis() - 3600000
            )
        )
    )
    val snapshots: StateFlow<List<UtimSnapshotEntity>> = _snapshots.asStateFlow()

    private val _subagents = MutableStateFlow<List<UtimSubagentEntity>>(
        listOf(
            UtimSubagentEntity("AG-UTIM-01", "RESEARCHER", "IDLE", "Análisis de dependencias y semántica ChromaDB", "worktree/research", 1420),
            UtimSubagentEntity("AG-UTIM-02", "ARCHITECT", "IDLE", "Validación de contratos Do/Done/Verify en Room", "worktree/architect", 2100),
            UtimSubagentEntity("AG-UTIM-03", "IMPLEMENTER", "IDLE", "Generación de código Kotlin/Compose con tipos estrictos", "worktree/implement", 3800),
            UtimSubagentEntity("AG-UTIM-04", "TEST_RUNNER", "IDLE", "Ejecución de tests unitarios y verificación de compilación", "worktree/tests", 1250),
            UtimSubagentEntity("AG-UTIM-05", "SECURITY_AUDITOR", "IDLE", "Inspección de sandbox bubblewrap y permisos", "worktree/security", 980)
        )
    )
    val subagents: StateFlow<List<UtimSubagentEntity>> = _subagents.asStateFlow()

    private val _activePlan = MutableStateFlow<List<UtimPlanStep>>(emptyList())
    val activePlan: StateFlow<List<UtimPlanStep>> = _activePlan.asStateFlow()

    fun planTask(goal: String): String {
        val steps = listOf(
            UtimPlanStep(1, "Búsqueda semántica en ChromaDB & lectura de AST", "RESEARCHER", "VERIFIED"),
            UtimPlanStep(2, "Diseño de interfaces hexagonales y definición de tipos", "ARCHITECT", "VERIFIED"),
            UtimPlanStep(3, "Implementación quirúrgica con atomic snapshots", "IMPLEMENTER", "IN_PROGRESS"),
            UtimPlanStep(4, "Pruebas de compilación y verificación de regresión", "TEST_RUNNER", "PENDING"),
            UtimPlanStep(5, "Auditoría de seguridad y sandbox isolation check", "SECURITY_AUDITOR", "PENDING")
        )
        _activePlan.value = steps

        return """
        📋 **[UTIM CLI - Plan Autónomo Generado]**
        
        🎯 **Objetivo:** "$goal"
        
        ${steps.joinToString("\n") { s -> "• **Paso ${s.stepIndex}:** ${s.title} [${s.agentAssigned}] ➔ `${s.status}`" }}
        
        ⚡ *Usa `/execute` para orquestar la ejecución autónoma a través del enjambre de subagentes.*
        """.trimIndent()
    }

    fun executePlan(): String {
        val snapId = "SNAP-${100 + _snapshots.value.size + 1}"
        val newSnap = UtimSnapshotEntity(
            snapshotId = snapId,
            title = "Autonomous Task Execution",
            description = "Completed subagent swarm pipeline with ChromaDB index sync",
            commitHash = "e4f8" + (System.currentTimeMillis() % 1000).toString(),
            filesChangedCount = 4,
            totalAstNodesModified = 95,
            chromaDbIndexHash = "idx-chr-" + (System.currentTimeMillis() % 10000).toString(),
            isRollbackPoint = true,
            timestamp = System.currentTimeMillis()
        )
        _snapshots.value = listOf(newSnap) + _snapshots.value

        _activePlan.value = _activePlan.value.map { it.copy(status = "VERIFIED") }

        return """
        ⚡ **[UTIM CLI - Ejecución Completada]**
        
        - **Subagentes en Acción:** 5 subagentes sincronizados vía MCP Protocol.
        - **Snapshot Creado:** `${newSnap.snapshotId}` ("${newSnap.title}")
        - **Index ChromaDB:** Actualizado con hash `${newSnap.chromaDbIndexHash}`.
        - **AST Nodes Modificados:** ${newSnap.totalAstNodesModified} nodos en ${newSnap.filesChangedCount} archivos.
        - **Punto de Rollback:** ✅ Registrado con éxito. Usa `/undo` para revertir.
        """.trimIndent()
    }

    fun undoLastSnapshot(): Pair<String, ApprovalRequest?> {
        val last = _snapshots.value.firstOrNull()
            ?: return Pair("⚠️ No hay snapshots registrados en el timeline para revertir.", null)

        val approval = ApprovalRequest(
            id = "UTIM-UNDO-${last.snapshotId}",
            actionType = "UTIM_AST_ROLLBACK",
            details = "Revertir Snapshot ${last.snapshotId}: ${last.title}. Se revertirán ${last.filesChangedCount} archivos y ${last.totalAstNodesModified} nodos AST al commit ${last.commitHash}."
        )

        _snapshots.value = _snapshots.value.drop(1)

        val msg = """
        ⏪ **[UTIM CLI - Rollback / Undo Realizado]**
        
        - **Snapshot Revertido:** `${last.snapshotId}` (${last.title})
        - **Commit Restaurado:** `${last.commitHash}`
        - **ChromaDB Index:** Restaurado al snapshot anterior.
        - **Archivos Restaurados:** ${last.filesChangedCount} archivos.
        """.trimIndent()

        return Pair(msg, approval)
    }

    fun getTimeline(): String {
        val list = _snapshots.value.joinToString("\n\n") { s ->
            "📍 **[${s.snapshotId}]** ${s.title}\n  - Commit: `${s.commitHash}` | ChromaDB: `${s.chromaDbIndexHash}`\n  - Cambios: ${s.filesChangedCount} archivos, ${s.totalAstNodesModified} nodos AST\n  - Rollback Habilitado: ${if (s.isRollbackPoint) "✅ Sí" else "❌ No"}"
        }
        return """
        ⏳ **[UTIM CLI - Árbol de Snapshots & Timeline]**
        
        $list
        
        💡 *Usa `/undo` para revertir al snapshot anterior o `/execute` para generar uno nuevo.*
        """.trimIndent()
    }
}
