package com.example.medusablox.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomerEntity::class,
        VoucherEntity::class,
        OrderEntity::class,
        PaymentProofEntity::class,
        SettingEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun voucherDao(): VoucherDao
    abstract fun orderDao(): OrderDao
    abstract fun paymentProofDao(): PaymentProofDao
    abstract fun settingDao(): SettingDao

    companion object {
        private const val DB_NAME = "medusablox.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, DB_NAME)
                // PoC: no migrations yet, schema changes simply recreate the local DB.
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
