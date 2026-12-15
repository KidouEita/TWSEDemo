package com.example.twsedemo.ui.view.stocks

import com.example.twsedemo.data.model.Stock

fun testStock(
    code: String = "2330",
    date: String = "1141215",
    name: String = "台積電",
    openingPrice: String? = "100.0",
    highestPrice: String? = "105.0",
    lowestPrice: String? = "95.0",
    closingPrice: String? = "100.0",
    change: String? = "0.0",
    transaction: String? = "100",
    tradeVolume: String? = "1000",
    tradeValue: String? = "100000",
    monthlyAveragePrice: String? = "100.0",
    peRatio: String? = "10.0",
    dividendYield: String? = "2.0",
    pbRatio: String? = "1.5",
) = Stock(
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
