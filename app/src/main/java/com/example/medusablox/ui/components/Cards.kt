package com.example.medusablox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.domain.TierTone
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Emerald500
import com.example.medusablox.ui.theme.EmeraldSoft
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.GoldPale
import com.example.medusablox.ui.theme.GoldTextBrush
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.OutlineSoft
import com.example.medusablox.ui.theme.PineCard
import com.example.medusablox.ui.theme.PineCard2
import com.example.medusablox.ui.theme.PineCard3
import com.example.medusablox.ui.theme.Rose300
import com.example.medusablox.ui.theme.Rose400
import com.example.medusablox.ui.theme.Rose500
import com.example.medusablox.ui.theme.RoseSoft
import com.example.medusablox.ui.theme.Sky
import com.example.medusablox.util.initials

/** Translucent pine card with champagne hairline border. */
@Composable
fun MbCard(
    modifier: Modifier = Modifier,
    borderColor: Color = OutlineSoft,
    background: Color = PineCard.copy(alpha = 0.85f),
    brush: Brush? = null,
    shape: Shape = RoundedCornerShape(18.dp),
    contentPadding: PaddingValues = PaddingValues(14.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(8.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var m = modifier
        .clip(shape)
        .background(background)
    if (brush != null) m = m.background(brush)
    m = m.border(1.dp, borderColor, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(contentPadding), verticalArrangement = verticalArrangement, horizontalAlignment = horizontalAlignment, content = content)
}

/** Inner, darker card (bg-[#071410]/80). */
@Composable
fun InnerCard(
    modifier: Modifier = Modifier,
    borderColor: Color = OutlineSoft,
    background: Color = PineCard2.copy(alpha = 0.85f),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(6.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) = MbCard(
    modifier = modifier,
    borderColor = borderColor,
    background = background,
    shape = RoundedCornerShape(14.dp),
    contentPadding = contentPadding,
    verticalArrangement = verticalArrangement,
    onClick = onClick,
    content = content,
)

enum class Tone { GOLD, ROSE, EMERALD, GRAY, SKY }

private data class ToneColors(val border: Color, val background: Color, val content: Color)

private fun Tone.colors(): ToneColors = when (this) {
    Tone.GOLD -> ToneColors(Gold.copy(alpha = 0.35f), Gold.copy(alpha = 0.14f), Gold)
    Tone.ROSE -> ToneColors(Rose400.copy(alpha = 0.35f), Rose500.copy(alpha = 0.18f), RoseSoft)
    Tone.EMERALD -> ToneColors(Emerald400.copy(alpha = 0.35f), Emerald500.copy(alpha = 0.18f), EmeraldSoft)
    Tone.GRAY -> ToneColors(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.06f), Color(0xFFE2E8F0))
    Tone.SKY -> ToneColors(Sky.copy(alpha = 0.35f), Sky.copy(alpha = 0.10f), Sky)
}

fun TierTone.toTone(): Tone = when (this) {
    TierTone.GOLD -> Tone.GOLD
    TierTone.ROSE -> Tone.ROSE
    TierTone.EMERALD -> Tone.EMERALD
    TierTone.SKY -> Tone.SKY
}

fun OrderStatus.tone(): Tone = when (this) {
    OrderStatus.PENDING -> Tone.GRAY
    OrderStatus.PAID -> Tone.GOLD
    OrderStatus.DONE -> Tone.EMERALD
    OrderStatus.CANCEL -> Tone.ROSE
}

/** Small rectangular badge (rounded-md border px-2 py-0.5). */
@Composable
fun Badge(text: String, tone: Tone, modifier: Modifier = Modifier, fontSize: TextUnit = 10.sp) {
    val c = tone.colors()
    Text(
        text = text,
        color = c.content,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(c.background)
            .border(1.dp, c.border, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun StatusBadge(status: OrderStatus, modifier: Modifier = Modifier) = Badge(status.label, status.tone(), modifier)

/** Uppercase eyebrow pill (rounded-full border tracking-[0.2em]). */
@Composable
fun Pill(text: String, modifier: Modifier = Modifier, tone: Tone = Tone.GOLD, uppercase: Boolean = true) {
    val (border, bg, fg) = when (tone) {
        Tone.ROSE -> Triple(Rose400.copy(alpha = 0.3f), Color(0xBF2A0F16), RoseSoft)
        else -> Triple(Gold.copy(alpha = 0.3f), PineCard3.copy(alpha = 0.8f), GoldPale)
    }
    Text(
        text = if (uppercase) text.uppercase() else text,
        color = fg,
        fontSize = if (uppercase) 10.sp else 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = if (uppercase) 0.14.em else 0.em,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(PillShape)
            .background(bg)
            .border(1.dp, border, PillShape)
            .padding(horizontal = 11.dp, vertical = 5.dp),
    )
}

@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = Muted2) {
    Text(
        text.uppercase(),
        modifier = modifier,
        color = color,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.2.em,
    )
}

/** Centered section heading with pill + title + optional subtitle. */
@Composable
fun SectionHeader(pill: String, title: String, subtitle: String? = null, tone: Tone = Tone.GOLD) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Pill(pill, tone = tone)
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Cream, textAlign = TextAlign.Center)
        if (subtitle != null) {
            Text(subtitle, fontSize = 12.5.sp, color = Muted, textAlign = TextAlign.Center, lineHeight = 18.sp)
        }
    }
}

@Composable
fun GoldText(text: String, fontSize: TextUnit, modifier: Modifier = Modifier, fontWeight: FontWeight = FontWeight.Black) {
    Text(
        buildAnnotatedString { withStyle(SpanStyle(brush = GoldTextBrush)) { append(text) } },
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
    )
}

@Composable
fun KeyValueRow(label: String, value: String, valueColor: Color = Cream, monospace: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Muted, fontSize = 12.5.sp, modifier = Modifier.weight(1f, fill = false))
        Text(
            value,
            color = valueColor,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@Composable
fun GoldDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Gold.copy(alpha = 0.1f))
    )
}

@Composable
fun TotalRow(label: String, value: String, valueSize: TextUnit = 22.sp) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        Text(label, color = Muted, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = Gold, fontSize = valueSize, fontWeight = FontWeight.Black)
    }
}

@Composable
fun InitialsAvatar(name: String, size: Dp = 40.dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF1F4D3F), PineCard2)))
            .border(1.dp, Gold.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(name.initials(), color = Color.White, fontWeight = FontWeight.Black, fontSize = (size.value * 0.32f).sp)
    }
}

/** Square icon tile with emoji (h-10 w-10 rounded-xl border). */
@Composable
fun IconTile(emoji: String, tone: Tone, size: Dp = 36.dp, modifier: Modifier = Modifier) {
    val c = tone.colors()
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(11.dp))
            .background(c.background)
            .border(1.dp, c.border, RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value * 0.42f).sp)
    }
}

/** Dashed-looking hint banner used for PoC notices. */
@Composable
fun InfoBanner(text: String, modifier: Modifier = Modifier, tone: Tone = Tone.GOLD) {
    val color = when (tone) {
        Tone.ROSE -> Rose300
        Tone.EMERALD -> Emerald
        else -> GoldPale
    }
    Text(
        text,
        color = color,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.06f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
    )
}
