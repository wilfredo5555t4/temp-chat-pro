package com.example.engine

import com.example.data.local.CreativeFlowItemEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

data class CreativeToolDef(
    val id: String,
    val toolNumber: Int, // 1 to 10
    val name: String,
    val iconName: String,
    val category: String,
    val description: String,
    val presets: List<String>,
    val outputFormat: String
)

/**
 * CREATIVE FLOW — SUITE DE 10 HERRAMIENTAS CREATIVAS PROFESIONALES
 * 1. Video Generator (Text/Image-to-Video con control de cámara)
 * 2. Image Editor (Generative Fill, Inpainting & Outpainting)
 * 3. Type Overlays (Tipografía cinética y animaciones de texto)
 * 4. Storyboard (Director de tomas, ángulos de cámara y shotlist)
 * 5. Shaders (Estudio de fragment shaders GLSL, raymarching, bloom, scanlines)
 * 6. Mockup (Estudio 3D de dispositivos: Smartphones, Laptops, Vallas publicitarias)
 * 7. Grid (Compositor de moodboards dinámicos y cuadrículas aureas)
 * 8. 360 (Generador de panorámicas esféricas equirrectangulares VR)
 * 9. Color LUTs (Gradación de color cinematográfico y curvas tonales)
 * 10. Sound Foley (Sintetizador procedural de efectos sonoros y diseño de audio)
 */
class CreativeFlowEngine {

    val tools: List<CreativeToolDef> = listOf(
        CreativeToolDef("tool-01", 1, "Video Generator", "Videocam", "Video", "Generador de secuencias de video con controles directos de trayectoria de cámara y dinámicas físicas.", listOf("FPV Drone", "Dolly Zoom", "Orbit 360", "Static Cinema"), "MP4 / ProRes 422"),
        CreativeToolDef("tool-02", 2, "Image Editor & Inpainting", "AutoFixHigh", "Imagen", "Relleno generativo, borrado inteligente de objetos, expansión de lienzo y upscaling 4x con IA.", listOf("Smart Eraser", "Generative Expand", "Neural Upscale 4x", "Style Transfer"), "PNG 32-bit / WebP"),
        CreativeToolDef("tool-03", 3, "Type Overlays & Kinetics", "TextFields", "Tipografía", "Superposiciones de texto cinético, efectos de neón cyberpunk, subtítulos flotantes y HUD futurista.", listOf("Cyber Neon", "Minimal Editorial", "Kinetic Bounce", "Sci-Fi HUD"), "SVG / Alpha MOV"),
        CreativeToolDef("tool-04", 4, "Storyboard Director", "Dashboard", "Dirección", "Planificador visual de tomas, desglose de ángulos (Picado, Contrapicado, Plano Holandés) y tiempos de escena.", listOf("Hero Journey (8 Shots)", "Commercial (6 Shots)", "Action Sequence (12 Shots)"), "PDF Shotlist / XML"),
        CreativeToolDef("tool-05", 5, "Shaders & VFX Studio", "BlurOn", "Efectos", "Motor de fragment shaders GLSL con renderizado en tiempo real: Raymarching, Bloom, Glitch CRT, Rayos de Dios.", listOf("CRT Retro Scanlines", "Volumetric Bloom", "Chromatic Aberration", "Matrix Rain", "Liquid Glass"), "GLSL Code / Realtime Preview"),
        CreativeToolDef("tool-06", 6, "Mockup 3D Studio", "PhoneAndroid", "Mockups", "Presentador 3D de aplicaciones y marcas en dispositivos premium con reflejos de estudio realistas.", listOf("iPhone 16 Pro Titanium", "MacBook Pro M4 Space Black", "Urban Billboard 4K", "Glass Packaging"), "PNG High-Res / 3D GLTF"),
        CreativeToolDef("tool-07", 7, "Grid & Moodboard Composer", "GridView", "Diseño", "Compositor automático de tableros de inspiración, paletas de colores armónicas y proporción áurea.", listOf("Golden Ratio Grid", "Brutalist Masonry", "Swiss Minimal Grid", "Radial Color Wheel"), "Interactive Board"),
        CreativeToolDef("tool-08", 8, "360° Spherical Canvas", "PanoramaPhotosphere", "VR/3D", "Generador de entornos panorámicos 360° equirrectangulares para realidad virtual e inmersión espacial.", listOf("Cyberpunk Metropolis 360", "Alien Nebula Skybox", "Minimal Studio Interior", "Ancient Temple 360"), "Equirectangular 8K JPEG"),
        CreativeToolDef("tool-09", 9, "Color Grading & LUT Processor", "Palette", "Color", "Gradación de color cinematográfico con emulaciones de película analógica y estética blockbuster.", listOf("Teal & Orange Blockbuster", "Kodak 5207 Warm 35mm", "Neo-Noir High Contrast", "Cyberpunk Neon Acid", "Faded Vintage Film"), ".CUBE / 3D LUT"),
        CreativeToolDef("tool-10", 10, "Sound FX & Foley Synthesizer", "GraphicEq", "Audio", "Sintetizador procedural de efectos sonoros para UI, risers cinematográficos, impactos y texturas ambientales.", listOf("Sub-Bass Impact Drop", "Futuristic Sci-Fi UI Beeps", "Whoosh Transition Riser", "Cozy Rain & Crackling Fire"), "WAV 24-bit 96kHz")
    )

    private val _projects = MutableStateFlow<List<CreativeFlowItemEntity>>(
        listOf(
            CreativeFlowItemEntity(
                flowId = "cf-01",
                toolType = "SHADERS",
                title = "Cyber CRT & Volumetric Bloom Shader",
                parametersJson = "{\"shader\": \"CRT_Scanlines_Bloom\", \"intensity\": 0.85, \"fps\": 60}",
                outputPreviewDescription = "Fragment shader GLSL con líneas de exploración CRT, distorsión de tubo y aberración cromática calibrada."
            ),
            CreativeFlowItemEntity(
                flowId = "cf-02",
                toolType = "MOCKUP_3D",
                title = "iPhone 16 Pro Titanium — App Hero Mockup",
                parametersJson = "{\"device\": \"iPhone 16 Pro\", \"finish\": \"Desert Titanium\", \"lighting\": \"Studio Softbox\"}",
                outputPreviewDescription = "Mockup 3D flotante con ángulo isométrico a 45 grados y reflejos de luz suave."
            ),
            CreativeFlowItemEntity(
                flowId = "cf-03",
                toolType = "STORYBOARD",
                title = "Cinematic Shotlist — 'El Despertar de la IA'",
                parametersJson = "{\"shots\": 6, \"aspect\": \"2.39:1\", \"camera\": \"Arri Alexa 65\"}",
                outputPreviewDescription = "Guión técnico de 6 planos con indicaciones de foco, iluminación y transiciones."
            )
        )
    )
    val projects: StateFlow<List<CreativeFlowItemEntity>> = _projects.asStateFlow()

    suspend fun executeTool(toolIdOrNumber: String, input: String): String = withContext(Dispatchers.Default) {
        val tool = tools.firstOrNull {
            it.id.equals(toolIdOrNumber, true) ||
            it.toolNumber.toString() == toolIdOrNumber ||
            it.name.contains(toolIdOrNumber, true)
        } ?: tools.first()

        val item = CreativeFlowItemEntity(
            flowId = "cf-" + UUID.randomUUID().toString().take(8),
            toolType = tool.category.uppercase(),
            title = "${tool.name}: ${input.ifBlank { "Proyecto Creativo" }}",
            parametersJson = "{\"preset\": \"${tool.presets.first()}\", \"format\": \"${tool.outputFormat}\", \"input\": \"$input\"}",
            outputPreviewDescription = "Salida procesada en ${tool.name} utilizando el preset '${tool.presets.first()}'.",
            updatedAt = System.currentTimeMillis()
        )

        _projects.value = listOf(item) + _projects.value

        val sb = StringBuilder()
        sb.append("✨ **CREATIVE FLOW — [Herramienta #${tool.toolNumber}: ${tool.name}]**\n")
        sb.append("─────────────────────────────────────────────\n")
        sb.append("• **Categoría:** 🎨 ${tool.category}\n")
        sb.append("• **Entrada:** \"${input.ifBlank { "Configuración por defecto" }}\"\n")
        sb.append("• **Preset Activo:** `${tool.presets.first()}`\n")
        sb.append("• **Formato de Exportación:** `${tool.outputFormat}`\n")
        sb.append("• **Descripción Técnica:** ${tool.description}\n")
        sb.append("─────────────────────────────────────────────\n")
        sb.append("🎛️ **Presets Disponibles en esta Herramienta:**\n")
        tool.presets.forEach { p -> sb.append("  • `$p`\n") }
        sb.append("\n✓ Proyecto guardado en la biblioteca de Creative Flow con ID `${item.flowId}`.")
        sb.toString().trim()
    }

    suspend fun executeSlashCommand(cmd: String, argument: String): String = withContext(Dispatchers.Default) {
        when (cmd) {
            "/creative-tool" -> {
                if (argument.isBlank()) {
                    val sb = StringBuilder()
                    sb.append("🎨 **CREATIVE FLOW — Suite de 10 Herramientas Pro**\n")
                    sb.append("─────────────────────────────────────────────\n")
                    tools.forEach { t ->
                        sb.append("**${t.toolNumber}. ${t.name}** [${t.category}]\n")
                        sb.append("   • ${t.description}\n")
                        sb.append("   • Presets: `${t.presets.joinToString(", ")}`\n\n")
                    }
                    sb.append("Uso: `/creative-tool <1..10> <parámetros_o_idea>`")
                    sb.toString().trim()
                } else {
                    val firstPart = argument.substringBefore(" ").trim()
                    val rest = argument.substringAfter(" ", "").trim()
                    executeTool(firstPart, rest)
                }
            }

            "/shader" -> {
                val shaderName = argument.ifBlank { "CRT Retro Scanlines + Volumetric Bloom" }
                executeTool("5", shaderName)
            }

            "/mockup" -> {
                val mockupName = argument.ifBlank { "iPhone 16 Pro Titanium" }
                executeTool("6", mockupName)
            }

            "/storyboard" -> {
                val topic = argument.ifBlank { "Secuencia de Acción Espacial" }
                executeTool("4", topic)
            }

            "/lut" -> {
                val lutName = argument.ifBlank { "Teal & Orange Blockbuster" }
                executeTool("9", lutName)
            }

            else -> "Comando Creative Flow no reconocido: $cmd"
        }
    }
}
