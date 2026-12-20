package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val country: String = "",
    val photoUrl: String = "",
    val kycStatus: String = "NOT_SUBMITTED",
    val paperCashUsd: Double = 100000.0,
    val realBalanceInr: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val name: String = "",
    val exchange: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaperPosition(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val name: String = "",
    val exchange: String = "",
    val quantity: Double = 0.0,
    val avgEntryPrice: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaperTrade(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val name: String = "",
    val exchange: String = "",
    val side: String = "BUY",
    val orderType: String = "MARKET",
    val quantity: Double = 0.0,
    val price: Double = 0.0,
    val totalUsd: Double = 0.0,
    val status: String = "FILLED",
    val mode: String = "PAPER",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val requestCode: String = "",
    val amountInr: Double = 0.0,
    val payoutNote: String = "",
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FundingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referenceCode: String = "",
    val amountInr: Double = 5000.0,
    val channel: String = "WHATSAPP_INQUIRY",
    val status: String = "INFO_REQUESTED",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val category: String = "GENERAL",
    val status: String = "OPEN",
    val referenceId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val action: String = "",
    val targetPath: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "",
    val proposedFundingInr: Double = 5000.0,
    val marketDataMode: String = "DEMO",
    val realTradingEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class MarketDataBadge(val label: String) {
    LIVE("LIVE"),
    DELAYED("DELAYED"),
    DEMO("DEMO DATA"),
    UNAVAILABLE("UNAVAILABLE")
}

enum class ChartTimeframe(val label: String, val candleCount: Int, val volatility: Double) {
    D1("1D", 32, 0.004),
    W1("1W", 36, 0.009),
    M1("1M", 40, 0.015),
    M3("3M", 48, 0.022),
    Y1("1Y", 54, 0.032)
}

enum class MarketIndexType(
    val id: String,
    val displayName: String,
    val ticker: String,
    val exchange: String,
    val description: String,
    val baseLevel: Double,
    val changeValue: Double,
    val changePercent: Double
) {
    NASDAQ(
        id = "nasdaq",
        displayName = "NASDAQ",
        ticker = "IXIC",
        exchange = "NASDAQ",
        description = "Technology & growth benchmark across major US-listed innovators.",
        baseLevel = 19428.50,
        changeValue = 214.80,
        changePercent = 1.12
    ),
    NYSE(
        id = "nyse",
        displayName = "NYSE",
        ticker = "NYA",
        exchange = "NYSE",
        description = "Composite benchmark spanning blue-chip equities on the New York Stock Exchange.",
        baseLevel = 19864.20,
        changeValue = 98.40,
        changePercent = 0.50
    ),
    SP500(
        id = "sp500",
        displayName = "S&P 500",
        ticker = "SPX",
        exchange = "INDEX",
        description = "Broad large-cap benchmark tracking 500 leading US public companies.",
        baseLevel = 5942.30,
        changeValue = 41.65,
        changePercent = 0.71
    ),
    DOWJONES(
        id = "dowjones",
        displayName = "Dow Jones",
        ticker = "DJI",
        exchange = "INDEX",
        description = "Price-weighted benchmark of 30 established US industrial leaders.",
        baseLevel = 43218.75,
        changeValue = -84.20,
        changePercent = -0.19
    )
}

data class StockQuote(
    val symbol: String,
    val name: String,
    val exchange: String,
    val sector: String,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val dayHigh: Double,
    val dayLow: Double,
    val volumeLabel: String,
    val marketCapLabel: String,
    val peLabel: String,
    val indices: List<String>,
    val dataMode: MarketDataBadge = MarketDataBadge.DEMO
)

data class Candle(
    val label: String,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)

data class IndicatorSeries(
    val smaShort: List<Double?>,
    val smaLong: List<Double?>,
    val rsi14: List<Double?>,
    val macdLine: List<Double?>,
    val signalLine: List<Double?>,
    val macdHistogram: List<Double?>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
