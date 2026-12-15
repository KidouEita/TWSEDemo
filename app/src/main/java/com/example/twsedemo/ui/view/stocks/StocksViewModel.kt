package com.example.twsedemo.ui.view.stocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.twsedemo.data.model.Stock
import com.example.twsedemo.data.repository.StocksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StocksSortOrder {
    CodeAscending,
    CodeDescending,
}

sealed interface StocksUiState {
    data object Loading : StocksUiState
    data class Success(val stocks: List<StockViewObject>) : StocksUiState
    data class Error(val message: String) : StocksUiState
}

/**
 * 畫面只訂閱 [StocksRepository] 曝露的本地快取（單向資料流：API -> SqlDelight -> UI），
 * [refresh] 則是唯一會觸發網路請求並寫回快取的動作。[sortOrder] 只是顯示順序的畫面狀態，
 * 不會影響快取內容。
 */
@HiltViewModel
class StocksViewModel @Inject constructor(
    private val stocksRepository: StocksRepository,
) : ViewModel() {

    private val _sortOrder = MutableStateFlow(StocksSortOrder.CodeDescending)
    val sortOrder: StateFlow<StocksSortOrder> = _sortOrder.asStateFlow()

    private val _uiState = MutableStateFlow<StocksUiState>(StocksUiState.Loading)
    val uiState: StateFlow<StocksUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val latestUpdateTime: StateFlow<Long?> = stocksRepository.observeLatestUpdateTime()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            combine(stocksRepository.observeStocks(), _sortOrder) { stocks, order ->
                stocks.sortedByCode(order).map { it.toViewObject() }
            }.collect { stocks ->
                if (stocks.isNotEmpty()) {
                    _uiState.value = StocksUiState.Success(stocks)
                }
            }
        }
        refresh()
    }

    fun setSortOrder(order: StocksSortOrder) {
        _sortOrder.value = order
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                stocksRepository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Check the cache directly instead of _uiState: the local observer coroutine
                // may not have delivered its first emission yet, so _uiState could still read
                // Loading even though SqlDelight already has data to show.
                val hasCachedStocks = stocksRepository.observeStocks().first().isNotEmpty()
                if (!hasCachedStocks) {
                    _uiState.value = StocksUiState.Error(e.message ?: "發生未知錯誤")
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}

private fun List<Stock>.sortedByCode(order: StocksSortOrder): List<Stock> =
    when (order) {
        StocksSortOrder.CodeAscending -> sortedBy { it.code }
        StocksSortOrder.CodeDescending -> sortedByDescending { it.code }
    }

/**
 * 開盤價/收盤價的漲跌語意判斷：和 [Stock.monthlyAveragePrice] 比較，高於為 [PriceTone.Up]、
 * 低於為 [PriceTone.Down]、相等為 [PriceTone.Neutral]；任一數值為空或無法解析則為 [PriceTone.NoData]。
 */
private fun priceToneAgainstAverage(price: String?, average: String?): PriceTone {
    val priceValue = price?.toDoubleOrNull() ?: return PriceTone.NoData
    val averageValue = average?.toDoubleOrNull() ?: return PriceTone.NoData
    return when {
        priceValue > averageValue -> PriceTone.Up
        priceValue < averageValue -> PriceTone.Down
        else -> PriceTone.Neutral
    }
}

/**
 * 漲跌價差本身的語意判斷：正數為 [PriceTone.Up]、負數為 [PriceTone.Down]、0 為 [PriceTone.Neutral]；
 * 空值或無法解析則為 [PriceTone.NoData]。
 */
private fun changeTone(change: String?): PriceTone {
    val changeValue = change?.toDoubleOrNull() ?: return PriceTone.NoData
    return when {
        changeValue > 0 -> PriceTone.Up
        changeValue < 0 -> PriceTone.Down
        else -> PriceTone.Neutral
    }
}

private fun Stock.toViewObject() = StockViewObject(
    code = code,
    date = date,
    name = name,
    tradeVolume = tradeVolume,
    tradeValue = tradeValue,
    openingPrice = openingPrice,
    highestPrice = highestPrice,
    lowestPrice = lowestPrice,
    closingPrice = closingPrice,
    change = change,
    transaction = transaction,
    monthlyAveragePrice = monthlyAveragePrice,
    peRatio = peRatio,
    dividendYield = dividendYield,
    pbRatio = pbRatio,
    openingPriceTone = priceToneAgainstAverage(openingPrice, monthlyAveragePrice),
    closingPriceTone = priceToneAgainstAverage(closingPrice, monthlyAveragePrice),
    changeTone = changeTone(change),
)
