package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testDocEtlOperationsAndOptimization() {
    val engine = com.example.engine.DocEtlEngine()

    // Test initial state
    assertEquals(5, engine.documents.value.size)
    assertEquals("COMPLETED", engine.currentPipeline.value.status)

    // Test Map
    val mapResult = engine.executeMap("Extraer entidades y métricas")
    assertTrue(mapResult.contains("MAP COMPLETADO"))

    // Test Filter
    val filterResult = engine.executeFilter("Finanzas")
    assertTrue(filterResult.contains("FILTER EJECUTADO"))

    // Test Reduce
    val reduceResult = engine.executeReduce("Finanzas")
    assertTrue(reduceResult.contains("REDUCE COMPLETADO"))

    // Test Optimize
    val optResult = engine.optimizePipeline()
    assertTrue(optResult.contains("OPTIMIZACIÓN AUTOMÁTICA"))
    assertTrue(engine.currentPipeline.value.savingsPct > 80.0)

    // Test Python script generation
    val pyScript = engine.getPythonApiScript()
    assertTrue(pyScript.contains("import docetl"))

    // Test pipeline execution
    val pipeResult = engine.runPipeline()
    assertTrue(pipeResult.contains("PIPELINE DECLARATIVO EJECUTADO"))
  }

  @Test
  fun testOpenBotGovernanceEngineFullFlow() {
    val engine = com.example.engine.OpenBotGovernanceEngine()

    // 1. Initial State & Computadora por Agente
    val initialAgents = engine.agents.value
    assertTrue(initialAgents.isNotEmpty())
    val firstAgent = initialAgents.first()
    assertTrue(firstAgent.browserSessionId.startsWith("sess_chromium_iso_"))
    assertTrue(firstAgent.workspacePath.contains("/sandbox/workspaces/"))
    assertTrue(firstAgent.grantedToolsJson.contains("BROWSER_HEADLESS"))

    // 2. Crear Agente
    val created = engine.createAgent(
      name = "Agent-Testing",
      role = "QA Validator",
      tools = listOf("BROWSER_HEADLESS", "ROOM_DB_READ")
    )
    assertEquals("Agent-Testing", created.name)
    assertEquals(initialAgents.size + 1, engine.agents.value.size)

    // 3. Editar Agente
    val updated = engine.updateAgent(
      agentId = created.agentId,
      name = "Agent-Testing-Updated",
      role = "Senior QA Validator",
      tools = listOf("BROWSER_HEADLESS", "ROOM_DB_READ", "KOTLIN_COMPILER")
    )
    assertNotNull(updated)
    assertEquals("Agent-Testing-Updated", updated?.name)
    assertTrue(updated?.grantedToolsJson?.contains("KOTLIN_COMPILER") == true)

    // 4. Gateway de Gobernanza: Fail-Closed & CEL
    // 4a. Allowed Action
    val allowedLog = engine.evaluateActionThroughGateway(
      agentId = created.agentId,
      action = "HTTP_GET",
      tool = "BROWSER_HEADLESS",
      targetResource = "https://open-meteo.com/v1/forecast"
    )
    assertEquals("ALLOWED_GREEN", allowedLog.decision)

    // 4b. Denied Action (Tool not in whitelist -> Fail-Closed)
    val deniedToolLog = engine.evaluateActionThroughGateway(
      agentId = created.agentId,
      action = "EXEC_UNAUTHORIZED",
      tool = "FORBIDDEN_ROOT_TOOL",
      targetResource = "/etc/system"
    )
    assertEquals("DENIED_RED", deniedToolLog.decision)
    assertTrue(deniedToolLog.celEvaluationDetails.contains("FAIL_CLOSED"))

    // 4c. Denied Action (Destructive command)
    val deniedCommandLog = engine.evaluateActionThroughGateway(
      agentId = firstAgent.agentId,
      action = "BASH_COMMAND",
      tool = "BROWSER_HEADLESS",
      targetResource = "rm -rf /sandbox/all"
    )
    assertEquals("DENIED_RED", deniedCommandLog.decision)

    // 5. Human Oversight: Take The Wheel
    val takeWheelResult = engine.toggleTakeTheWheel(created.agentId)
    assertTrue(takeWheelResult.contains("TAKE THE WHEEL ACTIVADO"))
    val agentUnderControl = engine.agents.value.find { it.agentId == created.agentId }
    assertTrue(agentUnderControl?.isHumanControlled == true)

    // Release Take The Wheel
    val releaseResult = engine.toggleTakeTheWheel(created.agentId)
    assertTrue(releaseResult.contains("TAKE THE WHEEL DESACTIVADO"))

    // 6. Políticas CEL: toggle & delete
    val firstPolicy = engine.policies.value.first()
    val toggledState = engine.togglePolicy(firstPolicy.policyId)
    assertNotEquals(firstPolicy.isEnabled, toggledState)

    // 7. Eliminar Agente
    val deleted = engine.deleteAgent(created.agentId)
    assertTrue(deleted)
    assertNull(engine.agents.value.find { it.agentId == created.agentId })
  }

  @Test
  fun testHyperExtractFullPipelineAndVaultExport() {
    val engine = com.example.engine.HyperExtractEngine()

    // 1. Verify 8 Knowledge Structures
    assertEquals(8, com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.size)
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("MODEL"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("LIST"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("SET"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("GRAPH"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("HYPERGRAPH"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("TEMPORAL_GRAPH"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("SPATIAL_GRAPH"))
    assertTrue(com.example.engine.HyperExtractEngine.STRUCTURE_TYPES.contains("SPATIO_TEMPORAL_GRAPH"))

    // 2. Verify 10+ Extraction Engines
    assertTrue(com.example.engine.HyperExtractEngine.EXTRACTION_ENGINES.size >= 10)
    assertTrue(com.example.engine.HyperExtractEngine.EXTRACTION_ENGINES.contains("GraphRAG"))
    assertTrue(com.example.engine.HyperExtractEngine.EXTRACTION_ENGINES.contains("LightRAG"))
    assertTrue(com.example.engine.HyperExtractEngine.EXTRACTION_ENGINES.contains("Hyper-RAG"))
    assertTrue(com.example.engine.HyperExtractEngine.EXTRACTION_ENGINES.contains("KG-Gen"))
    assertTrue(com.example.engine.HyperExtractEngine.EXTRACTION_ENGINES.contains("Cog-RAG"))

    // 3. Verify 80+ YAML Templates across 6 domains
    val templates = engine.templates.value
    assertTrue("Debe tener 80 o más plantillas YAML", templates.size >= 80)
    val domains = templates.map { it.domain }.distinct()
    assertTrue(domains.contains("FINANCE"))
    assertTrue(domains.contains("LEGAL"))
    assertTrue(domains.contains("MEDICAL"))
    assertTrue(domains.contains("TCM"))
    assertTrue(domains.contains("INDUSTRY"))
    assertTrue(domains.contains("GENERAL"))

    // 4. Test Multi-Format Parse Document (PDF/DOCX/XLSX/MD/TXT)
    val parsedDoc = engine.parseDocument(
      title = "Auditoría Financiera Basilea IV",
      format = "PDF",
      rawContent = "El Banco Central incrementó las reservas de liquidez y mitigó el riesgo sistémico de crédito. El ratio LCR alcanzó el 145%.",
      structureType = "HYPERGRAPH",
      extractionEngine = "Hyper-RAG",
      domain = "FINANCE",
      templateName = "Risk & Capital Adequacy Schema"
    )

    assertEquals("PDF", parsedDoc.format)
    assertEquals("HYPERGRAPH", parsedDoc.structureType)
    assertEquals("Hyper-RAG", parsedDoc.extractionEngine)
    assertTrue(parsedDoc.extractedNodesCount > 0)
    assertTrue(parsedDoc.extractedEdgesCount > 0)

    // Verify Nodes & Edges created
    val currentNodes = engine.nodes.value
    val currentEdges = engine.edges.value
    assertTrue(currentNodes.isNotEmpty())
    assertTrue(currentEdges.isNotEmpty())
    val sampleNode = currentNodes.first()
    assertTrue(sampleNode.obsidianWikilink.startsWith("[["))
    assertTrue(sampleNode.obsidianWikilink.endsWith("]]"))

    // 5. Test Incremental Evolution
    val deltaContent = "Se añade informe diacrónico con tipos de interés interbancarios, inflación y variación en activos de riesgo."
    val evoLog = engine.evolveKnowledgeGraph(parsedDoc.id, deltaContent)
    assertNotNull(evoLog)
    assertEquals("NODE_MERGE", evoLog.evolutionType)
    assertTrue(evoLog.nodesMerged >= 0)

    // 6. Test Obsidian Vault Markdown Export
    val obsidianVault = engine.exportToObsidianMarkdown()
    assertTrue(obsidianVault.contains("Obsidian") && obsidianVault.contains("Vault"))
    assertTrue(obsidianVault.contains("[["))
    assertTrue(obsidianVault.contains("---")) // YAML Frontmatter

    // 7. Test Graph RAG Search
    val searchResult = engine.searchKnowledgeBase("liquidez")
    assertNotNull(searchResult)
    assertEquals("liquidez", searchResult.query)
    assertTrue(searchResult.synthesizedAnswer.isNotBlank())
  }

  @Test
  fun testInvisibilityCloakEngine() {
    val engine = com.example.engine.InvisibilityCloakEngine()
    val initial = engine.status.value
    assertTrue(initial.isActive)
    assertTrue(initial.ghostMode)
    assertTrue(initial.antiFingerprinting)
    assertTrue(initial.encryptionSuite.contains("Kyber-1024"))

    val toggledOff = engine.toggleInvisibility(false)
    assertFalse(toggledOff.isActive)

    val toggledOn = engine.toggleInvisibility(true)
    assertTrue(toggledOn.isActive)

    val route = engine.getGhostRouteDetails()
    assertTrue(route.contains("Reikiavik"))
    assertTrue(route.contains("Zúrich"))
    assertTrue(route.contains("Wellington"))

    val trackers = engine.getBlockedTrackersReport()
    assertTrue(trackers.contains("NSA PRISM"))
    assertTrue(trackers.contains("Unidad 8200"))
    assertTrue(trackers.contains("APT41"))
  }

  @Test
  fun testFirewallAbsolutoEngine() {
    val engine = com.example.engine.FirewallAbsolutoEngine()
    val initial = engine.status.value
    assertTrue(initial.isTotalInboundBlocked)
    assertEquals(5, initial.protectionLevel)
    assertTrue(initial.outboundRequiresImperialPass)

    val pass = engine.grantImperialPass("Gemini_API_Test", "Pruebas de Orquestación")
    assertEquals("Gemini_API_Test", pass.grantedTo)
    assertTrue(pass.tokenSignatureSha256.isNotBlank())
    assertFalse(pass.isRevoked)

    val blockOutput = engine.blockAllInbound()
    assertTrue(blockOutput.contains("BLOQUEO TOTAL"))

    val overview = engine.getStatusOverview()
    assertTrue(overview.contains("PROTECCIÓN ABSOLUTA") || overview.contains("NIVEL 5"))

    val logs = engine.getBlockedLogsOverview()
    assertTrue(logs.contains("PORT_SCAN") || logs.contains("HACKER_EXPLOIT"))
  }

  @Test
  fun testImperial3dEngineCalculationsAndModels() {
    val engine = com.example.engine.Imperial3dEngine()

    // 1. Verificar catálogo inicial de materiales
    val materials = engine.materials.value
    assertTrue(materials.size >= 8)
    val titanium = materials.find { it.symbol == "Ti-Gr5" }
    assertNotNull(titanium)
    assertEquals(880.0, titanium!!.yieldStrengthMpa, 0.01)

    // 2. Probar Simulación de Ley de Hooke & Resistencia de Materiales
    // F = 88000 N, A = 100 mm2 -> sigma = 880 MPa
    // Con Titanio (Fluencia = 880 MPa) -> SF = 1.0 (PRECAUCION)
    val hookeResult = engine.runHookeStressSimulation(
        projectId = "proj_test",
        materialId = "mat_ti_gr5",
        forceNewtons = 88000.0,
        areaMm2 = 100.0,
        initialLengthMm = 1000.0
    )
    assertEquals(880.0, hookeResult.primaryValue, 0.1)
    assertEquals(1.0, hookeResult.safetyFactor, 0.05)
    assertEquals("PRECAUCION", hookeResult.verdict)
    assertTrue(hookeResult.summaryText.contains("MPa"))

    // 3. Probar Cinemática Balística
    // v0 = 100 m/s a 45 grados en g=9.80665 m/s2 -> Alcance ~ 1019.7 m
    val projResult = engine.runProjectileSimulation(
        projectId = "proj_test",
        initialVelocityMs = 100.0,
        angleDeg = 45.0,
        initialHeightM = 0.0
    )
    assertTrue(projResult.primaryValue > 1000.0)
    assertTrue(projResult.summaryText.contains("Alcance Máximo"))

    // 4. Probar Termodinámica (Q = mcΔT)
    // 10 kg de Titanio (c = 526 J/kgK), ΔT = 50 C -> Q = 10 * 526 * 50 = 263,000 J = 263 kJ
    val thermalResult = engine.runThermalSimulation(
        projectId = "proj_test",
        materialId = "mat_ti_gr5",
        massKg = 10.0,
        tempInitialC = 20.0,
        tempFinalC = 70.0
    )
    assertEquals(263.0, thermalResult.primaryValue, 0.5)

    // 5. Probar Generador de Geometría 3D
    val cube = engine.createCube(100f)
    assertEquals(8, cube.vertices.size)
    assertEquals(12, cube.edges.size)
    assertEquals(6, cube.faces.size)

    val cylinder = engine.createCylinder(50f, 100f, 16)
    assertEquals(32, cylinder.vertices.size)
    assertTrue(cylinder.faces.size >= 18)

    val sphere = engine.createSphere(50f, 8, 12)
    assertTrue(sphere.vertices.size > 50)

    val pyramid = engine.createPyramid(100f, 100f)
    assertEquals(5, pyramid.vertices.size)
    assertEquals(5, pyramid.faces.size)

    // 6. Probar Comandos Slash
    val cmdSim = engine.handleCommand("/3d-simular")
    assertTrue(cmdSim.contains("Simulación de Resistencia"))

    val cmdMat = engine.handleCommand("/3d-materiales")
    assertTrue(cmdMat.contains("Catálogo de Materiales"))

    val cmdHist = engine.handleCommand("/3d-historial")
    assertTrue(cmdHist.contains("Historial Imperial 3D"))

    val cmdNew = engine.handleCommand("/3d-nuevo Satelite_Imperial")
    assertTrue(cmdNew.contains("Satelite_Imperial"))
  }

  @Test
  fun testImperialBrainMasterEngineTotalCapabilities() {
    val brainMaster = com.example.engine.ImperialBrainMasterEngine()

    // 1. RAG Total & Comprensión Universal
    val doc = brainMaster.processUniversalInput(
      title = "Sistema_Causal_MultiAgente.kt",
      fileType = "CODE",
      contentOrPath = "class CausalOrchestrator(val agents: Int = 1500) { fun infer() = true }"
    )
    assertNotNull(doc)
    assertEquals("CODE", doc.fileType)
    assertTrue(doc.entitiesAndConcepts.isNotEmpty())
    assertTrue(doc.suggestedImprovements.isNotEmpty())
    assertEquals(64, doc.sha256Fingerprint.length)

    // 2. Inferencia Causal (arXiv 2403.02467)
    val causalReport = brainMaster.performCausalAnalysis(
      actionX = "Implementar RAG Total y Memoria Perenne Titan 3 PB",
      desiredOutcomeY = "Cero alucinación y máxima precisión técnica en el Imperio"
    )
    assertNotNull(causalReport)
    assertTrue(causalReport.confidencePercent >= 88.0)
    assertTrue(causalReport.averageTreatmentEffect > 0.7)
    assertTrue(causalReport.confoundersControlled.isNotEmpty())

    // 3. Memoria Infinita Titan 3 PB
    val memoryResults = brainMaster.searchMemory("CausalOrchestrator")
    assertTrue(memoryResults.isNotEmpty())
    assertEquals("Sistema_Causal_MultiAgente.kt", memoryResults.first().title)

    // 4. Coordinación de 135+ Softwares
    val coordinationReport = brainMaster.coordinateAllSoftwares()
    assertTrue(coordinationReport.contains("COORDINACIÓN MAESTRA DE SOFTWARES IMPERIALES"))
    assertTrue(coordinationReport.contains("Geo LiDAR Imperial Pro"))
    assertTrue(coordinationReport.contains("Imperial 3D Premium"))

    // 5. Comandos Slash del Cerebro Master
    val outLeer = brainMaster.handleMasterSlashCommand("/chat-leer", "Especificación técnica")
    assertTrue(outLeer.contains("RAG TOTAL"))

    val outEntender = brainMaster.handleMasterSlashCommand("/chat-entender", "44 motores")
    assertTrue(outEntender.contains("COMPRENSIÓN TOTAL"))

    val outCausal = brainMaster.handleMasterSlashCommand("/chat-causal", "Acción X -> Resultado Y")
    assertTrue(outCausal.contains("INFERENCIA CAUSAL MATEMÁTICA"))

    val outTodo = brainMaster.handleMasterSlashCommand("/chat-todo", "")
    assertTrue(outTodo.contains("ACTIVACIÓN TOTAL DEL CEREBRO MASTER"))

    // 6. P1 — Razonamiento Total & Comprensión Profunda
    val reasoningResult = brainMaster.executeDeepReasoning(
      prompt = "¿Cómo optimizar la memoria Titan 3 PB y garantizar latencia sub-10ms en 135 softwares?",
      conversationContext = "Sesión previa con arquitectura distribuida activa"
    )
    assertNotNull(reasoningResult)
    assertEquals(44, reasoningResult.parallelEnginesUsed)
    assertEquals(6, reasoningResult.multiAngleAnglesCount)
    assertTrue(reasoningResult.thoughtSteps.isNotEmpty())
    assertTrue(reasoningResult.thoughtSteps.size >= 5)
    assertTrue(reasoningResult.naturalLanguageExplanation.isNotBlank())
    assertTrue(reasoningResult.deepLogicResponse.isNotBlank())
    assertTrue(reasoningResult.comprehension.subtextDetected.isNotBlank())
    assertTrue(reasoningResult.comprehension.creativeSolutionSuggested.isNotBlank())
    assertTrue(reasoningResult.titanStorageStored)
    assertTrue(reasoningResult.crossConversationConnections.isNotEmpty())

    // Slash command /chat-razonar y /chat-comprender
    val outRazonar = brainMaster.handleMasterSlashCommand("/chat-razonar", "Resolver dilema de sharding")
    assertTrue(outRazonar.contains("P1 — RAZONAMIENTO TOTAL"))
    assertTrue(outRazonar.contains("44 MOTORES"))

    val outComprender = brainMaster.handleMasterSlashCommand("/chat-comprender", "Necesito respuestas ultra rápidas")
    assertTrue(outComprender.contains("P1 — COMPRENSIÓN PROFUNDA"))
    assertTrue(outComprender.contains("ENTRE LÍNEAS"))
  }
}
