package com.muzaffer.bistai.presentation.papertrading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzaffer.bistai.core.formatTrCurrency
import com.muzaffer.bistai.domain.model.PaperAccount
import com.muzaffer.bistai.domain.model.PaperLedgerPage
import com.muzaffer.bistai.domain.model.PaperLedgerTransaction
import com.muzaffer.bistai.domain.model.PaperLimitOrder
import com.muzaffer.bistai.domain.model.PaperMarketPrice
import com.muzaffer.bistai.domain.model.PaperOrderSide
import com.muzaffer.bistai.domain.model.PaperPortfolioSummary
import com.muzaffer.bistai.domain.model.PaperTradingException
import com.muzaffer.bistai.domain.repository.PaperTradingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PaperTradingSection(val label: String) {
    POSITIONS("Pozisyonlar"),
    LIMIT_ORDERS("Limit Emirler"),
    LEDGER("Geçmiş")
}

data class PaperTradingUiState(
    val baseUrl: String = "",
    val apiKey: String = "",
    val accountId: String? = null,
    val activeSection: PaperTradingSection = PaperTradingSection.POSITIONS,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingMoreLedger: Boolean = false,
    val portfolio: PaperPortfolioSummary? = null,
    val marketPrices: List<PaperMarketPrice> = emptyList(),
    val limitOrders: List<PaperLimitOrder> = emptyList(),
    val limitOrderStatusFilter: String? = null,
    val ledgerPage: PaperLedgerPage? = null,
    val ledgerItems: List<PaperLedgerTransaction> = emptyList(),
    val ledgerTypeFilter: String? = null,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

@HiltViewModel
class PaperTradingViewModel @Inject constructor(
    private val repository: PaperTradingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PaperTradingUiState(
            baseUrl = repository.config.value.baseUrl,
            apiKey = repository.config.value.apiKey,
            accountId = repository.config.value.accountId
        )
    )
    val uiState: StateFlow<PaperTradingUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null
    private var limitOrdersJob: Job? = null
    private var ledgerJob: Job? = null

    init {
        viewModelScope.launch {
            var initialized = false
            repository.config
                .collect { cfg ->
                    val previous = _uiState.value
                    val changedConnection = !initialized ||
                        previous.baseUrl != cfg.baseUrl ||
                        previous.apiKey != cfg.apiKey
                    val changedAccount = previous.accountId != cfg.accountId
                    initialized = true

                    _uiState.update {
                        it.copy(
                            baseUrl = cfg.baseUrl,
                            apiKey = cfg.apiKey,
                            accountId = cfg.accountId
                        )
                    }

                    if (cfg.accountId == null) {
                        _uiState.update {
                            it.copy(
                                portfolio = null,
                                limitOrders = emptyList(),
                                ledgerPage = null,
                                ledgerItems = emptyList()
                            )
                        }
                        if (changedConnection && cfg.apiKey.isNotBlank()) {
                            loadMarketPrices()
                        }
                    } else if (changedAccount || changedConnection) {
                        refreshAll()
                    }
                }
        }
    }

    fun saveConnectionConfig(baseUrl: String, apiKey: String) {
        repository.saveConnectionConfig(baseUrl, apiKey)
        _uiState.update {
            it.copy(
                errorMessage = null,
                feedbackMessage = "Bağlantı ayarları kaydedildi."
            )
        }
    }

    fun resetAccount() {
        repository.clearSavedAccount()
        _uiState.update {
            it.copy(
                portfolio = null,
                limitOrders = emptyList(),
                ledgerPage = null,
                ledgerItems = emptyList(),
                errorMessage = null,
                feedbackMessage = "Aktif sanal hesap bağlantısı kaldırıldı."
            )
        }
    }

    fun createAccount(ownerName: String, initialBalance: Double) {
        val cleanName = ownerName.trim()
        if (cleanName.length < 2) {
            _uiState.update { it.copy(errorMessage = "Hesap adı en az 2 karakter olmalıdır.") }
            return
        }
        if (initialBalance < 0.0) {
            _uiState.update { it.copy(errorMessage = "Başlangıç bakiyesi negatif olamaz.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            repository.createAccount(cleanName, initialBalance)
                .onSuccess { account: PaperAccount ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            accountId = account.id,
                            feedbackMessage = "Sanal hesap oluşturuldu (${account.cashBalance.formatTrCurrency()})."
                        )
                    }
                    refreshAll()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = extractErrorMessage(throwable)
                        )
                    }
                }
        }
    }

    fun refreshAll() {
        val accountId = _uiState.value.accountId ?: return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val limitStatus = _uiState.value.limitOrderStatusFilter
            val ledgerType = _uiState.value.ledgerTypeFilter

            coroutineScope {
                val portfolioDeferred = async { repository.getPortfolio(accountId) }
                val pricesDeferred = async { repository.getMarketPrices() }
                val limitDeferred = async { repository.getLimitOrders(accountId, limitStatus) }
                val ledgerDeferred = async {
                    repository.getLedger(accountId = accountId, page = 1, pageSize = 20, type = ledgerType)
                }

                val portfolioResult = portfolioDeferred.await()
                val pricesResult = pricesDeferred.await()
                val limitResult = limitDeferred.await()
                val ledgerResult = ledgerDeferred.await()

                val firstError = portfolioResult.exceptionOrNull()
                    ?: limitResult.exceptionOrNull()
                    ?: ledgerResult.exceptionOrNull()
                    ?: pricesResult.exceptionOrNull()

                _uiState.update { current ->
                    val pageData = ledgerResult.getOrNull()
                    current.copy(
                        isLoading = false,
                        portfolio = portfolioResult.getOrNull() ?: current.portfolio,
                        marketPrices = pricesResult.getOrNull() ?: current.marketPrices,
                        limitOrders = limitResult.getOrNull() ?: current.limitOrders,
                        ledgerPage = pageData ?: current.ledgerPage,
                        ledgerItems = pageData?.items ?: current.ledgerItems,
                        errorMessage = if (portfolioResult.isFailure || firstError != null && current.portfolio == null) {
                            firstError?.let(::extractErrorMessage)
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }

    fun loadMarketPrices() {
        viewModelScope.launch {
            repository.getMarketPrices()
                .onSuccess { prices ->
                    _uiState.update { it.copy(marketPrices = prices) }
                }
                .onFailure { throwable ->
                    if (_uiState.value.marketPrices.isEmpty()) {
                        _uiState.update { it.copy(errorMessage = extractErrorMessage(throwable)) }
                    }
                }
        }
    }

    fun selectSection(section: PaperTradingSection) {
        _uiState.update { it.copy(activeSection = section) }
    }

    fun selectLimitOrderFilter(status: String?) {
        val accountId = _uiState.value.accountId ?: return
        _uiState.update { it.copy(limitOrderStatusFilter = status) }
        limitOrdersJob?.cancel()
        limitOrdersJob = viewModelScope.launch {
            repository.getLimitOrders(accountId, status)
                .onSuccess { orders ->
                    _uiState.update { it.copy(limitOrders = orders, errorMessage = null) }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(errorMessage = extractErrorMessage(throwable)) }
                }
        }
    }

    fun selectLedgerTypeFilter(type: String?) {
        val accountId = _uiState.value.accountId ?: return
        _uiState.update { it.copy(ledgerTypeFilter = type) }
        ledgerJob?.cancel()
        ledgerJob = viewModelScope.launch {
            repository.getLedger(accountId = accountId, page = 1, pageSize = 20, type = type)
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(
                            ledgerPage = page,
                            ledgerItems = page.items,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(errorMessage = extractErrorMessage(throwable)) }
                }
        }
    }

    fun loadNextLedgerPage() {
        val accountId = _uiState.value.accountId ?: return
        val currentPage = _uiState.value.ledgerPage ?: return
        if (!currentPage.hasNextPage || _uiState.value.isLoadingMoreLedger) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreLedger = true) }
            repository.getLedger(
                accountId = accountId,
                page = currentPage.page + 1,
                pageSize = currentPage.pageSize,
                type = _uiState.value.ledgerTypeFilter
            ).onSuccess { nextPage ->
                _uiState.update { current ->
                    current.copy(
                        isLoadingMoreLedger = false,
                        ledgerPage = nextPage,
                        ledgerItems = current.ledgerItems + nextPage.items
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoadingMoreLedger = false,
                        errorMessage = extractErrorMessage(throwable)
                    )
                }
            }
        }
    }

    fun deposit(amount: Double, description: String? = null) {
        val accountId = _uiState.value.accountId ?: return
        if (amount <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Yatırılacak tutar sıfırdan büyük olmalıdır.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            repository.deposit(accountId, amount, description)
                .onSuccess { newCash ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Bakiye eklendi. Yeni nakit: ${newCash.formatTrCurrency()}"
                        )
                    }
                    refreshAll()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = extractErrorMessage(throwable)
                        )
                    }
                }
        }
    }

    fun placeMarketOrder(
        side: PaperOrderSide,
        symbol: String,
        quantity: Double,
        pricePerShare: Double
    ) {
        val accountId = _uiState.value.accountId ?: return
        val cleanSymbol = symbol.trim().uppercase()
        if (cleanSymbol.length < 2) {
            _uiState.update { it.copy(errorMessage = "Geçerli bir hisse sembolü seçin.") }
            return
        }
        if (quantity <= 0.0 || pricePerShare <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Lot ve fiyat sıfırdan büyük olmalıdır.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            repository.placeMarketOrder(accountId, side, cleanSymbol, quantity, pricePerShare)
                .onSuccess { order ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "${order.symbol} ${side.label} emri gerçekleşti (${order.totalAmount.formatTrCurrency()})."
                        )
                    }
                    refreshAll()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = extractErrorMessage(throwable)
                        )
                    }
                }
        }
    }

    fun placeLimitOrder(
        side: PaperOrderSide,
        symbol: String,
        quantity: Double,
        limitPrice: Double
    ) {
        val accountId = _uiState.value.accountId ?: return
        val cleanSymbol = symbol.trim().uppercase()
        if (cleanSymbol.length < 2) {
            _uiState.update { it.copy(errorMessage = "Geçerli bir hisse sembolü seçin.") }
            return
        }
        if (quantity <= 0.0 || limitPrice <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Lot ve limit fiyatı sıfırdan büyük olmalıdır.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            repository.placeLimitOrder(accountId, side, cleanSymbol, quantity, limitPrice)
                .onSuccess { order ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            activeSection = PaperTradingSection.LIMIT_ORDERS,
                            feedbackMessage = "${order.symbol} limit ${side.label.lowercase()} emri oluşturuldu."
                        )
                    }
                    refreshAll()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = extractErrorMessage(throwable)
                        )
                    }
                }
        }
    }

    fun cancelLimitOrder(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            repository.cancelLimitOrder(orderId)
                .onSuccess { order ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "${order.symbol} limit emri iptal edildi."
                        )
                    }
                    refreshAll()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = extractErrorMessage(throwable)
                        )
                    }
                }
        }
    }

    fun matchLimitOrders() {
        val accountId = _uiState.value.accountId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            repository.matchLimitOrders(accountId = accountId)
                .onSuccess { summary ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Eşleştirme tamamlandı: ${summary.evaluatedCount} değerlendirildi, ${summary.filledCount} gerçekleşti."
                        )
                    }
                    refreshAll()
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = extractErrorMessage(throwable)
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, feedbackMessage = null) }
    }

    private fun extractErrorMessage(throwable: Throwable): String =
        (throwable as? PaperTradingException)?.userMessage
            ?: throwable.localizedMessage
            ?: "İşlem tamamlanamadı."
}
