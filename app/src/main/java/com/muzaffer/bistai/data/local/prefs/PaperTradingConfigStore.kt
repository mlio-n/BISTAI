package com.muzaffer.bistai.data.local.prefs

import com.muzaffer.bistai.core.Constants
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import kotlinx.coroutines.flow.StateFlow

interface PaperTradingConfigStore {
    val config: StateFlow<PaperTradingConfig>
    fun getBaseUrl(): String
    fun getApiKey(): String
    fun getAccountId(): String?
    fun saveConnectionConfig(baseUrl: String, apiKey: String)
    fun saveAccountId(accountId: String)
    fun clearAccountId()
}

fun normalizePaperTradingBaseUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return Constants.PAPER_TRADING_DEFAULT_BASE_URL
    val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        trimmed
    } else {
        "http://$trimmed"
    }
    return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
}
