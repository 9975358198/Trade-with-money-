package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.data.BrandConstants
import com.example.data.model.Candle
import com.example.data.model.IndicatorSeries
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InfoSteel
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NumericCaptionStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SilverMuted
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class ChartMode { CANDLESTICK, LINE }

@Composable
fun InteractiveMarketChart(
    candles: List<Candle>,
    indicators: IndicatorSeries,
    chartMode: ChartMode,
    showMovingAverage: Boolean,
    showVolume: Boolean,
    showRsi: Boolean,
    showMacd: Boolean,
    modifier: Modifier = Modifier
) {
    if (candles.isEmpty()) return
    var selectedIdx by remember(candles) { mutableStateOf<Int?>(null) }
    val activeCandle = selectedIdx?.let { candles.getOrNull(it) } ?: candles.last()
    val activeIdx = selectedIdx ?: (candles.size - 1)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBlack)
            .padding(12.dp)
    ) {
        // Live crosshair readout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "O ${BrandConstants.formatPrice(activeCandle.open)}  H ${BrandConstants.formatPrice(activeCandle.high)}",
                style = NumericCaptionStyle.copy(color = SilverMuted)
            )
            Text(
                text = "L ${BrandConstants.formatPrice(activeCandle.low)}  C ${BrandConstants.formatPrice(activeCandle.close)}",
                style = NumericCaptionStyle.copy(
                    color = if (activeCandle.close >= activeCandle.open) BullEmerald else BearCrimson
                )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        // Main Candlestick / Line + SMA overlay canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .pointerInput(candles) {
                    detectTapGestures { offset ->
                        val step = size.width / candles.size.toFloat()
                        selectedIdx = (offset.x / step).toInt().coerceIn(0, candles.lastIndex)
                    }
                }
                .pointerInput(candles) {
                    detectHorizontalDragGestures(
                        onDragEnd = { },
                        onHorizontalDrag = { change, _ ->
                            val step = size.width / candles.size.toFloat()
                            selectedIdx = (change.position.x / step).toInt().coerceIn(0, candles.lastIndex)
                        }
                    )
                }
        ) {
            val w = size.width
            val h = size.height
            val minLow = candles.minOf { it.low }
            val maxHigh = candles.maxOf { it.high }
            val range = max(0.01, maxHigh - minLow)
            val padY = range * 0.08
            val yMin = minLow - padY
            val yMax = maxHigh + padY
            val yRange = max(0.01, yMax - yMin)

            fun yFor(price: Double): Float = (h - ((price - yMin) / yRange) * h).toFloat()
            val step = w / candles.size.toFloat()

            // Horizontal subtle gridlines
            for (g in 0..4) {
                val gy = (h * g) / 4f
                drawLine(
                    color = HairlineBorder.copy(alpha = 0.5f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1f
                )
            }

            if (chartMode == ChartMode.CANDLESTICK) {
                val bodyWidth = max(3f, step * 0.56f)
                candles.forEachIndexed { i, c ->
                    val cx = i * step + step / 2f
                    val bullish = c.close >= c.open
                    val col = if (bullish) BullEmerald else BearCrimson
                    drawLine(
                        color = col,
                        start = Offset(cx, yFor(c.high)),
                        end = Offset(cx, yFor(c.low)),
                        strokeWidth = max(1.6f, step * 0.10f),
                        cap = StrokeCap.Round
                    )
                    val top = yFor(max(c.open, c.close))
                    val bot = yFor(min(c.open, c.close))
                    drawRect(
                        color = col,
                        topLeft = Offset(cx - bodyWidth / 2f, top),
                        size = Size(bodyWidth, max(2.2f, bot - top))
                    )
                }
            } else {
                val linePath = Path()
                val fillPath = Path()
                candles.forEachIndexed { i, c ->
                    val x = i * step + step / 2f
                    val y = yFor(c.close)
                    if (i == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, h)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                val lastX = candles.lastIndex * step + step / 2f
                fillPath.lineTo(lastX, h)
                fillPath.close()
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(GoldPrimary.copy(alpha = 0.30f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    color = GoldBright,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }

            if (showMovingAverage) {
                drawNullableLine(indicators.smaShort, step, ::yFor, GoldBright, 2.2f)
                drawNullableLine(indicators.smaLong, step, ::yFor, InfoSteel, 2.2f)
            }

            // Crosshair indicator
            selectedIdx?.let { idx ->
                val cx = idx * step + step / 2f
                drawLine(
                    color = GoldPrimary.copy(alpha = 0.7f),
                    start = Offset(cx, 0f),
                    end = Offset(cx, h),
                    strokeWidth = 1.6f
                )
            }
        }

        if (showMovingAverage) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("● SMA 7", style = NumericCaptionStyle.copy(color = GoldBright))
                Text("● SMA 20", style = NumericCaptionStyle.copy(color = InfoSteel))
                Text("Bar: ${activeCandle.label}", style = NumericCaptionStyle.copy(color = SilverMuted))
            }
        }

        // Volume sub-pane
        if (showVolume) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("VOLUME", style = MaterialTheme.typography.labelSmall.copy(color = SilverMuted))
            Spacer(modifier = Modifier.height(4.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(44.dp)) {
                val maxVol = max(1.0, candles.maxOf { it.volume })
                val step = size.width / candles.size.toFloat()
                val bw = max(2f, step * 0.6f)
                candles.forEachIndexed { i, c ->
                    val bh = ((c.volume / maxVol) * size.height).toFloat()
                    val col = if (c.close >= c.open) BullEmerald.copy(alpha = 0.55f) else BearCrimson.copy(alpha = 0.55f)
                    drawRect(
                        color = col,
                        topLeft = Offset(i * step + (step - bw) / 2f, size.height - bh),
                        size = Size(bw, bh)
                    )
                }
            }
        }

        // RSI(14) sub-pane
        if (showRsi) {
            val rsiVal = indicators.rsi14.getOrNull(activeIdx)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("RSI (14)", style = MaterialTheme.typography.labelSmall.copy(color = SilverMuted))
                Text(
                    text = rsiVal?.let { String.format("%.1f", it) } ?: "--",
                    style = NumericCaptionStyle.copy(color = AmberWarning)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                val step = size.width / candles.size.toFloat()
                fun yRsi(v: Double): Float = (size.height - (v.coerceIn(0.0, 100.0) / 100.0) * size.height).toFloat()
                drawLine(HairlineBorder, Offset(0f, yRsi(70.0)), Offset(size.width, yRsi(70.0)), 1f)
                drawLine(HairlineBorder, Offset(0f, yRsi(30.0)), Offset(size.width, yRsi(30.0)), 1f)
                drawNullableLine(indicators.rsi14, step, ::yRsi, AmberWarning, 2.4f)
            }
        }

        // MACD (12, 26, 9) sub-pane
        if (showMacd) {
            val macdVal = indicators.macdLine.getOrNull(activeIdx)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("MACD (12,26,9)", style = MaterialTheme.typography.labelSmall.copy(color = SilverMuted))
                Text(
                    text = macdVal?.let { String.format("%.2f", it) } ?: "--",
                    style = NumericCaptionStyle.copy(color = InfoSteel)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(58.dp)) {
                val vals = (indicators.macdLine + indicators.signalLine + indicators.macdHistogram).filterNotNull()
                val maxAbs = max(0.01, vals.maxOfOrNull { abs(it) } ?: 1.0)
                val midY = size.height / 2f
                val step = size.width / candles.size.toFloat()
                fun yMacd(v: Double): Float = (midY - (v / maxAbs) * (size.height * 0.44)).toFloat()

                drawLine(HairlineBorder, Offset(0f, midY), Offset(size.width, midY), 1f)
                val bw = max(2f, step * 0.48f)
                indicators.macdHistogram.forEachIndexed { i, hVal ->
                    if (hVal != null) {
                        val y = yMacd(hVal)
                        drawRect(
                            color = if (hVal >= 0) BullEmerald.copy(alpha = 0.55f) else BearCrimson.copy(alpha = 0.55f),
                            topLeft = Offset(i * step + (step - bw) / 2f, min(y, midY)),
                            size = Size(bw, abs(y - midY))
                        )
                    }
                }
                drawNullableLine(indicators.macdLine, step, ::yMacd, InfoSteel, 2.0f)
                drawNullableLine(indicators.signalLine, step, ::yMacd, GoldBright, 2.0f)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNullableLine(
    values: List<Double?>,
    step: Float,
    yFor: (Double) -> Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    var started = false
    values.forEachIndexed { i, v ->
        if (v != null) {
            val x = i * step + step / 2f
            val y = yFor(v)
            if (!started) {
                path.moveTo(x, y)
                started = true
            } else {
                path.lineTo(x, y)
            }
        }
    }
    if (started) {
        drawPath(path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
    }
}

@Composable
fun SparklineMiniChart(
    candles: List<Candle>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (candles.size < 2) return@Canvas
        val minC = candles.minOf { it.close }
        val maxC = candles.maxOf { it.close }
        val range = max(0.01, maxC - minC)
        val step = size.width / (candles.size - 1).toFloat()
        val path = Path()
        candles.forEachIndexed { i, c ->
            val x = i * step
            val y = (size.height - ((c.close - minC) / range) * size.height).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = if (isPositive) BullEmerald else BearCrimson,
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )
    }
}
