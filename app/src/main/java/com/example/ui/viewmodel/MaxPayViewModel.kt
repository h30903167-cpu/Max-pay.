package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MarketOrderEntity
import com.example.data.local.MaxPayDatabase
import com.example.data.local.OrderHistoryEntity
import com.example.data.local.TransferHistoryEntity
import com.example.data.local.UpiAccountEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.SupportChatMessage
import com.example.data.repository.DuplicatePhoneRegistrationException
import com.example.data.repository.MaxPayRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class MaxPayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaxPayRepository
    private val prefs = application.getSharedPreferences("maxpay_prefs", Context.MODE_PRIVATE)

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    private val _isLoggedOut = MutableStateFlow(true)
    val isLoggedOut: StateFlow<Boolean> = _isLoggedOut.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _duplicatePhoneForLogin = MutableStateFlow<String?>(null)
    val duplicatePhoneForLogin: StateFlow<String?> = _duplicatePhoneForLogin.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isLiveFeedEnabled = MutableStateFlow(true)
    val isLiveFeedEnabled: StateFlow<Boolean> = _isLiveFeedEnabled.asStateFlow()

    private val _activeOrderForPayment = MutableStateFlow<MarketOrderEntity?>(null)
    val activeOrderForPayment: StateFlow<MarketOrderEntity?> = _activeOrderForPayment.asStateFlow()

    private val _supportChats = MutableStateFlow<Map<String, List<SupportChatMessage>>>(emptyMap())
    val supportChats: StateFlow<Map<String, List<SupportChatMessage>>> = _supportChats.asStateFlow()

    val currentUser: StateFlow<UserAccountEntity?>
    val availableOrders: StateFlow<List<MarketOrderEntity>>
    val orderHistory: StateFlow<List<OrderHistoryEntity>>
    val upiAccounts: StateFlow<List<UpiAccountEntity>>
    val transferHistory: StateFlow<List<TransferHistoryEntity>>

    init {
        val dao = MaxPayDatabase.getInstance(application).maxPayDao()
        val accountBackupPrefs = application.getSharedPreferences("maxpay_accounts_backup", Context.MODE_PRIVATE)
        repository = MaxPayRepository(dao, accountBackupPrefs)

        currentUser = repository.loggedInUser.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        availableOrders = repository.availableOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        orderHistory = currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeOrderHistory(user.phone)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        upiAccounts = currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeUpiAccounts(user.phone)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        transferHistory = currentUser.flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeTransferHistory(user.phone)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Restore active authenticated agent session if present and process pending 12h auto-sells
        viewModelScope.launch {
            val deviceAgentId = getOrCreateDeviceAgentId()
            val deviceInviteCode = getOrCreateDeviceInviteCode()
            val needsDemoCleanup = !prefs.getBoolean("professional_auth_v2", false)

            val hasActiveUser = repository.prepareMarketplaceAndMigrate(
                deviceAgentId = deviceAgentId,
                deviceInviteCode = deviceInviteCode,
                cleanupLegacyDemoAccount = needsDemoCleanup
            )
            if (needsDemoCleanup) {
                prefs.edit().putBoolean("professional_auth_v2", true).apply()
            }
            if (!prefs.getBoolean("default_upis_removed_v1", false)) {
                repository.removeDefaultSeededUpis()
                prefs.edit().putBoolean("default_upis_removed_v1", true).apply()
            }
            if (!prefs.getBoolean("reset_all_amounts_v2", false)) {
                repository.resetAllAmountsToZero()
                prefs.edit().putBoolean("reset_all_amounts_v2", true).apply()
            }
            if (hasActiveUser) {
                repository.loggedInUser.first { it != null }
            }
            repository.processDueAutoSellOrders()
            _isLoggedOut.value = !hasActiveUser
            initSupportChats()
            _isInitializing.value = false
        }

        // Live auto-rotating market order book every 3 seconds + 12h auto-sell checker
        viewModelScope.launch {
            var tickCount = 0
            while (isActive) {
                delay(3000L)
                tickCount++
                if (_isLiveFeedEnabled.value && currentUser.value != null) {
                    repository.rotateLiveMarketOrders(forceReset = true)
                }
                if (tickCount % 5 == 0 && currentUser.value != null) {
                    val settled = repository.processDueAutoSellOrders()
                    if (settled.isNotEmpty()) {
                        val totalAmt = settled.sumOf { it.priceInr }
                        _snackbarMessage.value =
                            "Auto Sell completed! ₹${String.format(Locale.US, "%.2f", totalAmt)} settled to your UPI."
                    }
                }
            }
        }
    }

    fun toggleLiveFeed() {
        _isLiveFeedEnabled.value = !_isLiveFeedEnabled.value
    }

    private fun initSupportChats() {
        val now = timeNow()
        val initial = MaxPayRepository.supportChannels.associate { channel ->
            channel.id to listOf(
                SupportChatMessage(
                    id = System.currentTimeMillis() + channel.id.hashCode(),
                    channelId = channel.id,
                    text = channel.welcomeReply,
                    isFromUser = false,
                    timestamp = now
                )
            )
        }
        _supportChats.value = initial
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearDuplicatePhoneForLogin() {
        _duplicatePhoneForLogin.value = null
    }

    fun getSavedPhone(): String = prefs.getString("saved_login_phone", "") ?: ""

    fun getSavedPassword(): String =
        if (prefs.getBoolean("saved_login_remember", false)) {
            prefs.getString("saved_login_password", "") ?: ""
        } else {
            ""
        }

    fun isSavePasswordEnabled(): Boolean = prefs.getBoolean("saved_login_remember", false)

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
            _authError.value = null
            _isLoggedOut.value = true
            _snackbarMessage.value = "Logged out successfully."
        }
    }

    private fun getOrCreateDeviceAgentId(): String {
        val existing = prefs.getString("device_agent_id", null)
        if (!existing.isNullOrBlank() && existing != MaxPayRepository.LEGACY_SHARED_AGENT_ID) {
            return existing
        }
        val generated = MaxPayRepository.generateRandomAgentId()
        prefs.edit().putString("device_agent_id", generated).apply()
        return generated
    }

    private fun getOrCreateDeviceInviteCode(): String {
        val existing = prefs.getString("device_invite_code", null)
        if (!existing.isNullOrBlank() && existing != MaxPayRepository.LEGACY_SHARED_INVITE_CODE) {
            return existing
        }
        val generated = MaxPayRepository.generateRandomInviteCode()
        prefs.edit().putString("device_invite_code", generated).apply()
        return generated
    }

    fun signInAgent(phone: String, password: String, savePassword: Boolean) {
        viewModelScope.launch {
            _authError.value = null
            repository.signInAgent(
                phone = phone,
                password = password,
                savePassword = savePassword,
                deviceAgentId = getOrCreateDeviceAgentId(),
                deviceInviteCode = getOrCreateDeviceInviteCode()
            )
                .onSuccess { user ->
                    prefs.edit()
                        .putBoolean("saved_login_remember", savePassword)
                        .putString("saved_login_phone", if (savePassword) user.phone else "")
                        .putString("saved_login_password", if (savePassword) password else "")
                        .apply()
                    repository.loggedInUser.first { it != null }
                    _isLoggedOut.value = false
                    _snackbarMessage.value = "Welcome back, Agent ${user.agentId}"
                }
                .onFailure {
                    val msg = it.message ?: "Login failed"
                    _authError.value = msg
                    _snackbarMessage.value = msg
                }
        }
    }

    fun registerNewAgent(
        phone: String,
        password: String,
        confirmPassword: String,
        upiId: String,
        inviterCode: String
    ) {
        viewModelScope.launch {
            _authError.value = null
            repository.registerAgent(
                phone = phone,
                password = password,
                confirmPassword = confirmPassword,
                upiId = upiId,
                inviterCode = inviterCode.trim(),
                deviceAgentId = getOrCreateDeviceAgentId(),
                deviceInviteCode = getOrCreateDeviceInviteCode()
            )
                .onSuccess { user ->
                    prefs.edit()
                        .putBoolean("saved_login_remember", true)
                        .putString("saved_login_phone", user.phone)
                        .putString("saved_login_password", password)
                        .apply()
                    repository.loggedInUser.first { it != null }
                    _isLoggedOut.value = false
                    val inviteTag = if (user.inviterCode.isNotBlank()) " • Linked to ${user.inviterCode}" else ""
                    _snackbarMessage.value = "Registration complete! Agent ID: ${user.agentId}$inviteTag"
                }
                .onFailure { err ->
                    val msg = err.message ?: "Registration failed"
                    if (err is DuplicatePhoneRegistrationException) {
                        _duplicatePhoneForLogin.value = err.phone
                        _authError.value = "Number ${err.phone} is already registered. Please log in with your password."
                        _snackbarMessage.value = "Number ${err.phone} is already registered. Please log in."
                    } else {
                        _authError.value = msg
                        _snackbarMessage.value = msg
                    }
                }
        }
    }

    fun resetPassword(
        phone: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.resetPassword(phone, newPassword, confirmPassword)
                .onSuccess {
                    if (prefs.getString("saved_login_phone", "") == phone.trim() &&
                        prefs.getBoolean("saved_login_remember", false)
                    ) {
                        prefs.edit().putString("saved_login_password", newPassword).apply()
                    }
                    _snackbarMessage.value = "Password updated. You can now log in."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Password reset failed"
                }
        }
    }

    fun openOrderForPayment(order: MarketOrderEntity) {
        _activeOrderForPayment.value = order
    }

    fun clearActiveOrderForPayment() {
        _activeOrderForPayment.value = null
    }

    fun refreshMarketOrders() {
        viewModelScope.launch {
            repository.rotateLiveMarketOrders(forceReset = true)
            _snackbarMessage.value = "Buy orders refreshed (₹500–₹5,000)."
        }
    }

    fun completeBuyOrder(order: MarketOrderEntity, walletUsed: String) {
        viewModelScope.launch {
            repository.completeBuyOrder(order = order, utrNumber = "", walletUsed = walletUsed)
                .onSuccess { res ->
                    val bonusMsg = if (res.milestoneBonusEarned > 0.0) {
                        " +${res.milestoneBonusEarned.toInt()} Milestone Bonus for ₹5,000 Buy!"
                    } else ""
                    _snackbarMessage.value =
                        "Order completed! +${String.format(Locale.US, "%.2f", res.orderHistory.itokenAmount)} IToken.$bonusMsg"
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Order failed"
                }
        }
    }

    fun cancelBuyOrder(order: MarketOrderEntity) {
        viewModelScope.launch {
            repository.cancelBuyOrder(order)
                .onSuccess {
                    _snackbarMessage.value = "Order ${order.orderNo.takeLast(6)} cancelled and moved to INR(Cancel)."
                }
        }
    }

    fun createSellOrder(amountItoken: Double, upiAccount: UpiAccountEntity, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.createSellOrder(amountItoken, upiAccount)
                .onSuccess { history ->
                    _snackbarMessage.value =
                        "Sell scheduled! ₹${String.format(Locale.US, "%.2f", history.priceInr)} will auto-sell within 12 hours to ${upiAccount.upiId}."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Sell order failed"
                }
        }
    }

    fun transferItoken(recipientId: String, amount: Double, note: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.transferItoken(recipientId, amount, note)
                .onSuccess { record ->
                    _snackbarMessage.value =
                        "Transferred ${String.format(Locale.US, "%.2f", record.amount)} IToken to ID ${record.recipientAgentId}."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Transfer failed"
                }
        }
    }

    fun linkUpiAccount(partnerName: String, upiId: String, mode: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.linkUpiAccount(partnerName, upiId, mode)
                .onSuccess {
                    _snackbarMessage.value = "$partnerName UPI linked successfully!"
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Failed to link UPI"
                }
        }
    }

    fun toggleUpiActive(account: UpiAccountEntity) {
        viewModelScope.launch {
            repository.toggleUpiActive(account)
            val status = if (!account.isActive) "Active" else "Paused"
            _snackbarMessage.value = "${account.upiId} is now $status."
        }
    }

    fun activateAllUpiAccounts() {
        viewModelScope.launch {
            repository.activateAllUpiAccounts()
            _snackbarMessage.value = "All linked UPI accounts activated."
        }
    }

    fun deleteUpiAccount(account: UpiAccountEntity) {
        viewModelScope.launch {
            repository.deleteUpiAccount(account.id)
            _snackbarMessage.value = "Removed UPI ${account.upiId}"
        }
    }

    fun toggleAutoSelling(enabled: Boolean) {
        viewModelScope.launch {
            val activeUpis = upiAccounts.value.filter { it.isActive }
            if (enabled && activeUpis.isEmpty()) {
                _snackbarMessage.value = "Please link and activate at least 1 UPI ID before turning on Auto Selling."
                return@launch
            }
            val queued = repository.toggleAutoSelling(enabled)
            _snackbarMessage.value = when {
                !enabled -> "Auto Selling turned OFF."
                queued != null -> "Auto Selling ON — ₹${queued.priceInr.toInt()} will automatically sell within 12 hours."
                else -> "Auto Selling ON — Eligible IToken will automatically sell within 12 hours."
            }
        }
    }

    fun updateOrderSize(minSize: Int, maxSize: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.updateOrderSize(minSize, maxSize)
                .onSuccess {
                    _snackbarMessage.value = "Order size updated to $minSize~$maxSize."
                    onSuccess()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Invalid order range"
                }
        }
    }

    fun sendSupportMessage(channelId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val currentMap = _supportChats.value.toMutableMap()
        val list = (currentMap[channelId] ?: emptyList()).toMutableList()
        list.add(
            SupportChatMessage(
                id = System.currentTimeMillis(),
                channelId = channelId,
                text = clean,
                isFromUser = true,
                timestamp = timeNow()
            )
        )
        val autoReply = when {
            clean.contains("upi", ignoreCase = true) ->
                "To update your UPI, go to UPI -> Link New UPI, select an active partner like Phonepe or Mobikwik, and link your handle."
            clean.contains("order", ignoreCase = true) || clean.contains("buy", ignoreCase = true) ->
                "Buy orders credit IToken immediately after payment confirmation. Check Mine -> Buy History for status."
            else ->
                "Ticket received! Our MaxPay support specialist has logged your request (Ref #MX${System.currentTimeMillis() % 10000})."
        }
        list.add(
            SupportChatMessage(
                id = System.currentTimeMillis() + 1,
                channelId = channelId,
                text = autoReply,
                isFromUser = false,
                timestamp = timeNow()
            )
        )
        currentMap[channelId] = list
        _supportChats.value = currentMap
    }

    private fun timeNow(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
