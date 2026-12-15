package com.example.twsedemo.data.repository

import com.example.twsedemo.data.model.Stock
import kotlinx.coroutines.flow.Flow

/**
 * 股票資料的單一真實來源（single source of truth）。
 *
 * 資料流向固定為單向：遠端 API（STOCK_DAY_ALL / STOCK_DAY_AVG_ALL / BWIBBU_ALL）
 * -> SqlDelight 快取 -> [observeStocks]。畫面只訂閱本地快取，不會直接讀取網路結果；
 * [refresh] 是唯一能寫入快取的入口。
 */
interface StocksRepository {

    /** 觀察目前快取在 SqlDelight 中、合併三種來源後的股票資料。 */
    fun observeStocks(): Flow<List<Stock>>

    /** 觀察快取最後一次成功更新的時間（epoch millis）。 */
    fun observeLatestUpdateTime(): Flow<Long?>

    /** 向三個遠端 API 取得最新資料，合併寫入快取，並更新最後更新時間。 */
    suspend fun refresh()
}
