package com.stockapp

import com.stockapp.domain.QuoteSnapshot
import com.stockapp.domain.SortMode
import com.stockapp.domain.StockQuote
import com.stockapp.domain.StockSorter
import org.junit.Assert.assertEquals
import org.junit.Test

class StockSorterTest {
    private val stocks = listOf(
        stock(rank = 1, symbol = "NVDA", price = 140.0, changePercent = 0.7),
        stock(rank = 2, symbol = "AAPL", price = 230.0, changePercent = -1.2),
        stock(rank = 3, symbol = "MSFT", price = 420.0, changePercent = 2.5),
    )

    @Test
    fun sortsByMarketCapRank() {
        val shuffled = listOf(stocks[2], stocks[0], stocks[1])
        val sorted = StockSorter.sort(shuffled, SortMode.MARKET_CAP)
        assertEquals(listOf("NVDA", "AAPL", "MSFT"), sorted.map { it.symbol })
    }

    @Test
    fun sortsByChangePercentDescending() {
        val sorted = StockSorter.sort(stocks, SortMode.CHANGE)
        assertEquals(listOf("MSFT", "NVDA", "AAPL"), sorted.map { it.symbol })
    }

    @Test
    fun sortsByPriceDescending() {
        val sorted = StockSorter.sort(stocks, SortMode.PRICE)
        assertEquals(listOf("MSFT", "AAPL", "NVDA"), sorted.map { it.symbol })
    }

    private fun stock(rank: Int, symbol: String, price: Double, changePercent: Double) = StockQuote(
        rank = rank,
        symbol = symbol,
        koreanName = symbol,
        englishName = symbol,
        quote = QuoteSnapshot(
            symbol = symbol,
            shortName = symbol,
            currency = "USD",
            exchange = "NasdaqGS",
            price = price,
            previousClose = price,
            change = 0.0,
            changePercent = changePercent,
            open = price,
            dayHigh = price,
            dayLow = price,
            volume = 1L,
            fiftyTwoWeekHigh = price,
            fiftyTwoWeekLow = price,
            marketTimeSec = 1L,
        ),
    )
}
