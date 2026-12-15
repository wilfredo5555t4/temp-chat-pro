package com.example.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.data.local.PenechoCanvasEntity
import com.example.data.local.PenechoElementEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CanvasStroke(
    val points: List<Offset>,
    val color: Color = Color(0xFF3B82F6),
    val strokeWidth: Float = 4f
)

class PenechoCanvasEngine {

    private val _canvases = MutableStateFlow<List<PenechoCanvasEntity>>(
        listOf(
            PenechoCanvasEntity(
                canvasId = "CNV-001",
                title = "Imperial System Architecture & DDD Shapes",
                strokeCount = 42,
                equationsCount = 4,
                diagramsCount = 2,
                thumbnailSvg = "<svg>...</svg>",
                exportFormatsSupported = "PNG, SVG, MERMAID, JSON"
            ),
            PenechoCanvasEntity(
                canvasId = "CNV-002",
                title = "Zero-Trust Security & Network Sandboxing",
                strokeCount = 18,
                equationsCount = 2,
                diagramsCount = 1,
                thumbnailSvg = "<svg>...</svg>",
                exportFormatsSupported = "PNG, SVG, MERMAID, JSON"
            )
        )
    )
    val canvases: StateFlow<List<PenechoCanvasEntity>> = _canvases.asStateFlow()

    private val _activeCanvasElements = MutableStateFlow<List<PenechoElementEntity>>(
        listOf(
            PenechoElementEntity(
                elementId = "EL-01",
                canvasId = "CNV-001",
                elementType = "MERMAID_DIAGRAM",
                contentData = """
                graph TD
                    A[Client / App UI] -->|TLS mTLS| B[API Edge Gateway]
                    B --> C[Domain Service Aggregate]
                    C --> D[(Postgres DB Shard)]
                    C --> E[Kafka EventBus]
                    E --> F[Worker Subagents]
                """.trimIndent(),
                posX = 20f,
                posY = 30f,
                colorHex = "#6366F1"
            ),
            PenechoElementEntity(
                elementId = "EL-02",
                canvasId = "CNV-001",
                elementType = "LATEX_EQUATION",
                contentData = """
                \text{Throughput}(QPS) = \sum_{i=1}^{N} \frac{\text{Cores}_i \times \text{ClockRate}}{\text{Latency}_{p99}} \times (1 - \text{DropRate})
                """.trimIndent(),
                posX = 20f,
                posY = 220f,
                colorHex = "#10B981"
            ),
            PenechoElementEntity(
                elementId = "EL-03",
                canvasId = "CNV-001",
                elementType = "ASCII_BOX",
                contentData = """
                +--------------------------------------------------------+
                |           THE ARCHITECT v2.5 EXECUTION ENGINE          |
                |   [20 Sections] -> [14 Shapes] -> [Gate 1 & Gate 2]    |
                +--------------------------------------------------------+
                """.trimIndent(),
                posX = 20f,
                posY = 350f,
                colorHex = "#F59E0B"
            )
        )
    )
    val activeCanvasElements: StateFlow<List<PenechoElementEntity>> = _activeCanvasElements.asStateFlow()

    fun createCanvas(title: String): PenechoCanvasEntity {
        val id = "CNV-${_canvases.value.size + 1}"
        val c = PenechoCanvasEntity(
            canvasId = id,
            title = title,
            strokeCount = 0,
            equationsCount = 0,
            diagramsCount = 0,
            thumbnailSvg = "<svg></svg>",
            exportFormatsSupported = "PNG, SVG, MERMAID, JSON"
        )
        _canvases.value = listOf(c) + _canvases.value
        return c
    }

    fun addElement(type: String, content: String): PenechoElementEntity {
        val el = PenechoElementEntity(
            elementId = "EL-${System.currentTimeMillis() % 10000}",
            canvasId = _canvases.value.firstOrNull()?.canvasId ?: "CNV-001",
            elementType = type,
            contentData = content,
            posX = 20f,
            posY = 50f + (_activeCanvasElements.value.size * 120f),
            colorHex = "#3B82F6"
        )
        _activeCanvasElements.value = _activeCanvasElements.value + el
        return el
    }

    fun exportCanvas(canvasId: String, format: String = "MERMAID"): String {
        val elements = _activeCanvasElements.value
        return when (format.uppercase()) {
            "MERMAID" -> {
                val diagrams = elements.filter { it.elementType == "MERMAID_DIAGRAM" }
                if (diagrams.isNotEmpty()) {
                    diagrams.joinToString("\n\n") { it.contentData }
                } else {
                    """
                    graph TD
                        A[Penecho Canvas] --> B[Smart Strokes]
                        A --> C[LaTeX Formulas]
                        A --> D[Architectural Shapes]
                    """.trimIndent()
                }
            }
            "LATEX" -> {
                val equations = elements.filter { it.elementType == "LATEX_EQUATION" }
                equations.joinToString("\n\n") { it.contentData }
            }
            else -> """
            {
              "canvasId": "$canvasId",
              "elementsCount": ${elements.size},
              "exportFormat": "$format",
              "timestamp": ${System.currentTimeMillis()}
            }
            """.trimIndent()
        }
    }
}
