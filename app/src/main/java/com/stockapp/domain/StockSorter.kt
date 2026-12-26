package com.stockapp.domain

object StockSorter {
    fun sort(stocks: List<StockQuote>, mode: SortMode): List<StockQuote> {
        return when (mode) {
            SortMode.MARKET_CAP -> stocks.sortedBy { it.rank }
            SortMode.CHANGE -> stocks.sortedWith(
                compareByDescending<StockQuote> { it.quote.changePercent }
                    .thenBy { it.rank },
            )
            SortMode.PRICE -> stocks.sortedWith(
                compareByDescending<StockQuote> { it.quote.price }
                    .thenBy { it.rank },
            )
        }
    }
}
