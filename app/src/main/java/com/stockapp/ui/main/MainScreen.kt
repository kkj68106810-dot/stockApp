package com.stockapp.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.stockapp.R
import com.stockapp.domain.ColorConvention
import com.stockapp.domain.IndexQuote
import com.stockapp.domain.PriceFormatter
import com.stockapp.domain.SortMode
import com.stockapp.domain.StockCatalog
import com.stockapp.domain.StockQuote
import com.stockapp.domain.TimeFormatter
import com.stockapp.ui.components.SparklineChart
import com.stockapp.ui.theme.Accent
import com.stockapp.ui.theme.BadgeCached
import com.stockapp.ui.theme.BadgeError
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
fun MainScreen(
    onStockClick: (String) -> Unit,
    viewModel: MainViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        containerColor = Obsidian,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopBar(
                updatedAtEpochMs = state.snapshot?.updatedAtEpochMs,
                fromCache = state.fromCache,
                refreshFailed = state.refreshFailed,
                colorConvention = state.colorConvention,
                onRefresh = viewModel::refresh,
                onToggleColor = viewModel::toggleColorConvention,
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                state.isLoading && state.snapshot == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Accent)
                            Spacer(Modifier.height(12.dp))
                            Text(stringResource(R.string.loading), color = TextSecondary)
                        }
                    }
                }
                state.snapshot == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.empty_error),
                                color = TextSecondary,
                            )
                            TextButton(onClick = viewModel::refresh) {
                                Text(stringResource(R.string.retry), color = Accent)
                            }
                        }
                    }
                }
                else -> {
                    StockList(
                        state = state,
                        onSort = viewModel::setSortMode,
                        onRetry = viewModel::refresh,
                        onStockClick = onStockClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    updatedAtEpochMs: Long?,
    fromCache: Boolean,
    refreshFailed: Boolean,
    colorConvention: ColorConvention,
    onRefresh: () -> Unit,
    onToggleColor: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Obsidian)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (updatedAtEpochMs != null) {
                            stringResource(R.string.updated_at, TimeFormatter.kst(updatedAtEpochMs))
                        } else {
                            stringResource(R.string.updated_unknown)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    if (fromCache) {
                        Spacer(Modifier.width(8.dp))
                        StatusBadge(text = stringResource(R.string.badge_cached), background = BadgeCached)
                    }
                    if (refreshFailed) {
                        Spacer(Modifier.width(6.dp))
                        StatusBadge(text = stringResource(R.string.badge_refresh_failed), background = BadgeError)
                    }
                }
            }
            IconButton(onClick = onToggleColor) {
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = stringResource(R.string.cd_color_toggle),
                    tint = TextPrimary,
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = stringResource(R.string.cd_refresh),
                    tint = TextPrimary,
                )
            }
        }
        Text(
            text = if (colorConvention == ColorConvention.KOREAN) {
                stringResource(R.string.color_style_korean)
            } else {
                stringResource(R.string.color_style_us)
            },
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
        if (refreshFailed) {
            TextButton(
                onClick = onRefresh,
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(stringResource(R.string.retry), color = Accent)
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, background: androidx.compose.ui.graphics.Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = TextPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun StockList(
    state: MainUiState,
    onSort: (SortMode) -> Unit,
    onRetry: () -> Unit,
    onStockClick: (String) -> Unit,
) {
    val snapshot = state.snapshot ?: return
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            IndexStrip(indices = snapshot.indices)
        }
        item {
            SortRow(selected = state.sortMode, onSort = onSort)
        }
        if (state.refreshFailed) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.badge_refresh_failed),
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    TextButton(onClick = onRetry) {
                        Text(stringResource(R.string.retry), color = Accent)
                    }
                }
            }
        }
        itemsIndexed(state.stocks, key = { _, item -> item.symbol }) { index, stock ->
            StockRow(
                displayRank = index + 1,
                stock = stock,
                usdKrw = snapshot.usdKrw,
                onClick = { onStockClick(stock.symbol) },
            )
        }
    }
}

@Composable
private fun IndexStrip(indices: List<IndexQuote>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val cards = listOf(
            StockCatalog.nasdaqComposite.symbol to stringResource(R.string.index_nasdaq),
            StockCatalog.nasdaq100.symbol to stringResource(R.string.index_ndx),
            StockCatalog.usdKrw.symbol to stringResource(R.string.index_usdkrw),
        )
        cards.forEach { (symbol, label) ->
            val quote = indices.firstOrNull { it.symbol == symbol }
            IndexCard(
                label = label,
                quote = quote,
                isFx = symbol == StockCatalog.usdKrw.symbol,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun IndexCard(
    label: String,
    quote: IndexQuote?,
    isFx: Boolean,
    modifier: Modifier = Modifier,
) {
    val changeColors = LocalChangeColors.current
    val change = quote?.quote?.change ?: 0.0
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Graphite)
            .border(1.dp, Hairline, RoundedCornerShape(14.dp))
            .padding(10.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
        Spacer(Modifier.height(6.dp))
        Text(
            text = quote?.quote?.price?.let {
                if (isFx) PriceFormatter.usdKrwRate(it) else PriceFormatter.index(it)
            } ?: "—",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = quote?.quote?.changePercent?.let { PriceFormatter.signedPercent(it) } ?: "—",
            style = MaterialTheme.typography.labelSmall,
            color = if (quote == null) TextMuted else changeColors.forChange(change),
        )
    }
}

@Composable
private fun SortRow(selected: SortMode, onSort: (SortMode) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SortChip(stringResource(R.string.sort_market_cap), selected == SortMode.MARKET_CAP) {
            onSort(SortMode.MARKET_CAP)
        }
        SortChip(stringResource(R.string.sort_change), selected == SortMode.CHANGE) {
            onSort(SortMode.CHANGE)
        }
        SortChip(stringResource(R.string.sort_price), selected == SortMode.PRICE) {
            onSort(SortMode.PRICE)
        }
    }
}

@Composable
private fun SortChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Graphite,
            labelColor = TextSecondary,
            selectedContainerColor = GraphiteElevated,
            selectedLabelColor = TextPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Hairline,
            selectedBorderColor = Accent,
        ),
    )
}

@Composable
private fun StockRow(
    displayRank: Int,
    stock: StockQuote,
    usdKrw: Double?,
    onClick: () -> Unit,
) {
    val changeColors = LocalChangeColors.current
    val changeColor = changeColors.forChange(stock.quote.change)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Graphite)
            .border(1.dp, Hairline, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(GraphiteElevated),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.rank_badge, displayRank),
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stock.symbol,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
            Text(
                text = "${stock.koreanName} · ${stock.englishName}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SparklineChart(
            points = stock.quote.sparkline,
            color = changeColor,
            contentDescription = stringResource(R.string.cd_sparkline, stock.koreanName),
            modifier = Modifier
                .width(64.dp)
                .height(32.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = PriceFormatter.usd(stock.quote.price),
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
            if (usdKrw != null) {
                Text(
                    text = PriceFormatter.compactKrw(stock.quote.price, usdKrw),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${PriceFormatter.signedChange(stock.quote.change)}  ${PriceFormatter.signedPercent(stock.quote.changePercent)}",
                style = MaterialTheme.typography.labelSmall,
                color = changeColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(changeColor.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}
