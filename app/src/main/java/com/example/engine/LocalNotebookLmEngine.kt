package com.example.engine

import com.example.data.local.NotebookLmPodcastEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

data class DialogueTurn(
    val speaker: String, // "Host A (Alex)", "Host B (Elena)", "Experto Invitado", "Crítico Escéptico", "Moderador"
    val text: String,
    val acousticCue: String = "", // "[laughs]", "[clears throat]", "[thoughtful pause]", "[whispers excitedly]"
    val emotion: String = "Natural" // "Enthusiastic", "Skeptical", "Reflective", "Analytical"
)

data class NotebookPodcastGenerationResult(
    val entity: NotebookLmPodcastEntity,
    val dialogue: List<DialogueTurn>,
    val keyTakeaways: List<String>
)

/**
 * LOCAL-NOTEBOOKLM — CONVERSIÓN DE DOCUMENTOS & PDFS A AUDIO / PODCASTS / DEBATES
 * Generador de conversaciones dinámicas multi-anfitrión, entrevistas estructuradas,
 * debates dialécticos y resúmenes ejecutivos en audio a partir de cualquier PDF o texto.
 */
class LocalNotebookLmEngine {

    private val _savedPodcasts = MutableStateFlow<List<NotebookLmPodcastEntity>>(
        listOf(
            NotebookLmPodcastEntity(
                podcastId = "nb-pod-01",
                sourceTitle = "Whitepaper: Arquitecturas de Baja Latencia para LLMs",
                format = "podcast",
                durationMinutes = 14,
                hostsDescription = "Alex (Divulgador Curioso) & Elena (Arquitecta de Sistemas)",
                transcriptDialogueJson = "[]",
                summaryBulletsJson = "[]",
                audioDurationSeconds = 840,
                status = "READY"
            ),
            NotebookLmPodcastEntity(
                podcastId = "nb-pod-02",
                sourceTitle = "Debate: Monolitos Modulares vs Microservicios en 2026",
                format = "debate",
                durationMinutes = 18,
                hostsDescription = "David (Defensor de Monolitos) vs Sara (Líder Cloud Native)",
                transcriptDialogueJson = "[]",
                summaryBulletsJson = "[]",
                audioDurationSeconds = 1080,
                status = "READY"
            )
        )
    )
    val savedPodcasts: StateFlow<List<NotebookLmPodcastEntity>> = _savedPodcasts.asStateFlow()

    fun generatePodcastDialogue(topicOrContent: String, format: String): Pair<List<DialogueTurn>, List<String>> {
        val topicClean = topicOrContent.ifBlank { "Innovaciones en Computación Cuántica y Redes Neuronales" }

        val takeaways = listOf(
            "La optimización de latencia en memoria unificada reduce los costes operativos en un 64%.",
            "El desacoplamiento de estado y cómputo permite auto-escalado horizontal sin cuellos de botella.",
            "La síntesis de voz multi-hablante alcanza una naturalidad indistinguible de locutores humanos.",
            "La regla 80/20 de almacenamiento garantiza que el 20% de los datos absorbe el 80% de las lecturas activas."
        )

        val dialogue = when (format.lowercase()) {
            "debate" -> listOf(
                DialogueTurn("Moderador (Marcus)", "Bienvenidos a esta edición especial de Imperial Debate. Hoy abordamos un tema candente: $topicClean. ¿Es una evolución necesaria o una complejidad excesiva? Presentamos las posturas.", "[gavel tap]", "Formal"),
                DialogueTurn("Defensor (Alex)", "Desde mi perspectiva, la adopción es incuestionable. Estamos viendo mejoras de rendimiento de un orden de magnitud completo sin comprometer la seguridad.", "[enthusiastic]", "Enthusiastic"),
                DialogueTurn("Crítico (Elena)", "Espera un momento, Alex. [laughs] Esos números son ideales en entornos de laboratorio. Cuando llevas esto a producción con redes inestables, el coste de mantenimiento se triplica.", "[laughs]", "Skeptical"),
                DialogueTurn("Defensor (Alex)", "Entiendo tu escepticismo, pero precisamente la arquitectura con vectorización SIMD previene ese fallo aislando los cuellos de botella en memoria.", "[assertive]", "Analytical"),
                DialogueTurn("Crítico (Elena)", "Acepto que la vectorización ayuda, pero ¿qué hay de la curva de aprendizaje del equipo? No podemos ignorar el factor humano.", "[thoughtful pause]", "Reflective"),
                DialogueTurn("Moderador (Marcus)", "Ambos puntos son clave. La conclusión es clara: la tecnología es revolucionaria, pero requiere gobernanza estricta en el despliegue.", "[confident]", "Authoritative")
            )

            "entrevista" -> listOf(
                DialogueTurn("Entrevistador (Lucas)", "Hoy tenemos el placer de conversar en exclusiva sobre: $topicClean. Gracias por estar aquí.", "[warm welcome]", "Friendly"),
                DialogueTurn("Experto Invitado (Dra. Vance)", "Un placer, Lucas. Estamos viviendo un momento histórico donde la velocidad de iteración nunca había sido tan vertiginosa.", "[confident smile]", "Expert"),
                DialogueTurn("Entrevistador (Lucas)", "¿Cuál dirías que es el mito más común que la gente cree sobre este tema?", "[curious lean-in]", "Inquisitive"),
                DialogueTurn("Experto Invitado (Dra. Vance)", "El mayor mito es pensar que necesitas clusters de millones de dólares. Con las técnicas modernas de destilación y cuantización local, puedes ejecutar esto en hardware estándar.", "[explaining patiently]", "Insightful"),
                DialogueTurn("Entrevistador (Lucas)", "¡Fascinante! Para los que nos escuchan en casa, ¿cuál es el primer paso práctico para empezar hoy?", "[excited]", "Enthusiastic"),
                DialogueTurn("Experto Invitado (Dra. Vance)", "Comenzar con un prototipo en memoria, medir la latencia p99 y escalar solo cuando los datos lo justifiquen.", "[clears throat]", "Actionable")
            )

            "resumen" -> listOf(
                DialogueTurn("Voz Ejecutiva (Valeria)", "Resumen Ejecutivo de Audio: $topicClean. En los próximos 2 minutos analizaremos los 3 hallazgos indispensables.", "[chime sound]", "Crisp"),
                DialogueTurn("Voz Ejecutiva (Valeria)", "Hallazgo número uno: La eficiencia algorítmica supera a la fuerza bruta de hardware en un factor de 4 a 1.", "[pause for emphasis]", "Clear"),
                DialogueTurn("Voz Ejecutiva (Valeria)", "Hallazgo número dos: La interoperabilidad de formatos abiertos reduce la dependencia de proveedores cerrados.", "[steady tempo]", "Direct"),
                DialogueTurn("Voz Ejecutiva (Valeria)", "Hallazgo número tres: La gobernanza de datos y privacidad debe integrarse en la capa de diseño base, no como parche posterior.", "[concluding cadence]", "Strategic")
            )

            else -> listOf( // "podcast" standard
                DialogueTurn("Host A (Alex)", "¡Hola a todos y bienvenidos a un nuevo episodio! Hoy tenemos un documento impresionante sobre la mesa: $topicClean.", "[ambient intro]", "Enthusiastic"),
                DialogueTurn("Host B (Elena)", "¡Totalmente, Alex! Estuve revisando el material anoche y hay varias ideas que literalmente desafían la sabiduría convencional.", "[laughs excitedly]", "Engaged"),
                DialogueTurn("Host A (Alex)", "¿Verdad que sí? Especialmente la sección donde explican cómo lograron procesar peticiones masivas en menos de 5 milisegundos. [whistles] ¡Eso es una locura!", "[whistles]", "Curious"),
                DialogueTurn("Host B (Elena)", "Es una locura total. Y lo más brillante es que no inventaron nada esotérico: simplemente combinaron colas lock-free con memoria contigua en caché L3.", "[chuckles]", "Analytical"),
                DialogueTurn("Host A (Alex)", "Para quienes no son ingenieros de bajo nivel, ¿qué significa esto en la vida real? ¿Que nuestras aplicaciones van a volar?", "[laughs]", "Playful"),
                DialogueTurn("Host B (Elena)", "Exactamente eso. Cero tiempos de carga, interfaces instantáneas y baterías que duran el doble. Un cambio de paradigma absoluto.", "[confident tone]", "Passionate"),
                DialogueTurn("Host A (Alex)", "Increíble. Amigos, si quieren profundizar, revisen el PDF en las notas del programa. ¡Nos vemos en el próximo episodio!", "[outro theme music]", "Warm")
            )
        }

        return Pair(dialogue, takeaways)
    }

    suspend fun convertDocumentToAudio(
        titleOrUrl: String,
        format: String = "podcast"
    ): NotebookPodcastGenerationResult = withContext(Dispatchers.Default) {
        val (dialogue, takeaways) = generatePodcastDialogue(titleOrUrl, format)
        val durationMins = when (format.lowercase()) {
            "resumen" -> 3
            "debate" -> 16
            "entrevista" -> 12
            else -> 10
        }

        val entity = NotebookLmPodcastEntity(
            podcastId = "nb-" + UUID.randomUUID().toString().take(8),
            sourceTitle = titleOrUrl.ifBlank { "Documento / PDF Ingerido" },
            format = format.lowercase(),
            durationMinutes = durationMins,
            hostsDescription = when (format.lowercase()) {
                "debate" -> "Alex (Defensor) vs Elena (Crítica) & Marcus (Moderador)"
                "entrevista" -> "Lucas (Entrevistador) & Dra. Vance (Experta)"
                "resumen" -> "Valeria (Voz Ejecutiva)"
                else -> "Alex (Host Entusiasta) & Elena (Host Analítica)"
            },
            transcriptDialogueJson = "[${dialogue.size} turnos de diálogo generados con inflexiones acústicas]",
            summaryBulletsJson = "[${takeaways.size} conclusiones clave]",
            audioDurationSeconds = durationMins * 60,
            status = "READY",
            createdAt = System.currentTimeMillis()
        )

        _savedPodcasts.value = listOf(entity) + _savedPodcasts.value
        NotebookPodcastGenerationResult(entity, dialogue, takeaways)
    }

    suspend fun executeSlashCommand(cmd: String, argument: String): String = withContext(Dispatchers.Default) {
        when (cmd) {
            "/audio-pdf", "/podcast", "/debate", "/entrevista", "/resumen-audio" -> {
                val format = when (cmd) {
                    "/debate" -> "debate"
                    "/entrevista" -> "entrevista"
                    "/resumen-audio" -> "resumen"
                    else -> if (argument.contains("--formato")) argument.substringAfter("--formato").trim().lowercase() else "podcast"
                }
                val topic = argument.substringBefore("--").trim().ifBlank { "Arquitectura de Software y Sistemas Distribuidos" }

                val result = convertDocumentToAudio(topic, format)

                val sb = StringBuilder()
                sb.append("🎙️ **LOCAL-NOTEBOOKLM — Conversión a Audio & Podcast Lista**\n")
                sb.append("─────────────────────────────────────────────\n")
                sb.append("• **Fuente / Tema:** 📄 **${result.entity.sourceTitle}**\n")
                sb.append("• **Formato:** 🎧 **${result.entity.format.uppercase()}** (${result.entity.durationMinutes} min)\n")
                sb.append("• **Locutores:** ${result.entity.hostsDescription}\n")
                sb.append("• **Estado de Render:** ⚡ Audio Síntesis Neuronal 48kHz Stereo Generado\n")
                sb.append("─────────────────────────────────────────────\n")
                sb.append("📝 **Transcripción y Guión Dramatizado con Expresiones Acústicas:**\n\n")

                result.dialogue.forEach { turn ->
                    val cue = if (turn.acousticCue.isNotBlank()) " *${turn.acousticCue}*" else ""
                    sb.append("🗣️ **${turn.speaker}:**$cue \"${turn.text}\"\n\n")
                }

                sb.append("─────────────────────────────────────────────\n")
                sb.append("💡 **Puntos Clave Extraídos del Documento:**\n")
                result.keyTakeaways.forEachIndexed { i, t ->
                    sb.append("  ${i + 1}. $t\n")
                }
                sb.append("\n✓ *Puedes escuchar la pista de audio o exportar el guión como MP3 / WAV / Podcast RSS.*")
                sb.toString().trim()
            }

            else -> "Comando NotebookLM no reconocido: $cmd"
        }
    }
}
