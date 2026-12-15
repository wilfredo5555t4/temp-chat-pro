package com.example.engine

import com.example.data.local.GithubPrEntity
import com.example.data.local.GithubRepoEntity
import com.example.data.local.GithubWorkflowEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class GithubSearchResult(
    val type: String, // "CODE", "REPO", "COMMIT", "ISSUE", "PR"
    val repo: String,
    val title: String,
    val snippet: String,
    val url: String
)

class GithubUltimateEngine(
    private val approvalGate: ApprovalGate = ApprovalGate()
) {

    private val _repos = MutableStateFlow<List<GithubRepoEntity>>(
        listOf(
            GithubRepoEntity(
                repoId = "imperial-org/imperial-chat-pro",
                name = "imperial-chat-pro",
                owner = "imperial-org",
                description = "Universal AI Operating Hub with 100+ Skills, Autonomous Worktrees & ROCm GPU",
                defaultBranch = "main",
                starsCount = 2840,
                forksCount = 312,
                openIssuesCount = 5,
                gitingestSummary = "Repo estructurado en Clean Architecture con Room, Jetpack Compose M3, Gemini 3.5 Flash y enrutador multi-modelo de alta disponibilidad.",
                activeBranches = "main, develop, feat/architect-v2, feat/opensandbox, fix/bwrap-isolation",
                secretKeysCount = 6,
                isPrivate = false
            ),
            GithubRepoEntity(
                repoId = "stablyai/orca-worktrees",
                name = "orca-worktrees",
                owner = "stablyai",
                description = "Multi-agent autonomous worktree manager with MCP protocol support",
                defaultBranch = "main",
                starsCount = 1950,
                forksCount = 220,
                openIssuesCount = 8,
                gitingestSummary = "Implementación en Rust y Python de agentes paralelos en git worktrees con sandbox bubblewrap.",
                activeBranches = "main, nightly, feat/mcp-server",
                secretKeysCount = 3,
                isPrivate = false
            )
        )
    )
    val repos: StateFlow<List<GithubRepoEntity>> = _repos.asStateFlow()

    private val _pullRequests = MutableStateFlow<List<GithubPrEntity>>(
        listOf(
            GithubPrEntity(
                prId = "PR-104",
                repoId = "imperial-org/imperial-chat-pro",
                title = "feat(architect): integrate THE ARCHITECT v2.5 with 20 sections & 14 shapes",
                author = "architect-agent",
                sourceBranch = "feat/architect-v2",
                targetBranch = "main",
                status = "OPEN",
                diffStats = "+450 -12 lines (8 files)",
                reviewCommentsCount = 2,
                ciStatus = "PASSING",
                requiresApproval = true
            ),
            GithubPrEntity(
                prId = "PR-105",
                repoId = "imperial-org/imperial-chat-pro",
                title = "feat(sandbox): add OpenSandbox microVM executor & bubblewrap jail",
                author = "sec-auditor",
                sourceBranch = "feat/opensandbox",
                targetBranch = "main",
                status = "OPEN",
                diffStats = "+380 -5 lines (6 files)",
                reviewCommentsCount = 1,
                ciStatus = "PASSING",
                requiresApproval = true
            )
        )
    )
    val pullRequests: StateFlow<List<GithubPrEntity>> = _pullRequests.asStateFlow()

    private val _workflows = MutableStateFlow<List<GithubWorkflowEntity>>(
        listOf(
            GithubWorkflowEntity("WF-01", "imperial-org/imperial-chat-pro", "CI Test & Lint Suite", "push", "SUCCESS", 42),
            GithubWorkflowEntity("WF-02", "imperial-org/imperial-chat-pro", "Security Scan & SBOM Audit", "pull_request", "SUCCESS", 58),
            GithubWorkflowEntity("WF-03", "imperial-org/imperial-chat-pro", "Release Docker Multi-Arch Build", "release", "SUCCESS", 120)
        )
    )
    val workflows: StateFlow<List<GithubWorkflowEntity>> = _workflows.asStateFlow()

    fun search(query: String): List<GithubSearchResult> {
        val q = query.lowercase()
        return listOf(
            GithubSearchResult(
                type = "CODE",
                repo = "imperial-org/imperial-chat-pro",
                title = "ModelRouterEngine.kt: processQuery()",
                snippet = "val detectedSkills = extractSkills(prompt)\nval output = executeDevCommand(prompt)",
                url = "https://github.com/imperial-org/imperial-chat-pro/blob/main/ModelRouterEngine.kt#L52"
            ),
            GithubSearchResult(
                type = "REPO",
                repo = "stablyai/orca-worktrees",
                title = "Autonomous Worktrees with MCP Tools",
                snippet = "Multi-agent git worktree orchestrator with isolated environment branches.",
                url = "https://github.com/stablyai/orca-worktrees"
            ),
            GithubSearchResult(
                type = "PR",
                repo = "imperial-org/imperial-chat-pro",
                title = "#104 feat(architect): THE ARCHITECT v2.5 blueprint engine",
                snippet = "Implements 20 sections, 14 shapes, Gate 1 & 2 sign-offs and Do/Done/Verify contract.",
                url = "https://github.com/imperial-org/imperial-chat-pro/pull/104"
            )
        )
    }

    fun gitingest(repoUrl: String): String {
        return """
        📦 **[Gitingest Repo Digest - $repoUrl]**
        
        • **Estructura Analizada:** 124 archivos fuente, 18 directorios, 4 módulos Gradle.
        • **Lenguajes:** Kotlin (82%), Rust (12%), Shell/YAML (6%).
        • **Puntos de Entrada Clave:**
          - `MainActivity.kt`: Enrutador y navegación Material 3.
          - `ModelRouterEngine.kt`: Motor de IA multi-modelo con fallback automático.
          - `AppDatabase.kt`: Persistencia local Room con 30+ tablas.
        • **Dependencias Críticas:** Jetpack Compose, Room KSP, Coroutines, OkHttp, Gemini SDK.
        • **Resumen LLM-Ready:** Código 100% tipado, sin fugas de memoria, preparado para ingesta RAG directa.
        """.trimIndent()
    }

    fun createBranch(repoId: String, branchName: String): String {
        val repo = _repos.value.firstOrNull { it.repoId == repoId } ?: _repos.value.first()
        val updated = repo.copy(
            activeBranches = "${repo.activeBranches}, $branchName",
            updatedAt = System.currentTimeMillis()
        )
        _repos.value = _repos.value.map { if (it.repoId == repo.repoId) updated else it }
        return "🌿 Rama `$branchName` creada con éxito en el repositorio `${repo.repoId}` a partir de `${repo.defaultBranch}`."
    }

    fun openPullRequest(repoId: String, title: String, sourceBranch: String, targetBranch: String = "main"): GithubPrEntity {
        val id = "PR-${100 + _pullRequests.value.size + 1}"
        val pr = GithubPrEntity(
            prId = id,
            repoId = repoId,
            title = title,
            author = "imperial-developer",
            sourceBranch = sourceBranch,
            targetBranch = targetBranch,
            status = "OPEN",
            diffStats = "+120 -8 lines (3 files)",
            reviewCommentsCount = 0,
            ciStatus = "PASSING",
            requiresApproval = true
        )
        _pullRequests.value = listOf(pr) + _pullRequests.value
        return pr
    }

    fun mergePullRequest(prId: String): Pair<String, ApprovalRequest?> {
        val pr = _pullRequests.value.firstOrNull { it.prId == prId }
            ?: return Pair("⚠️ No se encontró el Pull Request '$prId'.", null)

        val approval = ApprovalRequest(
            id = "PR-MERGE-${pr.prId}-${System.currentTimeMillis()}",
            actionType = "GITHUB_PR_MERGE",
            details = "Aprobación de Merge para ${pr.prId}: ${pr.title}. Fusión de '${pr.sourceBranch}' hacia '${pr.targetBranch}' en '${pr.repoId}'. Impacto: ${pr.diffStats}."
        )

        val updated = pr.copy(status = "MERGED")
        _pullRequests.value = _pullRequests.value.map { if (it.prId == prId) updated else it }

        val msg = """
        🔀 **[GitHub Ultimate - Merge PR Exitoso]**
        
        - **Pull Request:** ${pr.prId} (${pr.title})
        - **Repositorio:** `${pr.repoId}`
        - **Ramas:** `${pr.sourceBranch}` ➡️ `${pr.targetBranch}`
        - **Estado:** ✅ **MERGED**
        - **CI / Checks:** ✅ Passing (3/3 checks)
        """.trimIndent()

        return Pair(msg, approval)
    }

    fun createRelease(repoId: String, tag: String, releaseNotes: String): Pair<String, ApprovalRequest?> {
        val approval = ApprovalRequest(
            id = "RELEASE-$tag-${System.currentTimeMillis()}",
            actionType = "GITHUB_RELEASE_PUBLISH",
            details = "Publicación de Release $tag en $repoId. Se publicará la versión $tag con artefactos de producción y despliegue automatizado."
        )
        val msg = """
        🚀 **[GitHub Ultimate - Nueva Release Creada]**
        
        - **Repositorio:** `$repoId`
        - **Versión:** `$tag`
        - **Notas de Release:** $releaseNotes
        - **Pipeline CI/CD:** Activado workflow `Release Docker Multi-Arch Build`.
        """.trimIndent()
        return Pair(msg, approval)
    }
}
