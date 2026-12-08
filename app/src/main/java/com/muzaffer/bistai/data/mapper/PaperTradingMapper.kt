package com.muzaffer.bistai.data.mapper

import com.muzaffer.bistai.data.remote.dto.paper.AccountResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.LedgerTransactionDto
import com.muzaffer.bistai.data.remote.dto.paper.LimitOrderMatchResultDto
import com.muzaffer.bistai.data.remote.dto.paper.LimitOrderResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.MarketPriceResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.MatchLimitOrdersResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.OrderResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.PagedResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.PortfolioPositionDto
import com.muzaffer.bistai.data.remote.dto.paper.PortfolioSummaryResponseDto
import com.muzaffer.bistai.domain.model.PaperAccount
import com.muzaffer.bistai.domain.model.PaperLedgerPage
import com.muzaffer.bistai.domain.model.PaperLedgerTransaction
import com.muzaffer.bistai.domain.model.PaperLimitOrder
import com.muzaffer.bistai.domain.model.PaperLimitOrderMatchItem
import com.muzaffer.bistai.domain.model.PaperLimitOrderMatchSummary
import com.muzaffer.bistai.domain.model.PaperMarketPrice
import com.muzaffer.bistai.domain.model.PaperOrderResult
import com.muzaffer.bistai.domain.model.PaperPortfolioPosition
import com.muzaffer.bistai.domain.model.PaperPortfolioSummary

fun AccountResponseDto.toDomain(): PaperAccount = PaperAccount(
    id = id,
    ownerName = ownerName,
    currency = currency,
    cashBalance = cashBalance,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PortfolioPositionDto.toDomain(): PaperPortfolioPosition = PaperPortfolioPosition(
    symbol = symbol,
    quantity = quantity,
    averageCost = averageCost,
    marketPrice = marketPrice,
    priceSource = priceSource,
    costBasis = costBasis,
    marketValue = marketValue,
    unrealizedPnl = unrealizedPnl,
    unrealizedPnlPercent = unrealizedPnlPercent,
    realizedPnl = realizedPnl
)

fun PortfolioSummaryResponseDto.toDomain(): PaperPortfolioSummary = PaperPortfolioSummary(
    accountId = accountId,
    ownerName = ownerName,
    currency = currency,
    cashBalance = cashBalance,
    totalInvestedCost = totalInvestedCost,
    totalMarketValue = totalMarketValue,
    totalEquity = totalEquity,
    totalRealizedPnl = totalRealizedPnl,
    totalUnrealizedPnl = totalUnrealizedPnl,
    totalUnrealizedPnlPercent = totalUnrealizedPnlPercent,
    positions = positions.map { it.toDomain() }
)

fun MarketPriceResponseDto.toDomain(): PaperMarketPrice = PaperMarketPrice(
    symbol = symbol,
    price = price,
    currency = currency,
    updatedAt = updatedAt
)

fun OrderResponseDto.toDomain(): PaperOrderResult = PaperOrderResult(
    transactionId = transactionId,
    accountId = accountId,
    side = side,
    symbol = symbol,
    quantity = quantity,
    pricePerShare = pricePerShare,
    totalAmount = totalAmount,
    currency = currency,
    newCashBalance = newCashBalance,
    newPositionQuantity = newPositionQuantity,
    realizedPnl = realizedPnl,
    executedAt = executedAt
)

fun LimitOrderResponseDto.toDomain(): PaperLimitOrder = PaperLimitOrder(
    id = id,
    accountId = accountId,
    symbol = symbol,
    side = side,
    quantity = quantity,
    limitPrice = limitPrice,
    status = status,
    executionPrice = executionPrice,
    filledTransactionId = filledTransactionId,
    failureReason = failureReason,
    createdAt = createdAt,
    filledAt = filledAt,
    cancelledAt = cancelledAt
)

fun LimitOrderMatchResultDto.toDomain(): PaperLimitOrderMatchItem = PaperLimitOrderMatchItem(
    orderId = orderId,
    symbol = symbol,
    side = side,
    limitPrice = limitPrice,
    marketPrice = marketPrice,
    outcome = outcome,
    detail = detail
)

fun MatchLimitOrdersResponseDto.toDomain(): PaperLimitOrderMatchSummary = PaperLimitOrderMatchSummary(
    evaluatedCount = evaluatedCount,
    filledCount = filledCount,
    skippedCount = skippedCount,
    results = results.map { it.toDomain() }
)

fun LedgerTransactionDto.toDomain(): PaperLedgerTransaction = PaperLedgerTransaction(
    id = id,
    type = type,
    currency = currency,
    symbol = symbol,
    quantity = quantity,
    pricePerShare = pricePerShare,
    totalAmount = totalAmount,
    realizedPnl = realizedPnl,
    description = description,
    createdAt = createdAt
)

fun PagedResponseDto<LedgerTransactionDto>.toDomain(): PaperLedgerPage = PaperLedgerPage(
    items = items.map { it.toDomain() },
    page = page,
    pageSize = pageSize,
    totalCount = totalCount,
    totalPages = totalPages,
    hasNextPage = hasNextPage,
    hasPreviousPage = hasPreviousPage
)
