package com.example.twsedemo.ui.view.stocks

import com.example.twsedemo.data.model.Stock

/**
 * 漲跌語意：[Up] 代表偏多（畫面上顯示為紅色）、[Down] 代表偏空（綠色）、[Neutral] 代表持平（灰色）、
 * [NoData] 代表資料不足以判斷（畫面上不套用顏色規則）。這裡只表達判斷結果，實際顏色由 View 端決定。
 */
enum class PriceTone {
    Up,
    Down,
    Neutral,
    NoData,
}

/**
 * StocksScreen 專用的畫面資料物件：在 [Stock] 的欄位之外，額外提供畫面顯示用的語意欄位。
 *
 * @property openingPriceTone 開盤價相對於 [monthlyAveragePrice] 的漲跌語意
 * @property closingPriceTone 收盤價相對於 [monthlyAveragePrice] 的漲跌語意
 * @property changeTone [change] 本身正負的漲跌語意
 */
data class StockViewObject(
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
    val openingPriceTone: PriceTone,
    val closingPriceTone: PriceTone,
    val changeTone: PriceTone,
)
