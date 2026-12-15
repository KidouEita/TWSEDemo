package com.example.twsedemo.data.api

import com.example.twsedemo.data.model.Bwibbu
import com.example.twsedemo.data.model.StockDay
import com.example.twsedemo.data.model.StockDayAvg
import retrofit2.http.GET

interface TwseApiService {
    @GET("v1/exchangeReport/STOCK_DAY_ALL")
    suspend fun getStockDayAll(): List<StockDay>

    @GET("v1/exchangeReport/STOCK_DAY_AVG_ALL")
    suspend fun getStockDayAvgAll(): List<StockDayAvg>

    @GET("v1/exchangeReport/BWIBBU_ALL")
    suspend fun getBwibbuAll(): List<Bwibbu>
}
