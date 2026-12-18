package com.example.medusablox.ui.screens.payment

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.domain.PaymentMethod
import com.example.medusablox.domain.StoreRules
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.BackTopBar
import com.example.medusablox.ui.components.Badge
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.InfoBanner
import com.example.medusablox.ui.components.InnerCard
import com.example.medusablox.ui.components.KeyValueRow
import com.example.medusablox.ui.components.MbCard
import com.example.medusablox.ui.components.MockQrCode
import com.example.medusablox.ui.components.OutlineGoldButton
import com.example.medusablox.ui.components.ProofImage
import com.example.medusablox.ui.components.Segmented
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.components.TotalRow
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.GoldPale
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.util.copyToClipboard
import com.example.medusablox.util.rupiah
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun PaymentScreen(
    orderId: Long,
    onBack: () -> Unit,
    onPaid: (Long) -> Unit,
    onNotPending: (Long) -> Unit,
) {
    val vm = appViewModel(key = "payment-$orderId") { PaymentViewModel(it.repository, orderId) }
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val order = state.order

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> vm.onProofPicked(uri) }

    LaunchedEffect(state.paid) {
        if (state.paid) {
            vm.consumePaid()
            onPaid(orderId)
        }
    }
    LaunchedEffect(order?.status) {
        if (order != null && order.status != OrderStatus.PENDING && !state.paid) onNotPending(orderId)
    }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }

    ChristmasBackground {
        Column(Modifier.fillMaxSize()) {
            BackTopBar(
                title = "Pembayaran",
                subtitle = order?.orderNumber,
                onBack = onBack,
                trailing = {
                    if (order?.voucherCode != null) {
                        val holdUntil = order.createdAt + TimeUnit.MINUTES.toMillis(StoreRules.VOUCHER_HOLD_MINUTES)
                        val left = (holdUntil - now).coerceAtLeast(0) / 1000
                        Badge(
                            if (left > 0) String.format(Locale.ROOT, "⏱ %02d:%02d", left / 60, left % 60) else "⏱ Habis",
                            Tone.ROSE,
                            fontSize = 11.sp,
                        )
                    }
                },
            )
            if (!state.loaded) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Gold) }
                return@Column
            }
            if (order == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Order tidak ditemukan", color = Muted) }
                return@Column
            }

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val methods = buildList {
                    if (state.settings.qrisAvailable) add(PaymentMethod.QRIS)
                    if (state.settings.bankAvailable) add(PaymentMethod.BANK_TRANSFER)
                }
                if (methods.isEmpty()) {
                    InfoBanner("Semua metode pembayaran sedang tidak tersedia. Hubungi CS.", tone = Tone.ROSE)
                } else {
                    Segmented(
                        items = methods,
                        selected = state.method ?: methods.first(),
                        onSelect = vm::selectMethod,
                        title = { if (it == PaymentMethod.QRIS) "▦ QRIS Instan" else "🏦 Transfer Bank" },
                    )
                }

                when (state.method) {
                    PaymentMethod.QRIS -> MbCard(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Eyebrow("Scan dengan e-wallet / m-banking")
                        MockQrCode(seed = "${order.orderNumber}-${state.payable}")
                        Text("MEDUSABLOX STORE · QR contoh (PoC)", color = Muted, fontSize = 11.sp)
                    }
                    PaymentMethod.BANK_TRANSFER -> MbCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Bank Transfer (${state.settings.bankName})", color = Cream, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Badge("Manual Check", Tone.GOLD)
                        }
                        KeyValueRow("Bank", state.settings.bankName)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("No. Rekening", color = Muted, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
                            Text(
                                "${state.settings.bankAccount}  📋",
                                color = Cream,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { context.copyToClipboard("Nomor rekening", state.settings.bankAccount) }
                                    .padding(4.dp),
                            )
                        }
                        KeyValueRow("Atas Nama", state.settings.bankHolder)
                    }
                    null -> Unit
                }

                InnerCard(Modifier.fillMaxWidth()) {
                    KeyValueRow("Total order", order.totalPrice.rupiah())
                    KeyValueRow("Biaya admin (0,7%)", state.adminFee.rupiah())
                    TotalRow("Bayar tepat", state.payable.rupiah(), valueSize = 20.sp)
                    Text(
                        "Copy nominal",
                        color = Gold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { context.copyToClipboard("Nominal", state.payable.toString()) }
                            .padding(4.dp),
                    )
                }

                // Upload proof
                val uploadShape = RoundedCornerShape(14.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(uploadShape)
                        .background(Gold.copy(alpha = 0.04f))
                        .border(1.5.dp, Gold.copy(alpha = 0.35f), uploadShape)
                        .clickable(enabled = !state.uploading) {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    when {
                        state.uploading -> CircularProgressIndicator(Modifier.size(22.dp), color = Gold, strokeWidth = 2.dp)
                        order.proofPath != null -> {
                            ProofImage(
                                order.proofPath,
                                Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                            )
                            Text("✓ Bukti tersimpan · ketuk untuk ganti", color = GoldPale, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        else -> {
                            Text("📤", fontSize = 20.sp)
                            Text("Upload Bukti Pembayaran", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text("JPG / PNG dari galeri", color = Muted2, fontSize = 11.sp)
                        }
                    }
                }
                state.error?.let { InfoBanner("⚠️ $it", tone = Tone.ROSE) }
                Text(
                    "Transfer tepat ${state.payable.rupiah()} (termasuk admin fee 0,7%), lalu upload bukti dan tekan \"Saya Sudah Bayar\".",
                    color = Muted2,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xF0040C0A))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CtaButton(
                    "Saya Sudah Bayar",
                    vm::confirmPayment,
                    Modifier.fillMaxWidth(),
                    enabled = state.hasProof && state.method != null,
                    loading = state.submitting,
                )
                OutlineGoldButton("Bayar nanti, lihat detail order", { onNotPending(orderId) }, Modifier.fillMaxWidth(), height = 40.dp, fontSize = 12)
            }
        }
    }
}
