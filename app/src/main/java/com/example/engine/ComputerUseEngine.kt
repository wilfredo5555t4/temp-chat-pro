package com.example.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ApprovalRequest(
    val id: String,
    val actionType: String, // "click", "type_text", "navigate", "terminal_command"
    val details: String,
    val timestamp: String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
    val status: String = "PENDING" // PENDING, APPROVED, DENIED
)

data class ComputerActionLog(
    val id: String,
    val action: String,
    val description: String,
    val timestamp: String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
    val isSuccess: Boolean = true
)

class ApprovalGate {
    private val _pendingRequests = MutableStateFlow<List<ApprovalRequest>>(emptyList())
    val pendingRequests: StateFlow<List<ApprovalRequest>> = _pendingRequests.asStateFlow()

    private val _resolvedHistory = MutableStateFlow<List<ApprovalRequest>>(emptyList())
    val resolvedHistory: StateFlow<List<ApprovalRequest>> = _resolvedHistory.asStateFlow()

    fun requestApproval(actionType: String, details: String): ApprovalRequest {
        val req = ApprovalRequest(
            id = "REQ-" + (System.currentTimeMillis() % 10000),
            actionType = actionType,
            details = details
        )
        _pendingRequests.value = _pendingRequests.value + req
        return req
    }

    fun approveRequest(id: String) {
        val req = _pendingRequests.value.find { it.id == id } ?: return
        val approved = req.copy(status = "APPROVED")
        _pendingRequests.value = _pendingRequests.value.filter { it.id != id }
        _resolvedHistory.value = listOf(approved) + _resolvedHistory.value
    }

    fun denyRequest(id: String) {
        val req = _pendingRequests.value.find { it.id == id } ?: return
        val denied = req.copy(status = "DENIED")
        _pendingRequests.value = _pendingRequests.value.filter { it.id != id }
        _resolvedHistory.value = listOf(denied) + _resolvedHistory.value
    }
}

class ComputerUseSkill(
    val approvalGate: ApprovalGate = ApprovalGate()
) {
    private val _actionLogs = MutableStateFlow<List<ComputerActionLog>>(emptyList())
    val actionLogs: StateFlow<List<ComputerActionLog>> = _actionLogs.asStateFlow()

    fun screenshot(): String {
        val log = ComputerActionLog(
            id = "ACT-" + System.currentTimeMillis() % 10000,
            action = "screenshot()",
            description = "Captura de pantalla de resolución 1920x1080 analizada. 14 elementos interactivos detectados."
        )
        _actionLogs.value = listOf(log) + _actionLogs.value
        return "📸 **[Computer Use: screenshot()]** Captura realizada con éxito. Interfaz analizada (1920x1080, 14 nodos de UI interactivos)."
    }

    fun click(x: Int, y: Int, requireApproval: Boolean = false): Pair<String, ApprovalRequest?> {
        if (requireApproval) {
            val req = approvalGate.requestApproval("click", "Hacer clic en coordenadas ($x, $y)")
            return Pair("⚠️ **[Approval Gate]** Solicitud generada para clic en ($x, $y). Esperando confirmación de usuario.", req)
        }
        val log = ComputerActionLog(
            id = "ACT-" + System.currentTimeMillis() % 10000,
            action = "click($x, $y)",
            description = "Clic ejecutado en coordenadas ($x, $y)."
        )
        _actionLogs.value = listOf(log) + _actionLogs.value
        return Pair("🖱️ **[Computer Use: click]** Clic realizado en coordenadas ($x, $y).", null)
    }

    fun typeText(text: String, requireApproval: Boolean = false): Pair<String, ApprovalRequest?> {
        if (requireApproval) {
            val req = approvalGate.requestApproval("type_text", "Escribir texto sensible: \"$text\"")
            return Pair("⚠️ **[Approval Gate]** Solicitud generada para escribir texto. Esperando aprobación.", req)
        }
        val log = ComputerActionLog(
            id = "ACT-" + System.currentTimeMillis() % 10000,
            action = "type_text(\"$text\")",
            description = "Texto escrito en el campo activo (${text.length} caracteres)."
        )
        _actionLogs.value = listOf(log) + _actionLogs.value
        return Pair("⌨️ **[Computer Use: type_text]** Texto escrito: \"$text\"", null)
    }

    fun navigate(url: String, requireApproval: Boolean = true): Pair<String, ApprovalRequest?> {
        if (requireApproval) {
            val req = approvalGate.requestApproval("navigate", "Navegar a la URL: $url")
            return Pair("⚠️ **[Approval Gate]** Navegación externa a '$url' requiere aprobación humana.", req)
        }
        val log = ComputerActionLog(
            id = "ACT-" + System.currentTimeMillis() % 10000,
            action = "navigate(\"$url\")",
            description = "Navegación completada hacia $url."
        )
        _actionLogs.value = listOf(log) + _actionLogs.value
        return Pair("🌐 **[Computer Use: navigate]** Navegación exitosa a $url", null)
    }
}
