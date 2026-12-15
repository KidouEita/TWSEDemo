package com.example.twsedemo.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 每日成交資訊。
 *
 * @property date 資料日期
 * @property code 證券代號
 * @property name 證券名稱
 * @property tradeVolume 成交股數
 * @property tradeValue 成交金額
 * @property openingPrice 開盤價
 * @property highestPrice 最高價
 * @property lowestPrice 最低價
 * @property closingPrice 收盤價
 * @property change 漲跌價差
 * @property transaction 成交筆數
 */
@JsonClass(generateAdapter = true)
data class StockDay(
    @Json(name = "Date") val date: String,
    @Json(name = "Code") val code: String,
    @Json(name = "Name") val name: String,
    @Json(name = "TradeVolume") val tradeVolume: String,
    @Json(name = "TradeValue") val tradeValue: String,
    @Json(name = "OpeningPrice") val openingPrice: String,
    @Json(name = "HighestPrice") val highestPrice: String,
    @Json(name = "LowestPrice") val lowestPrice: String,
    @Json(name = "ClosingPrice") val closingPrice: String,
    @Json(name = "Change") val change: String,
    @Json(name = "Transaction") val transaction: String,
)
