package com.example.twsedemo.ui.view.stocks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import android.widget.Toast
import androidx.compose.foundation.layout.height
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.twsedemo.R
import com.example.twsedemo.ui.theme.TWSEDemoTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StocksScreen(
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StocksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val latestUpdateTime by viewModel.latestUpdateTime.collectAsStateWithLifecycle()
    var showSortSheet by remember { mutableStateOf(false) }
    var selectedStock by remember { mutableStateOf<StockViewObject?>(null) }

    val context = LocalContext.current
    val errorWithCodeFormat = stringResource(R.string.error_toast_with_code)
    val errorWithoutCodeFormat = stringResource(R.string.error_toast_without_code)
    LaunchedEffect(viewModel) {
        viewModel.errorEvent.collect { event ->
            val text = if (event.code != null) {
                errorWithCodeFormat.format(event.code, event.message)
            } else {
                errorWithoutCodeFormat.format(event.message)
            }
            Toast.makeText(context, text, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.action_settings),
                        )
                    }
                    IconButton(onClick = { showSortSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.action_sort),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (val state = uiState) {
                is StocksUiState.Loading -> {
                    // Pull-to-refresh needs a scrollable descendant to detect the drag gesture,
                    // so even this non-list content is wrapped in verticalScroll.
                    PullableEmptyState {
                        CircularProgressIndicator()
                    }
                }

                is StocksUiState.Error -> {
                    PullableEmptyState {
                        Text(
                            text = state.message,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                is StocksUiState.Success -> {
                    StockList(
                        stocks = state.stocks,
                        onStockClick = { selectedStock = it },
                        latestUpdateTime = latestUpdateTime,
                    )
                }
            }
        }
    }

    if (showSortSheet) {
        ModalBottomSheet(onDismissRequest = { showSortSheet = false }) {
            SortOrderSheetContent(
                selected = sortOrder,
                onSelect = { order ->
                    viewModel.setSortOrder(order)
                    showSortSheet = false
                },
            )
        }
    }

    selectedStock?.let { stock ->
        StockDetailDialog(stock = stock, onDismissRequest = { selectedStock = null })
    }
}

@Composable
private fun PullableEmptyState(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
private fun StockDetailDialog(stock: StockViewObject, onDismissRequest: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.action_close))
            }
        },
        title = { Text(stock.name) },
        text = {
            Column {
                Text(stringResource(R.string.label_pe_ratio_value, displayOrNoData(stock.peRatio)))
                Text(stringResource(R.string.label_dividend_yield_value, displayPercentOrNoData(stock.dividendYield)))
                Text(stringResource(R.string.label_pb_ratio_value, displayOrNoData(stock.pbRatio)))
            }
        },
    )
}

@Composable
private fun SortOrderSheetContent(
    selected: StocksSortOrder,
    onSelect: (StocksSortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(bottom = 16.dp)) {
        Text(
            text = stringResource(R.string.action_sort),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        SortOrderOption(
            label = stringResource(R.string.sort_order_descending),
            selected = selected == StocksSortOrder.CodeDescending,
            onClick = { onSelect(StocksSortOrder.CodeDescending) },
        )
        SortOrderOption(
            label = stringResource(R.string.sort_order_ascending),
            selected = selected == StocksSortOrder.CodeAscending,
            onClick = { onSelect(StocksSortOrder.CodeAscending) },
        )
    }
}

@Composable
private fun SortOrderOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label)
    }
}

@Composable
private fun StockList(
    stocks: List<StockViewObject>,
    onStockClick: (StockViewObject) -> Unit,
    latestUpdateTime: Long?,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Text(
                text = stringResource(R.string.last_update_time, formatUpdateTime(latestUpdateTime)),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        items(stocks, key = { it.code }) { stock ->
            StockRow(stock = stock, onClick = { onStockClick(stock) })
        }
    }
}

private val updateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault())

@Composable
private fun formatUpdateTime(epochMillis: Long?): String =
    if (epochMillis == null) {
        stringResource(R.string.not_updated_yet)
    } else {
        updateTimeFormatter.format(Instant.ofEpochMilli(epochMillis))
    }

private val UpColor = Color(0xFFE53935)
private val DownColor = Color(0xFF43A047)
private val NeutralColor = Color.Gray

private fun PriceTone.toColor(): Color =
    when (this) {
        PriceTone.Up -> UpColor
        PriceTone.Down -> DownColor
        PriceTone.Neutral -> NeutralColor
        PriceTone.NoData -> Color.Unspecified
    }

/** TWSE API 對部分證券會回傳空字串而非缺少欄位，顯示時一併視為無資料。 */
@Composable
private fun displayOrNoData(value: String?): String =
    if (value.isNullOrBlank()) stringResource(R.string.no_data) else value

/** 殖利率是百分比數值，有資料時額外補上 "%"；無資料時沿用 [displayOrNoData] 的文字，不加 "%"。 */
@Composable
private fun displayPercentOrNoData(value: String?): String =
    if (value.isNullOrBlank()) stringResource(R.string.no_data) else "$value%"

@Composable
private fun StockRow(stock: StockViewObject, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.LightGray.copy(alpha = 0.2f),
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = stock.code, style = MaterialTheme.typography.bodySmall)
            Text(text = stock.name, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.label_opening_price),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = displayOrNoData(stock.openingPrice),
                    color = stock.openingPriceTone.toColor(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
                Text(
                    stringResource(R.string.label_closing_price),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = displayOrNoData(stock.closingPrice),
                    color = stock.closingPriceTone.toColor(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.label_highest_price),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = displayOrNoData(stock.highestPrice),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
                Text(
                    stringResource(R.string.label_lowest_price),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = displayOrNoData(stock.lowestPrice),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.label_change),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = displayOrNoData(stock.change),
                    color = stock.changeTone.toColor(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
                Text(
                    stringResource(R.string.label_monthly_average_price),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                )
                Text(
                    text = displayOrNoData(stock.monthlyAveragePrice),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.label_transaction_count),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = displayOrNoData(stock.transaction),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    stringResource(R.string.label_trade_volume),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = displayOrNoData(stock.tradeVolume),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    stringResource(R.string.label_trade_value),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = displayOrNoData(stock.tradeValue),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StockRowPreview() {
    TWSEDemoTheme {
        StockRow(
            stock = StockViewObject(
                code = "2330",
                date = "1141215",
                name = "台積電",
                tradeVolume = "12345678",
                tradeValue = "123456789000",
                openingPrice = "1000.00",
                highestPrice = "1020.00",
                lowestPrice = "995.00",
                closingPrice = "1010.00",
                change = "10.00",
                transaction = "12345",
                monthlyAveragePrice = "1005.00",
                peRatio = "18.50",
                dividendYield = "2.30",
                pbRatio = "5.60",
                openingPriceTone = PriceTone.Down,
                closingPriceTone = PriceTone.Up,
                changeTone = PriceTone.Up,
            ),
            onClick = {},
        )
    }
}
