package com.example.engine

import com.example.data.local.CodexLinuxWorktreeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DiffBlock(
    val fileName: String,
    val oldContent: String,
    val newContent: String,
    val isAdded: Boolean = false,
    val isModified: Boolean = true
)

class CodexLinuxEngine {

    private val _worktrees = MutableStateFlow<List<CodexLinuxWorktreeEntity>>(
        listOf(
            CodexLinuxWorktreeEntity(
                worktreeId = "WT-CODEX-01",
                path = "/workspace/worktrees/agent-architect",
                branch = "worktree/agent-architect",
                assignedAgent = "Codex-Architect-01",
                sandboxMode = "BUBBLEWRAP_BWRAP",
                diffOverview = "+450 -12 lines (8 files)",
                isolationStatus = "ISOLATED_RO_ROOTFS"
            ),
            CodexLinuxWorktreeEntity(
                worktreeId = "WT-CODEX-02",
                path = "/workspace/worktrees/agent-sec-jail",
                branch = "worktree/agent-sec-jail",
                assignedAgent = "Codex-Security-02",
                sandboxMode = "BUBBLEWRAP_BWRAP",
                diffOverview = "+220 -8 lines (3 files)",
                isolationStatus = "SECCOMP_STRICT_PID_NS"
            ),
            CodexLinuxWorktreeEntity(
                worktreeId = "WT-CODEX-03",
                path = "/workspace/worktrees/agent-compiler",
                branch = "worktree/agent-compiler",
                assignedAgent = "Codex-Compiler-03",
                sandboxMode = "BUBBLEWRAP_BWRAP",
                diffOverview = "+90 -0 lines (2 files)",
                isolationStatus = "ISOLATED_RO_ROOTFS"
            )
        )
    )
    val worktrees: StateFlow<List<CodexLinuxWorktreeEntity>> = _worktrees.asStateFlow()

    fun getSampleDiffs(): List<DiffBlock> {
        return listOf(
            DiffBlock(
                fileName = "ArchitectEngine.kt",
                oldContent = "// Legacy unverified blueprint\nfun plan() = \"Basic plan\"",
                newContent = "// THE ARCHITECT v2.5 with 20 sections & 14 shapes\nclass ArchitectEngine {\n    val shapes = listOf(ArchitectShape(...))\n    fun audit() = ...\n}"
            ),
            DiffBlock(
                fileName = "OpenSandboxEngine.kt",
                oldContent = "// Unisolated sub-process execution\nRuntime.getRuntime().exec(cmd)",
                newContent = "// Bubblewrap bwrap sandbox jail\nbwrap --ro-bind /usr /usr --unshare-all --uid 1000 --gid 1000 ..."
            )
        )
    }

    fun spawnWorktree(branch: String, agent: String): CodexLinuxWorktreeEntity {
        val id = "WT-CODEX-${_worktrees.value.size + 1}"
        val wt = CodexLinuxWorktreeEntity(
            worktreeId = id,
            path = "/workspace/worktrees/$branch",
            branch = branch,
            assignedAgent = agent,
            sandboxMode = "BUBBLEWRAP_BWRAP",
            diffOverview = "+0 -0 lines (new worktree)",
            isolationStatus = "ISOLATED_RO_ROOTFS"
        )
        _worktrees.value = listOf(wt) + _worktrees.value
        return wt
    }
}
