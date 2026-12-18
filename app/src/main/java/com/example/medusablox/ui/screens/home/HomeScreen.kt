package com.example.medusablox.ui.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.medusablox.domain.LeaderboardEntry
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.Promo
import com.example.medusablox.domain.StoreRules
import com.example.medusablox.domain.StoreStats
import com.example.medusablox.ui.common.appViewModel
import com.example.medusablox.ui.components.Badge
import com.example.medusablox.ui.components.BrandTopBar
import com.example.medusablox.ui.components.ChoiceChips
import com.example.medusablox.ui.components.ChristmasBackground
import com.example.medusablox.ui.components.CtaButton
import com.example.medusablox.ui.components.Eyebrow
import com.example.medusablox.ui.components.IconTile
import com.example.medusablox.ui.components.InitialsAvatar
import com.example.medusablox.ui.components.MbCard
import com.example.medusablox.ui.components.OutlineGoldButton
import com.example.medusablox.ui.components.PillShape
import com.example.medusablox.ui.components.SectionHeader
import com.example.medusablox.ui.components.Segmented
import com.example.medusablox.ui.components.Tone
import com.example.medusablox.ui.components.methodBrush
import com.example.medusablox.ui.components.toTone
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Emerald400
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.GoldPale
import com.example.medusablox.ui.theme.GoldTextBrush
import com.example.medusablox.ui.theme.Muted
import com.example.medusablox.ui.theme.Muted2
import com.example.medusablox.ui.theme.OutlineSoft
import com.example.medusablox.ui.theme.PineCard2
import com.example.medusablox.ui.theme.Rose400
import com.example.medusablox.util.StoreContact
import com.example.medusablox.util.grouped
import com.example.medusablox.util.openUrl
import com.example.medusablox.util.rupiah
import com.example.medusablox.util.rupiahShort
import com.example.medusablox.util.robuxShort

private data class PricePackage(val amount: Long, val caption: String, val highlight: Boolean)

private val groupFundPackages = listOf(
    PricePackage(1_000, "❄️ Frosty Instant", false),
    PricePackage(2_000, "🛷 Sleigh Value", false),
    PricePackage(5_000, "🎄 Santa's Favorite", true),
    PricePackage(10_000, "🎁 North Pole Vault", false),
)

private val gamepassPackages = listOf(
    PricePackage(1_000, "🍬 Candy Cane Deal", false),
    PricePackage(2_000, "🔔 Jingle Saver", false),
    PricePackage(5_000, "⭐ Christmas Star Pick", true),
    PricePackage(10_000, "☃️ Winter Stock", false),
)

private val journey = listOf(
    Triple("01", "Pilih Metode", "Group Fund (Instan) atau Gamepass (Hemat)."),
    Triple("02", "Isi Akun & Nominal", "Avatar diverifikasi otomatis."),
    Triple("03", "Bayar & Selesai", "Scan QRIS, upload bukti, langsung diproses."),
)

private data class Feature(val emoji: String, val title: String, val desc: String)

private val features = listOf(
    Feature("🛡️", "Aman & 100% Legal", "Bebas scam dan risiko banned dengan alur transaksi terenkripsi."),
    Feature("⚡", "Pengiriman Cepat", "Group Fund diproses instan, langsung masuk ke akun Roblox-mu."),
    Feature("🎧", "Support 24/7", "Ada kendala order? Tim MedusaBlox siap bantu kapan saja."),
    Feature("👥", "Komunitas Aktif", "Gabung ribuan Robloxian di Discord untuk event & giveaway rutin."),
)

private val payments = listOf("🏦" to "Bank Transfer", "▦" to "QRIS Instan", "👛" to "E-Wallet (Dana/OVO/Gopay)")

@Composable
fun HomeScreen(
    onCheckOrder: () -> Unit,
    onBuyRobux: () -> Unit,
    onCheckout: (OrderMethod, Long) -> Unit,
) {
    val vm = appViewModel { HomeViewModel(it) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ChristmasBackground {
        Column(Modifier.fillMaxSize()) {
            BrandTopBar(onCheckOrder = onCheckOrder)
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // ---------------- hero
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.settings.activePromo?.let { promo ->
                            PromoChip(promo, onClick = vm::showPromoDialog)
                        }
                        Text(
                            buildAnnotatedString {
                                append("Merry Robux Deals! Hemat, Cepat & Aman di ")
                                withStyle(SpanStyle(brush = GoldTextBrush)) { append(StoreContact.TITLE) }
                                append(" 🎄")
                            },
                            fontSize = 27.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Cream,
                        )
                        Text(
                            "Stok Robux legal, aman, dan proses cepat untuk kado Natal Roblox-mu.",
                            color = Muted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CtaButton("🎁 Beli Robux →", onBuyRobux, Modifier.weight(1f), shape = PillShape, height = 46.dp)
                            OutlineGoldButton(
                                "Join Discord",
                                onClick = { context.openUrl(StoreContact.DISCORD_URL) },
                                modifier = Modifier.weight(0.8f),
                                shape = PillShape,
                            )
                        }
                    }
                }
                item { StatsRow(state.stats) }
                item {
                    QuickCalculator(
                        state = state.calculator,
                        onMethod = vm::setCalculatorMethod,
                        onAmount = vm::setCalculatorAmount,
                        onCheckout = { onCheckout(state.calculator.method, state.calculator.amount) },
                    )
                }
                item { JourneyCard() }

                // ---------------- price list
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 10.dp)) {
                        SectionHeader(
                            pill = "🍬 Christmas Price List",
                            title = "Daftar Paket Robux Spesial Natal 🎄",
                            subtitle = "Group fund untuk pengiriman secepat kilat, gamepass untuk harga super hemat!",
                            tone = Tone.ROSE,
                        )
                        Segmented(
                            items = OrderMethod.entries,
                            selected = state.priceListMethod,
                            onSelect = vm::setPriceListMethod,
                            title = { "${it.label} · ${if (it == OrderMethod.GROUP_FUND) "Instant" else "Hemat"}" },
                            activeBrush = ::methodBrush,
                        )
                    }
                }
                val packages = if (state.priceListMethod == OrderMethod.GROUP_FUND) groupFundPackages else gamepassPackages
                packages.forEach { pkg ->
                    item(key = "${state.priceListMethod}-${pkg.amount}") {
                        PackageRow(pkg, state.priceListMethod) { onCheckout(state.priceListMethod, pkg.amount) }
                    }
                }

                // ---------------- hall of fame
                item {
                    SectionHeader(
                        pill = "👑 Holiday Hall of Fame",
                        title = "Top 3 Buyer Robux Terbanyak 🎅",
                        subtitle = "Para Robloxian paling meriah yang mengumpulkan Robux terbanyak musim Natal ini.",
                    )
                }
                if (state.leaderboard.isEmpty()) {
                    item {
                        MbCard(Modifier.fillMaxWidth()) {
                            Text("Belum ada data pembeli di Holiday Hall of Fame.", color = Muted, fontSize = 13.sp)
                        }
                    }
                }
                state.leaderboard.forEach { entry ->
                    item(key = "lb-${entry.rank}") { LeaderboardCard(entry) }
                }

                // ---------------- features
                item {
                    SectionHeader(pill = "🔔 Keunggulan MedusaBlox", title = "Kenapa Robloxian Memilih MedusaBlox? 🎄")
                }
                features.chunked(2).forEachIndexed { rowIndex, pair ->
                    item(key = "feat-$rowIndex") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEachIndexed { i, feature ->
                                FeatureCard(feature, gold = (rowIndex * 2 + i) % 2 == 1, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // ---------------- payments + footer
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Eyebrow("Pembayaran Mudah & Lengkap", color = Gold)
                        Text("Metode Pembayaran yang Didukung", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Cream)
                        payments.forEach { (icon, label) ->
                            MbCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(icon, fontSize = 17.sp, color = Gold)
                                    Text(label, fontWeight = FontWeight.Bold, color = Cream, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("🎄 Merry Christmas & Happy Holidays, Robloxians! ❄️", color = Gold.copy(alpha = 0.8f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                        Text("© 2026 MedusaBlox. All rights reserved.", color = Muted2, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    if (state.showPromoDialog) {
        state.settings.activePromo?.let { promo ->
            PromoDialog(
                promo = promo,
                onClaim = {
                    vm.dismissPromoDialog()
                    onBuyRobux()
                },
                onDismiss = vm::dismissPromoDialog,
            )
        }
    }
}

fun Promo.discountLabel(): String =
    if (isPercentage) "DISKON ${value.toLong()}%" else "DISKON ${value.toLong().rupiah()}"

@Composable
private fun PromoChip(promo: Promo, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(PillShape)
            .background(Brush.horizontalGradient(listOf(Color(0xCC7F1D1D), Color(0xBF9F1239), Color(0xB378350F))))
            .border(1.dp, Gold.copy(alpha = 0.4f), PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("✨", fontSize = 11.sp)
        Text(
            buildAnnotatedString {
                append("${promo.name}: ")
                withStyle(SpanStyle(color = Color.White, textDecoration = TextDecoration.Underline)) { append(promo.discountLabel()) }
            },
            color = GoldPale,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1,
        )
        Text("Klaim →", color = GoldPale, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AnimatedNumber(value: Long, suffix: String = "", modifier: Modifier = Modifier) {
    var target by remember { mutableIntStateOf(0) }
    LaunchedEffect(value) { target = value.toInt() }
    val shown by animateIntAsState(target, tween(1_200, easing = FastOutSlowInEasing), label = "count-up")
    Text(
        "${shown.toLong().grouped()}$suffix",
        modifier = modifier,
        color = Cream,
        fontSize = 17.sp,
        fontWeight = FontWeight.ExtraBold,
        maxLines = 1,
    )
}

@Composable
private fun StatsRow(stats: StoreStats?) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatTile("🎁", Tone.ROSE, "Robux Terjual", Modifier.weight(1f)) {
            AnimatedNumber((stats?.robuxSold ?: 0) / 1000, "K+")
        }
        StatTile("🌲", Tone.EMERALD, "Pesanan Selesai", Modifier.weight(1f)) {
            AnimatedNumber(stats?.totalOrders ?: 0)
        }
        StatTile("⭐", Tone.GOLD, "Rating Pembeli", Modifier.weight(1f)) {
            Text(stats?.rating ?: "4.9", color = Cream, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun StatTile(emoji: String, tone: Tone, label: String, modifier: Modifier, value: @Composable () -> Unit) {
    MbCard(modifier, shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        IconTile(emoji, tone, size = 30.dp)
        Spacer(Modifier.height(2.dp))
        value()
        Text(label, color = Muted2, fontSize = 10.5.sp, maxLines = 1)
    }
}

@Composable
private fun QuickCalculator(
    state: CalculatorState,
    onMethod: (OrderMethod) -> Unit,
    onAmount: (Long) -> Unit,
    onCheckout: () -> Unit,
) {
    MbCard(Modifier.fillMaxWidth(), borderColor = Gold.copy(alpha = 0.3f), verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Eyebrow("🧮 Quick Calculator", color = Gold)
            Badge("${state.tier.emoji} ${state.tier.name}", state.tier.tone.toTone())
        }
        Segmented(
            items = OrderMethod.entries,
            selected = state.method,
            onSelect = onMethod,
            title = { "${it.emoji} ${it.label}" },
            subtitle = { "Rp${it.ratePerRobux}/R$ · ${if (it == OrderMethod.GROUP_FUND) "Instan" else "Hemat"}" },
            activeBrush = ::methodBrush,
        )
        ChoiceChips(
            items = StoreRules.QUICK_PRESETS,
            selected = state.amount,
            label = { it.robuxShort() },
            onSelect = onAmount,
        )
        Text(state.tier.perk, color = Muted2, fontSize = 11.sp)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Eyebrow("Total · ${state.amount.grouped()} R$")
                Text(state.price.rupiah(), color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            CtaButton("Checkout →", onCheckout, shape = PillShape, height = 40.dp, fontSize = 13)
        }
    }
}

@Composable
private fun JourneyCard() {
    MbCard(Modifier.fillMaxWidth(), borderColor = Gold.copy(alpha = 0.15f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        journey.forEach { (step, title, desc) ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Gold.copy(alpha = 0.12f))
                        .border(1.dp, Gold.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                ) {
                    Text(step, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                }
                Column {
                    Text(title, color = Cream, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text(desc, color = Muted, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun PackageRow(pkg: PricePackage, method: OrderMethod, onClick: () -> Unit) {
    val price = pkg.amount * method.ratePerRobux
    val brush = when {
        !pkg.highlight -> null
        method == OrderMethod.GROUP_FUND -> Brush.horizontalGradient(listOf(Color(0x73881337), Color(0x1FFCD34D), Color.Transparent))
        else -> Brush.horizontalGradient(listOf(Color(0x73065F46), Color(0x1FFCD34D), Color.Transparent))
    }
    MbCard(
        Modifier.fillMaxWidth(),
        borderColor = if (pkg.highlight) Gold.copy(alpha = 0.45f) else OutlineSoft,
        background = PineCard2.copy(alpha = 0.78f),
        brush = brush,
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onClick,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${pkg.amount.robuxShort()} Robux", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text(pkg.caption, color = Muted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Eyebrow("Harga")
                Text(
                    price.rupiahShort(),
                    color = if (pkg.highlight) Gold else Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                )
            }
            Text("  →", color = Gold.copy(alpha = 0.6f), fontSize = 15.sp)
        }
    }
}

@Composable
private fun LeaderboardCard(entry: LeaderboardEntry) {
    val (border, brush) = when (entry.rank) {
        1 -> Gold.copy(alpha = 0.45f) to Brush.linearGradient(listOf(Color(0x2EFCD34D), Color(0xCC1A1810), Color(0xE60B1C16)))
        2 -> Emerald400.copy(alpha = 0.3f) to Brush.linearGradient(listOf(Color(0x2434D399), Color(0xCC0D231C), Color(0xE6071410)))
        else -> Rose400.copy(alpha = 0.3f) to Brush.linearGradient(listOf(Color(0x24F43F5E), Color(0xCC1D1014), Color(0xE6071410)))
    }
    MbCard(
        Modifier.fillMaxWidth(),
        borderColor = border,
        background = Color.Transparent,
        brush = brush,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            InitialsAvatar(entry.username, 44.dp)
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(entry.username.replaceFirstChar { it.uppercase() }, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp, maxLines = 1)
                Badge(if (entry.rank == 1) "👑 Top 1" else "🏅 Top ${entry.rank}", if (entry.rank == 1) Tone.GOLD else Tone.EMERALD)
            }
            Column(horizontalAlignment = Alignment.End) {
                Eyebrow("Total Koleksi")
                Text(entry.totalRobux.grouped(), color = Gold, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Text("Robux", color = Muted2, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FeatureCard(feature: Feature, gold: Boolean, modifier: Modifier) {
    MbCard(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        IconTile(feature.emoji, if (gold) Tone.GOLD else Tone.ROSE)
        Text(feature.title, color = Cream, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        Text(feature.desc, color = Muted, fontSize = 11.5.sp, lineHeight = 16.sp)
    }
}
