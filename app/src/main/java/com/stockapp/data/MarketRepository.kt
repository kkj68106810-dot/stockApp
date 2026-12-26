package com.stockapp.data

import com.stockapp.domain.ChartRange
import com.stockapp.domain.IndexQuote
import com.stockapp.domain.MarketSnapshot
import com.stockapp.domain.QuoteSnapshot
import com.stockapp.domain.RefreshOutcome
import com.stockapp.domain.StockCatalog
import com.stockapp.domain.StockQuote
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class MarketRepository(
    private val client: ChartClient,
    private val cache: MarketCache,
    private val parser: YahooChartParser = YahooChartParser(),
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    fun loadCached(): MarketSnapshot? = cache.read()

    suspend fun refresh(): RefreshOutcome {
        val cached = cache.read()
        return try {
            val snapshot = fetchSnapshot()
            cache.write(snapshot)
            RefreshOutcome(
                snapshot = snapshot,
                fromCache = false,
                refreshFailed = false,
            )
        } catch (error: Exception) {
            RefreshOutcome(
                snapshot = cached,
                fromCache = cached != null,
                refreshFailed = true,
                errorMessage = error.message,
            )
        }
    }

    suspend fun fetchChart(symbol: String, range: ChartRange): QuoteSnapshot {
        val body = client.fetchChart(symbol, range.yahooRange, range.yahooInterval)
        return parser.parse(body)
    }

    private suspend fun fetchSnapshot(): MarketSnapshot = coroutineScope {
        val stockJobs = StockCatalog.topNasdaq.map { tracked ->
            async {
                val quote = fetchQuote(tracked.symbol, ChartRange.DAY)
                StockQuote(
                    rank = tracked.rank,
                    symbol = tracked.symbol,
                    koreanName = tracked.koreanName,
                    englishName = tracked.englishName,
                    quote = quote,
                )
            }
        }
        val indexJobs = StockCatalog.indices.map { tracked ->
            async {
                val quote = runCatching { fetchQuote(tracked.symbol, ChartRange.DAY) }.getOrNull()
                quote?.let {
                    IndexQuote(
                        symbol = tracked.symbol,
                        koreanName = tracked.koreanName,
                        quote = it,
                    )
                }
            }
        }

        val stocks = stockJobs.awaitAll()
        if (stocks.size != StockCatalog.topNasdaq.size) {
            throw IllegalStateException("상위 종목 시세를 모두 불러오지 못했습니다")
        }
        val indices = indexJobs.awaitAll().filterNotNull()
        val usdKrw = indices.firstOrNull { it.symbol == StockCatalog.usdKrw.symbol }?.quote?.price
        MarketSnapshot(
            updatedAtEpochMs = clock(),
            usdKrw = usdKrw,
            indices = indices,
            stocks = stocks,
        )
    }

    private suspend fun fetchQuote(symbol: String, range: ChartRange): QuoteSnapshot {
        val body = client.fetchChart(symbol, range.yahooRange, range.yahooInterval)
        return parser.parse(body)
    }
}
