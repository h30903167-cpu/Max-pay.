package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        MarketOrderEntity::class,
        OrderHistoryEntity::class,
        UpiAccountEntity::class,
        TransferHistoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MaxPayDatabase : RoomDatabase() {
    abstract fun maxPayDao(): MaxPayDao

    companion object {
        @Volatile
        private var INSTANCE: MaxPayDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN registeredUpiId TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): MaxPayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MaxPayDatabase::class.java,
                    "maxpay_database"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
