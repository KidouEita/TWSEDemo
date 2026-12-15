package com.example.twsedemo.data.model

/**
 * 合併 [Bwibbu]、[StockDay]、[StockDayAvg] 後的股票快取資料，以 [code] 為鍵。
 * 除了三者共用的 date/code/name 外，其餘欄位只有在對應來源已更新過才會有值。
 *
 * @property code 股票代號
 * @property date 資料日期
 * @property name 股票名稱
 * @property tradeVolume 成交股數
 * @property tradeValue 成交金額
 * @property openingPrice 開盤價
 * @property highestPrice 最高價
 * @property lowestPrice 最低價
 * @property closingPrice 收盤價
 * @property change 漲跌價差
 * @property transaction 成交筆數
 * @property monthlyAveragePrice 月平均價
 * @property peRatio 本益比
 * @property dividendYield 殖利率(%)
 * @property pbRatio 股價淨值比
 */
data class Stock(
    val code: String,
    val date: String,
    val name: String,
    val tradeVolume: String?,
    val tradeValue: String?,
    val openingPrice: String?,
    val highestPrice: String?,
    val lowestPrice: String?,
    val closingPrice: String?,
    val change: String?,
    val transaction: String?,
    val monthlyAveragePrice: String?,
    val peRatio: String?,
    val dividendYield: String?,
    val pbRatio: String?,
)
