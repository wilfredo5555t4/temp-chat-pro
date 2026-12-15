package com.example.engine

import com.example.data.local.SystemDesignChapterEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * SYSTEM DESIGN KNOWLEDGE BASE ENGINE
 * 28 Capítulos completos de System Design Interview con patrones arquitectónicos,
 * fórmulas de estimación de capacidad, comparador de bases de datos y generador de diseños.
 */
class SystemDesignKnowledgeEngine {

    val allChapters: List<SystemDesignChapterEntity> = listOf(
        SystemDesignChapterEntity(
            chapterId = 1,
            title = "1. Escala de Cero a Millones de Usuarios",
            category = "Fundamentos",
            keyPatterns = "Load Balancer, Stateless Web Tier, Caching (Redis/Memcached), Database Replication (Master-Slave), Database Sharding, CDN, Message Queues (Kafka/RabbitMQ)",
            capacityFormula = "QPS = DAU * Req_por_usuario / 86400; Peak QPS = QPS * 2",
            tradeOffs = "Escalado vertical (fácil pero limitado por hardware) vs Escalado horizontal (sin límites pero requiere stateful/stateless decoupling).",
            fullSummary = "Guía paso a paso para transformar una app monolítica en una arquitectura distribuida tolerante a fallos. Desacoplamiento de estado en Redis, CDN perimetral para estáticos, réplicas de lectura de BD y particionamiento horizontal (sharding)."
        ),
        SystemDesignChapterEntity(
            chapterId = 2,
            title = "2. Estimación de Capacidad & Regla 80/20",
            category = "Fundamentos",
            keyPatterns = "Power of Two math, Latency Numbers Every Programmer Should Know (L1: 0.5ns, RAM: 100ns, SSD: 100µs, Red: 10ms, Disco: 10ms)",
            capacityFormula = "Storage/Year = Daily_Writes * Size_per_record * 365; Bandwidth = (Daily_Requests * Avg_Payload_Size) / 86400",
            tradeOffs = "Sobredimensionar (costos altos en cloud) vs Subdimensionar (riesgo de outages en picos de tráfico).",
            fullSummary = "Técnicas de cálculo rápido (Back of the envelope estimation) para QPS promedio, QPS pico, almacenamiento a 5 años, ancho de banda entrante/saliente y requerimientos de memoria RAM para caché del 20% de datos calientes."
        ),
        SystemDesignChapterEntity(
            chapterId = 3,
            title = "3. Framework para Entrevistas de System Design en 4 Pasos",
            category = "Fundamentos",
            keyPatterns = "Step 1: Understand Problem & Scope, Step 2: High-Level Design, Step 3: Deep Dive, Step 4: Wrap-Up & Bottlenecks",
            capacityFormula = "Tiempo sugerido: 45 min (5 min clarificación, 10 min arquitectura alto nivel, 20 min deep dive, 10 min wrap-up)",
            tradeOffs = "Profundidad técnica vs Visión holística del sistema.",
            fullSummary = "Metodología estructurada para resolver cualquier problema de diseño de sistemas sin atascarse. Aclaración de requisitos funcionales y no funcionales, definición de APIs REST/gRPC y diagramación de componentes."
        ),
        SystemDesignChapterEntity(
            chapterId = 4,
            title = "4. Diseñar un Rate Limiter Distribuido",
            category = "Sistemas Distribuidos",
            keyPatterns = "Token Bucket, Leaky Bucket, Fixed Window Counter, Sliding Window Log, Sliding Window Counter, Redis Sorted Sets + Lua Scripting",
            capacityFormula = "Memoria = Usuarios_activos * (Key_size + Timestamp + Counter_size) ≈ 10M * 20 bytes = 200 MB",
            tradeOffs = "Precisión exacta (Sliding Window Log, mayor consumo de memoria) vs Eficiencia en memoria (Sliding Window Counter / Token Bucket).",
            fullSummary = "Protección de APIs contra abusos y DDoS. Implementación con Redis y scripts atómicos en Lua para evitar race conditions en entornos distribuidos. Manejo del código HTTP 429 Too Many Requests y cabeceras Retry-After."
        ),
        SystemDesignChapterEntity(
            chapterId = 5,
            title = "5. Consistent Hashing & Nodos Virtuales",
            category = "Sistemas Distribuidos",
            keyPatterns = "Hash Ring (2^32 - 1), Virtual Nodes (Vnodes), Rebalancing mínimo (k/n llaves desplazadas), MurmurHash3 / MD5",
            capacityFormula = "Desbalanceo estándar = σ / μ ≈ 1 / sqrt(Número_de_vnodes). Con 200 vnodes, desvío < 5%",
            tradeOffs = "Más nodos virtuales (distribución más uniforme) vs Mayor consumo de memoria para metadata de enrutamiento.",
            fullSummary = "Algoritmo esencial para particionamiento de datos en DynamoDB, Cassandra y Discord. Permite añadir o remover servidores dinámicamente minimizando el movimiento de datos entre nodos."
        ),
        SystemDesignChapterEntity(
            chapterId = 6,
            title = "6. Almacén Clave-Valor Distribuido (KV Store)",
            category = "Bases de Datos",
            keyPatterns = "Teorema CAP (CP vs AP), Quorum Consensus (W + R > N), Sloppy Quorum & Hinted Handoff, Vector Clocks, Merkle Trees (Anti-entropy), LSM Trees",
            capacityFormula = "Lectura consistente garantizada si W (quórum escritura) + R (quórum lectura) > N (factor de réplica)",
            tradeOffs = "Consistencia Fuerte (Linearizability con Paxos/Raft) vs Alta Disponibilidad (Eventual consistency con Gossip protocol).",
            fullSummary = "Diseño de un KV Store altamente disponible inspirado en Amazon Dynamo y Apache Cassandra. Escrituras ultra rápidas con WAL (Write-Ahead Log) y Memtable en memoria volcadas a SSTables inmutables."
        ),
        SystemDesignChapterEntity(
            chapterId = 7,
            title = "7. Generador de IDs Únicos Distribuidos (Snowflake)",
            category = "Sistemas Distribuidos",
            keyPatterns = "Twitter Snowflake 64-bit (1 bit signo + 41 bits epoch ms + 5 bits datacenter + 5 bits worker ID + 12 bits sequence)",
            capacityFormula = "Capacidad = 2^12 = 4096 IDs por milisegundo por nodo = ~4.096.000 IDs/segundo por worker",
            tradeOffs = "UUIDv4 (fácil sin servidor central, pero 128 bits desordenados que arruinan índices B-Tree) vs Snowflake (64 bits ordenados por tiempo).",
            fullSummary = "Generación de identidades globales únicas con orden temporal estricto (time-sortable) sin cuellos de botella de bases de datos centrales ni coordinación de red por cada ID."
        ),
        SystemDesignChapterEntity(
            chapterId = 8,
            title = "8. Diseñar un Acortador de URLs (TinyURL / Bitly)",
            category = "Alta Escala",
            keyPatterns = "Base62 Encoding (a-z, A-Z, 0-9), Pre-generated Key Generation Service (KGS), Bloom Filters, Redirección 301 vs 302",
            capacityFormula = "62^7 = 3.5 billones de URLs únicas. Con 100M URLs/día, dura 96 años.",
            tradeOffs = "301 Permanent Redirect (el navegador cachea la URL, reduce carga pero pierde analíticas) vs 302 Temporary (pasa por el servidor, registra métricas).",
            fullSummary = "Sistema de alta lectura (100:1 ratio lectura/escritura). Separación de Base de Datos relacional para metadata y KV Cache en memoria para resolver URLs en <10 ms."
        ),
        SystemDesignChapterEntity(
            chapterId = 9,
            title = "9. Diseñar un Web Crawler Distribuido",
            category = "Alta Escala",
            keyPatterns = "URL Frontier (Politeness + Priority), Robots.txt Cache, Content Deduplication (SimHash/MurmurHash), DNS Resolver Local Cache",
            capacityFormula = "Descargas = 1.000M páginas/mes = 400 páginas/seg. Con 500 KB/página = 200 MB/s de ancho de banda.",
            tradeOffs = "Frescura de datos (re-crawling frecuente) vs Respeto al servidor destino (Politeness delays).",
            fullSummary = "Arquitectura de rastreo web a escala masiva. Gestor de colas prioritarias por reputación de host, control de cortesía por IP, detección de bucles de redirección y almacenamiento en S3."
        ),
        SystemDesignChapterEntity(
            chapterId = 10,
            title = "10. Diseñar un Sistema de Notificaciones Masivo",
            category = "Alta Escala",
            keyPatterns = "APNs (Apple), FCM (Google), SMS Gateways (Twilio), Email (SendGrid), Priority Queues, Deduplication, User Preference DB",
            capacityFormula = "Pico = 10M notificaciones en 1 minuto = 166.000 mensajes/segundo.",
            tradeOffs = "Notificación en tiempo real (push inmediato) vs Agrupación (digests/batching para no saturar al usuario).",
            fullSummary = "Pipeline de mensajería asíncrono con RabbitMQ/Kafka. Manejo de fallos en proveedores externos con reintentos exponenciales, dead-letter queues y control de límites de envío por usuario."
        ),
        SystemDesignChapterEntity(
            chapterId = 11,
            title = "11. Diseñar el Feed de Noticias (News Feed)",
            category = "Alta Escala",
            keyPatterns = "Fanout-on-Write (Push model para usuarios normales) vs Fanout-on-Read (Pull model para celebridades / hotkeys), Feed Cache en Redis",
            capacityFormula = "Memoria Feed Cache = 50M DAU * 800 posts * 8 bytes (ID) = ~320 GB de memoria en cluster Redis.",
            tradeOffs = "Push (escritura costosa O(amigos), lectura instantánea O(1)) vs Pull (escritura O(1), lectura lenta con agregación O(amigos)).",
            fullSummary = "Arquitectura híbrida de generación de timelines utilizada en X / Twitter y Facebook. Almacenamiento en caché de listas de IDs de posts en Redis y ensamblado ultrarrápido de metadatos."
        ),
        SystemDesignChapterEntity(
            chapterId = 12,
            title = "12. Diseñar un Sistema de Chat en Tiempo Real",
            category = "Alta Escala",
            keyPatterns = "WebSockets persistentes, Connection Managers, Presence Servers (Heartbeats), Message Sync Queue, Ephemeral vs Permanent Storage",
            capacityFormula = "Conexiones activas concurrentes = 50M sockets * 10 KB/socket = 500 GB RAM en Connection Servers.",
            tradeOffs = "WebSockets (conexión bidireccional continua con bajo overhead) vs HTTP Long-Polling (mayor latencia y reconexiones frecuentes).",
            fullSummary = "Plataforma de mensajería instantánea tipo WhatsApp/Discord. Servidores de presencia con latidos cada 5s, enrutamiento de mensajes a través de Redis Pub/Sub y persistencia en Cassandra."
        ),
        SystemDesignChapterEntity(
            chapterId = 13,
            title = "13. Diseñar Autocompletado de Búsqueda (Typeahead)",
            category = "Alta Escala",
            keyPatterns = "Trie Data Structure, Pre-computed Top-K suggestions en cada nodo, MapReduce/Spark Offline Frequency Aggregation, In-Memory Trie Cache",
            capacityFormula = "Latencia objetivo < 50ms para mantener sensación de tiempo real mientras el usuario tipea.",
            tradeOffs = "Actualizaciones de frecuencia en tiempo real (pesado) vs Agregaciones por lotes offline cada noche (óptimo y escalable).",
            fullSummary = "Indexación de millones de términos de búsqueda en estructuras Trie en memoria con filtrado de palabras no deseadas, escalado geográfico y respuesta en <10 ms."
        ),
        SystemDesignChapterEntity(
            chapterId = 14,
            title = "14. Diseñar YouTube / Netflix (Video Streaming)",
            category = "Alta Escala",
            keyPatterns = "Transcoding DAG Pipeline (FFmpeg), CDN Edge Caching, Adaptive Bitrate Streaming (HLS / MPEG-DASH), Presigned S3 URLs",
            capacityFormula = "Ancho de banda = 5M streams simultáneos * 3 Mbps = 15 Tbps distribuidos en CDN global.",
            tradeOffs = "Almacenar múltiples resoluciones (1080p, 720p, 480p, 360p) (más storage) vs Transcodificar al vuelo (consumo CPU insostenible).",
            fullSummary = "Cadena de procesamiento de video distribuida: carga de bloques por trozos, pipeline de transcodificación asíncrono, segmentación en chunks de 5-10s (.ts/.m4s) y distribución por CDN."
        ),
        SystemDesignChapterEntity(
            chapterId = 15,
            title = "15. Diseñar Google Drive / Dropbox (Almacenamiento Cloud)",
            category = "Alta Escala",
            keyPatterns = "Block-level Deduplication (4 MB chunks), Content-Addressable Storage (SHA-256), Delta Sync, Metadata DB, Notification Sync Service",
            capacityFormula = "Ahorro de deduplicación: ~40% de espacio global al guardar bloques idénticos compartidos una sola vez.",
            tradeOffs = "Sincronización por archivo completo (mucho ancho de banda) vs Sincronización por delta de bloques (complejo pero eficiente).",
            fullSummary = "Sistema de archivos distribuido con control de versiones. Separación de almacenamiento de bloques brutos en Amazon S3 / Ceph y base de datos relacional para metadata y permisos de carpetas."
        ),
        SystemDesignChapterEntity(
            chapterId = 16,
            title = "16. Diseñar un Buscador Distribuido (Search Engine)",
            category = "Bases de Datos",
            keyPatterns = "Inverted Index (Posting Lists), Term Frequency - Inverse Document Frequency (TF-IDF / BM25), Partitioned Query Coordinator, Sharded Indices",
            capacityFormula = "Índice invertido = Documentos * Palabras_únicas * 8 bytes. Comprimido con Delta Encoding.",
            tradeOffs = "Indexación en tiempo real (costosa en I/O) vs Micro-batching de índices (segmentos Lucene inmutables volcados periódicamente).",
            fullSummary = "Arquitectura de motores de búsqueda distribuida inspirada en Elasticsearch / Lucene. Sharding de índices por documento o por término, puntuación BM25 y réplicas de búsqueda."
        ),
        SystemDesignChapterEntity(
            chapterId = 17,
            title = "17. Sistema de Métricas y Monitoreo en Tiempo Real",
            category = "Sistemas Distribuidos",
            keyPatterns = "Time-Series Database (TSDB), InfluxDB/Prometheus Pull vs Push model, Gorillas Compaction Algorithm, Downsampling (1s -> 1m -> 1h -> 1d), Alerting Rules",
            capacityFormula = "Compresión Gorilla: reduce floats de 64 bits a un promedio de 1.37 bytes por muestra.",
            tradeOffs = "Pull model (servidor central controla la tasa de scrape) vs Push model (agentes envían métricas, riesgo de saturar el ingestor).",
            fullSummary = "Monitoreo masivo de infraestructura para millones de servidores. Ingesta de contadores, medidores e histogramas, retención escalonada y motor de alertas de baja latencia."
        ),
        SystemDesignChapterEntity(
            chapterId = 18,
            title = "18. Agregador de Eventos de Clicks de Anuncios (Ad Click)",
            category = "Alta Escala",
            keyPatterns = "Apache Kafka, Flink/Spark Streaming, Sliding/Tumbling Windows, Watermarking (Out-of-order events), Exactly-Once Semantics, Lambda vs Kappa",
            capacityFormula = "Throughput = 100.000 clicks/seg * 1 KB = 100 MB/s sostenido de ingesta de eventos.",
            tradeOffs = "At-Least-Once (duplicados que alteran facturación) vs Exactly-Once con transacciones Kafka + checkpointing (imprescindible en ads).",
            fullSummary = "Pipeline analítico en tiempo real para conteo y facturación de anuncios publicitarios sin fraudes ni pérdidas de eventos por caídas de red o llegadas tardías."
        ),
        SystemDesignChapterEntity(
            chapterId = 19,
            title = "19. Servicio de Proximidad y Búsqueda Geoespacial (Yelp / Uber)",
            category = "Alta Escala",
            keyPatterns = "Geohash (Base32 2D to 1D mapping), Quadtree en memoria, Google S2 Geometry, Spatial Indexing en PostgreSQL (PostGIS)",
            capacityFormula = "Geohash longitud 6: celda de ~1.2 km x 0.6 km. Permite consultar 8 celdas adyacentes rápidamente.",
            tradeOffs = "Quadtree en memoria (ultra rápido pero requiere reconstrucción si se cae el nodo) vs Geohash en base de datos (fácil de cachear y escalar).",
            fullSummary = "Búsqueda de puntos de interés y vehículos cercanos en radio de X km. Filtrado por coordenadas lat/lon, cálculo de celdas vecinas y balanceo de carga geoespacial."
        ),
        SystemDesignChapterEntity(
            chapterId = 20,
            title = "20. Diseñar un Sistema de Reserva de Hoteles / Vuelos",
            category = "Sistemas Distribuidos",
            keyPatterns = "Distributed Lock (Redlock / ZooKeeper), Two-Phase Commit (2PC) vs Saga Pattern, Overbooking Mitigation, Idempotency Token",
            capacityFormula = "Bloqueo temporal de habitación con TTL de 10 minutos para permitir checkout seguro sin dobles reservas.",
            tradeOffs = "Pesimistic Locking (seguro contra dobles reservas, baja concurrencia) vs Optimistic Locking con versioning (alta concurrencia, reintentos).",
            fullSummary = "Transacciones financieras y de inventario con alta concurrencia. Prevención de reservas duplicadas (double booking) mediante tokens de idempotencia y máquinas de estado para checkout."
        ),
        SystemDesignChapterEntity(
            chapterId = 21,
            title = "21. Diseñar un Sistema de Pagos (Payment System)",
            category = "Sistemas Distribuidos",
            keyPatterns = "Idempotency Keys (UUIDv4 en cabecera), Double-Entry Bookkeeping (Partida Doble contable: Débito = Crédito), Reconciliation Worker, PSP Gateway Integration",
            capacityFormula = "Tolerancia a fallos: CERO pérdida de transacciones. Todas las tablas de ledger son estrictamente Append-Only inmutables.",
            tradeOffs = "Síncrono (bloquea la UI) vs Asíncrono (Webhook callbacks con reintentos idempotentes y verificación de firmas criptográficas).",
            fullSummary = "Ingeniería de pagos estilo Stripe. Libro mayor inmutable de doble entrada, conciliación bancaria automática nocturna y mitigación de fallos en pasarelas de pago."
        ),
        SystemDesignChapterEntity(
            chapterId = 22,
            title = "22. Diseñar una Billetera Digital (Digital Wallet)",
            category = "Sistemas Distribuidos",
            keyPatterns = "ACID Transactions, In-Memory Sharded Balance Store, Distributed Locking, Command Query Responsibility Segregation (CQRS), Event Sourcing",
            capacityFormula = "Capacidad = 10.000 transferencias/seg con latencia <20 ms y consistencia estricta en saldo.",
            tradeOffs = "Base de datos relacional tradicional (se bloquea en hotspots de cuentas con millones de pagos) vs Balance Sharding con colas en memoria.",
            fullSummary = "Gestión de balances en tiempo real para millones de transacciones por segundo sin permitir sobregiros ni saldos inconsistentes."
        ),
        SystemDesignChapterEntity(
            chapterId = 23,
            title = "23. Bloqueo Distribuido y Algoritmos de Consenso",
            category = "Sistemas Distribuidos",
            keyPatterns = "Raft Consensus (Leader Election, Log Replication), Paxos, Redis Redlock (Fencing Tokens), ZooKeeper Ephemeral Sequential Nodes, Chubby",
            capacityFormula = "Quórum necesario = (N / 2) + 1 nodos activos para tolerar caídas de (N - 1) / 2 servidores.",
            tradeOffs = "Raft/Paxos (consistencia formal matemáticamente probada) vs Redis Redlock (rápido pero sensible a pausas de GC y saltos de reloj NTP).",
            fullSummary = "Fundamentos del consenso en computación distribuida. Elección de líderes, replicación de registros de comandos y resolución de condiciones de carrera con Fencing Tokens."
        ),
        SystemDesignChapterEntity(
            chapterId = 24,
            title = "24. Arquitectura de Caché Distribuida a Gran Escala",
            category = "Sistemas Distribuidos",
            keyPatterns = "Cache-Aside, Write-Through, Write-Behind (Write-Back), Eviction Policies (LRU, LFU, 2Q, ARC), Cache Stampede Protection (XFetch / Mutex Locks)",
            capacityFormula = "Eficacia de Caché: Hit Ratio > 95% ideal; Memoria necesaria = 20% de los datos más accedidos (Principio de Pareto).",
            tradeOffs = "Write-Through (datos siempre sincronizados, mayor latencia de escritura) vs Write-Behind (escritura ultra rápida, riesgo de pérdida ante fallos).",
            fullSummary = "Estrategias avanzadas de caching para mitigar Cache Avalanche, Cache Penetration (con Bloom Filters) y Cache Breakdown (con cerrojos distribuidos)."
        ),
        SystemDesignChapterEntity(
            chapterId = 25,
            title = "25. Almacenamiento de Objetos Tipo S3 / Blob Storage",
            category = "Bases de Datos",
            keyPatterns = "Data Placement Engine, Erasure Coding (Reed-Solomon 8+4), Metadata Catalog (KV Store), Multipart Chunk Uploads, Garbage Collection",
            capacityFormula = "Erasure Coding 8+4: 50% de overhead de almacenamiento pero tolera la pérdida simultánea de 4 discos/servidores enteros.",
            tradeOffs = "Replicación 3x (200% overhead de disco, cómputo trivial) vs Erasure Coding (50% overhead, requiere CPU para cálculo polinómico de paridad).",
            fullSummary = "Almacenamiento de petabytes de archivos no estructurados con durabilidad de 11 nueves (99.999999999%). Detección de corrupción de bits mediante checksums periódicos."
        ),
        SystemDesignChapterEntity(
            chapterId = 26,
            title = "26. Tabla de Clasificación en Tiempo Real (Gaming Leaderboard)",
            category = "Alta Escala",
            keyPatterns = "Redis Sorted Sets (ZADD, ZREVRANGE, ZRANK), Skip Lists internas, Partitioned Leaderboard Segments, MapReduce Daily Snapshots",
            capacityFormula = "Complejidad temporal de inserción y consulta de rango: O(log(N) + M) donde N es número de jugadores.",
            tradeOffs = "Tabla global en Redis (fácil y rápida hasta 20M jugadores) vs Partición por ligas/niveles de puntuación para escalar a 500M+.",
            fullSummary = "Cálculo instantáneo de posiciones y clasificaciones competitivas en juegos multijugador masivos con millones de actualizaciones por minuto."
        ),
        SystemDesignChapterEntity(
            chapterId = 27,
            title = "27. Mensajería Efímera y Chats Cifrados de Extremo a Extremo",
            category = "Sistemas Distribuidos",
            keyPatterns = "Signal Protocol, Double Ratchet Algorithm, Diffie-Hellman Key Exchange (X3DH), Prekeys, Zero-Knowledge Storage, Auto-Destruct Timers",
            capacityFormula = "Almacenamiento en servidor: 0 bytes para mensajes entregados. Los metadatos de enrutamiento se purgan tras el ACK.",
            tradeOffs = "Búsqueda en servidor (imposible con cifrado de extremo a extremo) vs Búsqueda local en el dispositivo del cliente con SQLite cifrado (SQLCipher).",
            fullSummary = "Privacidad absoluta en comunicaciones digitales. Garantía de Forward Secrecy y Break-in Recovery de modo que la exposición de una llave no comprometa mensajes pasados ni futuros."
        ),
        SystemDesignChapterEntity(
            chapterId = 28,
            title = "28. Bases de Datos Geo-Distribuidas y Multi-Región",
            category = "Bases de Datos",
            keyPatterns = "Active-Active Multi-Region Replication, Conflict-free Replicated Data Types (CRDTs), Google Spanner TrueTime API (Atomic Clocks + GPS), CockroachDB",
            capacityFormula = "Latencia transregional: Limitada por la velocidad de la luz en fibra óptica (ej: Londres a NY ≈ 70ms ida y vuelta).",
            tradeOffs = "Latencia ultra baja local con consistencia eventual (CRDTs) vs Transacciones distribuidas globales serializables con TrueTime (mayor latencia por quórum).",
            fullSummary = "Sistemas de bases de datos que abarcan múltiples continentes. Superación del teorema CAP moderno con relojes atómicos y sincronización sin conflictos."
        )
    )

    fun searchChapters(query: String): List<SystemDesignChapterEntity> {
        val q = query.trim().lowercase()
        return allChapters.filter {
            it.title.lowercase().contains(q) ||
            it.category.lowercase().contains(q) ||
            it.keyPatterns.lowercase().contains(q) ||
            it.fullSummary.lowercase().contains(q)
        }
    }

    fun estimateCapacity(systemType: String, dau: Long = 10_000_000, reqPerUser: Int = 20): String {
        val totalDailyRequests = dau * reqPerUser
        val avgQps = totalDailyRequests / 86400
        val peakQps = avgQps * 2
        val avgPayloadKb: Double = when (systemType.lowercase()) {
            "video", "youtube", "netflix" -> 2048.0
            "twitter", "chat", "feed" -> 2.0
            "url", "tinyurl" -> 0.5
            "drive", "dropbox" -> 512.0
            else -> 4.0
        }
        val dailyStorageGb = (totalDailyRequests.toDouble() * avgPayloadKb) / (1024.0 * 1024.0)
        val fiveYearStorageTb = (dailyStorageGb * 365 * 5) / 1024.0
        val cacheMemoryGb = (dailyStorageGb * 0.20) // 20% rule of hot data

        return """📊 **Estimación de Capacidad para: ${systemType.uppercase()}**
─────────────────────────────────────────────
• **Usuarios Activos Diarios (DAU):** %,d
• **Peticiones por Usuario/Día:** $reqPerUser
• **Peticiones Totales Diarias:** %,d
─────────────────────────────────────────────
⚡ **Cálculo de QPS (Throughput):**
• **QPS Promedio:** %,d req/s
• **QPS Pico (Factor 2x):** %,d req/s

💾 **Cálculo de Almacenamiento & Red:**
• **Tamaño Promedio por Payload:** $avgPayloadKb KB
• **Almacenamiento Nuevo / Día:** %.2f GB
• **Almacenamiento Proyectado a 5 Años:** %.2f TB
• **Memoria RAM para Caché (Regla 80/20):** %.2f GB RAM
• **Ancho de Banda Entrante:** %.2f MB/s
─────────────────────────────────────────────
💡 *Consejo de Diseño:* Implementa particionamiento consistente (Consistent Hashing con Vnodes) para distribuir estos %,d QPS entre múltiples réplicas de lectura sin puntos únicos de fallo.""".format(
            dau, totalDailyRequests, avgQps, peakQps, dailyStorageGb, fiveYearStorageTb, cacheMemoryGb, (avgQps.toDouble() * avgPayloadKb) / 1024.0, peakQps
        )
    }

    fun compareDatabases(db1: String, db2: String): String {
        val d1 = db1.trim().lowercase()
        val d2 = db2.trim().lowercase()

        return """⚖️ **Comparativa Arquitectónica de Bases de Datos**
─────────────────────────────────────────────
• **Opción A:** `${db1.uppercase()}`
• **Opción B:** `${db2.uppercase()}`
─────────────────────────────────────────────
📋 **Matriz de Criterios de Selección:**

1. **Modelo de Datos & Esquema:**
   • **$db1:** ${if (d1.contains("post") || d1.contains("sql")) "Relacional estricto con ACID completo, Foreign Keys e índices B-Tree." else "NoSQL flexible (Documental / Columnar / KV) optimizado para escalado horizontal masivo."}
   • **$db2:** ${if (d2.contains("post") || d2.contains("sql")) "Relacional estricto con ACID completo, Foreign Keys e índices B-Tree." else "NoSQL flexible (Documental / Columnar / KV) optimizado para escalado horizontal masivo."}

2. **Garantías CAP & Consistencia:**
   • **$db1:** ${if (d1.contains("cass") || d1.contains("dynamo")) "AP (Alta Disponibilidad y Consistencia Eventual con Quórum W+R>N)." else "CP (Consistencia Fuerte y Linearizabilidad con replicación síncrona)."}
   • **$db2:** ${if (d2.contains("cass") || d2.contains("dynamo")) "AP (Alta Disponibilidad y Consistencia Eventual con Quórum W+R>N)." else "CP (Consistencia Fuerte y Linearizabilidad con replicación síncrona)."}

3. **Escalabilidad & Particionamiento:**
   • **$db1:** ${if (d1.contains("redis")) "En memoria con persistencia RDB/AOF. Sharding con Redis Cluster." else "Escalado horizontal mediante sharding por clave de partición."}
   • **$db2:** ${if (d2.contains("redis")) "En memoria con persistencia RDB/AOF. Sharding con Redis Cluster." else "Escalado horizontal mediante sharding por clave de partición."}

4. **Recomendación para Producción:**
   > Para transacciones financieras y contables donde la pérdida de datos es inaceptable, usa **PostgreSQL / Spanner**. Para series temporales, eventos masivos o chat a escala de millones de usuarios, usa **Cassandra / DynamoDB / Redis**."""
    }

    fun getPatternDetails(patternName: String): String {
        val p = patternName.trim().lowercase()
        return when {
            p.contains("cqrs") -> """🏛️ **Patrón CQRS (Command Query Responsibility Segregation)**
• **Concepto:** Separa las operaciones de modificación de datos (Commands) de las de lectura (Queries).
• **Beneficios:** Modelos de lectura optimizados (desnormalizados en Elasticsearch/Redis) y modelos de escritura validados con eventos de dominio.
• **Casos de Uso:** Billeteras digitales, e-commerce masivo, sistemas con ratio 100:1 lectura vs escritura."""
            
            p.contains("saga") -> """🔄 **Patrón Saga (Transacciones Distribuidas)**
• **Concepto:** Secuencia de transacciones locales coordinadas sin bloqueo bifásico (2PC). Cada paso tiene una transacción compensatoria en caso de fallo.
• **Variantes:** Coreografía (eventos asíncronos en Kafka) vs Orquestación (un orquestador central coordina el flujo).
• **Casos de Uso:** Reservas de hoteles con vuelos, checkout de pagos multi-paso."""

            p.contains("consistent") || p.contains("hashing") -> """🎯 **Patrón Consistent Hashing con Nodos Virtuales**
• **Concepto:** Mapea llaves y servidores a un anillo circular (0 a 2^32 - 1). Solo mueve k/n llaves al añadir o quitar nodos.
• **Nodos Virtuales (Vnodes):** Cada servidor físico tiene múltiples posiciones virtuales para garantizar una distribución uniforme de carga.
• **Casos de Uso:** Memcached, DynamoDB, Cassandra, proxies de caché distribuida."""

            p.contains("circuit") -> """⚡ **Patrón Circuit Breaker**
• **Concepto:** Previene cascadas de fallos en microservicios abriendo el circuito si la tasa de error supera un umbral.
• **Estados:** Closed (flujo normal), Open (falla rápido sin llamar al servicio degradado), Half-Open (prueba con tráfico limitado).
• **Casos de Uso:** Gateways API, clientes HTTP para proveedores externos."""

            else -> """📐 **Patrón Arquitectónico: ${patternName.uppercase()}**
• **Descripción:** Patrón de diseño de sistemas distribuidos para garantizar tolerancia a fallos, desacoplamiento y escalabilidad.
• **Aplicación:** Integración en arquitecturas orientadas a eventos y clusters de alta disponibilidad."""
        }
    }

    suspend fun executeSlashCommand(cmd: String, argument: String): String = withContext(Dispatchers.Default) {
        when (cmd) {
            "/diseñar-sistema" -> {
                val query = argument.ifBlank { "chat" }
                val results = searchChapters(query)
                if (results.isNotEmpty()) {
                    val ch = results.first()
                    """🏗️ **Diseño de Sistema: ${ch.title}**
─────────────────────────────────────────────
• **Categoría:** ${ch.category}
• **Patrones Clave:** ${ch.keyPatterns}
• **Fórmula de Capacidad:** `${ch.capacityFormula}`
• **Trade-Offs Arquitectónicos:**
> ${ch.tradeOffs}
─────────────────────────────────────────────
📖 **Resumen Técnico:**
${ch.fullSummary}"""
                } else {
                    """🏗️ **Diseño de Sistema: Arquitectura para '$argument'**
─────────────────────────────────────────────
1. **Puntos de Entrada:** API Gateway + Rate Limiter con Token Bucket en Redis.
2. **Capa Web:** Stateless Workers con balanceo de carga L7 (ALB / Nginx).
3. **Capa de Negocio:** Microservicios desacoplados vía Apache Kafka con Event Sourcing.
4. **Capa de Datos:** PostgreSQL con réplicas de lectura para metadata + Cassandra / S3 para datos no estructurados.
5. **Caché:** Redis Cluster multinodo con política LRU y protección contra Cache Stampede."""
                }
            }
            "/estimar-capacidad" -> {
                val parts = argument.split(" ").filter { it.isNotBlank() }
                val sys = if (parts.isNotEmpty()) parts[0] else "chat"
                val dau = if (parts.size > 1) parts[1].toLongOrNull() ?: 10_000_000L else 10_000_000L
                val reqs = if (parts.size > 2) parts[2].toIntOrNull() ?: 20 else 20
                estimateCapacity(sys, dau, reqs)
            }
            "/patron" -> {
                getPatternDetails(argument.ifBlank { "CQRS" })
            }
            "/comparar-bases" -> {
                val parts = argument.split(" ").filter { it.isNotBlank() }
                val db1 = if (parts.isNotEmpty()) parts[0] else "PostgreSQL"
                val db2 = if (parts.size > 1) parts[1] else "Cassandra"
                compareDatabases(db1, db2)
            }
            else -> "Comando de System Design no reconocido: $cmd"
        }
    }
}
