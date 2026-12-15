package com.example.twsedemo.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * 本益比、殖利率及股價淨值比。
 *
 * @property date 資料日期
 * @property code 股票代號
 * @property name 股票名稱
 * @property peRatio 本益比
 * @property dividendYield 殖利率(%)
 * @property pbRatio 股價淨值比
 */
@JsonClass(generateAdapter = true)
data class Bwibbu(
    @Json(name = "Date") val date: String,
    @Json(name = "Code") val code: String,
    @Json(name = "Name") val name: String,
    @Json(name = "PEratio") val peRatio: String,
    @Json(name = "DividendYield") val dividendYield: String,
    @Json(name = "PBratio") val pbRatio: String,
)
