package com.stockapp.domain

object StockCatalog {
    val topNasdaq: List<TrackedStock> = listOf(
        TrackedStock(1, "NVDA", "엔비디아", "NVIDIA"),
        TrackedStock(2, "AAPL", "애플", "Apple"),
        TrackedStock(3, "MSFT", "마이크로소프트", "Microsoft"),
        TrackedStock(4, "AMZN", "아마존", "Amazon"),
        TrackedStock(5, "GOOGL", "알파벳", "Alphabet"),
        TrackedStock(6, "META", "메타", "Meta"),
        TrackedStock(7, "AVGO", "브로드컴", "Broadcom"),
        TrackedStock(8, "TSLA", "테슬라", "Tesla"),
        TrackedStock(9, "COST", "코스트코", "Costco"),
        TrackedStock(10, "NFLX", "넷플릭스", "Netflix"),
    )

    val nasdaqComposite = TrackedIndex("^IXIC", "나스닥 종합")
    val nasdaq100 = TrackedIndex("^NDX", "나스닥 100")
    val usdKrw = TrackedIndex("KRW=X", "원/달러")

    val indices: List<TrackedIndex> = listOf(nasdaqComposite, nasdaq100, usdKrw)

    fun stockBySymbol(symbol: String): TrackedStock? =
        topNasdaq.firstOrNull { it.symbol.equals(symbol, ignoreCase = true) }
}
