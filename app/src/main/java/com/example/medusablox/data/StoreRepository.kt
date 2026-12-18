package com.example.medusablox.data

import android.net.Uri
import com.example.medusablox.domain.LeaderboardEntry
import com.example.medusablox.domain.OrderDetails
import com.example.medusablox.domain.OrderDraft
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.domain.PaymentMethod
import com.example.medusablox.domain.StoreSettings
import com.example.medusablox.domain.StoreStats
import com.example.medusablox.domain.VoucherCheck
import kotlinx.coroutines.flow.Flow

/**
 * Single entry point for app data. The PoC implementation is [RoomStoreRepository]
 * (local SQLite). Connecting to the Laravel backend later means adding another
 * implementation of this interface. The UI layer does not change.
 */
interface StoreRepository {
    /** Inserts sample data when the database is empty. */
    suspend fun ensureSeeded()

    /** Deletes everything (incl. stored proof images) and inserts the sample data again. */
    suspend fun resetDatabase()

    fun observeSettings(): Flow<StoreSettings>
    fun observeStats(): Flow<StoreStats>
    fun observeLeaderboard(): Flow<List<LeaderboardEntry>>
    fun observeMyOrders(): Flow<List<OrderDetails>>
    fun observeOrder(orderId: Long): Flow<OrderDetails?>

    suspend fun findOrderIdByNumber(orderNumber: String): Long?

    /** Validates a voucher against [basePrice] (price after promo) for [username]. */
    suspend fun checkVoucher(code: String, username: String, basePrice: Long): VoucherCheck

    /**
     * Re-computes the price from the stored rules (never trusts UI totals),
     * creates/updates the customer and inserts a pending order.
     * @return the new order id
     * @throws com.example.medusablox.domain.OrderException on validation failure
     */
    suspend fun createOrder(draft: OrderDraft): Long

    /** Copies the picked image into app storage and links it to the order. */
    suspend fun savePaymentProof(orderId: Long, source: Uri)

    /** Marks a pending order as paid. Requires an uploaded proof. */
    suspend fun confirmPayment(orderId: Long, method: PaymentMethod)

    /** PoC only: simulates the admin changing an order status. */
    suspend fun updateStatus(orderId: Long, status: OrderStatus)

    suspend fun setPromoActive(active: Boolean)
}
