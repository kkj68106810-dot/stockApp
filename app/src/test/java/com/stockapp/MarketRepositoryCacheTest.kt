package com.stockapp

import com.stockapp.data.ChartClient
import com.stockapp.data.InMemoryMarketCache
import com.stockapp.data.MarketRepository
import com.stockapp.domain.MarketSnapshot
import com.stockapp.domain.QuoteSnapshot
import com.stockapp.domain.StockQuote
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MarketRepositoryCacheTest {
    @Test
    fun refreshWritesCacheOnSuccess() = runTest {
        val cache = InMemoryMarketCache()
        val repository = MarketRepository(
            client = ScriptedChartClient(successBodies()),
            cache = cache,
            clock = { 1_700_000_000_000L },
        )

        val outcome = repository.refresh()

        assertFalse(outcome.fromCache)
        assertFalse(outcome.refreshFailed)
        assertEquals(10, outcome.snapshot!!.stocks.size)
        assertEquals("NVDA", outcome.snapshot!!.stocks.first().symbol)
        assertEquals(1332.78, outcome.snapshot!!.usdKrw!!, 0.001)
        assertEquals(1_700_000_000_000L, cache.read()!!.updatedAtEpochMs)
    }

    @Test
    fun refreshFallsBackToCacheWhenNetworkFails() = runTest {
        val cached = MarketSnapshot(
            updatedAtEpochMs = 42L,
            usdKrw = 1300.0,
            indices = emptyList(),
            stocks = listOf(
                StockQuote(
                    rank = 1,
                    symbol = "NVDA",
                    koreanName = "엔비디아",
                    englishName = "NVIDIA",
                    quote = QuoteSnapshot(
                        symbol = "NVDA",
                        shortName = "NVIDIA",
                        currency = "USD",
                        exchange = "NasdaqGS",
                        price = 100.0,
                        previousClose = 99.0,
                        change = 1.0,
                        changePercent = 1.01,
                        open = 99.5,
                        dayHigh = 101.0,
                        dayLow = 99.0,
                        volume = 10L,
                        fiftyTwoWeekHigh = 120.0,
                        fiftyTwoWeekLow = 80.0,
                        marketTimeSec = 1L,
                    ),
                ),
            ),
        )
        val cache = InMemoryMarketCache(cached)
        val repository = MarketRepository(
            client = FailingChartClient(),
            cache = cache,
        )

        val outcome = repository.refresh()

        assertTrue(outcome.fromCache)
        assertTrue(outcome.refreshFailed)
        assertEquals(42L, outcome.snapshot!!.updatedAtEpochMs)
        assertEquals(100.0, outcome.snapshot!!.stocks.first().quote.price, 0.0)
        assertEquals(42L, cache.read()!!.updatedAtEpochMs)
    }

    @Test
    fun refreshWithoutCacheReportsFailure() = runTest {
        val repository = MarketRepository(
            client = FailingChartClient(),
            cache = InMemoryMarketCache(),
        )
        val outcome = repository.refresh()
        assertTrue(outcome.refreshFailed)
        assertFalse(outcome.fromCache)
        assertEquals(null, outcome.snapshot)
    }

    private class FailingChartClient : ChartClient {
        override suspend fun fetchChart(symbol: String, range: String, interval: String): String {
            throw IOException("offline")
        }
    }

    private class ScriptedChartClient(
        private val bodies: Map<String, String>,
    ) : ChartClient {
        override suspend fun fetchChart(symbol: String, range: String, interval: String): String {
            return bodies[symbol] ?: error("missing fixture for $symbol")
        }
    }

    private fun successBodies(): Map<String, String> {
        val symbols = listOf(
            "NVDA", "AAPL", "MSFT", "AMZN", "GOOGL", "META", "AVGO", "TSLA", "COST", "NFLX",
            "^IXIC", "^NDX", "KRW=X",
        )
        return symbols.associateWith { symbol ->
            val price = if (symbol == "KRW=X") 1332.78 else 100.0 + symbol.length
            chartJson(symbol, price)
        }
    }

    private fun chartJson(symbol: String, price: Double): String = """
        {
          "chart": {
            "result": [{
              "meta": {
                "currency": "${if (symbol == "KRW=X") "KRW" else "USD"}",
                "symbol": "$symbol",
                "fullExchangeName": "NasdaqGS",
                "regularMarketPrice": $price,
                "previousClose": ${price - 1},
                "regularMarketChangePercent": 1.0,
                "regularMarketDayHigh": ${price + 1},
                "regularMarketDayLow": ${price - 2},
                "regularMarketVolume": 1000,
                "fiftyTwoWeekHigh": ${price + 10},
                "fiftyTwoWeekLow": ${price - 10}
              },
              "timestamp": [1, 2],
              "indicators": { "quote": [{ "open": [${price - 0.5}, $price], "close": [${price - 0.2}, $price] }] }
            }],
            "error": null
          }
        }
    """.trimIndent()
}
