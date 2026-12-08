package com.muzaffer.bistai.data.remote.paper

import com.muzaffer.bistai.data.local.prefs.PaperTradingConfigStore
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import java.util.UUID

class PaperTradingInterceptor(
    private val configStore: PaperTradingConfigStore,
    private val correlationIdProvider: () -> String = { UUID.randomUUID().toString() }
) : Interceptor {

    companion object {
        const val HEADER_API_KEY = "X-Api-Key"
        const val HEADER_CORRELATION_ID = "X-Correlation-Id"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val parsedBaseUrl = configStore.getBaseUrl().toHttpUrlOrNull()

        val updatedUrl = if (parsedBaseUrl != null) {
            val builder = parsedBaseUrl.newBuilder()
            originalRequest.url.encodedPathSegments.forEach { segment ->
                if (segment.isNotEmpty()) {
                    builder.addEncodedPathSegment(segment)
                }
            }
            builder.encodedQuery(originalRequest.url.encodedQuery)
            builder.build()
        } else {
            originalRequest.url
        }

        val requestBuilder = originalRequest.newBuilder().url(updatedUrl)

        if (originalRequest.header("Accept").isNullOrBlank()) {
            requestBuilder.header("Accept", "application/json")
        }

        if (originalRequest.header(HEADER_CORRELATION_ID).isNullOrBlank()) {
            requestBuilder.header(HEADER_CORRELATION_ID, correlationIdProvider())
        }

        val apiKey = configStore.getApiKey()
        if (apiKey.isNotBlank() && originalRequest.header(HEADER_API_KEY).isNullOrBlank()) {
            requestBuilder.header(HEADER_API_KEY, apiKey)
        }

        return chain.proceed(requestBuilder.build())
    }
}
