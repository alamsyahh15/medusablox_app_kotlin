package com.example.medusablox

import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.PriceCalculator
import com.example.medusablox.domain.Promo
import com.example.medusablox.domain.VoucherCheck
import com.example.medusablox.domain.WinterTiers
import org.junit.Assert.assertEquals
import org.junit.Test

class PriceCalculatorTest {

    private val promo5 = Promo("Christmas Holiday Sale", "percentage", 5.0, 50_000)

    @Test
    fun subtotal_uses_website_rates() {
        assertEquals(735_000, PriceCalculator.subtotal(OrderMethod.GROUP_FUND, 5_000))
        assertEquals(675_000, PriceCalculator.subtotal(OrderMethod.GAMEPASS, 5_000))
    }

    @Test
    fun promo_percentage_is_capped() {
        assertEquals(36_750, PriceCalculator.promoDiscount(735_000, promo5))
        // 5% of 1.470.000 = 73.500 -> capped at 50.000
        assertEquals(50_000, PriceCalculator.promoDiscount(1_470_000, promo5))
    }

    @Test
    fun promo_nominal_never_exceeds_subtotal() {
        val nominal = Promo("Flat", "nominal", 20_000.0, 0)
        assertEquals(20_000, PriceCalculator.promoDiscount(100_000, nominal))
        assertEquals(10_000, PriceCalculator.promoDiscount(10_000, nominal))
    }

    @Test
    fun breakdown_matches_design_example() {
        val voucher = VoucherCheck.Valid("NATAL10", 10.0, 25_000, 0)
        val price = PriceCalculator.breakdown(OrderMethod.GROUP_FUND, 5_000, promo5, voucher)
        assertEquals(735_000, price.subtotal)
        assertEquals(36_750, price.promoDiscount)
        assertEquals(25_000, price.voucherDiscount) // 10% of 698.250 capped at 25.000
        assertEquals(673_250, price.total)
        assertEquals(4_713, PriceCalculator.adminFee(price.total))
    }

    @Test
    fun voucher_without_cap_uses_full_percentage() {
        assertEquals(10_000, PriceCalculator.voucherDiscount(200_000, 5.0, 0))
    }

    @Test
    fun admin_fee_rounds_up() {
        assertEquals(0, PriceCalculator.adminFee(0))
        assertEquals(1, PriceCalculator.adminFee(100))
        assertEquals(1_029, PriceCalculator.adminFee(147_000))
    }

    @Test
    fun gamepass_price_covers_roblox_cut() {
        assertEquals(1_429, PriceCalculator.gamepassPrice(1_000))
        assertEquals(179, PriceCalculator.gamepassPrice(125))
    }

    @Test
    fun winter_tier_thresholds() {
        assertEquals("Snowflake Starter", WinterTiers.resolve(500).name)
        assertEquals("Reindeer Bundle", WinterTiers.resolve(1_000).name)
        assertEquals("Santa's Vault", WinterTiers.resolve(2_000).name)
        assertEquals("North Pole VIP", WinterTiers.resolve(10_000).name)
    }
}
