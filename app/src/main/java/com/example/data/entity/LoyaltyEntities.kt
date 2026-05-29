package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val name: String,
    val role: String, // "customer" or "manager"
    val pinCode: String = "1234",
    val stampCount: Int = 0, // 0 to 8
    val spentProgress: Double = 0.0, // 0.0 to 250.0 (progress to next stamp)
    val discountBalance: Double = 0.0, // accumulated discount rupees
    val isTwoFactorEnabled: Boolean = false,
    val isDarkModeEnabled: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val profilePictureUrl: String? = null,
    val completedCardCount: Int = 1,
    val cardSerialNumber: String = "01",
    val firstStampDate: Long? = null
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val amount: Double,
    val stampBefore: Int,
    val stampAfter: Int,
    val discountApplied: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val transactionHash: String, // Secure transaction fingerprint (SHA256 mock/encrypted)
    val status: String, // "COMPLETED", "REFUNDED"
    val category: String, // "PURCHASE", "REDEMPTION"
    val notes: String = ""
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String // "STAMP_EARNED", "DISCOUNT_REDEEMED", "EXPIRY_WARNING", "PROMOTION"
)
