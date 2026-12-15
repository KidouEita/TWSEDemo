package com.example.twsedemo.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.example.twsedemo.data.api.TwseApiService
import com.example.twsedemo.data.model.StockDay
import com.example.twsedemo.db.AppDatabase
import com.example.twsedemo.db.StockDayEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StocksRepositoryImpl @Inject constructor(
    private val twseApiService: TwseApiService,
    private val database: AppDatabase,
) : StocksRepository {

    private val queries = database.stockDayQueries

    override fun observeStockDayAll(): Flow<List<StockDay>> =
        queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map(StockDayEntity::toDomain) }

    override suspend fun refreshStockDayAll() {
        val stocks = twseApiService.getStockDayAll()
        withContext(Dispatchers.IO) {
            database.transaction {
                queries.clear()
                stocks.forEach { stock ->
                    queries.insert(
                        code = stock.code,
                        date = stock.date,
                        name = stock.name,
                        tradeVolume = stock.tradeVolume,
                        tradeValue = stock.tradeValue,
                        openingPrice = stock.openingPrice,
                        highestPrice = stock.highestPrice,
                        lowestPrice = stock.lowestPrice,
                        closingPrice = stock.closingPrice,
                        change = stock.change,
                        transactionCount = stock.transaction,
                    )
                }
            }
        }
    }
}

private fun StockDayEntity.toDomain() = StockDay(
    date = date,
    code = code,
    name = name,
    tradeVolume = tradeVolume,
    tradeValue = tradeValue,
    openingPrice = openingPrice,
    highestPrice = highestPrice,
    lowestPrice = lowestPrice,
    closingPrice = closingPrice,
    change = change,
    transaction = transactionCount,
)
