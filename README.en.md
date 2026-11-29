<p align="right">
  <a href="README.md">🇹🇷 Türkçe</a> | <b>🇬🇧 English</b>
</p>

# 🤖 BISTAI — AI-Powered Borsa İstanbul Terminal

<p align="center">
  <img src="[https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)"/>
  <img src="[https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)"/>
  <img src="[https://img.shields.io/badge/AI-Gemini%20Flash-4285F4?style=for-the-badge&logo=google&logoColor=white](https://img.shields.io/badge/AI-Gemini%20Flash-4285F4?style=for-the-badge&logo=google&logoColor=white)"/>
  <img src="[https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)"/>
  <img src="[https://img.shields.io/badge/Min%20SDK-26-brightgreen?style=for-the-badge](https://img.shields.io/badge/Min%20SDK-26-brightgreen?style=for-the-badge)"/>
  <img src="[https://img.shields.io/badge/License-GPLv3-blue?style=for-the-badge](https://img.shields.io/badge/License-GPLv3-blue?style=for-the-badge)"/>
</p>

<p align="center">
  <b>Real-time price tracking and Gemini AI-powered financial analysis app for BIST stocks, commodities, crypto, and FX.</b>
</p>

---

## ✨ Features

| Feature | Description |
|---|---|
| 📈 **Live Prices** | Real-time Borsa İstanbul (BIST) stock data via Yahoo Finance API |
| 🤖 **BISTAI Analysis** | News + macro context-aware AI predictions powered by Google Gemini Flash |
| 🔥 **Centralized Analysis Cache** | Cloud Firestore (24-hour TTL) + Room local fallback cache |
| 📰 **Turkish Economy News** | Live news feed parsed from TRT Haber Economy RSS (`XmlPullParser`) |
| 🔐 **Multi-Auth & Portfolio** | Email/Password sign-up & login, Google Sign-In (Credential Manager), and personal portfolio tracking via Cloud Firestore |
| 💬 **AI Chat** | Interactive AI assistant for both general market insights and stock-specific queries |
| ⭐ **Watchlist** | Save and track favorite stocks locally using Room database |
| 🌙 **Dark / Light Theme** | Full Material 3 dynamic theming support |

---

## 📱 Supported Assets

**BIST Stocks:** THYAO, GARAN, SISE, YKBNK, KCHOL, EREGL, AKBNK, ASELS, BIMAS, TUPRS, PGSUS, TOASO, FROTO, SAHOL, TAVHL

**Commodities:** Gold (TRY/gram), Silver (TRY/gram)

**Crypto & FX:** Bitcoin (BTC/USD), US Dollar (USD/TRY)

---

## 🏗️ Tech Stack

```text
📦 BISTAI
├── 🏛️ Architecture     → Clean Architecture (core, di, data, domain, presentation)
├── 🎨 UI               → Jetpack Compose + Material 3
├── 🧠 AI               → Google Gemini Flash (REST API)
├── 📈 Market Data      → Yahoo Finance API (free, no API key required)
├── 📰 News             → TRT Haber Economy RSS (XmlPullParser)
├── 🔥 Cloud & Auth     → Firebase Auth (Email/Password & Google Sign-In / Credential Manager) + Cloud Firestore
├── 💾 Local Database   → Room (StockDao + AnalysisCacheDao)
├── 💉 DI               → Dagger Hilt
├── 🌐 Network          → Retrofit 2 + OkHttp 4
└── ⚡ Async            → Kotlin Coroutines & Flow
```

---

## 🚀 Setup

### Requirements
- Android Studio Hedgehog or newer
- Android SDK 26+

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/mlio-n/BISTAI.git
cd BISTAI

# 2. Add your Gemini API key
echo "GEMINI_API_KEY=your_api_key_here" >> local.properties

# 3. Open in Android Studio and run
```

> **Note:** `local.properties` is listed in `.gitignore` to keep your API key secure.

---

## ⚙️ API Overview

| API | Usage | Limit | Key |
|---|---|---|---|
| **Yahoo Finance** | Stock & asset prices | ✅ Unlimited | ❌ None |
| **TRT Haber Economy RSS** | Turkish economy news | ✅ Unlimited | ❌ None |
| **Firebase (Auth & Firestore)** | Email/Password & Google auth, portfolio & centralized analysis pool | Spark/Blaze plan | ✅ `google-services.json` |
| **Google Gemini Flash** | AI analysis & chat | Free tier / API plan | ✅ Required |

---

## 🗂️ Project Structure

Structured under 5 main layers following **Clean Architecture** principles:

```text
app/src/main/java/com/muzaffer/bistai/
├── BistaiApp.kt                 # Hilt Application class (@HiltAndroidApp)
├── MainActivity.kt              # Single Activity entry point (@AndroidEntryPoint)
├── core/                        # Constants, extension functions, and state/error wrappers
│   ├── Constants.kt             # API URLs, DB name, Firestore collections, and TTL constants
│   ├── Extensions.kt            # Currency, percentage, and stock symbol extensions
│   └── Resource.kt              # Generic network/DB state wrapper (Success/Error/Loading)
├── di/                          # Dagger Hilt Dependency Injection modules
│   ├── DatabaseModule.kt        # Room Database, StockDao, AnalysisCacheDao, and WatchlistModule
│   ├── FirebaseModule.kt        # FirebaseFirestore and FirebaseAuth dependencies
│   ├── NetworkModule.kt         # OkHttp (@YfHttpClient), Retrofit, and API services
│   ├── NewsModule.kt            # NewsRepository binding
│   └── RepositoryModule.kt      # Stock, Analysis, Auth, and Portfolio repository bindings
├── data/                        # Data layer (Remote API, Local DB, Mapper, Repository Impl)
│   ├── local/
│   │   ├── dao/                 # StockDao, AnalysisCacheDao
│   │   ├── database/            # BistaiDatabase (Room)
│   │   ├── entity/              # StockEntity, AnalysisCacheEntity
│   │   └── fake/                # FakeStockDataSource, FakeNewsDataSource
│   ├── mapper/                  # StockMapper (DTO → Domain model mappers)
│   ├── remote/
│   │   ├── dto/                 # StockApiResponse and yf/YfResponse DTO models
│   │   ├── AiApiService.kt      # Gemini Flash REST API client
│   │   ├── RemoteNewsDataSource.kt  # TRT Haber Economy RSS XML parser
│   │   ├── RemoteStockDataSource.kt # Yahoo Finance data source
│   │   ├── StockApiService.kt   # Stock REST API interface
│   │   └── YfApiService.kt      # Yahoo Finance Retrofit interface
│   └── repository/              # Analysis, Auth, News, Portfolio, Stock, Watchlist implementations
├── domain/                      # Business logic layer (Pure Kotlin models, interfaces, UseCases)
│   ├── model/                   # AiPrediction, NewsItem, PortfolioItem, Stock, User
│   ├── repository/              # Analysis, Auth, News, Portfolio, Stock, Watchlist interfaces
│   └── usecase/                 # GetStocksUseCase
└── presentation/                # Presentation layer (Jetpack Compose UI, ViewModel, Navigation, Theme)
    ├── aichat/                  # AiChatScreen, AiChatViewModel
    ├── auth/                    # LoginScreen, AuthViewModel
    ├── components/              # ChatBubble, ChatMessage, ShimmerStockCard
    ├── favorites/               # FavoritesScreen
    ├── navigation/              # BistaiNavGraph, Screen
    ├── portfolio/               # PortfolioScreen, PortfolioViewModel
    ├── splash/                  # SplashActivity
    ├── stockdetail/             # StockDetailScreen, StockDetailViewModel
    └── theme/                   # Color, Theme, Type (Material 3 theme definitions)
```

---

## 🤖 How AI Analysis Works

```text
1. User selects a stock (e.g., THYAO)
        ↓
2. Priority 1: Checks Cloud Firestore (analyses/{SYMBOL}) — if < 24h old, returns immediately and caches to Room
        ↓
3. If stale or missing, fetches latest headlines + macro context from TRT Haber Economy RSS
        ↓
4. Priority 2: Sends prompt to Google Gemini Flash API and generates a structured JSON prediction
        ↓
5. Saves the result to both Cloud Firestore and Room (analysis_cache)
        ↓
6. If the API fails, Priority 3: Falls back to the latest cached analysis in Room 🎯
```

---

## ⚠️ Disclaimer

> This application and its AI-generated analyses are provided for **informational and educational purposes only**. Nothing contained herein constitutes **financial or investment advice**. Always conduct your own research or consult a licensed financial advisor before making investment decisions.

---

## 📄 License

This project is licensed under the [GNU General Public License v3.0 (GPL-3.0)](LICENSE).

---

<p align="center">
  <i>⭐ If you found this project useful, consider giving it a star!</i>
</p>
