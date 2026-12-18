package com.example.medusablox.ui.screens.support

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.medusablox.R
import com.example.medusablox.data.StoreRepository
import com.example.medusablox.domain.StoreSettings
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.Badge
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.GoldDivider
import com.example.medusablox.ui.components.InnerCard
import com.example.medusablox.ui.components.TitleTopBar
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Emerald500
import com.example.medusablox.ui.theme.EmeraldSoft
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.GoldPale
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.PineCard
import com.example.medusablox.ui.theme.PineCard3
import com.example.medusablox.ui.theme.Rose400
import com.example.medusablox.ui.theme.RoseSoft
import com.example.medusablox.util.StoreContact
import com.example.medusablox.util.openUrl
import com.example.medusablox.util.sendEmail
import com.example.medusablox.util.toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SupportViewModel(private val repository: StoreRepository) : ViewModel() {
    val settings: StateFlow<StoreSettings> =
        repository.observeSettings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StoreSettings())

    private val _resetting = MutableStateFlow(false)
    val resetting: StateFlow<Boolean> = _resetting.asStateFlow()

    fun setPromo(active: Boolean) = viewModelScope.launch { repository.setPromoActive(active) }

    fun reset(onDone: () -> Unit) = viewModelScope.launch {
        _resetting.value = true
        try {
            repository.resetDatabase()
            onDone()
        } finally {
            _resetting.value = false
        }
    }
}

@Composable
fun SupportScreen() {
    val vm = appViewModel { SupportViewModel(it.repository) }
    val settings by vm.settings.collectAsStateWithLifecycle()
    val resetting by vm.resetting.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }

    ChristmasBackground {
        Column(Modifier.fillMaxSize()) {
            TitleTopBar("Bantuan 💬", "Tim MedusaBlox siap bantu 24/7")
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Eyebrow("Contact Support", color = Gold)
                ContactRow(
                    icon = { Text("💬", fontSize = 18.sp) },
                    title = "WhatsApp",
                    subtitle = StoreContact.SUPPORT_WA_FORMATTED,
                    titleColor = EmeraldSoft,
                    border = Emerald400.copy(alpha = 0.25f),
                    background = PineCard3,
                ) { context.openUrl(StoreContact.whatsAppUrl()) }
                ContactRow(
                    icon = { Text("✉️", fontSize = 18.sp) },
                    title = "Email",
                    subtitle = StoreContact.SUPPORT_EMAIL,
                    titleColor = GoldPale,
                    border = Gold.copy(alpha = 0.2f),
                    background = PineCard3,
                ) { context.sendEmail(StoreContact.SUPPORT_EMAIL) }
                ContactRow(
                    icon = {
                        Image(painterResource(R.drawable.ic_discord), contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    title = "Discord Community",
                    subtitle = "Event & giveaway rutin",
                    titleColor = RoseSoft,
                    border = Rose400.copy(alpha = 0.25f),
                    background = Color(0xCC200D12),
                ) { context.openUrl(StoreContact.DISCORD_URL) }

                Spacer(Modifier.height(8.dp))
                Eyebrow("🛠 Developer Tools (PoC)", color = Gold)
                InnerCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Promo ${settings.promo?.name ?: "Holiday Sale"}", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("settings.promo_discount_status", color = Muted2, fontSize = 11.sp)
                        }
                        Switch(
                            checked = settings.promoActive,
                            onCheckedChange = vm::setPromo,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFECFDF5),
                                checkedTrackColor = Emerald500.copy(alpha = 0.6f),
                                checkedBorderColor = Emerald400,
                                uncheckedThumbColor = Muted,
                                uncheckedTrackColor = PineCard,
                                uncheckedBorderColor = Muted2,
                            ),
                        )
                    }
                    GoldDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Reset database lokal", color = Cream, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Hapus semua order & isi ulang data contoh", color = Muted2, fontSize = 11.sp)
                        }
                        TextButton(onClick = { confirmReset = true }, enabled = !resetting) {
                            Badge(if (resetting) "Mereset…" else "Reset", Tone.ROSE, fontSize = 12.sp)
                        }
                    }
                }
                InnerCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Eyebrow("Voucher contoh")
                    Text(
                        "NATAL10: 10%, maks Rp 25.000\nMEDUSA5: 5% (Community, tanpa batas)\nVIPREXXY: 15%, khusus username rexxyplays\nEXPIRED20: sudah kedaluwarsa",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }

                Text(
                    "🎄 Merry Christmas & Happy Holidays, Robloxians! ❄️\nv0.1.0-poc · Room (SQLite) v1",
                    color = Muted2,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                )
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = PineCard,
            title = { Text("Reset database?") },
            text = { Text("Semua pesanan yang dibuat di aplikasi dan bukti pembayaran akan dihapus, lalu data contoh dimuat ulang.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    vm.reset { context.toast("Database direset") }
                }) { Text("Reset", color = RoseSoft) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Batal", color = Gold) } },
        )
    }
}

@Composable
private fun ContactRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    titleColor: Color,
    border: Color,
    background: Color,
    onClick: () -> Unit,
) {
    InnerCard(
        Modifier.fillMaxWidth(),
        borderColor = border,
        background = background,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            icon()
            Column(Modifier.weight(1f)) {
                Text(title, color = titleColor, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                Text(subtitle, color = Muted2, fontSize = 11.5.sp)
            }
            Text("↗", color = Muted2, fontSize = 14.sp)
        }
    }
}
