package com.example.twsedemo.ui.view.stocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.twsedemo.data.model.StockDay
import com.example.twsedemo.data.repository.StocksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StocksUiState {
    data object Loading : StocksUiState
    data class Success(val stocks: List<StockDay>) : StocksUiState
    data class Error(val message: String) : StocksUiState
}

/**
 * 畫面只訂閱 [StocksRepository] 曝露的本地快取（單向資料流：API -> SqlDelight -> UI），
 * [refresh] 則是唯一會觸發網路請求並寫回快取的動作。
 */
@HiltViewModel
class StocksViewModel @Inject constructor(
    private val stocksRepository: StocksRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<StocksUiState>(StocksUiState.Loading)
    val uiState: StateFlow<StocksUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            stocksRepository.observeStockDayAll().collect { stocks ->
                if (stocks.isNotEmpty()) {
                    _uiState.value = StocksUiState.Success(stocks)
                }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                stocksRepository.refreshStockDayAll()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_uiState.value !is StocksUiState.Success) {
                    _uiState.value = StocksUiState.Error(e.message ?: "發生未知錯誤")
                }
            }
        }
    }
}
