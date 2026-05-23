package edu.obu.stockviewer

import android.app.Application
import edu.obu.stockviewer.data.StockApiService
import edu.obu.stockviewer.data.StockRepository
import retrofit2.Retrofit
import retrofit2.Retrofit.Builder
import retrofit2.converter.gson.GsonConverterFactory

class StocksApplication : Application () {
    lateinit var stocksRepository: StockRepository

    override fun onCreate() {
        super.onCreate()

        val stockApiService: StockApiService by lazy {
            val retrofit: Retrofit = Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl("https://finnhub.io/api/v1/")
                .build()
            retrofit.create(StockApiService::class.java)
        }

        stocksRepository = StockRepository(stockApiService)
    }
}