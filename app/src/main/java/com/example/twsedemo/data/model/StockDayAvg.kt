package com.example.twsedemo.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 收盤價及月平均價。
 *
 * @property date 資料日期
 * @property code 股票代號
 * @property name 股票名稱
 * @property closingPrice 收盤價
 * @property monthlyAveragePrice 月平均價
 */
@JsonClass(generateAdapter = true)
data class StockDayAvg(
    @Json(name = "Date") val date: String,
    @Json(name = "Code") val code: String,
    @Json(name = "Name") val name: String,
    @Json(name = "ClosingPrice") val closingPrice: String,
    @Json(name = "MonthlyAveragePrice") val monthlyAveragePrice: String,
)
