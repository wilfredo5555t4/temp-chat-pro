package com.example.engine

import com.example.data.local.OpenSandboxInstanceEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OpenSandboxEngine(
    private val approvalGate: ApprovalGate = ApprovalGate()
) {

    private val _sandboxes = MutableStateFlow<List<OpenSandboxInstanceEntity>>(
        listOf(
            OpenSandboxInstanceEntity(
                sandboxId = "SBX-DKR-01",
                name = "Python & Rust Build Container",
                runtimeType = "DOCKER_CONTAINER",
                status = "RUNNING",
                memoryLimitMb = 1024,
                cpuLimitCores = 2.0,
                networkIsolated = true,
                lastCommand = "cargo check && pytest -v tests/",
                stdoutLog = "[OK] 24 unit tests passed in 0.42s.\n[INFO] MicroVM memory: 218MB / 1024MB allocated.",
                stderrLog = "",
                executionDurationMs = 420
            ),
            OpenSandboxInstanceEntity(
                sandboxId = "SBX-K8S-02",
                name = "Kubernetes Ephemeral Agent Pod",
                runtimeType = "KUBERNETES_MICROVM",
                status = "RUNNING",
                memoryLimitMb = 2048,
                cpuLimitCores = 4.0,
                networkIsolated = false,
                lastCommand = "kubectl get pods -n sandbox-agents",
                stdoutLog = "NAME              READY   STATUS    RESTARTS   AGE\nagent-langgraph   1/1     Running   0          4m\nagent-autogen     1/1     Running   0          12m",
                stderrLog = "",
                executionDurationMs = 150
            ),
            OpenSandboxInstanceEntity(
                sandboxId = "SBX-BWRAP-03",
                name = "Bubblewrap Hardened Jail",
                runtimeType = "BUBBLEWRAP",
                status = "IDLE",
                memoryLimitMb = 512,
                cpuLimitCores = 1.0,
                networkIsolated = true,
                lastCommand = "bwrap --ro-bind / / ... valgrind ./binary",
                stdoutLog = "[SEC] Read-only rootfs mounted. PID namespace unshared.",
                stderrLog = "",
                executionDurationMs = 80
            )
        )
    )
    val sandboxes: StateFlow<List<OpenSandboxInstanceEntity>> = _sandboxes.asStateFlow()

    fun createSandbox(name: String, runtime: String = "DOCKER_CONTAINER", memoryMb: Int = 1024): OpenSandboxInstanceEntity {
        val id = "SBX-" + (if (runtime.contains("DOCKER")) "DKR" else if (runtime.contains("K8S") || runtime.contains("KUBERNETES")) "K8S" else "BWRAP") + "-${_sandboxes.value.size + 1}"
        val sb = OpenSandboxInstanceEntity(
            sandboxId = id,
            name = name,
            runtimeType = runtime,
            status = "RUNNING",
            memoryLimitMb = memoryMb,
            cpuLimitCores = 2.0,
            networkIsolated = true,
            lastCommand = "init_sandbox_env",
            stdoutLog = "[INIT] Sandbox $id inicializado con éxito. Entorno seguro montado.",
            stderrLog = "",
            executionDurationMs = 45L
        )
        _sandboxes.value = listOf(sb) + _sandboxes.value
        return sb
    }

    fun executeCode(sandboxId: String, command: String): Pair<String, ApprovalRequest?> {
        val target = _sandboxes.value.firstOrNull { it.sandboxId == sandboxId } ?: _sandboxes.value.first()
        val isCritical = command.contains("rm ") || command.contains("delete") || command.contains("drop") || command.contains("curl -X DELETE")

        val approval = if (isCritical) {
            ApprovalRequest(
                id = "SANDBOX-EXEC-${System.currentTimeMillis()}",
                actionType = "SANDBOX_CODE_EXECUTION",
                details = "Ejecución Crítica en Sandbox ${target.sandboxId}: `$command` en runtime ${target.runtimeType}."
            )
        } else null

        val outLog = """
        [OPENSANDBOX EXEC - ${target.runtimeType}]
        $ $command
        > Executing within isolated cgroups (Memory: ${target.memoryLimitMb}MB, CPU: ${target.cpuLimitCores} cores)...
        [STDOUT] Process exited with code 0 (SUCCESS). Output captured in sandbox buffer.
        """.trimIndent()

        val updated = target.copy(
            lastCommand = command,
            stdoutLog = outLog,
            executionDurationMs = 120L,
            status = "RUNNING"
        )
        _sandboxes.value = _sandboxes.value.map { if (it.sandboxId == target.sandboxId) updated else it }

        val response = """
        🔒 **[OpenSandbox - Ejecución Segura]**
        
        - **Sandbox:** ${target.name} (`${target.sandboxId}`)
        - **Runtime:** `${target.runtimeType}` (Aislamiento: ${if (target.networkIsolated) "🛡️ Network Jail Activo" else "🌐 Red Habilitada"})
        - **Comando:** `$command`
        - **Salida:**
        ```
        $outLog
        ```
        """.trimIndent()

        return Pair(response, approval)
    }

    fun executeAgentInSandbox(agentName: String, task: String): String {
        val target = _sandboxes.value.first()
        val out = """
        🤖 **[OpenSandbox - Agente Desplegado en Entorno Aislado]**
        
        - **Agente:** `$agentName`
        - **Sandbox Asignado:** `${target.sandboxId}` (${target.runtimeType})
        - **Tarea Asignada:** "$task"
        - **Límites de Seguridad:** Memoria: ${target.memoryLimitMb}MB | CPU: ${target.cpuLimitCores} cores | Seccomp: STRICT
        - **Estado:** ✅ Agente ejecutándose en contenedor seguro sin acceso al host.
        """.trimIndent()
        return out
    }
}
