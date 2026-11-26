package com.muzaffer.bistai.core

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

private val turkishLocale = Locale("tr", "TR")
private val turkishSymbols = DecimalFormatSymbols(turkishLocale)

private val bistCompanyNames = mapOf(
    "THYAO" to "Türk Hava Yolları",
    "GARAN" to "Garanti BBVA",
    "SISE" to "Şişecam",
    "YKBNK" to "Yapı Kredi",
    "KCHOL" to "Koç Holding",
    "EREGL" to "Erdemir",
    "AKBNK" to "Akbank",
    "ASELS" to "Aselsan",
    "BIMAS" to "BİM Mağazalar",
    "TUPRS" to "Tüpraş",
    "PGSUS" to "Pegasus",
    "TOASO" to "Tofaş",
    "FROTO" to "Ford Otosan",
    "SAHOL" to "Sabancı Holding",
    "TAVHL" to "TAV Havalimanları",
    "ISCTR" to "İş Bankası (C)",
    "TCELL" to "Turkcell",
    "TTKOM" to "Türk Telekom",
    "MGROS" to "Migros",
    "ASTOR" to "Astor Enerji",
    "SASA" to "Sasa Polyester",
    "HEKTS" to "Hektaş",
    "PETKM" to "Petkim",
    "EKGYO" to "Emlak Konut GYO",
    "KOZAL" to "Koza Altın",
    "KOZAA" to "Koza Anadolu Metal",
    "ENKAI" to "Enka İnşaat",
    "ARCLK" to "Arçelik",
    "KRDMD" to "Kardemir (D)",
    "GUBRF" to "Gübre Fabrikaları",
    "HALKB" to "Halkbank",
    "VAKBN" to "VakıfBank",
    "ALARK" to "Alarko Holding",
    "DOHOL" to "Doğan Holding",
    "SOKM" to "Şok Marketler",
    "ULKER" to "Ülker Bisküvi",
    "CCOLA" to "Coca-Cola İçecek",
    "AEFES" to "Anadolu Efes",
    "AGHOL" to "AG Anadolu Grubu",
    "DOAS" to "Doğuş Otomotiv",
    "OTKAR" to "Otokar",
    "TTRAK" to "Türk Traktör",
    "TMSN" to "Tümosan",
    "KARSN" to "Karsan",
    "VESTL" to "Vestel",
    "VESBE" to "Vestel Beyaz Eşya",
    "CIMSA" to "Çimsa",
    "OYAKC" to "Oyak Çimento",
    "AKCNS" to "Akçansa",
    "BRSAN" to "Borusan Birleşik Boru",
    "BRYAT" to "Borusan Yatırım",
    "ISDMR" to "İskenderun Demir Çelik",
    "SARKY" to "Sarkuysan",
    "EUPWR" to "Europower Enerji",
    "GESAN" to "Girişim Elektrik",
    "SMRTG" to "Smart Güneş Enerjisi",
    "KONTR" to "Kontrolmatik",
    "YEOTK" to "Yeo Teknoloji",
    "CWENE" to "CW Enerji",
    "ALFAS" to "Alfa Solar Enerji",
    "ENERY" to "Enerya Enerji",
    "AHGAZ" to "Ahlatcı Doğal Gaz",
    "AKSEN" to "Aksa Enerji",
    "AKSA" to "Aksa Akrilik",
    "ODAS" to "Odaş Elektrik",
    "ZOREN" to "Zorlu Enerji",
    "ENJSA" to "Enerjisa Enerji",
    "GWIND" to "Galata Wind",
    "AYDEM" to "Aydem Enerji",
    "CANTE" to "Çan2 Termik",
    "MAVI" to "Mavi Giyim",
    "MPARK" to "MLP Care (Medical Park)",
    "LOGO" to "Logo Yazılım",
    "MIATK" to "Mia Teknoloji",
    "REEDR" to "Reeder Teknoloji",
    "SDTTR" to "SDT Uzay ve Savunma",
    "PAPIL" to "Papilon Savunma",
    "VBTS" to "VBT Yazılım",
    "ARDYZ" to "ARD Bilişim",
    "INDES" to "İndeks Bilgisayar",
    "TKFEN" to "Tekfen Holding",
    "BERA" to "Bera Holding",
    "GLYHO" to "Global Yatırım Holding",
    "NTHOL" to "Net Holding",
    "ECILC" to "Eczacıbaşı İlaç",
    "SELEC" to "Selçuk Ecza",
    "DEVA" to "Deva Holding",
    "GENIL" to "Gen İlaç",
    "ISGYO" to "İş GYO",
    "TRGYO" to "Torunlar GYO",
    "ZRGYO" to "Ziraat GYO",
    "ISMEN" to "İş Yatırım",
    "INFO" to "İnfo Yatırım",
    "TSKB" to "TSKB",
    "ALBRK" to "Albaraka Türk",
    "SKBNK" to "Şekerbank",
    "TURSG" to "Türkiye Sigorta",
    "ANSGR" to "Anadolu Sigorta",
    "AGESA" to "AgeSA Hayat ve Emeklilik",
    "TABGD" to "TAB Gıda"
)

val defaultBistSymbols: List<String> = bistCompanyNames.keys.map { "$it.IS" }

fun Double.formatTrCurrency(includeSign: Boolean = false): String {
    val formatter = DecimalFormat("#,##0.00", turkishSymbols)
    val prefix = when {
        this < 0.0 -> "−₺"
        includeSign -> "+₺"
        else -> "₺"
    }
    return prefix + formatter.format(abs(this))
}

fun Double.formatTrPercent(includeSign: Boolean = true): String {
    val formatter = DecimalFormat("#,##0.00", turkishSymbols)
    val sign = when {
        !includeSign -> ""
        this >= 0.0 -> "+"
        else -> "−"
    }
    return "$sign%${formatter.format(abs(this))}"
}

fun Double.formatTrLot(): String {
    return if (this % 1.0 == 0.0) {
        val intFormatter = DecimalFormat("#,##0", turkishSymbols)
        "${intFormatter.format(toLong())} lot"
    } else {
        val decFormatter = DecimalFormat("#,##0.##", turkishSymbols)
        "${decFormatter.format(this)} lot"
    }
}

fun String.toCleanBistName(fallback: String? = null): String {
    val key = trim().uppercase().removeSuffix(".IS")
    return bistCompanyNames[key] ?: fallback?.takeIf { it.isNotBlank() } ?: key
}

fun Double.toCurrencyString(): String = formatTrCurrency()

fun Double.toPercentString(includeSign: Boolean = true): String = formatTrPercent(includeSign)

fun String.toYahooSymbol(): String =
    if (endsWith(".IS")) this else "$this.IS"

fun String.cleanYahooSymbol(): String =
    replace(".IS", "")
