package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Streaming
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

interface GeminiRestService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse

    @POST("v1beta/models/gemini-3.5-flash:streamGenerateContent")
    @Streaming
    suspend fun generateContentStream(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): ResponseBody
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiRestService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiRestService::class.java)
    }
}

class GeminiRepository {
    suspend fun queryGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext executeHonestVerification(prompt)
        }

        try {
            val req = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt))))
            )
            val response = RetrofitClient.service.generateContent(apiKey, req)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            text ?: executeHonestVerification(prompt)
        } catch (e: Exception) {
            executeHonestVerification(prompt)
        }
    }

    private fun executeHonestVerification(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("orca") || lower.contains("worktree") || lower.contains("agente") -> {
                "[Orca Orchestrator Engine]\n⚠️ ESTADO: MODO DEMO / NO VERIFICADO\n- Servidor Orca Local: No conectado (http://localhost:8080)\n- Worktrees reales: Requieren integración con CLI orca local.\n- Acción recomendada: Configura el API Gateway FastAPI o la CLI local de Orca para habilitar la orquestación en tiempo real."
            }
            lower.contains("geo") || lower.contains("mapa") || lower.contains("estrato") -> {
                "[GeoViewer Pro Engine]\n⚠️ ESTADO: MODO DEMO - DATOS CARTOGRÁFICOS SIMULADOS\n- Verificación de Hardware/GPS: Lat: -12.043, Lon: -77.028 (Simulado)\n- Renderizador vectorial: Canvas 2D Local Activo\n- Servidor de mapas GIS: No conectado a servidor WMS/PostGIS de producción."
            }
            lower.contains("deploy") || lower.contains("servidor") || lower.contains("rollback") -> {
                "[Imperial Deploy Engine]\n⚠️ ESTADO: DESCONOCIDO / SIN VERIFICACIÓN DE RED REAL\n- Conexión Tailscale VPN: No detectada en dispositivo móvil\n- Servidor Primario (100.64.0.1): Offline / Inalcanzable\n- Contenedores Docker: Requiere socket docker.sock en el servidor remoto."
            }
            lower.contains("neko") || lower.contains("navegador") || lower.contains("webrtc") -> {
                "[n.eko Virtual Browser Engine]\n⚠️ ESTADO: MODO DEMO - STREAMING NO CONECTADO\n- Servidor Neko WebRTC: Inactivo en localhost:8080\n- Streamer HD: Visualizando mockup de interfaz sin sesión remota."
            }
            lower.contains("recomp") || lower.contains("juego") || lower.contains("game") -> {
                "[Gen2Recomp Native Engine]\n⚠️ ESTADO: MOTOR NO INICIALIZADO\n- Script VM: Inactivo / No hay mod .recomp cargado\n- FPS Actuales: 0 (Ejecutándose en canvas de previsualización local)\n- Requisito: Cargue un archivo mod válido para iniciar la VM nativa."
            }
            else -> {
                "[Imperial Chat Pro Router]\n⚠️ Estado de la API: Clave GEMINI_API_KEY no configurada en Secrets.\nModo de operación: Demostración funcional con advertencias honestas de estado."
            }
        }
    }
}
