package com.stockapp.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

object PriceFormatter {
    private val usSymbols = DecimalFormatSymbols(Locale.US)

    private val usdFormat = DecimalFormat("#,##0.00", usSymbols)
    private val indexFormat = DecimalFormat("#,##0.00", usSymbols)
    private val fxFormat = DecimalFormat("#,##0.00", usSymbols)
    private val krwFormat = DecimalFormat("#,##0", usSymbols)
    private val percentFormat = DecimalFormat("0.00", usSymbols)
    private val volumeFormat = DecimalFormat("#,##0", usSymbols)

    fun usd(value: Double): String = "$${usdFormat.format(value)}"

    fun index(value: Double): String = indexFormat.format(value)

    fun usdKrwRate(value: Double): String = "${fxFormat.format(value)}원"

    fun krw(value: Double): String = "₩${krwFormat.format(value)}"

    fun compactKrw(usdPrice: Double, usdKrw: Double): String {
        val krw = usdPrice * usdKrw
        val absValue = abs(krw)
        return when {
            absValue >= 100_000_000 -> {
                val eok = krw / 100_000_000.0
                "₩${DecimalFormat("#,##0.00", usSymbols).format(eok)}억"
            }
            absValue >= 10_000 -> {
                val man = krw / 10_000.0
                "₩${DecimalFormat("#,##0.0", usSymbols).format(man)}만"
            }
            else -> krw(krw)
        }
    }

    fun signedChange(value: Double, asIndex: Boolean = false): String {
        val formatted = if (asIndex) indexFormat.format(abs(value)) else usdFormat.format(abs(value))
        val sign = when {
            value > 0 -> "+"
            value < 0 -> "-"
            else -> ""
        }
        return if (asIndex) "$sign$formatted" else "$sign$$formatted"
    }

    fun signedPercent(value: Double): String {
        val sign = when {
            value > 0 -> "+"
            value < 0 -> "-"
            else -> ""
        }
        return "$sign${percentFormat.format(abs(value))}%"
    }

    fun volume(value: Long): String = volumeFormat.format(value)

    fun metricPrice(value: Double?, currency: String): String {
        if (value == null) return "—"
        return if (currency.equals("KRW", ignoreCase = true)) {
            usdKrwRate(value)
        } else {
            usd(value)
        }
    }
}
