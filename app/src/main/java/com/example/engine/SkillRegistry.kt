package com.example.engine

data class SkillDefinition(
    val code: String, // e.g. "@Orca", "@read"
    val name: String,
    val category: String, // Orchestrator, RAG, Web, Geo, Deploy, Game, Voice, Code, Swarm, Automation, Reader
    val description: String,
    val sourceRepo: String,
    val examplePrompt: String
)

object SkillRegistry {
    val defaultSkills = listOf(
        SkillDefinition(
            code = "@read",
            name = "Lector Universal (Turbo + Morphik + LangExtract)",
            category = "Reader",
            description = "Flujo completo de 5 etapas: OmniParse, PDF-Inspector (text/scanned), LangExtract grounding (0% alucinación), Morphik vector store y Triple Validación con fuentes verificables.",
            sourceRepo = "imperial/universal-reader-engine",
            examplePrompt = "/leer /docs/Imperial_Speed_Engine_Spec.pdf"
        ),
        SkillDefinition(
            code = "@computer",
            name = "SAI Computer Use",
            category = "Automation",
            description = "Control autónomo de interfaz gráfica: screenshot(), click(x, y), type_text(text), navigate(url) con Approval Gate de seguridad.",
            sourceRepo = "github.com/anthropics/anthropic-quickstarts/computer-use-demo",
            examplePrompt = "@computer screenshot y navegar a https://github.com"
        ),
        SkillDefinition(
            code = "/specify",
            name = "Spec Kit - Specification Engine",
            category = "Orchestrator",
            description = "Pipeline guiado por especificaciones: /specify, /plan, /tasks, /implement para desarrollo modular de software.",
            sourceRepo = "imperial/spec-kit-engine",
            examplePrompt = "/specify Desarrollar un sistema de orquestación de agentes con fallback"
        ),
        SkillDefinition(
            code = "@Orca",
            name = "ORCA Orchestrator",
            category = "Orchestrator",
            description = "Orquestador de agentes de IA con worktrees paralelos, terminal integrado, design mode y anotación de diffs.",
            sourceRepo = "github.com/stablyai/orca",
            examplePrompt = "@Orca crear worktree paralelo para refactorizar el backend"
        ),
        SkillDefinition(
            code = "@Awesome",
            name = "Awesome LLM Apps Hub",
            category = "Swarm",
            description = "100+ aplicaciones de IA preinstaladas: RAG, Voice, Generative UI, MCP, Chat with X y agentes 24/7.",
            sourceRepo = "github.com/Shubhamsaboo/awesome-llm-apps",
            examplePrompt = "@Awesome ejecutar agente multi-agente para síntesis de mercado"
        ),
        SkillDefinition(
            code = "@OpenRouter",
            name = "OpenRouter 100+ Gateway",
            category = "Swarm",
            description = "Puerta de enlace unificada a más de 100 modelos de IA (DeepSeek R1, Llama 3.3, Claude, Gemini, Qwen).",
            sourceRepo = "openrouter.ai/models",
            examplePrompt = "@OpenRouter deepseek/deepseek-r1 resolver problema matemático complejo"
        ),
        SkillDefinition(
            code = "@XAlgo",
            name = "X Algorithm Ranking",
            category = "Orchestrator",
            description = "Pipeline de recomendación con ThunderCache (<0.05ms), Phoenix ANN, Grox Quality, HomeMixer y Engagement Predictor.",
            sourceRepo = "github.com/twitter/the-algorithm",
            examplePrompt = "@XAlgo clasificar candidatos de feed con 21 hidratadores"
        ),
        SkillDefinition(
            code = "@Browser",
            name = "n.eko Virtual Browser",
            category = "Web",
            description = "Navegador virtual colaborativo con WebRTC streaming, control multiusuario y salas de interacción.",
            sourceRepo = "github.com/m1k1o/neko",
            examplePrompt = "@Browser navegar a github.com e inspeccionar pull requests"
        ),
        SkillDefinition(
            code = "@Game",
            name = "Gen2Recomp Game Engine",
            category = "Game",
            description = "Motor de juego nativo, plataforma de modding, Script VM y canvas interactivo de ejecución.",
            sourceRepo = "github.com/UNDERdecoded/Gen2Recomped",
            examplePrompt = "@Game cargar script de modding y ejecutar canvas nativo"
        ),
        SkillDefinition(
            code = "@Geo",
            name = "GeoViewer Pro",
            category = "Geo",
            description = "Visualización de datos geológicos, estratigrafía, mapas vectoriales e informes PDF con aviso legal.",
            sourceRepo = "imperial/geoviewer-pro",
            examplePrompt = "@Geo analizar estratigrafía en coordenadas lat: -12.04, lon: -77.03"
        ),
        SkillDefinition(
            code = "@Deploy",
            name = "Imperial Deploy",
            category = "Deploy",
            description = "Despliegue multi-servidor con un solo clic, monitoreo en tiempo real, Tailscale VPN y rollback instantáneo.",
            sourceRepo = "imperial/imperial-deploy",
            examplePrompt = "@Deploy estado de servidores y ejecutar rollback en nodo-01"
        ),
        SkillDefinition(
            code = "@RAG",
            name = "Universal Knowledge Base",
            category = "RAG",
            description = "Búsqueda semántica en PDF, CSV, repositorios de código y MongoDB/Qdrant vector search.",
            sourceRepo = "imperial/knowledge-rag",
            examplePrompt = "@RAG buscar en documentación del proyecto el esquema del DB"
        ),
        SkillDefinition(
            code = "@Voice",
            name = "AI Voice Engine",
            category = "Voice",
            description = "Síntesis de voz conversacional en tiempo real (STT / TTS) con voces naturales.",
            sourceRepo = "awesome-llm-apps/voice-agent",
            examplePrompt = "@Voice sintetizar audio con voz conversacional"
        ),
        SkillDefinition(
            code = "@Code",
            name = "Sandbox Code Executor",
            category = "Code",
            description = "Generación, formateo y ejecución aislada de código Kotlin, Python, JS y Bash.",
            sourceRepo = "imperial/code-sandbox",
            examplePrompt = "@Code escribir y ejecutar un script de parseo JSON"
        ),
        SkillDefinition(
            code = "@TileKernels",
            name = "Tile Kernels & GPU Hook",
            category = "Infrastructure",
            description = "Optimización GPU para tensores (SM90+ H100/B200) con fallback honesto a llama.cpp cuantizado (4-bit/8-bit).",
            sourceRepo = "imperial/tile-kernels-gpu",
            examplePrompt = "/tile-kernels"
        ),
        SkillDefinition(
            code = "@Lightpanda",
            name = "Lightpanda Headless Browser",
            category = "Web",
            description = "Navegador headless en Rust con fetch, agent y MCP conectado al Crawler 24/7 de bajo consumo.",
            sourceRepo = "github.com/lightpanda-io/browser",
            examplePrompt = "/navegar https://news.ycombinator.com"
        ),
        SkillDefinition(
            code = "@ChromeCDP",
            name = "Chrome DevTools MCP",
            category = "Automation",
            description = "Depuración, inspección de red y métricas Core Web Vitals en Chrome Desktop vía protocolo CDP.",
            sourceRepo = "imperial/chrome-devtools-mcp",
            examplePrompt = "/rendimiento https://google.com"
        ),
        SkillDefinition(
            code = "@WebClaw",
            name = "WebClaw Universal Extractor",
            category = "Web",
            description = "Extracción web completa a Markdown limpio, esquemas JSON para LLMs y crawling con mapa de sitio.",
            sourceRepo = "imperial/webclaw-extractor",
            examplePrompt = "/extraer-web https://kotlinlang.org"
        ),
        SkillDefinition(
            code = "@MapsScrapper",
            name = "Google Maps Scrapper Lead Gen",
            category = "Automation",
            description = "Extracción de negocios con Playwright, limpieza de datos telefónicos/GPS, CSV y rate limiting.",
            sourceRepo = "imperial/maps-lead-scrapper",
            examplePrompt = "/scrape-maps \"restaurantes\" \"Madrid\" 5"
        ),
        SkillDefinition(
            code = "@ROCm",
            name = "ROCm & Virtual GPU Detector",
            category = "Infrastructure",
            description = "Detección de runtime (Android/Linux/KVM/Docker), stack ROCm AMD (/dev/kfd, hipBLAS) y fallback CPU+SIMD.",
            sourceRepo = "imperial/rocm-gpu-detector",
            examplePrompt = "/gpu-estado"
        ),
        SkillDefinition(
            code = "@SystemDesign",
            name = "System Design Interview KB (28 Capítulos)",
            category = "Knowledge",
            description = "Base de conocimiento con 28 capítulos de diseño de sistemas distribuidos, estimación de capacidad y comparador de bases de datos.",
            sourceRepo = "imperial/system-design-kb",
            examplePrompt = "/diseñar-sistema chat en tiempo real"
        ),
        SkillDefinition(
            code = "@Linkwarden",
            name = "Linkwarden Web Preservation",
            category = "Knowledge",
            description = "Preservación web con captura de screenshots, PDF y HTML limpio, lector con anotaciones y etiquetado con IA.",
            sourceRepo = "github.com/linkwarden/linkwarden",
            examplePrompt = "/guardar-enlace https://github.com/donnemartin/system-design-primer Arquitectura"
        ),
        SkillDefinition(
            code = "@SearchAPI",
            name = "Search Engine & Ingestion API",
            category = "Knowledge",
            description = "Endpoints POST /api/v1/ingest y GET /api/v1/search con indexación vectorial Qdrant/Morphik y citas verificadas.",
            sourceRepo = "imperial/search-ingest-engine",
            examplePrompt = "/buscar consistent hashing"
        ),
        SkillDefinition(
            code = "@MUAPI",
            name = "MUAPI Multi-Model Creative",
            category = "Creative",
            description = "Generación de imagen, video y audio con 500+ modelos (Midjourney, Runway Gen-3, Flux.1 Pro, Suno v3.5, Udio 1.5).",
            sourceRepo = "imperial/muapi-creative-engine",
            examplePrompt = "/generar-imagen cyber city neon 8k"
        ),
        SkillDefinition(
            code = "@OpenMontage",
            name = "OpenMontage Video Production",
            category = "Creative",
            description = "Producción de video con 10+ pipelines (explainer, animation, trailer, documentary, podcast visualizer, talking head).",
            sourceRepo = "imperial/open-montage-studio",
            examplePrompt = "/montaje-pipeline explainer Introducción a IA"
        ),
        SkillDefinition(
            code = "@NotebookLM",
            name = "Local-NotebookLM Audio & Podcasts",
            category = "Creative",
            description = "Conversión de PDFs y documentos a podcasts multi-anfitrión, entrevistas de expertos, debates y resúmenes ejecutivos.",
            sourceRepo = "imperial/local-notebooklm",
            examplePrompt = "/podcast Arquitectura Distribuida"
        ),
        SkillDefinition(
            code = "@CreativeFlow",
            name = "Creative Flow 10-Tools Pro",
            category = "Creative",
            description = "Suite de 10 herramientas: Video Gen, Image Inpaint, Type Overlays, Storyboard, Shaders GLSL, Mockup 3D, Grid, 360 VR, LUTs, Sound FX.",
            sourceRepo = "imperial/creative-flow-suite",
            examplePrompt = "/creative-tool 5 GLSL Bloom Shader"
        ),
        SkillDefinition(
            code = "@VibeVoice",
            name = "VibeVoice 60m Recognition & Realtime TTS",
            category = "Voice",
            description = "Reconocimiento de voz de larga duración (hasta 60 min) con diarización de hablantes y síntesis de voz en tiempo real con 12 voces neuronales.",
            sourceRepo = "imperial/vibevoice-engine",
            examplePrompt = "/voz-tiempo-real Hola, bienvenido a Imperial Chat Pro"
        ),
        SkillDefinition(
            code = "@WhatsAppCloser",
            name = "WhatsApp Sales Closer Agent",
            category = "Business",
            description = "Agente de ventas por WhatsApp con 6 fases de cierre, playbook de objeciones, modo borrador por defecto, agenda Google Calendar y CRM.",
            sourceRepo = "imperial/whatsapp-closer-agent",
            examplePrompt = "/whatsapp-start Carlos +525541238890 Fintech Latam Presupuesto"
        ),
        SkillDefinition(
            code = "@lusha",
            name = "Lusha B2B Contact Enrichment",
            category = "Business",
            description = "Enriquecimiento instantáneo de leads B2B con email directo verificado, celular directo, LinkedIn, tamaño de empresa, ARR y señales de compra.",
            sourceRepo = "imperial/lusha-b2b-enricher",
            examplePrompt = "/lusha Rodrigo San Martín mercadotech.io"
        ),
        SkillDefinition(
            code = "@n8n",
            name = "n8n Workflow Automation Studio",
            category = "Business",
            description = "Orquestador visual y de código de workflows multi-nodo para integrar WhatsApp, CRM, Lusha, Slack, Webhooks y alertas homelab.",
            sourceRepo = "imperial/n8n-orchestrator",
            examplePrompt = "/n8n ejecutar n8n-wf-01"
        ),
        SkillDefinition(
            code = "@HLBuilder",
            name = "HLBuilder Homelab Infrastructure Planner",
            category = "Infrastructure",
            description = "Planificador integral de homelab: canvas de red, gestión de VLANs/IPs, catálogo de hardware en 3 niveles (Starter/Prosumer/Enterprise) y BOM de compras.",
            sourceRepo = "imperial/hlbuilder-homelab-engine",
            examplePrompt = "/hlbuilder-plan 2 Proxmox HA Cluster + ZFS"
        )
    )
}
