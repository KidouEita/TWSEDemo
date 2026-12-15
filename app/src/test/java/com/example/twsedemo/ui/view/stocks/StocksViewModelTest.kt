package com.example.twsedemo.ui.view.stocks

import app.cash.turbine.test
import com.example.twsedemo.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class StocksViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeStocksRepository()

    @Test
    fun `shows cached stocks on launch without flipping the refresh indicator`() = runTest {
        repository.setCachedStocks(listOf(testStock(code = "2330")))

        val viewModel = StocksViewModel(repository)

        val state = viewModel.uiState.value
        assertTrue(state is StocksUiState.Success)
        assertEquals("2330", (state as StocksUiState.Success).stocks.single().code)
        assertFalse(viewModel.isRefreshing.value)
        assertEquals(1, repository.refreshCallCount)
    }

    @Test
    fun `setSortOrder reorders the displayed stocks by code`() = runTest {
        repository.setCachedStocks(listOf(testStock(code = "2330"), testStock(code = "1101")))
        val viewModel = StocksViewModel(repository)

        viewModel.setSortOrder(StocksSortOrder.CodeAscending)
        assertEquals(
            listOf("1101", "2330"),
            (viewModel.uiState.value as StocksUiState.Success).stocks.map { it.code },
        )

        viewModel.setSortOrder(StocksSortOrder.CodeDescending)
        assertEquals(
            listOf("2330", "1101"),
            (viewModel.uiState.value as StocksUiState.Success).stocks.map { it.code },
        )
    }

    @Test
    fun `refresh failure with no cache shows the error state`() = runTest {
        repository.refreshError = IOException("boom")

        val viewModel = StocksViewModel(repository)

        val state = viewModel.uiState.value
        assertTrue(state is StocksUiState.Error)
        assertEquals("boom", (state as StocksUiState.Error).message)
    }

    @Test
    fun `refresh failure with cached data keeps success state and emits an error event`() = runTest {
        repository.setCachedStocks(listOf(testStock(code = "2330")))
        val viewModel = StocksViewModel(repository)
        repository.refreshError = IOException("boom")

        viewModel.errorEvent.test {
            viewModel.refresh()
            val event = awaitItem()
            assertNull(event.code)
            assertEquals("boom", event.message)
        }

        assertTrue(viewModel.uiState.value is StocksUiState.Success)
    }

    @Test
    fun `HttpException maps to its status code in the error event`() = runTest {
        repository.setCachedStocks(listOf(testStock(code = "2330")))
        val viewModel = StocksViewModel(repository)
        repository.refreshError = HttpException(
            Response.error<Any>(404, "not found".toResponseBody("text/plain".toMediaType())),
        )

        viewModel.errorEvent.test {
            viewModel.refresh()
            val event = awaitItem()
            assertEquals(404, event.code)
        }
    }

    @Test
    fun `computes price tones against the monthly average and change sign`() = runTest {
        repository.setCachedStocks(
            listOf(
                testStock(
                    code = "UP",
                    openingPrice = "110",
                    closingPrice = "90",
                    monthlyAveragePrice = "100",
                    change = "5",
                ),
                testStock(
                    code = "DOWN",
                    openingPrice = "90",
                    closingPrice = "110",
                    monthlyAveragePrice = "100",
                    change = "-5",
                ),
                testStock(
                    code = "FLAT",
                    openingPrice = "100",
                    closingPrice = "100",
                    monthlyAveragePrice = "100",
                    change = "0",
                ),
                testStock(
                    code = "ND",
                    openingPrice = null,
                    closingPrice = null,
                    monthlyAveragePrice = null,
                    change = null,
                ),
            ),
        )

        val viewModel = StocksViewModel(repository)
        val stocksByCode = (viewModel.uiState.value as StocksUiState.Success)
            .stocks.associateBy { it.code }

        assertEquals(PriceTone.Up, stocksByCode.getValue("UP").openingPriceTone)
        assertEquals(PriceTone.Down, stocksByCode.getValue("UP").closingPriceTone)
        assertEquals(PriceTone.Up, stocksByCode.getValue("UP").changeTone)

        assertEquals(PriceTone.Down, stocksByCode.getValue("DOWN").openingPriceTone)
        assertEquals(PriceTone.Up, stocksByCode.getValue("DOWN").closingPriceTone)
        assertEquals(PriceTone.Down, stocksByCode.getValue("DOWN").changeTone)

        assertEquals(PriceTone.Neutral, stocksByCode.getValue("FLAT").openingPriceTone)
        assertEquals(PriceTone.Neutral, stocksByCode.getValue("FLAT").changeTone)

        assertEquals(PriceTone.NoData, stocksByCode.getValue("ND").openingPriceTone)
        assertEquals(PriceTone.NoData, stocksByCode.getValue("ND").changeTone)
    }
}
