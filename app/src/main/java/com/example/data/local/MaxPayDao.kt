package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MaxPayDao {

    @Query("SELECT * FROM user_accounts WHERE isLoggedIn = 1 LIMIT 1")
    fun observeLoggedInUser(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getLoggedInUser(): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE agentId = :agentId LIMIT 1")
    suspend fun getUserByAgentId(agentId: String): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun getUserCount(): Int

    @Query("DELETE FROM user_accounts WHERE phone = :phone")
    suspend fun deleteUserByPhone(phone: String)

    @Query("SELECT * FROM user_accounts ORDER BY isLoggedIn DESC LIMIT 1")
    suspend fun getLastSavedUser(): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccountEntity)

    @Update
    suspend fun updateUser(user: UserAccountEntity)

    @Query("UPDATE user_accounts SET isLoggedIn = 0")
    suspend fun clearAllLoggedIn()

    @Query("UPDATE user_accounts SET rewardRate = :rate WHERE rewardRate < :rate")
    suspend fun upgradeRewardRate(rate: Double = 3.5)

    @Query("SELECT * FROM market_orders WHERE status = 'AVAILABLE' ORDER BY createdAt DESC")
    fun observeAvailableOrders(): Flow<List<MarketOrderEntity>>

    @Query("SELECT COUNT(*) FROM market_orders WHERE status = 'AVAILABLE'")
    suspend fun getAvailableOrderCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketOrders(orders: List<MarketOrderEntity>)

    @Query("UPDATE market_orders SET status = :status WHERE orderNo = :orderNo")
    suspend fun updateMarketOrderStatus(orderNo: String, status: String)

    @Query("DELETE FROM market_orders WHERE status = 'AVAILABLE'")
    suspend fun clearAvailableOrders()

    @Query("SELECT * FROM order_history WHERE userPhone = :phone ORDER BY createdAt DESC")
    fun observeOrderHistory(phone: String): Flow<List<OrderHistoryEntity>>

    @Query("SELECT COUNT(*) FROM order_history WHERE userPhone = :phone")
    suspend fun getHistoryCount(phone: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderHistory(item: OrderHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderHistories(items: List<OrderHistoryEntity>)

    @Query("SELECT * FROM order_history WHERE orderType = 'SELL_UPI' AND status = 'Pending (12h)'")
    suspend fun getPendingSellOrders(): List<OrderHistoryEntity>

    @Update
    suspend fun updateOrderHistory(item: OrderHistoryEntity)

    @Query("SELECT * FROM upi_accounts WHERE userPhone = :phone ORDER BY createdAt DESC")
    fun observeUpiAccounts(phone: String): Flow<List<UpiAccountEntity>>

    @Query("SELECT * FROM upi_accounts WHERE userPhone = :phone AND isActive = 1 ORDER BY createdAt DESC")
    suspend fun getActiveUpisForUser(phone: String): List<UpiAccountEntity>

    @Query("SELECT COUNT(*) FROM upi_accounts WHERE userPhone = :phone")
    suspend fun getUpiCount(phone: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpiAccount(account: UpiAccountEntity)

    @Update
    suspend fun updateUpiAccount(account: UpiAccountEntity)

    @Query("DELETE FROM upi_accounts WHERE id = :id")
    suspend fun deleteUpiAccount(id: Long)

    @Query("UPDATE upi_accounts SET isActive = 1 WHERE userPhone = :phone")
    suspend fun activateAllUpiForUser(phone: String)

    @Query("DELETE FROM upi_accounts WHERE upiId = :aplId OR upiId = :yblId")
    suspend fun removeSpecificUpiIds(aplId: String, yblId: String)

    @Query("SELECT * FROM transfer_history WHERE userPhone = :phone ORDER BY createdAt DESC")
    fun observeTransferHistory(phone: String): Flow<List<TransferHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransferHistory(item: TransferHistoryEntity)

    @Query("UPDATE user_accounts SET itokenBalance = 0.0, todayProfit = 0.0, totalProfit = 0.0, teamCount = 0, totalCommission = 0.0, todayDirectBuy = 0.0, todayDirectUsdt = 0.0, yesterdayCommission = 0.0, todayCommission = 0.0")
    suspend fun resetAllUserBalancesToZero()

    @Query("DELETE FROM order_history")
    suspend fun clearAllOrderHistory()

    @Query("DELETE FROM transfer_history")
    suspend fun clearAllTransferHistory()

    @Query("UPDATE upi_accounts SET usedToday = 0.0")
    suspend fun resetAllUpiUsageToZero()

    @Query("UPDATE user_accounts SET agentId = :newAgentId WHERE agentId = :legacyAgentId")
    suspend fun replaceLegacyAgentId(legacyAgentId: String, newAgentId: String)

    @Query("UPDATE user_accounts SET inviteCodeSelf = :newInviteCode WHERE inviteCodeSelf = :legacyInviteCode")
    suspend fun replaceLegacyInviteCode(legacyInviteCode: String, newInviteCode: String)
}
