package com.example.twsedemo.data.repository

import com.example.twsedemo.data.model.StockDay
import kotlinx.coroutines.flow.Flow

/**
 * 股票資料的單一真實來源（single source of truth）。
 *
 * 資料流向固定為單向：遠端 API -> SqlDelight 快取 -> [observeStockDayAll]。
 * 畫面只訂閱本地快取，不會直接讀取網路結果；[refreshStockDayAll] 是唯一能寫入快取的入口。
 */
interface StocksRepository {

    /** 觀察目前快取在 SqlDelight 中的每日成交資訊。 */
    fun observeStockDayAll(): Flow<List<StockDay>>

    /** 向遠端 API 取得最新資料，並覆寫快取。 */
    suspend fun refreshStockDayAll()
}
