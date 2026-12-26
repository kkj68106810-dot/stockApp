package com.stockapp.data

import com.stockapp.domain.PricePoint
import com.stockapp.domain.QuoteSnapshot
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

class YahooChartParser(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun parse(body: String): QuoteSnapshot {
        val root = json.parseToJsonElement(body).jsonObject
        val chart = root["chart"]?.jsonObject
            ?: throw YahooParseException("chart 객체가 없습니다")
        val error = chart["error"]
        if (error != null && error !is JsonNull) {
            val description = error.jsonObject["description"]?.jsonPrimitive?.contentOrNull
            throw YahooParseException(description ?: "Yahoo Finance 오류")
        }
        val result = chart["result"]?.jsonArray?.firstOrNull()?.jsonObject
            ?: throw YahooParseException("시세 결과가 비어 있습니다")
        val meta = result["meta"]?.jsonObject
            ?: throw YahooParseException("meta가 없습니다")

        val symbol = meta.string("symbol") ?: throw YahooParseException("symbol이 없습니다")
        val price = meta.double("regularMarketPrice")
            ?: throw YahooParseException("regularMarketPrice가 없습니다")
        val previousClose = meta.double("previousClose")
            ?: meta.double("chartPreviousClose")
            ?: price
        val change = price - previousClose
        val changePercent = meta.double("regularMarketChangePercent")
            ?: if (previousClose != 0.0) (change / previousClose) * 100.0 else 0.0

        val timestamps = result["timestamp"].asLongList()
        val quote = result["indicators"]
            ?.jsonObject
            ?.get("quote")
            ?.jsonArray
            ?.firstOrNull()
            ?.jsonObject
        val closes = quote?.get("close").asDoubleList()
        val opens = quote?.get("open").asDoubleList()

        val sparkline = buildList {
            val count = minOf(timestamps.size, closes.size)
            for (i in 0 until count) {
                val close = closes[i] ?: continue
                add(PricePoint(timestamps[i], close))
            }
        }

        val open = meta.double("regularMarketOpen")
            ?: opens.firstOrNull { it != null }

        return QuoteSnapshot(
            symbol = symbol,
            shortName = meta.string("shortName") ?: meta.string("longName") ?: symbol,
            currency = meta.string("currency") ?: "USD",
            exchange = meta.string("fullExchangeName") ?: meta.string("exchangeName") ?: "—",
            price = price,
            previousClose = previousClose,
            change = change,
            changePercent = changePercent,
            open = open,
            dayHigh = meta.double("regularMarketDayHigh"),
            dayLow = meta.double("regularMarketDayLow"),
            volume = meta.long("regularMarketVolume"),
            fiftyTwoWeekHigh = meta.double("fiftyTwoWeekHigh"),
            fiftyTwoWeekLow = meta.double("fiftyTwoWeekLow"),
            marketTimeSec = meta.long("regularMarketTime"),
            sparkline = sparkline,
        )
    }

    private fun JsonObject.string(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull

    private fun JsonObject.double(key: String): Double? =
        this[key]?.asDouble()

    private fun JsonObject.long(key: String): Long? =
        this[key]?.asLong()

    private fun JsonElement?.asDouble(): Double? {
        val primitive = this as? JsonPrimitive ?: return null
        return primitive.doubleOrNull ?: primitive.contentOrNull?.toDoubleOrNull()
    }

    private fun JsonElement?.asLong(): Long? {
        val primitive = this as? JsonPrimitive ?: return null
        return primitive.longOrNull ?: primitive.contentOrNull?.toLongOrNull()
    }

    private fun JsonElement?.asLongList(): List<Long> {
        val array = this as? JsonArray ?: return emptyList()
        return array.mapNotNull { it.asLong() }
    }

    private fun JsonElement?.asDoubleList(): List<Double?> {
        val array = this as? JsonArray ?: return emptyList()
        return array.map { element ->
            if (element is JsonNull) null else element.asDouble()
        }
    }
}

class YahooParseException(message: String) : Exception(message)
