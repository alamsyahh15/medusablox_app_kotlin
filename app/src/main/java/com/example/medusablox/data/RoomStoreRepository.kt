package com.example.medusablox.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.medusablox.data.local.AppDatabase
import com.example.medusablox.data.local.CustomerEntity
import com.example.medusablox.data.local.OrderEntity
import com.example.medusablox.data.local.OrderWithRelations
import com.example.medusablox.data.local.PaymentProofEntity
import com.example.medusablox.data.local.SeedData
import com.example.medusablox.data.local.SeedData.Keys
import com.example.medusablox.data.local.SettingEntity
import com.example.medusablox.data.local.VoucherEntity
import com.example.medusablox.domain.LeaderboardEntry
import com.example.medusablox.domain.OrderDetails
import com.example.medusablox.domain.OrderDraft
import com.example.medusablox.domain.OrderException
import com.example.medusablox.domain.OrderMethod
import com.example.medusablox.domain.OrderStatus
import com.example.medusablox.domain.PaymentMethod
import com.example.medusablox.domain.PriceCalculator
import com.example.medusablox.domain.Promo
import com.example.medusablox.domain.StoreRules
import com.example.medusablox.domain.StoreSettings
import com.example.medusablox.domain.StoreStats
import com.example.medusablox.domain.VoucherCheck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

class RoomStoreRepository(
    context: Context,
    private val db: AppDatabase,
    private val clock: () -> Long = System::currentTimeMillis,
) : StoreRepository {

    private val appContext = context.applicationContext
    private val customerDao = db.customerDao()
    private val voucherDao = db.voucherDao()
    private val orderDao = db.orderDao()
    private val proofDao = db.paymentProofDao()
    private val settingDao = db.settingDao()

    private val proofDir: File get() = File(appContext.filesDir, "payment_proofs").apply { mkdirs() }
    private val random = SecureRandom()

    // ------------------------------------------------------------------ seed

    override suspend fun ensureSeeded() {
        if (settingDao.count() > 0) return
        seed()
    }

    override suspend fun resetDatabase() {
        withContext(Dispatchers.IO) {
            db.clearAllTables()
            proofDir.listFiles()?.forEach { it.delete() }
        }
        seed()
    }

    private suspend fun seed() {
        val now = clock()
        db.withTransaction {
            settingDao.upsert(SeedData.settings())
            voucherDao.insertAll(SeedData.vouchers(now))
            SeedData.buyers.forEachIndexed { index, buyer ->
                val customerId = customerDao.insert(
                    CustomerEntity(
                        usnRoblox = buyer.username,
                        robloxUserId = buyer.robloxId,
                        email = "${buyer.username}@example.com",
                        createdAt = now,
                    )
                )
                orderDao.insertAll(SeedData.ordersFor(customerId, buyer, index, now))
            }
        }
    }

    // ------------------------------------------------------------ observers

    override fun observeSettings(): Flow<StoreSettings> =
        settingDao.observeAll().map { rows -> rows.toStoreSettings() }

    override fun observeStats(): Flow<StoreStats> =
        combine(orderDao.observeStats(), observeSettings()) { row, settings ->
            StoreStats(
                robuxSold = settings.baseRobuxSold + row.robuxSold,
                totalOrders = settings.baseOrders + row.totalOrders,
                rating = settings.rating,
            )
        }

    override fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        orderDao.observeLeaderboard(limit = 3).map { rows ->
            rows.mapIndexed { i, row -> LeaderboardEntry(i + 1, row.username, row.totalRobux) }
        }

    override fun observeMyOrders(): Flow<List<OrderDetails>> =
        orderDao.observeByChannel(StoreRules.SALES_CHANNEL_APP).map { list -> list.map { it.toDetails() } }

    override fun observeOrder(orderId: Long): Flow<OrderDetails?> =
        orderDao.observeById(orderId).map { it?.toDetails() }

    override suspend fun findOrderIdByNumber(orderNumber: String): Long? =
        orderDao.findIdByNumber(orderNumber.trim())

    // -------------------------------------------------------------- voucher

    override suspend fun checkVoucher(code: String, username: String, basePrice: Long): VoucherCheck {
        val voucher = voucherDao.findByCode(code.trim())
            ?: return VoucherCheck.Invalid("Voucher tidak ditemukan")
        return validateVoucher(voucher, username, basePrice)
    }

    /** Same rules as App\Services\VoucherService::validateAndCalculate. */
    private suspend fun validateVoucher(
        voucher: VoucherEntity,
        username: String,
        basePrice: Long,
    ): VoucherCheck {
        val now = clock()
        if (voucher.startAt != null && now < voucher.startAt) {
            return VoucherCheck.Invalid("Voucher belum aktif")
        }
        if (voucher.endAt != null && now > voucher.endAt) {
            return VoucherCheck.Invalid("Voucher sudah kedaluwarsa")
        }
        val uname = username.trim().lowercase()
        if (voucher.type == "User") {
            val target = voucher.usnRoblox?.trim()?.lowercase().orEmpty()
            if (target.isEmpty() || uname != target) {
                return VoucherCheck.Invalid("Voucher tidak valid untuk pengguna ini")
            }
        }
        val holdSince = now - TimeUnit.MINUTES.toMillis(StoreRules.VOUCHER_HOLD_MINUTES)
        if (voucher.maxUsage > 0) {
            if (orderDao.countPaidVoucherUsage(voucher.id) >= voucher.maxUsage) {
                return VoucherCheck.Invalid("Kuota voucher sudah habis")
            }
            if (orderDao.countActiveVoucherUsage(voucher.id, holdSince) >= voucher.maxUsage) {
                return VoucherCheck.Invalid("Kuota voucher sedang penuh, coba lagi beberapa menit lagi")
            }
        }
        if (voucher.type != "Community" && uname.isNotEmpty() &&
            orderDao.countVoucherUsageByUsername(voucher.id, uname, holdSince) > 0
        ) {
            return VoucherCheck.Invalid("Voucher sudah digunakan atau sedang dalam pesanan aktif untuk akun ini")
        }
        return VoucherCheck.Valid(
            code = voucher.voucherCode,
            percentage = voucher.percentage,
            maxCap = voucher.maxCap,
            discount = PriceCalculator.voucherDiscount(basePrice, voucher.percentage, voucher.maxCap),
        )
    }

    // ---------------------------------------------------------------- order

    override suspend fun createOrder(draft: OrderDraft): Long {
        val username = draft.username.trim()
        val email = draft.email.trim()
        if (!StoreRules.USERNAME_REGEX.matches(username)) throw OrderException("Username Roblox tidak valid")
        if (email.isEmpty()) throw OrderException("Email wajib diisi")
        if (draft.amount < StoreRules.MIN_ROBUX) throw OrderException("Minimal ${StoreRules.MIN_ROBUX} Robux")
        if (draft.amount > StoreRules.MAX_ROBUX) throw OrderException("Maksimal ${StoreRules.MAX_ROBUX} Robux per order")
        if (draft.method == OrderMethod.GAMEPASS && draft.gamepassId.isNullOrBlank()) {
            throw OrderException("ID Gamepass wajib diisi")
        }

        return db.withTransaction {
            val settings = settingDao.getAll().toStoreSettings()
            val promo = settings.activePromo
            val subtotal = PriceCalculator.subtotal(draft.method, draft.amount)
            val promoDiscount = PriceCalculator.promoDiscount(subtotal, promo)

            var voucherId: Long? = null
            var voucherCheck: VoucherCheck.Valid? = null
            val code = draft.voucherCode?.trim().orEmpty()
            if (code.isNotEmpty()) {
                val voucher = voucherDao.findByCode(code) ?: throw OrderException("Voucher tidak ditemukan")
                when (val check = validateVoucher(voucher, username, subtotal - promoDiscount)) {
                    is VoucherCheck.Invalid -> throw OrderException(check.message)
                    is VoucherCheck.Valid -> {
                        voucherId = voucher.id
                        voucherCheck = check
                    }
                }
            }
            val price = PriceCalculator.breakdown(draft.method, draft.amount, promo, voucherCheck)

            val now = clock()
            val existing = customerDao.findByUsername(username)
            val customerId = if (existing != null) {
                customerDao.updateContact(existing.id, email, draft.robloxUserId)
                existing.id
            } else {
                customerDao.insert(
                    CustomerEntity(usnRoblox = username, robloxUserId = draft.robloxUserId, email = email, createdAt = now)
                )
            }

            orderDao.insert(
                OrderEntity(
                    orderNumber = generateOrderNumber(),
                    salesChannel = StoreRules.SALES_CHANNEL_APP,
                    customerId = customerId,
                    method = draft.method.key,
                    gamepassId = draft.gamepassId?.trim()?.takeIf { draft.method == OrderMethod.GAMEPASS },
                    amount = draft.amount,
                    ratePerRobux = draft.method.ratePerRobux,
                    voucherId = voucherId,
                    promoDiscount = price.promoDiscount,
                    voucherDiscount = price.voucherDiscount,
                    paymentMethod = null,
                    adminFee = 0,
                    totalPrice = price.total,
                    status = OrderStatus.PENDING.key,
                    createdAt = now,
                    updatedAt = now,
                )
            )
        }
    }

    private suspend fun generateOrderNumber(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        while (true) {
            val suffix = (1..8).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
            val candidate = "ORD-$suffix"
            if (orderDao.countByNumber(candidate) == 0) return candidate
        }
    }

    // -------------------------------------------------------------- payment

    override suspend fun savePaymentProof(orderId: Long, source: Uri) {
        val order = orderDao.getById(orderId) ?: throw OrderException("Order tidak ditemukan")
        if (order.status != OrderStatus.PENDING.key) throw OrderException("Order sudah tidak menunggu pembayaran")

        val target = File(proofDir, "${order.orderNumber}_${clock()}.jpg")
        withContext(Dispatchers.IO) {
            val input = appContext.contentResolver.openInputStream(source)
                ?: throw OrderException("Gambar tidak bisa dibaca")
            input.use { inp -> target.outputStream().use { out -> inp.copyTo(out) } }
        }
        val previous = proofDao.findByOrder(orderId)
        proofDao.upsert(
            PaymentProofEntity(
                id = previous?.id ?: 0,
                orderId = orderId,
                imagePath = target.absolutePath,
                uploadedAt = clock(),
            )
        )
        previous?.let { withContext(Dispatchers.IO) { File(it.imagePath).delete() } }
    }

    override suspend fun confirmPayment(orderId: Long, method: PaymentMethod) {
        db.withTransaction {
            val order = orderDao.getById(orderId) ?: throw OrderException("Order tidak ditemukan")
            if (order.status != OrderStatus.PENDING.key) throw OrderException("Order sudah tidak menunggu pembayaran")
            proofDao.findByOrder(orderId) ?: throw OrderException("Upload bukti pembayaran terlebih dahulu")

            // Like VoucherService::assertQuotaAvailableForPayment: paid slots must still be available.
            order.voucherId?.let { voucherId ->
                val voucher = db.voucherDao().findById(voucherId)
                if (voucher != null && voucher.maxUsage > 0 &&
                    orderDao.countPaidVoucherUsage(voucherId, excludeOrderId = orderId) >= voucher.maxUsage
                ) {
                    throw OrderException("Kuota voucher sudah habis. Silakan buat pesanan baru tanpa voucher.")
                }
            }

            val fee = PriceCalculator.adminFee(order.totalPrice)
            val updated = orderDao.markPaid(orderId, method.key, fee, clock())
            if (updated == 0) throw OrderException("Gagal memperbarui status order")
        }
    }

    override suspend fun updateStatus(orderId: Long, status: OrderStatus) {
        orderDao.updateStatus(orderId, status.key, clock())
    }

    override suspend fun setPromoActive(active: Boolean) {
        settingDao.upsert(listOf(SettingEntity(Keys.PROMO_STATUS, if (active) "active" else "inactive")))
    }

    // -------------------------------------------------------------- mapping

    private fun List<SettingEntity>.toStoreSettings(): StoreSettings {
        val map = associate { it.key to it.value }
        val status = map[Keys.PROMO_STATUS]
        return StoreSettings(
            promoActive = status == "active" || status == "on",
            promo = Promo(
                name = map[Keys.PROMO_NAME] ?: "Christmas Holiday Sale",
                type = map[Keys.PROMO_TYPE] ?: "percentage",
                value = map[Keys.PROMO_VALUE]?.toDoubleOrNull() ?: 0.0,
                maxDiscount = map[Keys.PROMO_MAX]?.toLongOrNull() ?: 0,
            ),
            qrisAvailable = map[Keys.QRIS_STATUS] != "out_of_stock",
            bankAvailable = map[Keys.BANK_STATUS] != "out_of_stock",
            bankName = map[Keys.BANK_NAME].orEmpty(),
            bankAccount = map[Keys.BANK_ACCOUNT].orEmpty(),
            bankHolder = map[Keys.BANK_HOLDER].orEmpty(),
            baseRobuxSold = map[Keys.BASE_ROBUX_SOLD]?.toLongOrNull() ?: 0,
            baseOrders = map[Keys.BASE_ORDERS]?.toLongOrNull() ?: 0,
            rating = map[Keys.RATING] ?: "4.9",
        )
    }

    private fun OrderWithRelations.toDetails(): OrderDetails = OrderDetails(
        id = order.id,
        orderNumber = order.orderNumber,
        method = OrderMethod.fromKey(order.method),
        status = OrderStatus.fromKey(order.status),
        username = customer.usnRoblox,
        email = customer.email,
        amount = order.amount,
        ratePerRobux = order.ratePerRobux,
        gamepassId = order.gamepassId,
        voucherCode = voucher?.voucherCode,
        promoDiscount = order.promoDiscount,
        voucherDiscount = order.voucherDiscount,
        totalPrice = order.totalPrice,
        paymentMethod = PaymentMethod.fromKey(order.paymentMethod),
        adminFee = order.adminFee,
        proofPath = proof?.imagePath,
        createdAt = order.createdAt,
        updatedAt = order.updatedAt,
    )
}
