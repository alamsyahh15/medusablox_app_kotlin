package com.example.medusablox.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.medusablox.domain.Promo
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.GhostButton
import com.example.medusablox.ui.components.Pill
import com.example.medusablox.ui.theme.Cranberry
import com.example.medusablox.ui.theme.Cranberry3
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.PineCard2
import com.example.medusablox.ui.theme.PineDeep
import com.example.medusablox.util.rupiah

/** Christmas promo notification dialog (HomePage.tsx promo Dialog). */
@Composable
fun PromoDialog(promo: Promo, onClaim: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(22.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .shadow(30.dp, shape, ambientColor = Cranberry, spotColor = Cranberry)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF0D221B), PineCard2, PineDeep)))
                .border(1.dp, Gold.copy(alpha = 0.3f), shape)
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Cranberry, Cranberry3)))
                    .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) { Text("🎁", fontSize = 28.sp) }
            Pill("✨ 🎄 Christmas Promo Sedang Aktif!", uppercase = false)
            Text(promo.name, color = Cream, fontSize = 21.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
            Text(
                "Kado spesial Natal untuk kamu! Diskon akan otomatis terpotong saat checkout!",
                color = Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xBF1A0D11))
                    .border(1.dp, Gold.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Eyebrow("Besar Potongan Diskon", color = Gold.copy(alpha = 0.8f))
                Text(
                    if (promo.isPercentage) "${promo.value.toLong()}% OFF" else "${promo.value.toLong().rupiah()} OFF",
                    color = Gold,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                )
                if (promo.isPercentage && promo.maxDiscount > 0) {
                    Text("Maksimal potongan ${promo.maxDiscount.rupiah()}", color = Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text("*Berlaku untuk Gamepass & Group Fund", color = Muted2, fontSize = 10.5.sp, modifier = Modifier.padding(top = 4.dp))
            }
            CtaButton("Ambil Kado Diskon & Beli 🎁", onClaim, Modifier.fillMaxWidth())
            GhostButton("Nanti Saja", onDismiss)
        }
    }
}
