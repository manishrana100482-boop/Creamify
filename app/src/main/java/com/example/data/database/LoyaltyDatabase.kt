package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.UserDao
import com.example.data.dao.TransactionDao
import com.example.data.dao.NotificationDao
import com.example.data.entity.User
import com.example.data.entity.Transaction
import com.example.data.entity.AppNotification

@Database(
    entities = [User::class, Transaction::class, AppNotification::class],
    version = 7,
    exportSchema = false
)
abstract class LoyaltyDatabase : RoomDatabase() {
    abstract val userDao: UserDao
    abstract val transactionDao: TransactionDao
    abstract val notificationDao: NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: LoyaltyDatabase? = null

        fun getDatabase(context: Context): LoyaltyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LoyaltyDatabase::class.java,
                    "loyalty_database"
                )
                .fallbackToDestructiveMigration(true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
