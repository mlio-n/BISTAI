package com.muzaffer.bistai.data.remote.dto.paper

data class CreateAccountRequestDto(
    val ownerName: String,
    val initialBalance: Double
)

data class DepositRequestDto(
    val amount: Double,
    val description: String? = null
)

data class BuyOrderRequestDto(
    val accountId: String,
    val symbol: String,
    val quantity: Double,
    val pricePerShare: Double
)

data class SellOrderRequestDto(
    val accountId: String,
    val symbol: String,
    val quantity: Double,
    val pricePerShare: Double
)

data class CreateLimitOrderRequestDto(
    val accountId: String,
    val symbol: String,
    val side: String,
    val quantity: Double,
    val limitPrice: Double
)

data class UpdateMarketPriceRequestDto(
    val symbol: String,
    val price: Double
)

data class AccountPositionDto(
    val symbol: String,
    val quantity: Double,
    val averageCost: Double,
    val realizedPnl: Double,
    val updatedAt: String
)

data class AccountResponseDto(
    val id: String,
    val ownerName: String,
    val currency: String,
    val cashBalance: Double,
    val createdAt: String,
    val updatedAt: String,
    val positions: List<AccountPositionDto> = emptyList()
)

data class DepositResponseDto(
    val transactionId: String,
    val accountId: String,
    val amount: Double,
    val currency: String,
    val newCashBalance: Double,
    val createdAt: String
)

data class OrderResponseDto(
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

data class LedgerEntryDto(
    val id: String,
    val accountId: String,
    val direction: String,
    val amount: Double,
    val currency: String,
    val createdAt: String
)

data class LedgerTransactionDto(
    val id: String,
    val type: String,
    val currency: String,
    val symbol: String?,
    val quantity: Double?,
    val pricePerShare: Double?,
    val totalAmount: Double,
    val realizedPnl: Double?,
    val description: String,
    val idempotencyKey: String?,
    val createdAt: String,
    val entries: List<LedgerEntryDto> = emptyList()
)

data class PagedResponseDto<T>(
    val items: List<T> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 20,
    val totalCount: Int = 0,
    val totalPages: Int = 0,
    val hasNextPage: Boolean = false,
    val hasPreviousPage: Boolean = false
)

data class PortfolioPositionDto(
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

data class PortfolioSummaryResponseDto(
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
    val positions: List<PortfolioPositionDto> = emptyList()
)

data class MarketPriceResponseDto(
    val symbol: String,
    val price: Double,
    val currency: String,
    val updatedAt: String
)

data class LimitOrderResponseDto(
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

data class LimitOrderMatchResultDto(
    val orderId: String,
    val accountId: String,
    val symbol: String,
    val side: String,
    val limitPrice: Double,
    val marketPrice: Double?,
    val outcome: String,
    val transactionId: String?,
    val detail: String?
)

data class MatchLimitOrdersResponseDto(
    val evaluatedCount: Int,
    val filledCount: Int,
    val skippedCount: Int,
    val results: List<LimitOrderMatchResultDto> = emptyList()
)

data class ProblemDetailsDto(
    val type: String? = null,
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val instance: String? = null,
    val correlationId: String? = null,
    val errors: Map<String, List<String>>? = null
)
