package com.example.twsedemo.data.api

import com.example.twsedemo.data.model.StockDay
import retrofit2.http.GET

interface TwseApiService {
    @GET("v1/exchangeReport/STOCK_DAY_ALL")
    suspend fun getStockDayAll(): List<StockDay>
}
