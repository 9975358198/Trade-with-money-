package com.example.data

import com.example.data.model.Candle
import com.example.data.model.ChartTimeframe
import com.example.data.model.IndicatorSeries
import com.example.data.model.MarketDataBadge
import com.example.data.model.MarketIndexType
import com.example.data.model.StockQuote
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object BrandConstants {
    const val APP_NAME = "TRADE WITH SUDARSHAN"
    const val FOUNDER_NAME = "Aman Soni"
    const val SUPPORT_PHONE = "+91 8955123624"
    const val SUPPORT_PHONE_DIGITS = "918955123624"
    const val PROPOSED_FUNDING_INR = 5000.0
    const val INITIAL_PAPER_CASH_USD = 100000.0
    const val ADMIN_EMAIL = "salimmohd07860786@gmail.com"
    const val WHATSAPP_FUNDING_MESSAGE =
        "Hello Trade with Sudarshan Support, I would like information about account funding and the USDT purchase process."

    fun whatsappUrl(message: String): String {
        val encoded = android.net.Uri.encode(message)
        return "https://wa.me/$SUPPORT_PHONE_DIGITS?text=$encoded"
    }

    fun withdrawalWhatsappMessage(requestCode: String, amountInr: Double): String {
        return "Hello Trade with Sudarshan Support, I am checking on withdrawal request $requestCode for ₹${formatInr(amountInr)}."
    }

    fun formatUsd(value: Double): String = String.format(java.util.Locale.US, "$%,.2f", value)
    fun formatPrice(value: Double): String = String.format(java.util.Locale.US, "%,.2f", value)
    fun formatInr(value: Double): String = String.format(java.util.Locale.US, "%,.2f", value)
    fun formatSignedPercent(value: Double): String {
        val prefix = if (value >= 0) "+" else ""
        return String.format(java.util.Locale.US, "%s%.2f%%", prefix, value)
    }
}

/**
 * Deterministic DEMO / DELAYED reference dataset for USA market analysis and paper trading.
 * Clearly tagged as MarketDataBadge.DEMO — never represented as live exchange ticks.
 */
object MarketDataProvider {
    val activeDataBadge: MarketDataBadge = MarketDataBadge.DEMO

    val indices: List<MarketIndexType> = MarketIndexType.entries

    val stocks: List<StockQuote> = listOf(
        StockQuote("AAPL", "Apple Inc.", "NASDAQ", "Technology", 229.85, 3.12, 1.38, 231.40, 226.90, "48.2M", "$3.48T", "34.2x", listOf("nasdaq", "sp500", "dowjones")),
        StockQuote("MSFT", "Microsoft Corp.", "NASDAQ", "Technology", 436.20, 4.95, 1.15, 439.10, 431.40, "21.6M", "$3.24T", "35.8x", listOf("nasdaq", "sp500", "dowjones")),
        StockQuote("NVDA", "NVIDIA Corp.", "NASDAQ", "Semiconductors", 142.60, 5.42, 3.95, 144.20, 137.15, "298.4M", "$3.50T", "52.1x", listOf("nasdaq", "sp500")),
        StockQuote("AMZN", "Amazon.com Inc.", "NASDAQ", "Consumer", 214.40, 2.38, 1.12, 216.05, 211.80, "34.1M", "$2.25T", "41.6x", listOf("nasdaq", "sp500")),
        StockQuote("GOOGL", "Alphabet Inc.", "NASDAQ", "Communication", 184.75, -1.45, -0.78, 186.90, 183.55, "19.8M", "$2.27T", "24.3x", listOf("nasdaq", "sp500")),
        StockQuote("META", "Meta Platforms Inc.", "NASDAQ", "Communication", 592.30, 8.10, 1.39, 595.50, 583.00, "12.4M", "$1.49T", "27.8x", listOf("nasdaq", "sp500")),
        StockQuote("TSLA", "Tesla Inc.", "NASDAQ", "Automotive", 342.15, -6.80, -1.95, 352.40, 339.20, "86.7M", "$1.09T", "88.4x", listOf("nasdaq", "sp500")),
        StockQuote("AVGO", "Broadcom Inc.", "NASDAQ", "Semiconductors", 181.90, 2.65, 1.48, 183.40, 178.90, "24.9M", "$848B", "47.2x", listOf("nasdaq", "sp500")),
        StockQuote("JPM", "JPMorgan Chase & Co.", "NYSE", "Financials", 242.50, 1.85, 0.77, 244.10, 240.30, "9.2M", "$684B", "13.1x", listOf("nyse", "sp500", "dowjones")),
        StockQuote("BRK.B", "Berkshire Hathaway", "NYSE", "Financials", 464.80, 2.20, 0.48, 466.90, 461.50, "3.8M", "$1.00T", "22.6x", listOf("nyse", "sp500")),
        StockQuote("V", "Visa Inc.", "NYSE", "Payments", 312.40, 2.95, 0.95, 314.00, 309.10, "6.1M", "$618B", "30.4x", listOf("nyse", "sp500", "dowjones")),
        StockQuote("JNJ", "Johnson & Johnson", "NYSE", "Healthcare", 154.60, -0.72, -0.46, 155.80, 153.95, "7.4M", "$372B", "15.7x", listOf("nyse", "sp500", "dowjones")),
        StockQuote("XOM", "Exxon Mobil Corp.", "NYSE", "Energy", 118.45, -1.18, -0.99, 120.20, 117.90, "14.5M", "$524B", "14.2x", listOf("nyse", "sp500")),
        StockQuote("UNH", "UnitedHealth Group", "NYSE", "Healthcare", 584.10, 3.40, 0.59, 588.20, 579.80, "3.2M", "$538B", "21.3x", listOf("nyse", "sp500", "dowjones")),
        StockQuote("HD", "Home Depot Inc.", "NYSE", "Retail", 412.25, -2.10, -0.51, 416.00, 410.50, "4.1M", "$409B", "27.1x", listOf("nyse", "sp500", "dowjones")),
        StockQuote("CAT", "Caterpillar Inc.", "NYSE", "Industrials", 386.70, 4.15, 1.09, 389.20, 381.90, "2.9M", "$187B", "17.9x", listOf("nyse", "sp500", "dowjones"))
    )

    fun findStock(symbol: String): StockQuote =
        stocks.firstOrNull { it.symbol.equals(symbol, ignoreCase = true) } ?: stocks.first()

    fun stocksForIndex(indexType: MarketIndexType): List<StockQuote> =
        stocks.filter { indexType.id in it.indices }

    fun generateCandles(
        symbol: String,
        targetPrice: Double,
        timeframe: ChartTimeframe
    ): List<Candle> {
        val seed = abs(symbol.hashCode() * 31 + timeframe.ordinal * 97)
        val count = timeframe.candleCount
        val vol = timeframe.volatility
        val raw = mutableListOf<Double>()
        var cursor = targetPrice * (0.94 + (seed % 7) * 0.008)
        for (i in 0 until count) {
            val wave = sin((i + (seed % 11)) * 0.42) * vol * 1.1
            val wave2 = sin((i * 1.17) + (seed % 5)) * vol * 0.75
            val drift = (targetPrice - cursor) * 0.09
            cursor = max(1.0, cursor * (1.0 + wave + wave2) + drift)
            raw.add(cursor)
        }
        val scale = targetPrice / raw.last()
        val closes = raw.map { it * scale }
        return closes.mapIndexed { idx, close ->
            val prev = if (idx == 0) close * 0.996 else closes[idx - 1]
            val open = prev
            val wickUp = abs(sin(idx * 2.1 + seed)) * vol * close * 0.85
            val wickDown = abs(sin(idx * 1.7 + seed + 3)) * vol * close * 0.85
            val high = max(open, close) + wickUp
            val low = max(0.5, min(open, close) - wickDown)
            val volume = (1.0 + abs(sin(idx * 1.3 + seed)) * 2.8) * 1000000.0
            val label = when (timeframe) {
                ChartTimeframe.D1 -> "${9 + (idx * 7) / count}:${String.format("%02d", (idx * 13) % 60)}"
                ChartTimeframe.W1 -> "D${idx / 5 + 1}"
                ChartTimeframe.M1 -> "${idx + 1}"
                ChartTimeframe.M3 -> "W${idx / 4 + 1}"
                ChartTimeframe.Y1 -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")[(idx * 12) / count]
            }
            Candle(label, open, high, low, close, volume)
        }
    }

    fun calculateIndicators(candles: List<Candle>): IndicatorSeries {
        val closes = candles.map { it.close }
        val smaShort = computeSma(closes, 7)
        val smaLong = computeSma(closes, 20)
        val rsi = computeRsi(closes, 14)
        val ema12 = computeEma(closes, 12)
        val ema26 = computeEma(closes, 26)
        val macd = closes.indices.map { i -> ema12[i] - ema26[i] }
        val signal = computeEma(macd, 9)
        val hist = closes.indices.map { i -> macd[i] - signal[i] }
        return IndicatorSeries(smaShort, smaLong, rsi, macd, signal, hist)
    }

    private fun computeSma(values: List<Double>, period: Int): List<Double?> {
        return values.indices.map { i ->
            if (i + 1 < period) null
            else values.subList(i + 1 - period, i + 1).average()
        }
    }

    private fun computeEma(values: List<Double>, period: Int): List<Double> {
        if (values.isEmpty()) return emptyList()
        val k = 2.0 / (period + 1.0)
        val out = MutableList(values.size) { values[0] }
        for (i in 1 until values.size) {
            out[i] = values[i] * k + out[i - 1] * (1.0 - k)
        }
        return out
    }

    private fun computeRsi(closes: List<Double>, period: Int): List<Double?> {
        val out = MutableList<Double?>(closes.size) { null }
        if (closes.size <= period) return out
        var gainSum = 0.0
        var lossSum = 0.0
        for (i in 1..period) {
            val diff = closes[i] - closes[i - 1]
            if (diff >= 0) gainSum += diff else lossSum -= diff
        }
        var avgGain = gainSum / period
        var avgLoss = lossSum / period
        out[period] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))
        for (i in period + 1 until closes.size) {
            val diff = closes[i] - closes[i - 1]
            val gain = if (diff > 0) diff else 0.0
            val loss = if (diff < 0) -diff else 0.0
            avgGain = ((avgGain * (period - 1)) + gain) / period
            avgLoss = ((avgLoss * (period - 1)) + loss) / period
            out[i] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))
        }
        return out
    }
}
