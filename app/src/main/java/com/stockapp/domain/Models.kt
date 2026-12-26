package com.stockapp.domain

import kotlinx.serialization.Serializable

enum class ColorConvention {
    KOREAN,
    US,
}

enum class SortMode {
    MARKET_CAP,
    CHANGE,
    PRICE,
}

enum class ChartRange(
    val yahooRange: String,
    val yahooInterval: String,
) {
    DAY("1d", "5m"),
    WEEK("5d", "15m"),
    MONTH("1mo", "1d"),
    QUARTER("3mo", "1d"),
    YEAR("1y", "1d"),
}

@Serializable
data class PricePoint(
    val timestampSec: Long,
    val close: Double,
)

@Serializable
data class QuoteSnapshot(
    val symbol: String,
    val shortName: String,
    val currency: String,
    val exchange: String,
    val price: Double,
    val previousClose: Double,
    val change: Double,
    val changePercent: Double,
    val open: Double?,
    val dayHigh: Double?,
    val dayLow: Double?,
    val volume: Long?,
    val fiftyTwoWeekHigh: Double?,
    val fiftyTwoWeekLow: Double?,
    val marketTimeSec: Long?,
    val sparkline: List<PricePoint> = emptyList(),
)

@Serializable
data class StockQuote(
    val rank: Int,
    val symbol: String,
    val koreanName: String,
    val englishName: String,
    val quote: QuoteSnapshot,
)

@Serializable
data class IndexQuote(
    val symbol: String,
    val koreanName: String,
    val quote: QuoteSnapshot,
)

@Serializable
data class MarketSnapshot(
    val updatedAtEpochMs: Long,
    val usdKrw: Double?,
    val indices: List<IndexQuote>,
    val stocks: List<StockQuote>,
)

data class RefreshOutcome(
    val snapshot: MarketSnapshot?,
    val fromCache: Boolean,
    val refreshFailed: Boolean,
    val errorMessage: String? = null,
)

data class TrackedStock(
    val rank: Int,
    val symbol: String,
    val koreanName: String,
    val englishName: String,
)

data class TrackedIndex(
    val symbol: String,
    val koreanName: String,
)
