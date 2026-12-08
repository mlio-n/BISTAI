package com.muzaffer.bistai.data.remote.paper

import com.google.gson.Gson
import com.muzaffer.bistai.data.remote.dto.paper.ProblemDetailsDto
import com.muzaffer.bistai.domain.model.PaperTradingException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaperTradingErrorMapper @Inject constructor() {

    private val gson = Gson()

    fun map(throwable: Throwable): PaperTradingException {
        if (throwable is PaperTradingException) return throwable

        return when (throwable) {
            is HttpException -> mapHttpException(throwable)
            is UnknownHostException,
            is ConnectException -> PaperTradingException(
                statusCode = null,
                userMessage = "Paper Trading sunucusuna bağlanılamadı. Sunucunun çalıştığını ve Base URL ayarını kontrol edin."
            )
            is SocketTimeoutException -> PaperTradingException(
                statusCode = null,
                userMessage = "Paper Trading sunucusu zaman aşımına uğradı. Lütfen tekrar deneyin."
            )
            is IOException -> PaperTradingException(
                statusCode = null,
                userMessage = "Ağ bağlantısı kurulamadı. Base URL ve bağlantıyı kontrol edin."
            )
            else -> PaperTradingException(
                statusCode = null,
                userMessage = throwable.localizedMessage ?: "Beklenmeyen bir hata oluştu."
            )
        }
    }

    private fun mapHttpException(exception: HttpException): PaperTradingException {
        val code = exception.code()
        val rawBody = runCatching { exception.response()?.errorBody()?.string() }.getOrNull()
        val problem = rawBody?.takeIf { it.isNotBlank() }?.let { body ->
            runCatching { gson.fromJson(body, ProblemDetailsDto::class.java) }.getOrNull()
        }
        val correlationId = problem?.correlationId
            ?: exception.response()?.headers()?.get(PaperTradingInterceptor.HEADER_CORRELATION_ID)
        val retryAfter = exception.response()?.headers()?.get("Retry-After")?.trim()

        val message = when (code) {
            401 -> "API anahtarı eksik veya geçersiz (401). Ayarlardan X-Api-Key değerini kontrol edin."
            403 -> "Bu sanal hesaba erişim yetkiniz yok (403). API anahtarınızın bu hesabın sahibiyle eşleştiğinden emin olun."
            404 -> mapNotFound(problem)
            409 -> mapConflict(problem)
            422 -> mapUnprocessableEntity(problem)
            429 -> if (!retryAfter.isNullOrBlank()) {
                "Çok fazla istek gönderildi (429). Lütfen $retryAfter saniye bekleyip tekrar deneyin."
            } else {
                "Çok fazla istek gönderildi (429). Lütfen biraz bekleyip tekrar deneyin."
            }
            400 -> mapBadRequest(problem)
            in 500..599 -> "Paper Trading sunucusunda hata oluştu ($code). Lütfen biraz sonra tekrar deneyin."
            else -> problem?.detail?.takeIf { it.isNotBlank() }
                ?: "Sunucudan hata yanıtı alındı ($code)."
        }

        return PaperTradingException(
            statusCode = code,
            userMessage = message,
            correlationId = correlationId
        )
    }

    private fun mapNotFound(problem: ProblemDetailsDto?): String {
        val title = problem?.title.orEmpty()
        val detail = problem?.detail.orEmpty()
        return when {
            title.contains("Account", ignoreCase = true) ||
                detail.contains("account", ignoreCase = true) ->
                "Sanal hesap bulunamadı (404). Yeni bir hesap oluşturabilirsiniz."
            title.contains("Limit Order", ignoreCase = true) ||
                detail.contains("limit order", ignoreCase = true) ->
                "Limit emir bulunamadı (404)."
            else -> "İstenen kayıt bulunamadı (404)."
        }
    }

    private fun mapConflict(problem: ProblemDetailsDto?): String {
        val title = problem?.title.orEmpty()
        val detail = problem?.detail.orEmpty()
        return when {
            title.contains("Idempotency", ignoreCase = true) ||
                detail.contains("Idempotency", ignoreCase = true) ->
                "İşlem çakışması (409): Bu işlem anahtarı farklı emir parametreleriyle daha önce kullanılmış."
            title.contains("Invalid Order State", ignoreCase = true) ->
                "Emir durumu artık bu işlem için uygun değil (409)."
            title.contains("Concurrency", ignoreCase = true) ->
                "Hesap verisi eşzamanlı güncellendi (409). Lütfen yenileyip tekrar deneyin."
            else -> "İşlem çakışması oluştu (409). Lütfen bilgileri yenileyip tekrar deneyin."
        }
    }

    private fun mapUnprocessableEntity(problem: ProblemDetailsDto?): String {
        val title = problem?.title.orEmpty()
        val detail = problem?.detail.orEmpty()
        return when {
            title.contains("Insufficient Funds", ignoreCase = true) ||
                detail.contains("insufficient funds", ignoreCase = true) ||
                detail.contains("cash", ignoreCase = true) ->
                "Yetersiz nakit bakiye (422). Sanal TRY yatırabilir veya lot miktarını azaltabilirsiniz."
            title.contains("Insufficient Shares", ignoreCase = true) ||
                detail.contains("insufficient shares", ignoreCase = true) ||
                detail.contains("shares", ignoreCase = true) ->
                "Yetersiz hisse adedi (422). Sahip olduğunuz lottan fazla satış yapamazsınız."
            else -> "İşlem finansal kurallara uymuyor (422)."
        }
    }

    private fun mapBadRequest(problem: ProblemDetailsDto?): String {
        val validationError = problem?.errors?.values?.flatten()?.firstOrNull { it.isNotBlank() }
        val detail = problem?.detail?.takeIf { it.isNotBlank() }
        val raw = validationError ?: detail
        return if (raw != null) {
            "Geçersiz istek (400): $raw"
        } else {
            "Girilen işlem bilgileri geçersiz (400)."
        }
    }
}
