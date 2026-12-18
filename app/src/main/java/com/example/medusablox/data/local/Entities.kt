package com.example.medusablox.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/*
 * SQLite schema (Room). Column names follow the Laravel models
 * (App\Models\Transaction\Order, Customer, Master\Voucher, Setting).
 * Money is stored as whole rupiah (INTEGER).
 */

@Entity(
    tableName = "customers",
    indices = [Index(value = ["usn_roblox"], unique = true)],
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "usn_roblox") val usnRoblox: String,
    @ColumnInfo(name = "roblox_user_id") val robloxUserId: Long?,
    val email: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "vouchers",
    indices = [Index(value = ["voucher_code"], unique = true)],
)
data class VoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "voucher_code") val voucherCode: String,
    /** General | User | Community (same as VoucherRequest on the backend). */
    val type: String,
    @ColumnInfo(name = "usn_roblox") val usnRoblox: String?,
    val percentage: Double,
    @ColumnInfo(name = "max_cap") val maxCap: Long,
    /** 0 = unlimited */
    @ColumnInfo(name = "max_usage") val maxUsage: Int,
    @ColumnInfo(name = "start_at") val startAt: Long?,
    @ColumnInfo(name = "end_at") val endAt: Long?,
)

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = VoucherEntity::class,
            parentColumns = ["id"],
            childColumns = ["voucher_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["order_number"], unique = true),
        Index(value = ["customer_id"]),
        Index(value = ["voucher_id"]),
        Index(value = ["status"]),
    ],
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "order_number") val orderNumber: String,
    @ColumnInfo(name = "sales_channel") val salesChannel: String,
    @ColumnInfo(name = "customer_id") val customerId: Long,
    /** group_fund | gamepass */
    val method: String,
    @ColumnInfo(name = "gamepass_id") val gamepassId: String?,
    val amount: Long,
    @ColumnInfo(name = "rate_per_robux") val ratePerRobux: Long,
    @ColumnInfo(name = "voucher_id") val voucherId: Long?,
    @ColumnInfo(name = "promo_discount") val promoDiscount: Long,
    @ColumnInfo(name = "voucher_discount") val voucherDiscount: Long,
    /** qris | bank-transfer, set when the payment is submitted */
    @ColumnInfo(name = "payment_method") val paymentMethod: String?,
    @ColumnInfo(name = "admin_fee") val adminFee: Long,
    /** Price after promo & voucher, before admin fee */
    @ColumnInfo(name = "total_price") val totalPrice: Long,
    /** pending | paid | done | cancel */
    val status: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "payment_proofs",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["order_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["order_id"], unique = true)],
)
data class PaymentProofEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "order_id") val orderId: Long,
    /** Absolute path of the copied image in app-private storage. */
    @ColumnInfo(name = "image_path") val imagePath: String,
    @ColumnInfo(name = "uploaded_at") val uploadedAt: Long,
)

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)

/** Order joined with its customer, voucher and payment proof. */
data class OrderWithRelations(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "customer_id", entityColumn = "id")
    val customer: CustomerEntity,
    @Relation(parentColumn = "voucher_id", entityColumn = "id")
    val voucher: VoucherEntity?,
    @Relation(parentColumn = "id", entityColumn = "order_id")
    val proof: PaymentProofEntity?,
)

data class LeaderboardRow(
    val username: String,
    val totalRobux: Long,
)

data class StatsRow(
    val robuxSold: Long,
    val totalOrders: Long,
)
