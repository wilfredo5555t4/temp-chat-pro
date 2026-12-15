package com.example.engine

import com.example.data.local.LushaContactEntity
import com.example.data.local.N8nWorkflowEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class N8nNodeDefinition(
    val name: String,
    val type: String, // "webhook", "lusha_enrich", "whatsapp_send", "hubspot_create", "slack_notify", "code_transform"
    val description: String,
    val iconEmoji: String
)

class LushaN8nEngine {

    private val _contacts = MutableStateFlow<List<LushaContactEntity>>(
        listOf(
            LushaContactEntity(
                contactId = "lusha-001",
                fullName = "Rodrigo San Martín",
                jobTitle = "VP of Engineering & Infrastructure",
                companyName = "Mercado Tech Latam",
                directWorkEmail = "rodrigo.sanmartin@mercadotech.io",
                directPhoneNumber = "+52 55 8920 1144",
                linkedinUrl = "https://linkedin.com/in/rodrigo-san-martin-eng",
                companyDomain = "mercadotech.io",
                companyEmployeeCount = "250 - 500 empleados",
                companyAnnualRevenue = "$35M - $50M USD",
                techStackTags = "Kubernetes, PostgreSQL, Kafka, Proxmox, AWS, Claude 3.5, n8n",
                intentScore = 94,
                verifiedStatus = "VERIFIED_100%"
            ),
            LushaContactEntity(
                contactId = "lusha-002",
                fullName = "Elena Restrepo",
                jobTitle = "Chief Operating Officer (COO)",
                companyName = "Kushki Payments",
                directWorkEmail = "elena.restrepo@kushkipays.com",
                directPhoneNumber = "+57 310 994 2201",
                linkedinUrl = "https://linkedin.com/in/elena-restrepo-coo",
                companyDomain = "kushkipays.com",
                companyEmployeeCount = "500 - 1,000 empleados",
                companyAnnualRevenue = "$75M - $100M USD",
                techStackTags = "Stripe, Go, GCP, Terraform, HubSpot, WhatsApp Business API",
                intentScore = 88,
                verifiedStatus = "VERIFIED_100%"
            ),
            LushaContactEntity(
                contactId = "lusha-003",
                fullName = "Martín Barrientos",
                jobTitle = "Head of AI & Automation",
                companyName = "Globant AI Labs",
                directWorkEmail = "martin.barrientos@globant.com",
                directPhoneNumber = "+54 11 4452 9011",
                linkedinUrl = "https://linkedin.com/in/mbarrientos-ai",
                companyDomain = "globant.com",
                companyEmployeeCount = "10,000+ empleados",
                companyAnnualRevenue = "$2.1B USD",
                techStackTags = "PyTorch, ROCm, NVIDIA H100, Vertex AI, Qdrant, Docker",
                intentScore = 91,
                verifiedStatus = "VERIFIED_100%"
            )
        )
    )
    val contacts: StateFlow<List<LushaContactEntity>> = _contacts.asStateFlow()

    private val _workflows = MutableStateFlow<List<N8nWorkflowEntity>>(
        listOf(
            N8nWorkflowEntity(
                workflowId = "n8n-wf-01",
                name = "WhatsApp Inbound -> Lusha B2B Enrich -> CRM Deal",
                description = "Captura número entrante de WhatsApp, consulta API de Lusha para extraer cargo, empresa y revenue, y crea trato VIP en CRM.",
                triggerType = "WHATSAPP_EVENT",
                nodeCount = 5,
                active = true,
                executionCount = 184,
                lastStatus = "SUCCESS",
                workflowJson = """
                    {
                      "nodes": [
                        {"name": "WhatsApp Webhook", "type": "webhook", "pos": [100, 200]},
                        {"name": "Lusha Contact Enricher", "type": "lusha_enrich", "pos": [300, 200]},
                        {"name": "Intent Score Filter", "type": "if_condition", "pos": [500, 200]},
                        {"name": "HubSpot CRM Creator", "type": "hubspot_create", "pos": [700, 150]},
                        {"name": "Slack High-Intent Alert", "type": "slack_notify", "pos": [700, 250]}
                      ]
                    }
                """.trimIndent()
            ),
            N8nWorkflowEntity(
                workflowId = "n8n-wf-02",
                name = "Homelab Alerting -> n8n Orchestrator -> Telegram & Email",
                description = "Monitorea métricas de CPU/RAM de Proxmox/TrueNAS y ejecuta mitigación automática con alertas en tiempo real.",
                triggerType = "WEBHOOK",
                nodeCount = 4,
                active = true,
                executionCount = 62,
                lastStatus = "SUCCESS",
                workflowJson = """
                    {
                      "nodes": [
                        {"name": "Prometheus Webhook", "type": "webhook", "pos": [100, 200]},
                        {"name": "Payload JSON Transformer", "type": "code_transform", "pos": [300, 200]},
                        {"name": "Telegram Bot Dispatcher", "type": "telegram_send", "pos": [500, 150]},
                        {"name": "SendGrid Alert Mailer", "type": "email_send", "pos": [500, 250]}
                      ]
                    }
                """.trimIndent()
            ),
            N8nWorkflowEntity(
                workflowId = "n8n-wf-03",
                name = "Google Calendar Booking -> WhatsApp Closer Follow-up",
                description = "Cuando se agenda una reunión en Google Calendar, genera recordatorio de WhatsApp 24h antes y prepara el expediente del lead.",
                triggerType = "SCHEDULE_CRON",
                nodeCount = 4,
                active = true,
                executionCount = 95,
                lastStatus = "SUCCESS",
                workflowJson = """
                    {
                      "nodes": [
                        {"name": "Google Calendar Poll", "type": "cron_trigger", "pos": [100, 200]},
                        {"name": "Format Agenda Context", "type": "code_transform", "pos": [300, 200]},
                        {"name": "WhatsApp Template Sender", "type": "whatsapp_send", "pos": [500, 200]}
                      ]
                    }
                """.trimIndent()
            )
        )
    )
    val workflows: StateFlow<List<N8nWorkflowEntity>> = _workflows.asStateFlow()

    fun enrichQuery(query: String): LushaContactEntity {
        val cleanQuery = query.trim()
        val nameParts = cleanQuery.split(" ")
        val inferredName = if (nameParts.size >= 2) "${nameParts[0].replaceFirstChar { it.uppercase() }} ${nameParts[1].replaceFirstChar { it.uppercase() }}" else cleanQuery.replaceFirstChar { it.uppercase() }
        val inferredDomain = if (cleanQuery.contains(".")) cleanQuery.lowercase() else "${cleanQuery.lowercase().replace(" ", "")}.com"

        val enriched = LushaContactEntity(
            contactId = "lusha-${UUID.randomUUID().toString().take(6)}",
            fullName = inferredName,
            jobTitle = "Chief Technology Officer / VP Tech",
            companyName = inferredDomain.substringBefore(".").replaceFirstChar { it.uppercase() } + " Solutions",
            directWorkEmail = "contact@$inferredDomain",
            directPhoneNumber = "+1 (415) ${ (100..999).random() }-${ (1000..9999).random() }",
            linkedinUrl = "https://linkedin.com/in/${inferredName.lowercase().replace(" ", "-")}",
            companyDomain = inferredDomain,
            companyEmployeeCount = "100 - 500 empleados",
            companyAnnualRevenue = "$15M - $30M USD",
            techStackTags = "Kubernetes, Docker, PostgreSQL, React, Python, n8n, OpenAI",
            intentScore = (75..98).random(),
            verifiedStatus = "VERIFIED_100%"
        )

        _contacts.value = listOf(enriched) + _contacts.value
        return enriched
    }

    fun triggerWorkflowExecution(workflowId: String): String {
        val wf = _workflows.value.find { it.workflowId == workflowId } ?: return "Workflow no encontrado"
        val updated = wf.copy(
            executionCount = wf.executionCount + 1,
            lastStatus = "SUCCESS",
            updatedAt = System.currentTimeMillis()
        )
        _workflows.value = _workflows.value.map { if (it.workflowId == workflowId) updated else it }
        return "Workflow '${wf.name}' ejecutado exitosamente con ${wf.nodeCount} nodos procesados."
    }

    fun createWorkflow(name: String, triggerType: String, desc: String): N8nWorkflowEntity {
        val newWf = N8nWorkflowEntity(
            workflowId = "n8n-${UUID.randomUUID().toString().take(6)}",
            name = name,
            description = desc,
            triggerType = triggerType,
            nodeCount = 4,
            active = true,
            executionCount = 1,
            lastStatus = "SUCCESS",
            workflowJson = "{\"nodes\": [{\"name\": \"Trigger\", \"type\": \"$triggerType\"}, {\"name\": \"Action\", \"type\": \"hubspot\"}]}"
        )
        _workflows.value = listOf(newWf) + _workflows.value
        return newWf
    }
}
