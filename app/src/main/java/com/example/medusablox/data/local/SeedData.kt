package com.example.medusablox.data.local

import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.StoreRules
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Sample data loaded on first launch (and after "Reset database").
 * Orders here use sales_channel = "website" so they feed the Hall of Fame and
 * store stats, but don't show up in "Pesanan Saya".
 */
object SeedData {

    object Keys {
        const val PROMO_STATUS = "promo_discount_status"
        const val PROMO_NAME = "promo_discount_name"
        const val PROMO_TYPE = "promo_discount_type"
        const val PROMO_VALUE = "promo_discount_value"
        const val PROMO_MAX = "promo_discount_max"
        const val QRIS_STATUS = "payment_qris_status"
        const val BANK_STATUS = "payment_bank_status"
        const val BANK_NAME = "payment_bank_name"
        const val BANK_ACCOUNT = "payment_bank_account"
        const val BANK_HOLDER = "payment_bank_holder"
        const val BASE_ROBUX_SOLD = "stats_base_robux_sold"
        const val BASE_ORDERS = "stats_base_orders"
        const val RATING = "stats_rating"
    }

    fun settings(): List<SettingEntity> = listOf(
        SettingEntity(Keys.PROMO_STATUS, "active"),
        SettingEntity(Keys.PROMO_NAME, "Christmas Holiday Sale"),
        SettingEntity(Keys.PROMO_TYPE, "percentage"),
        SettingEntity(Keys.PROMO_VALUE, "5"),
        SettingEntity(Keys.PROMO_MAX, "50000"),
        SettingEntity(Keys.QRIS_STATUS, "on_sale"),
        SettingEntity(Keys.BANK_STATUS, "on_sale"),
        SettingEntity(Keys.BANK_NAME, "BCA"),
        SettingEntity(Keys.BANK_ACCOUNT, "8990567582"),
        SettingEntity(Keys.BANK_HOLDER, "Muhamad Alam Syah"),
        SettingEntity(Keys.BASE_ROBUX_SOLD, "2000000"),
        SettingEntity(Keys.BASE_ORDERS, "1578"),
        SettingEntity(Keys.RATING, "4.9"),
    )

    fun vouchers(now: Long): List<VoucherEntity> {
        val day = TimeUnit.DAYS.toMillis(1)
        return listOf(
            VoucherEntity(
                voucherCode = "NATAL10", type = "General", usnRoblox = null,
                percentage = 10.0, maxCap = 25_000, maxUsage = 100,
                startAt = now - 7 * day, endAt = now + 60 * day,
            ),
            VoucherEntity(
                voucherCode = "MEDUSA5", type = "Community", usnRoblox = null,
                percentage = 5.0, maxCap = 10_000, maxUsage = 0,
                startAt = null, endAt = null,
            ),
            VoucherEntity(
                voucherCode = "VIPREXXY", type = "User", usnRoblox = "rexxyplays",
                percentage = 15.0, maxCap = 50_000, maxUsage = 1,
                startAt = now - day, endAt = now + 30 * day,
            ),
            VoucherEntity(
                voucherCode = "EXPIRED20", type = "General", usnRoblox = null,
                percentage = 20.0, maxCap = 50_000, maxUsage = 10,
                startAt = now - 30 * day, endAt = now - day,
            ),
        )
    }

    data class SeedBuyer(val username: String, val robloxId: Long, val orders: List<Pair<OrderMethod, Long>>)

    val buyers = listOf(
        SeedBuyer("rexxyplays", 1_938_422, listOf(OrderMethod.GROUP_FUND to 25_000L, OrderMethod.GAMEPASS to 10_000L, OrderMethod.GROUP_FUND to 7_500L)),
        SeedBuyer("nanabloxx", 2_210_874, listOf(OrderMethod.GAMEPASS to 20_000L, OrderMethod.GROUP_FUND to 11_000L)),
        SeedBuyer("kyrozen", 3_107_553, listOf(OrderMethod.GAMEPASS to 10_000L, OrderMethod.GAMEPASS to 8_000L)),
        SeedBuyer("blixie_rbx", 4_482_019, listOf(OrderMethod.GROUP_FUND to 5_000L, OrderMethod.GAMEPASS to 1_000L)),
    )

    fun ordersFor(customerId: Long, buyer: SeedBuyer, buyerIndex: Int, now: Long): List<OrderEntity> {
        val day = TimeUnit.DAYS.toMillis(1)
        return buyer.orders.mapIndexed { i, (method, amount) ->
            val createdAt = now - (buyerIndex * 3 + i + 2) * day
            OrderEntity(
                orderNumber = String.format(Locale.ROOT, "ORD-SEED%02d%02d", buyerIndex, i),
                salesChannel = StoreRules.SALES_CHANNEL_WEBSITE,
                customerId = customerId,
                method = method.key,
                gamepassId = null,
                amount = amount,
                ratePerRobux = method.ratePerRobux,
                voucherId = null,
                promoDiscount = 0,
                voucherDiscount = 0,
                paymentMethod = "qris",
                adminFee = 0,
                totalPrice = amount * method.ratePerRobux,
                status = "done",
                createdAt = createdAt,
                updatedAt = createdAt,
            )
        }
    }
}
