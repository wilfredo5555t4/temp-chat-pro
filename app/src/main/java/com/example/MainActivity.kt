package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.ImperialChatViewModel
import com.example.ui.screens.*
import com.example.ui.theme.ImperialChatProTheme
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Chat : Screen("chat", "Imperial Chat", Icons.Default.Chat)
    object UniversalReader : Screen("universal_reader", "Lector Universal", Icons.Default.MenuBook)
    object SpecKit : Screen("speckit", "Spec Kit (/specify)", Icons.Default.Article)
    object ComputerUse : Screen("computer_use", "Computer Use (@computer)", Icons.Default.Computer)
    object Orchestrator : Screen("orchestrator", "Advisor Orchestrator", Icons.Default.AccountTree)
    object Buzz : Screen("buzz", "Buzz Workspace", Icons.Default.Forum)
    object Skills : Screen("skills", "Skills (100+)", Icons.Default.Extension)
    object ApiSettings : Screen("api_settings", "Configuración de APIs", Icons.Default.SettingsInputComponent)
    object XAlgorithm : Screen("x_algorithm", "X Algorithm", Icons.Default.AllInclusive)
    object Worktrees : Screen("worktrees", "Orca Agents", Icons.Default.ForkRight)
    object GeoViewer : Screen("geoviewer", "GeoViewer", Icons.Default.Terrain)
    object Deploy : Screen("deploy", "Deploy", Icons.Default.CloudSync)
    object Neko : Screen("neko", "n.eko Stream", Icons.Default.Language)
    object Game : Screen("game", "Gen2Recomp", Icons.Default.SportsEsports)
    object Infrastructure : Screen("infrastructure", "Infraestructura & GPU", Icons.Default.DeveloperBoard)
    object KnowledgeHub : Screen("knowledge_hub", "Knowledge Hub (SysDesign / Linkwarden / API)", Icons.Default.Hub)
    object CreativeStudio : Screen("creative_studio", "Creative Studio Pro (MUAPI / Montage / LM / Flow / Voice)", Icons.Default.AutoAwesome)
    object BusinessStudio : Screen("business_studio", "Business Studio (WhatsApp / Lusha / n8n / HLBuilder)", Icons.Default.BusinessCenter)
    object DeveloperStudio : Screen("developer_studio", "Dev Studio (Architect / GitHub / UTIM / Codex / Sandbox / 6-Repos / Penecho)", Icons.Default.Terminal)
    object FinalIntegration : Screen("final_integration", "Integration Suite (Vault / Keyboard / Search / Grok / ChatLLM / QR)", Icons.Default.Hub)
    object DeepSeekHarness : Screen("deepseek_harness", "DeepSeek Harness (Plugins / Cordis / Web UI)", Icons.Default.Extension)
    object SpeedSearch : Screen("speed_search", "Speed Engine (GB Search / SIMD / Extractor)", Icons.Default.Speed)
    object Knowledge : Screen("knowledge", "RAG Base", Icons.Default.FolderSpecial)
    object DataTopology : Screen("data_topology", "Topología Shards (Neki/PG)", Icons.Default.DeviceHub)
    object GithubSecurity : Screen("github_security", "Seguridad GitHub Actions", Icons.Default.Security)
    object SshTerminal : Screen("ssh_terminal", "Terminal SSH (Chuchu)", Icons.Default.Terminal)
    object NetworkDiagnostics : Screen("network_diagnostics", "Diagnóstico Red TTL (Rust)", Icons.Default.NetworkCheck)
    object CodeStudio : Screen("code_studio", "Imperial Code Studio (IDE & Compilador)", Icons.Default.Code)
    object VibeStudio : Screen("vibe_studio", "Imperial Vibe Studio (Vibe Coding & Stores)", Icons.Default.RocketLaunch)
    object Plans : Screen("plans", "Planes y Suscripciones ($0/$50/$100)", Icons.Default.Diamond)
    object InfiniteSystem : Screen("infinite_system", "Sistema Infinito (P1→P∞)", Icons.Default.AllInclusive)
    object SdlcAiNative : Screen("sdlc_ai_native", "SDLC AI-Native (7 Fases & CI/CD)", Icons.Default.PrecisionManufacturing)
    object PredictionTrading : Screen("prediction_trading", "Prediction Trading (BTC & Weather)", Icons.Default.TrendingUp)
    object OpenBotGovernance : Screen("openbot_governance", "OpenBot Gobernanza (Gateway CEL & Sandbox)", Icons.Default.AdminPanelSettings)
    object RespanObservability : Screen("respan_observability", "Respan Observabilidad (44 Motores)", Icons.Default.Analytics)
    object GuidedIde : Screen("guided_ide", "Guided IDE + Live Diagram (24/7 Voice)", Icons.Default.IntegrationInstructions)
    object DocEtl : Screen("docetl", "DocETL (Procesamiento con LLMs)", Icons.Default.Transform)
    object KnowledgeExtractor : Screen("knowledge_extractor", "Knowledge Extractor (Hyper-Extract)", Icons.Default.AccountTree)
    object SecuritySkills : Screen("security_skills", "Security Skills (AI Defense & Vault)", Icons.Default.Security)
    object MultiTools : Screen("multi_tools", "Multi-Herramienta (SEO/AdBlock/M3/Whisper/Mockup/MCP/HUD)", Icons.Default.Build)
    object MathScience : Screen("math_science", "Math & Science Engine (Fórmulas & Bayes)", Icons.Default.Calculate)
    object UniversalKnowledge : Screen("universal_knowledge", "Universal Knowledge (10 Disciplinas)", Icons.Default.Public)
    object ExecutiveCouncil : Screen("executive_council", "Executive Council (8 Agentes C-Level)", Icons.Default.AccountBalance)
    object SocialTracker : Screen("social_tracker", "Social Tracker & OSINT (400+ Redes)", Icons.Default.ManageSearch)
    object Mitosis : Screen("mitosis", "Mitosis Multi-Framework (5 Frameworks)", Icons.Default.Code)
    object InvisibilityCloak : Screen("invisibility_cloak", "Invisibility Cloak (VPN x Tor x I2P)", Icons.Default.VisibilityOff)
    object FirewallAbsoluto : Screen("firewall_absoluto", "Firewall Absoluto (Nivel 5 Cero Entrada)", Icons.Default.Shield)
    object Imperial3d : Screen("imperial_3d", "Imperial 3D Premium (CAD & Simulación)", Icons.Default.ViewInAr)
    object BrainMaster : Screen("brain_master", "Cerebro Master Definitivo (RAG Total & Causal)", Icons.Default.Psychology)
    object Architecture : Screen("architecture", "Arquitectura", Icons.Default.Info)
}


class MainActivity : ComponentActivity() {

    private val viewModel: ImperialChatViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ImperialChatProTheme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Chat.route

                val drawerScreens = listOf(
                    Screen.Chat,
                    Screen.BrainMaster,
                    Screen.Imperial3d,
                    Screen.InvisibilityCloak,
                    Screen.FirewallAbsoluto,
                    Screen.PredictionTrading,
                    Screen.SocialTracker,
                    Screen.Mitosis,
                    Screen.ExecutiveCouncil,
                    Screen.UniversalKnowledge,
                    Screen.MathScience,
                    Screen.MultiTools,
                    Screen.SecuritySkills,
                    Screen.KnowledgeExtractor,
                    Screen.DocEtl,
                    Screen.GuidedIde,
                    Screen.RespanObservability,
                    Screen.OpenBotGovernance,
                    Screen.PredictionTrading,
                    Screen.SdlcAiNative,
                    Screen.InfiniteSystem,
                    Screen.UniversalReader,


                    Screen.SpecKit,
                    Screen.ComputerUse,
                    Screen.Orchestrator,
                    Screen.Buzz,
                    Screen.Skills,
                    Screen.ApiSettings,
                    Screen.XAlgorithm,
                    Screen.Worktrees,
                    Screen.GeoViewer,
                    Screen.Deploy,
                    Screen.Neko,
                    Screen.Game,
                    Screen.Infrastructure,
                    Screen.KnowledgeHub,
                    Screen.CreativeStudio,
                    Screen.BusinessStudio,
                    Screen.DeveloperStudio,
                    Screen.FinalIntegration,
                    Screen.DeepSeekHarness,
                    Screen.SpeedSearch,
                    Screen.Knowledge,
                    Screen.DataTopology,
                    Screen.GithubSecurity,
                    Screen.SshTerminal,
                    Screen.NetworkDiagnostics,
                    Screen.CodeStudio,
                    Screen.VibeStudio,
                    Screen.Plans,
                    Screen.Architecture
                )



                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            modifier = Modifier.width(300.dp)
                        ) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Imperial Chat Pro",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Text(
                                text = "Plataforma de IA Unificada",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            drawerScreens.forEach { screen ->
                                NavigationDrawerItem(
                                    icon = { Icon(screen.icon, contentDescription = null) },
                                    label = { Text(screen.title) },
                                    selected = currentRoute == screen.route,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(Screen.Chat.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                            }
                        }
                    }
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = drawerScreens.find { it.route == currentRoute }?.title ?: "Imperial Chat Pro",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("drawer_toggle_button")
                                    ) {
                                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menú")
                                    }
                                },
                                actions = {
                                    IconButton(onClick = { navController.navigate(Screen.Architecture.route) }) {
                                        Icon(imageVector = Icons.Default.Info, contentDescription = "Info")
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    titleContentColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                val bottomNavItems = listOf(
                                    Screen.Chat,
                                    Screen.UniversalReader,
                                    Screen.SpecKit,
                                    Screen.ComputerUse,
                                    Screen.ApiSettings
                                )

                                bottomNavItems.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                                        label = { Text(screen.title, style = MaterialTheme.typography.labelSmall) },
                                        selected = currentRoute == screen.route,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(Screen.Chat.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        modifier = Modifier.testTag("nav_item_${screen.route}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = Screen.Chat.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(Screen.Chat.route) {
                                ChatScreen(viewModel = viewModel)
                            }
                            composable(Screen.UniversalReader.route) {
                                UniversalReaderScreen(
                                    viewModel = viewModel,
                                    onNavigateToChat = { cmd ->
                                        viewModel.sendMessage(cmd)
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.SpecKit.route) {
                                SpecKitScreen(
                                    onSendToChat = { prompt ->
                                        viewModel.sendMessage(prompt)
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.ComputerUse.route) {
                                ComputerUseScreen(viewModel = viewModel)
                            }
                            composable(Screen.Orchestrator.route) {
                                OrchestratorScreen(viewModel = viewModel)
                            }
                            composable(Screen.Buzz.route) {
                                BuzzWorkspaceScreen(viewModel = viewModel)
                            }
                            composable(Screen.Skills.route) {
                                SkillRegistryScreen(
                                    viewModel = viewModel,
                                    onExecuteSkillInChat = { skillCode ->
                                        viewModel.sendMessage("Ejecutando $skillCode")
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.ApiSettings.route) {
                                ApiSettingsScreen(viewModel = viewModel)
                            }
                            composable(Screen.XAlgorithm.route) {
                                XAlgorithmScreen()
                            }
                            composable(Screen.Worktrees.route) {
                                AgentWorktreesScreen(viewModel = viewModel)
                            }
                            composable(Screen.GeoViewer.route) {
                                GeoViewerProScreen()
                            }
                            composable(Screen.Deploy.route) {
                                ImperialDeployScreen(viewModel = viewModel)
                            }
                            composable(Screen.Neko.route) {
                                NekoBrowserScreen()
                            }
                            composable(Screen.Game.route) {
                                Gen2RecompGameScreen()
                            }
                            composable(Screen.Infrastructure.route) {
                                InfrastructureHubScreen(
                                    viewModel = viewModel,
                                    onSendToChat = { cmd ->
                                        viewModel.sendMessage(cmd)
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.KnowledgeHub.route) {
                                KnowledgeEngineHubScreen(
                                    viewModel = viewModel,
                                    onSendToChat = { cmd ->
                                        viewModel.sendMessage(cmd)
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.CreativeStudio.route) {
                                CreativeStudioHubScreen(
                                    viewModel = viewModel,
                                    onSendToChat = { cmd ->
                                        viewModel.sendMessage(cmd)
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.BusinessStudio.route) {
                                BusinessStudioHubScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.DeveloperStudio.route) {
                                DeveloperStudioHubScreen(
                                    viewModel = viewModel,
                                    onMenuClick = {
                                        scope.launch { drawerState.open() }
                                    }
                                )
                            }
                            composable(Screen.FinalIntegration.route) {
                                FinalIntegrationHubScreen(viewModel = viewModel)
                            }
                            composable(Screen.DeepSeekHarness.route) {
                                DeepSeekHarnessScreen(viewModel = viewModel)
                            }
                            composable(Screen.SpeedSearch.route) {
                                SpeedSearchScreen(viewModel = viewModel)
                            }
                            composable(Screen.Knowledge.route) {
                                KnowledgeBaseScreen(viewModel = viewModel)
                            }
                            composable(Screen.DataTopology.route) {
                                DistributedDataTopologyScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.GithubSecurity.route) {
                                GithubSecurityAuditScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.SshTerminal.route) {
                                RemoteSshTerminalScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.NetworkDiagnostics.route) {
                                TtlNetworkDiagnosticsScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.CodeStudio.route) {
                                ImperialCodeStudioScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.VibeStudio.route) {
                                ImperialVibeStudioScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.Plans.route) {
                                ImperialPlansScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.InfiniteSystem.route) {
                                ImperialInfiniteSystemScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.SdlcAiNative.route) {
                                SdlcAiNativeScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.PredictionTrading.route) {
                                PredictionTradingScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.OpenBotGovernance.route) {
                                OpenBotGovernanceScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.RespanObservability.route) {
                                RespanObservabilityScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.GuidedIde.route) {
                                GuidedIdeScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.DocEtl.route) {
                                DocEtlScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.KnowledgeExtractor.route) {
                                KnowledgeExtractorScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.SecuritySkills.route) {
                                SecuritySkillsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.MultiTools.route) {
                                MultiToolsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.MathScience.route) {
                                MathScienceScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.UniversalKnowledge.route) {
                                UniversalKnowledgeScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.ExecutiveCouncil.route) {
                                ExecutiveCouncilScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.SocialTracker.route) {
                                SocialTrackerScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.Mitosis.route) {
                                MitosisScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.InvisibilityCloak.route) {
                                InvisibilityCloakScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.FirewallAbsoluto.route) {
                                FirewallAbsolutoScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.Imperial3d.route) {
                                Imperial3dScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.BrainMaster.route) {
                                com.example.ui.screens.ImperialBrainMasterScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        navController.navigate(Screen.Chat.route)
                                    }
                                )
                            }
                            composable(Screen.Architecture.route) {




                                ArchitectureDocsScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
