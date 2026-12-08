package com.muzaffer.bistai.data.local.prefs

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.muzaffer.bistai.core.Constants
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaperTradingPrefsManager @Inject constructor(
    @ApplicationContext private val context: Context
) : PaperTradingConfigStore {

    companion object {
        private const val PREFS_NAME = "bistai_paper_trading_secure_prefs"
        private const val FALLBACK_PREFS_NAME = "bistai_paper_trading_prefs_fallback"
        private const val KEY_BASE_URL = "paper_base_url"
        private const val KEY_API_KEY = "paper_api_key"
        private const val KEY_ACCOUNT_ID = "paper_account_id"
    }

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private val _config = MutableStateFlow(readConfig())
    override val config: StateFlow<PaperTradingConfig> = _config.asStateFlow()

    override fun getBaseUrl(): String =
        normalizePaperTradingBaseUrl(
            prefs.getString(KEY_BASE_URL, Constants.PAPER_TRADING_DEFAULT_BASE_URL).orEmpty()
        )

    override fun getApiKey(): String =
        prefs.getString(KEY_API_KEY, "")?.trim().orEmpty()

    override fun getAccountId(): String? =
        prefs.getString(KEY_ACCOUNT_ID, null)?.trim()?.takeIf { it.isNotEmpty() }

    override fun saveConnectionConfig(baseUrl: String, apiKey: String) {
        val normalizedUrl = normalizePaperTradingBaseUrl(baseUrl)
        val cleanedKey = apiKey.trim()
        prefs.edit()
            .putString(KEY_BASE_URL, normalizedUrl)
            .putString(KEY_API_KEY, cleanedKey)
            .apply()
        _config.value = readConfig()
    }

    override fun saveAccountId(accountId: String) {
        val cleanedId = accountId.trim()
        prefs.edit().putString(KEY_ACCOUNT_ID, cleanedId).apply()
        _config.value = readConfig()
    }

    override fun clearAccountId() {
        prefs.edit().remove(KEY_ACCOUNT_ID).apply()
        _config.value = readConfig()
    }

    private fun readConfig(): PaperTradingConfig = PaperTradingConfig(
        baseUrl = getBaseUrl(),
        apiKey = getApiKey(),
        accountId = getAccountId()
    )
}
