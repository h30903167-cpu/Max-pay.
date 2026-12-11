package com.example.data.repository

import android.content.SharedPreferences
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MaxPayDao
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.TransferHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.EventPromo
import com.example.data.model.KycPartner
import com.example.data.model.NewsArticle
import com.example.data.model.ReceivingBankAccount
import com.example.data.model.SupportChannel
import com.example.data.model.TutorialGuide
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

class DuplicatePhoneRegistrationException(
    val phone: String,
    message: String = "This phone number ($phone) is already registered. Please log in."
) : IllegalArgumentException(message)

data class BuyCompletionResult(
    val orderHistory: OrderHistoryEntity,
    val milestoneBonusEarned: Double
)

class MaxPayRepository(
    private val dao: MaxPayDao,
    private val accountBackupPrefs: SharedPreferences? = null
) {

    val loggedInUser: Flow<UserAccountEntity?> = dao.observeLoggedInUser()
    val availableOrders: Flow<List<MarketOrderEntity>> = dao.observeAvailableOrders()

    fun observeOrderHistory(phone: String): Flow<List<OrderHistoryEntity>> =
        dao.observeOrderHistory(phone)

    fun observeUpiAccounts(phone: String): Flow<List<UpiAccountEntity>> =
        dao.observeUpiAccounts(phone)

    fun observeTransferHistory(phone: String): Flow<List<TransferHistoryEntity>> =
        dao.observeTransferHistory(phone)

    private fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length > 10) digits.takeLast(10) else digits
    }

    private fun saveUserToBackup(user: UserAccountEntity) {
        val prefs = accountBackupPrefs ?: return
        val json = JSONObject().apply {
            put("phone", user.phone)
            put("password", user.password)
            put("agentId", user.agentId)
            put("rewardRate", user.rewardRate)
            put("inviterCode", user.inviterCode)
            put("inviteCodeSelf", user.inviteCodeSelf)
            put("registeredUpiId", user.registeredUpiId)
            put("savePassword", user.savePassword)
        }
        prefs.edit().putString("acct_${user.phone}", json.toString()).apply()
    }

    private suspend fun restoreUserFromBackupIfMissing(phone: String): UserAccountEntity? {
        val prefs = accountBackupPrefs ?: return null
        val raw = prefs.getString("acct_$phone", null) ?: return null
        return try {
            val json = JSONObject(raw)
            val restored = UserAccountEntity(
                phone = json.optString("phone", phone),
                password = json.optString("password", ""),
                agentId = json.optString("agentId", generateRandomAgentId()),
                rewardRate = json.optDouble("rewardRate", 3.5).coerceAtLeast(3.5),
                itokenBalance = 0.0,
                todayProfit = 0.0,
                totalProfit = 0.0,
                teamCount = 0,
                totalCommission = 0.0,
                todayDirectBuy = 0.0,
                todayDirectUsdt = 0.0,
                yesterdayCommission = 0.0,
                todayCommission = 0.0,
                minOrderSize = 100,
                maxOrderSize = 100000,
                autoSelling = false,
                savePassword = json.optBoolean("savePassword", true),
                isLoggedIn = false,
                inviterCode = json.optString("inviterCode", ""),
                inviteCodeSelf = json.optString("inviteCodeSelf", generateRandomInviteCode()),
                registeredUpiId = json.optString("registeredUpiId", "")
            )
            dao.insertUser(restored)
            restored
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun restoreAllBackedUpUsersIfMissing() {
        val prefs = accountBackupPrefs ?: return
        val keys = prefs.all.keys.filter { it.startsWith("acct_") }
        for (key in keys) {
            val phone = key.removePrefix("acct_")
            if (phone.length == 10 && dao.getUserByPhone(phone) == null) {
                restoreUserFromBackupIfMissing(phone)
            }
        }
    }

    suspend fun prepareMarketplaceAndMigrate(
        deviceAgentId: String = generateRandomAgentId(),
        deviceInviteCode: String = generateRandomInviteCode(),
        @Suppress("UNUSED_PARAMETER") cleanupLegacyDemoAccount: Boolean = false
    ): Boolean {
        // Restore any backed-up registered accounts first so existing registrations are never lost
        restoreAllBackedUpUsersIfMissing()

        dao.upgradeRewardRate(3.5)
        dao.replaceLegacyAgentId(LEGACY_SHARED_AGENT_ID, deviceAgentId)
        dao.replaceLegacyInviteCode(LEGACY_SHARED_INVITE_CODE, deviceInviteCode)
        rotateLiveMarketOrders()

        val activeUser = dao.getLoggedInUser()
        if (activeUser != null) {
            saveUserToBackup(activeUser)
        }
        return activeUser != null
    }

    suspend fun removeDefaultSeededUpis(phone: String = LEGACY_DEMO_PHONE) {
        val masked = maskPhone(phone)
        dao.removeSpecificUpiIds("$masked@apl", "$masked@ybl")
    }

    suspend fun resetAllAmountsToZero() {
        dao.resetAllUserBalancesToZero()
        dao.clearAllOrderHistory()
        dao.clearAllTransferHistory()
        dao.resetAllUpiUsageToZero()
    }

    suspend fun logoutUser() {
        dao.clearAllLoggedIn()
    }

    suspend fun signInAgent(
        phone: String,
        password: String,
        savePassword: Boolean,
        deviceAgentId: String = generateRandomAgentId(),
        deviceInviteCode: String = generateRandomInviteCode()
    ): Result<UserAccountEntity> {
        val cleanPhone = normalizePhone(phone)
        if (cleanPhone.length != 10 || !cleanPhone.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit phone number."))
        }
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }
        val user = dao.getUserByPhone(cleanPhone)
            ?: restoreUserFromBackupIfMissing(cleanPhone)
            ?: return Result.failure(IllegalArgumentException("Account not found. Please register first."))
        if (user.password != password) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        dao.clearAllLoggedIn()
        val safeAgentId = if (user.agentId == LEGACY_SHARED_AGENT_ID || user.agentId.isBlank()) {
            deviceAgentId
        } else {
            user.agentId
        }
        val safeInvite = if (user.inviteCodeSelf == LEGACY_SHARED_INVITE_CODE || user.inviteCodeSelf.isBlank()) {
            deviceInviteCode
        } else {
            user.inviteCodeSelf
        }
        val updated = user.copy(
            isLoggedIn = true,
            savePassword = savePassword,
            agentId = safeAgentId,
            inviteCodeSelf = safeInvite,
            rewardRate = maxOf(user.rewardRate, 3.5)
        )
        dao.updateUser(updated)
        saveUserToBackup(updated)
        return Result.success(updated)
    }

    private fun inferPartnerNameFromUpi(upiId: String): String {
        val suffix = upiId.substringAfter("@", "").lowercase(Locale.US)
        return when {
            suffix.contains("ybl") || suffix.contains("ibl") || suffix.contains("axl") -> "Phonepe"
            suffix.contains("paytm") || suffix.contains("ptsbi") || suffix.contains("pthdfc") || suffix.contains("ptaxis") -> "Paytm"
            suffix.contains("apl") || suffix.contains("yapl") -> "Amazon"
            suffix.contains("ikwik") -> "Mobikwik"
            else -> "Phonepe"
        }
    }

    suspend fun registerAgent(
        phone: String,
        password: String,
        confirmPassword: String,
        upiId: String,
        inviterCode: String,
        deviceAgentId: String = generateRandomAgentId(),
        deviceInviteCode: String = generateRandomInviteCode()
    ): Result<UserAccountEntity> {
        val cleanPhone = normalizePhone(phone)
        val cleanUpi = upiId.trim()
        if (cleanPhone.length != 10 || !cleanPhone.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit phone number."))
        }
        // Check both Room database and persistent backup before anything else so a registered number can never register twice
        val existingUser = dao.getUserByPhone(cleanPhone) ?: restoreUserFromBackupIfMissing(cleanPhone)
        if (existingUser != null) {
            return Result.failure(
                DuplicatePhoneRegistrationException(
                    phone = cleanPhone,
                    message = "This number ($cleanPhone) is already registered. Please log in."
                )
            )
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (password != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match."))
        }
        if (!cleanUpi.contains("@") ||
            cleanUpi.contains(" ") ||
            cleanUpi.startsWith("@") ||
            cleanUpi.endsWith("@") ||
            cleanUpi.length < 5
        ) {
            return Result.failure(IllegalArgumentException("Please enter a valid UPI ID (e.g. 98xxxx@ybl)."))
        }
        dao.clearAllLoggedIn()
        val assignedAgentId = if (dao.getUserByAgentId(deviceAgentId) == null) {
            deviceAgentId
        } else {
            generateUniqueAgentId()
        }
        val assignedInviteCode = if (dao.getUserCount() == 0) deviceInviteCode else generateRandomInviteCode()
        val newUser = UserAccountEntity(
            phone = cleanPhone,
            password = password,
            agentId = assignedAgentId,
            rewardRate = 3.5,
            itokenBalance = 0.0,
            todayProfit = 0.0,
            totalProfit = 0.0,
            teamCount = 0,
            totalCommission = 0.0,
            todayDirectBuy = 0.0,
            todayDirectUsdt = 0.0,
            yesterdayCommission = 0.0,
            todayCommission = 0.0,
            minOrderSize = 100,
            maxOrderSize = 100000,
            autoSelling = false,
            savePassword = true,
            isLoggedIn = true,
            inviterCode = inviterCode.trim(),
            inviteCodeSelf = assignedInviteCode,
            registeredUpiId = cleanUpi
        )
        dao.insertUser(newUser)
        saveUserToBackup(newUser)
        if (dao.getUpiCount(cleanPhone) == 0) {
            dao.insertUpiAccount(
                UpiAccountEntity(
                    userPhone = cleanPhone,
                    partnerName = inferPartnerNameFromUpi(cleanUpi),
                    upiId = cleanUpi,
                    maskedPhone = maskPhone(cleanPhone),
                    mode = "BUY",
                    isActive = true,
                    dailyLimit = 50000,
                    usedToday = 0.0
                )
            )
        }
        return Result.success(newUser)
    }

    suspend fun resetPassword(
        phone: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit> {
        val cleanPhone = normalizePhone(phone)
        if (cleanPhone.length != 10 || !cleanPhone.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit registered phone number."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        if (newPassword != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match."))
        }
        val user = dao.getUserByPhone(cleanPhone)
            ?: restoreUserFromBackupIfMissing(cleanPhone)
            ?: return Result.failure(IllegalArgumentException("No account found for this phone number."))
        val updated = user.copy(password = newPassword)
        dao.updateUser(updated)
        saveUserToBackup(updated)
        return Result.success(Unit)
    }

    suspend fun rotateLiveMarketOrders(forceReset: Boolean = true) {
        if (!forceReset && dao.getAvailableOrderCount() == 0) {
            dao.insertMarketOrders(generateDynamicMarketOrders())
            return
        }
        dao.clearAvailableOrders()
        dao.insertMarketOrders(generateDynamicMarketOrders())
    }

    suspend fun completeBuyOrder(
        order: MarketOrderEntity,
        utrNumber: String = "",
        walletUsed: String
    ): Result<BuyCompletionResult> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        dao.updateMarketOrderStatus(order.orderNo, "COMPLETED")

        val oldDirectBuy = user.todayDirectBuy
        val newDirectBuy = round2(oldDirectBuy + order.priceInr)
        val crossedMilestones = (newDirectBuy / 5000.0).toInt() - (oldDirectBuy / 5000.0).toInt()
        val milestoneBonus = if (crossedMilestones > 0) round2(crossedMilestones * 210.0) else 0.0

        val updatedUser = user.copy(
            itokenBalance = round2(user.itokenBalance + order.itokenTotal + milestoneBonus),
            todayProfit = round2(user.todayProfit + order.rewardAmount + milestoneBonus),
            totalProfit = round2(user.totalProfit + order.rewardAmount + milestoneBonus),
            todayDirectBuy = newDirectBuy,
            todayDirectUsdt = if (order.category == "USDT") round2(user.todayDirectUsdt + order.usdtAmount) else user.todayDirectUsdt,
            todayCommission = round2(user.todayCommission + order.priceInr * 0.003),
            totalCommission = round2(user.totalCommission + order.priceInr * 0.003)
        )
        dao.updateUser(updatedUser)

        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = order.orderNo,
            orderType = if (order.category == "USDT") "BUY_USDT" else "BUY_INR",
            walletName = walletUsed.ifBlank { order.walletType },
            priceInr = order.priceInr,
            rewardAmount = order.rewardAmount,
            itokenAmount = order.itokenTotal,
            utrNumber = utrNumber.trim(),
            status = "Completed",
            timestampText = nowFormatted(),
            appliedRateLabel = order.rewardLabel
        )
        dao.insertOrderHistory(history)

        if (milestoneBonus > 0.0) {
            dao.insertOrderHistory(
                OrderHistoryEntity(
                    userPhone = user.phone,
                    orderNo = "BNS${Random.nextLong(100000000000, 999999999999)}",
                    orderType = "BUY_INR",
                    walletName = "₹5,000 Milestone Bonus",
                    priceInr = 5000.0 * crossedMilestones,
                    rewardAmount = milestoneBonus,
                    itokenAmount = milestoneBonus,
                    utrNumber = "BONUS-210",
                    status = "Milestone Bonus",
                    timestampText = nowFormatted(),
                    appliedRateLabel = "Milestone +210 / ₹5,000"
                )
            )
        }

        // Replace consumed order so list stays stocked
        if (dao.getAvailableOrderCount() < 12) {
            dao.insertMarketOrders(generateDynamicMarketOrders().take(8))
        }
        if (updatedUser.autoSelling) {
            queueAutoSellForUserIfEligible(updatedUser)
        }
        return Result.success(BuyCompletionResult(history, milestoneBonus))
    }

    suspend fun cancelBuyOrder(order: MarketOrderEntity): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        dao.updateMarketOrderStatus(order.orderNo, "CANCELLED")
        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = order.orderNo,
            orderType = "BUY_CANCEL",
            walletName = order.walletType,
            priceInr = order.priceInr,
            rewardAmount = order.rewardAmount,
            itokenAmount = order.itokenTotal,
            utrNumber = "-",
            status = "Cancelled",
            timestampText = nowFormatted(),
            appliedRateLabel = order.rewardLabel
        )
        dao.insertOrderHistory(history)
        return Result.success(history)
    }

    suspend fun createSellOrder(amountItoken: Double, upiAccount: UpiAccountEntity): Result<OrderHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        return createPendingAutoSellOrder(user, amountItoken, "${upiAccount.partnerName} (${upiAccount.upiId})")
    }

    private suspend fun createPendingAutoSellOrder(
        user: UserAccountEntity,
        amountItoken: Double,
        walletLabel: String
    ): Result<OrderHistoryEntity> {
        if (amountItoken < 50.0) {
            return Result.failure(IllegalArgumentException("Minimum sell amount is 50 IToken."))
        }
        if (amountItoken > user.itokenBalance) {
            return Result.failure(IllegalArgumentException("Insufficient IToken balance."))
        }
        val roundedAmount = round2(amountItoken)
        val bonus = round2(roundedAmount * 0.015)
        val updatedUser = user.copy(
            itokenBalance = round2(user.itokenBalance - roundedAmount)
        )
        dao.updateUser(updatedUser)

        val now = System.currentTimeMillis()
        val history = OrderHistoryEntity(
            userPhone = user.phone,
            orderNo = randomOrderNo(),
            orderType = "SELL_UPI",
            walletName = walletLabel,
            priceInr = roundedAmount,
            rewardAmount = bonus,
            itokenAmount = roundedAmount,
            utrNumber = "",
            status = STATUS_PENDING_AUTO_SELL,
            timestampText = nowFormatted(),
            createdAt = now,
            appliedRateLabel = "Auto Sell within 12h (+1.5%)"
        )
        dao.insertOrderHistory(history)
        return Result.success(history)
    }

    suspend fun queueAutoSellForUserIfEligible(user: UserAccountEntity): OrderHistoryEntity? {
        if (!user.autoSelling) return null
        val minTrigger = maxOf(50.0, user.minOrderSize.toDouble())
        if (user.itokenBalance < minTrigger) return null
        val sellAmount = minOf(user.itokenBalance, user.maxOrderSize.toDouble()).let { round2(it) }
        if (sellAmount < 50.0) return null

        val activeUpis = dao.getActiveUpisForUser(user.phone)
        val targetUpi = activeUpis.firstOrNull { it.mode == "SELL" } ?: activeUpis.firstOrNull()
        val walletLabel = when {
            targetUpi != null -> "${targetUpi.partnerName} (${targetUpi.upiId})"
            user.registeredUpiId.isNotBlank() -> "${inferPartnerNameFromUpi(user.registeredUpiId)} (${user.registeredUpiId})"
            else -> return null
        }
        return createPendingAutoSellOrder(user, sellAmount, walletLabel).getOrNull()
    }

    suspend fun processDueAutoSellOrders(): List<OrderHistoryEntity> {
        val now = System.currentTimeMillis()
        val pending = dao.getPendingSellOrders()
        val settledOrders = mutableListOf<OrderHistoryEntity>()
        for (item in pending) {
            if (now - item.createdAt >= AUTO_SELL_WINDOW_MS) {
                val settled = item.copy(
                    status = "Settled",
                    utrNumber = item.utrNumber.ifBlank { randomUtr() },
                    timestampText = nowFormatted()
                )
                dao.updateOrderHistory(settled)
                val owner = dao.getUserByPhone(item.userPhone)
                if (owner != null) {
                    dao.updateUser(
                        owner.copy(
                            todayProfit = round2(owner.todayProfit + item.rewardAmount),
                            totalProfit = round2(owner.totalProfit + item.rewardAmount)
                        )
                    )
                }
                settledOrders.add(settled)
            }
        }
        return settledOrders
    }

    suspend fun transferItoken(recipientId: String, amount: Double, note: String): Result<TransferHistoryEntity> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (recipientId.trim().length < 5) {
            return Result.failure(IllegalArgumentException("Enter a valid MaxPay Agent ID."))
        }
        if (amount <= 0 || amount > user.itokenBalance) {
            return Result.failure(IllegalArgumentException("Enter a valid transfer amount within your balance."))
        }
        dao.updateUser(user.copy(itokenBalance = round2(user.itokenBalance - amount)))
        val record = TransferHistoryEntity(
            userPhone = user.phone,
            recipientAgentId = recipientId.trim(),
            amount = round2(amount),
            note = note.ifBlank { "Agent IToken Transfer" },
            timestampText = nowFormatted()
        )
        dao.insertTransferHistory(record)
        return Result.success(record)
    }

    suspend fun linkUpiAccount(partnerName: String, upiId: String, mode: String): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        val cleanUpi = upiId.trim()
        if (!cleanUpi.contains("@") || cleanUpi.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid UPI ID (e.g. 9031290589@ybl)."))
        }
        val account = UpiAccountEntity(
            userPhone = user.phone,
            partnerName = partnerName,
            upiId = cleanUpi,
            maskedPhone = maskPhone(user.phone),
            mode = mode,
            isActive = true,
            dailyLimit = 50000,
            usedToday = 0.0
        )
        dao.insertUpiAccount(account)
        return Result.success(Unit)
    }

    suspend fun activateAllUpiAccounts() {
        val user = dao.getLoggedInUser() ?: return
        dao.activateAllUpiForUser(user.phone)
    }

    suspend fun toggleUpiActive(account: UpiAccountEntity) {
        dao.updateUpiAccount(account.copy(isActive = !account.isActive))
    }

    suspend fun deleteUpiAccount(id: Long) {
        dao.deleteUpiAccount(id)
    }

    suspend fun toggleAutoSelling(enabled: Boolean): OrderHistoryEntity? {
        val user = dao.getLoggedInUser() ?: return null
        val updated = user.copy(autoSelling = enabled)
        dao.updateUser(updated)
        return if (enabled) queueAutoSellForUserIfEligible(updated) else null
    }

    suspend fun updateOrderSize(minSize: Int, maxSize: Int): Result<Unit> {
        val user = dao.getLoggedInUser() ?: return Result.failure(IllegalStateException("Not logged in"))
        if (minSize < 100 || maxSize <= minSize) {
            return Result.failure(IllegalArgumentException("Min must be >= 100 and Max must be greater than Min."))
        }
        dao.updateUser(user.copy(minOrderSize = minSize, maxOrderSize = maxSize))
        return Result.success(Unit)
    }

    private val fixedOrderBonusMap = linkedMapOf(
        500.0 to 17.5,
        600.0 to 21.0,
        800.0 to 28.0,
        1000.0 to 35.0,
        1200.0 to 42.0,
        1500.0 to 52.5,
        1600.0 to 56.0,
        2000.0 to 70.0,
        2500.0 to 87.5,
        3000.0 to 105.0,
        5000.0 to 175.0
    )

    private fun calculateOrderReward(priceInr: Double, @Suppress("UNUSED_PARAMETER") isUpiPlus: Boolean): Pair<String, Double> {
        val reward = fixedOrderBonusMap[priceInr] ?: round2(priceInr * 0.035)
        return "Reward 3.5%" to reward
    }

    private fun generateDynamicMarketOrders(): List<MarketOrderEntity> {
        val now = System.currentTimeMillis()
        val wallets = listOf("PhonePe", "Mobikwik", "Paytm", "Amazon")

        val allFixedPrices = fixedOrderBonusMap.keys.toList()

        // Each rotation picks a shuffled subset from the 11 fixed tiers, shows each 2 times,
        // and shuffles row positions so all visible orders change on every tick.
        fun buildRotatingFixedPairs(): List<Double> {
            val countToPick = Random.nextInt(7, allFixedPrices.size + 1)
            val picked = allFixedPrices.shuffled().take(countToPick)
            return picked.flatMap { price -> listOf(price, price) }.shuffled()
        }

        val list = mutableListOf<MarketOrderEntity>()

        // UPI Plus rotating orders (fixed bonuses, each price appears 2 times)
        buildRotatingFixedPairs().forEachIndexed { idx, price ->
            val wallet = wallets[(idx + Random.nextInt(wallets.size)) % wallets.size]
            val (label, reward) = calculateOrderReward(price, isUpiPlus = true)
            list.add(
                MarketOrderEntity(
                    orderNo = "628265${Random.nextLong(1000000000, 9999999999)}",
                    category = "UPI_PLUS",
                    walletType = wallet,
                    priceInr = price,
                    rewardLabel = label,
                    rewardAmount = reward,
                    itokenTotal = round2(price + reward),
                    createdAt = now - idx * 1000L
                )
            )
        }

        // UPI rotating orders (fixed bonuses, each price appears 2 times)
        buildRotatingFixedPairs().forEachIndexed { idx, price ->
            val (label, reward) = calculateOrderReward(price, isUpiPlus = false)
            list.add(
                MarketOrderEntity(
                    orderNo = "628516${Random.nextLong(1000000000, 9999999999)}",
                    category = "UPI",
                    walletType = "UPI",
                    priceInr = price,
                    rewardLabel = label,
                    rewardAmount = reward,
                    itokenTotal = round2(price + reward),
                    createdAt = now - (idx + 30) * 1000L
                )
            )
        }

        // USDT rotating orders (3.5% fixed rate, each USDT amount appears 2 times)
        val usdtPool = listOf(5.0, 6.0, 8.0, 10.0, 12.0, 15.0, 20.0, 25.0, 30.0, 47.0)
        val usdtAmounts = usdtPool.shuffled().take(6)
            .flatMap { listOf(it, it) }
            .shuffled()

        usdtAmounts.forEachIndexed { idx, usdt ->
            val inr = round2(usdt * 108.2)
            val reward = round2(inr * 0.035)
            list.add(
                MarketOrderEntity(
                    orderNo = "628990${Random.nextLong(1000000000, 9999999999)}",
                    category = "USDT",
                    walletType = "USDT-TRC20",
                    priceInr = inr,
                    rewardLabel = "Reward 3.5%",
                    rewardAmount = reward,
                    itokenTotal = round2(inr + reward),
                    usdtAmount = usdt,
                    createdAt = now - (idx + 60) * 1000L
                )
            )
        }

        return list
    }

    private fun maskPhone(phone: String): String {
        return if (phone.length >= 6) {
            phone.take(3) + "****" + phone.takeLast(3)
        } else phone
    }

    private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
    private fun randomOrderNo(): String = "6285" + Random.nextLong(100000000000, 999999999999)
    private fun randomUtr(): String = Random.nextLong(410000000000, 499999999999).toString()
    private fun nowFormatted(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    private suspend fun generateUniqueAgentId(): String {
        var candidate: String
        do {
            candidate = generateRandomAgentId()
        } while (dao.getUserByAgentId(candidate) != null)
        return candidate
    }

    companion object {
        const val LEGACY_DEMO_PHONE = "9031290589"
        const val LEGACY_SHARED_AGENT_ID = "880889012"
        const val LEGACY_SHARED_INVITE_CODE = "MTC0ow88"
        const val AUTO_SELL_WINDOW_MS = 12L * 60L * 60L * 1000L
        const val STATUS_PENDING_AUTO_SELL = "Pending (12h)"

        fun formatRemainingAutoSell(createdAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
            val remainingMs = ((createdAtMillis + AUTO_SELL_WINDOW_MS) - nowMillis).coerceAtLeast(0L)
            if (remainingMs == 0L) return "Settling automatically..."
            val totalSeconds = remainingMs / 1000L
            val hrs = totalSeconds / 3600L
            val mins = (totalSeconds % 3600L) / 60L
            val secs = totalSeconds % 60L
            return String.format(Locale.US, "%02dh %02dm %02ds", hrs, mins, secs)
        }

        private val secureRandom = SecureRandom()
        private val inviteChars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789"

        fun generateRandomAgentId(): String {
            var candidate: String
            do {
                candidate = (100_000_000 + secureRandom.nextInt(900_000_000)).toString()
            } while (candidate == LEGACY_SHARED_AGENT_ID)
            return candidate
        }

        fun generateRandomInviteCode(): String {
            var code: String
            do {
                code = buildString {
                    repeat(8) { append(inviteChars[secureRandom.nextInt(inviteChars.length)]) }
                }
            } while (code == LEGACY_SHARED_INVITE_CODE)
            return code
        }

        val newsArticles = listOf(
            NewsArticle(
                id = "tips",
                title = "Tips to Sell Tokens",
                date = "2025-09-06 19:43:12",
                category = "Guide",
                summary = "Maximize your daily settlement speed and avoid UPI holds.",
                content = "1. Keep your Sell UPI active and verify daily transaction limits before turning on Auto Selling.\n\n2. Enable Sell Faster during peak hours (10:00 AM - 10:00 PM) for instant agent matching.\n\n3. Always confirm incoming bank credit before tapping Release IToken."
            ),
            NewsArticle(
                id = "rules",
                title = "UPI Rules of Use",
                date = "2025-09-06 18:01:23",
                category = "Compliance",
                summary = "Important guidelines for linking and operating verified UPI handles.",
                content = "1. Only link UPI IDs registered under your own KYC-verified mobile number.\n\n2. If you change your UPI handle in your banking app, unlink the old handle and relink right away.\n\n3. Do not include crypto or exchange keywords in payment remarks."
            ),
            NewsArticle(
                id = "invite",
                title = "Invite User& Earn +300 Reward",
                date = "2025-09-06 17:28:51",
                category = "Commission",
                summary = "Earn +300 IToken Invite Reward + 0.3% Level-1 commission on team Buy orders.",
                content = "Share your personal MaxPay invitation link or QR code from the Team tab.\n\nEarn +300 IToken Invite Friends Reward per active invited friend, plus 0.3% Level-1 commission in real time and +210 Bonus IToken every ₹5,000 bought!"
            ),
            NewsArticle(
                id = "welcome",
                title = "Welcome to MaxPay!",
                date = "2025-03-21 19:54:18",
                category = "Announcement",
                summary = "Next-generation UPI Native Third-Party Payment platform for agents.",
                content = "Welcome to MaxPay! Curated Buy order books run from ₹500 up to ₹5,000 with 3.5% base reward.\n\nBuy ₹5,000 in orders to unlock an automatic +210 Bonus IToken reward!"
            ),
            NewsArticle(
                id = "about",
                title = "About MaxPay",
                date = "2025-09-06 15:22:22",
                category = "Platform",
                summary = "Fast, transparent, and automated IToken settlement engine.",
                content = "MaxPay (v3.0.0) provides 24/7 instant open-access UPI settlement tools, Buy orders from ₹500 to ₹5,000 at 3.5%+ reward, multi-wallet KYC partner linking, and dedicated VIP Telegram & online support."
            )
        )

        val kycPartners = listOf(
            KycPartner("paytm_biz", "Paytm Business", "Fastest Transactions", "Sell", 5, true, "@paytm", 0xFF00BAF2),
            KycPartner("phonepe_biz", "Phonepe Business", "PhonePe Business is an Indian digital payment platform.", "Sell", 5, true, "@ybl", 0xFF5F259F),
            KycPartner("mobikwik", "Mobikwik", "MobiKwik is an Indian digital payment platform.", "Sell", 5, true, "@ikwik", 0xFF1D4ED8),
            KycPartner("paytm", "Paytm", "Paytm is an Indian digital payment platform.", "Sell", 5, true, "@ptsbi", 0xFF002970),
            KycPartner("phonepe", "Phonepe", "Fastest Transactions", "Sell", 5, true, "@ybl", 0xFF6739B7),
            KycPartner("freecharge", "Freecharge", "Freecharge offers digital payment and mobile recharge services in India.", "Sell", 4, true, "@freecharge", 0xFFE65100),
            KycPartner("airtel", "Airtel", "Airtel Payments Bank UPI handle.", "Sell", 4, true, "@airtel", 0xFFD50000),
            KycPartner("amazon", "Amazon Pay", "Amazon Pay UPI verified merchant handle.", "Sell", 5, true, "@apl", 0xFFF59E0B),
            KycPartner("gpay", "Google Pay", "Google Pay instant UPI settlement handle.", "Sell", 5, true, "@okicici", 0xFF1A73E8),
            KycPartner("bhim", "BHIM UPI", "NPCI official BHIM UPI handle.", "Sell", 5, true, "@upi", 0xFF0F766E)
        )

        val supportChannels = listOf(
            SupportChannel(
                id = "tg_sub",
                title = "MaxPay Telegram Channel",
                subtitle = "https://t.me/max_pay1",
                welcomeReply = "Welcome to MaxPay Official Telegram Channel (https://t.me/max_pay1)! Stay updated on latest Buy rewards and offers.",
                telegramUrl = "https://t.me/max_pay1"
            ),
            SupportChannel(
                id = "vip",
                title = "MaxPay 24x7 Help Desk",
                subtitle = "@MaxPay_Help_24x7",
                welcomeReply = "Hello Agent! Reach out to @MaxPay_Help_24x7 on Telegram anytime for 24x7 priority assistance.",
                telegramUrl = "https://t.me/MaxPay_Help_24x7"
            ),
            SupportChannel(
                id = "csr",
                title = "MaxPay Online CSR",
                subtitle = "Official In-App Customer Service",
                welcomeReply = "Hi! This is MaxPay Official Customer Service. How can we help with your Buy, Sell, or UPI linking today?"
            )
        )

        val eventPromos = listOf(
            EventPromo(
                id = "milestone_5000",
                title = "₹5,000 Buy Milestone Bonus",
                badge = "+210 BONUS",
                description = "Every ₹5,000 in completed Buy orders automatically credits +210 Bonus IToken directly to your wallet.",
                rewardText = "+210 IToken"
            ),
            EventPromo(
                id = "night_boost",
                title = "3.5% Base Reward Active",
                badge = "LIVE 3.5%",
                description = "Earn a flat 3.5% base reward on all UPI, UPI Plus & USDT orders, plus extra +0.5% night boost.",
                rewardText = "3.5% Base Rate"
            ),
            EventPromo(
                id = "invite_friends_300",
                title = "Invite Friends Reward",
                badge = "+300 BONUS",
                description = "Share your invitation link from the Team tab and earn +300 IToken for every friend who joins, plus 0.3% Level-1 Buy commission.",
                rewardText = "+300 IToken"
            ),
            EventPromo(
                id = "daily_team",
                title = "Daily Team Commission Task",
                badge = "500 GOAL",
                description = "Invite active agents and hit 500 daily commission points to unlock VIP reward tier.",
                rewardText = "Up to 500 IToken"
            )
        )

        val tutorialGuides = listOf(
            TutorialGuide(
                id = "tut_link",
                title = "How to Link a New KYC UPI ID",
                duration = "2 min read",
                steps = listOf(
                    "Open the UPI tab from the bottom navigation bar.",
                    "Tap the blue 'Link New UPI' button below the relink notice.",
                    "Tap 'Partner: select the kyc partner' and choose an available partner like Phonepe, Mobikwik, or Amazon Pay.",
                    "Enter your active UPI handle (e.g., 903****589@ybl) and save."
                )
            ),
            TutorialGuide(
                id = "tut_buy",
                title = "Live Orders & ₹5,000 (+210 Bonus)",
                duration = "3 min read",
                steps = listOf(
                    "Open the Buy tab: Buy orders from ₹500 up to ₹5,000 are ready with 3.5%+ reward.",
                    "Orders ₹5,000+ award 210+ IToken directly, and every ₹5,000 cumulative Buy unlocks an extra +210 Milestone Bonus!",
                    "Tap 'Buy' on any order, transfer the exact amount to the shown receiving bank, verify your registered UPI ID at the bottom, and tap 'Complete Buy'."
                )
            ),
            TutorialGuide(
                id = "tut_sell",
                title = "Automatic 12-Hour Sell & Payouts",
                duration = "2 min read",
                steps = listOf(
                    "Ensure you have at least one active UPI under UPI -> Sell or via registration.",
                    "Turn ON 'Auto Selling' on Home or tap 'Sell Faster' to schedule a sell order.",
                    "All sell orders are automatically sold and settled to your UPI within 12 hours."
                )
            )
        )

        val receivingBankAccounts = listOf(
            ReceivingBankAccount(
                id = "kotak_ranjan",
                accountHolderName = "Ranjan Mishra",
                bankName = "Kotak Mahindra Bank",
                accountNumber = "8813891808",
                ifscCode = "KKBK0004581"
            ),
            ReceivingBankAccount(
                id = "fino_priyanka",
                accountHolderName = "Priyanka Piplani",
                bankName = "Fino Payments Bank",
                accountNumber = "20403630920",
                ifscCode = "FINO0000001"
            ),
            ReceivingBankAccount(
                id = "fino_kulbindar",
                accountHolderName = "Kulbindar Singh",
                bankName = "Fino Payments Bank",
                accountNumber = "20403630931",
                ifscCode = "FINO0000001"
            ),
            ReceivingBankAccount(
                id = "indusind_komal",
                accountHolderName = "Komal",
                bankName = "IndusInd Bank",
                accountNumber = "100296383150",
                ifscCode = "INDB0000447"
            ),
            ReceivingBankAccount(
                id = "jio_rohini",
                accountHolderName = "Rohini Jha",
                bankName = "Jio Payments Bank",
                accountNumber = "000921711553953",
                ifscCode = "JIOP0000001"
            ),
            ReceivingBankAccount(
                id = "boi_sonam",
                accountHolderName = "Sonam",
                bankName = "Bank of India",
                accountNumber = "601910510001699",
                ifscCode = "BKID0006019"
            ),
            ReceivingBankAccount(
                id = "union_nazar",
                accountHolderName = "Nazar Abbas",
                bankName = "Union Bank of India",
                accountNumber = "360402011010720",
                ifscCode = "UBIN0536041"
            ),
            ReceivingBankAccount(
                id = "airtel_aman",
                accountHolderName = "Aman Jha",
                bankName = "Airtel Payments Bank",
                accountNumber = "87658987652",
                ifscCode = "AIRP0000001"
            ),
            ReceivingBankAccount(
                id = "boi_farhana",
                accountHolderName = "Farhana Begum",
                bankName = "Bank of India",
                accountNumber = "601910110078654",
                ifscCode = "BKID0006019"
            ),
            ReceivingBankAccount(
                id = "airtel_rohini_maurya",
                accountHolderName = "Rohini Maurya",
                bankName = "Airtel Payments Bank",
                accountNumber = "9540171621",
                ifscCode = "AIRP0000001"
            ),
            ReceivingBankAccount(
                id = "airtel_sachin",
                accountHolderName = "Sachin Dwivedi",
                bankName = "Airtel Payments Bank",
                accountNumber = "8358873778",
                ifscCode = "AIRP0000001"
            ),
            ReceivingBankAccount(
                id = "airtel_amritansh",
                accountHolderName = "Amritansh Singh",
                bankName = "Airtel Payments Bank",
                accountNumber = "6265937631",
                ifscCode = "AIRP0000001"
            ),
            ReceivingBankAccount(
                id = "canara_sumit",
                accountHolderName = "Sumit Kumar Tiwari",
                bankName = "Canara Bank",
                accountNumber = "110309675670",
                ifscCode = "CNRB0001411"
            ),
            ReceivingBankAccount(
                id = "ippb_yash",
                accountHolderName = "Yash Verma",
                bankName = "India Post Payments Bank",
                accountNumber = "030710153376",
                ifscCode = "IPOS0000001"
            ),
            ReceivingBankAccount(
                id = "slice_divyansh",
                accountHolderName = "Divyansh Singh",
                bankName = "Slice Payment Bank",
                accountNumber = "033325226292083",
                ifscCode = "NESF0000333"
            )
        )

        private fun isLargeOrderBank(bank: ReceivingBankAccount): Boolean {
            val name = bank.bankName.lowercase(Locale.US)
            return name.contains("fino") ||
                name.contains("indusind") ||
                name.contains("kotak") ||
                name.contains("nsdl")
        }

        fun getBanksForOrderAmount(priceInr: Double): List<ReceivingBankAccount> {
            val filtered = if (priceInr >= 2000.0) {
                receivingBankAccounts.filter { isLargeOrderBank(it) }
            } else {
                receivingBankAccounts.filter { !isLargeOrderBank(it) }
            }
            return filtered.ifEmpty { receivingBankAccounts }
        }

        fun getBankAccountForOrder(orderNo: String, priceInr: Double = 0.0): ReceivingBankAccount {
            val eligibleBanks = getBanksForOrderAmount(priceInr)
            val idx = kotlin.math.abs(orderNo.hashCode()) % eligibleBanks.size
            return eligibleBanks[idx]
        }
    }
}
