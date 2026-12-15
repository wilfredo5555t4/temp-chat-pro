package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val selectedModel: String = "Gemini 3.5 Flash",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val sender: String, // "user" | "ai" | "system" | "agent_orca"
    val content: String,
    val modelUsed: String = "Gemini 3.5 Flash",
    val skillsTriggered: String = "", // Comma-separated or JSON list
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false
)

@Entity(tableName = "skill_registry")
data class SkillEntity(
    @PrimaryKey val skillCode: String, // e.g. "@Orca", "@Geo", "@read"
    val name: String,
    val category: String, // Orchestrator, RAG, Web, Geo, Deploy, Game, Voice, Code, Reader
    val description: String,
    val sourceRepo: String, // e.g., "github.com/stablyai/orca"
    val isEnabled: Boolean = true,
    val executionCount: Int = 0
)

@Entity(tableName = "knowledge_docs")
data class KnowledgeDocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val docType: String, // "PDF", "CSV", "CODE", "WEB"
    val contentSnippet: String,
    val chunkCount: Int,
    val vectorDimension: Int = 768,
    val indexedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "indexed_documents")
data class IndexedDocumentEntity(
    @PrimaryKey val docId: String,
    val fileName: String,
    val filePath: String = "",
    val classification: String, // "text_based" | "scanned"
    val sizeBytes: Long,
    val sizeMb: Double,
    val pageCount: Int,
    val ocrApplied: Boolean,
    val chunksCount: Int,
    val factsCount: Int,
    val validationLevel: Int = 3, // 1: Format, 2: Indexing, 3: Quality
    val status: String = "VERIFIED_INDEXED",
    val morphikUri: String = "",
    val indexedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "extracted_facts")
data class ExtractedFactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val docId: String,
    val factIdentifier: String,
    val entityName: String,
    val extractedValue: String,
    val sourceDocument: String,
    val exactQuote: String,
    val location: String,
    val confidenceScore: Double = 0.99,
    val isVerified: Boolean = true
)

@Entity(tableName = "agent_worktrees")
data class AgentWorktreeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentName: String, // e.g., "Orca-Code-Refactor-1"
    val branchName: String, // "worktree/feature-mcp"
    val status: String, // "IDLE", "RUNNING", "PAUSED", "MERGED"
    val terminalOutput: String,
    val diffAnnotation: String,
    val lastActive: Long = System.currentTimeMillis()
)

@Entity(tableName = "server_nodes")
data class ServerNodeEntity(
    @PrimaryKey val nodeId: String, // "node-us-east-1"
    val name: String, // "Imperial Cloud Primary"
    val hostIp: String,
    val status: String, // "HEALTHY", "DEGRADED", "OFFLINE"
    val cpuPercent: Int,
    val ramPercent: Int,
    val activeContainers: String, // "Ollama, Postgres, Qdrant, FastAPI"
    val tailscaleConnected: Boolean = true
)

@Entity(tableName = "api_providers")
data class ApiProviderEntity(
    @PrimaryKey val providerId: String, // "imperial", "qwen", "gemini", "openai", "anthropic", "ollama", "morphik", "langextract"
    val name: String,
    val url: String = "",
    val apiKey: String = "",
    val model: String = "",
    val priority: Int = 1,
    val isEnabled: Boolean = false,
    val status: String = "unconfigured", // "connected", "testing", "error", "unconfigured"
    val lastTest: String = "",
    val latencyMs: Long = 0L,
    val enableThinking: Boolean = false,
    val reasoningEffort: String = "medium" // "xhigh", "medium", "low"
)

@Entity(tableName = "linkwarden_bookmarks")
data class LinkwardenBookmarkEntity(
    @PrimaryKey val id: String,
    val url: String,
    val title: String,
    val description: String = "",
    val collection: String = "General",
    val tags: String = "web, preservación", // Comma-separated
    val hasScreenshot: Boolean = true,
    val hasPdfArchive: Boolean = true,
    val hasHtmlArchive: Boolean = true,
    val contentReadableText: String = "",
    val annotationsJson: String = "[]",
    val aiSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "system_design_chapters")
data class SystemDesignChapterEntity(
    @PrimaryKey val chapterId: Int, // 1 to 28
    val title: String,
    val category: String, // "Fundamentos", "Alta Escala", "Bases de Datos", "Sistemas Distribuidos"
    val keyPatterns: String,
    val capacityFormula: String,
    val tradeOffs: String,
    val fullSummary: String
)

@Entity(tableName = "ingested_knowledge_items")
data class IngestedItemEntity(
    @PrimaryKey val itemId: String,
    val sourceUrlOrPath: String,
    val title: String,
    val contentType: String, // "URL", "PDF", "DOCUMENT", "TEXT"
    val vectorDb: String = "Qdrant / Morphik",
    val chunkCount: Int = 1,
    val tokensCount: Int = 0,
    val status: String = "INDEXED", // "INDEXED", "INGESTING", "ERROR"
    val ingestedAt: Long = System.currentTimeMillis(),
    val autoCrawled: Boolean = false
)

@Entity(tableName = "muapi_jobs")
data class MuApiJobEntity(
    @PrimaryKey val jobId: String,
    val prompt: String,
    val mediaType: String, // "IMAGE", "VIDEO", "AUDIO"
    val modelName: String, // "Midjourney v6.1", "Runway Gen-3", "Flux.1 Pro", "Suno v3.5", etc.
    val status: String = "COMPLETED", // "COMPLETED", "PROCESSING", "QUEUED", "ERROR"
    val qualityScore: Double = 9.8,
    val resultUrlOrBase64: String = "",
    val parametersJson: String = "{}",
    val generationTimeMs: Long = 1850L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "open_montage_projects")
data class OpenMontageProjectEntity(
    @PrimaryKey val projectId: String,
    val title: String,
    val pipelineType: String, // "explainer", "animation", "trailer", "documentary", "podcast", "talking_head", etc.
    val script: String,
    val sceneCount: Int,
    val primaryModelProvider: String, // "Runway Gen-3", "Kling 1.5", "Hailuo", "Sora Turbo"
    val providerScore: Double = 9.6,
    val scenesBreakdownJson: String = "[]",
    val audioTrackType: String = "Voiceover + Cinematic Ambient",
    val status: String = "RENDERED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notebook_lm_podcasts")
data class NotebookLmPodcastEntity(
    @PrimaryKey val podcastId: String,
    val sourceTitle: String,
    val format: String, // "podcast", "entrevista", "debate", "resumen"
    val durationMinutes: Int = 12,
    val hostsDescription: String = "Dúo Dinámico (Host A: Analista & Host B: Divulgador)",
    val transcriptDialogueJson: String = "[]",
    val summaryBulletsJson: String = "[]",
    val audioDurationSeconds: Int = 720,
    val status: String = "READY",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creative_flow_projects")
data class CreativeFlowItemEntity(
    @PrimaryKey val flowId: String,
    val toolType: String, // "VIDEO_GEN", "IMAGE_EDITOR", "TYPE_OVERLAY", "STORYBOARD", "SHADERS", "MOCKUP_3D", "GRID_COMPOSER", "PANORAMA_360", "COLOR_LUT", "SOUND_FOLEY"
    val title: String,
    val parametersJson: String = "{}",
    val outputPreviewDescription: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vibevoice_sessions")
data class VibeVoiceSessionEntity(
    @PrimaryKey val sessionId: String,
    val title: String,
    val sessionType: String, // "TRANSCRIPTION_LONG", "TTS_STREAM", "VOICE_CLONE"
    val durationSeconds: Long = 0L,
    val speakerCount: Int = 2,
    val wordCount: Int = 0,
    val transcriptText: String = "",
    val voiceName: String = "Alba (Español Neutro)",
    val emotion: String = "Conversacional Natural",
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 10. BUSINESS & SALES ENTERPRISE ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "whatsapp_leads")
data class WhatsAppLeadEntity(
    @PrimaryKey val leadId: String,
    val contactName: String,
    val phoneNumber: String,
    val stage: String = "1_GREETING", // 1_GREETING, 2_PAIN_DISCOVERY, 3_PITCH_VALUE, 4_OBJECTION_HANDLING, 5_CALENDAR_BOOKING, 6_CLOSED_WON, 6_CLOSED_LOST
    val company: String = "",
    val detectedPain: String = "",
    val activeObjection: String = "", // "PRECIO", "TIEMPO", "AUTORIDAD", "COMPETENCIA", "COMPLEJIDAD", "NINGUNA"
    val lastMessageText: String = "",
    val lastMessageDirection: String = "INBOUND", // INBOUND, OUTBOUND
    val draftModeEnabled: Boolean = true,
    val pendingDraftMessage: String = "",
    val calendarEventScheduled: String = "", // e.g. "2026-08-20 16:00 UTC - Demo Pro"
    val dealValueUsd: Double = 2500.0,
    val crmStatus: String = "SYNCED",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lusha_contacts")
data class LushaContactEntity(
    @PrimaryKey val contactId: String,
    val fullName: String,
    val jobTitle: String,
    val companyName: String,
    val directWorkEmail: String,
    val directPhoneNumber: String,
    val linkedinUrl: String,
    val companyDomain: String,
    val companyEmployeeCount: String,
    val companyAnnualRevenue: String,
    val techStackTags: String, // Comma separated e.g. "AWS, Kubernetes, Salesforce, Postgres"
    val intentScore: Int = 85, // 0..100
    val verifiedStatus: String = "VERIFIED_100%",
    val enrichedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "n8n_workflows")
data class N8nWorkflowEntity(
    @PrimaryKey val workflowId: String,
    val name: String,
    val description: String,
    val triggerType: String, // "WEBHOOK", "SCHEDULE_CRON", "WHATSAPP_EVENT", "LUSHA_ENRICH_EVENT"
    val nodeCount: Int = 5,
    val active: Boolean = true,
    val executionCount: Int = 42,
    val lastStatus: String = "SUCCESS", // "SUCCESS", "RUNNING", "FAILED"
    val workflowJson: String = "{}",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hlbuilder_projects")
data class HlHomelabProjectEntity(
    @PrimaryKey val projectId: String,
    val name: String,
    val tierLevel: String = "TIER_2_PROSUMER", // "TIER_1_BUDGET", "TIER_2_PROSUMER", "TIER_3_ENTERPRISE"
    val subnetCidr: String = "192.168.10.0/24",
    val vlanCount: Int = 4,
    val totalPowerWatts: Int = 185,
    val totalCostUsd: Double = 1420.0,
    val nodeCount: Int = 3,
    val primaryHypervisor: String = "Proxmox VE 8.2 Cluster",
    val storageTopology: String = "TrueNAS SCALE (ZFS Z2 RAID)",
    val networkTopologyJson: String = "{}",
    val billOfMaterialsJson: String = "[]",
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 11. THE ARCHITECT v2.5 ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "architect_blueprints")
data class ArchitectBlueprintEntity(
    @PrimaryKey val blueprintId: String,
    val title: String,
    val projectType: String = "GREENFIELD", // "GREENFIELD", "BROWNFIELD", "QUICK"
    val currentPhase: String = "1_DISCOVERY", // 1_DISCOVERY, 2_DESIGN, 3_IMPLEMENTATION, 4_STABILIZATION
    val gate1SignedOff: Boolean = false, // Gate 1: Architecture Sign-Off
    val gate2SignedOff: Boolean = false, // Gate 2: Production Readiness
    val contractStatus: String = "DO", // "DO", "DONE", "VERIFY", "CHECKPOINT"
    val shapesCount: Int = 14,
    val sectionsJson: String = "{}", // Stores the 20 structured sections
    val auditScore: Int = 98,
    val lastCheckpointSummary: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 12. GITHUB ULTIMATE ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "github_repositories")
data class GithubRepoEntity(
    @PrimaryKey val repoId: String, // e.g. "owner/repo"
    val name: String,
    val owner: String,
    val description: String,
    val defaultBranch: String = "main",
    val starsCount: Int = 1420,
    val forksCount: Int = 188,
    val openIssuesCount: Int = 12,
    val gitingestSummary: String = "",
    val activeBranches: String = "main, develop, feat/mcp-server, fix/auth-token",
    val secretKeysCount: Int = 4,
    val isPrivate: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "github_pull_requests")
data class GithubPrEntity(
    @PrimaryKey val prId: String, // e.g. "PR-104"
    val repoId: String,
    val title: String,
    val author: String,
    val sourceBranch: String,
    val targetBranch: String = "main",
    val status: String = "OPEN", // "OPEN", "MERGED", "CLOSED", "DRAFT"
    val diffStats: String = "+142 -18 lines (4 files)",
    val reviewCommentsCount: Int = 3,
    val ciStatus: String = "PASSING", // "PASSING", "RUNNING", "FAILED"
    val requiresApproval: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "github_workflows")
data class GithubWorkflowEntity(
    @PrimaryKey val workflowId: String,
    val repoId: String,
    val name: String,
    val triggerEvent: String = "push",
    val status: String = "SUCCESS", // "SUCCESS", "RUNNING", "FAILED"
    val durationSeconds: Int = 45,
    val lastRunTime: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 13. UTIM CLI ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "utim_snapshots")
data class UtimSnapshotEntity(
    @PrimaryKey val snapshotId: String,
    val title: String,
    val description: String,
    val commitHash: String,
    val filesChangedCount: Int,
    val totalAstNodesModified: Int,
    val chromaDbIndexHash: String,
    val isRollbackPoint: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "utim_subagents")
data class UtimSubagentEntity(
    @PrimaryKey val agentId: String,
    val role: String, // "RESEARCHER", "ARCHITECT", "IMPLEMENTER", "TEST_RUNNER", "SECURITY_AUDITOR"
    val status: String = "IDLE", // "IDLE", "RUNNING", "COMPLETED", "FAILED"
    val currentTask: String = "",
    val assignedWorktree: String = "",
    val tokenUsage: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 14. CODEX LINUX ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "codex_linux_worktrees")
data class CodexLinuxWorktreeEntity(
    @PrimaryKey val worktreeId: String,
    val path: String,
    val branch: String,
    val assignedAgent: String,
    val sandboxMode: String = "BUBBLEWRAP_BWRAP", // "BUBBLEWRAP_BWRAP", "UNSHARE_CGROUPS", "SECCOMP_STRICT"
    val diffOverview: String = "",
    val isolationStatus: String = "ISOLATED_RO_ROOTFS",
    val lastSyncTime: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 15. OPENSANDBOX ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "opensandbox_instances")
data class OpenSandboxInstanceEntity(
    @PrimaryKey val sandboxId: String,
    val name: String,
    val runtimeType: String = "DOCKER_CONTAINER", // "DOCKER_CONTAINER", "KUBERNETES_MICROVM", "WASM_EDGE", "BUBBLEWRAP"
    val status: String = "RUNNING", // "RUNNING", "IDLE", "TERMINATED", "ERROR"
    val memoryLimitMb: Int = 512,
    val cpuLimitCores: Double = 1.0,
    val networkIsolated: Boolean = true,
    val lastCommand: String = "",
    val stdoutLog: String = "",
    val stderrLog: String = "",
    val executionDurationMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 16. 6-REPO AGENTIC & MEMORY ENTITIES (AutoGen, LangGraph, Mem0, Letta, DSPy, TinyTroupe)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "framework_agents")
data class FrameworkAgentEntity(
    @PrimaryKey val agentId: String,
    val framework: String, // "AUTOGEN", "LANGGRAPH", "MEM0", "LETTA", "DSPY", "TINYTROUPE"
    val name: String,
    val personaRole: String,
    val systemState: String = "IDLE",
    val memoryBlocksJson: String = "{}",
    val teleprompterOptimized: Boolean = false,
    val promptScore: Double = 0.94,
    val executionGraphSvg: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "framework_memories")
data class FrameworkMemoryEntity(
    @PrimaryKey val memoryId: String,
    val framework: String, // "MEM0", "LETTA", "AUTOGEN"
    val memoryType: String = "CORE", // "CORE", "ARCHIVAL", "RECALL", "SEMANTIC_ASSOC"
    val key: String,
    val value: String,
    val relevanceScore: Double = 0.98,
    val updatedTimestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 17. PENECHO SMART VISUAL CANVAS ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "penecho_canvases")
data class PenechoCanvasEntity(
    @PrimaryKey val canvasId: String,
    val title: String,
    val strokeCount: Int = 0,
    val equationsCount: Int = 0,
    val diagramsCount: Int = 0,
    val thumbnailSvg: String = "",
    val exportFormatsSupported: String = "PNG, SVG, MERMAID, JSON",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "penecho_elements")
data class PenechoElementEntity(
    @PrimaryKey val elementId: String,
    val canvasId: String,
    val elementType: String, // "STROKE", "LATEX_EQUATION", "MERMAID_DIAGRAM", "ASCII_BOX", "SHAPE"
    val contentData: String, // SVG path, LaTeX source, or Mermaid code
    val posX: Float = 0f,
    val posY: Float = 0f,
    val colorHex: String = "#3B82F6",
    val strokeWidth: Float = 3f,
    val zIndex: Int = 0
)

// ─────────────────────────────────────────────────────────────
// 18. IMPERIAL KNOWLEDGE VAULT ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "vault_documents")
data class VaultDocumentEntity(
    @PrimaryKey val vaultId: String,
    val title: String,
    val category: String, // "SYSTEM_DESIGN", "CODE_SNIPPET", "ARCHITECTURE", "PROMPT", "DOCS"
    val rawContent: String,
    val aiSummary: String = "",
    val generatedCode: String = "",
    val targetLanguage: String = "Kotlin",
    val validationStatus: String = "VALIDATED_CLEAN", // "VALIDATED_CLEAN", "WARNINGS_FOUND", "PENDING"
    val qualityScore: Double = 0.99,
    val tags: String = "vault, ai, verified",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 19. IMPERIAL MASTER KEYBOARD & INTENTS ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "keyboard_macros")
data class KeyboardMacroEntity(
    @PrimaryKey val macroId: String,
    val name: String,
    val triggerKey: String, // e.g. "@c4", "@grpc", "@bwrap", "@fix"
    val snippetCode: String,
    val category: String, // "KOTLIN", "PYTHON", "RUST", "DOCKER", "PROMPT", "MCP"
    val targetCommand: String = "",
    val isSystemDefault: Boolean = true,
    val usageCount: Int = 0
)

@Entity(tableName = "keyboard_intent_events")
data class KeyboardIntentEventEntity(
    @PrimaryKey val eventId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val intentType: String, // "SEND_TO_CHAT", "RUN_COMMAND", "EXPORT_CODE", "MACRO_TRIGGER"
    val sourceModule: String,
    val payloadJson: String,
    val isExecuted: Boolean = true
)

// ─────────────────────────────────────────────────────────────
// 20. SEARCH OS TOTAL SEARCH & INGESTION ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "search_os_documents")
data class SearchOsDocumentEntity(
    @PrimaryKey val docId: String,
    val sourceUrlOrPath: String,
    val title: String,
    val contentSnippet: String,
    val docType: String, // "LOCAL_FILE", "WEB_API", "DOCUMENTATION", "CODE_INDEX", "TELEMETRY"
    val ingestionStatus: String = "INDEXED", // "INDEXED", "INGESTING", "FAILED"
    val embeddingSummary: String = "Vector-1536-Normalized",
    val ingestedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 21. GROK CLI PROVIDER ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "grok_sessions")
data class GrokSessionEntity(
    @PrimaryKey val sessionId: String,
    val modelVersion: String = "Grok 3 (xAI)", // "Grok 3", "Grok 3 Reasoning", "Grok Mini", "Grok Agent"
    val mode: String = "CLI", // "CLI", "AGENT_AUTONOMOUS"
    val systemPrompt: String = "High-velocity truth-seeking real-time reasoning engine",
    val lastResponse: String = "",
    val totalTokensUsed: Long = 12450L,
    val isRealtimeThinking: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 22. CHATLLM CONCEPTO VIBE CODING & ALWAYS-ON AGENTS
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "chatllm_apps")
data class ChatLlmAppEntity(
    @PrimaryKey val appId: String,
    val appName: String,
    val vibePrompt: String,
    val targetStack: String, // "Compose Multiplatform", "Next.js 15 FullStack", "FastAPI + ROCm", "Actix-Web Rust"
    val routeChain: String, // "Gemini 3.5 Flash ➔ DeepSeek R1 ➔ Grok 3 Reasoning"
    val generatedCodeSnippet: String = "",
    val status: String = "GENERATED", // "GENERATED", "DEPLOYED_SANDBOX", "ALWAYS_ON"
    val activeAgentsCount: Int = 3,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chatllm_always_on_agents")
data class ChatLlmAlwaysOnAgentEntity(
    @PrimaryKey val agentId: String,
    val name: String,
    val triggerRule: String,
    val assignedModel: String,
    val state: String = "MONITORING", // "IDLE", "MONITORING", "ACTIVE", "RESPONDING"
    val lastHeartbeat: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 23. QR & ULTRA-SPEED OCR EXTRACTION ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "qr_ocr_scans")
data class QrOcrScanEntity(
    @PrimaryKey val scanId: String,
    val scanType: String, // "QR_CODE", "BARCODE_128", "FAST_OCR", "PARALLEL_BATCH"
    val rawPayload: String,
    val parsedJson: String = "{}",
    val confidenceScore: Double = 0.998,
    val processingDurationMs: Long = 12L,
    val scannedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 24. DEEPSEEK HARNESS PLATFORM (ALL-IN-PLUGINS ARCHITECTURE)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "deepseek_harness_plugins")
data class DeepSeekHarnessPluginEntity(
    @PrimaryKey val pluginId: String,
    val name: String,
    val pluginType: String, // "SKILL", "MODEL", "TOOL", "CONNECTOR", "AGENT"
    val version: String = "1.0.0",
    val author: String = "DeepSeek Harness MIT",
    val description: String,
    val isEnabled: Boolean = true,
    val hookPoints: String = "BEFORE_PROMPT,ON_EXECUTE,AFTER_RESPONSE",
    val configJson: String = "{}",
    val executionCount: Long = 0L,
    val installedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deepseek_harness_flows")
data class DeepSeekHarnessFlowEntity(
    @PrimaryKey val flowId: String,
    val name: String,
    val description: String,
    val triggerType: String = "MANUAL", // "MANUAL", "EVENT", "SCHEDULE", "CHAT_INTENT"
    val nodesJson: String = "[]",
    val edgesJson: String = "[]",
    val orchestrationEngine: String = "DEEPSEEK_HARNESS_ORCHESTRATOR", // AutoGen + LangGraph + UTIM + OpenSandbox
    val status: String = "READY", // "READY", "RUNNING", "COMPLETED", "FAILED"
    val lastRunTimestamp: Long = System.currentTimeMillis(),
    val executionSummary: String = ""
)

@Entity(tableName = "deepseek_webui_sessions")
data class DeepSeekWebUiSessionEntity(
    @PrimaryKey val sessionId: String,
    val port: Int = 8080,
    val host: String = "127.0.0.1",
    val status: String = "ONLINE_ACTIVE", // "ONLINE_ACTIVE", "STANDBY", "PAUSED"
    val activeWebsocketClients: Int = 3,
    val totalRequestsServed: Long = 1420L,
    val lastActivityAt: Long = System.currentTimeMillis(),
    val dashboardRoute: String = "http://127.0.0.1:8080/deepseek-harness"
)

@Entity(tableName = "deepseek_harness_executions")
data class DeepSeekHarnessExecutionEntity(
    @PrimaryKey val executionId: String,
    val flowOrPluginId: String,
    val targetModel: String = "DeepSeek R1 (671B CoT Reasoning)",
    val orchestratorsInvolved: String = "AutoGen + LangGraph + UTIM + OpenSandbox",
    val inputPrompt: String,
    val outputResult: String,
    val durationMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 25. IMPERIAL SPEED ENGINE — GIGABYTE SEARCH & EXTRACTION
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "speed_search_jobs")
data class SpeedSearchJobEntity(
    @PrimaryKey val jobId: String,
    val filePath: String,
    val fileSizeMb: Double,
    val pattern: String,
    val chunkSizeMb: Int = 32, // 16 or 32 MB blocks (no mmap >100MB)
    val totalMatches: Long,
    val extractedLinesCount: Int,
    val durationMs: Long,
    val throughputGbps: Double, // Real sustained processing rate
    val exportFormat: String, // "CSV", "JSON", "MARKDOWN"
    val exportedDataSnippet: String,
    val accelerationMode: String = "OpenMP Threads + ARM NEON/AVX2 SIMD + 64B Aligned",
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 26. IMPERIAL REAL KNOWLEDGE BASE (TERMUX 80 ENTRIES & QDRANT/MORPHIK)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "imperial_knowledge_entries")
data class ImperialKnowledgeEntryEntity(
    @PrimaryKey val id: String, // e.g. "KNOW-001"
    val title: String,
    val category: String, // e.g. "ARQUITECTURA_KERNEL", "ROCM_GPU", "QDRANT_VECTOR_RAG", etc.
    val content: String,
    val tags: String, // Comma separated tags
    val codeSnippet: String = "",
    val qdrantCollection: String = "qdrant_imperial_knowledge",
    val qdrantPointId: String = "",
    val morphikGraphUri: String = "",
    val vectorDimension: Int = 1536,
    val qualityScore: Double = 0.99,
    val termuxOriginPath: String = "base_conocimiento_imperial_final.json",
    val contentHash: String = "", // Used for strict deduplication
    val accessCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imperial_knowledge_topics")
data class ImperialKnowledgeTopicEntity(
    @PrimaryKey val topicKey: String,
    val displayName: String,
    val entryCount: Int,
    val iconName: String,
    val description: String,
    val lastIndexedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 27. IMPERIAL 80 TECHNICAL BOOKS CATALOG (libros_80_exactos.json)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "imperial_technical_books")
data class ImperialBookEntryEntity(
    @PrimaryKey val id: String, // e.g. "BOOK-001"
    val title: String,
    val author: String,
    val year: Int,
    val category: String, // e.g. "SYSTEM_DESIGN", "CLEAN_CODE", "DISTRIBUTED_SYSTEMS", "ALGORITHMS", "DEV_OPS", etc.
    val description: String,
    val isbn: String = "",
    val editorial: String = "",
    val keyTakeaway: String = "",
    val tags: String = "",
    val qdrantCollection: String = "qdrant_imperial_books",
    val qdrantPointId: String = "",
    val morphikGraphUri: String = "",
    val vectorDimension: Int = 1536,
    val qualityScore: Double = 0.99,
    val contentHash: String = "",
    val accessCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 28. NEKI DISTRIBUTED DATA TOPOLOGY (PlanetScale style for PostgreSQL)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "neki_topology_configs")
data class DistributedTopologyConfigEntity(
    @PrimaryKey val configId: String = "top_default_pg",
    val clusterName: String = "imperial-pg-distributed-mesh",
    val status: String = "ACTIVE_CONNECTED", // "DORMANT_LOCAL", "ACTIVE_CONNECTED", "REBALANCING"
    val isRealClusterConnected: Boolean = true,
    val targetEngine: String = "PostgreSQL 16 Enterprise Sharded",
    val globalTopologyJson: String,
    val shardCount: Int = 16,
    val activeShardGroupsCount: Int = 4,
    val qdrantDistributedCollection: String = "qdrant_sharded_pg_vectors",
    val morphikRelationalMesh: String = "morphik_distributed_graph_v1",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "neki_shard_groups")
data class ShardGroupEntity(
    @PrimaryKey val shardGroupId: String, // e.g. "sg_0000_3fff"
    val clusterId: String = "imperial-pg-distributed-mesh",
    val databaseName: String = "imperial_enterprise_db",
    val schemaName: String = "public",
    val hexRangeStart: String = "0000",
    val hexRangeEnd: String = "3FFF",
    val primaryHost: String, // e.g. "pg-node-01.us-east.internal:5432"
    val replicaHostsJson: String, // e.g. '["pg-node-01-r1.us-east.internal:5432", "pg-node-01-r2.eu-central.internal:5432"]'
    val status: String = "HEALTHY_ONLINE", // "HEALTHY_ONLINE", "REPLICATING", "SPLITTING"
    val totalRecords: Long = 1450000L,
    val storageBytesMb: Double = 3450.5,
    val qpsThroughput: Double = 4250.0,
    val replicationLagMs: Long = 2L,
    val qdrantVectorPointCount: Int = 1450000,
    val morphikNodesCount: Int = 38000
)

@Entity(tableName = "neki_table_topologies")
data class TableTopologyEntity(
    @PrimaryKey val tableKey: String, // e.g. "imperial_enterprise_db.public.users"
    val clusterName: String = "imperial-pg-distributed-mesh",
    val databaseName: String = "imperial_enterprise_db",
    val schemaName: String = "public",
    val tableName: String,
    val shardKeyColumn: String, // e.g. "user_id", "tenant_id", "created_at"
    val shardStrategy: String, // "HASH_XXHASH64", "MODULO", "RANGE"
    val isColocated: Boolean = true,
    val colocationGroup: String = "core_identity_group",
    val vectorBindingColumn: String = "embedding_1536",
    val qdrantSyncEnabled: Boolean = true,
    val morphikGraphSyncEnabled: Boolean = true,
    val activeShardsCount: Int = 4,
    val status: String = "PRODUCTION_READY",
    val ddlDefinition: String = ""
)

@Entity(tableName = "neki_migration_jobs")
data class LiveMigrationJobEntity(
    @PrimaryKey val jobId: String,
    val tableName: String,
    val sourceStrategy: String,
    val targetStrategy: String,
    val targetShardCount: Int,
    val status: String, // "PLANNING", "DUAL_WRITING", "BACKFILLING", "CUTOVER_VALIDATED", "COMPLETED"
    val progressPct: Int,
    val recordsCopied: Long,
    val totalRecords: Long,
    val errorCount: Long = 0L,
    val dualWriteLagMs: Long = 1L,
    val logsSummary: String,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

// ─────────────────────────────────────────────────────────────
// 29. GITHUB ACTIONS SECURITY AUDITOR (github_workflows_security)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "gh_workflow_audits")
data class GithubWorkflowAuditEntity(
    @PrimaryKey val id: String,
    val workflowPath: String, // e.g. ".github/workflows/ci.yml"
    val workflowName: String,
    val contentRaw: String,
    val riskScore: Int, // 0 to 100
    val riskLevel: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW", "SECURE"
    val issuesFoundCount: Int,
    val hasInjectionVulnerability: Boolean = false,
    val hasUntrustedPullRequestTarget: Boolean = false,
    val hasSecretExposure: Boolean = false,
    val hasExcessivePermissions: Boolean = false,
    val auditedAt: Long = System.currentTimeMillis(),
    val sanitizedYamlSuggestion: String = ""
)

@Entity(tableName = "gh_security_issues")
data class WorkflowSecurityIssueEntity(
    @PrimaryKey val issueId: String,
    val workflowId: String,
    val issueType: String, // "COMMAND_INJECTION", "UNTRUSTED_PR_TARGET", "EXPOSED_SECRET", "EXCESSIVE_PERMISSIONS", "UNPINNED_ACTION"
    val severity: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val lineNumber: Int,
    val codeSnippet: String,
    val description: String,
    val remediation: String,
    val suggestedEnvReplacement: String = "",
    val suggestedPermissionsBlock: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// CHUCHU (LIBGHOSTTY) REMOTE SSH TERMINAL ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "ssh_profiles")
data class SshProfileEntity(
    @PrimaryKey val id: String,
    val name: String, // e.g. "Imperial AI Server"
    val host: String, // e.g. "imperial-ai-cluster-01.internal.ts.net"
    val port: Int = 22,
    val username: String = "imperial",
    val authType: String = "KEY", // "PASSWORD", "KEY", "TAILSCALE"
    val encryptedPassword: String = "",
    val keyId: String = "", // Links to SshKeyEntity
    val isTailscaleSsh: Boolean = false,
    val terminalType: String = "xterm-ghostty",
    val defaultDirectory: String = "/home/imperial",
    val isFavorite: Boolean = false,
    val lastConnectedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ssh_keys")
data class SshKeyEntity(
    @PrimaryKey val id: String,
    val keyName: String,
    val keyType: String = "ED25519", // "ED25519", "RSA_4096", "ECDSA"
    val publicKey: String,
    val encryptedPrivateKey: String,
    val fingerprint: String,
    val comment: String = "imperial@chuchu-ghostty",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ssh_session_logs")
data class SshSessionLogEntity(
    @PrimaryKey val sessionId: String,
    val profileId: String,
    val profileName: String,
    val status: String, // "ACTIVE", "DISCONNECTED", "ERROR"
    val totalCommandsRun: Int = 0,
    val lastCommandOutput: String = "",
    val startedAt: Long = System.currentTimeMillis(),
    val endedAt: Long = 0L
)

// ─────────────────────────────────────────────────────────────
// TTL RUST-INSPIRED ADVANCED NETWORK DIAGNOSTICS ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "net_probe_results")
data class NetworkProbeResultEntity(
    @PrimaryKey val probeId: String,
    val targetHost: String, // e.g. "8.8.8.8", "cloudflare.com", "imperial-ai-cluster-01"
    val targetIp: String = "",
    val probeType: String, // "TRACEROUTE", "MTU_DISCOVERY", "NAT_ANALYSIS", "ROUTE_FLAPPING", "IX_PEERING", "DAEMON_METRICS"
    val status: String = "SUCCESS", // "SUCCESS", "FAILED", "RUNNING"
    val hopsCount: Int = 0,
    val avgLatencyMs: Double = 0.0,
    val packetLossPercent: Double = 0.0,
    val discoveredMtu: Int = 1500,
    val detectedNatType: String = "SYMMETRIC_OR_CGNAT", // "OPEN_INTERNET", "FULL_CONE", "RESTRICTED_CONE", "PORT_RESTRICTED", "SYMMETRIC", "CGNAT_RFC6598"
    val ixPointsDetected: String = "", // JSON or comma-separated IX names
    val ecmpDetected: Boolean = false,
    val routeFlapDetected: Boolean = false,
    val environmentMode: String = "AUTO_HYBRID", // "ANDROID_UNPRIVILEGED", "LINUX_CAP_NET_RAW", "IMPERIAL_DAEMON_PROMETHEUS"
    val rawReport: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "net_probe_hops")
data class NetworkHopEntity(
    @PrimaryKey val id: String,
    val probeId: String,
    val hopIndex: Int,
    val ipAddress: String,
    val hostname: String = "*",
    val asNumber: String = "", // e.g. "AS13335"
    val asOrganization: String = "", // e.g. "Cloudflare, Inc."
    val rtt1Ms: Double = 0.0,
    val rtt2Ms: Double = 0.0,
    val rtt3Ms: Double = 0.0,
    val avgRttMs: Double = 0.0,
    val lossPercent: Double = 0.0,
    val ixName: String = "", // e.g. "DE-CIX Frankfurt", "ESPANIX Madrid", "AMS-IX"
    val isEcmpBranch: Boolean = false,
    val isFlapping: Boolean = false
)

@Entity(tableName = "net_daemon_configs")
data class NetworkDaemonConfigEntity(
    @PrimaryKey val id: String = "default_daemon",
    val serverHost: String = "imperial-ai-cluster-01.internal.ts.net",
    val prometheusPort: Int = 9100,
    val isDaemonActive: Boolean = false,
    val scrapeIntervalSec: Int = 15,
    val exportedMetricsCount: Long = 0L,
    val lastScrapeTimestamp: Long = 0L,
    val lastPrometheusSnapshot: String = ""
)

// ─────────────────────────────────────────────────────────────
// IMPERIAL CODE STUDIO ENTITIES (Sora-Editor / Tree-Sitter / SAF)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "code_studio_files")
data class CodeStudioFileEntity(
    @PrimaryKey val filePath: String,
    val fileName: String,
    val language: String = "kotlin", // "kotlin", "java", "python", "javascript", "typescript", "html", "css", "json", "sql", "cpp"
    val content: String = "",
    val lastModified: Long = System.currentTimeMillis(),
    val isSafBacked: Boolean = false,
    val safUri: String = "",
    val projectId: String = "default_project"
)

@Entity(tableName = "code_studio_projects")
data class CodeStudioProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rootPath: String,
    val description: String = "",
    val language: String = "Kotlin",
    val buildType: String = "GRADLE_ANDROID", // "GRADLE_ANDROID", "PYTHON_CLI", "CLANG_NATIVE", "NODE_WEB"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "code_studio_build_jobs")
data class CodeStudioBuildJobEntity(
    @PrimaryKey val id: String,
    val projectId: String = "default_project",
    val buildTarget: String = "app-debug.apk",
    val buildType: String = "LOCAL", // "LOCAL", "REMOTE_GITHUB_ACTIONS", "REMOTE_SSH_SERVER"
    val status: String = "SUCCESS", // "QUEUED", "RUNNING", "SUCCESS", "FAILED"
    val buildLogs: String = "",
    val artifactUrl: String = "",
    val apkSizeMb: Double = 14.8,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "code_studio_ai_proposals")
data class CodeStudioAiProposalEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val actionType: String, // "GENERATE", "FIX", "EXPLAIN"
    val originalContent: String,
    val proposedContent: String,
    val unifiedDiff: String,
    val explanation: String,
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "REJECTED"
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// IMPERIAL VIBE STUDIO ENTITIES (FULLSTACK VIBE CODING & STORE COMPLIANCE)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "vibe_app_projects")
data class VibeAppProjectEntity(
    @PrimaryKey val id: String,
    val appName: String,
    val slug: String,
    val platformTarget: String = "FULLSTACK_CROSSPLATFORM", // "WEB", "ANDROID", "IOS", "FULLSTACK_CROSSPLATFORM"
    val naturalLanguagePrompt: String,
    val architectureSpec: String = "",
    val frontendFramework: String = "Jetpack Compose + React Next.js",
    val backendFramework: String = "FastAPI + Ktor Async",
    val databaseType: String = "Supabase PostgreSQL / Room SQLite",
    val authType: String = "Google Identity OAuth2 & Supabase Auth",
    val utimSnapshotId: String = "utim-snap-vibe-001",
    val sandboxStatus: String = "VERIFIED", // "READY", "BUILDING", "VERIFIED", "FAILED"
    val webPreviewUrl: String = "https://vibe-preview.imperial.internal/app",
    val aabArtifactPath: String = "release/app-release.aab",
    val ipaArtifactPath: String = "release/AppStorePayload.ipa",
    val status: String = "ACTIVE",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vibe_store_listings")
data class VibeStoreListingEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val appTitle: String,
    val shortDescription: String,
    val fullDescription: String,
    val category: String = "Productivity & Developer Tools",
    val contentRating: String = "Everyone / PEGI 3",
    val privacyPolicyMarkdown: String,
    val contactEmail: String = "developer@imperial.internal",
    val keywords: String = "ai, developer, automation, productivity, cloud, mobile",
    val screenshotsJson: String = "[]",
    val targetStore: String = "BOTH", // "GOOGLE_PLAY", "APP_STORE", "BOTH"
    val googlePlayReady: Boolean = true,
    val appStoreReady: Boolean = true,
    val compliantWithPolicies: Boolean = true,
    val lastGeneratedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vibe_monetization_configs")
data class VibeMonetizationConfigEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val playBillingEnabled: Boolean = true,
    val playBillingProductsJson: String = """[{"sku":"vibe_pro_monthly","type":"subs","price":"$9.99/mo"},{"sku":"vibe_lifetime_access","type":"inapp","price":"$49.99"}]""",
    val playBillingRtdnWebhookUrl: String = "https://api.imperial.internal/v1/billing/rtdn",
    val stripeEnabled: Boolean = true,
    val stripePublishableKey: String = "pk_live_51MxxImperialVibeStudio990",
    val stripePriceIdPro: String = "price_1NxImperialProMonthly",
    val stripeCustomerPortalUrl: String = "https://billing.stripe.com/p/session/portal_vibe_demo",
    val stripeWebhookEndpoint: String = "https://api.imperial.internal/v1/stripe/webhook",
    val scaCompliant: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vibe_deployment_logs")
data class VibeDeploymentLogEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val channel: String = "GOOGLE_PLAY_INTERNAL", // "PREVIEW", "VERCEL_WEB", "GOOGLE_PLAY_INTERNAL", "APP_STORE_TESTFLIGHT", "PRODUCTION"
    val status: String = "SUCCESS", // "SUCCESS", "IN_PROGRESS", "FAILED"
    val releaseVersion: String = "1.0.0 (Build 100)",
    val releaseNotes: String = "Lanzamiento inicial generado con Imperial Vibe Studio",
    val buildLog: String = "",
    val publicUrlOrDownload: String = "",
    val deployedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// IMPERIAL PLANS & COLLABORATIVE FREE TRIAL ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "imperial_user_plans")
data class ImperialUserPlanEntity(
    @PrimaryKey val id: String = "current_user_plan",
    val planType: String = "PRUEBA", // "PRUEBA", "PREMIUM", "ULTRA"
    val monthlyPrice: Double = 0.0,
    val appsIncludedCount: Int = 1,
    val tokensPerAppLimit: Long = 0L,
    val totalTokensLimit: Long = 0L,
    val tokensUsed: Long = 0L,
    val monthlyAppsCreated: Int = 0,
    val monthlyAppsLimit: Int = 1,
    val canDownloadApk: Boolean = false,
    val canPublishPlayStore: Boolean = false,
    val hasAdvancedFeatures: Boolean = false,
    val consentAccepted: Boolean = false,
    val consentTimestamp: Long = 0L,
    val collaborativeSharingEnabled: Boolean = false,
    val subscriptionRenewalDate: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imperial_community_collaboration")
data class CommunityCollaborationEntity(
    @PrimaryKey val id: String = "community_metrics_singleton",
    val communityPoolTokens: Long = 12_500_000L,
    val activeCommunityMembers: Int = 3_420,
    val sharedProjectsCount: Int = 890,
    val collaborativeAiModelsActive: Int = 14,
    val lastSyncTimestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// IMPERIAL INFINITE SYSTEM (P1 -> P∞) ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "infinite_folders")
data class InfiniteFolderEntity(
    @PrimaryKey val folderId: String,
    val name: String,
    val parentFolderId: String? = null,
    val path: String = "/",
    val tagsCsv: String = "general,infinite",
    val description: String = "Carpeta automática generada por el Sistema Infinito",
    val memoryNodesCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "infinite_memory_nodes")
data class InfiniteMemoryNodeEntity(
    @PrimaryKey val nodeId: String,
    val folderId: String = "root",
    val title: String,
    val content: String,
    val summary: String = "",
    val raptorLayer: Int = 0, // 0 = leaf, 1 = cluster summary, 2 = root concept
    val semanticTagsCsv: String = "",
    val confidenceScore: Float = 0.99f,
    val sessionOrigin: String = "chat_session_default",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "infinite_missions_dag")
data class InfiniteMissionDagEntity(
    @PrimaryKey val missionId: String,
    val title: String,
    val goal: String,
    val status: String = "ACTIVE", // ACTIVE, COMPLETED, PAUSED, RECOVERING
    val dagNodesJson: String,
    val checkpointsJson: String,
    val currentStepIndex: Int = 0,
    val totalSteps: Int = 1,
    val progressPercentage: Int = 0,
    val circuitBreakerFailures: Int = 0,
    val lastCheckpointName: String = "INIT",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "infinite_swarm_debates")
data class InfiniteSwarmDebateEntity(
    @PrimaryKey val debateId: String,
    val topic: String,
    val taskType: String = "DEEP_REASONING",
    val roundCount: Int = 3,
    val agentPositionsJson: String, // 12 agents positions & contributions
    val consensusSummary: String,
    val evidenceScore: Float = 0.98f,
    val status: String = "CONCLUDED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "infinite_invented_methods")
data class InfiniteInventedMethodEntity(
    @PrimaryKey val methodId: String,
    val problemStatement: String,
    val inventedStrategyName: String,
    val uniqueDifferentiator: String,
    val executionStepsJson: String,
    val adaptationContext: String = "General Real-Time",
    val validationScore: Float = 1.0f,
    val usageCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "infinite_observability_twins")
data class InfiniteObservabilityTwinEntity(
    @PrimaryKey val twinId: String = "digital_twin_master",
    val healthScore: Int = 100, // 0-100
    val activeAnomaliesCount: Int = 0,
    val stateSnapshotJson: String,
    val selfHealingEventsLog: String,
    val predictiveActionsQueued: Int = 0,
    val lastHealingTimestamp: Long = System.currentTimeMillis(),
    val lastAuditedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "infinite_theme_settings")
data class InfiniteThemeSettingsEntity(
    @PrimaryKey val id: String = "active_theme_config",
    val themeName: String = "VERDE_ESMERALDA", // 12 temas SIN MORADO
    val waterdropEffectEnabled: Boolean = true,
    val glassmorphismIntensity: Float = 0.85f,
    val primaryColorHex: String = "#10B981", // Verde Esmeralda
    val accentColorHex: String = "#D4AF37", // Dorado Imperial
    val secondaryColorHex: String = "#3B82F6", // Azul Zafiro
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 34. SDLC AI-NATIVE ENTITIES (PLAN, BUILD, TEST, DEPLOY, MONITOR, HEAL, LEARN)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "sdlc_projects")
data class SdlcProjectEntity(
    @PrimaryKey val projectId: String = "sdlc_master_proj",
    val projectName: String = "Imperial Chat Pro — AI-Native Core",
    val goal: String = "Evolución continua full-stack con 44 motores, Transformer LLaMA 3 y Sistema Infinito P1→P∞",
    val currentPhase: String = "MONITORING",
    val overallProgress: Int = 92,
    val planDetailsJson: String = "{}",
    val generatedCodeFilesCount: Int = 48,
    val testsPassed: Int = 124,
    val testsTotal: Int = 124,
    val ciCdStatus: String = "SUCCESS",
    val monitoringHealthScore: Int = 100,
    val selfHealingIncidentsResolved: Int = 12,
    val continuousLearningInsightsCount: Int = 37,
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sdlc_log_events")
data class SdlcLogEventEntity(
    @PrimaryKey val eventId: String,
    val projectId: String,
    val phase: String,
    val title: String,
    val details: String,
    val status: String = "INFO", // "INFO", "SUCCESS", "WARN", "ERROR"
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 35. PREDICTION MARKET TRADING ENTITIES (BTC 5-MIN, GFS WEATHER, KELLY, RISK)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "prediction_trading_accounts")
data class PredictionTradingAccountEntity(
    @PrimaryKey val accountId: String = "master_paper_account",
    val accountName: String = "Imperial Prediction Alpha (Paper)",
    val bankroll: Double = 10000.0,
    val initialBankroll: Double = 10000.0,
    val dailyLoss: Double = 0.0,
    val dailyLossLimit: Double = 300.0,
    val maxPendingTrades: Int = 20,
    val activePendingTradesCount: Int = 0,
    val totalTradesExecuted: Int = 18,
    val totalWinningTrades: Int = 12,
    val totalPnl: Double = 345.50,
    val fractionalKellyRatio: Double = 0.15,
    val maxBankrollTradeCapPct: Double = 0.05,
    val btcMaxTradeCap: Double = 75.0,
    val weatherMaxTradeCap: Double = 100.0,
    val isCircuitBreakerTriggered: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prediction_signals")
data class PredictionSignalEntity(
    @PrimaryKey val signalId: String,
    val assetType: String, // "BTC_5MIN" | "WEATHER_GFS"
    val marketTitle: String,
    val targetAsset: String, // "BTC/USD" or "NYC", "Chicago", "Miami", "LA", "Denver"
    val direction: String, // "YES / OVER" | "NO / UNDER"
    val modelProbability: Double, // e.g. 0.68 (68%)
    val marketImpliedPrice: Double, // e.g. 0.54 (54c)
    val calculatedEdge: Double, // e.g. 0.14 (14%)
    val minEdgeRequired: Double, // 0.02 (BTC) or 0.08 (Weather)
    val convergenceScore: Int, // 1 to 4 (BTC indicators matching)
    val kellyRecommendedBet: Double,
    val indicatorBreakdown: String,
    val status: String = "ACTIVE", // "ACTIVE", "TRIGGERED", "EXPIRED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "prediction_trades")
data class PredictionTradeEntity(
    @PrimaryKey val tradeId: String,
    val signalId: String,
    val assetType: String,
    val marketTitle: String,
    val contractSide: String, // "YES" / "NO"
    val entryPrice: Double,
    val betAmount: Double,
    val modelProbability: Double,
    val status: String = "OPEN", // "OPEN", "WON", "LOST", "CANCELLED"
    val exitPrice: Double = 0.0,
    val pnl: Double = 0.0,
    val resolvedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 36. OPENBOT GOBERNANZA ENTITIES (COMPUTADORA POR AGENTE, GATEWAY CEL, HUMAN OVERSIGHT, AUDITORÍA)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "openbot_agents")
data class OpenBotAgentEntity(
    @PrimaryKey val agentId: String,
    val name: String,
    val role: String,
    val workspacePath: String,
    val browserSessionId: String,
    val grantedToolsJson: String, // e.g. "[\"BROWSER\", \"TERMINAL_SANDBOX\", \"ROOM_DB\"]"
    val status: String = "IDLE", // "IDLE", "RUNNING", "WAITING_APPROVAL", "OVERRIDDEN", "BLOCKED"
    val isHumanControlled: Boolean = false, // "Take the Wheel"
    val currentTask: String = "Standby en workspace aislado",
    val cpuUsagePct: Double = 12.4,
    val memoryUsageMb: Double = 256.0,
    val lastActiveAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "openbot_policies")
data class OpenBotPolicyEntity(
    @PrimaryKey val policyId: String,
    val name: String,
    val description: String,
    val celExpression: String,
    val effect: String = "ALLOW", // "ALLOW", "DENY", "REQUIRE_2FA_APPROVAL"
    val isEnabled: Boolean = true,
    val failClosed: Boolean = true,
    val priority: Int = 100,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "openbot_audit_logs")
data class OpenBotAuditLogEntity(
    @PrimaryKey val auditId: String,
    val agentId: String,
    val agentName: String,
    val action: String,
    val tool: String,
    val targetResource: String,
    val decision: String = "ALLOWED_GREEN", // "ALLOWED_GREEN", "DENIED_RED", "PENDING_APPROVAL_GOLD", "HUMAN_OVERRIDDEN_BLUE"
    val triggeredPolicy: String,
    val celEvaluationDetails: String,
    val requires2FA: Boolean = false,
    val isApprovedByHuman: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 38. GUIDED IDE & LIVE DIAGRAM (DUAL VIEW, ROUTE TRACING, 5 TIPOS)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "guided_ide_snippets")
data class GuidedIdeSnippetEntity(
    @PrimaryKey val id: String,
    val title: String,
    val language: String, // "kotlin", "typescript", "python", "rust"
    val codeContent: String,
    val functionsCount: Int,
    val activeDiagramType: String = "ARCH", // "ARCH", "FLOW", "SEQ", "DATA", "LIFE"
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "guided_ide_suggestions")
data class GuidedIdeSuggestionEntity(
    @PrimaryKey val id: String,
    val number: Int, // 1, 2, 3, 4...
    val title: String,
    val description: String,
    val codeDelta: String,
    val isApplied: Boolean = false,
    val category: String = "OPTIMIZATION", // "OPTIMIZATION", "SECURITY", "FEATURE", "TEST"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "guided_ide_diagram_nodes")
data class GuidedIdeDiagramNodeEntity(
    @PrimaryKey val nodeId: String,
    val snippetId: String,
    val label: String,
    val nodeType: String, // "FUNCTION", "CLASS", "SERVICE", "DATABASE", "GATEWAY", "EVENT"
    val diagramType: String, // "ARCH", "FLOW", "SEQ", "DATA", "LIFE"
    val posX: Float = 0f,
    val posY: Float = 0f,
    val colorHex: String = "#06B6D4",
    val description: String = ""
)

@Entity(tableName = "guided_ide_routes")
data class GuidedIdeRouteEntity(
    @PrimaryKey val routeId: String,
    val fromNodeId: String,
    val toNodeId: String,
    val label: String,
    val diagramType: String,
    val isDataFlow: Boolean = true,
    val latencyWeight: Int = 10,
    val isActive: Boolean = true
)

// ─────────────────────────────────────────────────────────────
// 39. DOCETL — PROCESAMIENTO DECLARATIVO DE DATOS CON LLMS
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "docetl_pipelines")
data class DocEtlPipelineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val yamlConfig: String,
    val status: String = "COMPLETED", // "IDLE", "OPTIMIZING", "RUNNING", "COMPLETED", "FAILED"
    val totalDocs: Int = 120,
    val processedDocs: Int = 120,
    val originalCostUsd: Double = 4.82,
    val optimizedCostUsd: Double = 0.94,
    val savingsPct: Double = 80.5,
    val activeEngine: String = "44 Motores Híbridos (Ox Alpha + Gemini)",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "docetl_documents")
data class DocEtlDocumentEntity(
    @PrimaryKey val id: String,
    val pipelineId: String,
    val docTitle: String,
    val rawContent: String,
    val category: String, // e.g. "Finanzas", "Legal", "Telemetría", "Salud", "Sistemas"
    val mappedData: String,
    val reducedSummary: String = "",
    val resolvedEntities: String = "",
    val isFiltered: Boolean = false,
    val assignedEngine: String = "Ox Alpha Local (0.00 USD)",
    val processingTimeMs: Long = 42L,
    val status: String = "PROCESSED" // "PENDING", "PROCESSED", "FILTERED_OUT"
)

@Entity(tableName = "docetl_optimizations")
data class DocEtlOptimizationEntity(
    @PrimaryKey val id: String,
    val pipelineId: String,
    val optimizationType: String, // "MODEL_SWITCH", "PROMPT_REWRITE", "OP_DECOMPOSITION", "CODE_REPLACEMENT"
    val targetOperation: String,
    val beforeSpec: String,
    val afterSpec: String,
    val costReductionPct: Double,
    val latencyReductionPct: Double,
    val isApplied: Boolean = true
)

@Entity(tableName = "docetl_execution_metrics")
data class DocEtlExecutionMetricEntity(
    @PrimaryKey val id: String,
    val pipelineId: String,
    val operationType: String, // "MAP", "REDUCE", "FILTER", "RESOLVE", "SPLIT", "GATHER"
    val docsProcessed: Int,
    val engineUsed: String,
    val throughputDocsPerSec: Double,
    val durationMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "respan_traces")
data class RespanTraceEntity(
    @PrimaryKey val traceId: String,
    val spanId: String,
    val engineId: String,
    val engineName: String,
    val isLocal: Boolean, // true for Ollama / Ox Alpha / Local engines, false for commercial cloud APIs
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int,
    val latencyMs: Long,
    val costUsd: Double,
    val isSuccess: Boolean = true,
    val statusCode: Int = 200,
    val taskType: String = "CODE_REASONING", // "CODE_REASONING", "SEARCH_RAPTOR", "WEATHER_ENSEMBLE", "SWARM_CONSENSUS", "CHAT"
    val openLlmetryFormatJson: String = "{}",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "respan_evals")
data class RespanEvalEntity(
    @PrimaryKey val evalId: String,
    val engineId: String,
    val engineName: String,
    val taskType: String,
    val qualityScore: Double, // 0.0 to 100.0
    val factualityScore: Double, // 0.0 to 100.0
    val coherenceScore: Double, // 0.0 to 100.0
    val latencyScore: Double, // 0.0 to 100.0
    val costEfficiencyScore: Double, // 0.0 to 100.0
    val overallRank: Int = 1,
    val recommendationSummary: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "respan_prompts")
data class RespanPromptVersionEntity(
    @PrimaryKey val promptId: String,
    val name: String,
    val version: String, // e.g. "v1.0", "v2.1-optimized"
    val content: String,
    val tokenCount: Int,
    val category: String, // "REASONING", "SDLC", "TRADING", "GENERAL"
    val avgQualityScore: Double = 94.5,
    val testRunsCount: Int = 120,
    val isAbTestingActive: Boolean = false,
    val abVariantGroup: String = "A", // "A", "B", "CONTROL"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "respan_local_savings")
data class RespanLocalSavingsEntity(
    @PrimaryKey val id: String,
    val cloudEngine: String,
    val localAlternative: String,
    val callsCount: Int,
    val cloudCostEstimatedUsd: Double,
    val localCostActualUsd: Double, // $0.00
    val savedUsd: Double,
    val latencyDeltaMs: Long,
    val qualityDeltaPct: Double,
    val isTransitionRecommended: Boolean = true,
    val recommendationText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 40. HYPER-EXTRACT — EXTRACCIÓN DE CONOCIMIENTO MULTI-ESTRUCTURA & RAG
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "hyper_extract_documents")
data class HyperExtractDocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val format: String, // "PDF", "DOCX", "XLSX", "MARKDOWN", "TXT"
    val rawContent: String,
    val structureType: String = "GRAPH", // "MODEL", "LIST", "SET", "GRAPH", "HYPERGRAPH", "TEMPORAL_GRAPH", "SPATIAL_GRAPH", "SPATIO_TEMPORAL_GRAPH"
    val extractionEngine: String = "GraphRAG", // "GraphRAG", "LightRAG", "Hyper-RAG", "KG-Gen", "Cog-RAG", "Neo4j-Extractor", "Entity-Relation-Fusion", "DensePassage-RAG", "Multimodal-KG", "Hierarchical-RAG"
    val templateDomain: String = "FINANCE", // "FINANCE", "LEGAL", "MEDICAL", "TCM", "INDUSTRY", "GENERAL"
    val templateName: String = "Análisis Fundamental y Ratios",
    val extractedNodesCount: Int = 0,
    val extractedEdgesCount: Int = 0,
    val obsidianExportPreview: String = "",
    val status: String = "PARSED", // "PARSED", "EVOLVED", "INDEXED"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hyper_extract_nodes")
data class HyperExtractNodeEntity(
    @PrimaryKey val nodeId: String,
    val documentId: String,
    val label: String,
    val nodeType: String, // "ENTITY", "CONCEPT", "EVENT", "LOCATION", "METRIC", "HERB", "SYNDROME", "REGULATION"
    val propertiesJson: String = "{}",
    val spatialCoordinates: String = "", // e.g. "lat:40.7128,lon:-74.0060" or "zone:Alpha"
    val temporalTimestamp: Long = System.currentTimeMillis(),
    val hyperedgeIdsJson: String = "[]", // Hypergraph multi-membership
    val degreeCentrality: Double = 0.0,
    val obsidianWikilink: String = "" // e.g. "[[Concepto]]"
)

@Entity(tableName = "hyper_extract_edges")
data class HyperExtractEdgeEntity(
    @PrimaryKey val edgeId: String,
    val documentId: String,
    val sourceNodeId: String,
    val targetNodeId: String,
    val relationType: String,
    val weight: Double = 1.0,
    val temporalValidFrom: Long = 0L,
    val temporalValidTo: Long = Long.MAX_VALUE,
    val spatialDistanceKm: Double = 0.0,
    val isHyperedge: Boolean = false,
    val hyperedgeMembersJson: String = "[]" // JSON array of nodeIds for n-ary relations
)

@Entity(tableName = "hyper_extract_templates")
data class HyperExtractTemplateEntity(
    @PrimaryKey val templateId: String,
    val domain: String, // "FINANCE", "LEGAL", "MEDICAL", "TCM", "INDUSTRY", "GENERAL"
    val name: String,
    val description: String,
    val defaultStructure: String = "GRAPH",
    val yamlSchema: String,
    val entityTypesJson: String,
    val relationTypesJson: String,
    val isCustom: Boolean = false
)

@Entity(tableName = "hyper_extract_evolution_logs")
data class HyperExtractEvolutionLogEntity(
    @PrimaryKey val id: String,
    val documentId: String,
    val evolutionType: String, // "DOCUMENT_INGEST", "NODE_MERGE", "EDGE_REFINEMENT", "TEMPORAL_UPDATE", "CENTRALITY_RECALC"
    val summary: String,
    val nodesMerged: Int = 0,
    val edgesRefined: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 41. SECURITY SKILLS ENGINE — AGENT SECURITY, SAST/DAST, SECRETS, HONEYTOKENS, AGENT VAULT, HARDENING, COMPLIANCE
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "security_vulnerability_scans")
data class SecurityVulnerabilityScanEntity(
    @PrimaryKey val id: String,
    val scanType: String, // "SAST", "DAST", "DEPENDENCY", "CONTAINER"
    val target: String,
    val criticalCount: Int = 0,
    val highCount: Int = 0,
    val mediumCount: Int = 0,
    val lowCount: Int = 0,
    val totalFindings: Int = 0,
    val findingsSummaryJson: String = "[]",
    val status: String = "COMPLETED", // "COMPLETED", "IN_PROGRESS", "FAILED"
    val durationMs: Long = 0L,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_secret_scan_results")
data class SecuritySecretScanResultEntity(
    @PrimaryKey val id: String,
    val scanScope: String, // "FILE", "DIRECTORY", "GIT_REPO", "PRE_COMMIT", "CLIPBOARD"
    val sourcePathOrBranch: String,
    val secretsFoundCount: Int = 0,
    val secretTypesDetectedJson: String = "[]",
    val detailedFindingsJson: String = "[]",
    val preCommitBlocked: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_honey_tokens")
data class SecurityHoneyTokenEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tokenType: String, // "AWS_KEY", "GITHUB_PAT", "DATABASE_URI", "STRIPE_KEY", "JWT", "API_KEY"
    val canaryIdentifier: String,
    val decoySecretValue: String,
    val targetPlacement: String, // e.g. "config/aws.env", ".git/config", "src/main/resources/application.yml"
    val tripwireActive: Boolean = true,
    val accessCount: Int = 0,
    val lastTriggeredAt: Long = 0L,
    val lastTriggerSource: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_agent_vault_secrets")
data class SecurityAgentVaultSecretEntity(
    @PrimaryKey val id: String,
    val name: String,
    val serviceName: String, // "Stripe", "GitHub", "AWS", "PostgreSQL", "OpenAI"
    val placeholderToken: String, // e.g. "{{AGENT_VAULT:SEC_STRIPE_01}}"
    val encryptedRealSecret: String, // AES-256 encrypted real credential
    val allowedEndpointsJson: String = """["api.stripe.com","api.github.com"]""",
    val allowedAgentScopesJson: String = """["read:charges","repo:read"]""",
    val injectionCount: Int = 0,
    val lastInjectedAt: Long = 0L,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_hardening_reports")
data class SecurityHardeningReportEntity(
    @PrimaryKey val id: String,
    val targetType: String, // "LINUX_HOST", "CONTAINER", "K8S_POD"
    val complianceScore: Int = 0, // 0 to 100
    val totalRulesChecked: Int = 0,
    val appliedRulesCount: Int = 0,
    val vulnerableRulesCount: Int = 0,
    val rulesDetailsJson: String = "[]",
    val remediationScript: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_compliance_reports")
data class SecurityComplianceReportEntity(
    @PrimaryKey val id: String,
    val framework: String, // "SOC2", "HIPAA", "GDPR", "PCI_DSS"
    val compliancePercentage: Int = 0, // 0 to 100
    val passedControls: Int = 0,
    val failedControls: Int = 0,
    val totalControls: Int = 0,
    val controlsDetailsJson: String = "[]",
    val auditStatus: String = "CERTIFIED", // "CERTIFIED", "ACTION_REQUIRED", "AUDIT_FAILED"
    val certifiedDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_audit_trails")
data class SecurityAuditTrailEntity(
    @PrimaryKey val id: String,
    val eventType: String, // "HONEYTOKEN_TRIPWIRE", "AGENT_VAULT_INJECTION", "PROMPT_INJECTION_BLOCKED", "SECRET_LEAK_PREVENTED", "HARDENING_APPLIED"
    val severity: String, // "CRITICAL", "HIGH", "WARNING", "INFO"
    val title: String,
    val description: String,
    val sourceContext: String,
    val actionTaken: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ════════════════════════════════════════════════════════════════
// MÓDULO DE INTEGRACIONES MULTI-HERRAMIENTA ENTITIES
// ════════════════════════════════════════════════════════════════

// 1. SEO INTELLIGENCE
@Entity(tableName = "seo_audits")
data class SeoAuditEntity(
    @PrimaryKey val id: String,
    val targetUrl: String,
    val overallHealthScore: Int = 0, // 0 to 100
    val performanceScore: Int = 0,
    val seoScore: Int = 0,
    val accessibilityScore: Int = 0,
    val bestPracticesScore: Int = 0,
    val aiVisibilityScore: Int = 0, // 0 to 100 AI search readiness
    val criticalIssuesCount: Int = 0,
    val warningsCount: Int = 0,
    val detailsJson: String = "{}",
    val auditedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "seo_keywords")
data class SeoKeywordEntity(
    @PrimaryKey val id: String,
    val keyword: String,
    val searchVolume: Int = 0,
    val difficulty: Int = 0, // 0 to 100
    val cpcUsd: Double = 0.0,
    val searchIntent: String = "INFORMATIONAL", // INFORMATIONAL, COMMERCIAL, TRANSACTIONAL, NAVIGATIONAL
    val currentRankPosition: Int = 0,
    val serpFeaturesJson: String = "[]",
    val aiSearchPresence: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "seo_competitors")
data class SeoCompetitorEntity(
    @PrimaryKey val id: String,
    val domain: String,
    val marketOverlapScore: Int = 0,
    val commonKeywordsCount: Int = 0,
    val domainAuthority: Int = 0,
    val backlinksCount: Int = 0,
    val topOrganicKeywordsJson: String = "[]",
    val analyzedAt: Long = System.currentTimeMillis()
)

// 2. AD-BLOCK IMPERIAL
@Entity(tableName = "adblock_rules")
data class AdBlockRuleEntity(
    @PrimaryKey val id: String,
    val domainPattern: String,
    val ruleType: String = "TRACKER", // ADS, TRACKER, ANALYTICS, MINER, MALWARE
    val filterListSource: String = "EasyPrivacy", // EasyList, EasyPrivacy, PeterLowe, Custom
    val isBlocked: Boolean = true,
    val hitCount: Long = 0L,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "adblock_sessions")
data class AdBlockSessionEntity(
    @PrimaryKey val id: String,
    val isAdBlockActive: Boolean = true,
    val isPrivateModeActive: Boolean = true,
    val isAntiFingerprintActive: Boolean = true,
    val totalAdsBlocked: Long = 0L,
    val totalTrackersBlocked: Long = 0L,
    val bandwidthSavedKb: Long = 0L,
    val startedAt: Long = System.currentTimeMillis()
)

// 3. M3 EXPRESSIVE DESIGN
@Entity(tableName = "m3_design_projects")
data class M3DesignProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val targetPlatform: String = "BOTH", // PHONE, DESKTOP, BOTH
    val colorSchemeName: String = "EMERALD_GOLD",
    val shapeRadiusScale: String = "EXPRESSIVE", // COMPACT, STANDARD, EXPRESSIVE
    val typeScale: String = "MODERN_EXPRESSIVE",
    val motionCurve: String = "EMPHASIZED_SPRING",
    val componentsCount: Int = 0,
    val magneticConnectionsCount: Int = 0,
    val generatedAiPrompt: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "m3_design_components")
data class M3DesignComponentEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val componentType: String, // BUTTON, CARD, CHIP, FLOATING_SHEET, SEGMENTED_BUTTON, WAVY_PROGRESS
    val label: String,
    val posX: Float = 0f,
    val posY: Float = 0f,
    val connectedToNodeId: String = "", // Magnetic connection target
    val zIndex: Int = 0,
    val propertiesJson: String = "{}"
)

// 4. TRANSCRIPTION SUPER-RÁPIDA (646 Idiomas)
@Entity(tableName = "transcription_jobs")
data class TranscriptionJobEntity(
    @PrimaryKey val id: String,
    val fileNameOrUrl: String,
    val fileSizeBytes: Long = 0L,
    val durationSeconds: Int = 0,
    val detectedLanguageIso: String = "spa", // ISO-639-3 (646 languages)
    val detectedLanguageName: String = "Spanish",
    val speakersCount: Int = 1,
    val transcriptText: String = "",
    val srtContent: String = "",
    val vttContent: String = "",
    val executionTimeMs: Long = 0L,
    val engineUsed: String = "WhisperKit On-Device Quant-4bit",
    val status: String = "COMPLETED",
    val createdAt: Long = System.currentTimeMillis()
)

// 5. DEVICE MOCKUPS
@Entity(tableName = "device_mockups")
data class DeviceMockupEntity(
    @PrimaryKey val id: String,
    val deviceFamily: String = "IPHONE", // IPHONE, IPAD, MACBOOK, APPLE_WATCH
    val deviceModel: String = "iPhone 16 Pro Max",
    val orientation: String = "PORTRAIT", // PORTRAIT, LANDSCAPE
    val finishColorName: String = "Natural Titanium",
    val finishColorHex: String = "#8A857D",
    val shadowIntensity: Float = 0.8f,
    val cornerRadiusDp: Int = 54,
    val screenshotTitle: String = "Imperial Chat Pro Live",
    val exportResolution: String = "4K_ULTRA",
    val createdAt: Long = System.currentTimeMillis()
)

// 6. OPENAPI TO MCP
@Entity(tableName = "openapi_mcp_servers")
data class OpenApiMcpServerEntity(
    @PrimaryKey val id: String,
    val serverName: String,
    val openApiSourceUrl: String,
    val targetBaseUrl: String,
    val toolsGeneratedCount: Int = 0,
    val authType: String = "OAUTH2_GOOGLE", // OAUTH2_GOOGLE, OAUTH2_GITHUB, OAUTH2_AZURE, API_KEY, NONE
    val isStreamingSseEnabled: Boolean = true,
    val isServerRunning: Boolean = true,
    val toolsDefinitionsJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis()
)

// 7. OVERLAY IMPERIAL
@Entity(tableName = "overlay_configs")
data class OverlayConfigEntity(
    @PrimaryKey val id: String = "imperial_overlay_default",
    val isActive: Boolean = false,
    val toggleHotkey: String = "F8",
    val themeColorName: String = "Emerald Green",
    val themeColorHex: String = "#10B981",
    val opacityPercent: Int = 92,
    val scalePercent: Int = 100,
    val targetFps: Int = 120,
    val sharpnessScore: Int = 85,
    val aiTemperature: Float = 0.7f,
    val isLivePreviewEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// MATH & SCIENCE ENGINE ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "math_derivations")
data class MathDerivationEntity(
    @PrimaryKey val id: String,
    val originalExpression: String,
    val variable: String = "x",
    val derivativeResult: String,
    val stepByStepJson: String,
    val rulesApplied: String,
    val siUnitValidation: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "math_equations")
data class MathEquationEntity(
    @PrimaryKey val id: String,
    val rawEquation: String,
    val equationType: String,
    val analyticSolutionLatex: String,
    val solvingStepsJson: String,
    val convergenceCriteria: String,
    val domainConstraints: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scientific_verifications")
data class ScientificVerificationEntity(
    @PrimaryKey val id: String,
    val hypothesisOrTheory: String,
    val discipline: String,
    val mathematicalFormulaLatex: String,
    val stepByStepDerivation: String,
    val siUnitsCheck: String,
    val bayesPriorProbability: Double,
    val bayesLikelihood: Double,
    val bayesPosteriorProbability: Double,
    val verdict: String,
    val empiricalEvidenceNotes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scientific_papers")
data class ScientificPaperEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val title: String,
    val authors: String,
    val journalOrArxiv: String,
    val year: Int,
    val coreFormula: String,
    val siValidation: String,
    val bayesPosteriorProbability: Double,
    val abstractSummary: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "science_discipline_topics")
data class ScienceDisciplineTopicEntity(
    @PrimaryKey val id: String,
    val discipline: String, // MATHEMATICS, PHYSICS, CHEMISTRY, BIOLOGY, MEDICINE, ENGINEERING
    val branch: String,
    val title: String,
    val formulaLatex: String,
    val derivationStepsJson: String,
    val unitsSi: String,
    val empiricalEvidence: String,
    val bayesConfidencePercent: Double,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// UNIVERSAL KNOWLEDGE ENGINE ENTITIES (10 Disciplinas)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "universal_knowledge_entries")
data class UniversalKnowledgeEntity(
    @PrimaryKey val id: String,
    val domain: String, // ECONOMICS, LAW, LINGUISTICS, PSYCHOLOGY, GEOLOGY, ASTRONOMY, ENVIRONMENTAL, MATERIALS, ARCHITECTURE, ART_MUSIC
    val subField: String,
    val topicTitle: String,
    val fundamentalTheory: String,
    val analyticalModelOrFormula: String,
    val normativeOrEmpiricalRule: String,
    val realWorldDatasetOrCaseStudy: String,
    val confidenceScore: Double,
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// EXECUTIVE COUNCIL ENTITIES (8 Agentes, Memoria Episódica, Scheduler, 6 Interfaces)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "executive_council_members")
data class ExecutiveMemberEntity(
    @PrimaryKey val roleId: String, // CSO, CFO, CHRO, GC, COO, CMO, CPO, BOARD
    val title: String,
    val fullName: String,
    val mandate: String,
    val coreCompetenciesJson: String,
    val activeInterfaceChannels: String, // Web, Slack, Email, Telegram, Google Chat, Discord
    val status: String = "ACTIVE",
    val decisionsCount: Int = 0,
    val lastActiveAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "executive_episodic_memories")
data class ExecutiveEpisodicMemoryEntity(
    @PrimaryKey val memoryId: String,
    val roleId: String, // Agente emisor o BOARD
    val topicCategory: String,
    val contextSummary: String,
    val decisionImpact: String,
    val strategicResolution: String,
    val riskAssessment: String,
    val interfaceOrigin: String = "Web", // Web, Slack, Email, Telegram, Google Chat, Discord
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "executive_scheduled_tasks")
data class ExecutiveScheduledTaskEntity(
    @PrimaryKey val taskId: String,
    val assignedRole: String,
    val taskTitle: String,
    val objectiveDescription: String,
    val cronSchedule: String,
    val nextExecutionTimestamp: Long,
    val executionChannel: String, // Slack, Email, Telegram, Discord, Google Chat, Web
    val priority: String = "HIGH", // CRITICAL, HIGH, MEDIUM
    val isAutomated: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "executive_channel_sync_logs")
data class ExecutiveChannelSyncEntity(
    @PrimaryKey val logId: String,
    val channelType: String, // Web, Slack, Email, Telegram, Google Chat, Discord
    val agentRoleId: String,
    val inboundPayload: String,
    val outboundResponse: String,
    val latencyMs: Long,
    val status: String = "SYNCED",
    val syncedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// SOCIAL TRACKER & OSINT ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "social_tracker_records")
data class SocialTrackerEntity(
    @PrimaryKey val recordId: String,
    val targetQuery: String,
    val platformCategory: String, // SHERLOCK_400, MASTER_OSINT, LEAKER_12, EMAIL_CRAWL, DORK_SCANNER
    val detectedAccountsJson: String,
    val leakExposuresJson: String,
    val threatLevel: String = "LOW", // LOW, MEDIUM, HIGH, CRITICAL
    val confidenceScore: Double,
    val scannedAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// MITOSIS MULTI-FRAMEWORK ENTITIES (React, Vue, Angular, Svelte, Solid)
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "mitosis_components")
data class MitosisComponentEntity(
    @PrimaryKey val componentId: String,
    val componentName: String,
    val mitosisSourceJson: String,
    val compiledReactCode: String,
    val compiledVueCode: String,
    val compiledAngularCode: String,
    val compiledSvelteCode: String,
    val compiledSolidCode: String,
    val targetFramework: String = "ALL",
    val compilationStatus: String = "COMPILED",
    val createdAt: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// IMPERIAL INVISIBILITY CLOAK & FIREWALL ABSOLUTO ENTITIES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "invisibility_cloak_status")
data class InvisibilityCloakStatusEntity(
    @PrimaryKey val id: String = "master_cloak",
    val isActive: Boolean = true,
    val ghostMode: Boolean = true,
    val antiFingerprinting: Boolean = true,
    val encryptionSuite: String = "AES-256-GCM + RSA-4096 + Ed25519 + Post-Quantum Kyber-1024",
    val routingMesh: String = "VPN sobre VPN sobre Tor sobre I2P (Multi-Hop 10+ Nodos)",
    val ghostRouteNodesJson: String, // 10+ países
    val blockedTrackersCount: Int = 14280,
    val activeThreatBlocksJson: String, // NSA, CIA, Unidad 8200, APT China, FSB, Lazarus, NISC, NIS, GCHQ, Mossad, BigTech
    val lastToggledAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "invisibility_blocked_trackers")
data class InvisibilityBlockedTrackerEntity(
    @PrimaryKey val blockId: String,
    val sourceAgencyOrOrg: String, // NSA, CIA, Unidad 8200, APT China, FSB, Lazarus, Google, Facebook, Amazon
    val vectorType: String, // BGP Interception, Telemetry Beacon, Fingerprint Probe, Canvas Hash, DNS Snooping
    val originIp: String,
    val destinationGhostNode: String,
    val actionTaken: String = "NEUTRALIZED_AND_ROUTED_TO_BLACKHOLE",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "firewall_absoluto_status")
data class FirewallAbsolutoStatusEntity(
    @PrimaryKey val id: String = "master_firewall",
    val isTotalInboundBlocked: Boolean = true,
    val outboundRequiresImperialPass: Boolean = true,
    val protectionLevel: Int = 5, // 1 a 5 (Nivel 5: ABSOLUTO - Cero Entrada, Ni Hackers, Ni Anuncios, Ni Correos no autorizados)
    val activePassesCount: Int = 3,
    val totalInboundBlockedCount: Int = 98450,
    val realTimeMonitoring: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "firewall_imperial_passes")
data class FirewallImperialPassEntity(
    @PrimaryKey val passId: String,
    val grantedTo: String, // Entidad autorizada
    val purpose: String,
    val tokenSignatureSha256: String,
    val validUntil: Long,
    val isRevoked: Boolean = false,
    val issuedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "firewall_blocked_logs")
data class FirewallBlockedLogEntity(
    @PrimaryKey val logId: String,
    val inboundOrigin: String,
    val attackCategory: String, // HACKER_EXPLOIT, AD_TRACKER, SPAM_EMAIL, PORT_SCAN, PROMPT_INJECTION
    val targetPortOrResource: String,
    val protectionLevelEnforced: Int = 5,
    val reason: String = "Bloqueo TOTAL de entrada sin Pase Imperial",
    val timestamp: Long = System.currentTimeMillis()
)

// ─────────────────────────────────────────────────────────────
// 52. IMPERIAL 3D PREMIUM AVANZADO — CAD, SIMULACIÓN FÍSICA Y MATERIALES
// ─────────────────────────────────────────────────────────────

@Entity(tableName = "imperial_3d_projects")
data class Imperial3dProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String, // "MECANICA", "TERMODINAMICA", "MATERIALES", "BALISTICA"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imperial_3d_materials")
data class Imperial3dMaterialEntity(
    @PrimaryKey val id: String,
    val name: String,
    val symbol: String,
    val densityKgM3: Double, // kg/m^3
    val youngModulusGpa: Double, // GPa
    val yieldStrengthMpa: Double, // MPa
    val thermalConductivityWMk: Double, // W/(m·K)
    val specificHeatJKgK: Double, // J/(kg·K)
    val category: String // "METAL", "COMPUESTO", "CERAMICO", "AVANZADO"
)

@Entity(tableName = "imperial_3d_simulations")
data class Imperial3dSimulationEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val simType: String, // "CINEMATICA", "ESFUERZO_DEFORMACION", "TERMODINAMICA", "TIRO_PARABOLICO", "POTENCIA"
    val materialId: String,
    val parametersJson: String,
    val status: String = "COMPLETED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "imperial_3d_results")
data class Imperial3dResultEntity(
    @PrimaryKey val id: String,
    val simulationId: String,
    val summaryText: String,
    val primaryValue: Double,
    val primaryUnit: String,
    val safetyFactor: Double,
    val verdict: String, // "APROBADO", "PRECAUCION", "CRITICO"
    val dataPointsJson: String, // Array of x,y coordinates for charting
    val timestamp: Long = System.currentTimeMillis()
)

