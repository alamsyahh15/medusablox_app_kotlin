package com.example.medusablox.domain

import kotlin.math.roundToLong

data class PriceBreakdown(
    val subtotal: Long,
    val promoDiscount: Long,
    val voucherDiscount: Long,
) {
    val total: Long get() = (subtotal - promoDiscount - voucherDiscount).coerceAtLeast(0)
}

/**
 * Pricing rules ported from the website:
 *  - subtotal = amount × rate (Group Fund Rp147, Gamepass Rp135)
 *  - promo from settings (percentage with max cap, or nominal)
 *  - voucher percentage applied to the price after promo, capped by max_cap
 *  - payment admin fee 0.7% rounded up (lib/qris.ts calculateQrisAdminFee)
 */
object PriceCalculator {

    fun subtotal(method: OrderMethod, amount: Long): Long = amount.coerceAtLeast(0) * method.ratePerRobux

    fun promoDiscount(subtotal: Long, promo: Promo?): Long {
        if (promo == null || promo.value <= 0 || subtotal <= 0) return 0
        val raw = if (promo.isPercentage) {
            (subtotal * promo.value / 100.0).roundToLong()
        } else {
            promo.value.roundToLong()
        }
        val capped = if (promo.isPercentage && promo.maxDiscount > 0) minOf(raw, promo.maxDiscount) else raw
        return capped.coerceIn(0, subtotal)
    }

    fun voucherDiscount(basePrice: Long, percentage: Double, maxCap: Long): Long {
        if (basePrice <= 0 || percentage <= 0) return 0
        val raw = (basePrice * percentage / 100.0).roundToLong()
        val capped = if (maxCap > 0) minOf(raw, maxCap) else raw
        return capped.coerceIn(0, basePrice)
    }

    fun breakdown(
        method: OrderMethod,
        amount: Long,
        promo: Promo?,
        voucher: VoucherCheck.Valid?,
    ): PriceBreakdown {
        val subtotal = subtotal(method, amount)
        val promoDiscount = promoDiscount(subtotal, promo)
        val voucherDiscount = voucher?.let {
            voucherDiscount(subtotal - promoDiscount, it.percentage, it.maxCap)
        } ?: 0
        return PriceBreakdown(subtotal, promoDiscount, voucherDiscount)
    }

    /** ceil(nominal × 0.7%) */
    fun adminFee(nominal: Long): Long {
        if (nominal <= 0) return 0
        return (nominal * 7 + 999) / 1000
    }

    /** Price the customer must set on their Gamepass so they receive [amount] after Roblox's 30% cut. */
    fun gamepassPrice(amount: Long): Long {
        if (amount <= 0) return 0
        return (amount * 10 + 6) / 7
    }
}
