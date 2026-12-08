package com.muzaffer.bistai.data.remote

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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PaperTradingApi {

    @POST("api/accounts")
    suspend fun createAccount(
        @Body request: CreateAccountRequestDto
    ): AccountResponseDto

    @POST("api/accounts/{accountId}/deposit")
    suspend fun deposit(
        @Path("accountId") accountId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: DepositRequestDto
    ): DepositResponseDto

    @GET("api/accounts/{accountId}")
    suspend fun getAccount(
        @Path("accountId") accountId: String
    ): AccountResponseDto

    @GET("api/accounts/{accountId}/portfolio")
    suspend fun getPortfolio(
        @Path("accountId") accountId: String,
        @Query("prices") prices: String? = null
    ): PortfolioSummaryResponseDto

    @GET("api/accounts/{accountId}/ledger")
    suspend fun getLedger(
        @Path("accountId") accountId: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20,
        @Query("type") type: String? = null,
        @Query("symbol") symbol: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): PagedResponseDto<LedgerTransactionDto>

    @GET("api/accounts/{accountId}/orders/limit")
    suspend fun getLimitOrders(
        @Path("accountId") accountId: String,
        @Query("status") status: String? = null
    ): List<LimitOrderResponseDto>

    @POST("api/orders/buy")
    suspend fun buy(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: BuyOrderRequestDto
    ): OrderResponseDto

    @POST("api/orders/sell")
    suspend fun sell(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: SellOrderRequestDto
    ): OrderResponseDto

    @POST("api/orders/limit")
    suspend fun createLimitOrder(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateLimitOrderRequestDto
    ): LimitOrderResponseDto

    @DELETE("api/orders/limit/{orderId}")
    suspend fun cancelLimitOrder(
        @Path("orderId") orderId: String
    ): LimitOrderResponseDto

    @POST("api/orders/limit/match")
    suspend fun matchLimitOrders(
        @Query("accountId") accountId: String? = null,
        @Query("symbol") symbol: String? = null
    ): MatchLimitOrdersResponseDto

    @GET("api/market/prices")
    suspend fun getMarketPrices(): List<MarketPriceResponseDto>

    @POST("api/market/prices")
    suspend fun setMarketPrice(
        @Body request: UpdateMarketPriceRequestDto
    ): MarketPriceResponseDto
}
