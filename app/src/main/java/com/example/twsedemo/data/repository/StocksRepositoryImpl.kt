package com.example.twsedemo.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.example.twsedemo.data.api.TwseApiService
import com.example.twsedemo.data.model.Stock
import com.example.twsedemo.db.AppDatabase
import com.example.twsedemo.db.StockEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StocksRepositoryImpl @Inject constructor(
    private val twseApiService: TwseApiService,
    private val database: AppDatabase,
) : StocksRepository {

    private val stockQueries = database.stockQueries
    private val latestUpdateTimeQueries = database.latestUpdateTimeQueries

    override fun observeStocks(): Flow<List<Stock>> =
        stockQueries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities -> entities.map(StockEntity::toDomain) }

    override fun observeLatestUpdateTime(): Flow<Long?> =
        latestUpdateTimeQueries.select()
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)

    override suspend fun refresh() = withContext(Dispatchers.IO) {
        val stockDayDeferred = async { twseApiService.getStockDayAll() }
        val stockDayAvgDeferred = async { twseApiService.getStockDayAvgAll() }
        val bwibbuDeferred = async { twseApiService.getBwibbuAll() }

        val stockDayList = stockDayDeferred.await()
        val stockDayAvgList = stockDayAvgDeferred.await()
        val bwibbuList = bwibbuDeferred.await()

        database.transaction {
            stockDayList.forEach { stock ->
                stockQueries.insertIfAbsent(code = stock.code, date = stock.date, name = stock.name)
                stockQueries.updateFromStockDay(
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
                    code = stock.code,
                )
            }
            stockDayAvgList.forEach { avg ->
                stockQueries.insertIfAbsent(code = avg.code, date = avg.date, name = avg.name)
                stockQueries.updateFromStockDayAvg(
                    date = avg.date,
                    name = avg.name,
                    closingPrice = avg.closingPrice,
                    monthlyAveragePrice = avg.monthlyAveragePrice,
                    code = avg.code,
                )
            }
            bwibbuList.forEach { bwibbu ->
                stockQueries.insertIfAbsent(code = bwibbu.code, date = bwibbu.date, name = bwibbu.name)
                stockQueries.updateFromBwibbu(
                    date = bwibbu.date,
                    name = bwibbu.name,
                    peRatio = bwibbu.peRatio,
                    dividendYield = bwibbu.dividendYield,
                    pbRatio = bwibbu.pbRatio,
                    code = bwibbu.code,
                )
            }
            latestUpdateTimeQueries.upsert(System.currentTimeMillis())
        }
    }
}

private fun StockEntity.toDomain() = Stock(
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
    transaction = transactionCount,
    monthlyAveragePrice = monthlyAveragePrice,
    peRatio = peRatio,
    dividendYield = dividendYield,
    pbRatio = pbRatio,
)
