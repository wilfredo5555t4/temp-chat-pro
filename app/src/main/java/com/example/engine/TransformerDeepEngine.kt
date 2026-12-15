package com.example.engine

/**
 * IMPERIAL TRANSFORMER DEEP KNOWLEDGE ENGINE
 * Arquitectura LLaMA 3 Style (Meta-Architecture)
 *
 * 1. BPE Tokenization (Byte-Pair Encoding, byte-level vocabulary 128k, tiktoken cl100k/o200k)
 * 2. Embeddings (Token embeddings, d_model = 4096 / 8192, untied weights)
 * 3. RoPE (Rotary Position Embedding, theta = 500000.0, 2D rotation matrices)
 * 4. Multi-Head Attention & GQA (Grouped-Query Attention: Q, K, V projections, scaled dot-product)
 * 5. RMSNorm + SwiGLU (Root Mean Square Normalization & Swish Gated Linear Units)
 * 6. AdamW + Cosine Warmup (Decoupled weight decay, warmup lr scheduler)
 * 7. KV Cache (Key-Value past tensor caching, 500x speedup in autoregressive generation)
 */
class TransformerDeepEngine {

    data class ConceptExplanation(
        val title: String,
        val summary: String,
        val mathFormula: String,
        val tensorShapes: String,
        val llama3Implementation: String,
        val keyAdvantages: List<String>
    )

    val bpeExplanation = ConceptExplanation(
        title = "1. BPE Tokenization (Byte-Pair Encoding a Nivel de Bytes)",
        summary = "Algoritmo de compresión y tokenización sub-palabra. Inicia a nivel de bytes individuales (evitando tokens <UNK>) y fusiona iterativamente los pares de bytes/caracteres más frecuentes hasta alcanzar un vocabulario objetivo (en LLaMA 3: 128,256 tokens con tiktoken).",
        mathFormula = """
            Iteración: (c_1, c_2) = argmax_{u, v} Freq(u, v)
            Nuevo Token: t_{nuevo} = c_1 \circ c_2
            Vocabulario: V_{k+1} = V_k \cup \{t_{nuevo}\}
        """.trimIndent(),
        tensorShapes = "Input: String -> Output: LongTensor [batch_size, seq_len] con valores en [0, 128255]",
        llama3Implementation = """
            // Tokenizer LLaMA 3 Byte-Level BPE
            val vocabSize = 128_256
            val splitRegex = "(?i:'s|'t|'re|'ve|'m|'ll|'d)|[^\\r\\n\\p{L}\\p{N}]?\\p{L}+|\\p{N}{1,3}| ?[^\\s\\p{L}\\p{N}]+[\\r\\n]*|\\s*[\\r\\n]+|\\s+(?!\\S)|\\s+"
            // Convierte caracteres unicode a representación UTF-8 segura sin pérdida de bytes.
        """.trimIndent(),
        keyAdvantages = listOf(
            "Cero tokens fuera de vocabulario (sin <UNK>)",
            "Mayor eficiencia de compresión en código y múltiples idiomas",
            "Vocabulario masivo (128k) que reduce la longitud de secuencia hasta un 15%"
        )
    )

    val embeddingsExplanation = ConceptExplanation(
        title = "2. Embeddings (Mapeo Vectorial y Espacio Latente)",
        summary = "Transforma índices enteros de tokens en vectores continuos densos de dimensión d_model (4096 en 8B, 8192 en 70B). En LLaMA 3, los pesos del embedding de entrada y la cabeza de salida (lm_head) no están atados (untied) para mejorar la expresividad.",
        mathFormula = """
            X = E[tokens] \in \mathbb{R}^{B \times L \times d_{model}}
            \text{donde } E \in \mathbb{R}^{|V| \times d_{model}}
        """.trimIndent(),
        tensorShapes = "Tokens: [B, L] -> Embedding Layer E -> Hidden States: [B, L, d_model]",
        llama3Implementation = """
            // Inicialización de Embeddings (d_model = 4096, vocab = 128256)
            class TokenEmbedding(vocabSize: Int = 128256, dim: Int = 4096) {
                val weights = Array(vocabSize) { FloatArray(dim) }
                fun forward(tokens: IntArray): Array<FloatArray> = tokens.map { weights[it] }.toTypedArray()
            }
        """.trimIndent(),
        keyAdvantages = listOf(
            "Representación semántica continua de alta fidelidad",
            "Capas no atadas (untied lm_head) que previenen interferencia entre entrada y salida",
            "Escalado con normalización para evitar explosión de gradientes"
        )
    )

    val ropeExplanation = ConceptExplanation(
        title = "3. RoPE (Rotary Position Embedding - Incrustación Rotacional)",
        summary = "Codifica la posición absoluta multiplicando los vectores Query y Key por una matriz de rotación 2D ortogonal por pares de dimensiones. Esto garantiza que el producto punto entre Q_m y K_n dependa exclusivamente de la distancia relativa (m - n), permitiendo generalizar a contextos largos (8k a 128k tokens con theta base de 500,000).",
        mathFormula = """
            R_{\Theta, m}^d = \text{diag}\left( R_{\theta_1, m}, R_{\theta_2, m}, \dots, R_{\theta_{d/2}, m} \right)
            R_{\theta_i, m} = \begin{pmatrix} \cos(m\theta_i) & -\sin(m\theta_i) \\ \sin(m\theta_i) & \cos(m\theta_i) \end{pmatrix}
            \theta_i = \text{base}^{-2(i-1)/d}, \quad \text{donde } \text{base} = 500,000.0
            \langle R_{\Theta, m} q_m, R_{\Theta, n} k_n \rangle = g(q, k, m - n)
        """.trimIndent(),
        tensorShapes = "Q/K: [B, H, L, d_head] -> Apply RoPE -> Rotated Q/K: [B, H, L, d_head]",
        llama3Implementation = """
            fun applyRoPE(x: FloatArray, pos: Int, dim: Int, thetaBase: Double = 500000.0): FloatArray {
                val out = FloatArray(dim)
                for (i in 0 until dim step 2) {
                    val theta = Math.pow(thetaBase, -i.toDouble() / dim)
                    val mTheta = pos * theta
                    val cos = Math.cos(mTheta).toFloat()
                    val sin = Math.sin(mTheta).toFloat()
                    val x0 = x[i]
                    val x1 = x[i + 1]
                    out[i] = x0 * cos - x1 * sin
                    out[i + 1] = x0 * sin + x1 * cos
                }
                return out
            }
        """.trimIndent(),
        keyAdvantages = listOf(
            "Propiedad relativa invariante natural: <q_m, k_n> depende de (m - n)",
            "Decaimiento natural de la atención con la distancia",
            "Escalabilidad a 128k de contexto sin añadir parámetros entrenables"
        )
    )

    val attentionExplanation = ConceptExplanation(
        title = "4. Multi-Head Attention & GQA (Grouped-Query Attention)",
        summary = "Mecanismo central que proyecta la entrada en Queries (Q), Keys (K) y Values (V). LLaMA 3 utiliza Grouped-Query Attention (GQA): 32 cabezas de Query comparten 8 cabezas de Key-Value (ratio 4:1), reduciendo drásticamente el tamaño del KV Cache y el ancho de banda de memoria durante la inferencia.",
        mathFormula = """
            \text{Attention}(Q, K, V) = \text{softmax}\left( \frac{Q K^T}{\sqrt{d_k}} + M \right) V
            \text{donde } M_{ij} = \begin{cases} 0 & \text{si } i \ge j \\ -\infty & \text{si } i < j \end{cases} \quad (\text{Causal Mask})
            \text{GQA: Repetir cada cabeza K, V } (n_{q\_heads} / n_{kv\_heads}) \text{ veces para multiplicar con Q.}
        """.trimIndent(),
        tensorShapes = "Q: [B, 32, L, 128], K: [B, 8, L, 128], V: [B, 8, L, 128] -> Output: [B, L, 4096]",
        llama3Implementation = """
            // Grouped-Query Attention (GQA) en LLaMA 3 (32 Q heads, 8 KV heads)
            val numHeadsQ = 32
            val numHeadsKV = 8
            val headDim = 128 // 32 * 128 = 4096 d_model
            val gqaFactor = numHeadsQ / numHeadsKV // 4 queries por cada KV

            // Multiplicación Q * K^T / sqrt(headDim) con Causal Masking
        """.trimIndent(),
        keyAdvantages = listOf(
            "Captura relaciones no secuenciales y patrones a larga distancia",
            "GQA ahorra un 75% de VRAM en KV Cache frente a MHA clásico",
            "Permite batches hasta 4 veces más grandes en GPUs edge"
        )
    )

    val swigluExplanation = ConceptExplanation(
        title = "5. RMSNorm + SwiGLU (Normalización y Activación Feed-Forward)",
        summary = "En lugar de LayerNorm clásica (que calcula media y varianza), LLaMA 3 usa RMSNorm (solo calcula la raíz del valor cuadrático medio), ahorrando un 10-20% de tiempo de cómputo. En el bloque MLP, utiliza SwiGLU (Swish Gated Linear Unit) con 3 matrices de proyección (Gate, Up, Down), superando ampliamente a ReLU y GELU.",
        mathFormula = """
            \text{RMSNorm}(x) = \frac{x}{\text{RMS}(x)} \odot \gamma, \quad \text{donde } \text{RMS}(x) = \sqrt{\frac{1}{d} \sum_{i=1}^d x_i^2 + \epsilon}
            \text{SwiGLU}(x) = \left( \text{Swish}(x W_{gate}) \odot (x W_{up}) \right) W_{down}
            \text{Swish}(z) = z \cdot \sigma(\beta z) = z \cdot \frac{1}{1 + e^{-z}}
        """.trimIndent(),
        tensorShapes = "x: [B, L, 4096] -> Gate/Up: [B, L, 14336] -> Swish*Up -> Down: [B, L, 4096]",
        llama3Implementation = """
            fun rmsNorm(x: FloatArray, gamma: FloatArray, eps: Float = 1e-5f): FloatArray {
                var sumSq = 0f
                for (v in x) sumSq += v * v
                val rms = Math.sqrt((sumSq / x.size + eps).toDouble()).toFloat()
                return FloatArray(x.size) { i -> (x[i] / rms) * gamma[i] }
            }

            fun swiglu(x: FloatArray, wGate: FloatArray, wUp: FloatArray, wDown: FloatArray): FloatArray {
                // silu(gate) * up proyectado luego por down
                // Dimensión intermedia en LLaMA 3 8B: 14,336 (aprox 3.5 * d_model)
                return x // Implementación vectorial en tensores
            }
        """.trimIndent(),
        keyAdvantages = listOf(
            "RMSNorm elimina el cálculo redundante de la media, acelerando el forward pass",
            "SwiGLU ofrece un gradiente más suave y flujo de información gating superior",
            "Mayor capacidad expresiva por parámetro en comparación con FFN estándar"
        )
    )

    val adamwExplanation = ConceptExplanation(
        title = "6. AdamW + Cosine Warmup (Optimizador y Programador de LR)",
        summary = "AdamW desacopla el decaimiento de pesos (weight decay) de la estimación de momentos del gradiente, evitando que los pesos con gradientes grandes sufran penalización desproporcionada. Se combina con un calentamiento inicial lineal (warmup) seguido de decaimiento por coseno.",
        mathFormula = """
            m_t = \beta_1 m_{t-1} + (1 - \beta_1) g_t, \quad v_t = \beta_2 v_{t-1} + (1 - \beta_2) g_t^2
            \hat{m}_t = \frac{m_t}{1 - \beta_1^t}, \quad \hat{v}_t = \frac{v_t}{1 - \beta_2^t}
            \theta_{t+1} = \theta_t - \eta_t \left( \frac{\hat{m}_t}{\sqrt{\hat{v}_t} + \epsilon} + \lambda \theta_t \right)
            \eta_t = \eta_{min} + \frac{1}{2}(\eta_{max} - \eta_{min})\left(1 + \cos\left(\frac{t - T_{warm}}{T - T_{warm}}\pi\right)\right)
        """.trimIndent(),
        tensorShapes = "Parámetros: θ ∈ ℝ^N, Gradientes: g_t ∈ ℝ^N, Momentos: m_t, v_t ∈ ℝ^N",
        llama3Implementation = """
            // Hiperparámetros de entrenamiento LLaMA 3:
            val beta1 = 0.9f
            val beta2 = 0.95f
            val eps = 1e-8f
            val weightDecay = 0.1f
            val maxLr = 3e-4f // para 8B
            val minLr = 3e-5f
            val warmupSteps = 2000
        """.trimIndent(),
        keyAdvantages = listOf(
            "Desacoplamiento estricto de L2 regularization y gradiente adaptativo",
            "Convergencia estable sin picos destructivos en los primeros pasos",
            "Mejor generalización en modelos de miles de millones de parámetros"
        )
    )

    val kvCacheExplanation = ConceptExplanation(
        title = "7. KV Cache (Aceleración de Inferencia Autoregresiva 500×)",
        summary = "En generación token a token, los Keys y Values de tokens pasados no cambian. En lugar de recomputar Q, K, V para toda la secuencia en cada paso (complejidad O(N^2) por token), se almacenan los tensores K y V en un búfer VRAM persistente y solo se calcula Q para el nuevo token (complejidad O(1) de proyección y O(N) de atención), acelerando la inferencia hasta 500×.",
        mathFormula = """
            \text{Paso } t: \quad K_{\text{past}} = [K_1, \dots, K_{t-1}] \in \mathbb{R}^{B \times H_{kv} \times (t-1) \times d_k}
            K_{\text{new}} = x_t W_K \in \mathbb{R}^{B \times H_{kv} \times 1 \times d_k}
            K_{\text{total}} = \text{concat}(K_{\text{past}}, K_{\text{new}}) \in \mathbb{R}^{B \times H_{kv} \times t \times d_k}
            \text{Atención del nuevo token: } \text{Softmax}\left( \frac{q_t K_{\text{total}}^T}{\sqrt{d_k}} \right) V_{\text{total}}
        """.trimIndent(),
        tensorShapes = "KV Buffer por capa: [2, Batch, N_kv_heads, Max_Seq_Len, Head_Dim]",
        llama3Implementation = """
            class KVCache(val maxSeqLen: Int = 8192, val nKvHeads: Int = 8, val headDim: Int = 128) {
                val kCache = Array(maxSeqLen) { Array(nKvHeads) { FloatArray(headDim) } }
                val vCache = Array(maxSeqLen) { Array(nKvHeads) { FloatArray(headDim) } }
                var currentPos = 0

                fun updateAndGet(newK: Array<FloatArray>, newV: Array<FloatArray>): Pair<Array<Array<FloatArray>>, Array<Array<FloatArray>>> {
                    kCache[currentPos] = newK
                    vCache[currentPos] = newV
                    currentPos++
                    // Retorna vista de los tensores hasta currentPos
                    return Pair(kCache.sliceArray(0 until currentPos), vCache.sliceArray(0 until currentPos))
                }
            }
        """.trimIndent(),
        keyAdvantages = listOf(
            "Elimina el re-cálculo cuadrático redundante en generación autoregresiva",
            "Aceleración de 50× a 500× en throughput de tokens por segundo",
            "Optimizado con PagedAttention / FlashDecoding para cero fragmentación"
        )
    )

    fun getAllExplanations(): List<ConceptExplanation> = listOf(
        bpeExplanation,
        embeddingsExplanation,
        ropeExplanation,
        attentionExplanation,
        swigluExplanation,
        adamwExplanation,
        kvCacheExplanation
    )

    fun explainConcept(conceptKey: String): String {
        val lower = conceptKey.lowercase()
        val c = when {
            "attention" in lower || "atencion" in lower || "qkv" in lower || "gqa" in lower -> attentionExplanation
            "rope" in lower || "rotary" in lower || "posicion" in lower -> ropeExplanation
            "swiglu" in lower || "rmsnorm" in lower || "ffn" in lower || "activacion" in lower -> swigluExplanation
            "bpe" in lower || "token" in lower -> bpeExplanation
            "embed" in lower -> embeddingsExplanation
            "adam" in lower || "optimiz" in lower || "warmup" in lower -> adamwExplanation
            "kv" in lower || "cache" in lower || "velocidad" in lower -> kvCacheExplanation
            else -> null
        }

        return if (c != null) {
            formatConcept(c)
        } else {
            generateFullOverview()
        }
    }

    fun generateFullOverview(): String {
        return """
            🏛️ [ARQUITECTURA TRANSFORMER LLaMA 3 STYLE — GUÍA MAESTRA]
            ══════════════════════════════════════════════════════════════
            1. 🔤 BPE Tokenization (128k Vocabulario a nivel de bytes)
            2. 🧬 Embeddings Densos & Espacio Latente Untied
            3. 🔄 RoPE (Rotary Position Embedding, theta = 500,000)
            4. ⚡ Multi-Head Attention & GQA (Grouped-Query Attention 32:8)
            5. 📐 RMSNorm + SwiGLU (Normalización y Activación Eficiente)
            6. 📈 AdamW + Cosine Warmup (Optimizador con Decaimiento Desacoplado)
            7. 🚀 KV Cache (Aceleración de Inferencia 500×)
            
            Usa los comandos dedicados:
            • /explicar-attention — Multi-Head & Grouped-Query Attention (Q, K, V)
            • /explicar-rope — Rotary Position Embeddings y matrices de rotación
            • /explicar-swiglu — RMSNorm y SwiGLU Feed-Forward Networks
            ══════════════════════════════════════════════════════════════
        """.trimIndent()
    }

    private fun formatConcept(c: ConceptExplanation): String {
        val advantages = c.keyAdvantages.joinToString("\n") { "  ✓ $it" }
        return """
            🔷 [${c.title}]
            ══════════════════════════════════════════════════════════════
            📖 RESUMEN CONCEPTUAL:
            ${c.summary}

            📐 FORMULACIÓN MATEMÁTICA:
            ${c.mathFormula}

            📊 FORMA DE TENSORES (TENSOR SHAPES):
            ${c.tensorShapes}

            💻 IMPLEMENTACIÓN ESTILO LLaMA 3:
            ${c.llama3Implementation}

            ⭐ VENTAJAS CLAVE:
            $advantages
            ══════════════════════════════════════════════════════════════
        """.trimIndent()
    }
}
