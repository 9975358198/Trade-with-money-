package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BrandConstants
import com.example.data.MarketDataProvider
import com.example.data.model.ChartTimeframe
import com.example.data.model.MarketIndexType
import com.example.data.model.PaperPosition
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
import com.example.ui.components.PriceChangePill
import com.example.ui.components.SectionHeader
import com.example.ui.components.SparklineMiniChart
import com.example.ui.components.StatusBadge
import com.example.ui.components.SudarshanEmblem
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NumericBodyStyle
import com.example.ui.theme.NumericHeroStyle
import com.example.ui.theme.NumericLargeStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SilverMuted

@Composable
fun HomeDashboardScreen(
    profile: UserProfile?,
    positions: List<PaperPosition>,
    watchlist: List<WatchlistItem>,
    onOpenIndex: (MarketIndexType) -> Unit,
    onOpenStock: (StockQuote) -> Unit,
    onOpenTerminal: () -> Unit,
    onOpenMarkets: () -> Unit,
    onOpenWatchlist: () -> Unit,
    onOpenPortfolio: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSupport: () -> Unit,
    onToggleWatchlist: (StockQuote) -> Unit
) {
    val paperCash = profile?.paperCashUsd ?: BrandConstants.INITIAL_PAPER_CASH_USD
    val investedValue = positions.sumOf { pos ->
        val quote = MarketDataProvider.findStock(pos.symbol)
        pos.quantity * quote.price
    }
    val totalPaperEquity = paperCash + investedValue
    val totalReturn = totalPaperEquity - BrandConstants.INITIAL_PAPER_CASH_USD
    val savedSymbols = remember(watchlist) { watchlist.map { it.symbol }.toSet() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SudarshanEmblem(size = 42.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "TRADE WITH SUDARSHAN",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlayfairDisplayFontFamily,
                                color = GoldBright,
                                letterSpacing = 0.8.sp
                            )
                        )
                        Text(
                            "Welcome, ${profile?.displayName?.ifBlank { "Trader" } ?: "Trader"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SilverMuted
                        )
                    }
                }
                StatusBadge("DEMO DATA", BadgeTone.AMBER)
            }
        }

        // Virtual Paper Portfolio Hero Card
        item {
            GoldCard(highlighted = true, contentPadding = PaddingValues(18.dp)) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PAPER PORTFOLIO VALUE", style = MaterialTheme.typography.labelMedium.copy(color = GoldBright, letterSpacing = 1.sp))
                        StatusBadge("VIRTUAL ONLY", BadgeTone.GOLD)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(BrandConstants.formatUsd(totalPaperEquity), style = NumericHeroStyle.copy(color = IvoryText))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Cash: ${BrandConstants.formatUsd(paperCash)}  •  Holdings: ${BrandConstants.formatUsd(investedValue)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                        )
                        Text(
                            text = "${if (totalReturn >= 0) "+" else ""}${BrandConstants.formatUsd(totalReturn)}",
                            style = NumericBodyStyle.copy(color = if (totalReturn >= 0) BullEmerald else BearCrimson, fontSize = 12.sp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        GoldPrimaryButton(
                            text = "Paper Terminal",
                            onClick = onOpenTerminal,
                            icon = Icons.Outlined.CandlestickChart,
                            modifier = Modifier.weight(1f),
                            testTag = "home_terminal_button"
                        )
                        GoldOutlinedButton(
                            text = "Portfolio",
                            onClick = onOpenPortfolio,
                            icon = Icons.Outlined.PieChart,
                            modifier = Modifier.weight(1f),
                            testTag = "home_portfolio_button"
                        )
                    }
                }
            }
        }

        // Quick Action Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile("Markets", Icons.Outlined.ShowChart, onOpenMarkets, Modifier.weight(1f))
                QuickActionTile("Watchlist", Icons.Outlined.Bookmark, onOpenWatchlist, Modifier.weight(1f))
                QuickActionTile("Wallet", Icons.Outlined.AccountBalanceWallet, onOpenWallet, Modifier.weight(1f))
                QuickActionTile("Support", Icons.Outlined.SupportAgent, onOpenSupport, Modifier.weight(1f))
            }
        }

        // Real wallet transparency notice
        item {
            GoldCard(onClick = onOpenWallet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Real Wallet Balance (INR)", style = MaterialTheme.typography.bodySmall, color = SilverMuted)
                        Text("₹${BrandConstants.formatInr(profile?.realBalanceInr ?: 0.0)}", style = NumericLargeStyle.copy(color = IvoryText))
                        Text(
                            "Proposed initial funding: ₹5,000 (not credited)",
                            style = MaterialTheme.typography.bodySmall.copy(color = GoldBright)
                        )
                    }
                    StatusBadge("INTEGRATION PENDING", BadgeTone.AMBER)
                }
            }
        }

        // USA Indices horizontal carousel
        item {
            SectionHeader("USA Market Indices", "View All", onOpenMarkets)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(MarketDataProvider.indices) { idx ->
                    val candles = remember(idx) { MarketDataProvider.generateCandles(idx.ticker, idx.baseLevel, ChartTimeframe.W1) }
                    GoldCard(
                        modifier = Modifier.width(172.dp),
                        onClick = { onOpenIndex(idx) }
                    ) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(idx.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                Text(idx.ticker, style = MaterialTheme.typography.labelSmall, color = SilverMuted)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            SparklineMiniChart(candles = candles, isPositive = idx.changePercent >= 0, modifier = Modifier.fillMaxWidth().height(34.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(BrandConstants.formatPrice(idx.baseLevel), style = NumericBodyStyle.copy(color = IvoryText))
                            Spacer(modifier = Modifier.height(4.dp))
                            PriceChangePill(idx.changePercent)
                        }
                    }
                }
            }
        }

        // Watchlist Preview / Top Movers
        item {
            SectionHeader("Featured US Equities", "Watchlist (${watchlist.size})", onOpenWatchlist)
        }
        items(MarketDataProvider.stocks.take(6)) { stock ->
            StockQuoteRowCard(
                stock = stock,
                isSaved = stock.symbol in savedSymbols,
                onToggleWatchlist = { onToggleWatchlist(stock) },
                onClick = { onOpenStock(stock) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            DisclaimerStrip(
                "Market data is provided as a DEMO reference dataset. Paper trading simulates trades only and never executes real-money orders."
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GoldCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = GoldBright, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = IvoryText, maxLines = 1)
        }
    }
}

@Composable
fun UsaMarketsScreen(
    watchlist: List<WatchlistItem>,
    onOpenIndex: (MarketIndexType) -> Unit,
    onOpenStock: (StockQuote) -> Unit,
    onToggleWatchlist: (StockQuote) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var exchangeFilter by remember { mutableStateOf("ALL") }
    val savedSymbols = remember(watchlist) { watchlist.map { it.symbol }.toSet() }

    val filteredStocks = remember(searchQuery, exchangeFilter) {
        MarketDataProvider.stocks.filter { stock ->
            val matchesExchange = exchangeFilter == "ALL" || stock.exchange == exchangeFilter
            val matchesQuery = searchQuery.isBlank() ||
                stock.symbol.contains(searchQuery, ignoreCase = true) ||
                stock.name.contains(searchQuery, ignoreCase = true) ||
                stock.sector.contains(searchQuery, ignoreCase = true)
            matchesExchange && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("USA Markets", style = MaterialTheme.typography.displayMedium.copy(color = IvoryText))
                    Text("US Benchmarks & Reference Equities", style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted))
                }
                StatusBadge("DEMO DATA", BadgeTone.AMBER)
            }
        }

        // Visual market banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_market_banner),
                    contentDescription = "USA market analysis banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(ObsidianBlack.copy(alpha = 0.85f), Color.Transparent)))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.CenterStart)) {
                        Text("Market Status: Reference Session", style = MaterialTheme.typography.labelMedium.copy(color = GoldBright))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Live provider credentials pending.\nLabeled DEMO for safe analysis.", style = MaterialTheme.typography.bodySmall.copy(color = IvoryText))
                    }
                }
            }
        }

        // 4 Index Cards (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    IndexSummaryCard(MarketIndexType.NASDAQ, { onOpenIndex(MarketIndexType.NASDAQ) }, Modifier.weight(1f))
                    IndexSummaryCard(MarketIndexType.NYSE, { onOpenIndex(MarketIndexType.NYSE) }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    IndexSummaryCard(MarketIndexType.SP500, { onOpenIndex(MarketIndexType.SP500) }, Modifier.weight(1f))
                    IndexSummaryCard(MarketIndexType.DOWJONES, { onOpenIndex(MarketIndexType.DOWJONES) }, Modifier.weight(1f))
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ticker, company or sector...", color = SilverMuted) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = GoldBright) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    focusedContainerColor = GraphiteCard,
                    unfocusedContainerColor = GraphiteCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("market_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL", "NASDAQ", "NYSE").forEach { filter ->
                    FilterChip(
                        selected = exchangeFilter == filter,
                        onClick = { exchangeFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldContainer,
                            selectedLabelColor = GoldBright,
                            labelColor = SilverMuted
                        )
                    )
                }
            }
        }

        if (filteredStocks.isEmpty()) {
            item {
                EmptyStatePanel("No matching stocks", "Try searching AAPL, NVDA, MSFT, or JPM.")
            }
        } else {
            items(filteredStocks) { stock ->
                StockQuoteRowCard(
                    stock = stock,
                    isSaved = stock.symbol in savedSymbols,
                    onToggleWatchlist = { onToggleWatchlist(stock) },
                    onClick = { onOpenStock(stock) }
                )
            }
        }
    }
}

@Composable
private fun IndexSummaryCard(
    index: MarketIndexType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GoldCard(modifier = modifier, onClick = onClick) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(index.displayName, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                Text(index.ticker, style = MaterialTheme.typography.labelSmall, color = GoldBright)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(BrandConstants.formatPrice(index.baseLevel), style = NumericLargeStyle.copy(fontSize = 17.sp, color = IvoryText))
            Spacer(modifier = Modifier.height(6.dp))
            PriceChangePill(index.changePercent)
        }
    }
}

@Composable
fun IndexDetailScreen(
    indexType: MarketIndexType,
    watchlist: List<WatchlistItem>,
    onBack: () -> Unit,
    onOpenStock: (StockQuote) -> Unit,
    onToggleWatchlist: (StockQuote) -> Unit
) {
    var timeframe by remember { mutableStateOf(ChartTimeframe.M1) }
    var chartMode by remember { mutableStateOf(ChartMode.CANDLESTICK) }
    val candles = remember(indexType, timeframe) {
        MarketDataProvider.generateCandles(indexType.ticker, indexType.baseLevel, timeframe)
    }
    val indicators = remember(candles) { MarketDataProvider.calculateIndicators(candles) }
    val constituents = remember(indexType) { MarketDataProvider.stocksForIndex(indexType) }
    val savedSymbols = remember(watchlist) { watchlist.map { it.symbol }.toSet() }

    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = indexType.displayName,
            subtitle = "${indexType.ticker} • ${indexType.exchange}",
            onBack = onBack,
            trailing = { StatusBadge("DEMO", BadgeTone.AMBER) }
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GoldCard(highlighted = true) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(BrandConstants.formatPrice(indexType.baseLevel), style = NumericHeroStyle.copy(color = IvoryText))
                            PriceChangePill(indexType.changePercent)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(indexType.description, style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted))
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ChartTimeframe.entries.forEach { tf ->
                            FilterChip(
                                selected = timeframe == tf,
                                onClick = { timeframe = tf },
                                label = { Text(tf.label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = GoldBright,
                                    labelColor = SilverMuted
                                )
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = chartMode == ChartMode.CANDLESTICK,
                        onClick = { chartMode = ChartMode.CANDLESTICK },
                        label = { Text("Candles") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = GoldBright)
                    )
                    FilterChip(
                        selected = chartMode == ChartMode.LINE,
                        onClick = { chartMode = ChartMode.LINE },
                        label = { Text("Line") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldContainer, selectedLabelColor = GoldBright)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                InteractiveMarketChart(
                    candles = candles,
                    indicators = indicators,
                    chartMode = chartMode,
                    showMovingAverage = true,
                    showVolume = true,
                    showRsi = true,
                    showMacd = false
                )
            }
            item {
                SectionHeader("${indexType.displayName} Components (${constituents.size})")
            }
            items(constituents) { stock ->
                StockQuoteRowCard(
                    stock = stock,
                    isSaved = stock.symbol in savedSymbols,
                    onToggleWatchlist = { onToggleWatchlist(stock) },
                    onClick = { onOpenStock(stock) }
                )
            }
        }
    }
}

@Composable
fun WatchlistScreen(
    watchlist: List<WatchlistItem>,
    onBack: () -> Unit,
    onOpenStock: (StockQuote) -> Unit,
    onToggleWatchlist: (StockQuote) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        GoldTopBar(
            title = "Market Watchlist",
            subtitle = "${watchlist.size} saved symbols (Cloud Synced)",
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (watchlist.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "Your Watchlist Is Empty",
                        subtitle = "Tap the bookmark icon on any US stock to track it across sessions.",
                        icon = Icons.Outlined.BookmarkBorder
                    )
                }
                item { SectionHeader("Suggested Symbols") }
                items(MarketDataProvider.stocks.take(5)) { stock ->
                    StockQuoteRowCard(
                        stock = stock,
                        isSaved = false,
                        onToggleWatchlist = { onToggleWatchlist(stock) },
                        onClick = { onOpenStock(stock) }
                    )
                }
            } else {
                items(watchlist, key = { it.symbol }) { item ->
                    val quote = MarketDataProvider.findStock(item.symbol)
                    StockQuoteRowCard(
                        stock = quote,
                        isSaved = true,
                        onToggleWatchlist = { onToggleWatchlist(quote) },
                        onClick = { onOpenStock(quote) }
                    )
                }
            }
        }
    }
}

@Composable
fun StockQuoteRowCard(
    stock: StockQuote,
    isSaved: Boolean,
    onToggleWatchlist: () -> Unit,
    onClick: () -> Unit
) {
    val sparkCandles = remember(stock.symbol) {
        MarketDataProvider.generateCandles(stock.symbol, stock.price, ChartTimeframe.D1)
    }
    GoldCard(onClick = onClick, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stock.symbol, style = MaterialTheme.typography.titleMedium.copy(color = IvoryText, fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stock.exchange, style = MaterialTheme.typography.labelSmall.copy(color = GoldBright))
                }
                Text(
                    stock.name,
                    style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SparklineMiniChart(
                candles = sparkCandles,
                isPositive = stock.changePercent >= 0,
                modifier = Modifier
                    .width(56.dp)
                    .height(28.dp)
                    .padding(horizontal = 4.dp)
            )
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                Text(BrandConstants.formatUsd(stock.price), style = NumericBodyStyle.copy(color = IvoryText))
                Spacer(modifier = Modifier.height(3.dp))
                PriceChangePill(stock.changePercent)
            }
            IconButton(
                onClick = onToggleWatchlist,
                modifier = Modifier.testTag("watchlist_toggle_${stock.symbol}")
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove from watchlist" else "Add to watchlist",
                    tint = if (isSaved) GoldBright else SilverMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
