package com.example.medusablox.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medusablox.domain.OrderDetails
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.ChipCtaButton
import com.example.medusablox.ui.components.ChoiceChips
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.IconTile
import com.example.medusablox.ui.components.MbCard
import com.example.medusablox.ui.components.PillShape
import com.example.medusablox.ui.components.StatusBadge
import com.example.medusablox.ui.components.TitleTopBar
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.util.formatShortDate
import com.example.medusablox.util.grouped
import com.example.medusablox.util.rupiahShort

private val FILTERS: List<OrderStatus?> = listOf(null) + OrderStatus.entries

@Composable
fun MyOrdersScreen(onOpenOrder: (Long) -> Unit, onCheckOrder: () -> Unit, onStartOrder: () -> Unit) {
    val vm = appViewModel { MyOrdersViewModel(it.repository) }
    val state by vm.state.collectAsStateWithLifecycle()

    ChristmasBackground {
        Column(Modifier.fillMaxSize()) {
            TitleTopBar(
                "Pesanan Saya 🧾",
                "${state.all.size} pesanan tersimpan di perangkat",
            ) { ChipCtaButton("Cek Order", onCheckOrder) }

            ChoiceChips(
                items = FILTERS,
                selected = state.filter,
                label = { it?.label?.lowercase()?.replaceFirstChar { c -> c.uppercase() } ?: "Semua" },
                onSelect = vm::setFilter,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp),
            )

            when {
                !state.loaded -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Gold) }
                state.visible.isEmpty() -> EmptyOrders(filtered = state.filter != null, onStartOrder = onStartOrder)
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.visible, key = { it.id }) { order -> OrderRow(order) { onOpenOrder(order.id) } }
                }
            }
        }
    }
}

@Composable
private fun OrderRow(order: OrderDetails, onClick: () -> Unit) {
    MbCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(order.method.emoji, if (order.method == OrderMethod.GROUP_FUND) Tone.ROSE else Tone.EMERALD, size = 40.dp)
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                Text(order.orderNumber, color = Color.White, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                Text(
                    "${order.method.label} · ${order.amount.grouped()} R$ · ${order.createdAt.formatShortDate()}",
                    color = Muted,
                    fontSize = 11.sp,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Rp ${order.grandTotal.rupiahShort()}", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                StatusBadge(order.status)
            }
        }
    }
}

@Composable
private fun EmptyOrders(filtered: Boolean, onStartOrder: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎄", fontSize = 40.sp)
        Text(
            if (filtered) "Tidak ada pesanan dengan status ini" else "Belum ada pesanan",
            color = Cream,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 10.dp),
        )
        Text(
            "Pesanan yang kamu buat dari aplikasi ini akan muncul di sini.",
            color = Muted,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 18.dp),
        )
        if (!filtered) CtaButton("🎁 Beli Robux", onStartOrder, shape = PillShape, height = 44.dp)
    }
}
