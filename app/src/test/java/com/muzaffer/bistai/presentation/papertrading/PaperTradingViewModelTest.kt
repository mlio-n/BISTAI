package com.muzaffer.bistai.presentation.papertrading

import com.muzaffer.bistai.domain.model.PaperAccount
import com.muzaffer.bistai.domain.model.PaperLedgerPage
import com.muzaffer.bistai.domain.model.PaperLedgerTransaction
import com.muzaffer.bistai.domain.model.PaperLimitOrder
import com.muzaffer.bistai.domain.model.PaperLimitOrderMatchSummary
import com.muzaffer.bistai.domain.model.PaperMarketPrice
import com.muzaffer.bistai.domain.model.PaperOrderResult
import com.muzaffer.bistai.domain.model.PaperOrderSide
import com.muzaffer.bistai.domain.model.PaperPortfolioPosition
import com.muzaffer.bistai.domain.model.PaperPortfolioSummary
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import com.muzaffer.bistai.domain.model.PaperTradingException
import com.muzaffer.bistai.domain.repository.PaperTradingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaperTradingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `createAccount updates accountId and loads portfolio`() = runTest {
        val fakeRepo = FakePaperTradingRepository(initialAccountId = null)
        val viewModel = PaperTradingViewModel(fakeRepo)

        viewModel.createAccount("Muzaffer", 100_000.0)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("acc-100", state.accountId)
        assertNotNull(state.portfolio)
        assertEquals(100_000.0, state.portfolio?.totalEquity ?: 0.0, 0.01)
    }

    @Test
    fun `placeLimitOrder switches to limit tab and matchLimitOrders updates feedback`() = runTest {
        val fakeRepo = FakePaperTradingRepository(initialAccountId = "acc-100")
        val viewModel = PaperTradingViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.placeLimitOrder(
            side = PaperOrderSide.BUY,
            symbol = "ASELS",
            quantity = 15.0,
            limitPrice = 92.5
        )
        advanceUntilIdle()

        assertEquals(PaperTradingSection.LIMIT_ORDERS, viewModel.uiState.value.activeSection)
        assertEquals(1, viewModel.uiState.value.limitOrders.size)

        viewModel.matchLimitOrders()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.feedbackMessage?.contains("1 gerçekleşti") == true)
    }

    @Test
    fun `loadNextLedgerPage appends paginated items`() = runTest {
        val fakeRepo = FakePaperTradingRepository(initialAccountId = "acc-100")
        val viewModel = PaperTradingViewModel(fakeRepo)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.ledgerItems.size)
        assertTrue(viewModel.uiState.value.ledgerPage?.hasNextPage == true)

        viewModel.loadNextLedgerPage()
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.ledgerItems.size)
    }

    @Test
    fun `market order error surfaces mapped Turkish message`() = runTest {
        val fakeRepo = FakePaperTradingRepository(initialAccountId = "acc-100").apply {
            marketOrderFailure = PaperTradingException(422, "Yetersiz nakit bakiye (422).")
        }
        val viewModel = PaperTradingViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.placeMarketOrder(PaperOrderSide.BUY, "THYAO", 500.0, 285.0)
        advanceUntilIdle()

        assertEquals("Yetersiz nakit bakiye (422).", viewModel.uiState.value.errorMessage)
    }

    private class FakePaperTradingRepository(
        initialAccountId: String?
    ) : PaperTradingRepository {

        private val _config = MutableStateFlow(
            PaperTradingConfig("http://10.0.2.2:5245/", "dev-bistai-trader-key", initialAccountId)
        )
        override val config: StateFlow<PaperTradingConfig> = _config.asStateFlow()

        private val storedOrders = mutableListOf<PaperLimitOrder>()
        var marketOrderFailure: Throwable? = null

        override fun saveConnectionConfig(baseUrl: String, apiKey: String) {
            _config.value = _config.value.copy(baseUrl = baseUrl, apiKey = apiKey)
        }

        override fun clearSavedAccount() {
            _config.value = _config.value.copy(accountId = null)
        }

        override suspend fun createAccount(ownerName: String, initialBalance: Double): Result<PaperAccount> {
            _config.value = _config.value.copy(accountId = "acc-100")
            return Result.success(
                PaperAccount(
                    id = "acc-100",
                    ownerName = ownerName,
                    currency = "TRY",
                    cashBalance = initialBalance,
                    createdAt = "2026-12-09T00:00:00Z",
                    updatedAt = "2026-12-09T00:00:00Z"
                )
            )
        }

        override suspend fun deposit(accountId: String, amount: Double, description: String?): Result<Double> =
            Result.success(100_000.0 + amount)

        override suspend fun getPortfolio(accountId: String, prices: String?): Result<PaperPortfolioSummary> =
            Result.success(
                PaperPortfolioSummary(
                    accountId = accountId,
                    ownerName = "Muzaffer",
                    currency = "TRY",
                    cashBalance = 75_000.0,
                    totalInvestedCost = 24_000.0,
                    totalMarketValue = 25_000.0,
                    totalEquity = 100_000.0,
                    totalRealizedPnl = 500.0,
                    totalUnrealizedPnl = 1_000.0,
                    totalUnrealizedPnlPercent = 4.16,
                    positions = listOf(
                        PaperPortfolioPosition(
                            symbol = "THYAO",
                            quantity = 100.0,
                            averageCost = 240.0,
                            marketPrice = 250.0,
                            priceSource = "MarketProvider",
                            costBasis = 24_000.0,
                            marketValue = 25_000.0,
                            unrealizedPnl = 1_000.0,
                            unrealizedPnlPercent = 4.16,
                            realizedPnl = 0.0
                        )
                    )
                )
            )

        override suspend fun getMarketPrices(): Result<List<PaperMarketPrice>> = Result.success(
            listOf(PaperMarketPrice("THYAO", 285.0, "TRY", "2026-12-09T00:00:00Z"))
        )

        override suspend fun placeMarketOrder(
            accountId: String,
            side: PaperOrderSide,
            symbol: String,
            quantity: Double,
            pricePerShare: Double
        ): Result<PaperOrderResult> {
            marketOrderFailure?.let { return Result.failure(it) }
            return Result.success(
                PaperOrderResult(
                    transactionId = "tx-1",
                    accountId = accountId,
                    side = side.apiValue,
                    symbol = symbol,
                    quantity = quantity,
                    pricePerShare = pricePerShare,
                    totalAmount = quantity * pricePerShare,
                    currency = "TRY",
                    newCashBalance = 70_000.0,
                    newPositionQuantity = quantity,
                    realizedPnl = null,
                    executedAt = "2026-12-09T00:00:00Z"
                )
            )
        }

        override suspend fun placeLimitOrder(
            accountId: String,
            side: PaperOrderSide,
            symbol: String,
            quantity: Double,
            limitPrice: Double
        ): Result<PaperLimitOrder> {
            val order = PaperLimitOrder(
                id = "lim-${storedOrders.size + 1}",
                accountId = accountId,
                symbol = symbol,
                side = side.apiValue,
                quantity = quantity,
                limitPrice = limitPrice,
                status = "Pending",
                executionPrice = null,
                filledTransactionId = null,
                failureReason = null,
                createdAt = "2026-12-09T00:00:00Z",
                filledAt = null,
                cancelledAt = null
            )
            storedOrders += order
            return Result.success(order)
        }

        override suspend fun getLimitOrders(accountId: String, status: String?): Result<List<PaperLimitOrder>> =
            Result.success(storedOrders.toList())

        override suspend fun cancelLimitOrder(orderId: String): Result<PaperLimitOrder> =
            Result.success(
                PaperLimitOrder(
                    id = orderId,
                    accountId = "acc-100",
                    symbol = "ASELS",
                    side = "Buy",
                    quantity = 15.0,
                    limitPrice = 92.5,
                    status = "Cancelled",
                    executionPrice = null,
                    filledTransactionId = null,
                    failureReason = null,
                    createdAt = "2026-12-09T00:00:00Z",
                    filledAt = null,
                    cancelledAt = "2026-12-09T00:01:00Z"
                )
            )

        override suspend fun matchLimitOrders(
            accountId: String?,
            symbol: String?
        ): Result<PaperLimitOrderMatchSummary> = Result.success(
            PaperLimitOrderMatchSummary(evaluatedCount = 1, filledCount = 1, skippedCount = 0, results = emptyList())
        )

        override suspend fun getLedger(
            accountId: String,
            page: Int,
            pageSize: Int,
            type: String?,
            symbol: String?
        ): Result<PaperLedgerPage> = Result.success(
            PaperLedgerPage(
                items = listOf(
                    PaperLedgerTransaction(
                        id = "tx-page-$page",
                        type = "Deposit",
                        currency = "TRY",
                        symbol = null,
                        quantity = null,
                        pricePerShare = null,
                        totalAmount = 100_000.0,
                        realizedPnl = null,
                        description = "Page $page",
                        createdAt = "2026-12-09T00:00:00Z"
                    )
                ),
                page = page,
                pageSize = pageSize,
                totalCount = 2,
                totalPages = 2,
                hasNextPage = page < 2,
                hasPreviousPage = page > 1
            )
        )
    }
}
