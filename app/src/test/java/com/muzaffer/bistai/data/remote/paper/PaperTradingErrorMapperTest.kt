package com.muzaffer.bistai.data.remote.paper

import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException

class PaperTradingErrorMapperTest {

    private val mapper = PaperTradingErrorMapper()

    @Test
    fun `maps 401 ProblemDetails to clear Turkish auth message`() {
        val ex = httpException(
            code = 401,
            body = """{"status":401,"title":"Unauthorized","detail":"Invalid API key.","correlationId":"cid-401"}"""
        )

        val mapped = mapper.map(ex)

        assertEquals(401, mapped.statusCode)
        assertEquals("cid-401", mapped.correlationId)
        assertTrue(mapped.userMessage.contains("API anahtarı"))
    }

    @Test
    fun `maps 403 ProblemDetails to ownership denial message`() {
        val ex = httpException(
            code = 403,
            body = """{"status":403,"title":"Forbidden","detail":"Access denied","correlationId":"cid-403"}"""
        )

        val mapped = mapper.map(ex)

        assertEquals(403, mapped.statusCode)
        assertTrue(mapped.userMessage.contains("yetkiniz yok"))
    }

    @Test
    fun `maps 409 Idempotency Conflict to Turkish conflict message`() {
        val ex = httpException(
            code = 409,
            body = """{"status":409,"title":"Idempotency Conflict","detail":"Payload hash mismatch"}"""
        )

        val mapped = mapper.map(ex)

        assertEquals(409, mapped.statusCode)
        assertTrue(mapped.userMessage.contains("işlem anahtarı"))
    }

    @Test
    fun `maps 422 Insufficient Funds to Turkish balance message`() {
        val ex = httpException(
            code = 422,
            body = """{"status":422,"title":"Insufficient Funds","detail":"Not enough cash"}"""
        )

        val mapped = mapper.map(ex)

        assertEquals(422, mapped.statusCode)
        assertTrue(mapped.userMessage.contains("Yetersiz nakit"))
    }

    @Test
    fun `maps 422 Insufficient Shares to Turkish shares message`() {
        val ex = httpException(
            code = 422,
            body = """{"status":422,"title":"Insufficient Shares","detail":"Not enough shares"}"""
        )

        val mapped = mapper.map(ex)

        assertEquals(422, mapped.statusCode)
        assertTrue(mapped.userMessage.contains("Yetersiz hisse"))
    }

    @Test
    fun `maps 429 rate limit with Retry-After header`() {
        val ex = httpException(
            code = 429,
            body = """{"status":429,"title":"Too Many Requests","detail":"Rate limit exceeded"}""",
            headers = Headers.headersOf("Retry-After", "15", "X-Correlation-Id", "cid-429")
        )

        val mapped = mapper.map(ex)

        assertEquals(429, mapped.statusCode)
        assertEquals("cid-429", mapped.correlationId)
        assertTrue(mapped.userMessage.contains("15 saniye"))
    }

    @Test
    fun `maps ConnectException and SocketTimeoutException to user friendly Turkish errors`() {
        val connectMapped = mapper.map(ConnectException("Connection refused"))
        val timeoutMapped = mapper.map(SocketTimeoutException("timeout"))

        assertTrue(connectMapped.userMessage.contains("bağlanılamadı"))
        assertTrue(timeoutMapped.userMessage.contains("zaman aşımına"))
    }

    private fun httpException(
        code: Int,
        body: String,
        headers: Headers = Headers.headersOf()
    ): HttpException {
        val mediaType = "application/problem+json".toMediaType()
        val rawResponse = okhttp3.Response.Builder()
            .code(code)
            .message("Error")
            .protocol(Protocol.HTTP_1_1)
            .request(Request.Builder().url("http://10.0.2.2:5245/api/orders/buy").build())
            .headers(headers)
            .build()
        return HttpException(Response.error<Any>(body.toResponseBody(mediaType), rawResponse))
    }
}
