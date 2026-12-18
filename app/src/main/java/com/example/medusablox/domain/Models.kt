package com.example.medusablox.domain

/**
 * Domain models for the MedusaBlox order flow.
 * Keys mirror the Laravel backend (orders.method, orders.status, ...) so the
 * Room implementation can later be swapped for an API-backed repository.
 */

enum class OrderMethod(
    val key: String,
    val label: String,
    val ratePerRobux: Long,
    val badge: String,
    val eta: String,
    val etaShort: String,
    val summary: String,
    val stepsHint: String,
    val emoji: String,
) {
    GROUP_FUND(
        key = "group_fund",
        label = "Group Fund",
        ratePerRobux = 147,
        badge = "PALING CEPAT",
        eta = "Instant – maks 6 jam",
        etaShort = "Instant",
        summary = "Robux dikirim langsung ke saldo akun melalui Group Fund resmi MedusaBlox.",
        stepsHint = "Syarat: akun sudah bergabung di Roblox Group MedusaBlox.",
        emoji = "⚡",
    ),
    GAMEPASS(
        key = "gamepass",
        label = "Gamepass",
        ratePerRobux = 135,
        badge = "PALING HEMAT",
        eta = "Estimasi 5 – 7 hari kerja",
        etaShort = "5–7 hari",
        summary = "Harga paling terjangkau, cocok untuk pembelian santai & hemat budget.",
        stepsHint = "Cukup pilih game & buat Gamepass sesuai panduan.",
        emoji = "🎮",
    );

    companion object {
        fun fromKey(key: String?): OrderMethod =
            entries.firstOrNull { it.key == key || it.name.equals(key, ignoreCase = true) } ?: GAMEPASS
    }
}

enum class OrderStatus(val key: String, val label: String) {
    PENDING("pending", "PENDING"),
    PAID("paid", "PAID"),
    DONE("done", "DONE"),
    CANCEL("cancel", "CANCEL");

    companion object {
        fun fromKey(key: String?): OrderStatus = entries.firstOrNull { it.key == key } ?: PENDING
    }
}

enum class PaymentMethod(val key: String, val label: String) {
    QRIS("qris", "QRIS"),
    BANK_TRANSFER("bank-transfer", "Transfer Bank");

    companion object {
        fun fromKey(key: String?): PaymentMethod? = entries.firstOrNull { it.key == key }
    }
}

object StoreRules {
    const val MIN_ROBUX = 125L
    const val MAX_ROBUX = 1_000_000L
    const val VOUCHER_HOLD_MINUTES = 15L
    const val SALES_CHANNEL_APP = "android"
    const val SALES_CHANNEL_WEBSITE = "website"
    val QUICK_PRESETS = listOf(500L, 1_000L, 2_000L, 5_000L, 10_000L)
    val USERNAME_REGEX = Regex("^[A-Za-z0-9_]{3,20}$")
}

enum class TierTone { GOLD, ROSE, EMERALD, SKY }

data class WinterTier(
    val name: String,
    val emoji: String,
    val minRobux: Long,
    val perk: String,
    val tone: TierTone,
)

object WinterTiers {
    val all = listOf(
        WinterTier("North Pole VIP", "👑", 5_000, "Prioritas antrean Elf & cocok untuk stok besar", TierTone.GOLD),
        WinterTier("Santa's Vault", "🎄", 2_000, "Paket favorit Natal, nilai maksimal", TierTone.ROSE),
        WinterTier("Reindeer Bundle", "🦌", 1_000, "Pilihan paling populer untuk belanja avatar", TierTone.EMERALD),
        WinterTier("Snowflake Starter", "❄️", 0, "Cepat, aman, & mulai dari nominal ringan", TierTone.SKY),
    )

    fun resolve(robux: Long): WinterTier = all.firstOrNull { robux >= it.minRobux } ?: all.last()
}

data class Promo(
    val name: String,
    /** "percentage" or "nominal", same as settings.promo_discount_type on the backend. */
    val type: String,
    val value: Double,
    val maxDiscount: Long,
) {
    val isPercentage: Boolean get() = type != "nominal"
}

data class StoreSettings(
    val promoActive: Boolean = false,
    val promo: Promo? = null,
    val qrisAvailable: Boolean = true,
    val bankAvailable: Boolean = true,
    val bankName: String = "",
    val bankAccount: String = "",
    val bankHolder: String = "",
    val baseRobuxSold: Long = 0,
    val baseOrders: Long = 0,
    val rating: String = "4.9",
) {
    /** Promo that should actually be applied at checkout. */
    val activePromo: Promo? get() = promo?.takeIf { promoActive && it.value > 0 }
}

data class StoreStats(val robuxSold: Long, val totalOrders: Long, val rating: String)

data class LeaderboardEntry(val rank: Int, val username: String, val totalRobux: Long)

data class OrderDraft(
    val method: OrderMethod,
    val username: String,
    val robloxUserId: Long?,
    val email: String,
    val amount: Long,
    val voucherCode: String?,
    val gamepassId: String?,
)

data class OrderDetails(
    val id: Long,
    val orderNumber: String,
    val method: OrderMethod,
    val status: OrderStatus,
    val username: String,
    val email: String,
    val amount: Long,
    val ratePerRobux: Long,
    val gamepassId: String?,
    val voucherCode: String?,
    val promoDiscount: Long,
    val voucherDiscount: Long,
    val totalPrice: Long,
    val paymentMethod: PaymentMethod?,
    val adminFee: Long,
    val proofPath: String?,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val subtotal: Long get() = amount * ratePerRobux
    val grandTotal: Long get() = totalPrice + adminFee
}

sealed interface VoucherCheck {
    data class Valid(
        val code: String,
        val percentage: Double,
        val maxCap: Long,
        val discount: Long,
    ) : VoucherCheck

    data class Invalid(val message: String) : VoucherCheck
}

class OrderException(message: String) : Exception(message)
