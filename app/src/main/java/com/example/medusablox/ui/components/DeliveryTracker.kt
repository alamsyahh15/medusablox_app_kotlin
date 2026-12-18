package com.example.medusablox.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.ui.theme.Amber300
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.DoneProgressBrush
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Emerald800
import com.example.medusablox.ui.theme.GoldPale
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.PineCard
import com.example.medusablox.ui.theme.ProgressBrush
import com.example.medusablox.ui.theme.Rose300
import com.example.medusablox.util.formatShortDate

private enum class StepState { COMPLETED, CURRENT, UPCOMING, FAILED }

private data class TrackerStep(val title: String, val subtitle: String, val icon: String, val state: StepState)

/** Port of components/christmas/DeliveryStatusTracker.tsx (3 steps with animated progress). */
@Composable
fun DeliveryTracker(status: OrderStatus, method: OrderMethod, createdAt: Long, modifier: Modifier = Modifier) {
    val isPaid = status == OrderStatus.PAID
    val isDone = status == OrderStatus.DONE
    val isCancel = status == OrderStatus.CANCEL
    val eta = "Est. ${method.etaShort}"

    val steps = listOf(
        TrackerStep("Order Dibuat", createdAt.formatShortDate(), "✓", StepState.COMPLETED),
        TrackerStep(
            "Pembayaran",
            when {
                isPaid || isDone -> "Lunas"
                isCancel -> "Dibatalkan"
                else -> "Menunggu bayar"
            },
            if (isPaid || isDone) "✓" else if (isCancel) "✕" else "💳",
            when {
                isPaid || isDone -> StepState.COMPLETED
                isCancel -> StepState.FAILED
                else -> StepState.CURRENT
            },
        ),
        TrackerStep(
            "Pengiriman",
            when {
                isDone -> "Robux terkirim"
                isPaid -> "Diproses · ${method.etaShort}"
                isCancel -> "-"
                else -> eta
            },
            if (isDone) "✓" else "🎁",
            when {
                isDone -> StepState.COMPLETED
                isPaid -> StepState.CURRENT
                else -> StepState.UPCOMING
            },
        ),
    )

    val target = when {
        isDone || isPaid -> 1f
        isCancel -> 0f
        else -> 0.5f
    }
    var started by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(target) { started = target }
    val fill by animateFloatAsState(started, tween(700, easing = FastOutSlowInEasing), label = "tracker-fill")

    MbCard(
        modifier = modifier.fillMaxWidth(),
        brush = androidx.compose.ui.graphics.Brush.linearGradient(
            listOf(Color(0xF20C211B), Color(0xF2091A15), Color(0xD9170C11))
        ),
        background = Color.Transparent,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 14.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val third = maxWidth / 3
            // track between step 1 and step 3 centers
            Box(
                Modifier
                    .offset(x = third / 2, y = 16.dp)
                    .width(third * 2)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fill)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (isDone) DoneProgressBrush else ProgressBrush)
                )
            }
            Row(Modifier.fillMaxWidth()) {
                steps.forEach { step ->
                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        val (bg, border, fg) = when (step.state) {
                            StepState.COMPLETED -> Triple(Emerald800, Emerald400, Color(0xFFD1FAE5))
                            StepState.CURRENT -> Triple(Color(0xFF7F1D1D), Amber300, GoldPale)
                            StepState.UPCOMING -> Triple(PineCard, Color.White.copy(alpha = 0.15f), Muted2)
                            StepState.FAILED -> Triple(Color(0xFF4C0519), Rose300, Rose300)
                        }
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .border(2.dp, border, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(step.icon, color = fg, fontSize = 15.sp, fontWeight = FontWeight.Black)
                        }
                        Text(step.title, color = Cream, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text(
                            step.subtitle,
                            color = Muted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
