package com.example.twsedemo.ui.view.stocks

import com.example.twsedemo.data.model.Stock
import com.example.twsedemo.data.repository.StocksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeStocksRepository : StocksRepository {

    private val stocksFlow = MutableStateFlow<List<Stock>>(emptyList())
    private val latestUpdateTimeFlow = MutableStateFlow<Long?>(null)

    /** Set to make the next [refresh] call throw instead of succeeding. */
    var refreshError: Throwable? = null

    var refreshCallCount = 0
        private set

    fun setCachedStocks(stocks: List<Stock>) {
        stocksFlow.value = stocks
    }

    override fun observeStocks(): Flow<List<Stock>> = stocksFlow

    override fun observeLatestUpdateTime(): Flow<Long?> = latestUpdateTimeFlow

    override suspend fun refresh() {
        refreshCallCount++
        refreshError?.let { throw it }
        latestUpdateTimeFlow.value = 1_765_000_000_000L
    }
}
