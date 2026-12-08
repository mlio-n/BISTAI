package com.muzaffer.bistai.domain.repository

import com.muzaffer.bistai.domain.model.PaperAccount
import com.muzaffer.bistai.domain.model.PaperLedgerPage
import com.muzaffer.bistai.domain.model.PaperLimitOrder
import com.muzaffer.bistai.domain.model.PaperLimitOrderMatchSummary
import com.muzaffer.bistai.domain.model.PaperMarketPrice
import com.muzaffer.bistai.domain.model.PaperOrderResult
import com.muzaffer.bistai.domain.model.PaperOrderSide
import com.muzaffer.bistai.domain.model.PaperPortfolioSummary
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import kotlinx.coroutines.flow.StateFlow

interface PaperTradingRepository {
    val config: StateFlow<PaperTradingConfig>
    fun saveConnectionConfig(baseUrl: String, apiKey: String)
    fun clearSavedAccount()
    suspend fun createAccount(ownerName: String, initialBalance: Double): Result<PaperAccount>
    suspend fun deposit(accountId: String, amount: Double, description: String? = null): Result<Double>
    suspend fun getPortfolio(accountId: String, prices: String? = null): Result<PaperPortfolioSummary>
    suspend fun getMarketPrices(): Result<List<PaperMarketPrice>>
    suspend fun placeMarketOrder(
        accountId: String,
        side: PaperOrderSide,
        symbol: String,
        quantity: Double,
        pricePerShare: Double
    ): Result<PaperOrderResult>
    suspend fun placeLimitOrder(
        accountId: String,
        side: PaperOrderSide,
        symbol: String,
        quantity: Double,
        limitPrice: Double
    ): Result<PaperLimitOrder>
    suspend fun getLimitOrders(accountId: String, status: String? = null): Result<List<PaperLimitOrder>>
    suspend fun cancelLimitOrder(orderId: String): Result<PaperLimitOrder>
    suspend fun matchLimitOrders(accountId: String? = null, symbol: String? = null): Result<PaperLimitOrderMatchSummary>
    suspend fun getLedger(
        accountId: String,
        page: Int = 1,
        pageSize: Int = 20,
        type: String? = null,
        symbol: String? = null
    ): Result<PaperLedgerPage>
}
