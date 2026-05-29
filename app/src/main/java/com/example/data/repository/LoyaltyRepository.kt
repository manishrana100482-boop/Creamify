package com.example.data.repository

import com.example.data.dao.UserDao
import com.example.data.dao.TransactionDao
import com.example.data.dao.NotificationDao
import com.example.data.entity.User
import com.example.data.entity.Transaction
import com.example.data.entity.AppNotification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import kotlin.math.floor

class LoyaltyRepository(
    private val userDao: UserDao,
    private val transactionDao: TransactionDao,
    private val notificationDao: NotificationDao
) {
    private fun sanitizeUser(user: User?): User? {
        if (user == null) return null
        val serial = user.cardSerialNumber
        val sanitizedSerial = if (serial.contains("-")) {
            serial.substringAfterLast("-")
        } else {
            serial
        }
        return if (sanitizedSerial != serial) {
            user.copy(cardSerialNumber = sanitizedSerial)
        } else {
            user
        }
    }

    fun getUserByEmail(email: String): Flow<User?> = userDao.getUserByEmail(email).map { sanitizeUser(it) }
    suspend fun getUserByEmailSync(email: String): User? = sanitizeUser(userDao.getUserByEmailSync(email))
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    suspend fun updateUser(user: User) = userDao.updateUser(user)

    fun getAllCustomers(): Flow<List<User>> = userDao.getAllCustomers().map { list -> list.map { sanitizeUser(it)!! } }
    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers().map { list -> list.map { sanitizeUser(it)!! } }

    fun getTransactions(email: String): Flow<List<Transaction>> =
        transactionDao.getTransactionsForUser(email)

    fun getAllTransactions(): Flow<List<Transaction>> =
        transactionDao.getAllTransactions()

    fun getNotifications(email: String): Flow<List<AppNotification>> =
        notificationDao.getNotificationsForUser(email)

    suspend fun addNotification(notification: AppNotification) =
        notificationDao.insertNotification(notification)

    suspend fun markNotificationRead(id: Int) =
        notificationDao.markAsRead(id)

    /**
     * Helper to compute an encrypted SHA-256 hash for secure transaction validation.
     */
    private fun sha256(input: String): String {
        return try {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            bytes.joinToString("") { "%02x".format(it) }.take(32)
        } catch (e: Exception) {
            "enc_hash_sim_${input.hashCode()}"
        }
    }

    /**
     * Core business logic: Process a secure payment of [amount] rupees.
     * Computes the new stamp progress (1 stamp per 250 rupees) and checks
     * if the user qualifies for an 8-stamp reward cycle completion (250 rupees cashback).
     */
    suspend fun processPurchase(
        email: String,
        amount: Double,
        gatewayNotes: String = ""
    ): ProcessResult {
        val user = userDao.getUserByEmailSync(email) ?: return ProcessResult.Failure("User not found")

        val oldStamps = user.stampCount
        val oldProgress = user.spentProgress
        val totalNewProgress = oldProgress + amount

        val stampsEarned = floor(totalNewProgress / 250.0).toInt()
        val remainingProgress = totalNewProgress % 250.0

        var newStamps = oldStamps + stampsEarned
        var discountsGranted = 0
        
        // Wrap stamps around multiple of 8
        if (newStamps >= 8) {
            discountsGranted = newStamps / 8
            newStamps %= 8
        }

        val discountRupees = discountsGranted * 250.0
        val updatedDiscountBalance = user.discountBalance + discountRupees

        val nextCompletedCards = user.completedCardCount + discountsGranted
        val nextSerialNumber = if (discountsGranted > 0) {
            String.format("%02d", nextCompletedCards)
        } else {
            user.cardSerialNumber
        }

        val nextFirstStampDate = when {
            newStamps == 0 -> null
            oldStamps == 0 || user.firstStampDate == null -> System.currentTimeMillis()
            else -> user.firstStampDate
        }

        val updatedUser = user.copy(
            stampCount = newStamps,
            spentProgress = remainingProgress,
            discountBalance = updatedDiscountBalance,
            completedCardCount = nextCompletedCards,
            cardSerialNumber = nextSerialNumber,
            firstStampDate = nextFirstStampDate
        )

        userDao.updateUser(updatedUser)

        // Generate encrypted transaction fingerprint (hash of details + secret salt)
        val plainText = "$email|$amount|$oldStamps|$newStamps|$discountRupees|${System.currentTimeMillis()}|secure_salt"
        val txHash = "0x" + sha256(plainText).uppercase()

        val transaction = Transaction(
            userEmail = email,
            amount = amount,
            stampBefore = oldStamps,
            stampAfter = newStamps,
            discountApplied = discountRupees,
            transactionHash = txHash,
            status = "COMPLETED",
            category = "PURCHASE",
            notes = if (gatewayNotes.isEmpty()) "Payment processed via secure gateway" else gatewayNotes
        )
        transactionDao.insertTransaction(transaction)

        // Add notifications based on outcomes
        if (stampsEarned > 0) {
            notificationDao.insertNotification(
                AppNotification(
                    userEmail = email,
                    title = "Stamps Earned! 🪙",
                    body = "You earned $stampsEarned stamp(s) for spending \u20B9${String.format("%.2f", amount)}. You are now at $newStamps/8 stamps!",
                    type = "STAMP_EARNED"
                )
            )
        }

        if (discountsGranted > 0) {
            notificationDao.insertNotification(
                AppNotification(
                    userEmail = email,
                    title = "Reward Unlocked! ✨🎉",
                    body = "Congratulations! You completed all 8 stamps. A cashback discount of \u20B9${String.format("%.2f", discountRupees)} has been added to your balance!",
                    type = "DISCOUNT_REDEEMED"
                )
            )
        }

        return ProcessResult.Success(
            stampsEarned = stampsEarned,
            discountsCompleted = discountsGranted,
            newStampCount = newStamps,
            remainingProgress = remainingProgress,
            txHash = txHash
        )
    }

    /**
     * Redeem accumulated discount balance for a purchase discount.
     */
    suspend fun redeemDiscount(email: String, redeemAmount: Double): ProcessResult {
        val user = userDao.getUserByEmailSync(email) ?: return ProcessResult.Failure("User not found")
        if (user.discountBalance < redeemAmount) {
            return ProcessResult.Failure("Insufficient discount balance. Available: \u20B9${user.discountBalance}")
        }

        val updatedUser = user.copy(
            discountBalance = user.discountBalance - redeemAmount
        )
        userDao.updateUser(updatedUser)

        val txHash = "0x" + sha256("$email|REDEEM|$redeemAmount|${System.currentTimeMillis()}").uppercase()
        val transaction = Transaction(
            userEmail = email,
            amount = redeemAmount,
            stampBefore = user.stampCount,
            stampAfter = user.stampCount,
            discountApplied = -redeemAmount,
            transactionHash = txHash,
            status = "COMPLETED",
            category = "REDEMPTION",
            notes = "Redeemed cashback discount"
        )
        transactionDao.insertTransaction(transaction)

        notificationDao.insertNotification(
            AppNotification(
                userEmail = email,
                title = "Reward Redeemed 🛍️",
                body = "Successfully redeemed \u20B9${String.format("%.2f", redeemAmount)} discount from your balance.",
                type = "DISCOUNT_REDEEMED"
            )
        )

        return ProcessResult.Success(0, 0, user.stampCount, user.spentProgress, txHash)
    }

    /**
     * Seeds initial database with template accounts & sample history for immediate visual testing.
     */
    suspend fun seedDatabaseIfEmpty() {
        val existingCustomer = userDao.getUserByEmailSync("customer@gmail.com")
        if (existingCustomer == null) {
            // Seed Customer Account
            val nowMs = System.currentTimeMillis()
            userDao.insertUser(
                User(
                    email = "customer@gmail.com",
                    name = "Manish Rana",
                    role = "customer",
                    pinCode = "123456",
                    stampCount = 5,
                    spentProgress = 150.0,
                    discountBalance = 250.0,
                    isTwoFactorEnabled = false,
                    isDarkModeEnabled = false,
                    firstStampDate = nowMs - 86400000L * 10 // 10 days ago
                )
            )

            // Seed Manager Account
            userDao.insertUser(
                User(
                    email = "manager@gmail.com",
                    name = "Admin Owner",
                    role = "manager",
                    pinCode = "567890",
                    stampCount = 0,
                    spentProgress = 0.0,
                    discountBalance = 0.0,
                    isTwoFactorEnabled = true,
                    isDarkModeEnabled = false
                )
            )

            // Seed Admin Account
            userDao.insertUser(
                User(
                    email = "admin@gmail.com",
                    name = "Store Administrator",
                    role = "admin",
                    pinCode = "987654",
                    stampCount = 0,
                    spentProgress = 0.0,
                    discountBalance = 0.0,
                    isTwoFactorEnabled = true,
                    isDarkModeEnabled = false
                )
            )

            // Seed other generic customers for stats in dashboard
            userDao.insertUser(
                User(
                    email = "amit.sharma@gmail.com",
                    name = "Amit Sharma",
                    role = "customer",
                    pinCode = "111111",
                    stampCount = 7,
                    spentProgress = 180.0,
                    discountBalance = 0.0,
                    firstStampDate = nowMs - 86400000L * 15 // 15 days ago
                )
            )
            userDao.insertUser(
                User(
                    email = "priya.n@gmail.com",
                    name = "Priya Nair",
                    role = "customer",
                    pinCode = "222222",
                    stampCount = 2,
                    spentProgress = 50.0,
                    discountBalance = 500.0,
                    firstStampDate = nowMs - 86400000L * 3 // 3 days ago
                )
            )

            // Seed sample transaction history
            val now = System.currentTimeMillis()
            transactionDao.insertTransaction(
                Transaction(
                    userEmail = "customer@gmail.com",
                    amount = 500.0,
                    stampBefore = 3,
                    stampAfter = 5,
                    discountApplied = 0.0,
                    timestamp = now - 86400000 * 2,
                    transactionHash = "0x8F9C4A2D3C4E5B6A7F8E9D0C1B2A3F4E",
                    status = "COMPLETED",
                    category = "PURCHASE",
                    notes = "Monthly groceries - Secured Checkout"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    userEmail = "customer@gmail.com",
                    amount = 1000.0,
                    stampBefore = 3,
                    stampAfter = 3,
                    discountApplied = 250.0,
                    timestamp = now - 86400000 * 5,
                    transactionHash = "0x1A2B3C4D5E6F7A8B9C0D1E2F3A4B5C6D",
                    status = "COMPLETED",
                    category = "PURCHASE",
                    notes = "Completed 8-stamp loyalty card rewards received"
                )
            )
            transactionDao.insertTransaction(
                Transaction(
                    userEmail = "priya.n@gmail.com",
                    amount = 750.0,
                    stampBefore = 0,
                    stampAfter = 3,
                    discountApplied = 0.0,
                    timestamp = now - 86400000,
                    transactionHash = "0x0A997788EEFFAABBCCDD112233445566",
                    status = "COMPLETED",
                    category = "PURCHASE",
                    notes = "Apparel shopping"
                )
            )

            // Seed sample notifications
            notificationDao.insertNotification(
                AppNotification(
                    userEmail = "customer@gmail.com",
                    title = "Expiry Alert ⏰",
                    body = "Your loyalty card stamps will renew or expire on 2026-12-31. Spend \u20B9100.00 more to get your next stamp!",
                    type = "EXPIRY_WARNING",
                    timestamp = now - 3600000
                )
            )
        }
    }
}

sealed class ProcessResult {
    data class Success(
        val stampsEarned: Int,
        val discountsCompleted: Int,
        val newStampCount: Int,
        val remainingProgress: Double,
        val txHash: String
    ) : ProcessResult()
    data class Failure(val message: String) : ProcessResult()
}
