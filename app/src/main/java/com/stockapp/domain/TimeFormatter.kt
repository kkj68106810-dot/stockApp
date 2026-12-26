package com.stockapp.domain

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TimeFormatter {
    private val seoul: ZoneId = ZoneId.of("Asia/Seoul")
    private val formatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm").withZone(seoul)

    fun kst(epochMs: Long): String = formatter.format(Instant.ofEpochMilli(epochMs))
}
