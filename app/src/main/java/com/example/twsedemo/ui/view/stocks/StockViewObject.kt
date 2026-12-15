package com.example.twsedemo.ui.view.stocks

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.twsedemo.data.model.Stock

/**
 * StocksScreen 專用的畫面資料物件：在 [Stock] 的欄位之外，額外提供畫面顯示用的 [color]。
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
) {
    /** 預設為跟隨系統淺色/深色模式自動切換的文字顏色。 */
    val color: Color
        @Composable get() = LocalContentColor.current
}

fun Stock.toViewObject() = StockViewObject(
    code = code,
    date = date,
    name = name,
    tradeVolume = tradeVolume,
    tradeValue = tradeValue,
    openingPrice = openingPrice,
    highestPrice = highestPrice,
    lowestPrice = lowestPrice,
    closingPrice = closingPrice,
    change = change,
    transaction = transaction,
    monthlyAveragePrice = monthlyAveragePrice,
    peRatio = peRatio,
    dividendYield = dividendYield,
    pbRatio = pbRatio,
)
