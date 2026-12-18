package com.example.medusablox.ui.screens.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medusablox.domain.OrderDetails
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.BackTopBar
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.DeliveryTracker
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.GoldDivider
import com.example.medusablox.ui.components.InfoBanner
import com.example.medusablox.ui.components.InnerCard
import com.example.medusablox.ui.components.KeyValueRow
import com.example.medusablox.ui.components.MbCard
import com.example.medusablox.ui.components.OutlineGoldButton
import com.example.medusablox.ui.components.ProofImage
import com.example.medusablox.ui.components.StatusBadge
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.components.TotalRow
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Emerald500
import com.example.medusablox.ui.theme.EmeraldSoft
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.PineCard
import com.example.medusablox.ui.theme.Rose400
import com.example.medusablox.ui.theme.Rose500
import com.example.medusablox.ui.theme.RoseSoft
import com.example.medusablox.util.StoreContact
import com.example.medusablox.util.copyToClipboard
import com.example.medusablox.util.formatDateTime
import com.example.medusablox.util.grouped
import com.example.medusablox.util.openUrl
import com.example.medusablox.util.rupiah

@Composable
fun OrderDetailScreen(orderId: Long, onBack: () -> Unit, onContinuePayment: (Long) -> Unit) {
    val vm = appViewModel(key = "detail-$orderId") { OrderDetailViewModel(it.repository, orderId) }
    val state by vm.state.collectAsStateWithLifecycle()
    val order = state.order
    var confirmCancel by remember { mutableStateOf(false) }

    ChristmasBackground {
        Column(Modifier.fillMaxSize()) {
            BackTopBar(
                title = order?.orderNumber ?: "Detail Order",
                titleMonospace = order != null,
                subtitle = order?.createdAt?.formatDateTime(),
                onBack = onBack,
                trailing = { order?.let { StatusBadge(it.status) } },
            )
            when {
                !state.loaded -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Gold) }
                order == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Order tidak ditemukan", color = Muted) }
                else -> OrderDetailContent(
                    order = order,
                    onContinuePayment = { onContinuePayment(order.id) },
                    onMarkDone = { vm.simulateStatus(OrderStatus.DONE) },
                    onCancel = { confirmCancel = true },
                )
            }
        }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            containerColor = PineCard,
            title = { Text("Batalkan order?") },
            text = { Text("Simulasi admin: status order akan diubah menjadi CANCEL.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    confirmCancel = false
                    vm.simulateStatus(OrderStatus.CANCEL)
                }) { Text("Ya, batalkan", color = RoseSoft) }
            },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Tidak", color = Gold) } },
        )
    }
}

@Composable
private fun OrderDetailContent(
    order: OrderDetails,
    onContinuePayment: () -> Unit,
    onMarkDone: () -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DeliveryTracker(order.status, order.method, order.createdAt)

        when (order.status) {
            OrderStatus.PENDING -> InfoBanner("💳 Menunggu pembayaran. Selesaikan pembayaran agar order diproses.")
            OrderStatus.PAID -> InfoBanner("🎁 Pembayaran diterima. Robux sedang diproses (${order.method.eta}).", tone = Tone.EMERALD)
            OrderStatus.DONE -> InfoBanner("🎄 Robux sudah terkirim ke akun ${order.username}. Merry Christmas!", tone = Tone.EMERALD)
            OrderStatus.CANCEL -> InfoBanner("✕ Order dibatalkan. Hubungi CS jika ada pertanyaan.", tone = Tone.ROSE)
        }

        MbCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            KeyValueRow("Username", order.username)
            KeyValueRow("Email", order.email)
            KeyValueRow("Metode", order.method.label)
            if (order.method == OrderMethod.GAMEPASS) KeyValueRow("Gamepass ID", order.gamepassId ?: "-", monospace = true)
            KeyValueRow("Jumlah", "${order.amount.grouped()} R$")
            KeyValueRow("Rate", "Rp ${order.ratePerRobux} / R$")
            GoldDivider(Modifier.padding(vertical = 6.dp))
            KeyValueRow("Subtotal", order.subtotal.rupiah())
            if (order.promoDiscount > 0) KeyValueRow("🎄 Promo", "− ${order.promoDiscount.rupiah()}", valueColor = Emerald)
            if (order.voucherCode != null) KeyValueRow("🎟️ Voucher ${order.voucherCode}", "− ${order.voucherDiscount.rupiah()}", valueColor = Emerald)
            if (order.adminFee > 0) KeyValueRow("Biaya admin", order.adminFee.rupiah())
            order.paymentMethod?.let { KeyValueRow("Pembayaran", it.label + if (order.proofPath != null) " · bukti ✓" else "") }
            GoldDivider(Modifier.padding(vertical = 6.dp))
            TotalRow("Total", order.grandTotal.rupiah(), valueSize = 20.sp)
        }

        order.proofPath?.let { path ->
            MbCard(Modifier.fillMaxWidth()) {
                Eyebrow("Bukti Pembayaran")
                ProofImage(
                    path,
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                )
            }
        }

        if (order.status == OrderStatus.PENDING) {
            CtaButton("Lanjutkan Pembayaran →", onContinuePayment, Modifier.fillMaxWidth())
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineGoldButton(
                "📋 Salin No. Order",
                { context.copyToClipboard("Nomor order", order.orderNumber) },
                Modifier.weight(1f),
                height = 42.dp,
                fontSize = 12,
            )
            OutlineGoldButton(
                "💬 Hubungi CS",
                { context.openUrl(StoreContact.whatsAppUrl("Halo MedusaBlox, saya mau tanya order ${order.orderNumber}")) },
                Modifier.weight(1f),
                height = 42.dp,
                fontSize = 12,
            )
        }

        if (order.status == OrderStatus.PENDING || order.status == OrderStatus.PAID) {
            InnerCard(Modifier.fillMaxWidth(), borderColor = Gold.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
                Eyebrow("🛠 Simulasi Admin (PoC)", color = Gold)
                Text("Belum ada backend, jadi status dari sisi admin disimulasikan di sini.", color = Muted, fontSize = 11.5.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlineGoldButton(
                        "Tandai Done",
                        onMarkDone,
                        Modifier.weight(1f),
                        height = 36.dp,
                        fontSize = 12,
                        enabled = order.status == OrderStatus.PAID,
                        textColor = EmeraldSoft,
                        borderColor = Emerald400.copy(alpha = 0.4f),
                        background = Emerald500.copy(alpha = 0.18f),
                    )
                    OutlineGoldButton(
                        "Cancel",
                        onCancel,
                        Modifier.weight(1f),
                        height = 36.dp,
                        fontSize = 12,
                        textColor = RoseSoft,
                        borderColor = Rose400.copy(alpha = 0.35f),
                        background = Rose500.copy(alpha = 0.12f),
                    )
                }
                if (order.status == OrderStatus.PENDING) {
                    Text("“Tandai Done” aktif setelah order dibayar.", color = Muted, fontSize = 10.5.sp)
                }
            }
        }
    }
}
