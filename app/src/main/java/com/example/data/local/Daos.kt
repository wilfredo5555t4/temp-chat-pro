package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow


@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun getAllSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: Long): ChatSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity): Long

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun clearMessagesForSession(sessionId: Long)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skill_registry ORDER BY name ASC")
    fun getAllSkills(): Flow<List<SkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkills(skills: List<SkillEntity>)

    @Update
    suspend fun updateSkill(skill: SkillEntity)

    @Query("SELECT * FROM skill_registry WHERE skillCode = :code LIMIT 1")
    suspend fun getSkillByCode(code: String): SkillEntity?
}

@Dao
interface KnowledgeDao {
    @Query("SELECT * FROM knowledge_docs ORDER BY indexedAt DESC")
    fun getAllKnowledgeDocs(): Flow<List<KnowledgeDocEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeDoc(doc: KnowledgeDocEntity): Long

    @Query("DELETE FROM knowledge_docs WHERE id = :docId")
    suspend fun deleteKnowledgeDoc(docId: Long)
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM indexed_documents ORDER BY indexedAt DESC")
    fun getAllIndexedDocs(): Flow<List<IndexedDocumentEntity>>

    @Query("SELECT * FROM indexed_documents WHERE docId = :docId LIMIT 1")
    suspend fun getDocumentById(docId: String): IndexedDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: IndexedDocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocuments(docs: List<IndexedDocumentEntity>)

    @Query("DELETE FROM indexed_documents WHERE docId = :docId")
    suspend fun deleteDocument(docId: String)

    @Query("SELECT * FROM extracted_facts WHERE docId = :docId")
    fun getFactsForDoc(docId: String): Flow<List<ExtractedFactEntity>>

    @Query("SELECT * FROM extracted_facts ORDER BY id DESC")
    fun getAllFacts(): Flow<List<ExtractedFactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacts(facts: List<ExtractedFactEntity>)

    @Query("DELETE FROM extracted_facts WHERE docId = :docId")
    suspend fun deleteFactsForDoc(docId: String)
}

@Dao
interface WorktreeDao {
    @Query("SELECT * FROM agent_worktrees ORDER BY lastActive DESC")
    fun getAllWorktrees(): Flow<List<AgentWorktreeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorktree(worktree: AgentWorktreeEntity): Long

    @Update
    suspend fun updateWorktree(worktree: AgentWorktreeEntity)
}

@Dao
interface ServerDao {
    @Query("SELECT * FROM server_nodes")
    fun getAllServerNodes(): Flow<List<ServerNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServerNodes(nodes: List<ServerNodeEntity>)

    @Update
    suspend fun updateServerNode(node: ServerNodeEntity)
}

@Dao
interface ApiProviderDao {
    @Query("SELECT * FROM api_providers ORDER BY priority ASC")
    fun getAllApiProviders(): Flow<List<ApiProviderEntity>>

    @Query("SELECT * FROM api_providers ORDER BY priority ASC")
    suspend fun getApiProvidersList(): List<ApiProviderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApiProvider(provider: ApiProviderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApiProviders(providers: List<ApiProviderEntity>)

    @Update
    suspend fun updateApiProvider(provider: ApiProviderEntity)

    @Query("SELECT * FROM api_providers WHERE providerId = :providerId LIMIT 1")
    suspend fun getProviderById(providerId: String): ApiProviderEntity?
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM linkwarden_bookmarks ORDER BY createdAt DESC")
    fun getAllBookmarks(): Flow<List<LinkwardenBookmarkEntity>>

    @Query("SELECT * FROM linkwarden_bookmarks WHERE collection = :collection ORDER BY createdAt DESC")
    fun getBookmarksByCollection(collection: String): Flow<List<LinkwardenBookmarkEntity>>

    @Query("SELECT * FROM linkwarden_bookmarks WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    suspend fun searchBookmarks(query: String): List<LinkwardenBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: LinkwardenBookmarkEntity)

    @Update
    suspend fun updateBookmark(bookmark: LinkwardenBookmarkEntity)

    @Query("DELETE FROM linkwarden_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)
}

@Dao
interface SystemDesignDao {
    @Query("SELECT * FROM system_design_chapters ORDER BY chapterId ASC")
    fun getAllChapters(): Flow<List<SystemDesignChapterEntity>>

    @Query("SELECT * FROM system_design_chapters WHERE chapterId = :id LIMIT 1")
    suspend fun getChapterById(id: Int): SystemDesignChapterEntity?

    @Query("SELECT * FROM system_design_chapters WHERE title LIKE '%' || :query || '%' OR keyPatterns LIKE '%' || :query || '%'")
    suspend fun searchChapters(query: String): List<SystemDesignChapterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapters(chapters: List<SystemDesignChapterEntity>)
}

@Dao
interface IngestionDao {
    @Query("SELECT * FROM ingested_knowledge_items ORDER BY ingestedAt DESC")
    fun getAllIngestedItems(): Flow<List<IngestedItemEntity>>

    @Query("SELECT * FROM ingested_knowledge_items WHERE title LIKE '%' || :query || '%' OR sourceUrlOrPath LIKE '%' || :query || '%'")
    suspend fun searchIngestedItems(query: String): List<IngestedItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: IngestedItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<IngestedItemEntity>)

    @Query("DELETE FROM ingested_knowledge_items WHERE itemId = :id")
    suspend fun deleteItem(id: String)

    @Query("DELETE FROM ingested_knowledge_items")
    suspend fun clearAll()
}

@Dao
interface MuApiDao {
    @Query("SELECT * FROM muapi_jobs ORDER BY createdAt DESC")
    fun getAllJobs(): Flow<List<MuApiJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: MuApiJobEntity)

    @Query("DELETE FROM muapi_jobs WHERE jobId = :id")
    suspend fun deleteJob(id: String)
}

@Dao
interface OpenMontageDao {
    @Query("SELECT * FROM open_montage_projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<OpenMontageProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: OpenMontageProjectEntity)

    @Query("DELETE FROM open_montage_projects WHERE projectId = :id")
    suspend fun deleteProject(id: String)
}

@Dao
interface NotebookLmDao {
    @Query("SELECT * FROM notebook_lm_podcasts ORDER BY createdAt DESC")
    fun getAllPodcasts(): Flow<List<NotebookLmPodcastEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPodcast(podcast: NotebookLmPodcastEntity)

    @Query("DELETE FROM notebook_lm_podcasts WHERE podcastId = :id")
    suspend fun deletePodcast(id: String)
}

@Dao
interface CreativeFlowDao {
    @Query("SELECT * FROM creative_flow_projects ORDER BY updatedAt DESC")
    fun getAllFlowItems(): Flow<List<CreativeFlowItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlowItem(item: CreativeFlowItemEntity)

    @Query("DELETE FROM creative_flow_projects WHERE flowId = :id")
    suspend fun deleteFlowItem(id: String)
}

@Dao
interface VibeVoiceDao {
    @Query("SELECT * FROM vibevoice_sessions ORDER BY createdAt DESC")
    fun getAllSessions(): Flow<List<VibeVoiceSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: VibeVoiceSessionEntity)

    @Query("DELETE FROM vibevoice_sessions WHERE sessionId = :id")
    suspend fun deleteSession(id: String)
}

@Dao
interface WhatsAppDao {
    @Query("SELECT * FROM whatsapp_leads ORDER BY updatedAt DESC")
    fun getAllLeads(): Flow<List<WhatsAppLeadEntity>>

    @Query("SELECT * FROM whatsapp_leads WHERE leadId = :id LIMIT 1")
    suspend fun getLeadById(id: String): WhatsAppLeadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: WhatsAppLeadEntity)

    @Update
    suspend fun updateLead(lead: WhatsAppLeadEntity)

    @Query("DELETE FROM whatsapp_leads WHERE leadId = :id")
    suspend fun deleteLead(id: String)
}

@Dao
interface LushaN8nDao {
    @Query("SELECT * FROM lusha_contacts ORDER BY enrichedAt DESC")
    fun getAllContacts(): Flow<List<LushaContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: LushaContactEntity)

    @Query("SELECT * FROM n8n_workflows ORDER BY updatedAt DESC")
    fun getAllWorkflows(): Flow<List<N8nWorkflowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflow(workflow: N8nWorkflowEntity)

    @Update
    suspend fun updateWorkflow(workflow: N8nWorkflowEntity)

    @Query("DELETE FROM n8n_workflows WHERE workflowId = :id")
    suspend fun deleteWorkflow(id: String)
}

@Dao
interface HlBuilderDao {
    @Query("SELECT * FROM hlbuilder_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<HlHomelabProjectEntity>>

    @Query("SELECT * FROM hlbuilder_projects WHERE projectId = :id LIMIT 1")
    suspend fun getProjectById(id: String): HlHomelabProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: HlHomelabProjectEntity)

    @Update
    suspend fun updateProject(project: HlHomelabProjectEntity)

    @Query("DELETE FROM hlbuilder_projects WHERE projectId = :id")
    suspend fun deleteProject(id: String)
}

@Dao
interface ArchitectDao {
    @Query("SELECT * FROM architect_blueprints ORDER BY updatedAt DESC")
    fun getAllBlueprints(): Flow<List<ArchitectBlueprintEntity>>

    @Query("SELECT * FROM architect_blueprints WHERE blueprintId = :id LIMIT 1")
    suspend fun getBlueprintById(id: String): ArchitectBlueprintEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlueprint(blueprint: ArchitectBlueprintEntity)

    @Update
    suspend fun updateBlueprint(blueprint: ArchitectBlueprintEntity)

    @Query("DELETE FROM architect_blueprints WHERE blueprintId = :id")
    suspend fun deleteBlueprint(id: String)
}

@Dao
interface GithubDao {
    @Query("SELECT * FROM github_repositories ORDER BY updatedAt DESC")
    fun getAllRepos(): Flow<List<GithubRepoEntity>>

    @Query("SELECT * FROM github_pull_requests ORDER BY createdAt DESC")
    fun getAllPullRequests(): Flow<List<GithubPrEntity>>

    @Query("SELECT * FROM github_workflows ORDER BY lastRunTime DESC")
    fun getAllWorkflows(): Flow<List<GithubWorkflowEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepo(repo: GithubRepoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPr(pr: GithubPrEntity)

    @Update
    suspend fun updatePr(pr: GithubPrEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflow(workflow: GithubWorkflowEntity)
}

@Dao
interface UtimDao {
    @Query("SELECT * FROM utim_snapshots ORDER BY timestamp DESC")
    fun getAllSnapshots(): Flow<List<UtimSnapshotEntity>>

    @Query("SELECT * FROM utim_subagents ORDER BY updatedAt DESC")
    fun getAllSubagents(): Flow<List<UtimSubagentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: UtimSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubagent(subagent: UtimSubagentEntity)

    @Update
    suspend fun updateSubagent(subagent: UtimSubagentEntity)

    @Query("DELETE FROM utim_snapshots WHERE snapshotId = :id")
    suspend fun deleteSnapshot(id: String)
}

@Dao
interface CodexLinuxDao {
    @Query("SELECT * FROM codex_linux_worktrees ORDER BY lastSyncTime DESC")
    fun getAllWorktrees(): Flow<List<CodexLinuxWorktreeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorktree(worktree: CodexLinuxWorktreeEntity)

    @Update
    suspend fun updateWorktree(worktree: CodexLinuxWorktreeEntity)

    @Query("DELETE FROM codex_linux_worktrees WHERE worktreeId = :id")
    suspend fun deleteWorktree(id: String)
}

@Dao
interface OpenSandboxDao {
    @Query("SELECT * FROM opensandbox_instances ORDER BY createdAt DESC")
    fun getAllSandboxes(): Flow<List<OpenSandboxInstanceEntity>>

    @Query("SELECT * FROM opensandbox_instances WHERE sandboxId = :id LIMIT 1")
    suspend fun getSandboxById(id: String): OpenSandboxInstanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSandbox(sandbox: OpenSandboxInstanceEntity)

    @Update
    suspend fun updateSandbox(sandbox: OpenSandboxInstanceEntity)

    @Query("DELETE FROM opensandbox_instances WHERE sandboxId = :id")
    suspend fun deleteSandbox(id: String)
}

@Dao
interface FrameworksHubDao {
    @Query("SELECT * FROM framework_agents ORDER BY updatedAt DESC")
    fun getAllAgents(): Flow<List<FrameworkAgentEntity>>

    @Query("SELECT * FROM framework_memories ORDER BY updatedTimestamp DESC")
    fun getAllMemories(): Flow<List<FrameworkMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgent(agent: FrameworkAgentEntity)

    @Update
    suspend fun updateAgent(agent: FrameworkAgentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: FrameworkMemoryEntity)

    @Query("DELETE FROM framework_memories WHERE memoryId = :id")
    suspend fun deleteMemory(id: String)
}

@Dao
interface PenechoCanvasDao {
    @Query("SELECT * FROM penecho_canvases ORDER BY updatedAt DESC")
    fun getAllCanvases(): Flow<List<PenechoCanvasEntity>>

    @Query("SELECT * FROM penecho_elements WHERE canvasId = :canvasId ORDER BY zIndex ASC")
    fun getElementsForCanvas(canvasId: String): Flow<List<PenechoElementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCanvas(canvas: PenechoCanvasEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertElement(element: PenechoElementEntity)

    @Query("DELETE FROM penecho_elements WHERE canvasId = :canvasId")
    suspend fun clearCanvasElements(canvasId: String)
}

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault_documents ORDER BY updatedAt DESC")
    fun getAllVaultDocs(): Flow<List<VaultDocumentEntity>>

    @Query("SELECT * FROM vault_documents WHERE vaultId = :id LIMIT 1")
    suspend fun getDocById(id: String): VaultDocumentEntity?

    @Query("SELECT * FROM vault_documents WHERE title LIKE '%' || :query || '%' OR rawContent LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    fun searchVault(query: String): Flow<List<VaultDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoc(doc: VaultDocumentEntity)

    @Update
    suspend fun updateDoc(doc: VaultDocumentEntity)

    @Query("DELETE FROM vault_documents WHERE vaultId = :id")
    suspend fun deleteDoc(id: String)
}

@Dao
interface KeyboardMacroDao {
    @Query("SELECT * FROM keyboard_macros ORDER BY usageCount DESC")
    fun getAllMacros(): Flow<List<KeyboardMacroEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMacro(macro: KeyboardMacroEntity)

    @Update
    suspend fun updateMacro(macro: KeyboardMacroEntity)

    @Query("DELETE FROM keyboard_macros WHERE macroId = :id")
    suspend fun deleteMacro(id: String)

    @Query("SELECT * FROM keyboard_intent_events ORDER BY timestamp DESC LIMIT 50")
    fun getRecentIntents(): Flow<List<KeyboardIntentEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun logIntent(event: KeyboardIntentEventEntity)
}

@Dao
interface SearchOsDao {
    @Query("SELECT * FROM search_os_documents ORDER BY ingestedAt DESC")
    fun getAllDocuments(): Flow<List<SearchOsDocumentEntity>>

    @Query("SELECT * FROM search_os_documents WHERE title LIKE '%' || :q || '%' OR contentSnippet LIKE '%' || :q || '%'")
    fun search(q: String): Flow<List<SearchOsDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: SearchOsDocumentEntity)

    @Query("DELETE FROM search_os_documents WHERE docId = :id")
    suspend fun deleteDocument(id: String)
}

@Dao
interface GrokCliDao {
    @Query("SELECT * FROM grok_sessions ORDER BY updatedAt DESC")
    fun getAllSessions(): Flow<List<GrokSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GrokSessionEntity)

    @Update
    suspend fun updateSession(session: GrokSessionEntity)
}

@Dao
interface ChatLlmDao {
    @Query("SELECT * FROM chatllm_apps ORDER BY createdAt DESC")
    fun getAllApps(): Flow<List<ChatLlmAppEntity>>

    @Query("SELECT * FROM chatllm_always_on_agents ORDER BY lastHeartbeat DESC")
    fun getAlwaysOnAgents(): Flow<List<ChatLlmAlwaysOnAgentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: ChatLlmAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgent(agent: ChatLlmAlwaysOnAgentEntity)

    @Update
    suspend fun updateAgent(agent: ChatLlmAlwaysOnAgentEntity)
}

@Dao
interface QrOcrDao {
    @Query("SELECT * FROM qr_ocr_scans ORDER BY scannedAt DESC")
    fun getAllScans(): Flow<List<QrOcrScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: QrOcrScanEntity)

    @Query("DELETE FROM qr_ocr_scans WHERE scanId = :id")
    suspend fun deleteScan(id: String)
}

@Dao
interface DeepSeekHarnessDao {
    // Plugins
    @Query("SELECT * FROM deepseek_harness_plugins ORDER BY installedAt DESC")
    fun getAllPlugins(): Flow<List<DeepSeekHarnessPluginEntity>>

    @Query("SELECT * FROM deepseek_harness_plugins WHERE isEnabled = 1")
    fun getActivePlugins(): Flow<List<DeepSeekHarnessPluginEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlugin(plugin: DeepSeekHarnessPluginEntity)

    @Update
    suspend fun updatePlugin(plugin: DeepSeekHarnessPluginEntity)

    @Query("UPDATE deepseek_harness_plugins SET isEnabled = :enabled WHERE pluginId = :id")
    suspend fun setPluginEnabled(id: String, enabled: Boolean)

    @Query("DELETE FROM deepseek_harness_plugins WHERE pluginId = :id")
    suspend fun deletePlugin(id: String)

    // Cordis Flows
    @Query("SELECT * FROM deepseek_harness_flows ORDER BY lastRunTimestamp DESC")
    fun getAllFlows(): Flow<List<DeepSeekHarnessFlowEntity>>

    @Query("SELECT * FROM deepseek_harness_flows WHERE name LIKE :name LIMIT 1")
    suspend fun getFlowByName(name: String): DeepSeekHarnessFlowEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlow(flow: DeepSeekHarnessFlowEntity)

    @Update
    suspend fun updateFlow(flow: DeepSeekHarnessFlowEntity)

    // Web UI
    @Query("SELECT * FROM deepseek_webui_sessions ORDER BY lastActivityAt DESC LIMIT 1")
    fun getWebUiSession(): Flow<DeepSeekWebUiSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebUiSession(session: DeepSeekWebUiSessionEntity)

    // Executions
    @Query("SELECT * FROM deepseek_harness_executions ORDER BY timestamp DESC LIMIT 50")
    fun getRecentExecutions(): Flow<List<DeepSeekHarnessExecutionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun logExecution(execution: DeepSeekHarnessExecutionEntity)
}

@Dao
interface SpeedSearchDao {
    @Query("SELECT * FROM speed_search_jobs ORDER BY timestamp DESC LIMIT 50")
    fun getAllJobs(): Flow<List<SpeedSearchJobEntity>>

    @Query("SELECT * FROM speed_search_jobs WHERE jobId = :id")
    suspend fun getJobById(id: String): SpeedSearchJobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: SpeedSearchJobEntity)

    @Query("DELETE FROM speed_search_jobs WHERE jobId = :id")
    suspend fun deleteJob(id: String)

    @Query("DELETE FROM speed_search_jobs")
    suspend fun clearHistory()
}

@Dao
interface ImperialKnowledgeBaseDao {
    @Query("SELECT * FROM imperial_knowledge_entries ORDER BY id ASC")
    fun getAllEntries(): Flow<List<ImperialKnowledgeEntryEntity>>

    @Query("SELECT * FROM imperial_knowledge_entries WHERE category = :category ORDER BY id ASC")
    fun getEntriesByCategory(category: String): Flow<List<ImperialKnowledgeEntryEntity>>

    @Query("SELECT * FROM imperial_knowledge_entries WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY qualityScore DESC, id ASC")
    fun searchEntries(query: String): Flow<List<ImperialKnowledgeEntryEntity>>

    @Query("SELECT * FROM imperial_knowledge_entries WHERE id = :id")
    suspend fun getEntryById(id: String): ImperialKnowledgeEntryEntity?

    @Query("SELECT * FROM imperial_knowledge_entries WHERE contentHash = :hash LIMIT 1")
    suspend fun getEntryByHash(hash: String): ImperialKnowledgeEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<ImperialKnowledgeEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: ImperialKnowledgeEntryEntity)

    @Update
    suspend fun updateEntry(entry: ImperialKnowledgeEntryEntity)

    @Query("DELETE FROM imperial_knowledge_entries WHERE id = :id")
    suspend fun deleteEntry(id: String)

    @Query("SELECT COUNT(*) FROM imperial_knowledge_entries")
    suspend fun countEntries(): Int

    @Query("SELECT * FROM imperial_knowledge_topics ORDER BY entryCount DESC")
    fun getAllTopics(): Flow<List<ImperialKnowledgeTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<ImperialKnowledgeTopicEntity>)

    @Query("DELETE FROM imperial_knowledge_entries")
    suspend fun clearAllEntries()

    // ─────────────────────────────────────────────────────────────
    // 80 TECHNICAL BOOKS OPERATIONS (libros_80_exactos.json)
    // ─────────────────────────────────────────────────────────────
    @Query("SELECT * FROM imperial_technical_books ORDER BY id ASC")
    fun getAllBooks(): Flow<List<ImperialBookEntryEntity>>

    @Query("SELECT * FROM imperial_technical_books WHERE category = :category ORDER BY year DESC, id ASC")
    fun getBooksByCategory(category: String): Flow<List<ImperialBookEntryEntity>>

    @Query("SELECT * FROM imperial_technical_books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY qualityScore DESC, year DESC")
    fun searchBooks(query: String): Flow<List<ImperialBookEntryEntity>>

    @Query("SELECT * FROM imperial_technical_books WHERE id = :id")
    suspend fun getBookById(id: String): ImperialBookEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<ImperialBookEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: ImperialBookEntryEntity)

    @Update
    suspend fun updateBook(book: ImperialBookEntryEntity)

    @Query("SELECT COUNT(*) FROM imperial_technical_books")
    suspend fun countBooks(): Int

    @Query("DELETE FROM imperial_technical_books")
    suspend fun clearAllBooks()
}

@Dao
interface DistributedTopologyDao {
    @Query("SELECT * FROM neki_topology_configs WHERE configId = :id LIMIT 1")
    fun getTopologyConfig(id: String = "top_default_pg"): Flow<DistributedTopologyConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopologyConfig(config: DistributedTopologyConfigEntity)

    @Update
    suspend fun updateTopologyConfig(config: DistributedTopologyConfigEntity)

    // Shard Groups
    @Query("SELECT * FROM neki_shard_groups ORDER BY hexRangeStart ASC")
    fun getAllShardGroups(): Flow<List<ShardGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShardGroups(groups: List<ShardGroupEntity>)

    @Update
    suspend fun updateShardGroup(group: ShardGroupEntity)

    // Table Topologies
    @Query("SELECT * FROM neki_table_topologies ORDER BY tableName ASC")
    fun getAllTableTopologies(): Flow<List<TableTopologyEntity>>

    @Query("SELECT * FROM neki_table_topologies WHERE tableName = :tableName LIMIT 1")
    suspend fun getTableTopology(tableName: String): TableTopologyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTableTopologies(tables: List<TableTopologyEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTableTopology(table: TableTopologyEntity)

    @Update
    suspend fun updateTableTopology(table: TableTopologyEntity)

    // Live Migration Jobs
    @Query("SELECT * FROM neki_migration_jobs ORDER BY createdAt DESC")
    fun getAllMigrationJobs(): Flow<List<LiveMigrationJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMigrationJob(job: LiveMigrationJobEntity)

    @Update
    suspend fun updateMigrationJob(job: LiveMigrationJobEntity)
}

@Dao
interface GithubWorkflowSecurityDao {
    @Query("SELECT * FROM gh_workflow_audits ORDER BY auditedAt DESC")
    fun getAllAudits(): Flow<List<GithubWorkflowAuditEntity>>

    @Query("SELECT * FROM gh_workflow_audits WHERE id = :id LIMIT 1")
    suspend fun getAuditById(id: String): GithubWorkflowAuditEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudit(audit: GithubWorkflowAuditEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudits(audits: List<GithubWorkflowAuditEntity>)

    @Query("DELETE FROM gh_workflow_audits WHERE id = :id")
    suspend fun deleteAudit(id: String)

    @Query("SELECT * FROM gh_security_issues WHERE workflowId = :workflowId ORDER BY severity ASC")
    fun getIssuesByWorkflow(workflowId: String): Flow<List<WorkflowSecurityIssueEntity>>

    @Query("SELECT * FROM gh_security_issues ORDER BY createdAt DESC")
    fun getAllIssues(): Flow<List<WorkflowSecurityIssueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssues(issues: List<WorkflowSecurityIssueEntity>)

    @Query("DELETE FROM gh_security_issues WHERE workflowId = :workflowId")
    suspend fun deleteIssuesByWorkflow(workflowId: String)
}

@Dao
interface SshDao {
    // Profiles
    @Query("SELECT * FROM ssh_profiles ORDER BY isFavorite DESC, lastConnectedAt DESC, createdAt DESC")
    fun getAllProfiles(): Flow<List<SshProfileEntity>>

    @Query("SELECT * FROM ssh_profiles WHERE id = :id")
    suspend fun getProfileById(id: String): SshProfileEntity?

    @Query("SELECT * FROM ssh_profiles WHERE name LIKE :name LIMIT 1")
    suspend fun getProfileByName(name: String): SshProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SshProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<SshProfileEntity>)

    @Query("DELETE FROM ssh_profiles WHERE id = :id")
    suspend fun deleteProfile(id: String)

    @Query("UPDATE ssh_profiles SET lastConnectedAt = :timestamp WHERE id = :id")
    suspend fun updateLastConnected(id: String, timestamp: Long = System.currentTimeMillis())

    // Keys
    @Query("SELECT * FROM ssh_keys ORDER BY createdAt DESC")
    fun getAllKeys(): Flow<List<SshKeyEntity>>

    @Query("SELECT * FROM ssh_keys WHERE id = :id")
    suspend fun getKeyById(id: String): SshKeyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKey(key: SshKeyEntity)

    @Query("DELETE FROM ssh_keys WHERE id = :id")
    suspend fun deleteKey(id: String)

    // Session Logs
    @Query("SELECT * FROM ssh_session_logs ORDER BY startedAt DESC LIMIT 50")
    fun getRecentLogs(): Flow<List<SshSessionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SshSessionLogEntity)
}

@Dao
interface NetworkDiagnosticsDao {
    // Probes
    @Query("SELECT * FROM net_probe_results ORDER BY timestamp DESC LIMIT 50")
    fun getAllProbeResults(): Flow<List<NetworkProbeResultEntity>>

    @Query("SELECT * FROM net_probe_results WHERE probeId = :id")
    suspend fun getProbeById(id: String): NetworkProbeResultEntity?

    @Query("SELECT * FROM net_probe_results WHERE targetHost LIKE :host ORDER BY timestamp DESC LIMIT 10")
    fun getProbesByHost(host: String): Flow<List<NetworkProbeResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProbe(probe: NetworkProbeResultEntity)

    @Query("DELETE FROM net_probe_results WHERE probeId = :id")
    suspend fun deleteProbe(id: String)

    @Query("DELETE FROM net_probe_results")
    suspend fun clearAllProbes()

    // Hops
    @Query("SELECT * FROM net_probe_hops WHERE probeId = :probeId ORDER BY hopIndex ASC")
    fun getHopsForProbe(probeId: String): Flow<List<NetworkHopEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHops(hops: List<NetworkHopEntity>)

    @Query("DELETE FROM net_probe_hops WHERE probeId = :probeId")
    suspend fun deleteHopsForProbe(probeId: String)

    // Daemon Config
    @Query("SELECT * FROM net_daemon_configs WHERE id = 'default_daemon'")
    fun getDaemonConfig(): Flow<NetworkDaemonConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDaemonConfig(config: NetworkDaemonConfigEntity)
}

@Dao
interface CodeStudioDao {
    // Files
    @Query("SELECT * FROM code_studio_files ORDER BY lastModified DESC")
    fun getAllFiles(): Flow<List<CodeStudioFileEntity>>

    @Query("SELECT * FROM code_studio_files WHERE filePath = :path")
    suspend fun getFileByPath(path: String): CodeStudioFileEntity?

    @Query("SELECT * FROM code_studio_files WHERE projectId = :projectId ORDER BY filePath ASC")
    fun getFilesByProject(projectId: String): Flow<List<CodeStudioFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: CodeStudioFileEntity)

    @Query("DELETE FROM code_studio_files WHERE filePath = :path")
    suspend fun deleteFile(path: String)

    // Projects
    @Query("SELECT * FROM code_studio_projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<CodeStudioProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: CodeStudioProjectEntity)

    // Build Jobs
    @Query("SELECT * FROM code_studio_build_jobs ORDER BY startedAt DESC LIMIT 20")
    fun getAllBuildJobs(): Flow<List<CodeStudioBuildJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildJob(job: CodeStudioBuildJobEntity)

    @Query("SELECT * FROM code_studio_build_jobs WHERE id = :jobId")
    suspend fun getBuildJobById(jobId: String): CodeStudioBuildJobEntity?

    // AI Proposals
    @Query("SELECT * FROM code_studio_ai_proposals ORDER BY timestamp DESC LIMIT 20")
    fun getAllProposals(): Flow<List<CodeStudioAiProposalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProposal(proposal: CodeStudioAiProposalEntity)

    @Query("UPDATE code_studio_ai_proposals SET status = :status WHERE id = :proposalId")
    suspend fun updateProposalStatus(proposalId: String, status: String)
}

@Dao
interface VibeStudioDao {
    // Projects
    @Query("SELECT * FROM vibe_app_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<VibeAppProjectEntity>>

    @Query("SELECT * FROM vibe_app_projects WHERE id = :projectId")
    suspend fun getProjectById(projectId: String): VibeAppProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: VibeAppProjectEntity)

    @Query("DELETE FROM vibe_app_projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    // Store Listings
    @Query("SELECT * FROM vibe_store_listings WHERE projectId = :projectId LIMIT 1")
    suspend fun getStoreListingByProject(projectId: String): VibeStoreListingEntity?

    @Query("SELECT * FROM vibe_store_listings ORDER BY lastGeneratedAt DESC")
    fun getAllStoreListings(): Flow<List<VibeStoreListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStoreListing(listing: VibeStoreListingEntity)

    // Monetization
    @Query("SELECT * FROM vibe_monetization_configs WHERE projectId = :projectId LIMIT 1")
    suspend fun getMonetizationConfig(projectId: String): VibeMonetizationConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonetizationConfig(config: VibeMonetizationConfigEntity)

    // Deployment Logs
    @Query("SELECT * FROM vibe_deployment_logs ORDER BY deployedAt DESC LIMIT 30")
    fun getAllDeploymentLogs(): Flow<List<VibeDeploymentLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeploymentLog(log: VibeDeploymentLogEntity)
}

@Dao
interface ImperialPlansDao {
    @Query("SELECT * FROM imperial_user_plans WHERE id = 'current_user_plan' LIMIT 1")
    fun getPlan(): Flow<ImperialUserPlanEntity?>

    @Query("SELECT * FROM imperial_user_plans WHERE id = 'current_user_plan' LIMIT 1")
    suspend fun getPlanSync(): ImperialUserPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlan(plan: ImperialUserPlanEntity)

    @Query("SELECT * FROM imperial_community_collaboration WHERE id = 'community_metrics_singleton' LIMIT 1")
    fun getCommunityMetrics(): Flow<CommunityCollaborationEntity?>

    @Query("SELECT * FROM imperial_community_collaboration WHERE id = 'community_metrics_singleton' LIMIT 1")
    suspend fun getCommunityMetricsSync(): CommunityCollaborationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityMetrics(metrics: CommunityCollaborationEntity)
}

@Dao
interface InfiniteSystemDao {
    // Folders
    @Query("SELECT * FROM infinite_folders ORDER BY name ASC")
    fun getAllFolders(): Flow<List<InfiniteFolderEntity>>

    @Query("SELECT * FROM infinite_folders WHERE folderId = :folderId LIMIT 1")
    suspend fun getFolderById(folderId: String): InfiniteFolderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateFolder(folder: InfiniteFolderEntity)

    @Delete
    suspend fun deleteFolder(folder: InfiniteFolderEntity)

    // Memory Nodes
    @Query("SELECT * FROM infinite_memory_nodes ORDER BY createdAt DESC")
    fun getAllMemoryNodes(): Flow<List<InfiniteMemoryNodeEntity>>

    @Query("SELECT * FROM infinite_memory_nodes WHERE folderId = :folderId ORDER BY createdAt DESC")
    fun getMemoryNodesByFolder(folderId: String): Flow<List<InfiniteMemoryNodeEntity>>

    @Query("SELECT * FROM infinite_memory_nodes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' OR semanticTagsCsv LIKE '%' || :query || '%'")
    fun searchMemory(query: String): Flow<List<InfiniteMemoryNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemoryNode(node: InfiniteMemoryNodeEntity)

    // Missions DAG
    @Query("SELECT * FROM infinite_missions_dag ORDER BY createdAt DESC")
    fun getAllMissions(): Flow<List<InfiniteMissionDagEntity>>

    @Query("SELECT * FROM infinite_missions_dag WHERE missionId = :id LIMIT 1")
    suspend fun getMissionById(id: String): InfiniteMissionDagEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMission(mission: InfiniteMissionDagEntity)

    // Swarm Debates
    @Query("SELECT * FROM infinite_swarm_debates ORDER BY createdAt DESC")
    fun getAllSwarmDebates(): Flow<List<InfiniteSwarmDebateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwarmDebate(debate: InfiniteSwarmDebateEntity)

    // Invented Methods
    @Query("SELECT * FROM infinite_invented_methods ORDER BY createdAt DESC")
    fun getAllInventedMethods(): Flow<List<InfiniteInventedMethodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventedMethod(method: InfiniteInventedMethodEntity)

    // Observability Digital Twin
    @Query("SELECT * FROM infinite_observability_twins WHERE twinId = 'digital_twin_master' LIMIT 1")
    fun getDigitalTwin(): Flow<InfiniteObservabilityTwinEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateDigitalTwin(twin: InfiniteObservabilityTwinEntity)

    // Theme Settings
    @Query("SELECT * FROM infinite_theme_settings WHERE id = 'active_theme_config' LIMIT 1")
    fun getThemeSettings(): Flow<InfiniteThemeSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveThemeSettings(settings: InfiniteThemeSettingsEntity)
}

@Dao
interface SdlcDao {
    @Query("SELECT * FROM sdlc_projects WHERE projectId = :projectId LIMIT 1")
    fun getProject(projectId: String): Flow<SdlcProjectEntity?>

    @Query("SELECT * FROM sdlc_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<SdlcProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProject(project: SdlcProjectEntity)

    @Query("SELECT * FROM sdlc_log_events ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<SdlcLogEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SdlcLogEventEntity)

    @Query("DELETE FROM sdlc_log_events")
    suspend fun clearLogs()
}

@Dao
interface PredictionTradingDao {
    @Query("SELECT * FROM prediction_trading_accounts WHERE accountId = :accountId LIMIT 1")
    fun getAccount(accountId: String): Flow<PredictionTradingAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAccount(account: PredictionTradingAccountEntity)

    @Query("SELECT * FROM prediction_signals ORDER BY timestamp DESC")
    fun getAllSignals(): Flow<List<PredictionSignalEntity>>

    @Query("SELECT * FROM prediction_signals WHERE assetType = :assetType ORDER BY timestamp DESC")
    fun getSignalsByAsset(assetType: String): Flow<List<PredictionSignalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignal(signal: PredictionSignalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignals(signals: List<PredictionSignalEntity>)

    @Query("SELECT * FROM prediction_trades ORDER BY createdAt DESC")
    fun getAllTrades(): Flow<List<PredictionTradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrade(trade: PredictionTradeEntity)

    @Query("UPDATE prediction_trades SET status = :status, exitPrice = :exitPrice, pnl = :pnl, resolvedAt = :resolvedAt WHERE tradeId = :tradeId")
    suspend fun resolveTrade(tradeId: String, status: String, exitPrice: Double, pnl: Double, resolvedAt: Long)
}

@Dao
interface OpenBotGovernanceDao {
    @Query("SELECT * FROM openbot_agents ORDER BY createdAt ASC")
    fun getAllAgents(): Flow<List<OpenBotAgentEntity>>

    @Query("SELECT * FROM openbot_agents WHERE agentId = :agentId LIMIT 1")
    fun getAgentById(agentId: String): Flow<OpenBotAgentEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAgent(agent: OpenBotAgentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAgents(agents: List<OpenBotAgentEntity>)

    @Query("DELETE FROM openbot_agents WHERE agentId = :agentId")
    suspend fun deleteAgent(agentId: String)

    @Query("SELECT * FROM openbot_policies ORDER BY priority ASC")
    fun getAllPolicies(): Flow<List<OpenBotPolicyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePolicy(policy: OpenBotPolicyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePolicies(policies: List<OpenBotPolicyEntity>)

    @Query("DELETE FROM openbot_policies WHERE policyId = :policyId")
    suspend fun deletePolicy(policyId: String)

    @Query("SELECT * FROM openbot_audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<OpenBotAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: OpenBotAuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<OpenBotAuditLogEntity>)

    @Query("UPDATE openbot_audit_logs SET decision = :decision, isApprovedByHuman = :isApproved WHERE auditId = :auditId")
    suspend fun updateAuditDecision(auditId: String, decision: String, isApproved: Boolean)
}

@Dao
interface RespanDao {
    @Query("SELECT * FROM respan_traces ORDER BY timestamp DESC LIMIT 100")
    fun getRecentTraces(): Flow<List<RespanTraceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrace(trace: RespanTraceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTraces(traces: List<RespanTraceEntity>)

    @Query("SELECT * FROM respan_evals ORDER BY overallRank ASC")
    fun getAllEvals(): Flow<List<RespanEvalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvals(evals: List<RespanEvalEntity>)

    @Query("SELECT * FROM respan_prompts ORDER BY createdAt DESC")
    fun getAllPrompts(): Flow<List<RespanPromptVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePrompt(prompt: RespanPromptVersionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePrompts(prompts: List<RespanPromptVersionEntity>)

    @Query("SELECT * FROM respan_local_savings ORDER BY savedUsd DESC")
    fun getAllLocalSavings(): Flow<List<RespanLocalSavingsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLocalSavings(savings: List<RespanLocalSavingsEntity>)
}

@Dao
interface GuidedIdeDao {
    @Query("SELECT * FROM guided_ide_snippets ORDER BY updatedAt DESC")
    fun getAllSnippets(): Flow<List<GuidedIdeSnippetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSnippet(snippet: GuidedIdeSnippetEntity)

    @Query("SELECT * FROM guided_ide_suggestions ORDER BY number ASC")
    fun getAllSuggestions(): Flow<List<GuidedIdeSuggestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSuggestions(suggestions: List<GuidedIdeSuggestionEntity>)

    @Query("UPDATE guided_ide_suggestions SET isApplied = 1 WHERE number = :suggestionNumber")
    suspend fun markSuggestionApplied(suggestionNumber: Int)

    @Query("SELECT * FROM guided_ide_diagram_nodes WHERE diagramType = :type")
    fun getNodesByDiagramType(type: String): Flow<List<GuidedIdeDiagramNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNodes(nodes: List<GuidedIdeDiagramNodeEntity>)

    @Query("SELECT * FROM guided_ide_routes WHERE diagramType = :type")
    fun getRoutesByDiagramType(type: String): Flow<List<GuidedIdeRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveRoutes(routes: List<GuidedIdeRouteEntity>)
}

@Dao
interface DocEtlDao {
    @Query("SELECT * FROM docetl_pipelines ORDER BY createdAt DESC")
    fun getAllPipelines(): Flow<List<DocEtlPipelineEntity>>

    @Query("SELECT * FROM docetl_pipelines WHERE id = :pipelineId LIMIT 1")
    suspend fun getPipelineById(pipelineId: String): DocEtlPipelineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePipeline(pipeline: DocEtlPipelineEntity)

    @Query("SELECT * FROM docetl_documents WHERE pipelineId = :pipelineId")
    fun getDocumentsByPipeline(pipelineId: String): Flow<List<DocEtlDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDocuments(docs: List<DocEtlDocumentEntity>)

    @Query("SELECT * FROM docetl_optimizations WHERE pipelineId = :pipelineId")
    fun getOptimizationsByPipeline(pipelineId: String): Flow<List<DocEtlOptimizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOptimizations(optimizations: List<DocEtlOptimizationEntity>)

    @Query("SELECT * FROM docetl_execution_metrics WHERE pipelineId = :pipelineId ORDER BY timestamp DESC")
    fun getMetricsByPipeline(pipelineId: String): Flow<List<DocEtlExecutionMetricEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveMetric(metric: DocEtlExecutionMetricEntity)
}

@Dao
interface HyperExtractDao {
    @Query("SELECT * FROM hyper_extract_documents ORDER BY updatedAt DESC")
    fun getAllDocuments(): Flow<List<HyperExtractDocumentEntity>>

    @Query("SELECT * FROM hyper_extract_documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: String): HyperExtractDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDocument(doc: HyperExtractDocumentEntity)

    @Query("DELETE FROM hyper_extract_documents WHERE id = :id")
    suspend fun deleteDocument(id: String)

    @Query("SELECT * FROM hyper_extract_nodes WHERE documentId = :docId")
    fun getNodesForDocument(docId: String): Flow<List<HyperExtractNodeEntity>>

    @Query("SELECT * FROM hyper_extract_nodes ORDER BY degreeCentrality DESC")
    fun getAllNodes(): Flow<List<HyperExtractNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNodes(nodes: List<HyperExtractNodeEntity>)

    @Query("DELETE FROM hyper_extract_nodes WHERE documentId = :docId")
    suspend fun deleteNodesForDocument(docId: String)

    @Query("SELECT * FROM hyper_extract_edges WHERE documentId = :docId")
    fun getEdgesForDocument(docId: String): Flow<List<HyperExtractEdgeEntity>>

    @Query("SELECT * FROM hyper_extract_edges")
    fun getAllEdges(): Flow<List<HyperExtractEdgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveEdges(edges: List<HyperExtractEdgeEntity>)

    @Query("DELETE FROM hyper_extract_edges WHERE documentId = :docId")
    suspend fun deleteEdgesForDocument(docId: String)

    @Query("SELECT * FROM hyper_extract_templates ORDER BY domain ASC, name ASC")
    fun getAllTemplates(): Flow<List<HyperExtractTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTemplates(templates: List<HyperExtractTemplateEntity>)

    @Query("SELECT * FROM hyper_extract_evolution_logs ORDER BY timestamp DESC")
    fun getAllEvolutionLogs(): Flow<List<HyperExtractEvolutionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveEvolutionLog(log: HyperExtractEvolutionLogEntity)
}

@Dao
interface SecurityDao {
    // Vulnerability Scans
    @Query("SELECT * FROM security_vulnerability_scans ORDER BY timestamp DESC")
    fun getAllVulnerabilityScans(): Flow<List<SecurityVulnerabilityScanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVulnerabilityScan(scan: SecurityVulnerabilityScanEntity)

    // Secret Scan Results
    @Query("SELECT * FROM security_secret_scan_results ORDER BY timestamp DESC")
    fun getAllSecretScanResults(): Flow<List<SecuritySecretScanResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSecretScanResult(result: SecuritySecretScanResultEntity)

    // Honey Tokens
    @Query("SELECT * FROM security_honey_tokens ORDER BY createdAt DESC")
    fun getAllHoneyTokens(): Flow<List<SecurityHoneyTokenEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHoneyToken(token: SecurityHoneyTokenEntity)

    @Query("UPDATE security_honey_tokens SET accessCount = accessCount + 1, lastTriggeredAt = :triggerTime, lastTriggerSource = :source WHERE id = :id")
    suspend fun recordHoneyTokenTrigger(id: String, triggerTime: Long, source: String)

    // Agent Vault Secrets
    @Query("SELECT * FROM security_agent_vault_secrets ORDER BY name ASC")
    fun getAllAgentVaultSecrets(): Flow<List<SecurityAgentVaultSecretEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAgentVaultSecret(secret: SecurityAgentVaultSecretEntity)

    @Query("UPDATE security_agent_vault_secrets SET injectionCount = injectionCount + 1, lastInjectedAt = :injectionTime WHERE id = :id")
    suspend fun recordVaultInjection(id: String, injectionTime: Long)

    // Hardening Reports
    @Query("SELECT * FROM security_hardening_reports ORDER BY timestamp DESC")
    fun getAllHardeningReports(): Flow<List<SecurityHardeningReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveHardeningReport(report: SecurityHardeningReportEntity)

    // Compliance Reports
    @Query("SELECT * FROM security_compliance_reports ORDER BY framework ASC")
    fun getAllComplianceReports(): Flow<List<SecurityComplianceReportEntity>>

    @Query("SELECT * FROM security_compliance_reports WHERE framework = :framework LIMIT 1")
    suspend fun getComplianceReportByFramework(framework: String): SecurityComplianceReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveComplianceReport(report: SecurityComplianceReportEntity)

    // Audit Trails
    @Query("SELECT * FROM security_audit_trails ORDER BY timestamp DESC LIMIT 100")
    fun getRecentAuditTrails(): Flow<List<SecurityAuditTrailEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordAuditTrail(event: SecurityAuditTrailEntity)
}

@Dao
interface MultiToolsDao {
    // 1. SEO Intelligence
    @Query("SELECT * FROM seo_audits ORDER BY auditedAt DESC")
    fun getAllSeoAudits(): Flow<List<SeoAuditEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeoAudit(audit: SeoAuditEntity)

    @Query("SELECT * FROM seo_keywords ORDER BY searchVolume DESC")
    fun getAllSeoKeywords(): Flow<List<SeoKeywordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeoKeyword(keyword: SeoKeywordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeoKeywords(keywords: List<SeoKeywordEntity>)

    @Query("SELECT * FROM seo_competitors ORDER BY marketOverlapScore DESC")
    fun getAllSeoCompetitors(): Flow<List<SeoCompetitorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeoCompetitor(competitor: SeoCompetitorEntity)

    // 2. Ad-Block Imperial
    @Query("SELECT * FROM adblock_rules ORDER BY hitCount DESC")
    fun getAllAdBlockRules(): Flow<List<AdBlockRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdBlockRule(rule: AdBlockRuleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdBlockRules(rules: List<AdBlockRuleEntity>)

    @Query("UPDATE adblock_rules SET hitCount = hitCount + 1 WHERE domainPattern = :pattern")
    suspend fun incrementRuleHit(pattern: String)

    @Query("SELECT * FROM adblock_sessions ORDER BY startedAt DESC LIMIT 1")
    fun getLatestAdBlockSession(): Flow<AdBlockSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAdBlockSession(session: AdBlockSessionEntity)

    // 3. M3 Expressive Design
    @Query("SELECT * FROM m3_design_projects ORDER BY updatedAt DESC")
    fun getAllDesignProjects(): Flow<List<M3DesignProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesignProject(project: M3DesignProjectEntity)

    @Query("SELECT * FROM m3_design_components WHERE projectId = :projectId ORDER BY zIndex ASC")
    fun getComponentsForProject(projectId: String): Flow<List<M3DesignComponentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesignComponent(component: M3DesignComponentEntity)

    // 4. Transcription Jobs
    @Query("SELECT * FROM transcription_jobs ORDER BY createdAt DESC")
    fun getAllTranscriptionJobs(): Flow<List<TranscriptionJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranscriptionJob(job: TranscriptionJobEntity)

    // 5. Device Mockups
    @Query("SELECT * FROM device_mockups ORDER BY createdAt DESC")
    fun getAllDeviceMockups(): Flow<List<DeviceMockupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeviceMockup(mockup: DeviceMockupEntity)

    // 6. OpenAPI to MCP
    @Query("SELECT * FROM openapi_mcp_servers ORDER BY createdAt DESC")
    fun getAllOpenApiMcpServers(): Flow<List<OpenApiMcpServerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpenApiMcpServer(server: OpenApiMcpServerEntity)

    // 7. Overlay Config
    @Query("SELECT * FROM overlay_configs WHERE id = 'imperial_overlay_default' LIMIT 1")
    fun getOverlayConfig(): Flow<OverlayConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOverlayConfig(config: OverlayConfigEntity)
}

@Dao
interface MathScienceDao {
    @Query("SELECT * FROM math_derivations ORDER BY createdAt DESC")
    fun getAllDerivations(): Flow<List<MathDerivationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDerivation(derivation: MathDerivationEntity)

    @Query("SELECT * FROM math_equations ORDER BY createdAt DESC")
    fun getAllEquations(): Flow<List<MathEquationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquation(equation: MathEquationEntity)

    @Query("SELECT * FROM scientific_verifications ORDER BY createdAt DESC")
    fun getAllVerifications(): Flow<List<ScientificVerificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerification(verification: ScientificVerificationEntity)

    @Query("SELECT * FROM scientific_papers ORDER BY createdAt DESC")
    fun getAllPapers(): Flow<List<ScientificPaperEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaper(paper: ScientificPaperEntity)

    @Query("SELECT * FROM science_discipline_topics ORDER BY createdAt ASC")
    fun getAllDisciplineTopics(): Flow<List<ScienceDisciplineTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDisciplineTopics(topics: List<ScienceDisciplineTopicEntity>)
}

@Dao
interface UniversalKnowledgeDao {
    @Query("SELECT * FROM universal_knowledge_entries ORDER BY createdAt DESC")
    fun getAllKnowledgeEntries(): Flow<List<UniversalKnowledgeEntity>>

    @Query("SELECT * FROM universal_knowledge_entries WHERE domain = :domain ORDER BY createdAt DESC")
    fun getEntriesByDomain(domain: String): Flow<List<UniversalKnowledgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeEntry(entry: UniversalKnowledgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnowledgeEntries(entries: List<UniversalKnowledgeEntity>)
}

@Dao
interface ExecutiveCouncilDao {
    // Miembros del Consejo
    @Query("SELECT * FROM executive_council_members ORDER BY roleId ASC")
    fun getAllMembers(): Flow<List<ExecutiveMemberEntity>>

    @Query("SELECT * FROM executive_council_members WHERE roleId = :roleId LIMIT 1")
    suspend fun getMember(roleId: String): ExecutiveMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<ExecutiveMemberEntity>)

    @Update
    suspend fun updateMember(member: ExecutiveMemberEntity)

    // Memoria Episódica
    @Query("SELECT * FROM executive_episodic_memories ORDER BY timestamp DESC")
    fun getAllMemories(): Flow<List<ExecutiveEpisodicMemoryEntity>>

    @Query("SELECT * FROM executive_episodic_memories WHERE roleId = :roleId ORDER BY timestamp DESC")
    fun getMemoriesByRole(roleId: String): Flow<List<ExecutiveEpisodicMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: ExecutiveEpisodicMemoryEntity)

    // Tareas Programadas (Scheduler)
    @Query("SELECT * FROM executive_scheduled_tasks ORDER BY nextExecutionTimestamp ASC")
    fun getAllScheduledTasks(): Flow<List<ExecutiveScheduledTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduledTask(task: ExecutiveScheduledTaskEntity)

    // Channel Sync Logs
    @Query("SELECT * FROM executive_channel_sync_logs ORDER BY syncedAt DESC LIMIT 100")
    fun getAllSyncLogs(): Flow<List<ExecutiveChannelSyncEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncLog(log: ExecutiveChannelSyncEntity)
}

@Dao
interface SocialTrackerDao {
    @Query("SELECT * FROM social_tracker_records ORDER BY scannedAt DESC")
    fun getAllRecords(): Flow<List<SocialTrackerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: SocialTrackerEntity)
}

@Dao
interface MitosisDao {
    @Query("SELECT * FROM mitosis_components ORDER BY createdAt DESC")
    fun getAllComponents(): Flow<List<MitosisComponentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponent(component: MitosisComponentEntity)
}

@Dao
interface InvisibilityCloakDao {
    @Query("SELECT * FROM invisibility_cloak_status WHERE id = 'master_cloak' LIMIT 1")
    fun getStatus(): Flow<InvisibilityCloakStatusEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateStatus(status: InvisibilityCloakStatusEntity)

    @Query("SELECT * FROM invisibility_blocked_trackers ORDER BY timestamp DESC LIMIT 100")
    fun getBlockedTrackers(): Flow<List<InvisibilityBlockedTrackerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedTracker(tracker: InvisibilityBlockedTrackerEntity)
}

@Dao
interface FirewallAbsolutoDao {
    @Query("SELECT * FROM firewall_absoluto_status WHERE id = 'master_firewall' LIMIT 1")
    fun getStatus(): Flow<FirewallAbsolutoStatusEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateStatus(status: FirewallAbsolutoStatusEntity)

    @Query("SELECT * FROM firewall_imperial_passes WHERE isRevoked = 0 ORDER BY issuedAt DESC")
    fun getActivePasses(): Flow<List<FirewallImperialPassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPass(pass: FirewallImperialPassEntity)

    @Query("SELECT * FROM firewall_blocked_logs ORDER BY timestamp DESC LIMIT 100")
    fun getBlockedLogs(): Flow<List<FirewallBlockedLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlockedLog(log: FirewallBlockedLogEntity)
}

@Dao
interface Imperial3dDao {
    @Query("SELECT * FROM imperial_3d_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<Imperial3dProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Imperial3dProjectEntity)

    @Query("DELETE FROM imperial_3d_projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    @Query("SELECT * FROM imperial_3d_materials ORDER BY name ASC")
    fun getAllMaterials(): Flow<List<Imperial3dMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterials(materials: List<Imperial3dMaterialEntity>)

    @Query("SELECT * FROM imperial_3d_simulations ORDER BY createdAt DESC")
    fun getAllSimulations(): Flow<List<Imperial3dSimulationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulation(sim: Imperial3dSimulationEntity)

    @Query("SELECT * FROM imperial_3d_results ORDER BY timestamp DESC")
    fun getAllResults(): Flow<List<Imperial3dResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: Imperial3dResultEntity)
}


