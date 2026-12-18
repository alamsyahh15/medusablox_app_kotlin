package com.example.medusablox.ui.screens.order

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.StoreRules
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.BackTopBar
import com.example.medusablox.ui.components.Badge
import com.example.medusablox.ui.components.ChoiceChips
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.GhostButton
import com.example.medusablox.ui.components.GoldDivider
import com.example.medusablox.ui.components.HelperTone
import com.example.medusablox.ui.components.InfoBanner
import com.example.medusablox.ui.components.InitialsAvatar
import com.example.medusablox.ui.components.InnerCard
import com.example.medusablox.ui.components.KeyValueRow
import com.example.medusablox.ui.components.MbCard
import com.example.medusablox.ui.components.MbTextField
import com.example.medusablox.ui.components.OrderStepper
import com.example.medusablox.ui.components.OutlineGoldButton
import com.example.medusablox.ui.components.PillShape
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.components.TotalRow
import com.example.medusablox.ui.components.toTone
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Emerald500
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.OutlineSoft
import com.example.medusablox.util.StoreContact
import com.example.medusablox.util.copyToClipboard
import com.example.medusablox.util.grouped
import com.example.medusablox.util.openUrl
import com.example.medusablox.util.robuxShort
import com.example.medusablox.util.rupiah

@Composable
fun OrderFormScreen(
    method: OrderMethod,
    presetAmount: Long?,
    onExit: () -> Unit,
    onChangeMethod: () -> Unit,
    onOrderCreated: (Long) -> Unit,
) {
    val vm = appViewModel(key = "order-${method.key}-$presetAmount") { OrderFormViewModel(it.repository, method, presetAmount) }
    val state = vm.state

    LaunchedEffect(state.createdOrderId) {
        state.createdOrderId?.let {
            vm.consumeCreatedOrder()
            onOrderCreated(it)
        }
    }
    BackHandler { if (!vm.back()) onExit() }

    val isGroup = method == OrderMethod.GROUP_FUND
    val steps = listOf("Akun", if (isGroup) "Join Group" else "Gamepass", "Konfirmasi", "Bayar")

    ChristmasBackground {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            BackTopBar(
                title = method.label,
                subtitle = "${method.emoji} ${method.eta}",
                onBack = { if (!vm.back()) onExit() },
                titleBadge = { Badge("Rp ${method.ratePerRobux}/R$", if (isGroup) Tone.ROSE else Tone.EMERALD) },
                trailing = {
                    Text(
                        "Ganti",
                        color = Gold,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(PillShape)
                            .background(Gold.copy(alpha = 0.1f))
                            .border(1.dp, Gold.copy(alpha = 0.2f), PillShape)
                            .clickable(role = Role.Button, onClick = onChangeMethod)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                },
            )
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OrderStepper(steps, state.step.ordinal)
                MbCard(
                    Modifier.fillMaxWidth(),
                    borderColor = Gold.copy(alpha = 0.18f),
                    background = Color(0xEB091813),
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when (state.step) {
                        OrderStep.ACCOUNT -> AccountStep(state, vm)
                        OrderStep.SETUP -> if (isGroup) GroupFundStep(state, vm) else GamepassStep(state, vm)
                        OrderStep.CONFIRM -> ConfirmStep(state, vm)
                    }
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xF0040C0A))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                when (state.step) {
                    OrderStep.ACCOUNT -> CtaButton("Lanjut →", vm::next, Modifier.fillMaxWidth(), loading = state.voucher is VoucherUi.Checking)
                    OrderStep.SETUP -> CtaButton("Lanjut ke Konfirmasi →", vm::next, Modifier.fillMaxWidth(), enabled = state.setupValid)
                    OrderStep.CONFIRM -> CtaButton("🎁 Buat Pesanan", vm::next, Modifier.fillMaxWidth(), loading = state.submitting)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ step 1

@Composable
private fun AccountStep(state: OrderFormState, vm: OrderFormViewModel) {
    val showErr = state.showErrors
    MbTextField(
        value = state.username,
        onValueChange = vm::onUsernameChange,
        label = "Roblox Username",
        placeholder = "testusername",
        helper = if (showErr) state.usernameError else (state.lookup as? UsernameLookup.Invalid)?.message,
        helperTone = if (showErr && state.usernameError != null || state.lookup is UsernameLookup.Invalid) HelperTone.ERROR else HelperTone.NEUTRAL,
    )
    when (val lookup = state.lookup) {
        UsernameLookup.Loading -> InnerCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(Modifier.size(16.dp), color = Gold, strokeWidth = 2.dp)
                Text("Mencari profile…", color = Muted, fontSize = 12.5.sp)
            }
        }
        is UsernameLookup.Found -> InnerCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(lookup.username, 38.dp)
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    Text(lookup.username, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
                    Text("${lookup.displayName} · ID ${lookup.userId} · mock", color = Muted2, fontSize = 11.sp)
                }
                Badge("✓ Terverifikasi", Tone.EMERALD)
            }
        }
        else -> Unit
    }
    MbTextField(
        value = state.email,
        onValueChange = vm::onEmailChange,
        label = "Email",
        placeholder = "kamu@email.com",
        keyboardType = KeyboardType.Email,
        helper = if (showErr) state.emailError else "Notifikasi status order dikirim ke email ini",
        helperTone = if (showErr && state.emailError != null) HelperTone.ERROR else HelperTone.NEUTRAL,
    )
    MbTextField(
        value = state.amountText,
        onValueChange = vm::onAmountChange,
        label = "Jumlah Robux",
        placeholder = "Minimal ${StoreRules.MIN_ROBUX}",
        keyboardType = KeyboardType.Number,
        suffix = "R$",
        helper = state.amountError?.takeIf { showErr || state.amountText.isNotEmpty() },
        helperTone = if (state.amountError != null && (showErr || state.amountText.isNotEmpty())) HelperTone.ERROR else HelperTone.NEUTRAL,
    )
    ChoiceChips(
        items = StoreRules.QUICK_PRESETS,
        selected = state.amount,
        label = { it.robuxShort() },
        onSelect = vm::onPreset,
    )
    val voucherHelper: Pair<String?, HelperTone> = when (val v = state.voucher) {
        VoucherUi.None -> null to HelperTone.NEUTRAL
        VoucherUi.Checking -> "Mengecek voucher…" to HelperTone.NEUTRAL
        is VoucherUi.Valid -> "Voucher valid · ${v.check.percentage.toLong()}%" +
            (if (v.check.maxCap > 0) " · maks potongan ${v.check.maxCap.rupiah()}" else "") to HelperTone.SUCCESS
        is VoucherUi.Invalid -> v.message to HelperTone.ERROR
    }
    MbTextField(
        value = state.voucherCode,
        onValueChange = vm::onVoucherChange,
        label = "Kode Voucher",
        optionalHint = "(opsional)",
        placeholder = "NATAL10",
        capitalization = KeyboardCapitalization.Characters,
        imeAction = ImeAction.Done,
        onImeAction = vm::applyVoucher,
        helper = voucherHelper.first,
        helperTone = voucherHelper.second,
        trailing = if (state.voucherCode.isNotBlank() && state.voucher !is VoucherUi.Valid) {
            {
                Text(
                    "Pakai",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable(role = Role.Button, onClick = vm::applyVoucher)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        } else if (state.voucher is VoucherUi.Valid) {
            { Text("✓  ", color = Emerald, fontWeight = FontWeight.Black) }
        } else null,
    )
    InnerCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Badge("${state.tier.emoji} ${state.tier.name}", state.tier.tone.toTone())
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(state.breakdown.total.rupiah(), color = Gold, fontWeight = FontWeight.Black, fontSize = 16.sp)
                if (state.breakdown.total != state.breakdown.subtotal) {
                    Text(state.breakdown.subtotal.rupiah(), color = Muted2, fontSize = 11.sp, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ step 2

@Composable
private fun GroupFundStep(state: OrderFormState, vm: OrderFormViewModel) {
    val context = LocalContext.current
    Text("Join Roblox Group MedusaBlox", color = Cream, fontWeight = FontWeight.Black, fontSize = 16.sp)
    Text(
        "Robux Group Fund hanya bisa dikirim ke akun yang sudah menjadi member semua group di bawah ini.",
        color = Muted,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
    )
    MOCK_GROUPS.forEach { group ->
        val joined = group.id in state.joinedGroups
        InnerCard(
            Modifier.fillMaxWidth(),
            borderColor = if (joined) Emerald400.copy(alpha = 0.4f) else OutlineSoft,
            contentPadding = PaddingValues(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1F4D3F), Color(0xFF7F1D1D)))),
                    contentAlignment = Alignment.Center,
                ) { Text("🐍", fontSize = 17.sp) }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                ) {
                    Text(group.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("${group.members} · ID ${group.id}", color = Muted2, fontSize = 11.sp)
                }
                OutlineGoldButton("Buka", { context.openUrl(StoreContact.ROBLOX_COMMUNITIES_URL) }, height = 32.dp, fontSize = 11)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Checkbox) { vm.toggleGroup(group.id) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CheckBox(joined)
                Text("Saya sudah join group ini", color = if (joined) Emerald else Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    InfoBanner("PoC: status join group belum dicek ke Roblox API, cukup centang setelah join.")
}

@Composable
private fun CheckBox(checked: Boolean) {
    Box(
        Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(if (checked) Emerald500 else Color.Transparent)
            .border(1.dp, if (checked) Emerald400 else Muted2, RoundedCornerShape(5.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun GamepassStep(state: OrderFormState, vm: OrderFormViewModel) {
    val context = LocalContext.current
    MbCard(Modifier.fillMaxWidth(), borderColor = Gold.copy(alpha = 0.3f), contentPadding = PaddingValues(12.dp)) {
        Eyebrow("📋 Harga Gamepass yang harus dibuat", color = Gold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${state.requiredGamepassPrice.grouped()} R$", color = Gold, fontSize = 27.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            OutlineGoldButton(
                "Salin",
                { context.copyToClipboard("Harga gamepass", state.requiredGamepassPrice.toString()) },
                height = 32.dp,
                fontSize = 11,
            )
        }
        Text("Kamu terima ${state.amount.grouped()} R$ setelah potongan 30% Roblox.", color = Muted2, fontSize = 11.sp)
    }
    InnerCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        listOf(
            "Buka Roblox Creator Hub → pilih experience milikmu",
            "Monetization → Passes → Create a Pass",
            "Set harga ${state.requiredGamepassPrice.grouped()} R$ & aktifkan \"Item for Sale\"",
            "Tempel link / ID Gamepass di bawah",
        ).forEachIndexed { i, text ->
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Gold, fontWeight = FontWeight.Bold)) { append("${i + 1}. ") }
                    append(text)
                },
                color = Cream,
                fontSize = 12.5.sp,
            )
        }
        GhostButton("Buka Creator Hub ↗", { context.openUrl(StoreContact.ROBLOX_CREATOR_HUB_URL) }, color = Gold)
    }
    MbTextField(
        value = state.gamepassInput,
        onValueChange = vm::onGamepassInput,
        label = "Link atau ID Gamepass",
        placeholder = "https://www.roblox.com/game-pass/123456",
        keyboardType = KeyboardType.Uri,
        imeAction = ImeAction.Done,
        helper = when {
            state.gamepassId != null -> "ID terdeteksi: ${state.gamepassId}"
            state.gamepassInput.isNotBlank() || state.showErrors -> "Masukkan link gamepass atau ID angka"
            else -> null
        },
        helperTone = when {
            state.gamepassId != null -> HelperTone.SUCCESS
            state.gamepassInput.isNotBlank() || state.showErrors -> HelperTone.ERROR
            else -> HelperTone.NEUTRAL
        },
    )
    state.gamepassId?.let { id ->
        InnerCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF1F4D3F), Color(0xFF7F1D1D)))),
                    contentAlignment = Alignment.Center,
                ) { Text("🎟️", fontSize = 16.sp) }
                Column(Modifier.padding(start = 10.dp)) {
                    Text("Gamepass #$id", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("${state.requiredGamepassPrice.grouped()} R$ · For Sale ✓ (mock)", color = Muted2, fontSize = 11.sp)
                }
            }
        }
    }
}

// ------------------------------------------------------------------ step 3

@Composable
private fun ConfirmStep(state: OrderFormState, vm: OrderFormViewModel) {
    val lookup = state.lookup as? UsernameLookup.Found
    val price = state.breakdown
    InnerCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(state.username, 40.dp)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 10.dp)
            ) {
                Text(lookup?.username ?: state.username, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(state.email, color = Muted2, fontSize = 11.sp)
            }
            Badge("${state.tier.emoji} ${state.tier.name}", state.tier.tone.toTone())
        }
    }
    Column {
        KeyValueRow("Metode", state.method.label)
        KeyValueRow("Jumlah", "${state.amount.grouped()} R$")
        KeyValueRow("Rate", "Rp ${state.method.ratePerRobux} / R$")
        if (state.method == OrderMethod.GAMEPASS) KeyValueRow("Gamepass ID", state.gamepassId ?: "-")
        GoldDivider(Modifier.padding(vertical = 6.dp))
        KeyValueRow("Subtotal", price.subtotal.rupiah())
        if (price.promoDiscount > 0) {
            KeyValueRow("🎄 ${state.promo?.name ?: "Promo"}", "− ${price.promoDiscount.rupiah()}", valueColor = Emerald)
        }
        (state.voucher as? VoucherUi.Valid)?.let {
            KeyValueRow("🎟️ Voucher ${it.check.code}", "− ${price.voucherDiscount.rupiah()}", valueColor = Emerald)
        }
        GoldDivider(Modifier.padding(vertical = 6.dp))
        TotalRow("Total Bayar", price.total.rupiah())
    }
    if (state.voucher is VoucherUi.Valid) {
        InfoBanner("⏳ Voucher dikunci selama ${StoreRules.VOUCHER_HOLD_MINUTES} menit sambil menunggu pembayaran.")
    }
    InfoBanner("Biaya admin pembayaran 0,7% ditambahkan di langkah berikutnya.", tone = Tone.EMERALD)
    state.error?.let { InfoBanner("⚠️ $it", tone = Tone.ROSE) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        GhostButton("Ubah data akun", { vm.goToStep(OrderStep.ACCOUNT) })
    }
}

