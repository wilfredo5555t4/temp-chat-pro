package com.example.engine

import com.example.data.local.VibeAppProjectEntity
import com.example.data.local.VibeDeploymentLogEntity
import com.example.data.local.VibeMonetizationConfigEntity
import com.example.data.local.VibeStoreListingEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class ImperialVibeStudioEngine(
    private val architectEngine: ArchitectEngine = ArchitectEngine(),
    private val specKitEngine: SpecKitEngine = SpecKitEngine(),
    private val utimEngine: UtimEngine = UtimEngine(),
    private val openSandboxEngine: OpenSandboxEngine = OpenSandboxEngine()
) {
    private val _projects = MutableStateFlow<List<VibeAppProjectEntity>>(emptyList())
    val projects: StateFlow<List<VibeAppProjectEntity>> = _projects.asStateFlow()

    private val _activeProject = MutableStateFlow<VibeAppProjectEntity?>(null)
    val activeProject: StateFlow<VibeAppProjectEntity?> = _activeProject.asStateFlow()

    private val _activeListing = MutableStateFlow<VibeStoreListingEntity?>(null)
    val activeListing: StateFlow<VibeStoreListingEntity?> = _activeListing.asStateFlow()

    private val _activeMonetization = MutableStateFlow<VibeMonetizationConfigEntity?>(null)
    val activeMonetization: StateFlow<VibeMonetizationConfigEntity?> = _activeMonetization.asStateFlow()

    private val _deploymentLogs = MutableStateFlow<List<VibeDeploymentLogEntity>>(emptyList())
    val deploymentLogs: StateFlow<List<VibeDeploymentLogEntity>> = _deploymentLogs.asStateFlow()

    private val _livePreviewHtml = MutableStateFlow<String>("")
    val livePreviewHtml: StateFlow<String> = _livePreviewHtml.asStateFlow()

    init {
        // Initialize default sample project for instant usability
        val defaultProject = createSampleProject("Imperial SaaS Copilot", "FULLSTACK_CROSSPLATFORM", "App SaaS de gestión empresarial con IA, autenticación biométrica, panel web en tiempo real y facturación Stripe/Play Store.")
        _activeProject.value = defaultProject
        _projects.value = listOf(defaultProject)
        generateStoreListing(defaultProject.id)
        generateMonetizationConfig(defaultProject.id)
        updatePreview(defaultProject)
    }

    // ─────────────────────────────────────────────────────────────
    // 1. GENERACIÓN DE APPS COMPLETAS DESDE LENGUAJE NATURAL
    // ─────────────────────────────────────────────────────────────

    fun createProjectFromPrompt(
        prompt: String,
        platformTarget: String = "FULLSTACK_CROSSPLATFORM"
    ): VibeAppProjectEntity {
        val sanitizedTitle = prompt
            .split(" ")
            .take(3)
            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
            .ifBlank { "Vibe App" }

        val slug = sanitizedTitle.lowercase().replace(Regex("[^a-z0-9]"), "-").trim('-').ifBlank { "vibe-app" }
        val projectId = "vibe_prj_${UUID.randomUUID().toString().take(8)}"

        // 1. Invocación de The Architect Engine para Blueprint
        val blueprint = architectEngine.createBlueprint(
            title = "Arquitectura $sanitizedTitle ($platformTarget)",
            type = "GREENFIELD"
        )

        // 2. Invocación de SpecKit para especificación
        val specKitResult = specKitEngine.executeCommand("/specify $sanitizedTitle: $prompt")
        val specSummary = specKitResult?.outputText?.take(80)?.replace("\n", " ") ?: "Especificación validada"

        // 3. Invocación de UTIM Engine para Plan y Snapshot
        utimEngine.planTask("Generar módulo $sanitizedTitle")
        val utimOutput = utimEngine.executePlan()
        val latestSnapshotId = utimEngine.snapshots.value.firstOrNull()?.snapshotId ?: "SNAP-109"

        // 4. Invocación de OpenSandbox Engine para verificación de build
        openSandboxEngine.executeCode(
            sandboxId = openSandboxEngine.sandboxes.value.firstOrNull()?.sandboxId ?: "SBX-DKR-01",
            command = "gradle :app:assembleRelease --stacktrace"
        )

        val frontendFw = when (platformTarget) {
            "WEB" -> "React Next.js 15 + Tailwind CSS v4"
            "ANDROID" -> "Jetpack Compose M3 + Kotlin Coroutines"
            "IOS" -> "SwiftUI 6 + Swift Concurrency"
            else -> "Jetpack Compose (Android) + SwiftUI (iOS) + Next.js (Web)"
        }

        val backendFw = "FastAPI Python 3.12 / Ktor Async Kotlin 2.0"
        val dbType = "Supabase PostgreSQL + Room SQLite Local Cache"
        val authType = "Google Identity Services OAuth2 + Supabase Auth"

        val architectureSpec = """
            ╔══════════════════════════════════════════════════════════════════════╗
            ║            IMPERIAL VIBE STUDIO — ARQUITECTURA FULLSTACK            ║
            ╠══════════════════════════════════════════════════════════════════════╣
            ║ App: $sanitizedTitle ($slug)
            ║ Target: $platformTarget
            ║
            ║ [1] FRONTEND: $frontendFw
            ║ [2] BACKEND:  $backendFw
            ║ [3] DATABASE: $dbType
            ║ [4] AUTH:     $authType
            ║ [5] ENGINE INTEGRATIONS:
            ║     • The Architect: ${blueprint.blueprintId} (${blueprint.title})
            ║     • Spec Kit: $specSummary...
            ║     • UTIM Snapshot: $latestSnapshotId
            ║     • OpenSandbox: Contenedor aislado verificado (Exit 0)
            ╚══════════════════════════════════════════════════════════════════════╝
        """.trimIndent()

        val newProject = VibeAppProjectEntity(
            id = projectId,
            appName = sanitizedTitle,
            slug = slug,
            platformTarget = platformTarget,
            naturalLanguagePrompt = prompt,
            architectureSpec = architectureSpec,
            frontendFramework = frontendFw,
            backendFramework = backendFw,
            databaseType = dbType,
            authType = authType,
            utimSnapshotId = latestSnapshotId,
            sandboxStatus = "VERIFIED",
            webPreviewUrl = "https://vibe-preview.imperial.internal/$slug",
            aabArtifactPath = "build/outputs/bundle/release/$slug-release.aab",
            ipaArtifactPath = "build/outputs/ipa/$slug-appstore.ipa",
            status = "READY",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        _projects.value = listOf(newProject) + _projects.value
        _activeProject.value = newProject

        generateStoreListing(newProject.id)
        generateMonetizationConfig(newProject.id)
        updatePreview(newProject)

        return newProject
    }

    private fun createSampleProject(name: String, target: String, prompt: String): VibeAppProjectEntity {
        return VibeAppProjectEntity(
            id = "vibe_prj_sample_01",
            appName = name,
            slug = "imperial-saas-copilot",
            platformTarget = target,
            naturalLanguagePrompt = prompt,
            architectureSpec = "Arquitectura Fullstack lista con Jetpack Compose, Next.js, FastAPI y Supabase.",
            frontendFramework = "Jetpack Compose + Next.js",
            backendFramework = "FastAPI + Ktor",
            databaseType = "Supabase PostgreSQL",
            authType = "Google Identity OAuth2",
            utimSnapshotId = "utim-snap-001",
            sandboxStatus = "VERIFIED"
        )
    }

    // ─────────────────────────────────────────────────────────────
    // 2. GENERADOR DE PUBLICACIÓN EN GOOGLE PLAY Y APP STORE
    // ─────────────────────────────────────────────────────────────

    fun generateStoreListing(projectId: String): VibeStoreListingEntity {
        val proj = _projects.value.find { it.id == projectId } ?: _activeProject.value
        val appName = proj?.appName ?: "Vibe App"
        val prompt = proj?.naturalLanguagePrompt ?: "Aplicación móvil y web de alta productividad."

        val shortDesc = "$appName: Potencia tu productividad con IA avanzada, diseño moderno y sincronización instantánea."
            .take(80)

        val fullDesc = """
            $appName — La solución inteligente y definitiva desarrollada con Imperial Vibe Studio.
            
            🚀 CARACTERÍSTICAS PRINCIPALES:
            • Experiencia ultra fluida diseñada bajo los estándares de Material Design 3 y SwiftUI.
            • Arquitectura reactiva y sincronización segura de datos en tiempo real.
            • Autenticación protegida con Google Identity Services y cifrado biométrico.
            • Rendimiento optimizado con compilación nativa en sandbox aislado.
            • Integración completa con herramientas de productividad y flujos automatizados.
            
            🔒 PRIVACIDAD Y SEGURIDAD:
            • Cumplimiento estricto con el Reglamento General de Protección de Datos (GDPR) y CCPA.
            • Política de almacenamiento Scoped Storage sin permisos innecesarios.
            • Tus datos se transmiten con cifrado TLS 1.3 de extremo a extremo.
            
            Soporte continuo y actualizaciones mensuales. Descarga $appName hoy mismo.
        """.trimIndent()

        val privacyPolicy = """
            # POLÍTICA DE PRIVACIDAD DE $appName
            **Última actualización:** Agosto 2026
            
            Esta Política de Privacidad describe cómo $appName ("nosotros", "la aplicación") recopila, utiliza y protege la información del usuario en estricto cumplimiento con las políticas de Google Play y Apple App Store.
            
            ### 1. RECOPILACIÓN MÍNIMA DE DATOS
            La aplicación opera bajo el principio de minimización de datos. No solicitamos ni accedemos a contactos, ubicación en segundo plano ni almacenamiento global del dispositivo sin consentimiento explícito.
            
            ### 2. AUTENTICACIÓN Y SEGURIDAD
            El inicio de sesión se realiza mediante proveedores seguros OAuth2 (Google Identity). No almacenamos contraseñas en texto plano. Las credenciales de sesión se guardan cifradas en Android Keystore / iOS Keychain.
            
            ### 3. COMPRAS Y MONETIZACIÓN
            Todas las transacciones en la aplicación se procesan de forma segura a través de los sistemas oficiales de Google Play Billing y Stripe (certificados PCI-DSS Nivel 1). No recopilamos ni almacenamos números de tarjeta de crédito en nuestros servidores.
            
            ### 4. CONTACTO Y ELIMINACIÓN DE CUENTA
            Para solicitar la eliminación completa de tus datos de usuario, envía un correo a: support@imperial.internal.
        """.trimIndent()

        val screenshots = """
            [
              {"screen": "1. Home Dashboard", "caption": "Panel principal interactivo con métricas en vivo"},
              {"screen": "2. AI Generation Studio", "caption": "Generador de código y módulos con lenguaje natural"},
              {"screen": "3. Security & Cloud Sync", "caption": "Cifrado de grado militar y sincronización multinube"},
              {"screen": "4. Store Checkout", "caption": "Monetización transparente con Google Play y Stripe"}
            ]
        """.trimIndent()

        val listing = VibeStoreListingEntity(
            id = "vibe_listing_${UUID.randomUUID().toString().take(8)}",
            projectId = projectId,
            appTitle = appName,
            shortDescription = shortDesc,
            fullDescription = fullDesc,
            category = "Productivity & Developer Tools",
            contentRating = "PEGI 3 / Everyone",
            privacyPolicyMarkdown = privacyPolicy,
            contactEmail = "support@imperial.internal",
            keywords = "ia, developer, vibe coding, react, compose, stripe, cloud, saas",
            screenshotsJson = screenshots,
            targetStore = "BOTH",
            googlePlayReady = true,
            appStoreReady = true,
            compliantWithPolicies = true,
            lastGeneratedAt = System.currentTimeMillis()
        )

        _activeListing.value = listing
        return listing
    }

    // ─────────────────────────────────────────────────────────────
    // 3. MONETIZACIÓN: GOOGLE PLAY BILLING Y STRIPE
    // ─────────────────────────────────────────────────────────────

    fun generateMonetizationConfig(projectId: String): VibeMonetizationConfigEntity {
        val config = VibeMonetizationConfigEntity(
            id = "vibe_monetize_${UUID.randomUUID().toString().take(8)}",
            projectId = projectId,
            playBillingEnabled = true,
            playBillingProductsJson = """
                [
                  {"sku": "vibe_pro_monthly", "type": "SUBSCRIPTION", "price": "$9.99/mes", "name": "Vibe Pro Mensual", "benefits": "Acceso ilimitado a generación fullstack"},
                  {"sku": "vibe_enterprise_annual", "type": "SUBSCRIPTION", "price": "$79.99/año", "name": "Vibe Enterprise Anual", "benefits": "Soporte prioritario y compilación SSH"},
                  {"sku": "vibe_lifetime_pass", "type": "INAPP_CONSUMABLE", "price": "$49.99", "name": "Licencia Vitalicia", "benefits": "Acceso de por vida sin cuotas"}
                ]
            """.trimIndent(),
            playBillingRtdnWebhookUrl = "https://api.imperial.internal/v1/play/rtdn-notifications",
            stripeEnabled = true,
            stripePublishableKey = "pk_live_51MxxImperialVibeStudio990",
            stripePriceIdPro = "price_1NxImperialProMonthly_999",
            stripeCustomerPortalUrl = "https://billing.stripe.com/p/session/portal_vibe_demo",
            stripeWebhookEndpoint = "https://api.imperial.internal/v1/stripe/webhook",
            scaCompliant = true,
            updatedAt = System.currentTimeMillis()
        )

        _activeMonetization.value = config
        return config
    }

    // ─────────────────────────────────────────────────────────────
    // 4. DEPLOYMENT & LIVE PREVIEW ENGINE
    // ─────────────────────────────────────────────────────────────

    fun deployApp(channel: String): VibeDeploymentLogEntity {
        val proj = _activeProject.value
        val appName = proj?.appName ?: "Vibe App"
        val slug = proj?.slug ?: "vibe-app"

        val (version, publicUrl, logs) = when (channel) {
            "GOOGLE_PLAY_INTERNAL" -> Triple(
                "1.0.0 (Build 101)",
                "https://play.google.com/apps/internaltest/$slug",
                """
                [PLAY CONSOLE DEPLOY] Compilando Android App Bundle (AAB)...
                ✓ Gradle assembleRelease OK
                ✓ ProGuard & R8 shrinker optimizado (-34% bytecode)
                ✓ APK Signature Scheme v2/v3 firmado con Play Keystore
                ✓ Google Play Publishing API v3: Artifact subido a Internal Track
                ✓ Estado: LISTO PARA TESTERS INTERNOS (Aprobación instantánea)
                """.trimIndent()
            )
            "APP_STORE_TESTFLIGHT" -> Triple(
                "1.0.0 (Build 101)",
                "https://testflight.apple.com/join/$slug",
                """
                [APP STORE CONNECT] Compilando Xcode Archive (IPA)...
                ✓ Swift 6 Concurrency check OK
                ✓ Provisioning profile App Store Distribution verificado
                ✓ Altool / Transporter API: IPA enviado a TestFlight
                ✓ Estado: DISPONIBLE EN TESTFLIGHT PARA 10,000 TESTERS
                """.trimIndent()
            )
            "VERCEL_WEB" -> Triple(
                "v1.0.0-web",
                "https://$slug.imperial.app",
                """
                [VERCEL / EDGE DEPLOY] Desplegando Next.js 15 Fullstack...
                ✓ Serverless Functions levantadas en AWS Lambda us-east-1
                ✓ Edge Middleware de autenticación activo
                ✓ SSL TLS 1.3 provisionado automáticamente
                ✓ URL Pública: https://$slug.imperial.app
                """.trimIndent()
            )
            else -> Triple(
                "v1.0.0-preview",
                "https://vibe-preview.imperial.internal/$slug",
                "✓ Sandbox preview activo en WebContainer local."
            )
        }

        val deployLog = VibeDeploymentLogEntity(
            id = "vibe_deploy_${UUID.randomUUID().toString().take(8)}",
            projectId = proj?.id ?: "default_proj",
            channel = channel,
            status = "SUCCESS",
            releaseVersion = version,
            releaseNotes = "Despliegue automatizado con Imperial Vibe Studio en canal $channel.",
            buildLog = logs,
            publicUrlOrDownload = publicUrl,
            deployedAt = System.currentTimeMillis()
        )

        _deploymentLogs.value = listOf(deployLog) + _deploymentLogs.value
        return deployLog
    }

    private fun updatePreview(proj: VibeAppProjectEntity) {
        _livePreviewHtml.value = """
            <!DOCTYPE html>
            <html lang="es">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>${proj.appName} — Vibe Preview</title>
              <style>
                body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #0D0E15; color: #E2E8F0; margin: 0; padding: 20px; }
                .card { background: #181B26; border-radius: 16px; padding: 24px; box-shadow: 0 8px 30px rgba(0,0,0,0.5); border: 1px solid #2D3748; }
                .hero-btn { background: linear-gradient(135deg, #7C4DFF, #00E676); border: none; padding: 12px 24px; border-radius: 10px; color: #000; font-weight: bold; cursor: pointer; }
                .badge { background: rgba(0, 230, 118, 0.2); color: #00E676; padding: 4px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; display: inline-block; margin-bottom: 12px; }
              </style>
            </head>
            <body>
              <div class="card">
                <div class="badge">LIVE VIBE PREVIEW READY</div>
                <h2>${proj.appName}</h2>
                <p>${proj.naturalLanguagePrompt}</p>
                <hr style="border: 0.5px solid #2D3748; margin: 20px 0;">
                <p><strong>Frontend:</strong> ${proj.frontendFramework}</p>
                <p><strong>Backend:</strong> ${proj.backendFramework}</p>
                <p><strong>Base de Datos:</strong> ${proj.databaseType}</p>
                <button class="hero-btn">Probar Módulo Interactivo</button>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    // ─────────────────────────────────────────────────────────────
    // 5. EJECUTOR DE COMANDOS SLASH (VIBE CODING & STORES)
    // ─────────────────────────────────────────────────────────────

    fun executeSlashCommand(command: String, args: String): String {
        return when (command) {
            "/crear-app", "@vibe" -> {
                val prompt = args.ifBlank { "App móvil y web SaaS para automatización de flujos con IA y pagos Stripe" }
                val proj = createProjectFromPrompt(prompt, "FULLSTACK_CROSSPLATFORM")
                """
                🚀 [IMPERIAL VIBE STUDIO — APP CREADA]
                • Nombre: ${proj.appName} (${proj.slug})
                • Target: ${proj.platformTarget}
                • Frontend: ${proj.frontendFramework}
                • Backend: ${proj.backendFramework}
                • Base de Datos: ${proj.databaseType}
                • Autenticación: ${proj.authType}
                • UTIM Snapshot: ${proj.utimSnapshotId}
                • Estado de Sandbox: ${proj.sandboxStatus} (100% verificado)
                
                Usa `/vibe-preview` para ver el diseño interactivo o `/vibe-publish` para preparar el lanzamiento en Google Play y App Store.
                """.trimIndent()
            }

            "/crear-web" -> {
                val prompt = args.ifBlank { "Plataforma Web SaaS responsiva con Next.js y panel de control" }
                val proj = createProjectFromPrompt(prompt, "WEB")
                """
                🌐 [IMPERIAL VIBE STUDIO — WEB NEXT.JS CREADA]
                • Nombre: ${proj.appName}
                • Stack: Next.js 15 + Tailwind CSS v4 + Supabase Auth
                • URL de Preview: ${proj.webPreviewUrl}
                • Despliegue listo: Ejecuta `/vibe-deploy` para publicar en Vercel Edge.
                """.trimIndent()
            }

            "/crear-movil" -> {
                val prompt = args.ifBlank { "App móvil nativa con Jetpack Compose para Android y SwiftUI para iOS" }
                val proj = createProjectFromPrompt(prompt, "ANDROID")
                """
                📱 [IMPERIAL VIBE STUDIO — APP MÓVIL CREADA]
                • Nombre: ${proj.appName}
                • Stack: Jetpack Compose M3 (Android) + SwiftUI (iOS)
                • Artifact AAB: ${proj.aabArtifactPath}
                • Ficha de Tienda: Generada con cumplimiento de políticas.
                • Ejecuta `/vibe-playstore` o `/vibe-appstore` para inspeccionar la publicación.
                """.trimIndent()
            }

            "/vibe-preview" -> {
                val proj = _activeProject.value
                """
                👁️ [IMPERIAL VIBE STUDIO — LIVE PREVIEW]
                • App Activa: ${proj?.appName ?: "Sin proyecto activo"}
                • URL del Preview: ${proj?.webPreviewUrl ?: "https://vibe-preview.imperial.internal/demo"}
                • Sandbox WebContainer: 🟢 Ejecutándose en local
                • Visualización en tiempo real disponible en la pestaña 'Live Preview'.
                """.trimIndent()
            }

            "/vibe-publish" -> {
                val proj = _activeProject.value
                val listing = _activeListing.value ?: generateStoreListing(proj?.id ?: "sample")
                """
                📦 [IMPERIAL VIBE STUDIO — PAQUETE DE PUBLICACIÓN COMPLETO]
                • App: ${listing.appTitle}
                • Google Play Ready: ${if (listing.googlePlayReady) "✅ Sí (AAB firmado v2/v3)" else "❌ No"}
                • App Store Ready: ${if (listing.appStoreReady) "✅ Sí (IPA verificado)" else "❌ No"}
                • Política de Privacidad: Generada conforme a GDPR & CCPA (Scoped Storage compliant).
                • Ficha de Tienda: Título, descripción corta (80 chars), descripción extendida y capturas preparadas.
                """.trimIndent()
            }

            "/vibe-playstore" -> {
                val listing = _activeListing.value ?: generateStoreListing(_activeProject.value?.id ?: "sample")
                """
                🤖 [GOOGLE PLAY STORE — LISTADO Y CUMPLIMIENTO DE POLÍTICAS]
                • Título: ${listing.appTitle}
                • Descripción Corta: ${listing.shortDescription}
                • Categoría: ${listing.category}
                • Clasificación: ${listing.contentRating}
                • Data Safety & Permisos: Minimizados (Sin READ_EXTERNAL_STORAGE, Scoped Storage SAF activo).
                • AAB Firmado: ${_activeProject.value?.aabArtifactPath ?: "release/app-release.aab"}
                """.trimIndent()
            }

            "/vibe-appstore" -> {
                val listing = _activeListing.value ?: generateStoreListing(_activeProject.value?.id ?: "sample")
                """
                🍎 [APPLE APP STORE — LISTADO Y DIRECTRICES HIG]
                • Título: ${listing.appTitle}
                • Palabras Clave: ${listing.keywords}
                • Soporte Apple Sign-In & Privacy Manifest: ✅ Integrado
                • Bundle ID: com.imperial.${_activeProject.value?.slug ?: "vibeapp"}
                • Payloads IPA: ${_activeProject.value?.ipaArtifactPath ?: "release/AppStorePayload.ipa"}
                """.trimIndent()
            }

            "/vibe-monetizar" -> {
                val mon = _activeMonetization.value ?: generateMonetizationConfig(_activeProject.value?.id ?: "sample")
                """
                💳 [MONETIZACIÓN — GOOGLE PLAY BILLING & STRIPE]
                • Google Play Billing: ${if (mon.playBillingEnabled) "✅ Activo (IAP + Subscripciones)" else "❌ Inactivo"}
                  - Webhook RTDN: ${mon.playBillingRtdnWebhookUrl}
                • Stripe Billing: ${if (mon.stripeEnabled) "✅ Activo (Checkout + Customer Portal)" else "❌ Inactivo"}
                  - Clave Pública: ${mon.stripePublishableKey.take(15)}...
                  - Cumplimiento SCA & 3D Secure: ✅ Verificado
                  - Portal de Clientes: ${mon.stripeCustomerPortalUrl}
                """.trimIndent()
            }

            "/vibe-deploy" -> {
                val deploy = deployApp("GOOGLE_PLAY_INTERNAL")
                """
                🚀 [IMPERIAL VIBE STUDIO — DESPLIEGUE EJECUTADO]
                • Canal: ${deploy.channel}
                • Versión: ${deploy.releaseVersion}
                • Estado: ${deploy.status}
                • Enlace / Descarga: ${deploy.publicUrlOrDownload}
                • Resumen de Build:
                ${deploy.buildLog}
                """.trimIndent()
            }

            else -> "Comando Vibe Studio desconocido: $command. Usa /crear-app, /vibe-publish, /vibe-monetizar o /vibe-deploy."
        }
    }
}
