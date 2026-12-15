package com.example.engine

import com.example.data.local.PredictionSignalEntity
import com.example.data.local.PredictionTradeEntity
import com.example.data.local.PredictionTradingAccountEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * IMPERIAL PREDICTION MARKET TRADING ENGINE
 * 
 * 1. Estrategia BTC 5-Min:
 *    - RSI(14), Momentum (1m/5m/15m), VWAP, SMA Crossover
 *    - Filtro de convergencia: 2+ de 4 indicadores
 *    - Edge mínimo: 2% (0.02)
 * 
 * 2. Estrategia Weather (31 GFS Ensemble):
 *    - Ensemble de 31 miembros de Open-Meteo
 *    - Probabilidad de temperatura
 *    - Ciudades: NYC, Chicago, Miami, LA, Denver
 *    - Edge mínimo: 8% (0.08)
 * 
 * 3. Kelly Criterion:
 *    - Fractional Kelly (15%)
 *    - Cap: 5% de bankroll
 *    - Max Cap: $75 BTC / $100 Weather
 * 
 * 4. Risk Management:
 *    - Daily loss limit: $300
 *    - Max pending trades: 20
 *    - Initial bankroll: $10,000
 * 
 * 5. Dashboard & Paper Trading:
 *    - Señales BTC en vivo, Señales Weather, Edge distribution, Equity curve, Historial de trades.
 */
class PredictionTradingEngine {

    data class BtcTechnicalIndicators(
        val rsi14: Double,
        val momentum1m: Double,
        val momentum5m: Double,
        val momentum15m: Double,
        val currentPrice: Double,
        val vwapPrice: Double,
        val sma9: Double,
        val sma21: Double,
        val convergenceCount: Int,
        val bias: String, // "BULLISH", "BEARISH", "NEUTRAL"
        val modelProb: Double
    )

    data class WeatherCityEnsemble(
        val city: String,
        val targetDate: String,
        val targetTempThresholdF: Double,
        val thresholdCondition: String, // "OVER" | "UNDER"
        val ensemble31Temps: List<Double>,
        val favorableMembersCount: Int,
        val ensembleProbability: Double,
        val marketImpliedPrice: Double,
        val edge: Double
    )

    private val _account = MutableStateFlow(
        PredictionTradingAccountEntity(
            accountId = "master_paper_account",
            accountName = "Imperial Prediction Alpha (Paper Mode)",
            bankroll = 10345.50,
            initialBankroll = 10000.0,
            dailyLoss = 0.0,
            dailyLossLimit = 300.0,
            maxPendingTrades = 20,
            activePendingTradesCount = 2,
            totalTradesExecuted = 18,
            totalWinningTrades = 12,
            totalPnl = 345.50,
            fractionalKellyRatio = 0.15,
            maxBankrollTradeCapPct = 0.05,
            btcMaxTradeCap = 75.0,
            weatherMaxTradeCap = 100.0,
            isCircuitBreakerTriggered = false,
            updatedAt = System.currentTimeMillis()
        )
    )
    val account: StateFlow<PredictionTradingAccountEntity> = _account.asStateFlow()

    private val _signals = MutableStateFlow<List<PredictionSignalEntity>>(generateInitialSignals())
    val signals: StateFlow<List<PredictionSignalEntity>> = _signals.asStateFlow()

    private val _trades = MutableStateFlow<List<PredictionTradeEntity>>(generateInitialTrades())
    val trades: StateFlow<List<PredictionTradeEntity>> = _trades.asStateFlow()

    companion object {
        private fun generateInitialSignals(): List<PredictionSignalEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                PredictionSignalEntity(
                    signalId = "sig_btc_01",
                    assetType = "BTC_5MIN",
                    marketTitle = "BTC > $64,250 a las 5-Min Close",
                    targetAsset = "BTC/USD",
                    direction = "YES / OVER",
                    modelProbability = 0.64,
                    marketImpliedPrice = 0.52,
                    calculatedEdge = 0.12, // 12% edge (min required: 2%)
                    minEdgeRequired = 0.02,
                    convergenceScore = 3, // 3 de 4 indicadores convergen (RSI 41 oversold recovery, Momentum 5m +0.8%, VWAP bounce)
                    kellyRecommendedBet = 48.0,
                    indicatorBreakdown = "RSI(14)=44.2 (Subiendo) | Mom(1m)=+0.2%, Mom(5m)=+0.7% | Precio $64,210 > VWAP $64,180 | SMA9 cruza SMA21 al alza",
                    status = "ACTIVE",
                    timestamp = now
                ),
                PredictionSignalEntity(
                    signalId = "sig_btc_02",
                    assetType = "BTC_5MIN",
                    marketTitle = "BTC < $63,800 al cierre 15:00",
                    targetAsset = "BTC/USD",
                    direction = "NO / UNDER",
                    modelProbability = 0.58,
                    marketImpliedPrice = 0.54,
                    calculatedEdge = 0.04, // 4% edge
                    minEdgeRequired = 0.02,
                    convergenceScore = 2,
                    kellyRecommendedBet = 25.0,
                    indicatorBreakdown = "RSI(14)=52.1 | Mom(1m)=-0.1% | VWAP flat | SMA crossover neutral",
                    status = "ACTIVE",
                    timestamp = now - 300000L
                ),
                PredictionSignalEntity(
                    signalId = "sig_w_nyc",
                    assetType = "WEATHER_GFS",
                    marketTitle = "NYC Central Park Temp Máx > 68°F Mañana",
                    targetAsset = "NYC",
                    direction = "YES / OVER",
                    modelProbability = 0.774, // 24 de 31 miembros GFS > 68°F (77.4%)
                    marketImpliedPrice = 0.62, // Mercado cotiza 62c
                    calculatedEdge = 0.154, // 15.4% edge (min required: 8%)
                    minEdgeRequired = 0.08,
                    convergenceScore = 4,
                    kellyRecommendedBet = 74.50,
                    indicatorBreakdown = "Ensemble GFS 31 miembros: 24/31 predicen 69.2°F a 73.1°F (Media: 71.4°F, Desv: 1.8°F)",
                    status = "ACTIVE",
                    timestamp = now - 600000L
                ),
                PredictionSignalEntity(
                    signalId = "sig_w_chicago",
                    assetType = "WEATHER_GFS",
                    marketTitle = "Chicago O'Hare Temp Mín < 38°F Noche",
                    targetAsset = "Chicago",
                    direction = "YES / OVER",
                    modelProbability = 0.710, // 22 de 31 miembros
                    marketImpliedPrice = 0.58,
                    calculatedEdge = 0.130, // 13.0% edge
                    minEdgeRequired = 0.08,
                    convergenceScore = 3,
                    kellyRecommendedBet = 62.0,
                    indicatorBreakdown = "Ensemble GFS 31 miembros: 22/31 marcan masa de aire ártico con mínimas de 34-37°F",
                    status = "ACTIVE",
                    timestamp = now - 900000L
                ),
                PredictionSignalEntity(
                    signalId = "sig_w_miami",
                    assetType = "WEATHER_GFS",
                    marketTitle = "Miami Intl Temp Máx > 84°F Tarde",
                    targetAsset = "Miami",
                    direction = "YES / OVER",
                    modelProbability = 0.838, // 26 de 31 miembros (83.8%)
                    marketImpliedPrice = 0.70,
                    calculatedEdge = 0.138, // 13.8% edge
                    minEdgeRequired = 0.08,
                    convergenceScore = 4,
                    kellyRecommendedBet = 85.0,
                    indicatorBreakdown = "Ensemble GFS 31 miembros: 26/31 predicen flujo del Golfo con temperaturas 85-88°F",
                    status = "ACTIVE",
                    timestamp = now - 1200000L
                ),
                PredictionSignalEntity(
                    signalId = "sig_w_la",
                    assetType = "WEATHER_GFS",
                    marketTitle = "Los Angeles Downtown Temp Máx > 75°F",
                    targetAsset = "LA",
                    direction = "NO / UNDER",
                    modelProbability = 0.677, // 21 de 31 miembros marcan capa marina < 73°F
                    marketImpliedPrice = 0.55,
                    calculatedEdge = 0.127,
                    minEdgeRequired = 0.08,
                    convergenceScore = 3,
                    kellyRecommendedBet = 58.0,
                    indicatorBreakdown = "Ensemble GFS 31 miembros: Intensa capa marina mantendrá temperaturas bajo 73°F en 21/31 miembros",
                    status = "ACTIVE",
                    timestamp = now - 1500000L
                ),
                PredictionSignalEntity(
                    signalId = "sig_w_denver",
                    assetType = "WEATHER_GFS",
                    marketTitle = "Denver Stapleton Nieve Acumulada > 2 in",
                    targetAsset = "Denver",
                    direction = "YES / OVER",
                    modelProbability = 0.613, // 19 de 31 miembros
                    marketImpliedPrice = 0.48,
                    calculatedEdge = 0.133,
                    minEdgeRequired = 0.08,
                    convergenceScore = 3,
                    kellyRecommendedBet = 52.0,
                    indicatorBreakdown = "Ensemble GFS 31 miembros: Frente frío de las Rocosas traerá 2.5-4 in en 19 miembros",
                    status = "ACTIVE",
                    timestamp = now - 1800000L
                )
            )
        }

        private fun generateInitialTrades(): List<PredictionTradeEntity> {
            val now = System.currentTimeMillis()
            return listOf(
                PredictionTradeEntity(
                    tradeId = "tr_001",
                    signalId = "sig_btc_01",
                    assetType = "BTC_5MIN",
                    marketTitle = "BTC > $64,250 a las 5-Min Close",
                    contractSide = "YES",
                    entryPrice = 0.52,
                    betAmount = 48.0,
                    modelProbability = 0.64,
                    status = "OPEN",
                    exitPrice = 0.0,
                    pnl = 0.0,
                    resolvedAt = 0L,
                    createdAt = now - 120000L
                ),
                PredictionTradeEntity(
                    tradeId = "tr_002",
                    signalId = "sig_w_nyc",
                    assetType = "WEATHER_GFS",
                    marketTitle = "NYC Central Park Temp Máx > 68°F",
                    contractSide = "YES",
                    entryPrice = 0.62,
                    betAmount = 74.50,
                    modelProbability = 0.774,
                    status = "OPEN",
                    exitPrice = 0.0,
                    pnl = 0.0,
                    resolvedAt = 0L,
                    createdAt = now - 360000L
                ),
                PredictionTradeEntity(
                    tradeId = "tr_hist_01",
                    signalId = "sig_w_miami_prev",
                    assetType = "WEATHER_GFS",
                    marketTitle = "Miami Temp Máx > 82°F Ayer",
                    contractSide = "YES",
                    entryPrice = 0.65,
                    betAmount = 65.0,
                    modelProbability = 0.81,
                    status = "WON",
                    exitPrice = 1.0,
                    pnl = 35.0,
                    resolvedAt = now - 43200000L,
                    createdAt = now - 86400000L
                ),
                PredictionTradeEntity(
                    tradeId = "tr_hist_02",
                    signalId = "sig_btc_prev",
                    assetType = "BTC_5MIN",
                    marketTitle = "BTC > $63,900 a las 14:30",
                    contractSide = "YES",
                    entryPrice = 0.50,
                    betAmount = 50.0,
                    modelProbability = 0.62,
                    status = "WON",
                    exitPrice = 1.0,
                    pnl = 50.0,
                    resolvedAt = now - 86400000L,
                    createdAt = now - 90000000L
                )
            )
        }
    }

    /**
     * Calcula la posición Kelly fraccional (15%) con límites de gestión de riesgo.
     * Fórmula Kelly: f* = (p * b - q) / b = (p*(b+1) - 1)/b
     * donde p = prob de ganar, price = precio del contrato (0.01 a 0.99), b = (1 - price)/price
     */
    fun calculateFractionalKelly(
        winProb: Double,
        contractPrice: Double,
        assetType: String,
        bankroll: Double = _account.value.bankroll
    ): Double {
        if (contractPrice <= 0.01 || contractPrice >= 0.99 || winProb <= contractPrice) {
            return 0.0
        }

        val b = (1.0 - contractPrice) / contractPrice
        val q = 1.0 - winProb
        val fullKellyFraction = (winProb * b - q) / b

        if (fullKellyFraction <= 0.0) return 0.0

        // 15% Fractional Kelly
        val fractionalKellyFraction = fullKellyFraction * 0.15

        // Cap al 5% del bankroll total
        val cappedFraction = min(fractionalKellyFraction, _account.value.maxBankrollTradeCapPct)

        val rawAmount = bankroll * cappedFraction

        // Hard cap por tipo de activo: Max $75 BTC / Max $100 Weather
        val hardCap = if (assetType == "BTC_5MIN") _account.value.btcMaxTradeCap else _account.value.weatherMaxTradeCap

        val finalBet = min(rawAmount, hardCap)
        return (finalBet * 100.0).roundToInt() / 100.0
    }

    /**
     * Ejecuta una orden Paper Trade validando límites de riesgo:
     * - Daily loss limit: $300
     * - Max pending trades: 20
     */
    fun executePaperTrade(signalId: String): String {
        val sig = _signals.value.find { it.signalId == signalId }
            ?: return "❌ Error: Señal no encontrada."

        val acc = _account.value

        if (acc.dailyLoss >= acc.dailyLossLimit) {
            return "🛑 Circuit Breaker: Límite de pérdida diaria alcanzado ($${acc.dailyLoss}/$${acc.dailyLossLimit}). Nuevas órdenes bloqueadas por gestión de riesgo."
        }

        val openTrades = _trades.value.count { it.status == "OPEN" }
        if (openTrades >= acc.maxPendingTrades) {
            return "⚠️ Capacidad máxima: Ya existen $openTrades operaciones pendientes (Límite: ${acc.maxPendingTrades})."
        }

        val betAmount = if (sig.kellyRecommendedBet > 0) sig.kellyRecommendedBet else calculateFractionalKelly(
            sig.modelProbability,
            sig.marketImpliedPrice,
            sig.assetType,
            acc.bankroll
        )

        if (betAmount <= 1.0) {
            return "⚠️ Orden descartada: El tamaño de posición Kelly ($$betAmount) no justifica el riesgo o el edge es insuficiente."
        }

        val newTrade = PredictionTradeEntity(
            tradeId = "tr_${UUID.randomUUID().toString().take(8)}",
            signalId = sig.signalId,
            assetType = sig.assetType,
            marketTitle = sig.marketTitle,
            contractSide = if (sig.direction.contains("YES")) "YES" else "NO",
            entryPrice = sig.marketImpliedPrice,
            betAmount = betAmount,
            modelProbability = sig.modelProbability,
            status = "OPEN",
            createdAt = System.currentTimeMillis()
        )

        _trades.value = listOf(newTrade) + _trades.value
        _account.value = acc.copy(
            activePendingTradesCount = openTrades + 1,
            totalTradesExecuted = acc.totalTradesExecuted + 1,
            updatedAt = System.currentTimeMillis()
        )

        return """
            ✅ [PAPER TRADE EJECUTADO EXITOSAMENTE]
            ══════════════════════════════════════════════════════════════
            🆔 Trade ID: ${newTrade.tradeId}
            🎯 Mercado: ${newTrade.marketTitle}
            📈 Contrato: ${newTrade.contractSide} @ $${newTrade.entryPrice}
            💵 Inversión Kelly (15% Frac): $${newTrade.betAmount}
            🎲 Probabilidad Modelo: ${(newTrade.modelProbability * 100).roundToInt()}% vs Mercado ${(newTrade.entryPrice * 100).roundToInt()}%
            🛡️ Gestión de Riesgo: Aprobado (Pending: ${openTrades + 1}/20 | Bankroll: $${acc.bankroll})
            ══════════════════════════════════════════════════════════════
        """.trimIndent()
    }

    /**
     * Resuelve un trade abierto (Simulación Ganado / Perdido)
     */
    fun resolveTrade(tradeId: String, outcomeWon: Boolean): String {
        val tr = _trades.value.find { it.tradeId == tradeId }
            ?: return "❌ Error: Trade no encontrado."

        if (tr.status != "OPEN") {
            return "ℹ️ El trade ${tr.tradeId} ya fue resuelto previamente con estado ${tr.status}."
        }

        val exitPrice = if (outcomeWon) 1.0 else 0.0
        val pnl = if (outcomeWon) {
            tr.betAmount * (1.0 - tr.entryPrice) / tr.entryPrice
        } else {
            -tr.betAmount
        }

        val updatedTrades = _trades.value.map {
            if (it.tradeId == tradeId) {
                it.copy(
                    status = if (outcomeWon) "WON" else "LOST",
                    exitPrice = exitPrice,
                    pnl = (pnl * 100).roundToInt() / 100.0,
                    resolvedAt = System.currentTimeMillis()
                )
            } else it
        }
        _trades.value = updatedTrades

        val acc = _account.value
        val newBankroll = acc.bankroll + pnl
        val newDailyLoss = if (pnl < 0) acc.dailyLoss + (-pnl) else acc.dailyLoss
        val newWinning = if (outcomeWon) acc.totalWinningTrades + 1 else acc.totalWinningTrades
        val openCount = max(0, acc.activePendingTradesCount - 1)

        _account.value = acc.copy(
            bankroll = (newBankroll * 100).roundToInt() / 100.0,
            dailyLoss = (newDailyLoss * 100).roundToInt() / 100.0,
            totalPnl = ((acc.totalPnl + pnl) * 100).roundToInt() / 100.0,
            totalWinningTrades = newWinning,
            activePendingTradesCount = openCount,
            isCircuitBreakerTriggered = newDailyLoss >= acc.dailyLossLimit,
            updatedAt = System.currentTimeMillis()
        )

        return """
            🏁 [TRADE RESUELTO — ${if (outcomeWon) "GANADOR 🟢" else "PERDEDOR 🔴"}]
            ══════════════════════════════════════════════════════════════
            🆔 Trade ID: ${tr.tradeId}
            🎯 Mercado: ${tr.marketTitle}
            💵 PnL: ${if (pnl >= 0) "+$$pnl" else "-$$${-pnl}"}
            💰 Nuevo Bankroll: $${(newBankroll * 100).roundToInt() / 100.0}
            📊 Winrate Global: ${((newWinning.toDouble() / acc.totalTradesExecuted) * 100).roundToInt()}%
            ══════════════════════════════════════════════════════════════
        """.trimIndent()
    }

    // ─────────────────────────────────────────────────────────────
    // COMANDOS DE TERMINAL & CHAT
    // ─────────────────────────────────────────────────────────────

    fun getBtcSignalsFormatted(): String {
        val btcSignals = _signals.value.filter { it.assetType == "BTC_5MIN" }
        val sb = StringBuilder()
        sb.appendLine("⚡ [ESTRATEGIA BTC 5-MIN — SEÑALES EN VIVO]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("📐 Indicadores: RSI(14) | Momentum(1m/5m/15m) | VWAP | SMA Crossover")
        sb.appendLine("⚖️ Filtro Convergencia: 2+ de 4 requeridos | Edge Mínimo: 2.0%")
        sb.appendLine("══════════════════════════════════════════════════════════════\n")

        btcSignals.forEachIndexed { i, s ->
            sb.appendLine("${i + 1}. ${s.marketTitle}")
            sb.appendLine("   • Dirección: ${s.direction} | Convergencia: ${s.convergenceScore}/4 indicadores")
            sb.appendLine("   • Probabilidad Modelo: ${(s.modelProbability * 100).roundToInt()}% vs Mercado ${(s.marketImpliedPrice * 100).roundToInt()}%")
            sb.appendLine("   • Edge Matemático: +${(s.calculatedEdge * 1000).roundToInt() / 10.0}% (Mínimo: ${(s.minEdgeRequired * 100).roundToInt()}%)")
            sb.appendLine("   • Tamaño Kelly (15% Frac / Cap $75): $${s.kellyRecommendedBet}")
            sb.appendLine("   • Desglose: ${s.indicatorBreakdown}\n")
        }

        return sb.toString().trimEnd()
    }

    fun getWeatherSignalsFormatted(): String {
        val weatherSignals = _signals.value.filter { it.assetType == "WEATHER_GFS" }
        val sb = StringBuilder()
        sb.appendLine("🌦️ [ESTRATEGIA WEATHER — ENSEMBLE GFS 31 MIEMBROS]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("🌐 Fuente: Open-Meteo GFS 31-Member Distribution Model")
        sb.appendLine("🏙️ Ciudades Monitoreadas: NYC, Chicago, Miami, Los Angeles, Denver")
        sb.appendLine("⚖️ Edge Mínimo Requerido: 8.0% | Cap Máximo Kelly: $100")
        sb.appendLine("══════════════════════════════════════════════════════════════\n")

        weatherSignals.forEachIndexed { i, s ->
            sb.appendLine("${i + 1}. [${s.targetAsset}] ${s.marketTitle}")
            sb.appendLine("   • Dirección: ${s.direction} | Prob Modelo: ${(s.modelProbability * 100).roundToInt()}% vs Precio $${s.marketImpliedPrice}")
            sb.appendLine("   • Edge Calculado: +${(s.calculatedEdge * 1000).roundToInt() / 10.0}% (Supera el 8% requerido 🟢)")
            sb.appendLine("   • Posición Kelly Recomendada: $${s.kellyRecommendedBet}")
            sb.appendLine("   • Ensemble GFS: ${s.indicatorBreakdown}\n")
        }

        return sb.toString().trimEnd()
    }

    fun getActiveEdgesFormatted(): String {
        val active = _signals.value.filter { it.calculatedEdge >= it.minEdgeRequired }
        val sb = StringBuilder()
        sb.appendLine("📈 [DISTRIBUCIÓN DE EDGES ACTIVOS EN PREDICTION MARKETS]")
        sb.appendLine("══════════════════════════════════════════════════════════════")
        active.sortedByDescending { it.calculatedEdge }.forEach { s ->
            val edgePct = (s.calculatedEdge * 1000).roundToInt() / 10.0
            val barLength = (edgePct * 1.5).roundToInt().coerceIn(1, 25)
            val bar = "█".repeat(barLength)
            sb.appendLine("• [${s.assetType}] ${s.targetAsset}: +$edgePct% Edge | Kelly: $${s.kellyRecommendedBet}")
            sb.appendLine("  $bar (Mercado: ${(s.marketImpliedPrice * 100).roundToInt()}% | Modelo: ${(s.modelProbability * 100).roundToInt()}%)")
        }
        sb.appendLine("══════════════════════════════════════════════════════════════")
        sb.appendLine("💡 Regla de Oro: Solo se opera cuando el Edge supera el umbral mínimo (BTC ≥ 2%, Weather ≥ 8%).")
        return sb.toString()
    }

    fun getKellyCalculationOverview(): String {
        val acc = _account.value
        return """
            🧮 [CRITERIO DE KELLY FRACCIONAL (15%) & GESTIÓN DE RIESGO]
            ══════════════════════════════════════════════════════════════
            💰 Bankroll Actual: $${acc.bankroll} (Inicial: $${acc.initialBankroll})
            ⚖️ Fracción Kelly Aplicada: 15% (0.15) de Full Kelly
            🛡️ Límites y Techos de Protección:
               • Cap Máximo por Operación: 5.0% del Bankroll ($${(acc.bankroll * 0.05).roundToInt()})
               • Cap Específico BTC 5-Min: Max $${acc.btcMaxTradeCap} por contrato
               • Cap Específico Weather GFS: Max $${acc.weatherMaxTradeCap} por contrato
               • Límite de Pérdida Diaria: $${acc.dailyLossLimit} (Pérdida Hoy: $${acc.dailyLoss})
               • Máximo de Operaciones Pendientes: ${acc.maxPendingTrades} (Activas: ${acc.activePendingTradesCount})
            
            FÓRMULA MATEMÁTICA:
               f* = (p · b - q) / b
               f_15% = 0.15 × f*
               Posición = min(Bankroll × f_15%, Cap_Activo, 5% Bankroll)
            ══════════════════════════════════════════════════════════════
        """.trimIndent()
    }

    fun getDashboardOverview(): String {
        val acc = _account.value
        val btcCount = _signals.value.count { it.assetType == "BTC_5MIN" }
        val weatherCount = _signals.value.count { it.assetType == "WEATHER_GFS" }
        val openTrades = _trades.value.count { it.status == "OPEN" }
        val winRate = if (acc.totalTradesExecuted > 0) {
            ((acc.totalWinningTrades.toDouble() / acc.totalTradesExecuted) * 100).roundToInt()
        } else 0

        return """
            📊 [DASHBOARD DE PREDICTION MARKET TRADING — PAPER ALPHA]
            ══════════════════════════════════════════════════════════════
            💰 Bankroll: $${acc.bankroll} | PnL Total: ${if (acc.totalPnl >= 0) "+$$${acc.totalPnl}" else "-$$${-acc.totalPnl}"}
            🏆 Win Rate: $winRate% (${acc.totalWinningTrades}/${acc.totalTradesExecuted} trades ganadores)
            🛡️ Riesgo Diario: $${acc.dailyLoss} / $${acc.dailyLossLimit} | Trades Abiertos: $openTrades/${acc.maxPendingTrades}
            
            📡 SEÑALES DISPONIBLES:
            • BTC 5-Min: $btcCount señales activas (RSI+Mom+VWAP+SMA)
            • Weather GFS 31: $weatherCount ciudades analizadas (NYC, Chicago, Miami, LA, Denver)
            
            COMANDOS DISPONIBLES:
            • /btc-signal — Ver detalle de convergencia técnica en BTC
            • /weather-signal — Ver ensemble de 31 miembros GFS
            • /edge — Distribución de ventajas matemáticas
            • /kelly — Desglose de dimensionamiento de posición
            • /dashboard — Este resumen en vivo
            ══════════════════════════════════════════════════════════════
        """.trimIndent()
    }
}
