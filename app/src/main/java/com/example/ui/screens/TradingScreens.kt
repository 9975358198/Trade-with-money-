package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BrandConstants
import com.example.data.MarketDataProvider
import com.example.data.model.ChartTimeframe
import com.example.data.model.PaperPosition
import com.example.data.model.PaperTrade
import com.example.data.model.StockQuote
import com.example.data.model.UserProfile
import com.example.data.model.WatchlistItem
import com.example.ui.components.BadgeTone
import com.example.ui.components.ChartMode
import com.example.ui.components.DisclaimerStrip
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoldCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTopBar
import com.example.ui.components.InteractiveMarketChart
import com.example.ui.components.KeyValueRow
import com.example.ui.components.PriceChangePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.BearCrimsonContainer
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InfoSteel
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NumericBodyStyle
import com.example.ui.theme.NumericHeroStyle
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SilverMuted
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TradingTerminalScreen(
    selectedSymbol: String,
    timeframe: ChartTimeframe,
    profile: UserProfile?,
    positions: List<PaperPosition>,
    watchlist: List<WatchlistItem>,
    onSelectSymbol: (String) -> Unit,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onToggleWatchlist: (StockQuote) -> Unit,
    onSubmitOrder: (StockQuote, String, String, Double, Double) -> Unit,
    onOpenFullChart: () -> Unit,
    onOpenPaperDesk: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val stock = remember(selectedSymbol) { MarketDataProvider.findStock(selectedSymbol) }
    val candles = remember(stock.symbol, timeframe) {
        MarketDataProvider.generateCandles(stock.symbol, stock.price, timeframe)
    }
    val indicators = remember(candles) { MarketDataProvider.calculateIndicators(candles) }
    val heldPosition = positions.firstOrNull { it.symbol.equals(stock.symbol, ignoreCase = true) }
    val isSaved = watchlist.any { it.symbol.equals(stock.symbol, ignoreCase = true) }
    val paperCash = profile?.paperCashUsd ?: BrandConstants.INITIAL_PAPER_CASH_USD

    var chartMode by remember { mutableStateOf(ChartMode.CANDLESTICK) }
    var showMa by remember { mutableStateOf(true) }
    var showVol by remember { mutableStateOf(true) }
    var showRsi by remember { mutableStateOf(true) }
    var showMacd by remember { mutableStateOf(false) }

    var side by remember { mutableStateOf("BUY") }
    var orderType by remember { mutableStateOf("MARKET") }
    var qtyText by remember { mutableStateOf("5") }
    var limitPriceText by remember(stock.symbol) { mutableStateOf(String.format(Locale.US, "%.2f", stock.price)) }
    var confirmDialogOpen by remember { mutableStateOf(false) }

    val parsedQty = qtyText.toDoubleOrNull() ?: 0.0
    val executionPrice = if (orderType == "LIMIT") limitPriceText.toDoubleOrNull() ?: stock.price else stock.price
    val estTotal = parsedQty * executionPrice

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Trading Terminal", style = MaterialTheme.typography.displayMedium.copy(color = IvoryText))
                    Text("Simulated Paper Execution Desk", style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted))
                }
                StatusBadge("PAPER TRADING", BadgeTone.GOLD)
            }
        }

        // Quick ticker selector strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MarketDataProvider.stocks) { item ->
                    FilterChip(
                        selected = item.symbol == stock.symbol,
                        onClick = { onSelectSymbol(item.symbol) },
                        label = { Text(item.symbol) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = GoldBright,
                            labelColor = SilverMuted
                        )
                    )
                }
            }
        }

        // Selected quote header
        item {
            GoldCard(highlighted = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stock.symbol, style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(stock.exchange, BadgeTone.NEUTRAL)
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusBadge("DEMO", BadgeTone.AMBER)
                            }
                            Text(stock.name, style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted))
                        }
                        IconButton(onClick = { onToggleWatchlist(stock) }) {
                            Icon(
                                if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Toggle Watchlist",
                                tint = if (isSaved) GoldBright else SilverMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(BrandConstants.formatUsd(stock.price), style = NumericHeroStyle.copy(color = IvoryText))
                        PriceChangePill(stock.changePercent)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "High ${BrandConstants.formatPrice(stock.dayHigh)} • Low ${BrandConstants.formatPrice(stock.dayLow)} • Vol ${stock.volumeLabel} • Cap ${stock.marketCapLabel}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                    )
                }
            }
        }

        // Chart controls & interactive canvas
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ChartTimeframe.entries) { tf ->
                    FilterChip(
                        selected = timeframe == tf,
                        onClick = { onSelectTimeframe(tf) },
                        label = { Text(tf.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = GoldBright)
                    )
                }
                item {
                    FilterChip(
                        selected = chartMode == ChartMode.CANDLESTICK,
                        onClick = { chartMode = if (chartMode == ChartMode.CANDLESTICK) ChartMode.LINE else ChartMode.CANDLESTICK },
                        label = { Text(if (chartMode == ChartMode.CANDLESTICK) "Candles" else "Line") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = GoldBright)
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = showMa, onClick = { showMa = !showMa }, label = { Text("SMA") })
                }
                item {
                    FilterChip(selected = showVol, onClick = { showVol = !showVol }, label = { Text("Volume") })
                }
                item {
                    FilterChip(selected = showRsi, onClick = { showRsi = !showRsi }, label = { Text("RSI") })
                }
                item {
                    FilterChip(selected = showMacd, onClick = { showMacd = !showMacd }, label = { Text("MACD") })
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            InteractiveMarketChart(
                candles = candles,
                indicators = indicators,
                chartMode = chartMode,
                showMovingAverage = showMa,
                showVolume = showVol,
                showRsi = showRsi,
                showMacd = showMacd
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldOutlinedButton("Full Chart", onOpenFullChart, icon = Icons.Outlined.CandlestickChart, modifier = Modifier.weight(1f))
                GoldOutlinedButton("Trade Log", onOpenHistory, icon = Icons.Outlined.History, modifier = Modifier.weight(1f))
            }
        }

        // Paper Order Entry Card
        item {
            GoldCard(highlighted = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Place Paper Order", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, tint = SilverMuted, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Live Broker Disabled", style = MaterialTheme.typography.labelSmall, color = SilverMuted)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { side = "BUY" },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("order_buy_tab"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (side == "BUY") BullEmerald else BullEmeraldContainer,
                                contentColor = if (side == "BUY") ObsidianBlack else BullEmerald
                            )
                        ) { Text("BUY (Paper)", fontWeight = FontWeight.Bold) }
                        Button(
                            onClick = { side = "SELL" },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("order_sell_tab"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (side == "SELL") BearCrimson else BearCrimsonContainer,
                                contentColor = if (side == "SELL") IvoryText else BearCrimson
                            )
                        ) { Text("SELL (Paper)", fontWeight = FontWeight.Bold) }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = orderType == "MARKET",
                            onClick = { orderType = "MARKET" },
                            label = { Text("Market") }
                        )
                        FilterChip(
                            selected = orderType == "LIMIT",
                            onClick = { orderType = "LIMIT" },
                            label = { Text("Limit") }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Quantity (Shares)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("order_quantity_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        )
                    )
                    if (orderType == "LIMIT") {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = limitPriceText,
                            onValueChange = { limitPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Limit Price (USD)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    KeyValueRow("Virtual Cash Available", BrandConstants.formatUsd(paperCash), GoldBright)
                    KeyValueRow("Shares Currently Held", "${heldPosition?.quantity ?: 0.0} ${stock.symbol}")
                    KeyValueRow("Estimated Order Value", BrandConstants.formatUsd(estTotal))
                    Spacer(modifier = Modifier.height(12.dp))
                    GoldPrimaryButton(
                        text = "Review $side Paper Order",
                        enabled = parsedQty > 0.0 && executionPrice > 0.0,
                        onClick = { confirmDialogOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_paper_order_button"
                    )
                }
            }
        }

        item {
            GoldOutlinedButton("Open Paper Trading Desk (${positions.size} Open)", onOpenPaperDesk, modifier = Modifier.fillMaxWidth())
        }
    }

    if (confirmDialogOpen) {
        AlertDialog(
            onDismissRequest = { confirmDialogOpen = false },
            containerColor = GraphiteCard,
            title = { Text("Confirm PAPER $side Order", color = IvoryText) },
            text = {
                Column {
                    StatusBadge("SIMULATED • NOT REAL MONEY", BadgeTone.GOLD)
                    Spacer(modifier = Modifier.height(10.dp))
                    KeyValueRow("Symbol", "${stock.symbol} (${stock.exchange})")
                    KeyValueRow("Action", "$side $orderType")
                    KeyValueRow("Quantity", "$parsedQty shares")
                    KeyValueRow("Est. Price", BrandConstants.formatUsd(executionPrice))
                    KeyValueRow("Total Value", BrandConstants.formatUsd(estTotal), GoldBright)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDialogOpen = false
                        onSubmitOrder(stock, side, orderType, parsedQty, executionPrice)
                    },
                    modifier = Modifier.testTag("confirm_paper_order_button")
                ) {
                    Text("Execute Paper Order", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDialogOpen = false }) { Text("Cancel", color = SilverMuted) }
            }
        )
    }
}

@Composable
fun CandlestickChartFullScreen(
    symbol: String,
    timeframe: ChartTimeframe,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onBack: () -> Unit
) {
    val stock = remember(symbol) { MarketDataProvider.findStock(symbol) }
    val candles = remember(stock.symbol, timeframe) {
        MarketDataProvider.generateCandles(stock.symbol, stock.price, timeframe)
    }
    val indicators = remember(candles) { MarketDataProvider.calculateIndicators(candles) }
    var chartMode by remember { mutableStateOf(ChartMode.CANDLESTICK) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "${stock.symbol} Technical Chart",
            subtitle = "${stock.name} • DEMO Candlestick Engine",
            onBack = onBack,
            trailing = { StatusBadge("DEMO", BadgeTone.AMBER) }
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(BrandConstants.formatUsd(stock.price), style = NumericHeroStyle.copy(color = IvoryText))
                    PriceChangePill(stock.changePercent)
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ChartTimeframe.entries) { tf ->
                        FilterChip(selected = timeframe == tf, onClick = { onSelectTimeframe(tf) }, label = { Text(tf.label) })
                    }
                    item {
                        FilterChip(selected = chartMode == ChartMode.CANDLESTICK, onClick = { chartMode = ChartMode.CANDLESTICK }, label = { Text("Candlestick") })
                    }
                    item {
                        FilterChip(selected = chartMode == ChartMode.LINE, onClick = { chartMode = ChartMode.LINE }, label = { Text("Line") })
                    }
                }
                InteractiveMarketChart(
                    candles = candles,
                    indicators = indicators,
                    chartMode = chartMode,
                    showMovingAverage = true,
                    showVolume = true,
                    showRsi = true,
                    showMacd = true
                )
            }
            item {
                GoldCard {
                    Column {
                        Text("Key Technical Readings (Demo)", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Spacer(modifier = Modifier.height(6.dp))
                        val latestRsi = indicators.rsi14.filterNotNull().lastOrNull() ?: 50.0
                        val latestSma7 = indicators.smaShort.filterNotNull().lastOrNull() ?: stock.price
                        val latestSma20 = indicators.smaLong.filterNotNull().lastOrNull() ?: stock.price
                        val latestMacd = indicators.macdLine.filterNotNull().lastOrNull() ?: 0.0
                        KeyValueRow("RSI (14)", String.format(Locale.US, "%.2f", latestRsi), AmberWarning)
                        KeyValueRow("SMA (7)", BrandConstants.formatUsd(latestSma7), GoldBright)
                        KeyValueRow("SMA (20)", BrandConstants.formatUsd(latestSma20), InfoSteel)
                        KeyValueRow("MACD (12,26,9)", String.format(Locale.US, "%.3f", latestMacd))
                        KeyValueRow("P/E Ratio (Ref)", stock.peLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun PaperTradingScreen(
    profile: UserProfile?,
    positions: List<PaperPosition>,
    onBack: () -> Unit,
    onClosePosition: (StockQuote, Double) -> Unit,
    onResetCash: () -> Unit,
    onSelectSymbol: (String) -> Unit
) {
    val cash = profile?.paperCashUsd ?: BrandConstants.INITIAL_PAPER_CASH_USD
    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "Paper Trading Desk",
            subtitle = "Virtual Simulator • No Real Money",
            onBack = onBack,
            trailing = { StatusBadge("VIRTUAL", BadgeTone.GOLD) }
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GoldCard(highlighted = true) {
                    Column {
                        Text("VIRTUAL BUYING POWER", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(BrandConstants.formatUsd(cash), style = NumericHeroStyle.copy(color = IvoryText))
                        Spacer(modifier = Modifier.height(10.dp))
                        GoldOutlinedButton(
                            text = "Reset Virtual Cash to $100,000",
                            onClick = onResetCash,
                            icon = Icons.Outlined.Refresh,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item { DisclaimerStrip("Simulated trades and profits are strictly for practice and do not represent real transactions.") }
            item { SectionHeader("Open Paper Positions (${positions.size})") }
            if (positions.isEmpty()) {
                item { EmptyStatePanel("No Open Positions", "Visit the Trading Terminal to place your first virtual Buy order.") }
            } else {
                items(positions, key = { it.symbol }) { pos ->
                    val quote = MarketDataProvider.findStock(pos.symbol)
                    val value = pos.quantity * quote.price
                    val pnl = (quote.price - pos.avgEntryPrice) * pos.quantity
                    GoldCard(onClick = { onSelectSymbol(pos.symbol) }) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("${pos.symbol} • ${pos.exchange}", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                    Text(pos.name, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                                }
                                Text(BrandConstants.formatUsd(value), style = NumericLargeStyle.copy(fontSize = 16.sp, color = IvoryText))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            KeyValueRow("Quantity / Avg Cost", "${pos.quantity} @ ${BrandConstants.formatUsd(pos.avgEntryPrice)}")
                            KeyValueRow("Unrealized P&L (Paper)", "${if (pnl >= 0) "+" else ""}${BrandConstants.formatUsd(pnl)}", if (pnl >= 0) BullEmerald else BearCrimson)
                            Spacer(modifier = Modifier.height(8.dp))
                            GoldOutlinedButton(
                                text = "Close Position (Paper Sell)",
                                onClick = { onClosePosition(quote, pos.quantity) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortfolioScreen(
    profile: UserProfile?,
    positions: List<PaperPosition>,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val cash = profile?.paperCashUsd ?: BrandConstants.INITIAL_PAPER_CASH_USD
    val marketValues = positions.map { pos -> pos to (pos.quantity * MarketDataProvider.findStock(pos.symbol).price) }
    val totalHoldings = marketValues.sumOf { it.second }
    val totalPortfolio = cash + totalHoldings
    val costBasis = positions.sumOf { it.quantity * it.avgEntryPrice }
    val unrealizedPnl = totalHoldings - costBasis
    val palette = listOf(GoldBright, BullEmerald, InfoSteel, AmberWarning, BearCrimson, SilverMuted)

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "Portfolio",
            subtitle = "Paper Allocation & Performance",
            onBack = onBack,
            trailing = { StatusBadge("PAPER", BadgeTone.GOLD) }
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GoldCard(highlighted = true) {
                    Column {
                        Text("TOTAL VIRTUAL EQUITY", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(BrandConstants.formatUsd(totalPortfolio), style = NumericHeroStyle.copy(color = IvoryText))
                        Spacer(modifier = Modifier.height(8.dp))
                        KeyValueRow("Paper Cash", BrandConstants.formatUsd(cash))
                        KeyValueRow("Market Value of Holdings", BrandConstants.formatUsd(totalHoldings))
                        KeyValueRow("Total Cost Basis", BrandConstants.formatUsd(costBasis))
                        KeyValueRow("Unrealized P&L", "${if (unrealizedPnl >= 0) "+" else ""}${BrandConstants.formatUsd(unrealizedPnl)}", if (unrealizedPnl >= 0) BullEmerald else BearCrimson)
                    }
                }
            }
            item {
                GoldCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("Asset Allocation", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Spacer(modifier = Modifier.height(14.dp))
                        Canvas(modifier = Modifier.size(160.dp)) {
                            val total = maxOf(1.0, totalPortfolio)
                            var startAngle = -90f
                            val stroke = Stroke(width = 26f, cap = StrokeCap.Butt)
                            val cashSweep = ((cash / total) * 360.0).toFloat()
                            drawArc(GoldPrimary, startAngle, cashSweep, false, style = stroke)
                            startAngle += cashSweep
                            marketValues.forEachIndexed { idx, (_, value) ->
                                val sweep = ((value / total) * 360.0).toFloat()
                                drawArc(palette[(idx + 1) % palette.size], startAngle, sweep, false, style = stroke)
                                startAngle += sweep
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        KeyValueRow("Cash (USD Virtual)", "${String.format(Locale.US, "%.1f", if (totalPortfolio > 0) cash / totalPortfolio * 100 else 100.0)}%", GoldPrimary)
                        marketValues.forEachIndexed { idx, (pos, value) ->
                            val pct = if (totalPortfolio > 0) value / totalPortfolio * 100 else 0.0
                            KeyValueRow(pos.symbol, "${String.format(Locale.US, "%.1f", pct)}%", palette[(idx + 1) % palette.size])
                        }
                    }
                }
            }
            item {
                GoldPrimaryButton("View Trading History", onOpenHistory, icon = Icons.Outlined.History, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun TradingHistoryScreen(
    trades: List<PaperTrade>,
    onBack: () -> Unit
) {
    var filterSide by remember { mutableStateOf("ALL") }
    val filtered = remember(trades, filterSide) {
        if (filterSide == "ALL") trades else trades.filter { it.side == filterSide }
    }
    val fmt = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.US) }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "Trading History",
            subtitle = "Immutable Paper Executions (${trades.size})",
            onBack = onBack,
            trailing = { StatusBadge("PAPER LOG", BadgeTone.GOLD) }
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL", "BUY", "SELL").forEach { f ->
                        FilterChip(selected = filterSide == f, onClick = { filterSide = f }, label = { Text(f) })
                    }
                }
            }
            if (filtered.isEmpty()) {
                item { EmptyStatePanel("No Paper Trades Yet", "Orders executed inside the Trading Terminal appear here permanently.") }
            } else {
                items(filtered, key = { it.id.ifBlank { "${it.symbol}_${it.createdAt?.seconds}" } }) { trade ->
                    val isBuy = trade.side == "BUY"
                    GoldCard {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(trade.side, if (isBuy) BadgeTone.BULL else BadgeTone.BEAR)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${trade.symbol} (${trade.orderType})", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                }
                                Text(BrandConstants.formatUsd(trade.totalUsd), style = NumericBodyStyle.copy(color = IvoryText))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            KeyValueRow("Quantity × Price", "${trade.quantity} × ${BrandConstants.formatUsd(trade.price)}")
                            KeyValueRow("Executed At", trade.createdAt?.toDate()?.let { fmt.format(it) } ?: "Syncing...")
                        }
                    }
                }
            }
        }
    }
}
