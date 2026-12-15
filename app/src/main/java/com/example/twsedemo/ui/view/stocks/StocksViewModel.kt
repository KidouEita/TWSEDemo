package com.example.twsedemo.ui.view.stocks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.twsedemo.data.api.TwseApiService
import com.example.twsedemo.data.model.StockDay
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

@HiltViewModel
class StocksViewModel @Inject constructor(
    private val twseApiService: TwseApiService,
) : ViewModel() {

    private val _uiState = MutableStateFlow<StocksUiState>(StocksUiState.Loading)
    val uiState: StateFlow<StocksUiState> = _uiState.asStateFlow()

    init {
        loadStocks()
    }

    fun loadStocks() {
        viewModelScope.launch {
            _uiState.value = StocksUiState.Loading
            _uiState.value = try {
                StocksUiState.Success(twseApiService.getStockDayAll())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StocksUiState.Error(e.message ?: "發生未知錯誤")
            }
        }
    }
}
