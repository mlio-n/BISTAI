package com.muzaffer.bistai.data.repository

import com.muzaffer.bistai.data.local.prefs.PaperTradingConfigStore
import com.muzaffer.bistai.data.local.prefs.normalizePaperTradingBaseUrl
import com.muzaffer.bistai.data.remote.PaperTradingApi
import com.muzaffer.bistai.data.remote.dto.paper.AccountResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.BuyOrderRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.CreateAccountRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.CreateLimitOrderRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.DepositRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.DepositResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.LedgerTransactionDto
import com.muzaffer.bistai.data.remote.dto.paper.LimitOrderResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.MarketPriceResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.MatchLimitOrdersResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.OrderResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.PagedResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.PortfolioSummaryResponseDto
import com.muzaffer.bistai.data.remote.dto.paper.SellOrderRequestDto
import com.muzaffer.bistai.data.remote.dto.paper.UpdateMarketPriceRequestDto
import com.muzaffer.bistai.data.remote.paper.PaperTradingErrorMapper
import com.muzaffer.bistai.domain.model.PaperOrderSide
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import com.muzaffer.bistai.domain.model.PaperTradingException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class PaperTradingRepositoryImplTest {

    @Test
    fun `createAccount saves returned accountId to configStore`() = runTest {
        val fakeApi = FakePaperTradingApi()
        val configStore = InMemoryConfigStore()
        val repo = PaperTradingRepositoryImpl(
            api = fakeApi,
            configStore = configStore,
            errorMapper = PaperTradingErrorMapper(),
            idempotencyKeyProvider = { "idem-1" }
        )

        val result = repo.createAccount("Muzaffer", 100_000.0)

        assertTrue(result.isSuccess)
        assertEquals("acc-created-1", result.getOrThrow().id)
        assertEquals("acc-created-1", configStore.getAccountId())
    }

    @Test
    fun `placeMarketOrder sends unique Idempotency-Key per call and normalizes symbol`() = runTest {
        val fakeApi = FakePaperTradingApi()
        val configStore = InMemoryConfigStore()
        var seq = 0
        val repo = PaperTradingRepositoryImpl(
            api = fakeApi,
            configStore = configStore,
            errorMapper = PaperTradingErrorMapper(),
            idempotencyKeyProvider = { "idem-${++seq}" }
        )

        val buyResult = repo.placeMarketOrder(
            accountId = "acc-1",
            side = PaperOrderSide.BUY,
            symbol = " thyao ",
            quantity = 10.0,
            pricePerShare = 285.0
        )
        val sellResult = repo.placeMarketOrder(
            accountId = "acc-1",
            side = PaperOrderSide.SELL,
            symbol = "thyao",
            quantity = 5.0,
            pricePerShare = 290.0
        )

        assertTrue(buyResult.isSuccess)
        assertTrue(sellResult.isSuccess)
        assertEquals(listOf("idem-1", "idem-2"), fakeApi.recordedIdempotencyKeys)
        assertEquals("THYAO", fakeApi.lastBuySymbol)
        assertEquals("THYAO", fakeApi.lastSellSymbol)
    }

    @Test
    fun `placeMarketOrder maps HTTP 422 error to PaperTradingException`() = runTest {
        val fakeApi = FakePaperTradingApi().apply {
            buyError = HttpException(
                Response.error<Any>(
                    422,
                    """{"status":422,"title":"Insufficient Funds","detail":"Not enough cash"}"""
                        .toResponseBody("application/problem+json".toMediaType())
                )
            )
        }
        val repo = PaperTradingRepositoryImpl(
            api = fakeApi,
            configStore = InMemoryConfigStore(),
            errorMapper = PaperTradingErrorMapper(),
            idempotencyKeyProvider = { "idem-fail" }
        )

        val result = repo.placeMarketOrder("acc-1", PaperOrderSide.BUY, "THYAO", 100.0, 285.0)

        assertTrue(result.isFailure)
        val exception = result.exceptionOrNull() as PaperTradingException
        assertEquals(422, exception.statusCode)
        assertTrue(exception.userMessage.contains("Yetersiz nakit"))
    }

    private class InMemoryConfigStore : PaperTradingConfigStore {
        private val _config = MutableStateFlow(
            PaperTradingConfig("http://10.0.2.2:5245/", "dev-key", null)
        )
        override val config: StateFlow<PaperTradingConfig> = _config.asStateFlow()
        override fun getBaseUrl(): String = _config.value.baseUrl
        override fun getApiKey(): String = _config.value.apiKey
        override fun getAccountId(): String? = _config.value.accountId
        override fun saveConnectionConfig(baseUrl: String, apiKey: String) {
            _config.value = _config.value.copy(
                baseUrl = normalizePaperTradingBaseUrl(baseUrl),
                apiKey = apiKey
            )
        }
        override fun saveAccountId(accountId: String) {
            _config.value = _config.value.copy(accountId = accountId)
        }
        override fun clearAccountId() {
            _config.value = _config.value.copy(accountId = null)
        }
    }

    private class FakePaperTradingApi : PaperTradingApi {
        val recordedIdempotencyKeys = mutableListOf<String>()
        var lastBuySymbol: String? = null
        var lastSellSymbol: String? = null
        var buyError: Throwable? = null

        override suspend fun createAccount(request: CreateAccountRequestDto) = AccountResponseDto(
            id = "acc-created-1",
            ownerName = request.ownerName,
            currency = "TRY",
            cashBalance = request.initialBalance,
            createdAt = "2026-12-09T00:00:00Z",
            updatedAt = "2026-12-09T00:00:00Z"
        )

        override suspend fun deposit(
            accountId: String,
            idempotencyKey: String,
            request: DepositRequestDto
        ): DepositResponseDto {
            recordedIdempotencyKeys += idempotencyKey
            return DepositResponseDto("tx-dep", accountId, request.amount, "TRY", 100_000.0 + request.amount, "2026-12-09T00:00:00Z")
        }

        override suspend fun getAccount(accountId: String) = AccountResponseDto(
            id = accountId,
            ownerName = "Tester",
            currency = "TRY",
            cashBalance = 100_000.0,
            createdAt = "2026-12-09T00:00:00Z",
            updatedAt = "2026-12-09T00:00:00Z"
        )

        override suspend fun getPortfolio(accountId: String, prices: String?) = PortfolioSummaryResponseDto(
            accountId = accountId,
            ownerName = "Tester",
            currency = "TRY",
            cashBalance = 100_000.0,
            totalInvestedCost = 0.0,
            totalMarketValue = 0.0,
            totalEquity = 100_000.0,
            totalRealizedPnl = 0.0,
            totalUnrealizedPnl = 0.0,
            totalUnrealizedPnlPercent = 0.0
        )

        override suspend fun getLedger(
            accountId: String,
            page: Int,
            pageSize: Int,
            type: String?,
            symbol: String?,
            from: String?,
            to: String?
        ) = PagedResponseDto<LedgerTransactionDto>()

        override suspend fun getLimitOrders(accountId: String, status: String?) = emptyList<LimitOrderResponseDto>()

        override suspend fun buy(idempotencyKey: String, request: BuyOrderRequestDto): OrderResponseDto {
            recordedIdempotencyKeys += idempotencyKey
            lastBuySymbol = request.symbol
            buyError?.let { throw it }
            return OrderResponseDto(
                transactionId = "tx-buy",
                accountId = request.accountId,
                side = "Buy",
                symbol = request.symbol,
                quantity = request.quantity,
                pricePerShare = request.pricePerShare,
                totalAmount = request.quantity * request.pricePerShare,
                currency = "TRY",
                newCashBalance = 97_150.0,
                newPositionQuantity = request.quantity,
                realizedPnl = null,
                executedAt = "2026-12-09T00:00:00Z"
            )
        }

        override suspend fun sell(idempotencyKey: String, request: SellOrderRequestDto): OrderResponseDto {
            recordedIdempotencyKeys += idempotencyKey
            lastSellSymbol = request.symbol
            return OrderResponseDto(
                transactionId = "tx-sell",
                accountId = request.accountId,
                side = "Sell",
                symbol = request.symbol,
                quantity = request.quantity,
                pricePerShare = request.pricePerShare,
                totalAmount = request.quantity * request.pricePerShare,
                currency = "TRY",
                newCashBalance = 98_600.0,
                newPositionQuantity = 5.0,
                realizedPnl = 25.0,
                executedAt = "2026-12-09T00:00:00Z"
            )
        }

        override suspend fun createLimitOrder(idempotencyKey: String, request: CreateLimitOrderRequestDto) =
            LimitOrderResponseDto(
                id = "lim-1",
                accountId = request.accountId,
                symbol = request.symbol,
                side = request.side,
                quantity = request.quantity,
                limitPrice = request.limitPrice,
                status = "Pending",
                executionPrice = null,
                filledTransactionId = null,
                failureReason = null,
                createdAt = "2026-12-09T00:00:00Z",
                filledAt = null,
                cancelledAt = null
            )

        override suspend fun cancelLimitOrder(orderId: String) = LimitOrderResponseDto(
            id = orderId,
            accountId = "acc-1",
            symbol = "THYAO",
            side = "Buy",
            quantity = 10.0,
            limitPrice = 270.0,
            status = "Cancelled",
            executionPrice = null,
            filledTransactionId = null,
            failureReason = null,
            createdAt = "2026-12-09T00:00:00Z",
            filledAt = null,
            cancelledAt = "2026-12-09T00:05:00Z"
        )

        override suspend fun matchLimitOrders(accountId: String?, symbol: String?) =
            MatchLimitOrdersResponseDto(0, 0, 0)

        override suspend fun getMarketPrices() = emptyList<MarketPriceResponseDto>()

        override suspend fun setMarketPrice(request: UpdateMarketPriceRequestDto) =
            MarketPriceResponseDto(request.symbol, request.price, "TRY", "2026-12-09T00:00:00Z")
    }
}
