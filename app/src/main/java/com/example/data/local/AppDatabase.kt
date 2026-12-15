package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        SkillEntity::class,
        KnowledgeDocEntity::class,
        IndexedDocumentEntity::class,
        ExtractedFactEntity::class,
        AgentWorktreeEntity::class,
        ServerNodeEntity::class,
        ApiProviderEntity::class,
        LinkwardenBookmarkEntity::class,
        SystemDesignChapterEntity::class,
        IngestedItemEntity::class,
        MuApiJobEntity::class,
        OpenMontageProjectEntity::class,
        NotebookLmPodcastEntity::class,
        CreativeFlowItemEntity::class,
        VibeVoiceSessionEntity::class,
        WhatsAppLeadEntity::class,
        LushaContactEntity::class,
        N8nWorkflowEntity::class,
        HlHomelabProjectEntity::class,
        ArchitectBlueprintEntity::class,
        GithubRepoEntity::class,
        GithubPrEntity::class,
        GithubWorkflowEntity::class,
        UtimSnapshotEntity::class,
        UtimSubagentEntity::class,
        CodexLinuxWorktreeEntity::class,
        OpenSandboxInstanceEntity::class,
        FrameworkAgentEntity::class,
        FrameworkMemoryEntity::class,
        PenechoCanvasEntity::class,
        PenechoElementEntity::class,
        VaultDocumentEntity::class,
        KeyboardMacroEntity::class,
        KeyboardIntentEventEntity::class,
        SearchOsDocumentEntity::class,
        GrokSessionEntity::class,
        ChatLlmAppEntity::class,
        ChatLlmAlwaysOnAgentEntity::class,
        QrOcrScanEntity::class,
        DeepSeekHarnessPluginEntity::class,
        DeepSeekHarnessFlowEntity::class,
        DeepSeekWebUiSessionEntity::class,
        DeepSeekHarnessExecutionEntity::class,
        SpeedSearchJobEntity::class,
        ImperialKnowledgeEntryEntity::class,
        ImperialKnowledgeTopicEntity::class,
        ImperialBookEntryEntity::class,
        DistributedTopologyConfigEntity::class,
        ShardGroupEntity::class,
        TableTopologyEntity::class,
        LiveMigrationJobEntity::class,
        GithubWorkflowAuditEntity::class,
        WorkflowSecurityIssueEntity::class,
        SshProfileEntity::class,
        SshKeyEntity::class,
        SshSessionLogEntity::class,
        NetworkProbeResultEntity::class,
        NetworkHopEntity::class,
        NetworkDaemonConfigEntity::class,
        CodeStudioFileEntity::class,
        CodeStudioProjectEntity::class,
        CodeStudioBuildJobEntity::class,
        CodeStudioAiProposalEntity::class,
        VibeAppProjectEntity::class,
        VibeStoreListingEntity::class,
        VibeMonetizationConfigEntity::class,
        VibeDeploymentLogEntity::class,
        ImperialUserPlanEntity::class,
        CommunityCollaborationEntity::class,
        InfiniteFolderEntity::class,
        InfiniteMemoryNodeEntity::class,
        InfiniteMissionDagEntity::class,
        InfiniteSwarmDebateEntity::class,
        InfiniteInventedMethodEntity::class,
        InfiniteObservabilityTwinEntity::class,
        InfiniteThemeSettingsEntity::class,
        SdlcProjectEntity::class,
        SdlcLogEventEntity::class,
        PredictionTradingAccountEntity::class,
        PredictionSignalEntity::class,
        PredictionTradeEntity::class,
        OpenBotAgentEntity::class,
        OpenBotPolicyEntity::class,
        OpenBotAuditLogEntity::class,
        RespanTraceEntity::class,
        RespanEvalEntity::class,
        RespanPromptVersionEntity::class,
        RespanLocalSavingsEntity::class,
        GuidedIdeSnippetEntity::class,
        GuidedIdeSuggestionEntity::class,
        GuidedIdeDiagramNodeEntity::class,
        GuidedIdeRouteEntity::class,
        DocEtlPipelineEntity::class,
        DocEtlDocumentEntity::class,
        DocEtlOptimizationEntity::class,
        DocEtlExecutionMetricEntity::class,
        HyperExtractDocumentEntity::class,
        HyperExtractNodeEntity::class,
        HyperExtractEdgeEntity::class,
        HyperExtractTemplateEntity::class,
        HyperExtractEvolutionLogEntity::class,
        SecurityVulnerabilityScanEntity::class,
        SecuritySecretScanResultEntity::class,
        SecurityHoneyTokenEntity::class,
        SecurityAgentVaultSecretEntity::class,
        SecurityHardeningReportEntity::class,
        SecurityComplianceReportEntity::class,
        SecurityAuditTrailEntity::class,
        SeoAuditEntity::class,
        SeoKeywordEntity::class,
        SeoCompetitorEntity::class,
        AdBlockRuleEntity::class,
        AdBlockSessionEntity::class,
        M3DesignProjectEntity::class,
        M3DesignComponentEntity::class,
        TranscriptionJobEntity::class,
        DeviceMockupEntity::class,
        OpenApiMcpServerEntity::class,
        OverlayConfigEntity::class,
        MathDerivationEntity::class,
        MathEquationEntity::class,
        ScientificVerificationEntity::class,
        ScientificPaperEntity::class,
        ScienceDisciplineTopicEntity::class,
        UniversalKnowledgeEntity::class,
        ExecutiveMemberEntity::class,
        ExecutiveEpisodicMemoryEntity::class,
        ExecutiveScheduledTaskEntity::class,
        ExecutiveChannelSyncEntity::class,
        SocialTrackerEntity::class,
        MitosisComponentEntity::class,
        InvisibilityCloakStatusEntity::class,
        InvisibilityBlockedTrackerEntity::class,
        FirewallAbsolutoStatusEntity::class,
        FirewallImperialPassEntity::class,
        FirewallBlockedLogEntity::class,
        Imperial3dProjectEntity::class,
        Imperial3dMaterialEntity::class,
        Imperial3dSimulationEntity::class,
        Imperial3dResultEntity::class
    ],
    version = 35,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun skillDao(): SkillDao
    abstract fun knowledgeDao(): KnowledgeDao
    abstract fun documentDao(): DocumentDao
    abstract fun worktreeDao(): WorktreeDao
    abstract fun serverDao(): ServerDao
    abstract fun apiProviderDao(): ApiProviderDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun systemDesignDao(): SystemDesignDao
    abstract fun ingestionDao(): IngestionDao
    abstract fun muApiDao(): MuApiDao
    abstract fun openMontageDao(): OpenMontageDao
    abstract fun notebookLmDao(): NotebookLmDao
    abstract fun creativeFlowDao(): CreativeFlowDao
    abstract fun vibeVoiceDao(): VibeVoiceDao
    abstract fun whatsappDao(): WhatsAppDao
    abstract fun lushaN8nDao(): LushaN8nDao
    abstract fun hlBuilderDao(): HlBuilderDao
    abstract fun architectDao(): ArchitectDao
    abstract fun githubDao(): GithubDao
    abstract fun utimDao(): UtimDao
    abstract fun codexLinuxDao(): CodexLinuxDao
    abstract fun openSandboxDao(): OpenSandboxDao
    abstract fun frameworksHubDao(): FrameworksHubDao
    abstract fun penechoCanvasDao(): PenechoCanvasDao
    abstract fun vaultDao(): VaultDao
    abstract fun keyboardMacroDao(): KeyboardMacroDao
    abstract fun searchOsDao(): SearchOsDao
    abstract fun grokCliDao(): GrokCliDao
    abstract fun chatLlmDao(): ChatLlmDao
    abstract fun qrOcrDao(): QrOcrDao
    abstract fun deepSeekHarnessDao(): DeepSeekHarnessDao
    abstract fun speedSearchDao(): SpeedSearchDao
    abstract fun imperialKnowledgeBaseDao(): ImperialKnowledgeBaseDao
    abstract fun distributedTopologyDao(): DistributedTopologyDao
    abstract fun githubWorkflowSecurityDao(): GithubWorkflowSecurityDao
    abstract fun sshDao(): SshDao
    abstract fun networkDiagnosticsDao(): NetworkDiagnosticsDao
    abstract fun codeStudioDao(): CodeStudioDao
    abstract fun vibeStudioDao(): VibeStudioDao
    abstract fun imperialPlansDao(): ImperialPlansDao
    abstract fun infiniteSystemDao(): InfiniteSystemDao
    abstract fun sdlcDao(): SdlcDao
    abstract fun predictionTradingDao(): PredictionTradingDao
    abstract fun openBotGovernanceDao(): OpenBotGovernanceDao
    abstract fun respanDao(): RespanDao
    abstract fun guidedIdeDao(): GuidedIdeDao
    abstract fun docEtlDao(): DocEtlDao
    abstract fun hyperExtractDao(): HyperExtractDao
    abstract fun securityDao(): SecurityDao
    abstract fun multiToolsDao(): MultiToolsDao
    abstract fun mathScienceDao(): MathScienceDao
    abstract fun universalKnowledgeDao(): UniversalKnowledgeDao
    abstract fun executiveCouncilDao(): ExecutiveCouncilDao
    abstract fun socialTrackerDao(): SocialTrackerDao
    abstract fun mitosisDao(): MitosisDao
    abstract fun invisibilityCloakDao(): InvisibilityCloakDao
    abstract fun firewallAbsolutoDao(): FirewallAbsolutoDao
    abstract fun imperial3dDao(): Imperial3dDao







    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "imperial_chat_pro_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
