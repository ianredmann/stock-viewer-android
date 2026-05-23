package edu.obu.stockviewer.data

import retrofit2.http.GET
import retrofit2.http.Query

interface StockApiService{
    @GET("stock/symbol")
    suspend fun getStocks(
        @Query("exchange") exchange: String = "US",
        @Query("token") token: String = "d7r0lshr01qtpsm0l6ogd7r0lshr01qtpsm0l6p0"
     ): List <Stock>

    @GET("quote")
    suspend fun getStockQuote(
        @Query("symbol")symbol: String,
        @Query("token") token: String = "d7r0lshr01qtpsm0l6ogd7r0lshr01qtpsm0l6p0"
    ): StockQuote

    @GET("stock/profile2")
    suspend fun getStockProfile(
        @Query("symbol")symbol: String,
        @Query("token")token: String = "d7r0lshr01qtpsm0l6ogd7r0lshr01qtpsm0l6p0"
    ): StockProfile
}