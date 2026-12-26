package com.stockapp.ui.detail

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stockapp.R
import com.stockapp.domain.ChartRange
import com.stockapp.domain.PriceFormatter
import com.stockapp.ui.components.PriceChart
import com.stockapp.ui.theme.Accent
import com.stockapp.ui.theme.Graphite
import com.stockapp.ui.theme.GraphiteElevated
import com.stockapp.ui.theme.Hairline
import com.stockapp.ui.theme.LocalChangeColors
import com.stockapp.ui.theme.Obsidian
import com.stockapp.ui.theme.TextMuted
import com.stockapp.ui.theme.TextPrimary
import com.stockapp.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    symbol: String,
    onBack: () -> Unit,
) {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: DetailViewModel = viewModel(
        factory = DetailViewModel.Factory(application, symbol),
        key = symbol,
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stock = state.stock
    val quote = stock?.quote
    val changeColors = LocalChangeColors.current
    val changeColor = changeColors.forChange(quote?.change ?: 0.0)

    Scaffold(
        containerColor = Obsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stock?.symbol ?: symbol, color = TextPrimary)
                        Text(
                            text = stock?.koreanName.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = TextPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Obsidian,
                    titleContentColor = TextPrimary,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            if (quote != null) {
                Text(
                    text = PriceFormatter.usd(quote.price),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                if (state.usdKrw != null) {
                    Text(
                        text = stringResource(
                            R.string.krw_approx,
                            PriceFormatter.compactKrw(quote.price, state.usdKrw!!),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${PriceFormatter.signedChange(quote.change)}  ${PriceFormatter.signedPercent(quote.changePercent)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = changeColor,
                )
            }

            Spacer(Modifier.height(16.dp))
            RangeTabs(selected = state.range, onSelect = viewModel::selectRange)
            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Graphite)
                    .border(1.dp, Hairline, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                val points = state.chartQuote?.sparkline.orEmpty()
                when {
                    state.isChartLoading && points.size < 2 -> {
                        CircularProgressIndicator(color = Accent)
                    }
                    points.size >= 2 -> {
                        PriceChart(
                            points = points,
                            color = changeColor,
                            contentDescription = stringResource(
                                R.string.cd_price_chart,
                                stock?.koreanName ?: symbol,
                            ),
                        )
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.chart_unavailable), color = TextSecondary)
                            TextButton(onClick = viewModel::retryChart) {
                                Text(stringResource(R.string.retry), color = Accent)
                            }
                        }
                    }
                }
                if (state.chartFailed && points.size >= 2) {
                    TextButton(
                        onClick = viewModel::retryChart,
                        modifier = Modifier.align(Alignment.BottomEnd),
                    ) {
                        Text(stringResource(R.string.retry), color = Accent)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            MetricsGrid(
                open = quote?.open,
                high = quote?.dayHigh,
                low = quote?.dayLow,
                previousClose = quote?.previousClose,
                volume = quote?.volume,
                week52High = quote?.fiftyTwoWeekHigh,
                week52Low = quote?.fiftyTwoWeekLow,
                currency = quote?.currency ?: "USD",
                exchange = quote?.exchange ?: "—",
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RangeTabs(selected: ChartRange, onSelect: (ChartRange) -> Unit) {
    val labels = mapOf(
        ChartRange.DAY to stringResource(R.string.range_1d),
        ChartRange.WEEK to stringResource(R.string.range_1w),
        ChartRange.MONTH to stringResource(R.string.range_1mo),
        ChartRange.QUARTER to stringResource(R.string.range_3mo),
        ChartRange.YEAR to stringResource(R.string.range_1y),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ChartRange.entries.forEach { range ->
            FilterChip(
                selected = selected == range,
                onClick = { onSelect(range) },
                label = { Text(labels.getValue(range)) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Graphite,
                    labelColor = TextSecondary,
                    selectedContainerColor = GraphiteElevated,
                    selectedLabelColor = TextPrimary,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected == range,
                    borderColor = Hairline,
                    selectedBorderColor = Accent,
                ),
            )
        }
    }
}

@Composable
private fun MetricsGrid(
    open: Double?,
    high: Double?,
    low: Double?,
    previousClose: Double?,
    volume: Long?,
    week52High: Double?,
    week52Low: Double?,
    currency: String,
    exchange: String,
) {
    val items = listOf(
        stringResource(R.string.metric_open) to PriceFormatter.metricPrice(open, currency),
        stringResource(R.string.metric_high) to PriceFormatter.metricPrice(high, currency),
        stringResource(R.string.metric_low) to PriceFormatter.metricPrice(low, currency),
        stringResource(R.string.metric_prev_close) to PriceFormatter.metricPrice(previousClose, currency),
        stringResource(R.string.metric_volume) to (
            volume?.let { "${PriceFormatter.volume(it)}${stringResource(R.string.volume_suffix)}" } ?: "—"
            ),
        stringResource(R.string.metric_week52_high) to PriceFormatter.metricPrice(week52High, currency),
        stringResource(R.string.metric_week52_low) to PriceFormatter.metricPrice(week52Low, currency),
        stringResource(R.string.metric_currency_exchange) to "$currency · $exchange",
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (label, value) ->
                    MetricCard(label = label, value = value, modifier = Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Graphite)
            .border(1.dp, Hairline, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
    }
}
