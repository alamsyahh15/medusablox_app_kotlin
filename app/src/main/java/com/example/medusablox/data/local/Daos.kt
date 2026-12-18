package com.example.medusablox.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE LOWER(usn_roblox) = LOWER(:username) LIMIT 1")
    suspend fun findByUsername(username: String): CustomerEntity?

    @Insert
    suspend fun insert(customer: CustomerEntity): Long

    @Insert
    suspend fun insertAll(customers: List<CustomerEntity>): List<Long>

    @Query("UPDATE customers SET email = :email, roblox_user_id = COALESCE(:robloxUserId, roblox_user_id) WHERE id = :id")
    suspend fun updateContact(id: Long, email: String, robloxUserId: Long?)
}

@Dao
interface VoucherDao {
    @Query("SELECT * FROM vouchers WHERE UPPER(voucher_code) = UPPER(:code) LIMIT 1")
    suspend fun findByCode(code: String): VoucherEntity?

    @Query("SELECT * FROM vouchers WHERE id = :id")
    suspend fun findById(id: Long): VoucherEntity?

    @Insert
    suspend fun insertAll(vouchers: List<VoucherEntity>)
}

@Dao
interface OrderDao {
    @Insert
    suspend fun insert(order: OrderEntity): Long

    @Insert
    suspend fun insertAll(orders: List<OrderEntity>)

    @Query("SELECT COUNT(*) FROM orders WHERE order_number = :orderNumber")
    suspend fun countByNumber(orderNumber: String): Int

    @Query("SELECT id FROM orders WHERE UPPER(order_number) = UPPER(:orderNumber) LIMIT 1")
    suspend fun findIdByNumber(orderNumber: String): Long?

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getById(id: Long): OrderEntity?

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    fun observeById(id: Long): Flow<OrderWithRelations?>

    @Transaction
    @Query("SELECT * FROM orders WHERE sales_channel = :salesChannel ORDER BY created_at DESC")
    fun observeByChannel(salesChannel: String): Flow<List<OrderWithRelations>>

    @Query("UPDATE orders SET status = :status, updated_at = :now WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, now: Long)

    @Query(
        "UPDATE orders SET status = 'paid', payment_method = :paymentMethod, admin_fee = :adminFee, " +
            "updated_at = :now WHERE id = :id AND status = 'pending'"
    )
    suspend fun markPaid(id: Long, paymentMethod: String, adminFee: Long, now: Long): Int

    @Query(
        "SELECT COALESCE(SUM(amount), 0) AS robuxSold, COUNT(*) AS totalOrders " +
            "FROM orders WHERE status = 'done'"
    )
    fun observeStats(): Flow<StatsRow>

    @Query(
        "SELECT c.usn_roblox AS username, SUM(o.amount) AS totalRobux " +
            "FROM orders o JOIN customers c ON c.id = o.customer_id " +
            "WHERE o.status = 'done' GROUP BY c.id ORDER BY totalRobux DESC LIMIT :limit"
    )
    fun observeLeaderboard(limit: Int): Flow<List<LeaderboardRow>>

    /** Slots taken: paid/done orders, plus pending orders still inside the hold window. */
    @Query(
        "SELECT COUNT(*) FROM orders WHERE voucher_id = :voucherId AND id != :excludeOrderId " +
            "AND (status IN ('paid', 'done') OR (status = 'pending' AND created_at >= :holdSince))"
    )
    suspend fun countActiveVoucherUsage(voucherId: Long, holdSince: Long, excludeOrderId: Long = -1): Int

    @Query(
        "SELECT COUNT(*) FROM orders WHERE voucher_id = :voucherId AND status IN ('paid', 'done') " +
            "AND id != :excludeOrderId"
    )
    suspend fun countPaidVoucherUsage(voucherId: Long, excludeOrderId: Long = -1): Int

    @Query(
        "SELECT COUNT(*) FROM orders o JOIN customers c ON c.id = o.customer_id " +
            "WHERE o.voucher_id = :voucherId AND LOWER(c.usn_roblox) = LOWER(:username) " +
            "AND (o.status IN ('paid', 'done') OR (o.status = 'pending' AND o.created_at >= :holdSince))"
    )
    suspend fun countVoucherUsageByUsername(voucherId: Long, username: String, holdSince: Long): Int
}

@Dao
interface PaymentProofDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(proof: PaymentProofEntity)

    @Query("SELECT * FROM payment_proofs WHERE order_id = :orderId LIMIT 1")
    suspend fun findByOrder(orderId: Long): PaymentProofEntity?
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings")
    fun observeAll(): Flow<List<SettingEntity>>

    @Query("SELECT * FROM settings")
    suspend fun getAll(): List<SettingEntity>

    @Query("SELECT COUNT(*) FROM settings")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(settings: List<SettingEntity>)
}
