package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val phone: String,
    val password: String,
    val agentId: String,
    val rewardRate: Double = 3.5,
    val itokenBalance: Double = 0.0,
    val todayProfit: Double = 0.0,
    val totalProfit: Double = 0.0,
    val teamCount: Int = 0,
    val totalCommission: Double = 0.0,
    val todayDirectBuy: Double = 0.0,
    val todayDirectUsdt: Double = 0.0,
    val yesterdayCommission: Double = 0.0,
    val todayCommission: Double = 0.0,
    val minOrderSize: Int = 100,
    val maxOrderSize: Int = 10000,
    val autoSelling: Boolean = false,
    val savePassword: Boolean = true,
    val isLoggedIn: Boolean = false,
    val inviterCode: String = "",
    val inviteCodeSelf: String = "",
    val registeredUpiId: String = ""
)

@Entity(tableName = "market_orders")
data class MarketOrderEntity(
    @PrimaryKey val orderNo: String,
    val category: String, // "UPI_PLUS", "UPI", "USDT"
    val walletType: String, // "Wallet", "Paytm", "PhonePe", "Mobikwik", "Amazon", "USDT-TRC20"
    val priceInr: Double,
    val rewardLabel: String, // e.g., "Reward 3.5%+10"
    val rewardAmount: Double,
    val itokenTotal: Double,
    val usdtAmount: Double = 0.0,
    val status: String = "AVAILABLE", // "AVAILABLE", "COMPLETED", "CANCELLED"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_history")
data class OrderHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val orderNo: String,
    val orderType: String, // "BUY_INR", "BUY_CANCEL", "BUY_USDT", "SELL_UPI"
    val walletName: String,
    val priceInr: Double,
    val rewardAmount: Double,
    val itokenAmount: Double,
    val utrNumber: String,
    val status: String, // "Completed", "Cancelled", "Settled", "Milestone Bonus"
    val timestampText: String,
    val createdAt: Long = System.currentTimeMillis(),
    val appliedRateLabel: String = ""
)

@Entity(tableName = "upi_accounts")
data class UpiAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val partnerName: String, // "Amazon", "Phonepe", "Mobikwik", "Paytm"
    val upiId: String,
    val maskedPhone: String,
    val mode: String, // "BUY", "SELL"
    val isActive: Boolean = true,
    val dailyLimit: Int = 50000,
    val usedToday: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transfer_history")
data class TransferHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userPhone: String,
    val recipientAgentId: String,
    val amount: Double,
    val note: String,
    val timestampText: String,
    val createdAt: Long = System.currentTimeMillis()
)
