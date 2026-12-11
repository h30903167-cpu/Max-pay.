package com.example.data.model

data class NewsArticle(
    val id: String,
    val title: String,
    val date: String,
    val category: String,
    val summary: String,
    val content: String
)

data class KycPartner(
    val id: String,
    val name: String,
    val subtitle: String,
    val tag: String?,
    val stars: Int,
    val isAvailable: Boolean,
    val upiHandleSuffix: String,
    val badgeColorHex: Long
)

data class SupportChannel(
    val id: String,
    val title: String,
    val subtitle: String,
    val welcomeReply: String,
    val telegramUrl: String? = null
)

data class SupportChatMessage(
    val id: Long,
    val channelId: String,
    val text: String,
    val isFromUser: Boolean,
    val timestamp: String
)

data class EventPromo(
    val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val rewardText: String
)

data class TutorialGuide(
    val id: String,
    val title: String,
    val duration: String,
    val steps: List<String>
)

data class ReceivingBankAccount(
    val id: String,
    val accountHolderName: String,
    val bankName: String,
    val accountNumber: String,
    val ifscCode: String
)
