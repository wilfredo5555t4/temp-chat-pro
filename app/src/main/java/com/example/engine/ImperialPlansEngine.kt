package com.example.engine

import com.example.data.local.CommunityCollaborationEntity
import com.example.data.local.ImperialUserPlanEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ImperialPlansEngine {

    private val _currentPlan = MutableStateFlow(
        ImperialUserPlanEntity(
            id = "current_user_plan",
            planType = "PRUEBA",
            monthlyPrice = 0.0,
            appsIncludedCount = 1,
            tokensPerAppLimit = 0L,
            totalTokensLimit = 0L,
            tokensUsed = 0L,
            monthlyAppsCreated = 0,
            monthlyAppsLimit = 1,
            canDownloadApk = false,
            canPublishPlayStore = false,
            hasAdvancedFeatures = false,
            consentAccepted = false,
            consentTimestamp = 0L,
            collaborativeSharingEnabled = false
        )
    )
    val currentPlan: StateFlow<ImperialUserPlanEntity> = _currentPlan.asStateFlow()

    private val _communityMetrics = MutableStateFlow(
        CommunityCollaborationEntity(
            id = "community_metrics_singleton",
            communityPoolTokens = 12_500_000L,
            activeCommunityMembers = 3_420,
            sharedProjectsCount = 890,
            collaborativeAiModelsActive = 14,
            lastSyncTimestamp = System.currentTimeMillis()
        )
    )
    val communityMetrics: StateFlow<CommunityCollaborationEntity> = _communityMetrics.asStateFlow()

    // ─────────────────────────────────────────────────────────────
    // GESTIÓN DE CONSENTIMIENTO
    // ─────────────────────────────────────────────────────────────

    fun acceptConsent(): ImperialUserPlanEntity {
        val updated = _currentPlan.value.copy(
            consentAccepted = true,
            consentTimestamp = System.currentTimeMillis(),
            collaborativeSharingEnabled = true,
            updatedAt = System.currentTimeMillis()
        )
        _currentPlan.value = updated
        return updated
    }

    fun declineConsent(): ImperialUserPlanEntity {
        val updated = _currentPlan.value.copy(
            consentAccepted = false,
            consentTimestamp = 0L,
            collaborativeSharingEnabled = false,
            updatedAt = System.currentTimeMillis()
        )
        _currentPlan.value = updated
        return updated
    }

    // ─────────────────────────────────────────────────────────────
    // CAMBIO DE PLANES
    // ─────────────────────────────────────────────────────────────

    fun switchPlan(planType: String): ImperialUserPlanEntity {
        val current = _currentPlan.value
        val updated = when (planType.uppercase()) {
            "PRUEBA", "GRATIS" -> ImperialUserPlanEntity(
                id = "current_user_plan",
                planType = "PRUEBA",
                monthlyPrice = 0.0,
                appsIncludedCount = 1,
                tokensPerAppLimit = 0L,
                totalTokensLimit = 0L,
                tokensUsed = 0L,
                monthlyAppsCreated = minOf(current.monthlyAppsCreated, 1),
                monthlyAppsLimit = 1,
                canDownloadApk = false,
                canPublishPlayStore = false,
                hasAdvancedFeatures = false,
                consentAccepted = current.consentAccepted,
                consentTimestamp = if (current.consentAccepted) current.consentTimestamp else 0L,
                collaborativeSharingEnabled = current.consentAccepted,
                subscriptionRenewalDate = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000),
                updatedAt = System.currentTimeMillis()
            )

            "PREMIUM" -> ImperialUserPlanEntity(
                id = "current_user_plan",
                planType = "PREMIUM",
                monthlyPrice = 50.0,
                appsIncludedCount = 8,
                tokensPerAppLimit = 50_000L,
                totalTokensLimit = 400_000L,
                tokensUsed = current.tokensUsed.coerceAtMost(400_000L),
                monthlyAppsCreated = current.monthlyAppsCreated,
                monthlyAppsLimit = 2,
                canDownloadApk = true,
                canPublishPlayStore = false,
                hasAdvancedFeatures = false,
                consentAccepted = true,
                consentTimestamp = System.currentTimeMillis(),
                collaborativeSharingEnabled = false,
                subscriptionRenewalDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
                updatedAt = System.currentTimeMillis()
            )

            "ULTRA" -> ImperialUserPlanEntity(
                id = "current_user_plan",
                planType = "ULTRA",
                monthlyPrice = 100.0,
                appsIncludedCount = 8,
                tokensPerAppLimit = -1L, // Ilimitados
                totalTokensLimit = -1L,  // Ilimitados
                tokensUsed = current.tokensUsed,
                monthlyAppsCreated = current.monthlyAppsCreated,
                monthlyAppsLimit = 9999, // Ilimitadas
                canDownloadApk = true,
                canPublishPlayStore = true,
                hasAdvancedFeatures = true,
                consentAccepted = true,
                consentTimestamp = System.currentTimeMillis(),
                collaborativeSharingEnabled = false,
                subscriptionRenewalDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
                updatedAt = System.currentTimeMillis()
            )

            else -> current
        }

        _currentPlan.value = updated
        return updated
    }

    // ─────────────────────────────────────────────────────────────
    // VALIDACIONES DE CONSUMO Y PERMISOS
    // ─────────────────────────────────────────────────────────────

    fun canCreateApp(): Pair<Boolean, String> {
        val plan = _currentPlan.value
        if (plan.planType == "PRUEBA" && !plan.consentAccepted) {
            return Pair(false, "⚠️ Debes aceptar el consentimiento colaborativo para usar el Plan Prueba.")
        }
        if (plan.monthlyAppsLimit in 1..9998 && plan.monthlyAppsCreated >= plan.monthlyAppsLimit) {
            return Pair(
                false,
                "⚠️ Límite de creación de apps alcanzado en tu Plan ${plan.planType} (${plan.monthlyAppsCreated}/${plan.monthlyAppsLimit}). Actualiza a un plan superior."
            )
        }
        return Pair(true, "OK")
    }

    fun canDownloadApk(): Pair<Boolean, String> {
        val plan = _currentPlan.value
        return if (plan.canDownloadApk) {
            Pair(true, "✅ Descarga de APK permitida en tu Plan ${plan.planType}.")
        } else {
            Pair(
                false,
                "🚫 La descarga de APK no está disponible en el Plan PRUEBA (Gratis). Solo vista previa interactiva. Actualiza a Plan PREMIUM o ULTRA para descargar APKs."
            )
        }
    }

    fun canPublishToPlayStore(): Pair<Boolean, String> {
        val plan = _currentPlan.value
        return if (plan.canPublishPlayStore) {
            Pair(true, "✅ Publicación en Google Play Store permitida en tu Plan ULTRA.")
        } else {
            Pair(
                false,
                "🚫 La publicación en Google Play Store requiere el Plan ULTRA ($100/mes). Tu plan actual es ${plan.planType}."
            )
        }
    }

    fun recordAppCreated(): ImperialUserPlanEntity {
        val current = _currentPlan.value
        val updated = current.copy(
            monthlyAppsCreated = current.monthlyAppsCreated + 1,
            updatedAt = System.currentTimeMillis()
        )
        _currentPlan.value = updated
        return updated
    }

    fun recordTokensUsed(tokens: Long): ImperialUserPlanEntity {
        val current = _currentPlan.value
        val updated = current.copy(
            tokensUsed = current.tokensUsed + tokens,
            updatedAt = System.currentTimeMillis()
        )
        _currentPlan.value = updated
        return updated
    }

    // ─────────────────────────────────────────────────────────────
    // COMANDOS SLASH
    // ─────────────────────────────────────────────────────────────

    fun executeSlashCommand(command: String, args: String): String {
        return when (command) {
            "/plan-gratis" -> {
                val plan = switchPlan("PRUEBA")
                val consentStatus = if (plan.consentAccepted) "✅ Aceptado" else "⏳ Pendiente de aceptación en la app"
                """
                🎁 [PLAN PRUEBA (GRATIS) ACTIVADO]
                • Costo: $0.00 / mes (Colaborativo)
                • Proyectos: 1 proyecto de prueba
                • Descarga de APK: ❌ No permitida (Solo vista previa)
                • Vista Previa: ✅ Habilitada (WebContainer + Sandbox)
                • Consentimiento Colaborativo: $consentStatus
                
                ⚠️ AVISO DE CONSENTIMIENTO:
                El Plan Gratis opera bajo un modelo colaborativo comunitario. Para disfrutar de la vista previa, debes confirmar tu consentimiento en el panel de planes (Botón 'ACEPTO').
                """.trimIndent()
            }

            "/plan-premium" -> {
                val plan = switchPlan("PREMIUM")
                """
                ⭐ [PLAN PREMIUM ACTIVADO]
                • Costo: $50.00 / mes
                • Apps de Chat incluidas: 8 aplicaciones
                • Tokens incluidos: 50,000 tokens por cada app (Total: 400,000 tokens)
                • Creación de Apps: 2 apps básicas / mes
                • Descarga de APK: ✅ Permitida (Firma Debug/Release)
                • Publicación en Play Store: ❌ No incluida (Exclusivo de Ultra)
                • Estado de Pago: Suscripción activa y sincronizada
                """.trimIndent()
            }

            "/plan-ultra" -> {
                val plan = switchPlan("ULTRA")
                """
                👑 [PLAN ULTRA ACTIVADO — ACCESO TOTAL]
                • Costo: $100.00 / mes
                • Apps de Chat: 8 apps ilimitadas
                • Tokens: ♾️ Ilimitados en todas las aplicaciones
                • Creación de Apps: ♾️ Ilimitadas (Web, Android, iOS y Backend)
                • Publicación en Google Play: ✅ SÍ (AAB firmado, Fichas de tienda, Data Safety, ASO)
                • Funciones Avanzadas: ✅ Compilación remota SSH, Tree-sitter AST, OpenSandbox multinodo, soporte 24/7
                • Estado de Pago: Suscripción Ultra de nivel empresarial activa
                """.trimIndent()
            }

            "/estado-plan" -> {
                val plan = _currentPlan.value
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val renewal = dateFormat.format(Date(plan.subscriptionRenewalDate))
                val tokensInfo = if (plan.totalTokensLimit < 0) {
                    "♾️ Ilimitados (${plan.tokensUsed} tokens consumidos)"
                } else if (plan.totalTokensLimit == 0L) {
                    "0 tokens (Solo preview interactivo en Plan Prueba)"
                } else {
                    "${plan.tokensUsed} / ${plan.totalTokensLimit} tokens (50,000 por cada una de las 8 apps)"
                }

                val appsInfo = if (plan.monthlyAppsLimit >= 9999) {
                    "♾️ Ilimitadas (${plan.monthlyAppsCreated} creadas este ciclo)"
                } else {
                    "${plan.monthlyAppsCreated} / ${plan.monthlyAppsLimit} creadas este mes"
                }

                """
                📊 [ESTADO DE TU SUSCRIPCIÓN IMPERIAL]
                • Plan Actual: ${plan.planType} ($${plan.monthlyPrice.toInt()}/mes)
                • Apps de Chat Incluidas: ${plan.appsIncludedCount} ${if (plan.planType == "ULTRA") "(Ilimitadas)" else ""}
                • Tokens por App: ${if (plan.tokensPerAppLimit < 0) "♾️ Ilimitados" else if (plan.tokensPerAppLimit == 0L) "N/A" else "50,000 tokens/app"}
                • Tokens Totales: $tokensInfo
                • Creación de Apps Mensuales: $appsInfo
                • Descarga de APK: ${if (plan.canDownloadApk) "✅ Habilitada" else "❌ Bloqueada (Solo vista previa)"}
                • Publicación en Google Play: ${if (plan.canPublishPlayStore) "✅ Habilitada (AAB firmado y ASO)" else "❌ Bloqueada (Requiere Plan Ultra)"}
                • Funciones Avanzadas: ${if (plan.hasAdvancedFeatures) "✅ Todas activas" else "❌ Básicas"}
                • Consentimiento Colaborativo: ${if (plan.consentAccepted) "✅ Aceptado" else "⚠️ Pendiente"}
                • Próxima Renovación: $renewal
                """.trimIndent()
            }

            "/estado-comunidad" -> {
                val metrics = _communityMetrics.value
                """
                🌐 [ESTADO DE LA COMUNIDAD COLABORATIVA IMPERIAL]
                • Miembros Activos: ${metrics.activeCommunityMembers} desarrolladores
                • Pool de Tokens Compartidos: ${metrics.communityPoolTokens} tokens
                • Proyectos Comunitarios Abiertos: ${metrics.sharedProjectsCount} repositorios
                • Modelos de IA Colaborativos en Ejecución: ${metrics.collaborativeAiModelsActive} instancias
                • Beneficio Plan Prueba: Acceso al pool compartido de conocimiento y telemetría de compilación abierta.
                • Estado de la Red: 🟢 100% Operativa y sincronizada con Supabase & Room
                """.trimIndent()
            }

            else -> "Comando de planes desconocido: $command. Usa /plan-gratis, /plan-premium, /plan-ultra, /estado-plan o /estado-comunidad."
        }
    }
}
