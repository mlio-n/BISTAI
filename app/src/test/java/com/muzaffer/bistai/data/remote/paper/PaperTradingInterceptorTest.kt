package com.muzaffer.bistai.data.remote.paper

import com.muzaffer.bistai.data.local.prefs.PaperTradingConfigStore
import com.muzaffer.bistai.data.local.prefs.normalizePaperTradingBaseUrl
import com.muzaffer.bistai.domain.model.PaperTradingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Call
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class PaperTradingInterceptorTest {

    @Test
    fun `rewrites base url and injects X-Api-Key and X-Correlation-Id headers`() {
        val store = FakeConfigStore(
            baseUrl = "https://paper.bistai.local:8443/v1/",
            apiKey = "dev-bistai-trader-key"
        )
        val interceptor = PaperTradingInterceptor(
            configStore = store,
            correlationIdProvider = { "corr-uuid-123" }
        )
        val original = Request.Builder()
            .url("http://10.0.2.2:5245/api/accounts/acc-1/portfolio?prices=THYAO:280.0")
            .get()
            .build()
        val chain = CapturingChain(original)

        interceptor.intercept(chain)

        val sent = chain.capturedRequest!!
        assertEquals(
            "https://paper.bistai.local:8443/v1/api/accounts/acc-1/portfolio?prices=THYAO:280.0",
            sent.url.toString()
        )
        assertEquals("dev-bistai-trader-key", sent.header("X-Api-Key"))
        assertEquals("corr-uuid-123", sent.header("X-Correlation-Id"))
        assertEquals("application/json", sent.header("Accept"))
    }

    @Test
    fun `preserves explicit X-Correlation-Id and omits blank X-Api-Key`() {
        val store = FakeConfigStore(
            baseUrl = "http://10.0.2.2:5245/",
            apiKey = ""
        )
        val interceptor = PaperTradingInterceptor(
            configStore = store,
            correlationIdProvider = { "generated-id" }
        )
        val original = Request.Builder()
            .url("http://10.0.2.2:5245/api/market/prices")
            .header("X-Correlation-Id", "caller-id")
            .get()
            .build()
        val chain = CapturingChain(original)

        interceptor.intercept(chain)

        val sent = chain.capturedRequest!!
        assertEquals("caller-id", sent.header("X-Correlation-Id"))
        assertEquals(null, sent.header("X-Api-Key"))
    }

    private class FakeConfigStore(
        baseUrl: String,
        apiKey: String
    ) : PaperTradingConfigStore {
        private val _config = MutableStateFlow(
            PaperTradingConfig(
                baseUrl = normalizePaperTradingBaseUrl(baseUrl),
                apiKey = apiKey,
                accountId = null
            )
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

    private class CapturingChain(
        private val initialRequest: Request
    ) : Interceptor.Chain {
        var capturedRequest: Request? = null

        override fun request(): Request = initialRequest

        override fun proceed(request: Request): Response {
            capturedRequest = request
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .build()
        }

        override fun call(): Call = throw UnsupportedOperationException()
        override fun connectTimeoutMillis(): Int = 30_000
        override fun connection(): Connection? = null
        override fun readTimeoutMillis(): Int = 30_000
        override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
        override fun writeTimeoutMillis(): Int = 30_000
    }
}
