package com.stockapp.data

import android.content.Context
import com.stockapp.domain.MarketSnapshot
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface MarketCache {
    fun read(): MarketSnapshot?
    fun write(snapshot: MarketSnapshot)
}

class InMemoryMarketCache(
    initial: MarketSnapshot? = null,
) : MarketCache {
    @Volatile
    private var snapshot: MarketSnapshot? = initial

    override fun read(): MarketSnapshot? = snapshot

    override fun write(snapshot: MarketSnapshot) {
        this.snapshot = snapshot
    }
}

class SharedPreferencesMarketCache(
    context: Context,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
) : MarketCache {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    override fun read(): MarketSnapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return null
        return runCatching { json.decodeFromString<MarketSnapshot>(raw) }.getOrNull()
    }

    override fun write(snapshot: MarketSnapshot) {
        prefs.edit()
            .putString(KEY_SNAPSHOT, json.encodeToString(snapshot))
            .apply()
    }

    companion object {
        private const val PREFS = "market_cache"
        private const val KEY_SNAPSHOT = "last_snapshot"
    }
}

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun colorConvention(): String = prefs.getString(KEY_COLOR, "KOREAN") ?: "KOREAN"

    fun setColorConvention(value: String) {
        prefs.edit().putString(KEY_COLOR, value).apply()
    }

    companion object {
        private const val PREFS = "app_prefs"
        private const val KEY_COLOR = "color_convention"
    }
}
