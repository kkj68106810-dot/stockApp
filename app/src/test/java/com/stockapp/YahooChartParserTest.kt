package com.stockapp

import com.stockapp.data.YahooChartParser
import com.stockapp.data.YahooParseException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class YahooChartParserTest {
    private val parser = YahooChartParser()

    @Test
    fun parsesQuoteMetaAndSparkline() {
        val quote = parser.parse(SAMPLE_NVDA)
        assertEquals("NVDA", quote.symbol)
        assertEquals(141.83, quote.price, 0.0001)
        assertEquals(140.81, quote.previousClose, 0.0001)
        assertEquals(1.02, quote.change, 0.0001)
        assertEquals(0.724, quote.changePercent, 0.0001)
        assertEquals(140.03, quote.open!!, 0.0001)
        assertEquals(143.57, quote.dayHigh!!, 0.0001)
        assertEquals(139.89, quote.dayLow!!, 0.0001)
        assertEquals(116821516L, quote.volume)
        assertEquals(243.37, quote.fiftyTwoWeekHigh!!, 0.0001)
        assertEquals(118.25, quote.fiftyTwoWeekLow!!, 0.0001)
        assertEquals("USD", quote.currency)
        assertEquals("NasdaqGS", quote.exchange)
        assertEquals(3, quote.sparkline.size)
        assertEquals(141.83, quote.sparkline.last().close, 0.0001)
    }

    @Test
    fun skipsNullClosesInSparkline() {
        val quote = parser.parse(SAMPLE_WITH_NULLS)
        assertEquals(2, quote.sparkline.size)
        assertEquals(10.0, quote.sparkline[0].close, 0.0)
        assertEquals(12.0, quote.sparkline[1].close, 0.0)
    }

    @Test
    fun throwsOnYahooErrorPayload() {
        try {
            parser.parse("""{"chart":{"result":null,"error":{"code":"Not Found","description":"No data found"}}}""")
            throw AssertionError("expected parse failure")
        } catch (error: YahooParseException) {
            assertTrue(error.message!!.contains("No data found"))
        }
    }

    companion object {
        private val SAMPLE_NVDA = """
            {
              "chart": {
                "result": [{
                  "meta": {
                    "currency": "USD",
                    "symbol": "NVDA",
                    "exchangeName": "NMS",
                    "fullExchangeName": "NasdaqGS",
                    "regularMarketPrice": 141.83,
                    "regularMarketChangePercent": 0.724,
                    "fiftyTwoWeekHigh": 243.37,
                    "fiftyTwoWeekLow": 118.25,
                    "regularMarketDayHigh": 143.57,
                    "regularMarketDayLow": 139.89,
                    "regularMarketVolume": 116821516,
                    "previousClose": 140.81,
                    "chartPreviousClose": 140.81,
                    "regularMarketTime": 1798135200,
                    "shortName": "NVIDIA Corporation"
                  },
                  "timestamp": [1, 2, 3],
                  "indicators": {
                    "quote": [{
                      "open": [140.03, 141.0, 141.5],
                      "high": [141.0, 142.0, 143.0],
                      "low": [139.0, 140.0, 141.0],
                      "close": [141.9, 141.4, 141.83],
                      "volume": [1, 2, 3]
                    }]
                  }
                }],
                "error": null
              }
            }
        """.trimIndent()

        private val SAMPLE_WITH_NULLS = """
            {
              "chart": {
                "result": [{
                  "meta": {
                    "currency": "USD",
                    "symbol": "AAPL",
                    "regularMarketPrice": 12.0,
                    "previousClose": 11.0
                  },
                  "timestamp": [1, 2, 3],
                  "indicators": {
                    "quote": [{
                      "open": [10.0, null, 11.5],
                      "close": [10.0, null, 12.0]
                    }]
                  }
                }],
                "error": null
              }
            }
        """.trimIndent()
    }
}
