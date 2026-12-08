package com.muzaffer.bistai.data.repository

import com.muzaffer.bistai.data.local.prefs.PaperTradingConfigStore
import com.muzaffer.bistai.data.mapper.toDomain
import com.muzaffer.bistai.data.remote.PaperTradingApi
import com.muzaffer.bistai.data.remote.dto.paper.BuyOrderRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.CreateAccountRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.CreateLimitOrderRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.DepositRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.SellOrderRequestDto
import com.muzaffer.bistai.data.remote.paper.PaperTradingErrorMapper
import com.muzaffer.bistai.domain.model.PaperAccount
import com.muzaffer.bistai.domain.model.PaperLedgerPage
import com.muzaffer.bistai.domain.model.PaperLimitOrder
import com.muzaffer.bistai.domain.model.PaperLimitOrderMatchSummary
import com.muzaffer.bistai.domain.model.PaperMarketPrice
import com.muzaffer.bistai.domain.model.PaperOrderResult
import com.muzaffer.bistai.domain.model.PaperOrderSide
import com.muzaffer.bistai.domain.model.PaperPortfolioSummary
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import com.muzaffer.bistai.domain.repository.PaperTradingRepository
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaperTradingRepositoryImpl(
    private val api: PaperTradingApi,
    private val configStore: PaperTradingConfigStore,
    private val errorMapper: PaperTradingErrorMapper,
    private val idempotencyKeyProvider: () -> String
) : PaperTradingRepository {

    @Inject
    constructor(
        api: PaperTradingApi,
        configStore: PaperTradingConfigStore,
        errorMapper: PaperTradingErrorMapper
    ) : this(
        api = api,
        configStore = configStore,
        errorMapper = errorMapper,
        idempotencyKeyProvider = { UUID.randomUUID().toString() }
    )

    override val config: StateFlow<PaperTradingConfig> = configStore.config

    override fun saveConnectionConfig(baseUrl: String, apiKey: String) {
        configStore.saveConnectionConfig(baseUrl, apiKey)
    }

    override fun clearSavedAccount() {
        configStore.clearAccountId()
    }

    override suspend fun createAccount(ownerName: String, initialBalance: Double): Result<PaperAccount> =
        execute {
            val account = api.createAccount(
                CreateAccountRequestDto(
                    ownerName = ownerName.trim(),
                    initialBalance = initialBalance
                )
            ).toDomain()
            configStore.saveAccountId(account.id)
            account
        }

    override suspend fun deposit(
        accountId: String,
        amount: Double,
        description: String?
    ): Result<Double> = execute {
        api.deposit(
            accountId = accountId,
            idempotencyKey = idempotencyKeyProvider(),
            request = DepositRequestDto(
                amount = amount,
                description = description?.trim()?.takeIf { it.isNotEmpty() }
            )
        ).newCashBalance
    }

    override suspend fun getPortfolio(
        accountId: String,
        prices: String?
    ): Result<PaperPortfolioSummary> = execute {
        api.getPortfolio(accountId = accountId, prices = prices).toDomain()
    }

    override suspend fun getMarketPrices(): Result<List<PaperMarketPrice>> = execute {
        api.getMarketPrices().map { it.toDomain() }
    }

    override suspend fun placeMarketOrder(
        accountId: String,
        side: PaperOrderSide,
        symbol: String,
        quantity: Double,
        pricePerShare: Double
    ): Result<PaperOrderResult> = execute {
        val normalizedSymbol = symbol.trim().uppercase()
        val key = idempotencyKeyProvider()
        val response = when (side) {
            PaperOrderSide.BUY -> api.buy(
                idempotencyKey = key,
                request = BuyOrderRequestDto(
                    accountId = accountId,
                    symbol = normalizedSymbol,
                    quantity = quantity,
                    pricePerShare = pricePerShare
                )
            )
            PaperOrderSide.SELL -> api.sell(
                idempotencyKey = key,
                request = SellOrderRequestDto(
                    accountId = accountId,
                    symbol = normalizedSymbol,
                    quantity = quantity,
                    pricePerShare = pricePerShare
                )
            )
        }
        response.toDomain()
    }

    override suspend fun placeLimitOrder(
        accountId: String,
        side: PaperOrderSide,
        symbol: String,
        quantity: Double,
        limitPrice: Double
    ): Result<PaperLimitOrder> = execute {
        api.createLimitOrder(
            idempotencyKey = idempotencyKeyProvider(),
            request = CreateLimitOrderRequestDto(
                accountId = accountId,
                symbol = symbol.trim().uppercase(),
                side = side.apiValue,
                quantity = quantity,
                limitPrice = limitPrice
            )
        ).toDomain()
    }

    override suspend fun getLimitOrders(
        accountId: String,
        status: String?
    ): Result<List<PaperLimitOrder>> = execute {
        api.getLimitOrders(accountId = accountId, status = status).map { it.toDomain() }
    }

    override suspend fun cancelLimitOrder(orderId: String): Result<PaperLimitOrder> = execute {
        api.cancelLimitOrder(orderId).toDomain()
    }

    override suspend fun matchLimitOrders(
        accountId: String?,
        symbol: String?
    ): Result<PaperLimitOrderMatchSummary> = execute {
        api.matchLimitOrders(accountId = accountId, symbol = symbol).toDomain()
    }

    override suspend fun getLedger(
        accountId: String,
        page: Int,
        pageSize: Int,
        type: String?,
        symbol: String?
    ): Result<PaperLedgerPage> = execute {
        api.getLedger(
            accountId = accountId,
            page = page,
            pageSize = pageSize,
            type = type,
            symbol = symbol
        ).toDomain()
    }

    private suspend inline fun <T> execute(crossinline block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (t: Throwable) {
            Result.failure(errorMapper.map(t))
        }
}
