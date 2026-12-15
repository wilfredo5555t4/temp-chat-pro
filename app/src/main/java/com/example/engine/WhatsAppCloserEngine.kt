package com.example.engine

import com.example.data.local.WhatsAppLeadEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class ObjectionPlaybookEntry(
    val category: String, // "PRECIO", "TIEMPO", "AUTORIDAD", "COMPETENCIA", "COMPLEJIDAD"
    val triggerPattern: String,
    val corePrinciple: String,
    val rebuttalScript: String,
    val recommendedClosingQuestion: String
)

data class WhatsAppClosingStep(
    val stepNumber: Int,
    val code: String,
    val name: String,
    val objective: String,
    val sampleMessage: String
)

class WhatsAppCloserEngine {

    val steps = listOf(
        WhatsAppClosingStep(
            stepNumber = 1,
            code = "1_GREETING",
            name = "Rapport & Permiso",
            objective = "Establecer tono cálido, confirmar identidad y validar interés sin sonar como spam.",
            sampleMessage = "¡Hola {nombre}! 👋 Te escribe Wilfredo de Imperial Chat Pro. Vi que estuviste revisando nuestra solución para automatizar operaciones de IA. ¿Tienes 30 segundos para una consulta rápida?"
        ),
        WhatsAppClosingStep(
            stepNumber = 2,
            code = "2_PAIN_DISCOVERY",
            name = "Diagnóstico del Dolor",
            objective = "Identificar cuello de botella actual, costo de inacción y métrica clave a mejorar.",
            sampleMessage = "Excelente {nombre}. Cuéntame, actualmente ¿cuál es el mayor obstáculo que tienen al integrar LLMs y agentes en sus flujos diarios? ¿Latencia, costos de API o falta de gobernanza?"
        ),
        WhatsAppClosingStep(
            stepNumber = 3,
            code = "3_PITCH_VALUE",
            name = "Propuesta de Valor & ROI",
            objective = "Conectar el dolor detectado con solución probada, cuantificando ahorro de tiempo/dinero.",
            sampleMessage = "Justamente ayudamos a empresas como {empresa} a resolver {dolor} reduciendo costos en 68% y acelerando el despliegue a minutos con nuestro stack autónomo."
        ),
        WhatsAppClosingStep(
            stepNumber = 4,
            code = "4_OBJECTION_HANDLING",
            name = "Manejo de Objeciones",
            objective = "Neutralizar dudas usando el playbook de objeciones sin confrontar.",
            sampleMessage = "Entiendo perfectamente tu punto sobre {objecion}. La mayoría de nuestros clientes pensaban lo mismo al inicio, hasta que vieron cómo el retorno cubre la inversión en menos de 30 días."
        ),
        WhatsAppClosingStep(
            stepNumber = 5,
            code = "5_CALENDAR_BOOKING",
            name = "Agendamiento en Google Calendar",
            objective = "Asegurar demo ejecutiva de 15 minutos en horario específico.",
            sampleMessage = "Para mostrarte exactamente cómo aplicarlo en tu infraestructura, ¿te vendría mejor este jueves a las 10:00 AM o el viernes a las 3:00 PM (hora local)? Te envío la invitación de Google Calendar de inmediato 📅."
        ),
        WhatsAppClosingStep(
            stepNumber = 6,
            code = "6_CLOSED_WON",
            name = "Cierre & Sincronización CRM",
            objective = "Confirmar acuerdo, enviar link de onboarding y sincronizar estado en CRM.",
            sampleMessage = "¡Confirmado {nombre}! 🎉 Agendado para {fecha_calendario}. Te envié la confirmación a tu correo y actualicé tu expediente VIP. ¡Nos vemos pronto!"
        )
    )

    val objectionPlaybook = listOf(
        ObjectionPlaybookEntry(
            category = "PRECIO",
            triggerPattern = "muy caro|no tenemos presupuesto|fuera de rango|alto costo",
            corePrinciple = "Desviar de costo a retorno de inversión (ROI) y costo de inacción.",
            rebuttalScript = "Te entiendo 100%. Cuando analizas el precio aislado parece una inversión importante, pero nuestros clientes ahorran en promedio 14 horas de ingeniería semanales, lo que paga la plataforma en las primeras 3 semanas.",
            recommendedClosingQuestion = "¿Si te demuestro cómo se paga solo el primer mes, valdría la pena ver una demo rápida de 10 min?"
        ),
        ObjectionPlaybookEntry(
            category = "TIEMPO",
            triggerPattern = "no tengo tiempo|estamos ocupados|hablamos el próximo trimestre|ahora no",
            corePrinciple = "Urgencia suave y bajo compromiso.",
            rebuttalScript = "Justamente porque estás al límite de tiempo es que esto tiene sentido. El sistema está diseñado para quitarte carga operativa desde el día 1 sin interrumpir tu ritmo actual.",
            recommendedClosingQuestion = "¿Te parece si te comparto un video resumen de 3 minutos por aquí y me dices qué opinas cuando tengas un respiro?"
        ),
        ObjectionPlaybookEntry(
            category = "AUTORIDAD",
            triggerPattern = "tengo que consultarlo con mi jefe|lo decide el CTO|la junta directiva",
            corePrinciple = "Convertir al contacto en tu aliado interno con material ejecutivo.",
            rebuttalScript = "Totalmente de acuerdo, es una decisión que impacta a todo el equipo. Para que no tengas que explicar todo desde cero, puedo preparar un one-pager ejecutivo con métricas de ROI y arquitectura técnica.",
            recommendedClosingQuestion = "¿Te gustaría que agendemos una llamada de 15 min donde los acompañe a ti y a tu CTO para resolver dudas técnicas directas?"
        ),
        ObjectionPlaybookEntry(
            category = "COMPETENCIA",
            triggerPattern = "ya usamos OpenAI directo|usamos Make|ya tenemos otra herramienta",
            corePrinciple = "Diferenciación por soberanía, orquestación híbrida y latencia zero.",
            rebuttalScript = "Excelente que ya tengan esa base. A diferencia de soluciones genéricas, Imperial Chat Pro integra enrutamiento local con ROCm, fallback multi-proveedor y ejecución de herramientas con control de aprobación estricto.",
            recommendedClosingQuestion = "¿Te interesaría ver un benchmark comparativo de latencia y costo contra tu setup actual?"
        ),
        ObjectionPlaybookEntry(
            category = "COMPLEJIDAD",
            triggerPattern = "se ve difícil de configurar|no tenemos desarrolladores|muy técnico",
            corePrinciple = "Eliminar fricción técnica y enfatizar despliegue en 1-click.",
            rebuttalScript = "Es justo lo que evitamos. No necesitas tocar código ni configurar servidores complejos: entregamos plantillas listas con integración a WhatsApp y n8n preconfigurada.",
            recommendedClosingQuestion = "¿Quieres que hagamos la prueba en vivo en 5 minutos durante la llamada?"
        )
    )

    private val _leads = MutableStateFlow<List<WhatsAppLeadEntity>>(
        listOf(
            WhatsAppLeadEntity(
                leadId = "lead-001",
                contactName = "Carlos Mendoza",
                phoneNumber = "+52 55 4123 8890",
                stage = "4_OBJECTION_HANDLING",
                company = "Fintech Latam SA",
                detectedPain = "Alto costo de tokens en OpenAI y falta de control de datos privados",
                activeObjection = "PRECIO",
                lastMessageText = "Nos gusta la demo pero el presupuesto de este trimestre está ajustado.",
                lastMessageDirection = "INBOUND",
                draftModeEnabled = true,
                pendingDraftMessage = "Te entiendo Carlos. Justamente por eso nuestro router reduce 68% del gasto combinando modelos locales con ROCm. ¿Si te muestro cómo ahorrar $1,200 USD este mes agendamos 10 min este jueves?",
                calendarEventScheduled = "",
                dealValueUsd = 4800.0,
                crmStatus = "DRAFT_PENDING_APPROVAL"
            ),
            WhatsAppLeadEntity(
                leadId = "lead-002",
                contactName = "Lucía Valenzuela",
                phoneNumber = "+34 611 982 344",
                stage = "5_CALENDAR_BOOKING",
                company = "Logistics AI Cloud",
                detectedPain = "Necesitan orquestar agentes para despacho automático 24/7",
                activeObjection = "NINGUNA",
                lastMessageText = "Perfecto, me interesa verlo en vivo con nuestro equipo técnico.",
                lastMessageDirection = "INBOUND",
                draftModeEnabled = true,
                pendingDraftMessage = "¡Excelente Lucía! Te acabo de reservar el slot para este Jueves 21 a las 11:00 AM CET. Te comparto el enlace de Google Meet: meet.google.com/imp-clos-2026",
                calendarEventScheduled = "2026-08-21 11:00 CET - Demo VIP",
                dealValueUsd = 9500.0,
                crmStatus = "CALENDAR_BOOKED"
            ),
            WhatsAppLeadEntity(
                leadId = "lead-003",
                contactName = "Ignacio Domínguez",
                phoneNumber = "+54 9 11 3899 4410",
                stage = "2_PAIN_DISCOVERY",
                company = "ScaleUp Ecommerce",
                detectedPain = "Abandono de carritos en WhatsApp por respuestas lentas",
                activeObjection = "NINGUNA",
                lastMessageText = "Hola, vi su anuncio sobre el agente de WhatsApp autónomo.",
                lastMessageDirection = "INBOUND",
                draftModeEnabled = true,
                pendingDraftMessage = "¡Hola Ignacio! 👋 Un gusto. Actualmente cuando un cliente pregunta por WhatsApp en horario no comercial, ¿cuánto tiempo pasa antes de que alguien responda?",
                calendarEventScheduled = "",
                dealValueUsd = 1800.0,
                crmStatus = "QUALIFYING"
            )
        )
    )
    val leads: StateFlow<List<WhatsAppLeadEntity>> = _leads.asStateFlow()

    fun startNewLead(
        name: String,
        phone: String,
        company: String,
        pain: String
    ): WhatsAppLeadEntity {
        val draftMsg = steps.first().sampleMessage
            .replace("{nombre}", name)
            .replace("{empresa}", company)
            .replace("{dolor}", pain)

        val newLead = WhatsAppLeadEntity(
            leadId = "lead-${UUID.randomUUID().toString().take(6)}",
            contactName = name,
            phoneNumber = phone,
            stage = "1_GREETING",
            company = company,
            detectedPain = pain,
            activeObjection = "NINGUNA",
            lastMessageText = "Lead inicializado vía /whatsapp-start",
            lastMessageDirection = "OUTBOUND",
            draftModeEnabled = true,
            pendingDraftMessage = draftMsg,
            dealValueUsd = 3000.0,
            crmStatus = "DRAFT_READY"
        )
        _leads.value = listOf(newLead) + _leads.value
        return newLead
    }

    fun handleIncomingMessage(leadId: String, message: String): String {
        val currentLead = _leads.value.find { it.leadId == leadId } ?: return "Lead no encontrado"

        // Detect objection
        var detectedObj = "NINGUNA"
        var draftReply = ""

        for (obj in objectionPlaybook) {
            val regex = obj.triggerPattern.toRegex(RegexOption.IGNORE_CASE)
            if (regex.containsMatchIn(message)) {
                detectedObj = obj.category
                draftReply = "${obj.rebuttalScript} ${obj.recommendedClosingQuestion}"
                break
            }
        }

        if (detectedObj == "NINGUNA") {
            // Advance stage or generate contextual draft
            val nextStage = when (currentLead.stage) {
                "1_GREETING" -> "2_PAIN_DISCOVERY"
                "2_PAIN_DISCOVERY" -> "3_PITCH_VALUE"
                "3_PITCH_VALUE" -> "5_CALENDAR_BOOKING"
                else -> currentLead.stage
            }
            val stepDef = steps.find { it.code == nextStage } ?: steps[1]
            draftReply = stepDef.sampleMessage
                .replace("{nombre}", currentLead.contactName)
                .replace("{empresa}", currentLead.company)
                .replace("{dolor}", currentLead.detectedPain.ifBlank { "procesos manuales" })
        }

        val updated = currentLead.copy(
            lastMessageText = message,
            lastMessageDirection = "INBOUND",
            activeObjection = detectedObj,
            pendingDraftMessage = draftReply,
            crmStatus = "DRAFT_PENDING_APPROVAL",
            updatedAt = System.currentTimeMillis()
        )

        _leads.value = _leads.value.map { if (it.leadId == leadId) updated else it }
        return "Mensaje recibido de ${currentLead.contactName}. Borrador de respuesta generado en modo Draft."
    }

    fun releaseDraftMessage(leadId: String, editedMessage: String? = null): WhatsAppLeadEntity? {
        val currentLead = _leads.value.find { it.leadId == leadId } ?: return null
        val msgToSend = editedMessage ?: currentLead.pendingDraftMessage

        val nextStage = when (currentLead.stage) {
            "1_GREETING" -> "2_PAIN_DISCOVERY"
            "2_PAIN_DISCOVERY" -> "3_PITCH_VALUE"
            "3_PITCH_VALUE" -> "4_OBJECTION_HANDLING"
            "4_OBJECTION_HANDLING" -> "5_CALENDAR_BOOKING"
            "5_CALENDAR_BOOKING" -> "6_CLOSED_WON"
            else -> currentLead.stage
        }

        val updated = currentLead.copy(
            stage = nextStage,
            lastMessageText = msgToSend,
            lastMessageDirection = "OUTBOUND",
            pendingDraftMessage = "",
            crmStatus = if (nextStage == "6_CLOSED_WON") "WON" else "IN_PROGRESS",
            updatedAt = System.currentTimeMillis()
        )

        _leads.value = _leads.value.map { if (it.leadId == leadId) updated else it }
        return updated
    }

    fun scheduleCalendarMeeting(leadId: String, dateTime: String): WhatsAppLeadEntity? {
        val currentLead = _leads.value.find { it.leadId == leadId } ?: return null
        val updated = currentLead.copy(
            stage = "5_CALENDAR_BOOKING",
            calendarEventScheduled = dateTime,
            pendingDraftMessage = "¡Listo ${currentLead.contactName}! Agendé nuestra sesión en Google Calendar para $dateTime. Te envié el link de Meet a tu correo. 🚀",
            crmStatus = "CALENDAR_BOOKED",
            updatedAt = System.currentTimeMillis()
        )
        _leads.value = _leads.value.map { if (it.leadId == leadId) updated else it }
        return updated
    }
}
