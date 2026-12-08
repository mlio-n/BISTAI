package com.muzaffer.bistai.domain.model

data class PaperTradingConfig(
    val baseUrl: String,
    val apiKey: String,
    val accountId: String?
)

enum class PaperOrderSide(val apiValue: String, val label: String) {
    BUY("Buy", "Al"),
    SELL("Sell", "Sat")
}

enum class PaperOrderType(val label: String) {
    MARKET("Piyasa"),
    LIMIT("Limit")
}

data class PaperAccount(
    val id: String,
    val ownerName: String,
    val currency: String,
    val cashBalance: Double,
    val createdAt: String,
    val updatedAt: String
)

data class PaperPortfolioPosition(
    val symbol: String,
    val quantity: Double,
    val averageCost: Double,
    val marketPrice: Double,
    val priceSource: String,
    val costBasis: Double,
    val marketValue: Double,
    val unrealizedPnl: Double,
    val unrealizedPnlPercent: Double,
    val realizedPnl: Double
)

data class PaperPortfolioSummary(
    val accountId: String,
    val ownerName: String,
    val currency: String,
    val cashBalance: Double,
    val totalInvestedCost: Double,
    val totalMarketValue: Double,
    val totalEquity: Double,
    val totalRealizedPnl: Double,
    val totalUnrealizedPnl: Double,
    val totalUnrealizedPnlPercent: Double,
    val positions: List<PaperPortfolioPosition>
)

data class PaperMarketPrice(
    val symbol: String,
    val price: Double,
    val currency: String,
    val updatedAt: String
)

data class PaperOrderResult(
    val transactionId: String,
    val accountId: String,
    val side: String,
    val symbol: String,
    val quantity: Double,
    val pricePerShare: Double,
    val totalAmount: Double,
    val currency: String,
    val newCashBalance: Double,
    val newPositionQuantity: Double,
    val realizedPnl: Double?,
    val executedAt: String
)

data class PaperLimitOrder(
    val id: String,
    val accountId: String,
    val symbol: String,
    val side: String,
    val quantity: Double,
    val limitPrice: Double,
    val status: String,
    val executionPrice: Double?,
    val filledTransactionId: String?,
    val failureReason: String?,
    val createdAt: String,
    val filledAt: String?,
    val cancelledAt: String?
)

data class PaperLimitOrderMatchItem(
    val orderId: String,
    val symbol: String,
    val side: String,
    val limitPrice: Double,
    val marketPrice: Double?,
    val outcome: String,
    val detail: String?
)

data class PaperLimitOrderMatchSummary(
    val evaluatedCount: Int,
    val filledCount: Int,
    val skippedCount: Int,
    val results: List<PaperLimitOrderMatchItem>
)

data class PaperLedgerTransaction(
    val id: String,
    val type: String,
    val currency: String,
    val symbol: String?,
    val quantity: Double?,
    val pricePerShare: Double?,
    val totalAmount: Double,
    val realizedPnl: Double?,
    val description: String,
    val createdAt: String
)

data class PaperLedgerPage(
    val items: List<PaperLedgerTransaction>,
    val page: Int,
    val pageSize: Int,
    val totalCount: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
    val hasPreviousPage: Boolean
)

class PaperTradingException(
    val statusCode: Int?,
    val userMessage: String,
    val correlationId: String? = null
) : Exception(userMessage)
