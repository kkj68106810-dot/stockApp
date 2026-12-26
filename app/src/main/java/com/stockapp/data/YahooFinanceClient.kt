package com.stockapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

interface ChartClient {
    suspend fun fetchChart(symbol: String, range: String, interval: String): String
}

class YahooFinanceClient(
    private val httpClient: OkHttpClient = defaultClient(),
    private val hosts: List<String> = listOf(
        "query1.finance.yahoo.com",
        "query2.finance.yahoo.com",
    ),
) : ChartClient {

    override suspend fun fetchChart(symbol: String, range: String, interval: String): String =
        withContext(Dispatchers.IO) {
            var lastError: Exception? = null
            for (host in hosts) {
                try {
                    return@withContext execute(host, symbol, range, interval)
                } catch (error: Exception) {
                    lastError = error
                }
            }
            throw lastError ?: IOException("Yahoo Finance 요청에 실패했습니다")
        }

    private fun execute(host: String, symbol: String, range: String, interval: String): String {
        val encoded = URLEncoder.encode(symbol, StandardCharsets.UTF_8.name())
        val url =
            "https://$host/v8/finance/chart/$encoded?range=$range&interval=$interval&includePrePost=false"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} from $host")
            }
            if (body.isBlank()) {
                throw IOException("빈 응답: $host")
            }
            return body
        }
    }

    companion object {
        const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(12, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}
