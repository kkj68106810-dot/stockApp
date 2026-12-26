package com.stockapp.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stockapp.data.AppPreferences
import com.stockapp.data.MarketRepository
import com.stockapp.data.SharedPreferencesMarketCache
import com.stockapp.data.YahooFinanceClient
import com.stockapp.domain.ColorConvention
import com.stockapp.domain.MarketSnapshot
import com.stockapp.domain.SortMode
import com.stockapp.domain.StockQuote
import com.stockapp.domain.StockSorter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val snapshot: MarketSnapshot? = null,
    val stocks: List<StockQuote> = emptyList(),
    val sortMode: SortMode = SortMode.MARKET_CAP,
    val colorConvention: ColorConvention = ColorConvention.KOREAN,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val fromCache: Boolean = false,
    val refreshFailed: Boolean = false,
    val errorMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MarketRepository(
        client = YahooFinanceClient(),
        cache = SharedPreferencesMarketCache(application),
    )
    private val prefs = AppPreferences(application)

    private val _state = MutableStateFlow(
        MainUiState(
            colorConvention = runCatching {
                ColorConvention.valueOf(prefs.colorConvention())
            }.getOrDefault(ColorConvention.KOREAN),
        ),
    )
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    init {
        val cached = repository.loadCached()
        if (cached != null) {
            _state.update {
                it.copy(
                    snapshot = cached,
                    stocks = StockSorter.sort(cached.stocks, it.sortMode),
                    isLoading = false,
                    fromCache = true,
                )
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isRefreshing = it.snapshot != null,
                    isLoading = it.snapshot == null,
                    refreshFailed = false,
                )
            }
            val outcome = repository.refresh()
            _state.update { current ->
                val snapshot = outcome.snapshot
                current.copy(
                    snapshot = snapshot,
                    stocks = snapshot?.let { StockSorter.sort(it.stocks, current.sortMode) }.orEmpty(),
                    isLoading = false,
                    isRefreshing = false,
                    fromCache = outcome.fromCache,
                    refreshFailed = outcome.refreshFailed,
                    errorMessage = if (snapshot == null) outcome.errorMessage else null,
                )
            }
        }
    }

    fun setSortMode(mode: SortMode) {
        _state.update { current ->
            current.copy(
                sortMode = mode,
                stocks = current.snapshot?.let { StockSorter.sort(it.stocks, mode) }.orEmpty(),
            )
        }
    }

    fun toggleColorConvention() {
        _state.update { current ->
            val next = if (current.colorConvention == ColorConvention.KOREAN) {
                ColorConvention.US
            } else {
                ColorConvention.KOREAN
            }
            prefs.setColorConvention(next.name)
            current.copy(colorConvention = next)
        }
    }
}
