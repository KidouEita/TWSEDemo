package com.example.twsedemo.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StockDay(
    @Json(name = "Code") val code: String,
    @Json(name = "Name") val name: String,
    @Json(name = "ClosingPrice") val closingPrice: String,
    @Json(name = "Change") val change: String,
)
