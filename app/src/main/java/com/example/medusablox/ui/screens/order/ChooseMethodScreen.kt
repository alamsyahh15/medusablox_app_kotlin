package com.example.medusablox.ui.screens.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.ui.components.Badge
import com.example.medusablox.ui.components.ChipCtaButton
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.GoldDivider
import com.example.medusablox.ui.components.InnerCard
import com.example.medusablox.ui.components.MbCard
import com.example.medusablox.ui.components.TitleTopBar
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.Rose400

@Composable
fun ChooseMethodScreen(onSelect: (OrderMethod) -> Unit, onCheckOrder: () -> Unit) {
    ChristmasBackground {
        Column(Modifier.fillMaxSize()) {
            TitleTopBar("Beli Robux 🎁", "Pilih metode pengiriman") { ChipCtaButton("Cek Order", onCheckOrder) }
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OrderMethod.entries.forEach { method -> MethodCard(method) { onSelect(method) } }
                InnerCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf(
                        "01" to ("Pilih Metode" to "Group Fund / Gamepass"),
                        "02" to ("Isi Akun & Nominal" to "Username, email, voucher"),
                        "03" to ("Bayar & Selesai" to "QRIS / Transfer Bank"),
                    ).forEach { (step, text) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Badge(step, Tone.GOLD)
                            Text(
                                buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Cream)) { append(text.first) }
                                    withStyle(SpanStyle(color = Muted)) { append(" · ${text.second}") }
                                },
                                fontSize = 12.5.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MethodCard(method: OrderMethod, onClick: () -> Unit) {
    val isGroup = method == OrderMethod.GROUP_FUND
    MbCard(
        Modifier.fillMaxWidth(),
        borderColor = if (isGroup) Rose400.copy(alpha = 0.3f) else Emerald.copy(alpha = 0.3f),
        background = Color.Transparent,
        brush = Brush.linearGradient(
            if (isGroup) listOf(Color(0x59881337), Color(0xE60B1C16)) else listOf(Color(0x59065F46), Color(0xE60B1C16))
        ),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        onClick = onClick,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(method.emoji, fontSize = 22.sp)
            Text(method.label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp))
            Badge(method.badge, if (isGroup) Tone.ROSE else Tone.EMERALD)
        }
        Text(method.summary, color = Muted, fontSize = 12.5.sp, lineHeight = 18.sp)
        GoldDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Column {
                Eyebrow("Harga")
                Text(
                    buildAnnotatedString {
                        append("Rp ${method.ratePerRobux}")
                        withStyle(SpanStyle(fontSize = 11.sp, color = Muted)) { append(" /R$") }
                    },
                    color = Gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Eyebrow("Estimasi")
                Text(method.eta, color = Cream, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("ℹ️ ${method.stepsHint}", color = Muted2, fontSize = 11.sp)
        Text(
            "Pilih ${method.label} →",
            color = Gold,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Default,
            modifier = Modifier.align(Alignment.End),
        )
    }
}
