package com.stockapp.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stockapp.data.MarketRepository
import com.stockapp.data.SharedPreferencesMarketCache
import com.stockapp.data.YahooFinanceClient
import com.stockapp.domain.ChartRange
import com.stockapp.domain.QuoteSnapshot
import com.stockapp.domain.StockCatalog
import com.stockapp.domain.StockQuote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val stock: StockQuote? = null,
    val usdKrw: Double? = null,
    val range: ChartRange = ChartRange.DAY,
    val chartQuote: QuoteSnapshot? = null,
    val isChartLoading: Boolean = true,
    val chartFailed: Boolean = false,
)

class DetailViewModel(
    application: Application,
    private val symbol: String,
) : AndroidViewModel(application) {
    private val repository = MarketRepository(
        client = YahooFinanceClient(),
        cache = SharedPreferencesMarketCache(application),
    )

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        val cached = repository.loadCached()
        val stock = cached?.stocks?.firstOrNull { it.symbol.equals(symbol, ignoreCase = true) }
            ?: StockCatalog.stockBySymbol(symbol)?.let { tracked ->
                cached?.stocks?.firstOrNull { it.rank == tracked.rank }
            }
        _state.update {
            it.copy(
                stock = stock,
                usdKrw = cached?.usdKrw,
                chartQuote = stock?.quote,
                isChartLoading = true,
            )
        }
        loadChart(ChartRange.DAY)
    }

    fun selectRange(range: ChartRange) {
        if (_state.value.range == range && !_state.value.chartFailed) return
        loadChart(range)
    }

    fun retryChart() {
        loadChart(_state.value.range)
    }

    private fun loadChart(range: ChartRange) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    range = range,
                    isChartLoading = true,
                    chartFailed = false,
                )
            }
            val result = runCatching { repository.fetchChart(symbol, range) }
            _state.update { current ->
                val quote = result.getOrNull()
                current.copy(
                    chartQuote = quote ?: current.chartQuote.takeIf { range == ChartRange.DAY },
                    isChartLoading = false,
                    chartFailed = quote == null,
                    stock = current.stock?.let { existing ->
                        if (quote != null && range == ChartRange.DAY) {
                            existing.copy(quote = quote)
                        } else {
                            existing
                        }
                    },
                )
            }
        }
    }

    class Factory(
        private val application: Application,
        private val symbol: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailViewModel(application, symbol) as T
        }
    }
}
