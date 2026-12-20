package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BrandConstants
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.BearCrimsonContainer
import com.example.ui.theme.BullEmerald
import com.example.ui.theme.BullEmeraldContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InfoSteel
import com.example.ui.theme.InfoSteelContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NumericBodyStyle
import com.example.ui.theme.NumericCaptionStyle
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SilverMuted

fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

fun dialSupportPhone(context: Context) {
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+${BrandConstants.SUPPORT_PHONE_DIGITS}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

/**
 * Original vector emblem representing Trade with Sudarshan:
 * Metallic gold monogram 'S' paired with an ascending financial graph inside an obsidian crest.
 */
@Composable
fun SudarshanEmblem(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.26f))
            .background(ObsidianBlack)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(GoldBright, GoldDeep, GoldPrimary)),
                shape = RoundedCornerShape(size * 0.26f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(size * 0.16f)) {
            val w = this.size.width
            val h = this.size.height
            val goldBrush = Brush.linearGradient(
                colors = listOf(GoldBright, GoldPrimary, GoldDeep),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
            // Stylized metallic 'S' curve
            val sPath = Path().apply {
                moveTo(w * 0.78f, h * 0.22f)
                cubicTo(w * 0.62f, h * 0.04f, w * 0.18f, h * 0.08f, w * 0.22f, h * 0.34f)
                cubicTo(w * 0.26f, h * 0.52f, w * 0.74f, h * 0.46f, w * 0.78f, h * 0.68f)
                cubicTo(w * 0.80f, h * 0.90f, w * 0.36f, h * 0.96f, w * 0.18f, h * 0.76f)
            }
            drawPath(
                path = sPath,
                brush = goldBrush,
                style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Ascending financial trend line cutting cleanly across the S
            val graphPath = Path().apply {
                moveTo(w * 0.10f, h * 0.68f)
                lineTo(w * 0.40f, h * 0.48f)
                lineTo(w * 0.58f, h * 0.60f)
                lineTo(w * 0.90f, h * 0.18f)
            }
            drawPath(
                path = graphPath,
                color = BullEmerald,
                style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Arrow head
            drawLine(
                color = BullEmerald,
                start = Offset(w * 0.90f, h * 0.18f),
                end = Offset(w * 0.72f, h * 0.20f),
                strokeWidth = w * 0.065f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = BullEmerald,
                start = Offset(w * 0.90f, h * 0.18f),
                end = Offset(w * 0.87f, h * 0.36f),
                strokeWidth = w * 0.065f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun GoldTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("top_bar_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = GoldBright
                )
            }
        } else {
            Spacer(modifier = Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    color = IvoryText,
                    fontSize = 22.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SilverMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun GoldCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (highlighted) GoldHairline else HairlineBorder
    val bgBrush = if (highlighted) {
        Brush.linearGradient(listOf(Color(0xFF211C10), GraphiteCard))
    } else {
        Brush.linearGradient(listOf(GraphiteCard, Color(0xFF141720)))
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = Color.Transparent,
        shape = shape
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(50.dp)
            .then(tagMod),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GoldPrimary,
            contentColor = ObsidianBlack,
            disabledContainerColor = HairlineBorder,
            disabledContentColor = SilverMuted
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(50.dp)
            .then(tagMod),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (enabled) GoldPrimary else HairlineBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

enum class BadgeTone { GOLD, BULL, BEAR, AMBER, INFO, NEUTRAL }

@Composable
fun StatusBadge(
    label: String,
    tone: BadgeTone = BadgeTone.GOLD,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (tone) {
        BadgeTone.GOLD -> GoldContainer to GoldBright
        BadgeTone.BULL -> BullEmeraldContainer to BullEmerald
        BadgeTone.BEAR -> BearCrimsonContainer to BearCrimson
        BadgeTone.AMBER -> AmberWarningContainer to AmberWarning
        BadgeTone.INFO -> InfoSteelContainer to InfoSteel
        BadgeTone.NEUTRAL -> HairlineBorder to SilverMuted
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = fg,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
        )
    }
}

fun statusToneForWorkflow(status: String): BadgeTone = when (status.uppercase()) {
    "COMPLETED", "APPROVED", "CONFIRMED", "VERIFIED", "RESOLVED", "FILLED" -> BadgeTone.BULL
    "REJECTED", "FAILED" -> BadgeTone.BEAR
    "PENDING", "OPEN", "INFO_REQUESTED", "DELAYED" -> BadgeTone.AMBER
    "UNDER_REVIEW", "IN_PROGRESS" -> BadgeTone.INFO
    "PAPER", "DEMO", "DEMO DATA" -> BadgeTone.GOLD
    else -> BadgeTone.NEUTRAL
}

@Composable
fun PriceChangePill(
    changePercent: Double,
    modifier: Modifier = Modifier
) {
    val isUp = changePercent >= 0
    val bg = if (isUp) BullEmeraldContainer else BearCrimsonContainer
    val fg = if (isUp) BullEmerald else BearCrimson
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
            contentDescription = if (isUp) "Up" else "Down",
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = BrandConstants.formatSignedPercent(changePercent),
            style = NumericCaptionStyle.copy(color = fg, fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(color = IvoryText)
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge.copy(color = GoldBright),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.Inbox
) {
    GoldCard(modifier = Modifier.padding(vertical = 8.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = IvoryText, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SilverMuted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DisclaimerStrip(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AmberWarningContainer)
            .border(1.dp, AmberWarning.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(color = AmberWarning),
            lineHeight = 17.sp
        )
    }
}

@Composable
fun KeyValueRow(label: String, value: String, valueColor: Color = IvoryText) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SilverMuted)
        Text(value, style = NumericBodyStyle.copy(color = valueColor, fontSize = 13.sp))
    }
}
