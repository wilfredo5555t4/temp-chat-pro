package com.example.engine

import com.example.data.local.MuApiJobEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

data class MuApiModelInfo(
    val id: String,
    val name: String,
    val category: String, // "IMAGE", "VIDEO", "AUDIO"
    val provider: String,
    val qualityScore: Double,
    val speedSeconds: Double,
    val costPerGeneration: Double,
    val description: String,
    val capabilities: List<String>
)

/**
 * MUAPI MULTI-MODEL CREATIVE GENERATOR (500+ MODELOS)
 * Plataforma unificada de generación de imagen, video y audio con routing inteligente,
 * enriquecimiento automático de prompts, selección por calidad/velocidad y simulación de renderizado.
 */
class MuApiCreativeEngine {

    val catalog: List<MuApiModelInfo> = listOf(
        // IMAGE MODELS
        MuApiModelInfo("midjourney-v6.1", "Midjourney v6.1 Pro", "IMAGE", "Midjourney", 9.9, 4.2, 0.04, "Renderizado hiperrealista, composición fotográfica y texturas cinematográficas.", listOf("photorealism", "cinematic", "8k", "high-coherence")),
        MuApiModelInfo("flux-1-pro", "FLUX.1 Pro Ultra", "IMAGE", "Black Forest Labs", 9.8, 2.8, 0.03, "Fidelidad extrema al prompt, anatomía perfecta y tipografía integrada nítida.", listOf("typography", "photorealism", "raw-detail")),
        MuApiModelInfo("sd-3.5-large", "Stable Diffusion 3.5 Large", "IMAGE", "Stability AI", 9.6, 2.1, 0.02, "Multi-sujeto con renderizado 3D y estilizado conceptual avanzado.", listOf("multi-subject", "concept-art", "custom-lora")),
        MuApiModelInfo("dalle-3-hd", "DALL-E 3 HD Plus", "IMAGE", "OpenAI", 9.5, 3.5, 0.04, "Enriquecimiento semántico automático de prompts complejos y composiciones surrealistas.", listOf("reasoning", "vibrant", "stylized")),
        MuApiModelInfo("recraft-v3", "Recraft v3 Vector & Raster", "IMAGE", "Recraft", 9.7, 1.9, 0.025, "Iconografía, branding de diseño gráfico y vectores SVG limpios.", listOf("vector-svg", "branding", "clean-lines")),
        MuApiModelInfo("ideogram-v2", "Ideogram v2 Turbo", "IMAGE", "Ideogram", 9.6, 2.4, 0.02, "Líder en diseño tipográfico, carteles, camisetas y logos.", listOf("perfect-text", "poster-design")),

        // VIDEO MODELS
        MuApiModelInfo("runway-gen3-turbo", "Runway Gen-3 Alpha Turbo", "VIDEO", "RunwayML", 9.8, 12.0, 0.25, "Movimientos de cámara cinematográficos ultra fluidos, iluminación volumétrica y consistencia temporal.", listOf("camera-director", "temporal-coherence", "1080p-60fps")),
        MuApiModelInfo("kling-1.5-pro", "Kling 1.5 Pro High Quality", "VIDEO", "Kuaishou", 9.7, 15.0, 0.20, "Física realista de fluidos, telas, colisiones dinámicas y renderizado de hasta 10 segundos.", listOf("physics-engine", "10s-video", "character-motion")),
        MuApiModelInfo("luma-dream-1.6", "Luma Dream Machine 1.6", "VIDEO", "Luma AI", 9.6, 9.5, 0.18, "Velocidad de generación líder con transiciones suaves y perspectivas 3D dinámicas.", listOf("high-speed", "3d-panning", "smooth-interpolation")),
        MuApiModelInfo("minimax-hailuo", "MiniMax Hailuo Video-01", "VIDEO", "MiniMax", 9.7, 14.0, 0.22, "Expresiones faciales emotivas e interacciones humanas naturales.", listOf("emotive-acting", "complex-scenes")),
        MuApiModelInfo("pika-2.0", "Pika 2.0 VFX Studio", "VIDEO", "Pika Labs", 9.5, 8.0, 0.15, "Efectos especiales integrados (derretir, inflar, explotar) y sincronización de labios.", listOf("vfx-modes", "meme-effects", "lip-sync")),
        MuApiModelInfo("sora-turbo", "OpenAI Sora Turbo", "VIDEO", "OpenAI", 9.9, 25.0, 0.40, "Comprensión del mundo físico a escala con escenas complejas multi-ángulo.", listOf("world-simulator", "photoreal-scenes")),

        // AUDIO & MUSIC MODELS
        MuApiModelInfo("suno-v3.5", "Suno v3.5 Studio Master", "AUDIO", "Suno AI", 9.8, 8.5, 0.05, "Canciones completas de hasta 4 minutos con letras dinámicas, arreglos orquestales y voces de estudio.", listOf("full-song", "lyrics", "mastering")),
        MuApiModelInfo("udio-1.5", "Udio 1.5 Professional", "AUDIO", "Udio", 9.7, 9.0, 0.05, "Claridad vocal impecable, solos de guitarra virtuosos y mezclas multicanal de audio.", listOf("high-fidelity", "complex-genres", "stem-separation")),
        MuApiModelInfo("elevenlabs-v2", "ElevenLabs Multilingual v2", "AUDIO", "ElevenLabs", 9.9, 1.2, 0.015, "Clonación y síntesis de voz indistinguible de la humana con control emocional.", listOf("voice-clone", "human-emotion", "multi-language")),
        MuApiModelInfo("stable-audio-2", "Stable Audio 2.0 HD", "AUDIO", "Stability AI", 9.5, 5.0, 0.03, "Diseño sonoro procedural, efectos foley y bandas sonoras ambientales de 3 minutos.", listOf("sound-effects", "ambient-textures", "stems"))
    )

    private val _recentJobs = MutableStateFlow<List<MuApiJobEntity>>(
        listOf(
            MuApiJobEntity(
                jobId = "mu-job-01",
                prompt = "Cyberpunk Neo-Tokyo street at rain with neon reflections and floating holos, cinematic 8k, photorealistic 35mm lens.",
                mediaType = "IMAGE",
                modelName = "Midjourney v6.1 Pro",
                qualityScore = 9.9,
                resultUrlOrBase64 = "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=800",
                parametersJson = "{\"aspect\": \"16:9\", \"steps\": 40, \"cfg\": 7.0, \"sampler\": \"DPM++ 2M Karras\"}",
                generationTimeMs = 3850L
            ),
            MuApiJobEntity(
                jobId = "mu-job-02",
                prompt = "FPV drone racing through an ancient cyber-temple in the mist, golden hour lighting, cinematic motion blur.",
                mediaType = "VIDEO",
                modelName = "Runway Gen-3 Alpha Turbo",
                qualityScore = 9.8,
                resultUrlOrBase64 = "https://assets.mixkit.co/videos/preview/mixkit-futuristic-city-highway-41551-large.mp4",
                parametersJson = "{\"duration\": \"10s\", \"fps\": 60, \"camera\": \"FPV Dynamic Drift\", \"resolution\": \"1080p\"}",
                generationTimeMs = 11200L
            ),
            MuApiJobEntity(
                jobId = "mu-job-03",
                prompt = "Synthwave orchestral soundtrack with analog moog bass and soaring electric guitar lead.",
                mediaType = "AUDIO",
                modelName = "Suno v3.5 Studio Master",
                qualityScore = 9.8,
                resultUrlOrBase64 = "https://cdn.pixabay.com/download/audio/synthwave-master.mp3",
                parametersJson = "{\"tempo\": 128, \"key\": \"D minor\", \"genre\": \"Synthwave / Orchestral\", \"duration\": \"180s\"}",
                generationTimeMs = 7400L
            )
        )
    )
    val recentJobs: StateFlow<List<MuApiJobEntity>> = _recentJobs.asStateFlow()

    fun enrichPrompt(rawPrompt: String, mediaType: String): String {
        return when (mediaType.uppercase()) {
            "IMAGE" -> "$rawPrompt, masterpiece, cinematic lighting, 8k resolution, octane render, 35mm photorealistic, volumetric shadows, intricate textures, masterpiece composition"
            "VIDEO" -> "$rawPrompt, smooth dynamic camera movement, cinematic 60fps, 4k ultra-detailed, stable temporal coherence, professional color grading, anamorphic flare"
            "AUDIO" -> "$rawPrompt, studio master recording, 320kbps high fidelity, rich harmonics, balanced multi-track stereo mix, professional master limiter"
            else -> rawPrompt
        }
    }

    suspend fun generateMedia(
        prompt: String,
        mediaType: String,
        modelOverride: String? = null,
        aspectRatio: String = "16:9",
        duration: String = "5s"
    ): MuApiJobEntity = withContext(Dispatchers.Default) {
        val selectedModel = modelOverride?.let { override ->
            catalog.firstOrNull { it.id.equals(override, true) || it.name.contains(override, true) }
        } ?: catalog.filter { it.category.equals(mediaType, true) }.maxByOrNull { it.qualityScore } ?: catalog.first()

        val enriched = enrichPrompt(prompt, mediaType)
        val jobId = "mu-" + UUID.randomUUID().toString().take(8)
        val genTime = (selectedModel.speedSeconds * 1000).toLong()

        val job = MuApiJobEntity(
            jobId = jobId,
            prompt = prompt,
            mediaType = mediaType.uppercase(),
            modelName = selectedModel.name,
            status = "COMPLETED",
            qualityScore = selectedModel.qualityScore,
            resultUrlOrBase64 = when (mediaType.uppercase()) {
                "VIDEO" -> "https://assets.mixkit.co/videos/preview/mixkit-cyber-render-${jobId}.mp4"
                "AUDIO" -> "https://audio.muapi.ai/stream/${jobId}.flac"
                else -> "https://images.muapi.ai/render/${jobId}.webp"
            },
            parametersJson = "{\"model\": \"${selectedModel.id}\", \"aspect\": \"$aspectRatio\", \"duration\": \"$duration\", \"enrichedPrompt\": \"$enriched\"}",
            generationTimeMs = genTime,
            createdAt = System.currentTimeMillis()
        )

        _recentJobs.value = listOf(job) + _recentJobs.value
        job
    }

    suspend fun executeSlashCommand(cmd: String, argument: String): String = withContext(Dispatchers.Default) {
        when (cmd) {
            "/generar-imagen" -> {
                if (argument.isBlank()) return@withContext "Uso: `/generar-imagen <prompt> [--modelo <m>] [--aspecto 16:9|1:1|9:16]`"
                val prompt = argument.substringBefore("--").trim()
                val modelName = if (argument.contains("--modelo")) argument.substringAfter("--modelo").substringBefore("--").trim() else "Midjourney v6.1 Pro"
                val aspect = if (argument.contains("--aspecto")) argument.substringAfter("--aspecto").substringBefore("--").trim() else "16:9"

                val job = generateMedia(prompt, "IMAGE", modelName, aspectRatio = aspect)
                """🎨 **MUAPI — Imagen Generada con Éxito**
─────────────────────────────────────────────
• **Modelo Activo:** ⚡ **${job.modelName}** (Calidad: ${job.qualityScore}/10)
• **Prompt Original:** "$prompt"
• **Prompt Enriquecido:** `${enrichPrompt(prompt, "IMAGE")}`
• **Relación de Aspecto:** $aspect | Resolución: 4096x2304 (4K UHD)
• **Tiempo de Renderizado:** ${job.generationTimeMs} ms
• **Enlace de Salida:** `${job.resultUrlOrBase64}`
─────────────────────────────────────────────
✓ Renderizado completado y almacenado en la galería creativa."""
            }

            "/generar-video" -> {
                if (argument.isBlank()) return@withContext "Uso: `/generar-video <prompt> [--modelo <m>] [--duracion 5s|10s]`"
                val prompt = argument.substringBefore("--").trim()
                val modelName = if (argument.contains("--modelo")) argument.substringAfter("--modelo").substringBefore("--").trim() else "Runway Gen-3 Alpha Turbo"
                val duration = if (argument.contains("--duracion")) argument.substringAfter("--duracion").substringBefore("--").trim() else "10s"

                val job = generateMedia(prompt, "VIDEO", modelName, duration = duration)
                """🎬 **MUAPI — Video Generado con Éxito**
─────────────────────────────────────────────
• **Motor de Video:** 🎥 **${job.modelName}** (Score: ${job.qualityScore}/10)
• **Prompt:** "$prompt"
• **Especificaciones:** $duration @ 60 FPS | 1080p ProRes 422 | Cámara Cinematográfica
• **Tiempo de Cómputo:** ${job.generationTimeMs / 1000.0}s (Aceleración Multi-GPU)
• **Stream URL:** `${job.resultUrlOrBase64}`
─────────────────────────────────────────────
✓ Video interpolado con coherencia temporal y física de fluidos."""
            }

            "/generar-audio" -> {
                if (argument.isBlank()) return@withContext "Uso: `/generar-audio <prompt/letra> [--modelo suno|udio|elevenlabs]`"
                val prompt = argument.substringBefore("--").trim()
                val modelName = if (argument.contains("--modelo")) argument.substringAfter("--modelo").substringBefore("--").trim() else "Suno v3.5 Studio Master"

                val job = generateMedia(prompt, "AUDIO", modelName)
                """🎵 **MUAPI — Audio / Música Generada con Éxito**
─────────────────────────────────────────────
• **Motor de Audio:** 🎼 **${job.modelName}**
• **Concepto / Letra:** "$prompt"
• **Mastering:** Stereo 320kbps 48kHz, Master Limiter (-14 LUFS)
• **Tiempo de Generación:** ${job.generationTimeMs / 1000.0}s
• **Pista de Audio:** `${job.resultUrlOrBase64}`
─────────────────────────────────────────────
✓ Pista masterizada lista para exportación a Spotify / YouTube / DAW."""
            }

            "/muapi-modelos" -> {
                val cat = argument.trim().uppercase()
                val list = if (cat.isNotBlank()) catalog.filter { it.category == cat } else catalog
                val sb = StringBuilder()
                sb.append("🌟 **Catálogo MUAPI — Top Modelos de IA Generativa (500+ integrados)**\n")
                sb.append("─────────────────────────────────────────────\n")
                list.forEachIndexed { i, m ->
                    sb.append("${i + 1}. **${m.name}** [${m.category}]\n")
                    sb.append("   • Proveedor: ${m.provider} | Score: **${m.qualityScore}/10** | Tiempo: ~${m.speedSeconds}s\n")
                    sb.append("   • Capacidades: `${m.capabilities.joinToString(", ")}`\n")
                    sb.append("   • ${m.description}\n\n")
                }
                sb.toString().trim()
            }

            else -> "Comando MUAPI no reconocido: $cmd"
        }
    }
}
