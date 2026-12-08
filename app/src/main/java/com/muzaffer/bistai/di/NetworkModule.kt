package com.muzaffer.bistai.di

import com.muzaffer.bistai.core.Constants
import com.muzaffer.bistai.data.local.prefs.PaperTradingConfigStore
import com.muzaffer.bistai.data.remote.PaperTradingApi
import com.muzaffer.bistai.data.remote.StockApiService
import com.muzaffer.bistai.data.remote.YfApiService
import com.muzaffer.bistai.data.remote.paper.PaperTradingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class YfHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PaperTradingHttpClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .addHeader("Accept", "application/json")
                        .build()
                )
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    @YfHttpClient
    fun provideYfOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                chain.proceed(
                    chain.request().newBuilder()
                        .addHeader(
                            "User-Agent",
                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                                "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                "Chrome/120.0.0.0 Safari/537.36"
                        )
                        .addHeader("Referer", "https://finance.yahoo.com")
                        .addHeader("Accept", "application/json")
                        .addHeader("Accept-Language", "en-US,en;q=0.9")
                        .build()
                )
            }
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun providePaperTradingInterceptor(
        configStore: PaperTradingConfigStore
    ): PaperTradingInterceptor = PaperTradingInterceptor(configStore)

    @Provides
    @Singleton
    @PaperTradingHttpClient
    fun providePaperTradingOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        paperTradingInterceptor: PaperTradingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(paperTradingInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideStockApiService(retrofit: Retrofit): StockApiService =
        retrofit.create(StockApiService::class.java)

    @Provides
    @Singleton
    fun provideYfApiService(
        @YfHttpClient yfClient: OkHttpClient
    ): YfApiService =
        Retrofit.Builder()
            .baseUrl(Constants.YF_BASE_URL)
            .client(yfClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(YfApiService::class.java)

    @Provides
    @Singleton
    fun providePaperTradingApi(
        @PaperTradingHttpClient paperClient: OkHttpClient
    ): PaperTradingApi =
        Retrofit.Builder()
            .baseUrl(Constants.PAPER_TRADING_DEFAULT_BASE_URL)
            .client(paperClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PaperTradingApi::class.java)
}
