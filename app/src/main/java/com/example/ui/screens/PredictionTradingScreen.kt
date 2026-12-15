package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PredictionSignalEntity
import com.example.data.local.PredictionTradeEntity
import com.example.ui.ImperialChatViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictionTradingScreen(
    viewModel: ImperialChatViewModel,
    onBack: () -> Unit
) {
    val account by viewModel.predictionAccount.collectAsState()
    val signals by viewModel.predictionSignals.collectAsState()
    val trades by viewModel.predictionTrades.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }
    var activeMessageText by remember { mutableStateOf("") }

    val tabs = listOf(
        "⚡ BTC 5-Min",
        "🌦️ Weather GFS 31",
        "🧮 Kelly & Riesgo",
        "📊 Equity & Trades"
    )

    // Paleta Estricta SIN MORADO
    val primaryColor = Color(0xFF10B981) // Verde Esmeralda
    val accentColor = Color(0xFFD4AF37) // Dorado Imperial
    val secondaryColor = Color(0xFF3B82F6) // Azul Zafiro
    val cyanColor = Color(0xFF06B6D4) // Cyber Cyan
    val backgroundDark = Color(0xFF04140D)
    val cardBackground = Color(0xFF0A2518).copy(alpha = 0.90f)

    val winRate = if (account.totalTradesExecuted > 0) {
        ((account.totalWinningTrades.toDouble() / account.totalTradesExecuted) * 100).roundToInt()
    } else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "PREDICTION TRADING",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = accentColor
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = primaryColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, primaryColor)
                            ) {
                                Text(
                                    "SIMULATION / PAPER",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }
                        Text(
                            "BTC 5-Min Convergence • 31 GFS Weather Ensemble • 15% Kelly",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        activeMessageText = viewModel.getTradingDashboardText()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Dashboard", tint = primaryColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundDark)
            )
        },
        containerColor = backgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header: Resumen de Cuenta & Métricas de Riesgo
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BANKROLL TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            Text(
                                "$${account.bankroll}",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = primaryColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("PnL ACUMULADO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            Text(
                                "${if (account.totalPnl >= 0) "+$" else "-$"}${account.totalPnl}",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = if (account.totalPnl >= 0) accentColor else Color(0xFFEF4444)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = Color(0xFF1E293B))
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Win Rate", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("$winRate% (${account.totalWinningTrades}/${account.totalTradesExecuted})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        }
                        Column {
                            Text("Pérdida Diaria", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("$${account.dailyLoss} / $${account.dailyLossLimit}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (account.dailyLoss > 200) Color(0xFFEF4444) else primaryColor)
                        }
                        Column {
                            Text("Trades Activos", fontSize = 10.sp, color = Color(0xFF94A3B8))
                            Text("${account.activePendingTradesCount} / ${account.maxPendingTrades}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = secondaryColor)
                        }
                    }
                }
            }

            // Barra de Botones Rápidos
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Button(
                        onClick = { activeMessageText = viewModel.getBtcSignalsText() },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("/btc-signal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                item {
                    Button(
                        onClick = { activeMessageText = viewModel.getWeatherSignalsText() },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("/weather-signal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
                item {
                    Button(
                        onClick = { activeMessageText = viewModel.getActiveEdgesText() },
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("/edge", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                item {
                    Button(
                        onClick = { activeMessageText = viewModel.getKellyOverviewText() },
                        colors = ButtonDefaults.buttonColors(containerColor = cyanColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("/kelly", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            // Selector de Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = backgroundDark,
                contentColor = primaryColor,
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) primaryColor else Color(0xFF64748B)
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Output interactivo
            if (activeMessageText.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF02130A),
                    border = BorderStroke(1.dp, primaryColor)
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "CONSOLA DE TRADING:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { activeMessageText = "" }, modifier = Modifier.size(18.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.Gray)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            activeMessageText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }

            // Contenido por Pestaña
            when (selectedTab) {
                0 -> BtcStrategyTab(signals.filter { it.assetType == "BTC_5MIN" }, primaryColor, accentColor, cardBackground) { sigId ->
                    activeMessageText = viewModel.executePredictionPaperTrade(sigId)
                }
                1 -> WeatherStrategyTab(signals.filter { it.assetType == "WEATHER_GFS" }, primaryColor, accentColor, secondaryColor, cardBackground) { sigId ->
                    activeMessageText = viewModel.executePredictionPaperTrade(sigId)
                }
                2 -> KellyRiskTab(account, viewModel, primaryColor, accentColor, cardBackground)
                3 -> EquityAndTradesTab(trades, viewModel, primaryColor, accentColor, cardBackground) { result ->
                    activeMessageText = result
                }
            }
        }
    }
}

@Composable
private fun BtcStrategyTab(
    signals: List<PredictionSignalEntity>,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color,
    onTrade: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CurrencyBitcoin, contentDescription = null, tint = accentColor)
                        Spacer(Modifier.width(8.dp))
                        Text("Estrategia BTC 5-Minutos", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "• 4 Indicadores: RSI(14), Momentum(1m/5m/15m), VWAP, SMA Crossover\n• Filtro de Convergencia: 2+ de 4 indicadores coincidentes\n• Edge Mínimo: 2.0% | Cap Hard: $75 por trade",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }

        items(signals) { sig ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, if (sig.calculatedEdge >= sig.minEdgeRequired) primaryColor.copy(alpha = 0.7f) else Color(0xFF334155))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(sig.marketTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = primaryColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, primaryColor)
                        ) {
                            Text(
                                sig.direction,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Prob Modelo: ${(sig.modelProbability * 100).roundToInt()}%", fontSize = 11.sp, color = Color.White)
                        Text("Precio Mercado: $${sig.marketImpliedPrice}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        Text(
                            "Edge: +${(sig.calculatedEdge * 1000).roundToInt() / 10.0}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Convergencia: ${sig.convergenceScore}/4 indicadores",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                    Text(sig.indicatorBreakdown, fontSize = 10.sp, color = Color(0xFF64748B))

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kelly: $${sig.kellyRecommendedBet}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accentColor)
                        Button(
                            onClick = { onTrade(sig.signalId) },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Ejecutar Paper Trade", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStrategyTab(
    signals: List<PredictionSignalEntity>,
    primaryColor: Color,
    accentColor: Color,
    secondaryColor: Color,
    cardBackground: Color,
    onTrade: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, secondaryColor.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WbSunny, contentDescription = null, tint = accentColor)
                        Spacer(Modifier.width(8.dp))
                        Text("Estrategia Weather (31 GFS Ensemble)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "• Fuente: Open-Meteo GFS 31 miembros de distribución\n• 5 Ciudades: NYC, Chicago, Miami, LA, Denver\n• Edge Mínimo: 8.0% | Cap Hard: $100 por contrato",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }

        items(signals) { sig ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, if (sig.calculatedEdge >= sig.minEdgeRequired) primaryColor.copy(alpha = 0.7f) else Color(0xFF334155))
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = secondaryColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                sig.targetAsset,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = secondaryColor
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(sig.marketTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, modifier = Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Prob GFS: ${(sig.modelProbability * 100).roundToInt()}%", fontSize = 11.sp, color = Color.White)
                        Text("Precio: $${sig.marketImpliedPrice}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                        Text(
                            "Edge: +${(sig.calculatedEdge * 1000).roundToInt() / 10.0}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = primaryColor
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(sig.indicatorBreakdown, fontSize = 10.sp, color = Color(0xFF94A3B8))

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kelly: $${sig.kellyRecommendedBet}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accentColor)
                        Button(
                            onClick = { onTrade(sig.signalId) },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Cloud, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Operar Weather", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KellyRiskTab(
    account: com.example.data.local.PredictionTradingAccountEntity,
    viewModel: ImperialChatViewModel,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color
) {
    var winProbInput by remember { mutableStateOf("0.70") }
    var priceInput by remember { mutableStateOf("0.55") }
    var assetTypeChoice by remember { mutableStateOf("BTC_5MIN") }

    val calculatedBet = remember(winProbInput, priceInput, assetTypeChoice, account.bankroll) {
        val p = winProbInput.toDoubleOrNull() ?: 0.70
        val pr = priceInput.toDoubleOrNull() ?: 0.55
        viewModel.calculateFractionalKelly(p, pr, assetTypeChoice)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, primaryColor)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Calculadora Kelly Fraccional (15%):", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = primaryColor)
                    Spacer(Modifier.height(8.dp))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = winProbInput,
                            onValueChange = { winProbInput = it },
                            label = { Text("Prob Ganar (0.01 - 0.99)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it },
                            label = { Text("Precio Contrato ($)") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = assetTypeChoice == "BTC_5MIN",
                            onClick = { assetTypeChoice = "BTC_5MIN" },
                            label = { Text("BTC 5-Min (Cap $75)") }
                        )
                        FilterChip(
                            selected = assetTypeChoice == "WEATHER_GFS",
                            onClick = { assetTypeChoice = "WEATHER_GFS" },
                            label = { Text("Weather (Cap $100)") }
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF02130A),
                        border = BorderStroke(1.dp, accentColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("TAMAÑO RECOMENDADO:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))
                            Text("$$calculatedBet", fontWeight = FontWeight.Black, fontSize = 22.sp, color = accentColor)
                            Text("Aplica: 15% Kelly • Máx 5% Bankroll ($${(account.bankroll * 0.05).roundToInt()})", fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = cardBackground
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Reglas de Gestión de Riesgo Inviolables:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("1. Límite de Pérdida Diaria: $300 (Circuit Breaker automático que bloquea nuevas entradas).", fontSize = 11.sp, color = Color(0xFFE2E8F0))
                    Text("2. Máximo 20 trades pendientes simultáneos.", fontSize = 11.sp, color = Color(0xFFE2E8F0))
                    Text("3. Cap del 5% del bankroll total por operación individual.", fontSize = 11.sp, color = Color(0xFFE2E8F0))
                    Text("4. Caps específicos: Max $75 para BTC 5-Min, Max $100 para Weather GFS.", fontSize = 11.sp, color = Color(0xFFE2E8F0))
                }
            }
        }
    }
}

@Composable
private fun EquityAndTradesTab(
    trades: List<PredictionTradeEntity>,
    viewModel: ImperialChatViewModel,
    primaryColor: Color,
    accentColor: Color,
    cardBackground: Color,
    onMessage: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Operaciones Abiertas & Historial:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
        }

        if (trades.isEmpty()) {
            item {
                Text("No hay trades en el historial.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(trades) { tr ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = cardBackground,
                    border = BorderStroke(1.dp, if (tr.status == "OPEN") primaryColor else Color(0xFF334155))
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tr.marketTitle, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (tr.status) {
                                    "OPEN" -> primaryColor.copy(alpha = 0.2f)
                                    "WON" -> primaryColor
                                    else -> Color(0xFFEF4444)
                                }
                            ) {
                                Text(
                                    tr.status,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tr.status == "OPEN") primaryColor else Color.Black
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Entrada: ${tr.contractSide} @ $${tr.entryPrice}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text("Inversión: $${tr.betAmount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("PnL: ${if (tr.pnl >= 0) "+$" else "-$"}${tr.pnl}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (tr.pnl >= 0) accentColor else Color(0xFFEF4444))
                        }

                        if (tr.status == "OPEN") {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                OutlinedButton(
                                    onClick = {
                                        val res = viewModel.resolvePredictionTrade(tr.tradeId, true)
                                        onMessage(res)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Liquidar Ganado 🟢", fontSize = 10.sp, color = primaryColor)
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        val res = viewModel.resolvePredictionTrade(tr.tradeId, false)
                                        onMessage(res)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Liquidar Perdido 🔴", fontSize = 10.sp, color = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
