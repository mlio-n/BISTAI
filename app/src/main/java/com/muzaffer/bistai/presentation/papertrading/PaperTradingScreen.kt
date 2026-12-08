package com.muzaffer.bistai.presentation.papertrading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzaffer.bistai.core.formatTrCurrency
import com.muzaffer.bistai.core.formatTrLot
import com.muzaffer.bistai.core.formatTrPercent
import com.muzaffer.bistai.core.toCleanBistName
import com.muzaffer.bistai.domain.model.PaperLedgerTransaction
import com.muzaffer.bistai.domain.model.PaperLimitOrder
import com.muzaffer.bistai.domain.model.PaperMarketPrice
import com.muzaffer.bistai.domain.model.PaperOrderSide
import com.muzaffer.bistai.domain.model.PaperOrderType
import com.muzaffer.bistai.domain.model.PaperPortfolioPosition
import com.muzaffer.bistai.domain.model.PaperPortfolioSummary
import com.muzaffer.bistai.presentation.theme.LocalBistaiPalette
import com.muzaffer.bistai.presentation.theme.TrendDown
import com.muzaffer.bistai.presentation.theme.TrendUp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperTradingScreen(
    viewModel: PaperTradingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalBistaiPalette.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showOrderSheet by remember { mutableStateOf(false) }
    var showDepositSheet by remember { mutableStateOf(false) }
    var preselectedOrderSymbol by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.feedbackMessage) {
        uiState.feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sanal Portföy",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { showSettingsSheet = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Paper Trading Ayarları",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            uiState.errorMessage?.let { error ->
                Surface(
                    color = palette.negative.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.negative,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = viewModel::clearMessages,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapat",
                                tint = palette.negative,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (uiState.accountId == null) {
                PaperAccountOnboarding(
                    apiKeyConfigured = uiState.apiKey.isNotBlank(),
                    baseUrl = uiState.baseUrl,
                    isSubmitting = uiState.isSubmitting,
                    onCreateAccount = viewModel::createAccount,
                    onOpenSettings = { showSettingsSheet = true }
                )
            } else {
                PullToRefreshBox(
                    isRefreshing = uiState.isLoading,
                    onRefresh = viewModel::refreshAll,
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        item {
                            PaperPortfolioHeader(
                                accountId = uiState.accountId.orEmpty(),
                                portfolio = uiState.portfolio,
                                isSubmitting = uiState.isSubmitting,
                                onOpenOrderSheet = {
                                    preselectedOrderSymbol = uiState.marketPrices.firstOrNull()?.symbol
                                    viewModel.loadMarketPrices()
                                    showOrderSheet = true
                                },
                                onOpenDepositSheet = { showDepositSheet = true }
                            )
                        }

                        item {
                            PaperSectionTabs(
                                selected = uiState.activeSection,
                                onSelect = viewModel::selectSection
                            )
                        }

                        when (uiState.activeSection) {
                            PaperTradingSection.POSITIONS -> {
                                val positions = uiState.portfolio?.positions.orEmpty()
                                if (positions.isEmpty()) {
                                    item {
                                        EmptySectionState(
                                            message = "Henüz açık pozisyonunuz yok. Emir Ver butonuyla ilk sanal işleminizi başlatın."
                                        )
                                    }
                                } else {
                                    items(positions, key = { it.symbol }) { position ->
                                        PaperPositionRow(
                                            position = position,
                                            onClick = {
                                                preselectedOrderSymbol = position.symbol
                                                viewModel.loadMarketPrices()
                                                showOrderSheet = true
                                            }
                                        )
                                        HorizontalDivider(
                                            color = palette.divider,
                                            thickness = 0.5.dp,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        )
                                    }
                                }
                            }

                            PaperTradingSection.LIMIT_ORDERS -> {
                                item {
                                    LimitOrderControls(
                                        selectedStatus = uiState.limitOrderStatusFilter,
                                        isSubmitting = uiState.isSubmitting,
                                        onSelectStatus = viewModel::selectLimitOrderFilter,
                                        onMatchClick = viewModel::matchLimitOrders
                                    )
                                }
                                if (uiState.limitOrders.isEmpty()) {
                                    item {
                                        EmptySectionState(
                                            message = "Seçili filtreye uygun limit emir bulunamadı."
                                        )
                                    }
                                } else {
                                    items(uiState.limitOrders, key = { it.id }) { order ->
                                        PaperLimitOrderRow(
                                            order = order,
                                            isSubmitting = uiState.isSubmitting,
                                            onCancelClick = { viewModel.cancelLimitOrder(order.id) }
                                        )
                                        HorizontalDivider(
                                            color = palette.divider,
                                            thickness = 0.5.dp,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        )
                                    }
                                }
                            }

                            PaperTradingSection.LEDGER -> {
                                item {
                                    LedgerFilterRow(
                                        selectedType = uiState.ledgerTypeFilter,
                                        onSelectType = viewModel::selectLedgerTypeFilter
                                    )
                                }
                                if (uiState.ledgerItems.isEmpty()) {
                                    item {
                                        EmptySectionState(
                                            message = "Hesap hareketi henüz yok."
                                        )
                                    }
                                } else {
                                    items(uiState.ledgerItems, key = { it.id }) { tx ->
                                        PaperLedgerRow(tx = tx)
                                        HorizontalDivider(
                                            color = palette.divider,
                                            thickness = 0.5.dp,
                                            modifier = Modifier.padding(horizontal = 20.dp)
                                        )
                                    }
                                    if (uiState.ledgerPage?.hasNextPage == true) {
                                        item {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                OutlinedButton(
                                                    onClick = viewModel::loadNextLedgerPage,
                                                    enabled = !uiState.isLoadingMoreLedger,
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    if (uiState.isLoadingMoreLedger) {
                                                        CircularProgressIndicator(
                                                            strokeWidth = 2.dp,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    } else {
                                                        Text("Daha Fazla Yükle")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        )
    }

    if (showSettingsSheet) {
        PaperTradingSettingsBottomSheet(
            currentBaseUrl = uiState.baseUrl,
            currentApiKey = uiState.apiKey,
            hasActiveAccount = uiState.accountId != null,
            onSave = { url, key ->
                viewModel.saveConnectionConfig(url, key)
                showSettingsSheet = false
            },
            onResetAccount = {
                viewModel.resetAccount()
                showSettingsSheet = false
            },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showOrderSheet) {
        PlaceOrderBottomSheet(
            marketPrices = uiState.marketPrices,
            initialSymbol = preselectedOrderSymbol,
            isSubmitting = uiState.isSubmitting,
            onSubmitMarket = { side, symbol, qty, price ->
                viewModel.placeMarketOrder(side, symbol, qty, price)
                showOrderSheet = false
            },
            onSubmitLimit = { side, symbol, qty, limitPrice ->
                viewModel.placeLimitOrder(side, symbol, qty, limitPrice)
                showOrderSheet = false
            },
            onDismiss = { showOrderSheet = false }
        )
    }

    if (showDepositSheet) {
        DepositBottomSheet(
            isSubmitting = uiState.isSubmitting,
            onSubmit = { amount, description ->
                viewModel.deposit(amount, description)
                showDepositSheet = false
            },
            onDismiss = { showDepositSheet = false }
        )
    }
}

@Composable
private fun PaperAccountOnboarding(
    apiKeyConfigured: Boolean,
    baseUrl: String,
    isSubmitting: Boolean,
    onCreateAccount: (String, Double) -> Unit,
    onOpenSettings: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    var ownerName by remember { mutableStateOf("BISTAI Yatırımcı") }
    var balanceInput by remember { mutableStateOf("100000") }
    val presets = listOf(50_000.0, 100_000.0, 250_000.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            color = palette.surface1,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (apiKeyConfigured) "API Bağlantısı Hazır" else "API Anahtarı Gerekli",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (apiKeyConfigured) TrendUp else palette.negative
                    )
                    TextButton(onClick = onOpenSettings) {
                        Text("Ayarlar")
                    }
                }
                Text(
                    text = baseUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!apiKeyConfigured) {
                    Text(
                        text = "İstek göndermeden önce Ayarlar'dan X-Api-Key girin (örn. dev-bistai-trader-key).",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "YENİ SANAL HESAP",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )

            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Yatırımcı Adı") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            OutlinedTextField(
                value = balanceInput,
                onValueChange = { balanceInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Başlangıç Bakiyesi (TRY)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { amount ->
                    val selected = parsePositiveDecimal(balanceInput) == amount
                    FilterChip(
                        selected = selected,
                        onClick = { balanceInput = amount.toLong().toString() },
                        label = { Text(amount.formatTrCurrency()) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.selectedPill,
                            selectedLabelColor = palette.textPrimary
                        )
                    )
                }
            }

            Button(
                onClick = {
                    val parsedBalance = parsePositiveDecimal(balanceInput) ?: 0.0
                    onCreateAccount(ownerName, parsedBalance)
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Text("Sanal Hesap Oluştur", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PaperPortfolioHeader(
    accountId: String,
    portfolio: PaperPortfolioSummary?,
    isSubmitting: Boolean,
    onOpenOrderSheet: () -> Unit,
    onOpenDepositSheet: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    val unrealizedPnl = portfolio?.totalUnrealizedPnl ?: 0.0
    val unrealizedPct = portfolio?.totalUnrealizedPnlPercent ?: 0.0
    val realizedPnl = portfolio?.totalRealizedPnl ?: 0.0
    val pnlColor = if (unrealizedPnl >= 0.0) TrendUp else TrendDown
    val realizedColor = if (realizedPnl >= 0.0) TrendUp else TrendDown

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "${portfolio?.ownerName ?: "Sanal Hesap"} · ${accountId.take(8)}",
            style = MaterialTheme.typography.labelMedium,
            color = palette.textSecondary
        )

        Text(
            text = (portfolio?.totalEquity ?: 0.0).formatTrCurrency(),
            style = MaterialTheme.typography.headlineLarge,
            color = palette.textPrimary,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Gerçekleşmemiş: ${unrealizedPnl.formatTrCurrency(includeSign = true)} (${unrealizedPct.formatTrPercent()})",
            style = MaterialTheme.typography.bodyMedium,
            color = pnlColor,
            fontWeight = FontWeight.SemiBold
        )

        Surface(
            color = palette.surface1,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCell(
                    label = "Nakit",
                    value = (portfolio?.cashBalance ?: 0.0).formatTrCurrency(),
                    valueColor = palette.textPrimary
                )
                MetricCell(
                    label = "Hisse Değeri",
                    value = (portfolio?.totalMarketValue ?: 0.0).formatTrCurrency(),
                    valueColor = palette.textPrimary
                )
                MetricCell(
                    label = "Gerçekleşen P&L",
                    value = realizedPnl.formatTrCurrency(includeSign = true),
                    valueColor = realizedColor
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenOrderSheet,
                enabled = !isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Emir Ver", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onOpenDepositSheet,
                enabled = !isSubmitting,
                modifier = Modifier
                    .weight(0.7f)
                    .height(46.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Bakiye", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    valueColor: Color
) {
    val palette = LocalBistaiPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun PaperSectionTabs(
    selected: PaperTradingSection,
    onSelect: (PaperTradingSection) -> Unit
) {
    val palette = LocalBistaiPalette.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surface1,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PaperTradingSection.entries.forEach { section ->
                val isSelected = selected == section
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) palette.selectedPill else Color.Transparent,
                    shadowElevation = if (isSelected && !palette.isDark) 1.5.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelect(section) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = section.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) palette.textPrimary else palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaperPositionRow(
    position: PaperPortfolioPosition,
    onClick: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    val pnlColor = if (position.unrealizedPnl >= 0.0) TrendUp else TrendDown

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = position.symbol,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${position.symbol.toCleanBistName()} · ${position.quantity.formatTrLot()}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Ort: ${position.averageCost.formatTrCurrency()} · Piyasa: ${position.marketPrice.formatTrCurrency()}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = position.marketValue.formatTrCurrency(),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${position.unrealizedPnl.formatTrCurrency(includeSign = true)} (${position.unrealizedPnlPercent.formatTrPercent()})",
                style = MaterialTheme.typography.labelSmall,
                color = pnlColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LimitOrderControls(
    selectedStatus: String?,
    isSubmitting: Boolean,
    onSelectStatus: (String?) -> Unit,
    onMatchClick: () -> Unit
) {
    val filters = listOf(
        null to "Tümü",
        "Pending" to "Bekleyen",
        "Filled" to "Gerçekleşen",
        "Cancelled" to "İptal"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { (value, label) ->
                FilterChip(
                    selected = selectedStatus == value,
                    onClick = { onSelectStatus(value) },
                    label = { Text(label) }
                )
            }
        }

        OutlinedButton(
            onClick = onMatchClick,
            enabled = !isSubmitting,
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Bekleyen Emirleri Eşleştir (Demo)", fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun PaperLimitOrderRow(
    order: PaperLimitOrder,
    isSubmitting: Boolean,
    onCancelClick: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    val isBuy = order.side.equals("Buy", ignoreCase = true)
    val isPending = order.status.equals("Pending", ignoreCase = true)
    val statusLabel = when (order.status.lowercase()) {
        "pending" -> "Beklemede"
        "filled" -> "Gerçekleşti"
        "cancelled" -> "İptal Edildi"
        else -> order.status
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.symbol,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isBuy) "AL" else "SAT",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBuy) TrendUp else TrendDown,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            Text(
                text = "${order.quantity.formatTrLot()} · Limit: ${order.limitPrice.formatTrCurrency()}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )

            order.executionPrice?.let { exec ->
                Text(
                    text = "Gerçekleşme: ${exec.formatTrCurrency()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TrendUp
                )
            }

            order.failureReason?.takeIf { it.isNotBlank() }?.let { reason ->
                Text(
                    text = reason,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.negative
                )
            }
        }

        if (isPending) {
            TextButton(
                onClick = onCancelClick,
                enabled = !isSubmitting,
                colors = ButtonDefaults.textButtonColors(contentColor = TrendDown)
            ) {
                Text("İptal Et", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LedgerFilterRow(
    selectedType: String?,
    onSelectType: (String?) -> Unit
) {
    val filters = listOf(
        null to "Tümü",
        "Buy" to "Alım",
        "Sell" to "Satım",
        "Deposit" to "Yatırma"
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { (value, label) ->
            FilterChip(
                selected = selectedType == value,
                onClick = { onSelectType(value) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun PaperLedgerRow(tx: PaperLedgerTransaction) {
    val palette = LocalBistaiPalette.current
    val typeLabel = when (tx.type.lowercase()) {
        "buy" -> "ALIM"
        "sell" -> "SATIM"
        "deposit" -> "YATIRMA"
        else -> tx.type.uppercase()
    }
    val typeColor = when (tx.type.lowercase()) {
        "buy" -> TrendUp
        "sell" -> TrendDown
        else -> palette.textPrimary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = typeColor,
                    fontWeight = FontWeight.Bold
                )
                tx.symbol?.let { sym ->
                    Text(
                        text = sym,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = tx.description,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (tx.quantity != null && tx.pricePerShare != null) {
                Text(
                    text = "${tx.quantity.formatTrLot()} × ${tx.pricePerShare.formatTrCurrency()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
            Text(
                text = tx.createdAt.take(16).replace("T", " "),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = tx.totalAmount.formatTrCurrency(),
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            tx.realizedPnl?.let { pnl ->
                val pnlColor = if (pnl >= 0.0) TrendUp else TrendDown
                Text(
                    text = "K/Z: ${pnl.formatTrCurrency(includeSign = true)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = pnlColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun EmptySectionState(message: String) {
    val palette = LocalBistaiPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaceOrderBottomSheet(
    marketPrices: List<PaperMarketPrice>,
    initialSymbol: String?,
    isSubmitting: Boolean,
    onSubmitMarket: (PaperOrderSide, String, Double, Double) -> Unit,
    onSubmitLimit: (PaperOrderSide, String, Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var orderType by remember { mutableStateOf(PaperOrderType.MARKET) }
    var side by remember { mutableStateOf(PaperOrderSide.BUY) }
    val defaultSymbol = initialSymbol ?: marketPrices.firstOrNull()?.symbol ?: "THYAO"
    val initialPrice = marketPrices.find { it.symbol.equals(defaultSymbol, ignoreCase = true) }?.price

    var symbolInput by remember { mutableStateOf(defaultSymbol) }
    var quantityInput by remember { mutableStateOf("10") }
    var priceInput by remember { mutableStateOf(initialPrice?.toString().orEmpty()) }
    var localError by remember { mutableStateOf<String?>(null) }

    val estimatedTotal = (parsePositiveDecimal(quantityInput) ?: 0.0) *
        (parsePositiveDecimal(priceInput) ?: 0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sanal Emir Ver",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Kapat")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperOrderType.entries.forEach { type ->
                    FilterChip(
                        selected = orderType == type,
                        onClick = { orderType = type },
                        label = { Text("${type.label} Emri") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperOrderSide.entries.forEach { itemSide ->
                    val selected = side == itemSide
                    FilterChip(
                        selected = selected,
                        onClick = { side = itemSide },
                        label = { Text(itemSide.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (itemSide == PaperOrderSide.BUY) {
                                TrendUp.copy(alpha = 0.2f)
                            } else {
                                TrendDown.copy(alpha = 0.2f)
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (marketPrices.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(marketPrices, key = { it.symbol }) { item ->
                        FilterChip(
                            selected = symbolInput.equals(item.symbol, ignoreCase = true),
                            onClick = {
                                symbolInput = item.symbol
                                priceInput = item.price.toString()
                                localError = null
                            },
                            label = { Text("${item.symbol} · ${item.price.formatTrCurrency()}") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = symbolInput,
                onValueChange = { symbolInput = it.uppercase(); localError = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Hisse Sembolü") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it; localError = null },
                    modifier = Modifier.weight(1f),
                    label = { Text("Lot") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = paperTextFieldColors()
                )
                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it; localError = null },
                    modifier = Modifier.weight(1f),
                    label = {
                        Text(if (orderType == PaperOrderType.MARKET) "Fiyat (TRY)" else "Limit Fiyatı (TRY)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = paperTextFieldColors()
                )
            }

            Text(
                text = "Tahmini Tutar: ${estimatedTotal.formatTrCurrency()}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            localError?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.negative
                )
            }

            Button(
                onClick = {
                    val qty = parsePositiveDecimal(quantityInput)
                    val price = parsePositiveDecimal(priceInput)
                    val cleanSymbol = symbolInput.trim().uppercase()
                    when {
                        cleanSymbol.length < 2 -> localError = "Geçerli bir hisse sembolü girin."
                        qty == null || qty <= 0.0 -> localError = "Geçerli bir lot miktarı girin."
                        price == null || price <= 0.0 -> localError = "Geçerli bir fiyat girin."
                        orderType == PaperOrderType.MARKET -> onSubmitMarket(side, cleanSymbol, qty, price)
                        else -> onSubmitLimit(side, cleanSymbol, qty, price)
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "${side.label} Emrini Gönder (${orderType.label})",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositBottomSheet(
    isSubmitting: Boolean,
    onSubmit: (Double, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountInput by remember { mutableStateOf("25000") }
    var descriptionInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sanal TRY Yatır",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Kapat")
                }
            }

            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it; localError = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tutar (TRY)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            OutlinedTextField(
                value = descriptionInput,
                onValueChange = { descriptionInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Açıklama (Opsiyonel)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            localError?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.negative
                )
            }

            Button(
                onClick = {
                    val amount = parsePositiveDecimal(amountInput)
                    if (amount == null || amount <= 0.0) {
                        localError = "Lütfen sıfırdan büyük bir tutar girin."
                    } else {
                        onSubmit(amount, descriptionInput.takeIf { it.isNotBlank() })
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Bakiye Ekle", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaperTradingSettingsBottomSheet(
    currentBaseUrl: String,
    currentApiKey: String,
    hasActiveAccount: Boolean,
    onSave: (String, String) -> Unit,
    onResetAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalBistaiPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var baseUrlInput by remember { mutableStateOf(currentBaseUrl) }
    var apiKeyInput by remember { mutableStateOf(currentApiKey) }
    var showApiKey by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Paper Trading Ayarları",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Kapat")
                }
            }

            Text(
                text = "Bağlantı bilgileri cihazda şifreli saklanır. Emülatör varsayılanı: http://10.0.2.2:5245/",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )

            OutlinedTextField(
                value = baseUrlInput,
                onValueChange = { baseUrlInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Base URL") },
                placeholder = { Text("http://10.0.2.2:5245/") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("X-Api-Key") },
                placeholder = { Text("dev-bistai-trader-key") },
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { showApiKey = !showApiKey }) {
                        Text(if (showApiKey) "Gizle" else "Göster")
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = paperTextFieldColors()
            )

            Button(
                onClick = { onSave(baseUrlInput, apiKeyInput) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Kaydet", fontWeight = FontWeight.Bold)
            }

            if (hasActiveAccount) {
                TextButton(
                    onClick = onResetAccount,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(contentColor = TrendDown)
                ) {
                    Text("Bağlı Sanal Hesabı Değiştir")
                }
            }
        }
    }
}

private fun parsePositiveDecimal(raw: String): Double? {
    val cleaned = raw.trim().replace(',', '.')
    return cleaned.toDoubleOrNull()
}

@Composable
private fun paperTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
)
